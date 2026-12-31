package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.configureAppCheck
import com.example.data.model.AppTab
import com.example.data.model.Board
import com.example.data.model.PlanPricing
import com.example.data.repository.NcertSeedCatalog
import com.example.ui.CopyNotesViewModel
import com.example.ui.components.UnlockChoiceDialog
import com.example.ui.screens.AppLaunchPanelScreen
import com.example.ui.screens.ChapterDetailScreen
import com.example.ui.screens.GuessSheetScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotesAndGuessScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PrivateTestResultScreen
import com.example.ui.screens.ProfileAndPlanScreen
import com.example.ui.screens.TestPlayerScreen
import com.example.ui.screens.TestsAndDoubtScreen
import com.example.ui.theme.BgPaper
import com.example.ui.theme.BrandInk
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CopyNotesTheme
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SoftInkTint

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE any UI, ViewModel, or Firebase call
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.parseColor("#FFFCEB"), Color.parseColor("#FFFCEB")),
            navigationBarStyle = SystemBarStyle.light(Color.parseColor("#FFFFFF"), Color.parseColor("#FFFFFF")),
        )

        setContent {
            CopyNotesTheme {
                CopyNotesApp()
            }
        }
    }
}

@Composable
private fun CopyNotesApp(vm: CopyNotesViewModel = viewModel()) {
    val profileLoaded by vm.profileLoaded.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val selectedSubject by vm.selectedSubject.collectAsStateWithLifecycle()
    val handwrittenMode by vm.handwrittenMode.collectAsStateWithLifecycle()
    val isPaidActive by vm.isPaidActive.collectAsStateWithLifecycle()
    val attempts by vm.testAttempts.collectAsStateWithLifecycle()
    val activeChapter by vm.activeChapter.collectAsStateWithLifecycle()
    val showGuessSheet by vm.showGuessSheet.collectAsStateWithLifecycle()
    val activeTest by vm.activeTest.collectAsStateWithLifecycle()
    val activeTestAnswers by vm.activeTestAnswers.collectAsStateWithLifecycle()
    val resultSheetTest by vm.resultSheetTest.collectAsStateWithLifecycle()
    val resultSheetAnswers by vm.resultSheetAnswers.collectAsStateWithLifecycle()
    val testsSubTab by vm.testsSubTab.collectAsStateWithLifecycle()
    val unlockRequest by vm.unlockRequest.collectAsStateWithLifecycle()
    val doubtState by vm.doubtState.collectAsStateWithLifecycle()
    val doubtCooldown by vm.doubtCooldownSeconds.collectAsStateWithLifecycle()
    val doubtHistory by vm.doubtHistory.collectAsStateWithLifecycle()
    val isGeneratingGuess by vm.isGeneratingGuess.collectAsStateWithLifecycle()
    val guessError by vm.guessError.collectAsStateWithLifecycle()
    val savedGuessSheets by vm.savedGuessSheets.collectAsStateWithLifecycle()
    val savedChapterPacks by vm.savedChapterPacks.collectAsStateWithLifecycle()
    val isGeneratingChapterPack by vm.isGeneratingChapterPack.collectAsStateWithLifecycle()
    val chapterPackError by vm.chapterPackError.collectAsStateWithLifecycle()
    val syllabusOverrides by vm.syllabusOverrides.collectAsStateWithLifecycle()
    val adUnlocks by vm.adUnlocks.collectAsStateWithLifecycle()
    val referralUnlocks by vm.referralUnlocks.collectAsStateWithLifecycle()
    val subscription by vm.subscription.collectAsStateWithLifecycle()
    val payments by vm.payments.collectAsStateWithLifecycle()
    val aiJobs by vm.aiJobs.collectAsStateWithLifecycle()
    val isRunningAutopilot by vm.isRunningAutopilot.collectAsStateWithLifecycle()
    val supabaseConfig by vm.supabaseConfig.collectAsStateWithLifecycle()
    val upiId by vm.upiId.collectAsStateWithLifecycle()
    val payNumber by vm.payNumber.collectAsStateWithLifecycle()
    val officialAppLink by vm.officialAppLink.collectAsStateWithLifecycle()
    val orderSeq by vm.orderSeq.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    var showAppPanel by rememberSaveable { mutableStateOf(true) }

    // Wait briefly until local Room profile check completes
    if (!profileLoaded) {
        Box(
            modifier = Modifier.fillMaxSize().background(BgPaper),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = BrandInk)
        }
        return
    }

    val currentProfile = profile
    if (showAppPanel) {
        AppLaunchPanelScreen(
            studyName = currentProfile?.studyName,
            onOpenApp = { targetTab ->
                vm.selectTab(targetTab)
                showAppPanel = false
            },
        )
        return
    }

    if (currentProfile == null) {
        OnboardingScreen(
            onRegister = { phone, realName, studyName, board, classLevel, onError ->
                vm.registerStudent(phone, realName, studyName, board, classLevel, onError)
            },
        )
        return
    }

    // Keep state reads reactive to Room flows
    @Suppress("UNUSED_EXPRESSION")
    syllabusOverrides
    @Suppress("UNUSED_EXPRESSION")
    adUnlocks
    @Suppress("UNUSED_EXPRESSION")
    referralUnlocks
    @Suppress("UNUSED_EXPRESSION")
    savedGuessSheets
    @Suppress("UNUSED_EXPRESSION")
    savedChapterPacks
    @Suppress("UNUSED_EXPRESSION")
    upiId
    @Suppress("UNUSED_EXPRESSION")
    payNumber
    @Suppress("UNUSED_EXPRESSION")
    orderSeq

    val edition = vm.effectiveSyllabusEdition(currentProfile.boardCode, currentProfile.classLevel)
    val board = Board.fromCode(currentProfile.boardCode)

    // Overlay sub-screens (full focus, zero popup ads, BackHandler supported)
    val resTest = resultSheetTest
    if (resTest != null) {
        PrivateTestResultScreen(
            test = resTest,
            studyNameSnapshot = currentProfile.studyName,
            answers = resultSheetAnswers,
            onContinueTest = {
                vm.closeResultSheet()
                vm.startOrResumeTest(resTest)
            },
            onBack = { vm.closeResultSheet() },
        )
        return
    }

    val playingTest = activeTest
    if (playingTest != null) {
        TestPlayerScreen(
            test = playingTest,
            answers = activeTestAnswers,
            onSelectMcq = { qId, optIdx -> vm.autoSaveMcqAnswer(playingTest, qId, optIdx) },
            onEditWritten = { qId, txt -> vm.autoSaveWrittenAnswer(playingTest, qId, txt) },
            onViewResultAnytime = { vm.openResultSheet(playingTest) },
            onBack = { vm.closeActiveTest() },
        )
        return
    }

    if (showGuessSheet) {
        val guessQuestions = vm.resolveGuessQuestions(board, currentProfile.classLevel, selectedSubject)
        GuessSheetScreen(
            board = board,
            classLevel = currentProfile.classLevel,
            subject = selectedSubject,
            questions = guessQuestions,
            handwrittenMode = handwrittenMode,
            isGenerating = isGeneratingGuess,
            errorMessage = guessError,
            onToggleHandwritten = { vm.toggleHandwrittenMode() },
            onGenerateAi = { vm.generateAiGuessSheet(selectedSubject) },
            onBack = { vm.closeGuessSheet() },
        )
        return
    }

    val openedChapter = activeChapter
    if (openedChapter != null) {
        val resolvedChapter = vm.resolveChapterContent(openedChapter)
        ChapterDetailScreen(
            chapter = resolvedChapter,
            syllabusEditionLabel = edition.labelHindi,
            handwrittenMode = handwrittenMode,
            isGeneratingPack = isGeneratingChapterPack,
            packError = chapterPackError,
            onToggleHandwritten = { vm.toggleHandwrittenMode() },
            onGenerateAiPack = { vm.generateAiChapterPack(openedChapter) },
            onBack = { vm.closeChapter() },
        )
        return
    }

    // Main 4-Tab Scaffold
    Scaffold(
        containerColor = BgPaper,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = BrandInk,
                    contentColor = CardSurface,
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = CardSurface,
                tonalElevation = 2.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = selectedTab == tab
                    val icon = when (tab) {
                        AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                        AppTab.NOTES -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
                        AppTab.TESTS_AI -> if (selected) Icons.Rounded.Quiz else Icons.Outlined.Quiz
                        AppTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { vm.selectTab(tab) },
                        icon = { Icon(icon, contentDescription = tab.labelHindi) },
                        label = { Text(tab.labelHindi, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrandInk,
                            selectedTextColor = BrandInk,
                            indicatorColor = SoftInkTint,
                            unselectedIconColor = MutedInk,
                            unselectedTextColor = MutedInk,
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BgPaper),
        ) {
            Crossfade(targetState = selectedTab, label = "tab_crossfade") { tab ->
                when (tab) {
                    AppTab.HOME -> HomeScreen(
                        profile = currentProfile,
                        edition = edition,
                        isPaidActive = isPaidActive,
                        attempts = attempts,
                        onNavigateTab = { vm.selectTab(it) },
                        onOpenGuessSheet = { vm.openGuessSheet() },
                        onOpenAiDoubt = {
                            vm.selectTestsSubTab(1)
                            vm.selectTab(AppTab.TESTS_AI)
                        },
                        onOpenFirstChapter = {
                            val first = NcertSeedCatalog.chaptersFor(currentProfile.classLevel, selectedSubject).firstOrNull()
                            if (first != null) vm.openChapter(first)
                        },
                        onViewTestResult = { vm.openResultSheet(it) },
                        onResumeTest = { vm.startOrResumeTest(it) },
                    )

                    AppTab.NOTES -> NotesAndGuessScreen(
                        profile = currentProfile,
                        edition = edition,
                        selectedSubject = selectedSubject,
                        isPaidActive = isPaidActive,
                        isUnlocked = { key, def -> vm.isItemUnlocked(key, def) },
                        remainingHours = { key -> vm.remainingAdUnlockHours(key) },
                        onSelectSubject = { vm.selectSubject(it) },
                        onOpenChapter = { vm.openChapter(it) },
                        onOpenGuessSheet = { vm.openGuessSheet() },
                        onUpgradeClick = { vm.selectTab(AppTab.PROFILE) },
                    )

                    AppTab.TESTS_AI -> TestsAndDoubtScreen(
                        profile = currentProfile,
                        edition = edition,
                        subTab = testsSubTab,
                        onSelectSubTab = { vm.selectTestsSubTab(it) },
                        attempts = attempts,
                        isUnlocked = { key, def -> vm.isItemUnlocked(key, def) },
                        onOpenTest = { vm.startOrResumeTest(it) },
                        onViewResult = { vm.openResultSheet(it) },
                        doubtState = doubtState,
                        doubtCooldownSeconds = doubtCooldown,
                        doubtHistory = doubtHistory,
                        onAskDoubt = { vm.askDoubt(it) },
                    )

                    AppTab.PROFILE -> ProfileAndPlanScreen(
                        profile = currentProfile,
                        isPaidActive = isPaidActive,
                        subscription = subscription,
                        payments = payments,
                        upiOrder = vm.currentUpiOrder(),
                        officialAppLink = officialAppLink,
                        aiJobs = aiJobs,
                        isRunningAutopilot = isRunningAutopilot,
                        supabaseConfig = supabaseConfig,
                        effectiveEdition = { b, c -> vm.effectiveSyllabusEdition(b, c) },
                        onUpdateProfile = { r, s, b, c -> vm.updateProfileNamesAndAcademic(r, s, b, c) },
                        onVerifyUtr = { utr, cb -> vm.verifyAndUnlockUpi(utr, cb) },
                        onAddReferral = { phone, cb -> vm.recordVerifiedReferral(phone, cb) },
                        onToggleSyllabusEdition = { b, c -> vm.toggleSyllabusEdition(b, c) },
                        onRunNextJob = { vm.runNextAutopilotJob() },
                        onQueueJob = { type -> vm.queueAutopilotJob(type) },
                        onSaveConfig = { u, num, link, url, key -> vm.saveExternalConfig(u, num, link, url, key) },
                    )
                }
            }
        }
    }

    // Unlock Choice Dialog for locked chapters/tests/guess sheets
    val req = unlockRequest
    if (req != null) {
        UnlockChoiceDialog(
            request = req,
            yearlyPrice = PlanPricing.priceForClass(currentProfile.classLevel),
            onWatchAdComplete = { vm.grantRewardedAdUnlock(req) },
            onOpenReferral = { vm.selectTab(AppTab.PROFILE) },
            onOpenPlan = { vm.selectTab(AppTab.PROFILE) },
            onDismiss = { vm.dismissUnlockDialog() },
        )
    }
}
