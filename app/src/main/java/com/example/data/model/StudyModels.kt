package com.example.data.model

import java.util.Calendar

/**
 * Automatically computes the upcoming board exam year (e.g. 2027 in late 2026,
 * rolling to 2028 after March 2027) so Guess Papers & Model Sets stay aligned every year.
 */
object ExamYearHelper {
    fun currentTargetExamYear(): Int {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) // 0-indexed (0 = Jan, 2 = Mar)
        return if (month >= Calendar.APRIL) year + 1 else year
    }

    fun tenYearPyqRangeLabel(examYear: Int = currentTargetExamYear()): String {
        val endYear = examYear - 1
        val startYear = endYear - 9
        return "$startYear–$endYear (पिछले 10 साल)"
    }

    fun tenYearPyqShortRange(examYear: Int = currentTargetExamYear()): String {
        val endYear = examYear - 1
        val startYear = endYear - 9
        return "$startYear–$endYear"
    }
}

data class OfficialPortal(
    val id: String,
    val titleHindi: String,
    val subtitle: String,
    val url: String,
    val boardCode: String? = null,
)

val OfficialStudyPortals = listOf(
    OfficialPortal(
        id = "ncert_books",
        titleHindi = "NCERT आधिकारिक किताबें (PDF)",
        subtitle = "कक्षा 1–12 हिंदी मीडियम Chapter-wise पुस्तकें",
        url = "https://ncert.nic.in/textbook.php",
        boardCode = null,
    ),
    OfficialPortal(
        id = "bseb_official",
        titleHindi = "Bihar Board (BSEB) पोर्टल",
        subtitle = "सिलेबस, मॉडल पेपर और परीक्षा अपडेट",
        url = "https://biharboardonline.bihar.gov.in",
        boardCode = "BSEB",
    ),
    OfficialPortal(
        id = "upmsp_official",
        titleHindi = "UP Board (UPMSP) पोर्टल",
        subtitle = "आधिकारिक पाठ्यक्रम व प्रश्नपत्र प्रारूप",
        url = "https://upmsp.edu.in",
        boardCode = "UPMSP",
    ),
    OfficialPortal(
        id = "mpbse_official",
        titleHindi = "MP Board (MPBSE) पोर्टल",
        subtitle = "ब्लूप्रिंट, मॉडल सेट और पिछले वर्ष के पेपर",
        url = "https://www.mpbse.nic.in",
        boardCode = "MPBSE",
    ),
)

enum class Board(
    val code: String,
    val shortLabel: String,
    val fullHindiLabel: String,
    val examPatternSummary: String,
    val officialUrl: String,
) {
    BSEB(
        code = "BSEB",
        shortLabel = "बिहार बोर्ड",
        fullHindiLabel = "Bihar Board (BSEB)",
        examPatternSummary = "50% Objective (MCQ) + 50% Subjective (लघु व दीर्घ उत्तरीय)",
        officialUrl = "https://biharboardonline.bihar.gov.in",
    ),
    UPMSP(
        code = "UPMSP",
        shortLabel = "यूपी बोर्ड",
        fullHindiLabel = "UP Board (UPMSP)",
        examPatternSummary = "Objective (OMR MCQ) + वर्णनात्मक खंड (जारी वार्षिक प्रारूप)",
        officialUrl = "https://upmsp.edu.in",
    ),
    MPBSE(
        code = "MPBSE",
        shortLabel = "एमपी बोर्ड",
        fullHindiLabel = "MP Board (MPBSE)",
        examPatternSummary = "रिक्त स्थान, सही जोड़ी, सत्य/असत्य, एक वाक्य, अति लघु, लघु व दीर्घ उत्तरीय",
        officialUrl = "https://www.mpbse.nic.in",
    );

    companion object {
        fun fromCode(code: String): Board = entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: BSEB
    }
}

enum class SyllabusEdition(val code: String, val labelHindi: String) {
    NCF_NEW("ncf_new", "NCF-SE नई किताब (2023)"),
    EXISTING_2027("existing_2027", "मौजूदा NCERT (वार्षिक पैटर्न)");

    companion object {
        fun defaultForClass(classLevel: Int): SyllabusEdition =
            if (classLevel in 5..9) NCF_NEW else EXISTING_2027

        fun fromCode(code: String): SyllabusEdition =
            entries.firstOrNull { it.code == code } ?: EXISTING_2027
    }
}

