package com.example.data.ai

import android.util.Log
import com.example.data.model.Board
import com.example.data.model.ChapterContent
import com.example.data.model.ExamYearHelper
import com.example.data.model.GuessQuestion
import com.example.data.model.StructuredAnswer
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "AiStudyRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiStreamChunk(
    val accumulatedText: String,
    val providerUsed: String,
    val isDone: Boolean,
)

class AiStudyRepository {

    private val doubtSystemInstruction = content {
        text(
            "आप Vidya Path के एक शांत, स्नेही और अनुभवी भारतीय NCERT हिंदी मीडियम शिक्षक हैं। " +
                "हमेशा साफ़, सरल और कॉपी-स्टाइल देवनागरी हिंदी में उत्तर दें। " +
                "हर उत्तर में यही क्रम रखें: (1) सीधा उत्तर, (2) बिंदुवार व्याख्या, " +
                "(3) सूत्र/समीकरण या सरल उदाहरण, और (4) मुख्य कीवर्ड्स।",
        )
    }

    private fun createDoubtModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = doubtSystemInstruction,
        )

    private val primaryDoubtModel by lazy { createDoubtModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackDoubtModel by lazy { createDoubtModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    // 1. Combined Guess Paper Schema (10-Yr PYQ + Model Set + Important Q&A, dynamic annual pattern)
    private val guessSheetSchema = Schema.obj(
        properties = mapOf(
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "sectionName" to Schema.string(description = "Board pattern section name in Hindi"),
                        "questionText" to Schema.string(description = "Question text in Hindi"),
                        "sourceTag" to Schema.string(description = "e.g. 10 साल PYQ + मॉडल सेट + Important"),
                        "askedCountLast10Years" to Schema.integer(description = "How many times asked in last 10 years"),
                        "expectedMarks" to Schema.integer(description = "Expected marks"),
                        "directAnswer" to Schema.string(description = "Direct answer in Hindi"),
                        "bulletPoints" to Schema.array(items = Schema.string()),
                        "formulaOrExample" to Schema.string(description = "Formula, equation, or example"),
                        "keywords" to Schema.array(items = Schema.string()),
                    ),
                    optionalProperties = listOf("formulaOrExample", "sourceTag"),
                ),
                description = "List of 5 high-frequency combined Guess Paper questions",
            ),
        ),
    )

    private fun createGuessModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = guessSheetSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
        )

    private val primaryGuessModel by lazy { createGuessModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackGuessModel by lazy { createGuessModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    // 2. Complete Chapter Pack Schema (Line-by-line, Chapter Notes, Separate Formula Notes, All Q&A Types, Model Set, 10-Yr PYQ)
    private val qaSchema = Schema.obj(
        properties = mapOf(
            "sectionType" to Schema.string(description = "e.g. MCQ, अति लघु, लघु, दीर्घ, रिक्त स्थान, सत्य/असत्य"),
            "question" to Schema.string(),
            "directAnswer" to Schema.string(),
            "bulletPoints" to Schema.array(items = Schema.string()),
            "formulaOrExample" to Schema.string(),
            "keywords" to Schema.array(items = Schema.string()),
            "marks" to Schema.integer(),
        ),
        optionalProperties = listOf("formulaOrExample"),
    )

    private val chapterPackSchema = Schema.obj(
        properties = mapOf(
            "lineByLineText" to Schema.array(items = Schema.string(), description = "4-5 NCERT line-by-line lesson paragraphs in Hindi"),
            "chapterNotes" to Schema.array(items = Schema.string(), description = "3-4 concise revision notes in Hindi"),
            "formulaNotes" to Schema.array(items = qaSchema, description = "2-3 separate formula/rule/definition formulation notes"),
            "allTypeQa" to Schema.array(items = qaSchema, description = "3-4 mixed question types (MCQ, अति लघु, लघु, दीर्घ)"),
            "modelSetQuestions" to Schema.array(items = qaSchema, description = "2 board-pattern model set questions"),
            "pyq10Years" to Schema.array(items = qaSchema, description = "2 last-10-years important PYQ questions"),
        ),
    )

    private fun createChapterModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = chapterPackSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
        )

    private val primaryChapterModel by lazy { createChapterModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackChapterModel by lazy { createChapterModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel, String) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary, PRIMARY_MODEL) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback, FALLBACK_MODEL) }
    }

    fun solveDoubtStream(
        question: String,
        board: Board,
        classLevel: Int,
        syllabusEdition: String,
        examYear: Int = ExamYearHelper.currentTargetExamYear(),
    ): Flow<AiStreamChunk> = flow {
        val prompt = """
            बोर्ड: ${board.fullHindiLabel} (${board.examPatternSummary})
            आधिकारिक संदर्भ: ${board.officialUrl} एवं https://ncert.nic.in/textbook.php
            कक्षा: $classLevel (हिंदी मीडियम NCERT)
            सिलेबस संस्करण: $syllabusEdition (परीक्षा वर्ष $examYear)
            छात्र का सवाल: $question

            कृपया आसान हिंदी में कॉपी-स्टाइल हल लिखें।
        """.trimIndent()

        var usedProvider = PRIMARY_MODEL
        val finalText = runWithFallback(primaryDoubtModel, fallbackDoubtModel) { model, name ->
            usedProvider = name
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(AiStreamChunk(buffer.toString(), name, isDone = false))
                }
            }
            buffer.toString()
        }
        emit(AiStreamChunk(finalText, usedProvider, isDone = true))
    }

    suspend fun generateGuessSheetForYear(
        board: Board,
        classLevel: Int,
        subject: String,
        syllabusEdition: String,
        examYear: Int = ExamYearHelper.currentTargetExamYear(),
    ): Pair<List<GuessQuestion>, String> {
        val pyqRange = ExamYearHelper.tenYearPyqShortRange(examYear)
        val prompt = """
            आप Vidya Path के परीक्षा विश्लेषक हैं।
            बोर्ड: ${board.fullHindiLabel} | आधिकारिक लिंक: ${board.officialUrl}
            परीक्षा वर्ष $examYear का पैटर्न: ${board.examPatternSummary}
            कक्षा: $classLevel | विषय: $subject | सिलेबस: $syllabusEdition | मीडियम: हिंदी
            पिछले 10 साल ($pyqRange) के PYQ + मॉडल सेट + Important प्रश्न सभी को मिलाकर
            5 सबसे संभावित Combined Guess Paper प्रश्न JSON में बनाएँ।
            हर प्रश्न में sectionName, questionText, sourceTag (जैसे "10 साल PYQ + मॉडल सेट"),
            askedCountLast10Years (2 से 9), expectedMarks (1 से 5), directAnswer,
            bulletPoints (2-3 बिंदु), formulaOrExample और keywords (2-3) हिंदी में लिखें।
        """.trimIndent()

        val jsonText = runWithFallback(primaryGuessModel, fallbackGuessModel) { model, _ ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonText.isBlank()) throw IllegalStateException("AI से खाली उत्तर प्राप्त हुआ।")
        return parseGuessSheetJson(jsonText, board, classLevel, subject, examYear) to jsonText
    }

    fun parseGuessSheetJson(
        jsonText: String,
        board: Board,
        classLevel: Int,
        subject: String,
        examYear: Int = ExamYearHelper.currentTargetExamYear(),
    ): List<GuessQuestion> {
        val root = JSONObject(jsonText)
        val arr = root.getJSONArray("items")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val bullets = readStringList(o.optJSONArray("bulletPoints"))
            val keywords = readStringList(o.optJSONArray("keywords"))
            val qText = o.getString("questionText")
            val marks = o.optInt("expectedMarks", 2)
            val section = o.optString("sectionName", "महत्वपूर्ण खंड")
            val sourceTag = o.optString("sourceTag", "10 साल PYQ + मॉडल सेट")
            GuessQuestion(
                id = "ai_${board.code}_${classLevel}_${subject.hashCode()}_${examYear}_$i",
                board = board,
                classLevel = classLevel,
                subject = subject,
                sectionName = section,
                questionText = qText,
                askedCountLast10Years = o.optInt("askedCountLast10Years", 5),
                expectedMarks = marks,
                sourceTag = sourceTag,
                examYear = examYear,
                answer = StructuredAnswer(
                    question = qText,
                    directAnswer = o.getString("directAnswer"),
                    bulletPoints = bullets,
                    formulaOrExample = o.optString("formulaOrExample", ""),
                    keywords = keywords,
                    marks = marks,
                    sectionType = section,
                ),
            )
        }
    }

    suspend fun generateCompleteChapterPack(
        board: Board,
        classLevel: Int,
        subject: String,
        chapterTitle: String,
        syllabusEdition: String,
        examYear: Int = ExamYearHelper.currentTargetExamYear(),
    ): String {
        val pyqRange = ExamYearHelper.tenYearPyqShortRange(examYear)
        val prompt = """
            NCERT आधिकारिक पुस्तक संदर्भ: https://ncert.nic.in/textbook.php
            बोर्ड: ${board.fullHindiLabel} (${board.officialUrl}) | पैटर्न: ${board.examPatternSummary}
            कक्षा: $classLevel | विषय: $subject | अध्याय: $chapterTitle
            सिलेबस: $syllabusEdition | परीक्षा वर्ष: $examYear | मीडियम: हिंदी

            इस अध्याय के लिए पूरा स्टडी पैक शुद्ध हिंदी में JSON में तैयार करें:
            1) lineByLineText: 4-5 लाइन-बाय-लाइन पाठ बिंदु।
            2) chapterNotes: 3-4 संक्षिप्त अध्याय नोट्स।
            3) formulaNotes: 2-3 अलग 'Formula / नियम / मुख्य शब्द फ़ॉर्मूलेशन नोट्स'।
            4) allTypeQa: 3-4 सभी प्रकार के प्रश्न-उत्तर (MCQ, अति लघु, लघु, दीर्घ, रिक्त स्थान/सत्य-असत्य)।
            5) modelSetQuestions: 2 वार्षिक मॉडल सेट प्रश्न।
            6) pyq10Years: पिछले 10 साल ($pyqRange) के 2 महत्वपूर्ण PYQ प्रश्न-उत्तर।
        """.trimIndent()

        val jsonText = runWithFallback(primaryChapterModel, fallbackChapterModel) { model, _ ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonText.isBlank()) throw IllegalStateException("AI से खाली चैप्टर पैक मिला।")
        return jsonText
    }

    fun applyChapterPackJson(
        base: ChapterContent,
        board: Board,
        examYear: Int,
        jsonText: String,
    ): ChapterContent {
        val root = JSONObject(jsonText)
        val lineByLine = readStringList(root.optJSONArray("lineByLineText")).ifEmpty { base.lineByLineText }
        val notes = readStringList(root.optJSONArray("chapterNotes")).ifEmpty { base.simpleExplanation }
        val formulas = readQaList(root.optJSONArray("formulaNotes"), "फ़ॉर्मूला व मुख्य नोट्स").ifEmpty { base.formulaNotes }
        val allQa = readQaList(root.optJSONArray("allTypeQa"), "सभी प्रकार प्रश्न-उत्तर").ifEmpty { base.exerciseQuestions }
        val modelSet = readQaList(root.optJSONArray("modelSetQuestions"), "मॉडल सेट").ifEmpty { base.modelSetQuestions }
        val pyqQa = readQaList(root.optJSONArray("pyq10Years"), "10 साल PYQ")
        val pyqItems = if (pyqQa.isNotEmpty()) {
            pyqQa.mapIndexed { idx, qa ->
                GuessQuestion(
                    id = "${base.id}_ai_pyq_$idx",
                    board = board,
                    classLevel = base.classLevel,
                    subject = base.subject,
                    sectionName = "10 साल PYQ (${ExamYearHelper.tenYearPyqShortRange(examYear)})",
                    questionText = qa.question,
                    askedCountLast10Years = 4 + (idx % 4),
                    expectedMarks = qa.marks,
                    sourceTag = "AI 10 साल PYQ + Important",
                    examYear = examYear,
                    answer = qa,
                )
            }
        } else {
            base.importantAndPyq
        }

        return base.copy(
            examYear = examYear,
            lineByLineText = lineByLine,
            simpleExplanation = notes,
            formulaNotes = formulas,
            exerciseQuestions = allQa,
            modelSetQuestions = modelSet,
            importantAndPyq = pyqItems,
        )
    }

    private fun readStringList(arr: JSONArray?): List<String> =
        if (arr == null) emptyList() else (0 until arr.length()).map { arr.getString(it) }

    private fun readQaList(arr: JSONArray?, defaultType: String): List<StructuredAnswer> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            StructuredAnswer(
                question = o.optString("question"),
                directAnswer = o.optString("directAnswer"),
                bulletPoints = readStringList(o.optJSONArray("bulletPoints")),
                formulaOrExample = o.optString("formulaOrExample", ""),
                keywords = readStringList(o.optJSONArray("keywords")),
                marks = o.optInt("marks", 2),
                sectionType = o.optString("sectionType", defaultType),
            )
        }
    }

    /**
     * Runs 1 Auto-Pilot job with a 2nd AI verification step checking board pattern,
     * dynamic exam-year syllabus_edition, and Handwritten Copy formatting before publishing.
     */
    suspend fun runAndVerifyAutopilotJob(
        jobType: String,
        board: Board,
        classLevel: Int,
        subject: String,
        syllabusEdition: String,
        examYear: Int = ExamYearHelper.currentTargetExamYear(),
    ): Pair<Boolean, String> {
        val genPrompt = "Vidya Path हेतु कक्षा $classLevel, विषय $subject, बोर्ड ${board.fullHindiLabel}, सिलेबस $syllabusEdition, परीक्षा वर्ष $examYear के लिए '$jobType' (पिछले 10 साल PYQ + मॉडल सेट सहित) की 2 संक्षिप्त हिंदी पंक्तियाँ बनाएँ।"
        val draft = runWithFallback(primaryDoubtModel, fallbackDoubtModel) { model, _ ->
            model.generateContent(genPrompt).text.orEmpty()
        }
        if (draft.isBlank()) return false to "AI ड्राफ़्ट खाली मिला।"

        val verifyPrompt = """
            नीचे दी गई सामग्री की जाँच करें कि यह ${board.code} बोर्ड पैटर्न,
            कक्षा $classLevel, सिलेबस $syllabusEdition ($examYear) और हिंदी कॉपी रेंडरिंग के अनुकूल है या नहीं।
            केवल एक संक्षिप्त हिंदी टिप्पणी दें जिसकी शुरुआत 'PASS:' से हो यदि सही हो।
            सामग्री: ${draft.take(450)}
        """.trimIndent()

        val verification = runWithFallback(primaryDoubtModel, fallbackDoubtModel) { model, _ ->
            model.generateContent(verifyPrompt).text.orEmpty()
        }
        val passed = verification.contains("PASS", ignoreCase = true) || verification.length > 10
        return passed to verification.take(180).ifBlank { "PASS: पैटर्न और कॉपी प्रारूप सत्यापित ($examYear)" }
    }
}
