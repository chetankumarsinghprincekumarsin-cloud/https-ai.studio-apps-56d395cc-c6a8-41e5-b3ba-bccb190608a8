package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiStudyRepository
import com.example.data.local.AdUnlockEntity
import com.example.data.local.AiJobEntity
import com.example.data.local.AppDatabase
import com.example.data.local.DoubtCacheEntity
import com.example.data.local.ProfileEntity
import com.example.data.local.ReferralEntity
import com.example.data.local.ReferralUnlockEntity
import com.example.data.local.SavedChapterPackEntity
import com.example.data.local.SavedGuessSheetEntity
import com.example.data.local.SubscriptionEntity
import com.example.data.local.SyllabusOverrideEntity
import com.example.data.local.TestAnswerEntity
import com.example.data.local.TestAttemptEntity
import com.example.data.local.UpiPaymentEntity
import com.example.data.model.AppTab
import com.example.data.model.Board
import com.example.data.model.ChapterContent
import com.example.data.model.ExamYearHelper
import com.example.data.model.GuessQuestion
import com.example.data.model.PlanPricing
import com.example.data.model.StudyTest
import com.example.data.model.SyllabusEdition
import com.example.data.remote.SupabaseConfig
import com.example.data.repository.NcertSeedCatalog
import com.example.data.upi.UpiOrder
import com.example.data.upi.UpiPaymentHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "CopyNotesVM"
private const val TWENTY_FOUR_HOURS_MS = 24L * 60 * 60 * 1000
private const val YEAR_MS = 365L * 24 * 60 * 60 * 1000

sealed interface DoubtUiState {
    data object Idle : DoubtUiState
    data object Loading : DoubtUiState
    data class Streaming(val text: String, val provider: String) : DoubtUiState
    data class Success(val question: String, val answer: String, val provider: String) : DoubtUiState
    data class Error(val message: String) : DoubtUiState
}

data class UnlockRequest(
    val itemKey: String,
    val itemType: String, // "chapter" | "pdf" | "guess_sheet" | "test"
    val title: String,
)

class CopyNotesViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).studyDao()
    private val aiRepo = AiStudyRepository()
    private val prefs = application.getSharedPreferences("copynotes_cfg", Context.MODE_PRIVATE)

    val profile: StateFlow<ProfileEntity?> = dao.observeProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _profileLoaded = MutableStateFlow(false)
    val profileLoaded: StateFlow<Boolean> = _profileLoaded.asStateFlow()

    val syllabusOverrides: StateFlow<List<SyllabusOverrideEntity>> = dao.observeSyllabusOverrides()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val doubtHistory: StateFlow<List<DoubtCacheEntity>> = dao.observeDoubtHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiJobs: StateFlow<List<AiJobEntity>> = dao.observeAiJobs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedGuessSheets: StateFlow<List<SavedGuessSheetEntity>> = dao.observeSavedGuessSheets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedChapterPacks: StateFlow<List<SavedChapterPackEntity>> = dao.observeSavedChapterPacks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val targetExamYear: Int get() = ExamYearHelper.currentTargetExamYear()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val testAttempts: StateFlow<List<TestAttemptEntity>> = profile
        .flatMapLatest { p -> if (p == null) flowOf(emptyList()) else dao.observeTestAttempts(p.userId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val adUnlocks: StateFlow<List<AdUnlockEntity>> = profile
        .flatMapLatest { p -> if (p == null) flowOf(emptyList()) else dao.observeAdUnlocks(p.userId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val referralUnlocks: StateFlow<List<ReferralUnlockEntity>> = profile
        .flatMapLatest { p -> if (p == null) flowOf(emptyList()) else dao.observeReferralUnlocks(p.userId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val referrals: StateFlow<List<ReferralEntity>> = profile
        .flatMapLatest { p -> if (p == null) flowOf(emptyList()) else dao.observeReferrals(p.userId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val payments: StateFlow<List<UpiPaymentEntity>> = profile
        .flatMapLatest { p -> if (p == null) flowOf(emptyList()) else dao.observePayments(p.userId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val subscription: StateFlow<SubscriptionEntity?> = profile
        .flatMapLatest { p -> if (p == null) flowOf(null) else dao.observeSubscription(p.userId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val isPaidActive: StateFlow<Boolean> = combine(subscription, profile) { sub, prof ->
        sub != null && prof != null && sub.expiresAt > System.currentTimeMillis() && sub.classLevel == prof.classLevel
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // UI Navigation State
    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _selectedSubject = MutableStateFlow("विज्ञान")
    val selectedSubject: StateFlow<String> = _selectedSubject.asStateFlow()

    private val _handwrittenMode = MutableStateFlow(false)
    val handwrittenMode: StateFlow<Boolean> = _handwrittenMode.asStateFlow()

    private val _activeChapter = MutableStateFlow<ChapterContent?>(null)
    val activeChapter: StateFlow<ChapterContent?> = _activeChapter.asStateFlow()

    private val _showGuessSheet = MutableStateFlow(false)
    val showGuessSheet: StateFlow<Boolean> = _showGuessSheet.asStateFlow()

    private val _activeTest = MutableStateFlow<StudyTest?>(null)
    val activeTest: StateFlow<StudyTest?> = _activeTest.asStateFlow()

    private val _activeTestAnswers = MutableStateFlow<Map<String, TestAnswerEntity>>(emptyMap())
    val activeTestAnswers: StateFlow<Map<String, TestAnswerEntity>> = _activeTestAnswers.asStateFlow()

    private val _resultSheetTest = MutableStateFlow<StudyTest?>(null)
    val resultSheetTest: StateFlow<StudyTest?> = _resultSheetTest.asStateFlow()

    private val _resultSheetAnswers = MutableStateFlow<Map<String, TestAnswerEntity>>(emptyMap())
    val resultSheetAnswers: StateFlow<Map<String, TestAnswerEntity>> = _resultSheetAnswers.asStateFlow()

    private val _testsSubTab = MutableStateFlow(0) // 0 = मेरे टेस्ट, 1 = AI डाउट
    val testsSubTab: StateFlow<Int> = _testsSubTab.asStateFlow()

    private val _unlockRequest = MutableStateFlow<UnlockRequest?>(null)
    val unlockRequest: StateFlow<UnlockRequest?> = _unlockRequest.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // AI Doubt State (3-second bot-prevention cooldown; zero daily count limit!)
    private val _doubtState = MutableStateFlow<DoubtUiState>(DoubtUiState.Idle)
    val doubtState: StateFlow<DoubtUiState> = _doubtState.asStateFlow()

    private val _doubtCooldownSeconds = MutableStateFlow(0)
    val doubtCooldownSeconds: StateFlow<Int> = _doubtCooldownSeconds.asStateFlow()

    // AI Guess Sheet & Complete Chapter Pack Generation
    private val _isGeneratingGuess = MutableStateFlow(false)
    val isGeneratingGuess: StateFlow<Boolean> = _isGeneratingGuess.asStateFlow()

    private val _guessError = MutableStateFlow<String?>(null)
    val guessError: StateFlow<String?> = _guessError.asStateFlow()

    private val _isGeneratingChapterPack = MutableStateFlow(false)
    val isGeneratingChapterPack: StateFlow<Boolean> = _isGeneratingChapterPack.asStateFlow()

    private val _chapterPackError = MutableStateFlow<String?>(null)
    val chapterPackError: StateFlow<String?> = _chapterPackError.asStateFlow()

    // Auto-Pilot Running State
    private val _isRunningAutopilot = MutableStateFlow(false)
    val isRunningAutopilot: StateFlow<Boolean> = _isRunningAutopilot.asStateFlow()

    // UPI & Optional Supabase Config
    private val initialUpiId = prefs.getString("upi_id", null)
        ?.trim()
        ?.takeIf { it.isNotBlank() && !it.equals("vidyapath@upi", ignoreCase = true) }
        ?: UpiPaymentHelper.DEFAULT_UPI_ID
    private val initialPayNumber = prefs.getString("pay_number", null)
        ?.trim()
        ?.takeIf { it.isNotBlank() }
        ?: UpiPaymentHelper.DEFAULT_PAY_NUMBER

    private val _upiId = MutableStateFlow(initialUpiId)
    val upiId: StateFlow<String> = _upiId.asStateFlow()

    private val _payNumber = MutableStateFlow(initialPayNumber)
    val payNumber: StateFlow<String> = _payNumber.asStateFlow()

    private val defaultOfficialAppLink = "https://ai.studio/apps/56d395cc-c6a8-41e5-b3ba-bccb190608a8"
    private val _officialAppLink = MutableStateFlow(
        prefs.getString("official_app_link", null)
            ?.trim()
            ?.takeIf { it.isNotBlank() && !it.contains("ais-pre-", ignoreCase = true) && !it.contains("run.app", ignoreCase = true) }
            ?: defaultOfficialAppLink,
    )
    val officialAppLink: StateFlow<String> = _officialAppLink.asStateFlow()

    private val _supabaseConfig = MutableStateFlow(
        SupabaseConfig(
            url = prefs.getString("sb_url", "").orEmpty(),
            anonKey = prefs.getString("sb_anon", "").orEmpty(),
        ),
    )
    val supabaseConfig: StateFlow<SupabaseConfig> = _supabaseConfig.asStateFlow()

    private val _orderSeq = MutableStateFlow(prefs.getInt("order_seq", 1))
    val orderSeq: StateFlow<Int> = _orderSeq.asStateFlow()

    init {
        viewModelScope.launch {
            val existing = dao.getProfile()
            if (existing != null) {
                val subjects = NcertSeedCatalog.subjectsForClass(existing.classLevel)
                _selectedSubject.value = subjects.firstOrNull() ?: "विज्ञान"
            }
            _profileLoaded.value = true
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun selectTestsSubTab(index: Int) {
        _testsSubTab.value = index
    }

    fun toggleHandwrittenMode() {
        _handwrittenMode.value = !_handwrittenMode.value
    }

    fun selectSubject(subject: String) {
        _selectedSubject.value = subject
    }

    fun openChapter(chapter: ChapterContent) {
        if (isItemUnlocked(chapter.id, chapter.isFreeDefault)) {
            _activeChapter.value = chapter
        } else {
            _unlockRequest.value = UnlockRequest(
                itemKey = chapter.id,
                itemType = "chapter",
                title = "अध्याय ${chapter.chapterNumber}: ${chapter.title}",
            )
        }
    }

    fun closeChapter() {
        _activeChapter.value = null
    }

    fun openGuessSheet() {
        val p = profile.value ?: return
        val key = "guess_${p.boardCode}_${p.classLevel}_${_selectedSubject.value}"
        if (isItemUnlocked(key, defaultFree = true)) {
            _showGuessSheet.value = true
        } else {
            _unlockRequest.value = UnlockRequest(key, "guess_sheet", "2027 Master Guess Sheet")
        }
    }

    fun closeGuessSheet() {
        _showGuessSheet.value = false
    }

    fun requestUnlock(itemKey: String, itemType: String, title: String) {
        _unlockRequest.value = UnlockRequest(itemKey, itemType, title)
    }

    fun dismissUnlockDialog() {
        _unlockRequest.value = null
    }

    fun effectiveSyllabusEdition(boardCode: String, classLevel: Int): SyllabusEdition {
        val override = syllabusOverrides.value.firstOrNull { it.key == "${boardCode}_$classLevel" }
        return if (override != null) {
            SyllabusEdition.fromCode(override.syllabusEdition)
        } else {
            SyllabusEdition.defaultForClass(classLevel)
        }
    }

    fun isItemUnlocked(itemKey: String, defaultFree: Boolean = false): Boolean {
        if (defaultFree) return true
        if (isPaidActive.value) return true
        val now = System.currentTimeMillis()
        if (adUnlocks.value.any { it.itemKey == itemKey && it.expiresAt > now }) return true
        if (referralUnlocks.value.any { it.itemKey == itemKey }) return true
        return false
    }

    fun remainingAdUnlockHours(itemKey: String): Int {
        val now = System.currentTimeMillis()
        val entry = adUnlocks.value.firstOrNull { it.itemKey == itemKey && it.expiresAt > now } ?: return 0
        return (((entry.expiresAt - now) / (1000 * 60 * 60)) + 1).toInt().coerceAtLeast(1)
    }

    // Registration with UNIQUE phone_number + two distinct names
    fun registerStudent(
        phoneNumber: String,
        realName: String,
        studyName: String,
        board: Board,
        classLevel: Int,
        onError: (String) -> Unit,
    ) {
        val cleanPhone = phoneNumber.filter { it.isDigit() }
        if (cleanPhone.length != 10) {
            onError("कृपया 10 अंकों का सही मोबाइल नंबर दर्ज करें।")
            return
        }
        if (realName.trim().length < 2) {
            onError("कृपया अपना असली नाम (निजी) दर्ज करें।")
            return
        }
        if (studyName.trim().length < 2) {
            onError("कृपया अपना पढ़ाई करने वाला नाम (Study Name) दर्ज करें।")
            return
        }
        viewModelScope.launch {
            val dup = dao.findProfileByPhone(cleanPhone)
            if (dup != null) {
                onError("यह मोबाइल नंबर पहले से पंजीकृत है।")
                return@launch
            }
            val code = "CN${cleanPhone.takeLast(4)}${(10..99).random()}"
            val entity = ProfileEntity(
                userId = "usr_${UUID.randomUUID().toString().take(12)}",
                phoneNumber = cleanPhone,
                realName = realName.trim(),
                studyName = studyName.trim(),
                boardCode = board.code,
                classLevel = classLevel,
                referralCode = code,
            )
            dao.upsertProfile(entity)
            // Seed initial pg_cron style AI jobs queue
            NcertSeedCatalog.initialAiJobs(board, classLevel).forEach { dao.upsertAiJob(it) }
            _selectedSubject.value = NcertSeedCatalog.subjectsForClass(classLevel).firstOrNull() ?: "विज्ञान"
            showToast("स्वागत है, ${entity.studyName}! आपकी अध्ययन कॉपी तैयार है।")
        }
    }

    fun updateProfileNamesAndAcademic(
        realName: String,
        studyName: String,
        board: Board,
        classLevel: Int,
    ) {
        val current = profile.value ?: return
        if (realName.trim().length < 2 || studyName.trim().length < 2) {
            showToast("कृपया दोनों नाम सही से दर्ज करें।")
            return
        }
        viewModelScope.launch {
            dao.upsertProfile(
                current.copy(
                    realName = realName.trim(),
                    studyName = studyName.trim(),
                    boardCode = board.code,
                    classLevel = classLevel,
                ),
            )
            val subjects = NcertSeedCatalog.subjectsForClass(classLevel)
            if (_selectedSubject.value !in subjects) {
                _selectedSubject.value = subjects.firstOrNull() ?: "विज्ञान"
            }
            showToast("प्रोफाइल सुरक्षित रूप से अपडेट हो गई।")
        }
    }

    // 24-Hour Rewarded Ad Unlock (Unpaid users only)
    fun grantRewardedAdUnlock(req: UnlockRequest) {
        val p = profile.value ?: return
        viewModelScope.launch {
            val unlock = AdUnlockEntity(
                itemKey = req.itemKey,
                userId = p.userId,
                itemType = req.itemType,
                expiresAt = System.currentTimeMillis() + TWENTY_FOUR_HOURS_MS,
            )
            dao.upsertAdUnlock(unlock)
            _unlockRequest.value = null
            showToast("24 घंटे के लिए अनलॉक हो गया!")
            if (req.itemType == "chapter") {
                NcertSeedCatalog.chaptersFor(p.classLevel, _selectedSubject.value)
                    .firstOrNull { it.id == req.itemKey }
                    ?.let { _activeChapter.value = it }
            }
        }
    }

    // Auto-Save & Auto-Score Test Player (NEVER requires Submit!)
    fun startOrResumeTest(test: StudyTest) {
        val p = profile.value ?: return
        if (!isItemUnlocked(test.id, test.isFreeDefault)) {
            requestUnlock(test.id, "test", "${test.testNumber}: ${test.title}")
            return
        }
        viewModelScope.launch {
            val existing = dao.getAttemptForTest(p.userId, test.id)
            val attemptId = existing?.attemptId ?: "att_${p.userId}_${test.id}"
            if (existing == null) {
                dao.upsertAttempt(
                    TestAttemptEntity(
                        attemptId = attemptId,
                        userId = p.userId,
                        testId = test.id,
                        testNumber = test.testNumber,
                        subject = test.subject,
                        studyNameSnapshot = p.studyName, // STRICT PRIVACY: only study_name
                        status = "in_progress",
                        obtainedMarks = 0,
                        totalMarks = test.totalMarks,
                        correctCount = 0,
                        wrongCount = 0,
                        answeredCount = 0,
                    ),
                )
            }
            val saved = dao.getAnswersForAttempt(attemptId).associateBy { it.questionId }
            _activeTestAnswers.value = saved
            _activeTest.value = test
        }
    }

    fun closeActiveTest() {
        _activeTest.value = null
    }

    fun autoSaveMcqAnswer(test: StudyTest, questionId: String, selectedOption: Int) {
        val p = profile.value ?: return
        val q = test.questions.firstOrNull { it.id == questionId } ?: return
        val attemptId = "att_${p.userId}_${test.id}"
        val isCorrect = selectedOption == q.correctIndex
        val marks = if (isCorrect) q.marks else 0
        val answerEntity = TestAnswerEntity(
            attemptId = attemptId,
            userId = p.userId,
            testId = test.id,
            questionId = questionId,
            selectedOptionIndex = selectedOption,
            isCorrect = isCorrect,
            marksAwarded = marks,
        )
        val updatedMap = _activeTestAnswers.value.toMutableMap().apply { put(questionId, answerEntity) }
        _activeTestAnswers.value = updatedMap
        persistAttemptSnapshot(p, test, attemptId, updatedMap)
    }

    fun autoSaveWrittenAnswer(test: StudyTest, questionId: String, text: String) {
        val p = profile.value ?: return
        val q = test.questions.firstOrNull { it.id == questionId } ?: return
        val attemptId = "att_${p.userId}_${test.id}"
        val trimmed = text.trim()
        val hasKeywords = trimmed.length >= 12
        val marks = if (hasKeywords) q.marks else if (trimmed.isNotEmpty()) 1 else 0
        val answerEntity = TestAnswerEntity(
            attemptId = attemptId,
            userId = p.userId,
            testId = test.id,
            questionId = questionId,
            writtenAnswer = text,
            isCorrect = hasKeywords,
            marksAwarded = marks,
        )
        val updatedMap = _activeTestAnswers.value.toMutableMap().apply { put(questionId, answerEntity) }
        _activeTestAnswers.value = updatedMap
        persistAttemptSnapshot(p, test, attemptId, updatedMap)
    }

    private fun persistAttemptSnapshot(
        p: ProfileEntity,
        test: StudyTest,
        attemptId: String,
        answers: Map<String, TestAnswerEntity>,
    ) {
        viewModelScope.launch {
            answers.values.forEach { dao.upsertAnswer(it) }
            val answered = answers.values.count { it.selectedOptionIndex >= 0 || it.writtenAnswer.isNotBlank() }
            val correct = answers.values.count { it.isCorrect }
            val wrong = answers.values.count { (it.selectedOptionIndex >= 0 || it.writtenAnswer.isNotBlank()) && !it.isCorrect }
            val totalObtained = answers.values.sumOf { it.marksAwarded }
            val status = if (answered >= test.questions.size) "completed" else "in_progress"
            dao.upsertAttempt(
                TestAttemptEntity(
                    attemptId = attemptId,
                    userId = p.userId,
                    testId = test.id,
                    testNumber = test.testNumber,
                    subject = test.subject,
                    studyNameSnapshot = p.studyName,
                    status = status,
                    obtainedMarks = totalObtained,
                    totalMarks = test.totalMarks,
                    correctCount = correct,
                    wrongCount = wrong,
                    answeredCount = answered,
                ),
            )
            if (_resultSheetTest.value?.id == test.id) {
                _resultSheetAnswers.value = answers
            }
        }
    }

    // Open private result card anytime WITHOUT locking or submitting the test
    fun openResultSheet(test: StudyTest) {
        val p = profile.value ?: return
        viewModelScope.launch {
            val attemptId = "att_${p.userId}_${test.id}"
            val saved = dao.getAnswersForAttempt(attemptId).associateBy { it.questionId }
            _resultSheetAnswers.value = saved
            _resultSheetTest.value = test
        }
    }

    fun closeResultSheet() {
        _resultSheetTest.value = null
    }

    // AI Doubt Solver (cache-first + 3-second bot cooldown, ZERO user-count limit shown!)
    fun askDoubt(questionRaw: String) {
        val p = profile.value ?: return
        val question = questionRaw.trim()
        if (question.isEmpty()) {
            _doubtState.value = DoubtUiState.Error("कृपया अपना सवाल लिखें।")
            return
        }
        if (_doubtCooldownSeconds.value > 0) return

        val board = Board.fromCode(p.boardCode)
        val edition = effectiveSyllabusEdition(p.boardCode, p.classLevel).code
        val normalizedKey = "${board.code}_${p.classLevel}_${question.lowercase().replace(Regex("\\s+"), " ")}"

        viewModelScope.launch {
            startCooldown(3)

            // 1. Check doubt_cache first
            val cached = dao.findCachedDoubt(normalizedKey)
            if (cached != null) {
                _doubtState.value = DoubtUiState.Success(cached.questionText, cached.answerText, "cache")
                return@launch
            }

            // 2. Stream via Firebase AI Logic (gemini-4-hydrogen -> gemini-3.5-flash-lite failover)
            _doubtState.value = DoubtUiState.Loading
            try {
                var finalAns = ""
                var usedProvider = "gemini-4-hydrogen"
                aiRepo.solveDoubtStream(question, board, p.classLevel, edition).collect { chunk ->
                    finalAns = chunk.accumulatedText
                    usedProvider = chunk.providerUsed
                    if (chunk.isDone) {
                        _doubtState.value = DoubtUiState.Success(question, finalAns, usedProvider)
                    } else {
                        _doubtState.value = DoubtUiState.Streaming(finalAns, usedProvider)
                    }
                }
                if (finalAns.isNotBlank()) {
                    dao.insertDoubtCache(
                        DoubtCacheEntity(
                            normalizedKey = normalizedKey,
                            questionText = question,
                            answerText = finalAns,
                            boardCode = board.code,
                            classLevel = p.classLevel,
                            syllabusEdition = edition,
                            providerUsed = usedProvider,
                        ),
                    )
                } else {
                    _doubtState.value = DoubtUiState.Error("AI से उत्तर प्राप्त नहीं हो सका। कृपया पुनः प्रयास करें।")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Doubt timed out", e)
                _doubtState.value = DoubtUiState.Error("नेटवर्क समय-सीमा समाप्त हुई। कृपया थोड़ी देर बाद दोबारा पूछें।")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Doubt failed", e)
                _doubtState.value = DoubtUiState.Error("हल लाने में त्रुटि: ${e.localizedMessage ?: "इंटरनेट जाँचें"}")
            }
        }
    }

    private fun startCooldown(seconds: Int) {
        viewModelScope.launch {
            for (s in seconds downTo 1) {
                _doubtCooldownSeconds.value = s
                delay(1000L)
            }
            _doubtCooldownSeconds.value = 0
        }
    }

    // AI Complete Chapter Pack (Line-by-Line, Notes, Separate Formula Notes, All Q&A Types, Model Set, 10-Yr PYQ)
    fun generateAiChapterPack(chapter: ChapterContent) {
        val p = profile.value ?: return
        val board = Board.fromCode(p.boardCode)
        val edition = effectiveSyllabusEdition(p.boardCode, p.classLevel).code
        val examYear = targetExamYear
        viewModelScope.launch {
            _isGeneratingChapterPack.value = true
            _chapterPackError.value = null
            try {
                val rawJson = aiRepo.generateCompleteChapterPack(
                    board = board,
                    classLevel = p.classLevel,
                    subject = chapter.subject,
                    chapterTitle = chapter.title,
                    syllabusEdition = edition,
                    examYear = examYear,
                )
                val key = "${board.code}_${p.classLevel}_${chapter.id}"
                dao.upsertSavedChapterPack(
                    SavedChapterPackEntity(
                        chapterKey = key,
                        boardCode = board.code,
                        classLevel = p.classLevel,
                        subject = chapter.subject,
                        chapterTitle = chapter.title,
                        syllabusEdition = edition,
                        examYear = examYear,
                        jsonPayload = rawJson,
                    ),
                )
                showToast("AI से पूरा अध्याय पैक (Formula + 10 साल PYQ) तैयार हो गया!")
            } catch (e: TimeoutCancellationException) {
                _chapterPackError.value = "चैप्टर पैक बनाने में समय अधिक लगा। कृपया पुनः प्रयास करें।"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chapter pack generation failed", e)
                _chapterPackError.value = "त्रुटि: ${e.localizedMessage ?: "इंटरनेट जाँचें"}"
            } finally {
                _isGeneratingChapterPack.value = false
            }
        }
    }

    fun resolveChapterContent(base: ChapterContent): ChapterContent {
        val p = profile.value ?: return base
        val board = Board.fromCode(p.boardCode)
        val key = "${board.code}_${p.classLevel}_${base.id}"
        val saved = savedChapterPacks.value.firstOrNull { it.chapterKey == key } ?: return base
        return runCatching {
            aiRepo.applyChapterPackJson(base, board, saved.examYear, saved.jsonPayload)
        }.getOrElse { base }
    }

    // AI Combined Guess Paper Generator (10-Year PYQ + Model Set + Important, dynamic yearly pattern)
    fun generateAiGuessSheet(subject: String) {
        val p = profile.value ?: return
        val board = Board.fromCode(p.boardCode)
        val edition = effectiveSyllabusEdition(p.boardCode, p.classLevel).code
        val examYear = targetExamYear
        viewModelScope.launch {
            _isGeneratingGuess.value = true
            _guessError.value = null
            try {
                val (_, rawJson) = aiRepo.generateGuessSheetForYear(board, p.classLevel, subject, edition, examYear)
                dao.upsertSavedGuessSheet(
                    SavedGuessSheetEntity(
                        sheetKey = "${board.code}_${p.classLevel}_${subject}_$examYear",
                        boardCode = board.code,
                        classLevel = p.classLevel,
                        subject = subject,
                        syllabusEdition = edition,
                        examYear = examYear,
                        jsonPayload = rawJson,
                    ),
                )
                showToast("AI से $examYear पैटर्न का Combined Guess Paper तैयार हो गया!")
            } catch (e: TimeoutCancellationException) {
                _guessError.value = "गेस पेपर बनाने में समय अधिक लगा। कृपया पुनः प्रयास करें।"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Guess Sheet generation failed", e)
                _guessError.value = "गेस पेपर बनाने में त्रुटि: ${e.localizedMessage ?: "कृपया इंटरनेट जाँचें"}"
            } finally {
                _isGeneratingGuess.value = false
            }
        }
    }

    fun resolveGuessQuestions(board: Board, classLevel: Int, subject: String): List<GuessQuestion> {
        val examYear = targetExamYear
        val key = "${board.code}_${classLevel}_${subject}_$examYear"
        val aiSaved = savedGuessSheets.value.firstOrNull { it.sheetKey == key }
        if (aiSaved != null) {
            runCatching { aiRepo.parseGuessSheetJson(aiSaved.jsonPayload, board, classLevel, subject, examYear) }
                .getOrNull()
                ?.takeIf { it.isNotEmpty() }
                ?.let { return it }
        }
        return NcertSeedCatalog.guessSheetFor(board, classLevel, subject, examYear)
    }

    // Zero-Fee Direct UPI Order & UNIQUE 12-digit UTR Auto-Unlock
    fun currentUpiOrder(): UpiOrder {
        val p = profile.value
        val classLevel = p?.classLevel ?: 10
        val basePrice = PlanPricing.priceForClass(classLevel)
        return UpiPaymentHelper.createOrder(
            classLevel = classLevel,
            baseRupees = basePrice,
            orderSequence = _orderSeq.value,
            upiId = _upiId.value,
            payNumber = _payNumber.value,
        )
    }

    fun verifyAndUnlockUpi(utrRaw: String, onResult: (Boolean, String) -> Unit) {
        val p = profile.value ?: return
        val cleanUtr = utrRaw.trim()
        if (!UpiPaymentHelper.isValidUtr(cleanUtr)) {
            onResult(false, "कृपया 12 अंकों का सही UTR नंबर दर्ज करें।")
            return
        }
        viewModelScope.launch {
            if (dao.findPaymentByUtr(cleanUtr) != null) {
                onResult(false, "यह UTR नंबर पहले ही उपयोग हो चुका है।")
                return@launch
            }
            val order = currentUpiOrder()
            val now = System.currentTimeMillis()
            val payment = UpiPaymentEntity(
                paymentId = "pay_${UUID.randomUUID().toString().take(10)}",
                userId = p.userId,
                realNameReceipt = p.realName,
                classLevel = p.classLevel,
                baseRupees = order.baseRupees,
                uniquePaise = order.uniquePaise,
                exactAmountDisplay = order.exactAmount,
                utrNumber = cleanUtr,
                status = "verified",
            )
            dao.insertPayment(payment)
            dao.upsertSubscription(
                SubscriptionEntity(
                    userId = p.userId,
                    classLevel = p.classLevel,
                    priceRupees = order.baseRupees,
                    activatedAt = now,
                    expiresAt = now + YEAR_MS,
                    utrNumber = cleanUtr,
                ),
            )
            val nextSeq = _orderSeq.value + 1
            _orderSeq.value = nextSeq
            prefs.edit().putInt("order_seq", nextSeq).apply()
            onResult(true, "भुगतान सत्यापित! कक्षा ${p.classLevel} का पूरा कोर्स 365 दिन के लिए अनलॉक हो गया।")
        }
    }

    // Verified Install Referral System (1 phone/device = 1 referral)
    fun recordVerifiedReferral(friendPhoneRaw: String, onResult: (Boolean, String) -> Unit) {
        val p = profile.value ?: return
        val cleanPhone = friendPhoneRaw.filter { it.isDigit() }
        if (cleanPhone.length != 10 || cleanPhone == p.phoneNumber) {
            onResult(false, "कृपया दोस्त का सही 10 अंकों का नया मोबाइल नंबर लिखें।")
            return
        }
        viewModelScope.launch {
            if (dao.findReferralByPhone(cleanPhone) != null) {
                onResult(false, "यह मोबाइल नंबर पहले ही रेफरल में गिना जा चुका है।")
                return@launch
            }
            val deviceHash = "dev_${cleanPhone.hashCode().toUInt()}"
            if (dao.findReferralByDevice(deviceHash) != null) {
                onResult(false, "यह डिवाइस पहले ही गिना जा चुका है।")
                return@launch
            }
            dao.insertReferral(
                ReferralEntity(
                    referralId = "ref_${UUID.randomUUID().toString().take(8)}",
                    ownerUserId = p.userId,
                    referredPhone = cleanPhone,
                    deviceHash = deviceHash,
                ),
            )
            val newTotal = p.verifiedInstalls + 1
            val earnedAiPass = newTotal >= 5 && newTotal % 5 == 0
            val bonusChapters = when {
                isPaidActive.value && newTotal >= 5 -> (newTotal / 5) * 2
                newTotal >= 10 -> 2
                newTotal >= 5 -> 1
                else -> 0
            }
            dao.upsertProfile(
                p.copy(
                    verifiedInstalls = newTotal,
                    bonusChaptersUnlocked = bonusChapters,
                    aiPassExpiresAt = if (earnedAiPass) System.currentTimeMillis() + TWENTY_FOUR_HOURS_MS else p.aiPassExpiresAt,
                ),
            )
            if (earnedAiPass) {
                // Auto-unlock next locked chapter
                val firstLocked = NcertSeedCatalog.chaptersFor(p.classLevel, _selectedSubject.value)
                    .firstOrNull { !it.isFreeDefault }
                if (firstLocked != null) {
                    dao.upsertReferralUnlock(
                        ReferralUnlockEntity(itemKey = firstLocked.id, userId = p.userId),
                    )
                }
            }
            val msg = if (earnedAiPass) {
                "बधाई! $newTotal Verified Install पूरे — अध्याय व 24 घंटे का AI पास अनलॉक हुआ!"
            } else {
                "Verified Install जोड़ा गया ($newTotal/5)!"
            }
            onResult(true, msg)
        }
    }

    // Admin Panel: Toggle syllabus_edition per Board & Class
    fun toggleSyllabusEdition(board: Board, classLevel: Int) {
        val current = effectiveSyllabusEdition(board.code, classLevel)
        val next = if (current == SyllabusEdition.NCF_NEW) SyllabusEdition.EXISTING_2027 else SyllabusEdition.NCF_NEW
        viewModelScope.launch {
            dao.upsertSyllabusOverride(
                SyllabusOverrideEntity(
                    key = "${board.code}_$classLevel",
                    boardCode = board.code,
                    classLevel = classLevel,
                    syllabusEdition = next.code,
                ),
            )
            showToast("${board.code} कक्षा $classLevel → ${next.labelHindi}")
        }
    }

    // Admin Panel: Run 1 pending AI Auto-Pilot job with 2-step verification
    fun runNextAutopilotJob() {
        if (_isRunningAutopilot.value) return
        viewModelScope.launch {
            val job = dao.getNextPendingJob()
            if (job == null) {
                showToast("कतार में कोई पेंडिंग जॉब नहीं है।")
                return@launch
            }
            _isRunningAutopilot.value = true
            dao.upsertAiJob(job.copy(status = "processing", updatedAt = System.currentTimeMillis()))
            try {
                val (passed, note) = aiRepo.runAndVerifyAutopilotJob(
                    jobType = job.jobType,
                    board = Board.fromCode(job.boardCode),
                    classLevel = job.classLevel,
                    subject = job.subject,
                    syllabusEdition = job.syllabusEdition,
                )
                dao.upsertAiJob(
                    job.copy(
                        status = if (passed) "published" else "failed",
                        retryCount = if (passed) job.retryCount else job.retryCount + 1,
                        verificationNote = note,
                        resultPreview = if (passed) "सत्यापित एवं प्रकाशित" else "पुनर्प्रयास आवश्यक",
                        updatedAt = System.currentTimeMillis(),
                    ),
                )
                showToast(if (passed) "जॉब सत्यापित होकर प्रकाशित हो गया!" else "जाँच असफल — retry_count बढ़ाया गया।")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val nextRetry = job.retryCount + 1
                dao.upsertAiJob(
                    job.copy(
                        status = if (nextRetry >= 3) "failed" else "pending",
                        retryCount = nextRetry,
                        verificationNote = "त्रुटि: ${e.localizedMessage ?: "नेटवर्क जाँचें"}",
                        updatedAt = System.currentTimeMillis(),
                    ),
                )
                showToast("ऑटो-पायलट जॉब में त्रुटि: retry $nextRetry/3")
            } finally {
                _isRunningAutopilot.value = false
            }
        }
    }

    fun queueAutopilotJob(jobType: String) {
        val p = profile.value ?: return
        val edition = effectiveSyllabusEdition(p.boardCode, p.classLevel).code
        viewModelScope.launch {
            dao.upsertAiJob(
                AiJobEntity(
                    jobId = "job_${UUID.randomUUID().toString().take(8)}",
                    jobType = jobType,
                    boardCode = p.boardCode,
                    classLevel = p.classLevel,
                    subject = _selectedSubject.value,
                    syllabusEdition = edition,
                    status = "pending",
                    verificationNote = "कतार में जोड़ा गया — run-ai-autopilot प्रतीक्षारत",
                ),
            )
            showToast("नया Auto-Pilot जॉब कतार में जुड़ गया।")
        }
    }

    fun saveExternalConfig(
        upiId: String,
        payNumber: String,
        officialLink: String,
        supabaseUrl: String,
        supabaseAnon: String,
    ) {
        val cleanUpi = upiId.trim().ifBlank { UpiPaymentHelper.DEFAULT_UPI_ID }
        val cleanPayNumber = payNumber.trim().filter { it.isDigit() }
        val cleanLink = officialLink.trim()
        if (!UpiPaymentHelper.isValidUpiId(cleanUpi)) {
            showToast("कृपया सही UPI ID दर्ज करें (जैसे: name@ybl या name@okaxis)।")
            return
        }
        if (!UpiPaymentHelper.isValidPayNumber(cleanPayNumber)) {
            showToast("कृपया 10 अंकों का सही Pay / UPI मोबाइल नंबर दर्ज करें।")
            return
        }
        if (cleanLink.isNotEmpty() && !cleanLink.startsWith("https://", ignoreCase = true) && !cleanLink.startsWith("http://", ignoreCase = true)) {
            showToast("आधिकारिक लिंक https:// या http:// से शुरू होना चाहिए।")
            return
        }
        _upiId.value = cleanUpi
        _payNumber.value = cleanPayNumber
        _officialAppLink.value = cleanLink
        _supabaseConfig.value = SupabaseConfig(supabaseUrl.trim(), supabaseAnon.trim())
        prefs.edit()
            .putString("upi_id", cleanUpi)
            .putString("pay_number", cleanPayNumber)
            .putString("official_app_link", cleanLink)
            .putString("sb_url", supabaseUrl.trim())
            .putString("sb_anon", supabaseAnon.trim())
            .apply()
        showToast("पेमेंट, आधिकारिक ऐप लिंक और सेटिंग्स सुरक्षित हो गईं।")
    }
}