enum class PlanPricing(val classRangeLabel: String, val priceRupees: Int) {
    JUNIOR("कक्षा 5 से 9", 99),
    CLASS_10("कक्षा 10 व 11", 199),
    CLASS_12("कक्षा 12", 299);

    companion object {
        fun priceForClass(classLevel: Int): Int = when {
            classLevel <= 9 -> 99
            classLevel == 12 -> 299
            else -> 199
        }
    }
}

data class StructuredAnswer(
    val question: String,
    val directAnswer: String,
    val bulletPoints: List<String>,
    val formulaOrExample: String = "",
    val keywords: List<String> = emptyList(),
    val marks: Int = 2,
    val sectionType: String = "लघु उत्तरीय",
)

data class ChapterContent(
    val id: String,
    val classLevel: Int,
    val subject: String,
    val chapterNumber: Int,
    val title: String,
    val subtitle: String,
    val isFreeDefault: Boolean,
    val medium: String = "hi",
    val examYear: Int = ExamYearHelper.currentTargetExamYear(),
    val lineByLineText: List<String>,
    val simpleExplanation: List<String>,
    val formulaNotes: List<StructuredAnswer> = emptyList(),
    val intextQuestions: List<StructuredAnswer>,
    val exerciseQuestions: List<StructuredAnswer>,
    val modelSetQuestions: List<StructuredAnswer>,
    val importantAndPyq: List<GuessQuestion>,
)

data class GuessQuestion(
    val id: String,
    val board: Board,
    val classLevel: Int,
    val subject: String,
    val sectionName: String,
    val questionText: String,
    val askedCountLast10Years: Int,
    val expectedMarks: Int,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = -1,
    val answer: StructuredAnswer,
    val sourceTag: String = "10 साल PYQ + मॉडल सेट",
    val medium: String = "hi",
    val examYear: Int = ExamYearHelper.currentTargetExamYear(),
) {
    // Convenience alias kept for concise UI readability
    val askedCount2021To2026: Int get() = askedCountLast10Years
}

enum class TestKind(val code: String, val labelHindi: String) {
    CHAPTER("chapter_test", "अध्याय टेस्ट"),
    MONTHLY("monthly_test", "मंथली टेस्ट"),
    ANNUAL("annual_test", "एनुअल टेस्ट");
}

data class TestQuestion(
    val id: String,
    val prompt: String,
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val isWritten: Boolean = false,
    val referenceAnswer: String = "",
    val marks: Int = 1,
    val explanationHindi: String,
)

data class StudyTest(
    val id: String,
    val testNumber: String,
    val title: String,
    val subject: String,
    val classLevel: Int,
    val board: Board,
    val kind: TestKind,
    val monthLabel: String,
    val isFreeDefault: Boolean = true,
    val medium: String = "hi",
    val examYear: Int = ExamYearHelper.currentTargetExamYear(),
    val questions: List<TestQuestion>,
) {
    val totalMarks: Int get() = questions.sumOf { it.marks }
}

data class PdfSection(
    val heading: String,
    val items: List<StructuredAnswer>,
)

enum class AppTab(val index: Int, val labelHindi: String) {
    HOME(0, "होम"),
    NOTES(1, "नोट्स व गेस"),
    TESTS_AI(2, "टेस्ट व AI"),
    PROFILE(3, "प्रोफाइल व प्लान"),
}

data class ReferralSlab(
    val requiredInstalls: Int,
    val rewardTitle: String,
    val rewardDetail: String,
    val forPaid: Boolean,
)

val UnpaidReferralSlabs = listOf(
    ReferralSlab(5, "1 पूरा अध्याय + 24 घंटे AI पास", "Line-by-Line पाठ, नोट्स, Formula शीट, PDF, मॉडल सेट, 10 साल PYQ, गेस पेपर व टेस्ट", false),
    ReferralSlab(10, "2 पूरे अध्याय अनलॉक", "आपकी पसंद के 2 अतिरिक्त अध्याय पूरी तरह खुलेंगे", false),
    ReferralSlab(50, "बड़ा बोनस स्लैब", "पूरे विषय का गेस बंडल व विशेष वार्षिक छूट", false),
)

val PaidReferralSlabs = listOf(
    ReferralSlab(5, "2–3 एक्स्ट्रा अध्याय बंडल", "Paid छात्र के लिए विशेष अतिरिक्त अध्याय व बोर्ड मॉडल सेट रिवॉर्ड", true),
    ReferralSlab(15, "सुपर रिविज़न किट", "कंबाइंड गेस पेपर का प्रिंट-रेडी हैंडरिटन PDF पैक", true),
)
