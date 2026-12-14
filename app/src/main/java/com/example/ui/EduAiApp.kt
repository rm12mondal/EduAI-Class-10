package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.ai.OnlineAiConfigState
import com.example.data.branding.AppBrandingManager
import com.example.data.security.BiometricUnlockHelper
import com.example.model.AppBrandingUiState
import com.example.model.AppLockUiState
import com.example.model.AppTab
import com.example.model.ChatSection
import com.example.model.DailyPlannerUiState
import com.example.model.GamificationUiState
import com.example.model.PocketBookCategory
import com.example.model.SpacedRevisionUiState
import com.example.model.WbbseSubject
import com.example.ui.backup.RecoveryKeyBackupScreen
import com.example.ui.branding.BrandedSplashOverlay
import com.example.ui.branding.LocalAppBranding
import com.example.ui.branding.ResolvedAppBranding
import com.example.ui.chat.ChatScreen
import com.example.ui.crafting.CraftingScreen
import com.example.ui.deeplearning.DeepLearningScreen
import com.example.ui.exam.ExamScreen
import com.example.ui.exam.ExamVaultScreen
import com.example.ui.exam.OnlineExamStudioScreen
import com.example.ui.exam.ShortMasterScreen
import com.example.ui.exam.TenYearsExamScreen
import com.example.ui.extras.AudioRevisionPlayerModal
import com.example.ui.extras.DailyPlannerSheetDialog
import com.example.ui.extras.InteractiveMapBoardScreen
import com.example.ui.extras.RapidFireScreen
import com.example.ui.hub.FloatingDActionHub
import com.example.ui.hub.VisualMindMapModal
import com.example.ui.iq.IqStudioScreen
import com.example.ui.learning.DateStudyHubScreen
import com.example.ui.learning.DateStudySelectionDialog
import com.example.ui.common.PixelArtToolIcon
import com.example.ui.common.PixelToolIcon
import com.example.ui.learning.FastLearningScreen
import com.example.ui.learning.SmartLearningScreen
import com.example.ui.learning.StepByStepMemoryScreen
import com.example.ui.master.AiVivaOralScreen
import com.example.ui.master.BoardExaminerScreen
import com.example.ui.master.BrahmastramScreen
import com.example.ui.master.ConfusionCleanerScreen
import com.example.ui.master.DiagramLabellingScreen
import com.example.ui.master.FeynmanModeScreen
import com.example.ui.master.LanguageLabScreen
import com.example.ui.master.MathMensurationSolverScreen
import com.example.ui.master.PdfExportDialog
import com.example.ui.master.PocketBookScreen
import com.example.ui.master.SavedPdfLibraryScreen
import com.example.ui.master.WritingStudioScreen
import com.example.ui.master.HundredSetScreen
import com.example.ui.model.ModelManagerScreen
import com.example.ui.reading.ReadingLearningScreen
import com.example.ui.security.AppLockScreen
import com.example.ui.subjects.SubjectsScreen
import com.example.ui.theme.DarkSlateCard
import com.example.ui.theme.DeepNavyBackground
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.OffWhiteText
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.topper.TopperScreen
import com.example.ui.vault.SubjectMediaVaultScreen
import com.example.viewmodel.EduAiUiState
import com.example.viewmodel.EduAiViewModel
import com.example.viewmodel.TopperUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val pixelIcon: PixelToolIcon,
    val testTag: String
)

private val appDestinations = listOf(
    NavDestination(
        tab = AppTab.CHAT,
        labelRes = R.string.nav_chat,
        pixelIcon = PixelToolIcon.CHAT_TUTOR,
        testTag = "nav_tab_chat"
    ),
    NavDestination(
        tab = AppTab.SUBJECTS,
        labelRes = R.string.nav_subjects,
        pixelIcon = PixelToolIcon.SUBJECTS_LIBRARY,
        testTag = "nav_tab_subjects"
    ),
    NavDestination(
        tab = AppTab.EXAMS,
        labelRes = R.string.nav_exams,
        pixelIcon = PixelToolIcon.EXAMS_QUIZ,
        testTag = "nav_tab_exams"
    ),
    NavDestination(
        tab = AppTab.TOPPER,
        labelRes = R.string.nav_topper,
        pixelIcon = PixelToolIcon.TOPPER_CROWN,
        testTag = "nav_tab_topper"
    ),
    NavDestination(
        tab = AppTab.MODEL_HUB,
        labelRes = R.string.nav_model,
        pixelIcon = PixelToolIcon.MODEL_HUB_SETTINGS,
        testTag = "nav_tab_model"
    )
)

@Composable
fun EduAiApp(
    viewModel: EduAiViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val topperState by viewModel.topperState.collectAsStateWithLifecycle()
    val smartLearningState by viewModel.smartLearningState.collectAsStateWithLifecycle()
    val plannerState by viewModel.plannerState.collectAsStateWithLifecycle()
    val mapBoardState by viewModel.mapBoardState.collectAsStateWithLifecycle()
    val rapidFireState by viewModel.rapidFireState.collectAsStateWithLifecycle()
    val audioRevisionState by viewModel.audioRevisionState.collectAsStateWithLifecycle()
    val pdfState by viewModel.pdfState.collectAsStateWithLifecycle()
    val brahmastramState by viewModel.brahmastramState.collectAsStateWithLifecycle()
    val pocketBookState by viewModel.pocketBookState.collectAsStateWithLifecycle()
    val vivaState by viewModel.vivaState.collectAsStateWithLifecycle()
    val confusionState by viewModel.confusionState.collectAsStateWithLifecycle()
    val spacedRevisionState by viewModel.spacedRevisionState.collectAsStateWithLifecycle()
    val diagramLabState by viewModel.diagramLabState.collectAsStateWithLifecycle()
    val writingStudioState by viewModel.writingStudioState.collectAsStateWithLifecycle()
    val languageLabState by viewModel.languageLabState.collectAsStateWithLifecycle()
    val mathSolverState by viewModel.mathSolverState.collectAsStateWithLifecycle()
    val feynmanState by viewModel.feynmanState.collectAsStateWithLifecycle()
    val boardExaminerState by viewModel.boardExaminerState.collectAsStateWithLifecycle()
    val backupStatusMessage by viewModel.backupStatusMessage.collectAsStateWithLifecycle()
    val mindMapTree by viewModel.mindMapTree.collectAsStateWithLifecycle()
    val voiceInjectedText by viewModel.voiceInjectedText.collectAsStateWithLifecycle()
    val fastLearningState by viewModel.fastLearningState.collectAsStateWithLifecycle()
    val allBrahmastramProgress by viewModel.allBrahmastramProgress.collectAsStateWithLifecycle()
    val brahmastramChatState by viewModel.brahmastramChatState.collectAsStateWithLifecycle()
    val mindMapChatState by viewModel.mindMapChatState.collectAsStateWithLifecycle()
    val fastLearningChatState by viewModel.fastLearningChatState.collectAsStateWithLifecycle()
    val stepByStepMemoryState by viewModel.stepByStepMemoryState.collectAsStateWithLifecycle()
    val stepByStepMemoryChatState by viewModel.stepByStepMemoryChatState.collectAsStateWithLifecycle()
    val mediaVaultState by viewModel.mediaVaultState.collectAsStateWithLifecycle()
    val recoveryState by viewModel.recoveryState.collectAsStateWithLifecycle()
    val brandingState by viewModel.brandingState.collectAsStateWithLifecycle()
    val appLockState by viewModel.appLockState.collectAsStateWithLifecycle()
    val dateStudyState by viewModel.dateStudyState.collectAsStateWithLifecycle()
    val dateStudyChatState by viewModel.dateStudyChatState.collectAsStateWithLifecycle()
    val shortMasterState by viewModel.shortMasterState.collectAsStateWithLifecycle()
    val craftingState by viewModel.craftingState.collectAsStateWithLifecycle()
    val onlineExamStudioState by viewModel.onlineExamStudioState.collectAsStateWithLifecycle()
    val readingLearningState by viewModel.readingLearningState.collectAsStateWithLifecycle()
    val readChapterKeys by viewModel.readChapterKeys.collectAsStateWithLifecycle()
    val tenYearsExamState by viewModel.tenYearsExamState.collectAsStateWithLifecycle()
    val gamificationState by viewModel.gamificationState.collectAsStateWithLifecycle()
    val onlineAiConfig by viewModel.onlineAiConfig.collectAsStateWithLifecycle()
    val personalAssistantState by viewModel.personalAssistantState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Decode custom gallery logo asynchronously on Dispatchers.IO with instant in-memory cache hit
    val customLogoBitmap by produceState<ImageBitmap?>(
        initialValue = AppBrandingManager.getCachedCustomLogoBitmap(brandingState.customLogoPath)?.asImageBitmap(),
        key1 = brandingState.customLogoPath,
        key2 = brandingState.logoVersion
    ) {
        value = AppBrandingManager.decodeCustomLogoBitmapAsync(brandingState.customLogoPath)?.asImageBitmap()
    }
    val resolvedBranding = remember(
        brandingState.effectiveAppTitle,
        brandingState.hasCustomTitle,
        customLogoBitmap,
        brandingState.activeDisguisePreset
    ) {
        ResolvedAppBranding(
            effectiveTitle = brandingState.effectiveAppTitle,
            hasCustomTitle = brandingState.hasCustomTitle,
            customLogoBitmap = customLogoBitmap,
            activePreset = brandingState.activeDisguisePreset
        )
    }

    // Sync Android Recent Apps task switcher title & icon off the main thread
    LaunchedEffect(
        brandingState.effectiveAppTitle,
        brandingState.customLogoPath,
        brandingState.logoVersion,
        brandingState.activeDisguisePreset
    ) {
        val activity = BiometricUnlockHelper.findFragmentActivity(context)
        if (activity != null) {
            AppBrandingManager.applyTaskDescriptionAsync(
                activity = activity,
                effectiveTitle = brandingState.effectiveAppTitle,
                customLogoPath = brandingState.customLogoPath,
                preset = brandingState.activeDisguisePreset
            )
        }
    }

    // Enforce App Lock every time the Activity starts / resumes from background (ON_START)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                viewModel.onActivityStarted()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Ultra-fast startup transition (<400ms) showing custom logo & title without artificial lag
    var showLaunchSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(220L)
        showLaunchSplash = false
    }

    val hasFullScreenOverlay = dateStudyState.isWorkspaceOpen ||
        mediaVaultState.isOpen ||
        recoveryState.isOpen ||
        stepByStepMemoryState.isOpen ||
        fastLearningState.isOpen ||
        smartLearningState.isOpen ||
        mapBoardState.isOpen ||
        rapidFireState.isOpen ||
        audioRevisionState.isOpen ||
        pdfState.isOpen ||
        brahmastramState.isOpen ||
        pocketBookState.isOpen ||
        vivaState.isOpen ||
        confusionState.isOpen ||
        diagramLabState.isOpen ||
        writingStudioState.isOpen ||
        languageLabState.isOpen ||
        mathSolverState.isOpen ||
        feynmanState.isOpen ||
        boardExaminerState.isOpen ||
        shortMasterState.isOpen ||
        craftingState.isOpen ||
        onlineExamStudioState.isOpen ||
        readingLearningState.isOpen ||
        tenYearsExamState.isOpen ||
        uiState.isHundredSetOpen ||
        uiState.isExamVaultOpen ||
        uiState.isIqStudioOpen ||
        uiState.isDeepLearningOpen

    LaunchedEffect(uiState.errorMessage) {
        val error = uiState.errorMessage
        if (!error.isNullOrBlank()) {
            snackbarHostState.showSnackbar(error)
            viewModel.dismissError()
        }
    }

    LaunchedEffect(topperState.errorMessage) {
        val error = topperState.errorMessage
        if (!error.isNullOrBlank()) {
            snackbarHostState.showSnackbar(error)
            viewModel.dismissTopperError()
        }
    }

    LaunchedEffect(smartLearningState.errorMessage) {
        val error = smartLearningState.errorMessage
        if (!error.isNullOrBlank()) {
            snackbarHostState.showSnackbar(error)
            viewModel.dismissSmartLearningError()
        }
    }

    LaunchedEffect(pdfState.statusMessage) {
        val status = pdfState.statusMessage
        if (!status.isNullOrBlank() && pdfState.pendingExportRequest == null) {
            snackbarHostState.showSnackbar(status)
            viewModel.clearPdfStatusMessage()
        }
    }

    val appContext = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.onlineKeyRotationToastEvents.collect { rotationToastMsg ->
            if (rotationToastMsg.isNotBlank()) {
                android.widget.Toast.makeText(
                    appContext,
                    rotationToastMsg,
                    android.widget.Toast.LENGTH_SHORT
                ).show()
                snackbarHostState.showSnackbar(rotationToastMsg)
            }
        }
    }

    CompositionLocalProvider(LocalAppBranding provides resolvedBranding) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = DeepNavyBackground,
            contentColor = OffWhiteText,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail && !hasFullScreenOverlay) {
                    NavigationBar(
                        containerColor = DarkSlateCard,
                        contentColor = OffWhiteText
                    ) {
                        appDestinations.forEach { dest ->
                            val selected = uiState.activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    PixelArtToolIcon(
                                        tool = dest.pixelIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                        size = if (selected) 26.dp else 22.dp
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                    selectedTextColor = OffWhiteText,
                                    unselectedTextColor = MutedSlateText,
                                    indicatorColor = RoyalBlueContainer
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            when {
                dateStudyState.isWorkspaceOpen -> {
                    DateStudyHubScreen(
                        state = dateStudyState,
                        chatState = dateStudyChatState,
                        inferenceMode = uiState.inferenceMode,
                        speakingMessageId = uiState.ttsState.speakingMessageId,
                        voiceInjectedText = voiceInjectedText,
                        onToggleInferenceMode = viewModel::toggleInferenceMode,
                        onOpenChangeDate = viewModel::openDateStudyChangeDate,
                        onSetHistoryVisible = viewModel::setDateStudyHistoryVisible,
                        onJumpToHistoryDate = viewModel::jumpToDateStudyHistory,
                        onSelectMode = viewModel::selectDateStudyMode,
                        onSelectSubject = viewModel::selectDateStudySubject,
                        onTriggerOneTapModeAction = viewModel::triggerDateStudyModeAction,
                        onSendMessage = viewModel::sendDateStudyMessage,
                        onAttachPhoto = viewModel::attachDateStudyPhoto,
                        onClearPendingPhoto = viewModel::clearDateStudyPendingPhoto,
                        onClearChat = viewModel::clearDateStudyChat,
                        onToggleSpeak = viewModel::toggleSpeakMessage,
                        onDismissError = viewModel::dismissDateStudyError,
                        onConsumeVoiceInjectedText = viewModel::consumeVoiceInjectedText,
                        onOpenMindMapFromReply = viewModel::openMindMapFromText,
                        onPrepareSystemPicker = viewModel::suppressNextStartLockForSystemPicker,
                        onShowSnackbar = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onClose = viewModel::closeDateStudyWorkspace,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                mediaVaultState.isOpen -> {
                    SubjectMediaVaultScreen(
                        state = mediaVaultState,
                        onSelectSubject = viewModel::selectVaultSubject,
                        onSelectTypeFilter = viewModel::selectVaultTypeFilter,
                        onRefresh = viewModel::refreshMediaVault,
                        onDeleteItem = viewModel::deleteVaultItem,
                        onClearUnusedFiles = viewModel::clearUnusedVaultFiles,
                        onClearFilteredSubjectFiles = viewModel::clearFilteredSubjectVaultFiles,
                        onDismissStatus = viewModel::clearVaultStatus,
                        onShowToast = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onClose = viewModel::closeMediaVault,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                recoveryState.isOpen -> {
                    RecoveryKeyBackupScreen(
                        state = recoveryState,
                        onSelectTab = viewModel::selectRecoveryTab,
                        onUpdateRestoreKeyInput = viewModel::updateRestoreKeyInput,
                        onExportToLocalUri = viewModel::exportEncryptedBackupToLocalUri,
                        onExportToGoogleDrive = viewModel::exportEncryptedBackupForGoogleDrive,
                        onRestoreFromUri = viewModel::restoreEncryptedBackupFromUri,
                        onDismissStatus = viewModel::clearRecoveryStatus,
                        onShowToast = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onClose = viewModel::closeRecoveryBackup,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                audioRevisionState.isOpen -> {
                    AudioRevisionPlayerModal(
                        state = audioRevisionState,
                        onTogglePlayPause = viewModel::toggleAudioRevisionPlayPause,
                        onNext = viewModel::nextAudioRevisionTrack,
                        onPrevious = viewModel::previousAudioRevisionTrack,
                        onSelectTrack = viewModel::selectAudioRevisionTrack,
                        onSelectSpeed = viewModel::setAudioRevisionSpeed,
                        onToggleAutoAdvance = viewModel::toggleAudioRevisionAutoAdvance,
                        onClose = viewModel::closeAudioRevision,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                mapBoardState.isOpen -> {
                    InteractiveMapBoardScreen(
                        domain = mapBoardState.domain,
                        onSwitchDomain = viewModel::switchMapBoardDomain,
                        onBack = viewModel::closeMapBoard,
                        onWrongMapTap = viewModel::recordWrongMapPointSilently,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                rapidFireState.isOpen -> {
                    RapidFireScreen(
                        state = rapidFireState,
                        onSelectSubject = viewModel::selectRapidFireSubject,
                        onSelectCategory = viewModel::selectRapidFireCategory,
                        onSelectQuestionType = viewModel::selectRapidFireQuestionType,
                        onSelectQuestionCount = viewModel::selectRapidFireQuestionCount,
                        onSelectTimerMode = viewModel::selectRapidFireTimerMode,
                        onStartDrill = viewModel::startRapidFireDrill,
                        onAnswerOption = viewModel::answerRapidFireOption,
                        onUpdateSaqInput = viewModel::updateRapidFireSaqInput,
                        onSubmitSaqAnswer = viewModel::submitRapidFireSaqAnswer,
                        onNextQuestion = viewModel::advanceRapidFireNext,
                        onFinishEarly = viewModel::finishRapidFireEarly,
                        onOpenMistakeRecovery = viewModel::openMistakeRecoveryFromRapidFire,
                        onBack = viewModel::closeRapidFire,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                pdfState.isOpen -> {
                    SavedPdfLibraryScreen(
                        state = pdfState,
                        onRename = viewModel::renameSavedPdf,
                        onDelete = viewModel::deleteSavedPdf,
                        onBack = viewModel::closeSavedPdfLibrary,
                        onShowToast = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                stepByStepMemoryState.isOpen -> {
                    StepByStepMemoryScreen(
                        state = stepByStepMemoryState,
                        chatState = stepByStepMemoryChatState,
                        inferenceMode = uiState.inferenceMode,
                        speakingMessageId = uiState.ttsState.speakingMessageId,
                        voiceInjectedText = voiceInjectedText,
                        onToggleInferenceMode = viewModel::toggleInferenceMode,
                        onSelectSubject = viewModel::selectStepByStepSubject,
                        onToggleMemoryTrickMode = viewModel::toggleStepByStepMemoryTrickMode,
                        onTriggerQuickMemoryTrick = viewModel::triggerQuickMemoryTrick,
                        onSendChatMessage = { msg -> viewModel.sendStepByStepMessage(msg) },
                        onSendMemoryTrickMessage = { msg ->
                            viewModel.sendStepByStepMessage(msg, forceMemoryTrick = true)
                        },
                        onAttachChatPhoto = { uri ->
                            viewModel.attachSectionChatPhoto(ChatSection.STEP_BY_STEP_MEMORY, uri)
                        },
                        onClearPendingPhoto = {
                            viewModel.clearSectionChatPendingPhoto(ChatSection.STEP_BY_STEP_MEMORY)
                        },
                        onClearChat = { viewModel.clearSectionChat(ChatSection.STEP_BY_STEP_MEMORY) },
                        onToggleSpeak = viewModel::toggleSpeakMessage,
                        onDismissChatError = {
                            viewModel.dismissSectionChatError(ChatSection.STEP_BY_STEP_MEMORY)
                        },
                        onConsumeVoiceInjectedText = viewModel::consumeVoiceInjectedText,
                        onShowSnackbar = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onClose = viewModel::closeStepByStepMemory,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                fastLearningState.isOpen -> {
                    FastLearningScreen(
                        state = fastLearningState,
                        chatState = fastLearningChatState,
                        masterNotes = uiState.masterNotes,
                        examAttempts = uiState.examAttempts,
                        brahmastramProgress = allBrahmastramProgress,
                        inferenceMode = uiState.inferenceMode,
                        speakingMessageId = uiState.ttsState.speakingMessageId,
                        voiceInjectedText = voiceInjectedText,
                        onToggleInferenceMode = viewModel::toggleInferenceMode,
                        onSelectTab = viewModel::selectFastLearningTab,
                        onSelectSubject = viewModel::selectFastLearningSubject,
                        onSelectExamYear = viewModel::setFastLearningExamYear,
                        onSelectPlan = viewModel::setFastLearningPlan,
                        onToggleChapterCompleted = viewModel::toggleFastLearningChapterCompleted,
                        onQuickReviseChapter = viewModel::quickReviseChapterInFastLearning,
                        onSendChatMessage = { msg ->
                            viewModel.sendSectionChatMessage(
                                section = ChatSection.FAST_LEARNING,
                                rawText = msg,
                                subject = fastLearningState.selectedSubject,
                                sectionContextHint = "Fast Learning Hub • Target Madhyamik ${fastLearningState.targetExamYear} (${fastLearningState.syllabusPlan.labelEn})"
                            )
                        },
                        onAttachChatPhoto = { uri -> viewModel.attachSectionChatPhoto(ChatSection.FAST_LEARNING, uri) },
                        onClearPendingPhoto = { viewModel.clearSectionChatPendingPhoto(ChatSection.FAST_LEARNING) },
                        onClearChat = { viewModel.clearSectionChat(ChatSection.FAST_LEARNING) },
                        onToggleSpeak = viewModel::toggleSpeakMessage,
                        onDismissChatError = { viewModel.dismissSectionChatError(ChatSection.FAST_LEARNING) },
                        onConsumeVoiceInjectedText = viewModel::consumeVoiceInjectedText,
                        onShowSnackbar = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onClose = viewModel::closeFastLearning,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                brahmastramState.isOpen -> {
                    BrahmastramScreen(
                        state = brahmastramState,
                        chatState = brahmastramChatState,
                        inferenceMode = uiState.inferenceMode,
                        speakingMessageId = uiState.ttsState.speakingMessageId,
                        voiceInjectedText = voiceInjectedText,
                        onSelectTrack = viewModel::selectBrahmastramTrack,
                        onSwitchStep = viewModel::switchBrahmastramStep,
                        onRegenerateNotes = viewModel::regenerateBrahmastramNotes,
                        onGenerateCustomSet = viewModel::generateCustomBrahmastramSet,
                        onToggleNoteCompleted = viewModel::toggleBrahmastramNoteCompleted,
                        onToggleSpeak = viewModel::toggleSpeakMessage,
                        onExportNotesPdf = { name, title, body ->
                            viewModel.requestPdfExport(name, title, "ব্রহ্মাস্ত্র নোটস • WBBSE", body)
                        },
                        onStartTimedExam = viewModel::startBrahmastramExam,
                        onSelectMcqOption = viewModel::selectBrahmastramMcqOption,
                        onUpdateTypedAnswer = viewModel::updateBrahmastramTypedAnswer,
                        onAttachPhoto = viewModel::attachBrahmastramPhoto,
                        onRemovePhoto = viewModel::removeBrahmastramPhoto,
                        onSubmitExam = viewModel::submitBrahmastramExam,
                        onBackToNotes = viewModel::returnToBrahmastramNotes,
                        onOpenExamVault = {
                            viewModel.closeBrahmastram()
                            viewModel.openExamVault()
                        },
                        onSendChatMessage = { msg ->
                            viewModel.sendSectionChatMessage(
                                section = ChatSection.BRAHMASTRAM,
                                rawText = msg,
                                subject = brahmastramState.selectedSubject,
                                sectionContextHint = "Brahmastram Sure-Shot Suggestions (${brahmastramState.selectedTrack.pillLabelBn})"
                            )
                        },
                        onAttachChatPhoto = { uri -> viewModel.attachSectionChatPhoto(ChatSection.BRAHMASTRAM, uri) },
                        onClearChatPendingPhoto = { viewModel.clearSectionChatPendingPhoto(ChatSection.BRAHMASTRAM) },
                        onClearChat = { viewModel.clearSectionChat(ChatSection.BRAHMASTRAM) },
                        onDismissChatError = { viewModel.dismissSectionChatError(ChatSection.BRAHMASTRAM) },
                        onConsumeVoiceInjectedText = viewModel::consumeVoiceInjectedText,
                        onShowSnackbar = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onClose = viewModel::closeBrahmastram,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                pocketBookState.isOpen -> {
                    PocketBookScreen(
                        state = pocketBookState,
                        savedPdfCount = pdfState.items.size,
                        onSelectSubject = viewModel::selectPocketBookSubject,
                        onSearchChange = viewModel::updatePocketBookSearch,
                        onToggleBookmark = viewModel::togglePocketBookBookmark,
                        onToggleBookmarkedOnly = viewModel::toggleBookmarkedOnly,
                        onSpeak = viewModel::speakPocketBookText,
                        onOpenSavedPdfLibrary = viewModel::openSavedPdfLibrary,
                        onExportCardPdf = { name, title, body ->
                            viewModel.requestPdfExport(name, title, "পকেট বুক • WBBSE", body)
                        },
                        onBack = viewModel::closePocketBook,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                confusionState.isOpen -> {
                    ConfusionCleanerScreen(
                        state = confusionState,
                        onExportPdf = { name, title, body ->
                            viewModel.requestPdfExport(name, title, "কনফিউশন ক্লিনার • WBBSE", body)
                        },
                        onBack = viewModel::closeConfusionCleaner,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                vivaState.isOpen -> {
                    AiVivaOralScreen(
                        state = vivaState,
                        onRepeatQuestionAloud = viewModel::speakCurrentVivaQuestion,
                        onSubmitAnswer = viewModel::submitVivaAnswer,
                        onClose = viewModel::closeAiViva,
                        onShowToast = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                diagramLabState.isOpen -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        DiagramLabellingScreen(
                            state = diagramLabState,
                            onSwitchSubject = viewModel::switchDiagramLabSubject,
                            onSelectDiagram = viewModel::selectDiagramIndex,
                            onExportPdf = viewModel::requestPdfExport,
                            onClose = viewModel::closeDiagramLab
                        )
                    }
                }

                writingStudioState.isOpen -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        WritingStudioScreen(
                            state = writingStudioState,
                            onSelectFormat = viewModel::selectWritingFormat,
                            onUpdateTopic = viewModel::updateWritingTopic,
                            onGenerate = viewModel::generateWritingOutput,
                            onExportPdf = viewModel::requestPdfExport,
                            onClose = viewModel::closeWritingStudio
                        )
                    }
                }

                languageLabState.isOpen -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        LanguageLabScreen(
                            state = languageLabState,
                            onUpdateBengaliInput = viewModel::updateBengaliAnalyzerInput,
                            onRunBengaliAnalyzer = viewModel::runBengaliGrammarAnalyzer,
                            onUpdateCustomUnseen = viewModel::updateCustomUnseenInput,
                            onSolveCustomUnseen = viewModel::solveCustomUnseenPassage,
                            onExportPdf = viewModel::requestPdfExport,
                            onClose = viewModel::closeLanguageLab
                        )
                    }
                }

                mathSolverState.isOpen -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        MathMensurationSolverScreen(
                            state = mathSolverState,
                            onSelectModule = viewModel::selectMathSolverModule,
                            onExportPdf = viewModel::requestPdfExport,
                            onClose = viewModel::closeMathSolver
                        )
                    }
                }

                feynmanState.isOpen -> {
                    FeynmanModeScreen(
                        state = feynmanState,
                        masterNotes = uiState.masterNotes,
                        inferenceMode = uiState.inferenceMode,
                        onSelectSubject = viewModel::selectFeynmanSubject,
                        onSelectPresetTopic = viewModel::selectFeynmanPresetTopic,
                        onUpdateTopic = viewModel::updateFeynmanTopic,
                        onUpdateExplanation = viewModel::updateFeynmanExplanation,
                        onAppendVoiceText = viewModel::appendFeynmanVoiceText,
                        onEvaluate = viewModel::evaluateFeynmanExplanation,
                        onSpeakFeedback = viewModel::speakFeynmanResult,
                        onShowSnackbar = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onClose = viewModel::closeFeynmanMode,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                boardExaminerState.isOpen -> {
                    BoardExaminerScreen(
                        state = boardExaminerState,
                        inferenceMode = uiState.inferenceMode,
                        onSelectSubject = viewModel::selectBoardExaminerSubject,
                        onSelectMarks = viewModel::selectBoardExaminerMarks,
                        onUpdateQuestion = viewModel::updateBoardExaminerQuestion,
                        onAttachPhotoUri = viewModel::attachBoardExaminerPhotoUri,
                        onClearPhoto = viewModel::clearBoardExaminerPhoto,
                        onEvaluateSheet = viewModel::evaluateBoardExaminerSheet,
                        onSpeakResult = viewModel::speakBoardExaminerResult,
                        onShowSnackbar = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onClose = viewModel::closeBoardExaminer,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                shortMasterState.isOpen -> {
                    ShortMasterScreen(
                        state = shortMasterState,
                        gamificationState = gamificationState,
                        onSelectSubject = viewModel::selectShortMasterSubject,
                        onSelectScopeMode = viewModel::selectShortMasterScopeMode,
                        onSelectChapter = viewModel::selectShortMasterChapter,
                        onSelectMode = viewModel::selectShortMasterMode,
                        onSelectCount = viewModel::selectShortMasterCount,
                        onStartTest = viewModel::startShortMasterTest,
                        onStartQuickWin = viewModel::startShortMasterQuickWin,
                        onStartBossFight = viewModel::startShortMasterBossFight,
                        onSelectMcqOption = viewModel::selectShortMasterMcqOption,
                        onUpdateSaqAnswer = viewModel::updateShortMasterSaqAnswer,
                        onCheckSaqAnswer = viewModel::checkShortMasterSaqAnswer,
                        onSetSaqSelfCheck = viewModel::setShortMasterSaqSelfCheck,
                        onPrevQuestion = viewModel::prevShortMasterQuestion,
                        onNextQuestion = viewModel::nextShortMasterQuestion,
                        onJumpToQuestion = viewModel::jumpToShortMasterQuestion,
                        onSubmitTest = viewModel::submitShortMasterTest,
                        onBackToHub = viewModel::backShortMasterToHub,
                        onBackToConfig = viewModel::backShortMasterToConfig,
                        onClose = viewModel::closeShortMaster,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                craftingState.isOpen -> {
                    CraftingScreen(
                        state = craftingState,
                        ggufState = uiState.ggufState,
                        onlineAiConfig = onlineAiConfig,
                        onSelectEngine = viewModel::selectCraftingEngine,
                        onSelectTab = viewModel::selectCraftingTab,
                        onSelectCraftSubject = viewModel::selectCraftingSubject,
                        onUpdateCraftQuestion = viewModel::updateCraftingQuestion,
                        onGenerateFormula = viewModel::generateCraftingFormula,
                        onAttachHandwrittenPhoto = viewModel::attachCraftingHandwrittenPhoto,
                        onClearHandwrittenPhoto = viewModel::clearCraftingHandwrittenPhoto,
                        onEvaluateHandwrittenPhoto = viewModel::evaluateCraftingHandwrittenPhoto,
                        onSelectMergeSubject = viewModel::selectCraftingMergeSubject,
                        onUpdateMergeChapter = viewModel::updateCraftingMergeChapter,
                        onUpdateMergeQuestion = viewModel::updateCraftingMergeQuestion,
                        onGenerateMasterAnswer = viewModel::generateCraftingMasterAnswer,
                        onOpenModelHub = viewModel::openModelHubFromCrafting,
                        onExportPdf = viewModel::requestPdfExport,
                        onPrepareSystemPicker = viewModel::suppressNextStartLockForSystemPicker,
                        onDismissError = viewModel::dismissCraftingError,
                        onShowToast = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onClose = viewModel::closeCrafting,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                onlineExamStudioState.isOpen -> {
                    OnlineExamStudioScreen(
                        state = onlineExamStudioState,
                        onlineAiConfig = onlineAiConfig,
                        onBack = viewModel::onlineExamStudioBack,
                        onSelectSubject = viewModel::selectOnlineExamSubject,
                        onSelectCategory = viewModel::selectOnlineExamCategory,
                        onSelectFullSyllabus = viewModel::selectOnlineExamFullSyllabus,
                        onToggleChapter = viewModel::toggleOnlineExamChapter,
                        onSelectQuestionType = viewModel::selectOnlineExamType,
                        onSelectQuestionCount = viewModel::selectOnlineExamCount,
                        onStartFreshExam = viewModel::startOnlineExamGeneration,
                        onSelectMcqOption = viewModel::selectOnlineExamMcqOption,
                        onUpdateTypedAnswer = viewModel::updateOnlineExamTypedAnswer,
                        onAttachPhotoUri = viewModel::attachOnlineExamPhotoUri,
                        onRemovePhoto = viewModel::removeOnlineExamPhoto,
                        onPrevQuestion = viewModel::prevOnlineExamQuestion,
                        onNextQuestion = viewModel::nextOnlineExamQuestion,
                        onJumpToQuestion = viewModel::jumpToOnlineExamQuestion,
                        onSubmitExam = viewModel::submitOnlineExam,
                        onOpenModelSettings = viewModel::openModelHubFromOnlineExamStudio,
                        onPrepareSystemPicker = viewModel::suppressNextStartLockForSystemPicker,
                        onDismissError = viewModel::dismissOnlineExamError,
                        onShowToast = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                readingLearningState.isOpen -> {
                    ReadingLearningScreen(
                        state = readingLearningState,
                        onBack = viewModel::readingLearningBack,
                        onSelectSubject = viewModel::selectReadingSubject,
                        onSelectChapter = viewModel::selectReadingChapter,
                        onSelectChapterTab = viewModel::selectReadingChapterTab,
                        onToggleEnglishBengaliTranslation = viewModel::toggleReadingEnglishTranslation,
                        onTogglePlayPauseAudio = viewModel::toggleReadingPlayPauseAudio,
                        onPlayAudioFromIndex = viewModel::playReadingAudioFromIndex,
                        onStopAudio = viewModel::stopReadingAudio,
                        onSetAudioSpeed = viewModel::setReadingAudioSpeed,
                        onStartQuickTest = viewModel::startReadingQuickTest,
                        onSelectQuizMcq = viewModel::selectReadingQuizMcq,
                        onUpdateQuizSaq = viewModel::updateReadingQuizSaq,
                        onSubmitNonMathQuiz = viewModel::submitReadingNonMathQuiz,
                        onSelectMathPracticeProblem = viewModel::selectReadingMathProblem,
                        onAttachMathPhotoUri = viewModel::attachReadingMathPhotoUri,
                        onClearMathPhoto = viewModel::clearReadingMathPhoto,
                        onEvaluateActiveMathPhoto = viewModel::evaluateReadingMathPhoto,
                        onLoadDeepDive = viewModel::loadReadingChapterDeepDive,
                        onSpeakDeepDive = viewModel::speakReadingDeepDiveItem,
                        onUpdateFeynmanInput = viewModel::updateReadingFeynmanInput,
                        onSubmitFeynmanCheck = viewModel::submitReadingFeynmanCheck,
                        onOpenFullFeynmanMode = viewModel::shortcutOpenFeynmanMode,
                        onPrepareSystemPicker = viewModel::suppressNextStartLockForSystemPicker,
                        onDismissError = viewModel::dismissReadingError,
                        onShowToast = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                tenYearsExamState.isOpen -> {
                    TenYearsExamScreen(
                        state = tenYearsExamState,
                        inferenceMode = uiState.inferenceMode,
                        onBack = viewModel::tenYearsExamBack,
                        onSelectSubject = viewModel::selectTenYearsSubject,
                        onSelectSlot = viewModel::selectTenYearsSlot,
                        onToggleShowAnswers = viewModel::toggleTenYearsShowAnswers,
                        onGenerateOnlineFreshSet = viewModel::generateTenYearsOnlineFreshSet,
                        onStartTimedTest = viewModel::startTenYearsTimedTest,
                        onToggleTimerPause = viewModel::toggleTenYearsTimerPause,
                        onSelectMcqOption = viewModel::selectTenYearsMcqOption,
                        onUpdateTypedAnswer = viewModel::updateTenYearsTypedAnswer,
                        onAttachPhotoUri = viewModel::attachTenYearsPhotoUri,
                        onClearPhoto = viewModel::clearTenYearsPhoto,
                        onSubmitTest = viewModel::submitTenYearsTest,
                        onOpenReportCard = viewModel::openResultsFromTenYearsExam,
                        onPrepareSystemPicker = viewModel::suppressNextStartLockForSystemPicker,
                        onDismissError = viewModel::dismissTenYearsError,
                        onShowToast = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                uiState.isHundredSetOpen -> {
                    HundredSetScreen(
                        onBack = viewModel::closeHundredSetWorkspace,
                        onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onPrepareSystemPicker = viewModel::suppressNextStartLockForSystemPicker,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                uiState.isIqStudioOpen -> {
                    IqStudioScreen(
                        masterNotes = uiState.masterNotes,
                        universalApiEnabled = uiState.universalApiEnabled,
                        universalApiKey = uiState.universalApiKey,
                        universalApiBaseUrl = uiState.universalApiBaseUrl,
                        universalApiModelName = uiState.universalApiModelName,
                        onPrepareSystemPicker = viewModel::suppressNextStartLockForSystemPicker,
                        onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onClose = viewModel::closeIqStudio,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                uiState.isDeepLearningOpen -> {
                    DeepLearningScreen(
                        masterNotes = uiState.masterNotes,
                        universalApiEnabled = uiState.universalApiEnabled,
                        universalApiKey = uiState.universalApiKey,
                        universalApiBaseUrl = uiState.universalApiBaseUrl,
                        universalApiModelName = uiState.universalApiModelName,
                        onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onClose = viewModel::closeDeepLearning,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                uiState.isExamVaultOpen -> {
                    ExamVaultScreen(
                        onBack = viewModel::closeExamVault,
                        onRelaunchExam = { record ->
                            viewModel.closeExamVault()
                            if (record.sourceChannel.contains("ব্রহ্মাস্ত্র")) {
                                viewModel.relaunchBrahmastramFromVault(record)
                            } else {
                                scope.launch { snackbarHostState.showSnackbar("পরীক্ষা পুনরায় শুরু করার জন্য প্রশ্ন সেট প্রস্তুত: ${record.examTitle}") }
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                smartLearningState.isOpen -> {
                    SmartLearningScreen(
                        state = smartLearningState,
                        masterNotes = uiState.masterNotes,
                        inferenceMode = uiState.inferenceMode,
                        speakingMessageId = uiState.ttsState.speakingMessageId,
                        onBack = viewModel::closeSmartLearning,
                        onToggleInferenceMode = viewModel::toggleInferenceMode,
                        onSelectSubject = viewModel::selectSmartLearningSubject,
                        onSelectChapter = viewModel::selectSmartLearningChapter,
                        onToggleDiagramMode = viewModel::toggleSmartLearningDiagramMode,
                        onShowOfflinePhotoNotice = viewModel::showSmartLearningOfflinePhotoNotice,
                        onDismissOfflinePhotoNotice = viewModel::dismissSmartLearningOfflinePhotoNotice,
                        onAttachPhotoUri = viewModel::attachSmartLearningPhotoUri,
                        onClearPendingPhoto = viewModel::clearSmartLearningPendingPhoto,
                        onClearSession = viewModel::clearSmartLearningSession,
                        onSendMessage = viewModel::sendSmartLearningMessage,
                        onGenerateDiagramForMessage = viewModel::generateSmartLearningDiagramForMessage,
                        onStartTwoMinuteQuiz = viewModel::startSmartLearningQuickQuiz,
                        onSelectQuizOption = viewModel::selectSmartLearningQuizOption,
                        onSubmitQuickQuiz = viewModel::submitSmartLearningQuickQuiz,
                        onCloseQuickQuiz = viewModel::closeSmartLearningQuickQuiz,
                        onStartSmartMemorizer = viewModel::startSmartLearningMemorizer,
                        onToggleMemorizerRecall = viewModel::toggleSmartLearningMemorizerRecall,
                        onToggleMemorizerRevealStep = viewModel::toggleSmartLearningMemorizerStep,
                        onCloseSmartMemorizer = viewModel::closeSmartLearningMemorizer,
                        onToggleSpeak = viewModel::toggleSpeakMessage,
                        onOpenAudioRevision = viewModel::openAudioRevisionForSmartLearning,
                        onOpenFeynmanForTopic = {
                            viewModel.openFeynmanMode(
                                subject = smartLearningState.selectedSubject ?: WbbseSubject.PHYSICAL_SCIENCE,
                                chapterName = smartLearningState.selectedChapter.orEmpty(),
                                topicTitle = smartLearningState.selectedChapter.orEmpty()
                            )
                        },
                        onExportPdf = viewModel::requestPdfExport,
                        onShowSnackbar = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        },
                        voiceInjectedText = voiceInjectedText,
                        onConsumeVoiceInjectedText = viewModel::consumeVoiceInjectedText,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                else -> {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = DarkSlateCard,
                                contentColor = OffWhiteText
                            ) {
                                appDestinations.forEach { dest ->
                                    val selected = uiState.activeTab == dest.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            PixelArtToolIcon(
                                                tool = dest.pixelIcon,
                                                contentDescription = stringResource(dest.labelRes),
                                                size = if (selected) 26.dp else 22.dp
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(dest.labelRes),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
                                            selectedTextColor = OffWhiteText,
                                            unselectedTextColor = MutedSlateText,
                                            indicatorColor = RoyalBlueStudy.copy(alpha = 0.25f)
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            ActiveScreenHost(
                                uiState = uiState,
                                topperState = topperState,
                                plannerState = plannerState,
                                spacedRevisionState = spacedRevisionState,
                                gamificationState = gamificationState,
                                onlineAiConfig = onlineAiConfig,
                                savedPdfCount = pdfState.items.size,
                                backupStatusMessage = backupStatusMessage,
                                secretRecoveryKey = recoveryState.secretRecoveryKey,
                                brandingState = brandingState,
                                appLockState = appLockState,
                                dateStudyState = dateStudyState,
                                readChapterKeys = readChapterKeys,
                                voiceInjectedText = voiceInjectedText,
                                personalAssistantState = personalAssistantState,
                                viewModel = viewModel,
                                onShowSnackbar = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        }
                    }
                }
            }
        }

        if (plannerState.isSheetOpen) {
            DailyPlannerSheetDialog(
                state = plannerState,
                inferenceMode = uiState.inferenceMode,
                onDismiss = { viewModel.setDailyPlannerSheetOpen(false) },
                onSelectHoursAndGenerate = viewModel::generateDailyPlan,
                onToggleTask = viewModel::toggleDailyPlanTask,
                onLaunchTaskAction = viewModel::launchDailyPlanTask
            )
        }

        if (pdfState.pendingExportRequest != null) {
            PdfExportDialog(
                state = pdfState,
                onConfirmGenerate = viewModel::confirmGeneratePdf,
                onDismiss = viewModel::dismissPdfExportDialog,
                onOpenLibrary = viewModel::openSavedPdfLibrary,
                onShowToast = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
            )
        }

        // Isolated Draggable AssistiveTouch-Style Stacked "Raj" + "D" Floating Action Hub
        IsolatedFloatingDHubHost(
            viewModel = viewModel,
            exactTextbookMode = uiState.exactTextbookMode,
            showFloatingAiHelp = uiState.showFloatingAiHelp,
            showFloatingRaj = uiState.showFloatingRaj,
            showFloatingD = uiState.showFloatingD,
            activeMistakesCount = topperState.totalActiveMistakesCount,
            hasLatestAnswerForMindMap = uiState.chatMessages.any { it.role != "user" } ||
                smartLearningState.messages.any { it.role != "user" } ||
                uiState.examChat.messages.any { it.role != "user" } ||
                fastLearningChatState.messages.any { it.role != "user" } ||
                brahmastramChatState.messages.any { it.role != "user" } ||
                stepByStepMemoryChatState.messages.any { it.role != "user" } ||
                dateStudyChatState.messages.any { it.role != "user" },
            isAnyExternalModalOpen = plannerState.isSheetOpen ||
                pdfState.pendingExportRequest != null ||
                mindMapTree != null ||
                dateStudyState.isDatePickerDialogOpen ||
                appLockState.isLocked,
            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
        )

        // Interactive Visual Mind-Map / Flowchart Modal with Dedicated Persistent Mind-Map Chat
        mindMapTree?.let { tree ->
            VisualMindMapModal(
                tree = tree,
                chatState = mindMapChatState,
                inferenceMode = uiState.inferenceMode,
                speakingMessageId = uiState.ttsState.speakingMessageId,
                voiceInjectedText = voiceInjectedText,
                onExportPdf = viewModel::exportMindMapToPdf,
                onSendChatMessage = { msg ->
                    viewModel.sendSectionChatMessage(
                        section = ChatSection.MIND_MAP,
                        rawText = msg,
                        subject = uiState.selectedChatSubject,
                        sectionContextHint = "Visual Mind-Map Topic: ${tree.rootTitle} (${tree.subjectLabel})"
                    )
                },
                onAttachChatPhoto = { uri -> viewModel.attachSectionChatPhoto(ChatSection.MIND_MAP, uri) },
                onClearChatPendingPhoto = { viewModel.clearSectionChatPendingPhoto(ChatSection.MIND_MAP) },
                onClearChat = { viewModel.clearSectionChat(ChatSection.MIND_MAP) },
                onToggleSpeak = viewModel::toggleSpeakMessage,
                onDismissChatError = { viewModel.dismissSectionChatError(ChatSection.MIND_MAP) },
                onConsumeVoiceInjectedText = viewModel::consumeVoiceInjectedText,
                onRebuildMindMapFromReply = viewModel::openMindMapFromText,
                onShowToast = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                onDismiss = viewModel::closeMindMap
            )
        }

        // Mandatory Madhyamik Exam Date Selection Dialog for "▶️ Start (তারিখ দিয়ে পড়া শুরু করুন)"
        if (dateStudyState.isDatePickerDialogOpen) {
            DateStudySelectionDialog(
                initialExamDateEpochMs = dateStudyState.examDateEpochMs,
                isChangingDate = dateStudyState.isWorkspaceOpen,
                onDismiss = viewModel::dismissDateStudyPicker,
                onConfirmStart = viewModel::confirmDateStudyAndStart
            )
        }

        // Branded Launch Splash Overlay (shows Custom Logo + Custom App Title)
        BrandedSplashOverlay(
            visible = showLaunchSplash && !appLockState.isLocked,
            modifier = Modifier.fillMaxSize()
        )

        // Strict Full-Screen App Lock Overlay (4-Digit PIN + Fingerprint/Face Biometric)
        if (appLockState.isLocked) {
            AppLockScreen(
                state = appLockState,
                onSubmitPin = viewModel::submitUnlockPin,
                onBiometricSuccess = viewModel::onBiometricUnlockSuccess,
                onBiometricError = viewModel::onBiometricError,
                onClearError = viewModel::clearLockError,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
    }
}

/**
 * Independent host for FloatingDActionHub so voice partial-transcript updates,
 * podcast progress updates, and dragging never trigger root EduAiApp recomposition.
 */
@Composable
private fun IsolatedFloatingDHubHost(
    viewModel: EduAiViewModel,
    exactTextbookMode: Boolean,
    showFloatingAiHelp: Boolean = true,
    showFloatingRaj: Boolean = true,
    showFloatingD: Boolean = true,
    activeMistakesCount: Int,
    hasLatestAnswerForMindMap: Boolean,
    isAnyExternalModalOpen: Boolean = false,
    onShowMessage: (String) -> Unit
) {
    val speechState by viewModel.speechState.collectAsStateWithLifecycle()
    val podcastState by viewModel.podcastState.collectAsStateWithLifecycle()
    val personalAssistantState by viewModel.personalAssistantState.collectAsStateWithLifecycle()

    FloatingDActionHub(
        speechState = speechState,
        exactTextbookMode = exactTextbookMode,
        showFloatingAiHelp = showFloatingAiHelp,
        showFloatingRaj = showFloatingRaj,
        showFloatingD = showFloatingD,
        podcastState = podcastState,
        hasLatestAnswerForMindMap = hasLatestAnswerForMindMap,
        activeMistakesCount = activeMistakesCount,
        onSelectVoiceLanguage = viewModel::setVoiceInputLanguage,
        onToggleVoiceListening = viewModel::toggleVoiceListening,
        onToggleExactTextbookMode = viewModel::toggleExactTextbookMode,
        onOpenMindMap = viewModel::openMindMapForLatestAnswer,
        onTogglePodcastPlayPause = viewModel::toggleQuickPodcastPlayPause,
        onStopPodcast = viewModel::stopQuickPodcast,
        onSetPodcastSpeed = viewModel::setQuickPodcastSpeed,
        onOpenFullPodcastPlayer = viewModel::openFullPodcastFromDHub,
        onShortcutDateStudyStart = viewModel::shortcutOpenDateStudyStart,
        onShortcutCrafting = viewModel::shortcutOpenCrafting,
        onShortcutOnlineExamStudio = viewModel::shortcutOpenOnlineExamStudio,
        onShortcutReadingLearning = viewModel::shortcutOpenReadingLearning,
        onShortcutTenYearsExam = { viewModel.shortcutOpenTenYearsExam() },
        onShortcutBoardExaminer = viewModel::shortcutOpenBoardExaminer,
        onShortcutFeynmanMode = viewModel::shortcutOpenFeynmanMode,
        onShortcutMapBoard = viewModel::shortcutOpenMapBoard,
        onShortcutDiagramLab = viewModel::shortcutOpenDiagramLab,
        onShortcutMistakeNotebook = viewModel::shortcutOpenMistakeNotebook,
        onShortcutFastLearning = viewModel::shortcutOpenFastLearning,
        onShortcutStepByStepMemory = viewModel::shortcutOpenStepByStepMemory,
        onShortcutMediaVault = viewModel::shortcutOpenMediaVault,
        onShortcutRecoveryBackup = viewModel::shortcutOpenRecoveryBackup,
        onShortcutSmartLearning = viewModel::shortcutOpenReadingLearning,
        onShortcutBrahmastram = viewModel::shortcutOpenBrahmastram,
        onShortcutGrammarLab = viewModel::shortcutOpenGrammarLab,
        onShortcutExportPdf = viewModel::exportLatestToPdfFromDHub,
        onShortcutSettings = viewModel::shortcutOpenSettings,
        onShortcutHundredSet = viewModel::openHundredSetWorkspace,
        onShortcutExamVault = viewModel::openExamVault,
        onOpenIqStudio = viewModel::openIqStudio,
        onOpenDeepLearning = viewModel::openDeepLearning,
        isAnyExternalModalOpen = isAnyExternalModalOpen,
        onTriggerRajTextbookAction = viewModel::handleRajTextbookPageAction,
        personalAssistantState = personalAssistantState,
        onToggleAssistantQuickBubbles = viewModel::togglePersonalAssistantQuickBubbles,
        onOpenAssistantMiniChat = viewModel::openPersonalAssistantMiniChat,
        onCloseAssistantMiniChat = viewModel::closePersonalAssistantMiniChat,
        onStartAssistantVoiceInput = viewModel::startPersonalAssistantVoiceInput,
        onSendAssistantMessage = viewModel::sendPersonalAssistantMessage,
        onSpeakAssistantMessage = viewModel::speakPersonalAssistantMessage,
        onShowMessage = onShowMessage
    )
}

private fun pocketCategoryForSubject(subject: WbbseSubject): PocketBookCategory = when (subject) {
    WbbseSubject.MATHEMATICS -> PocketBookCategory.MATH_FORMULAS
    WbbseSubject.PHYSICAL_SCIENCE -> PocketBookCategory.PHYSICS_REACTIONS
    WbbseSubject.LIFE_SCIENCE -> PocketBookCategory.LIFE_SCIENCE_KEYS
    WbbseSubject.HISTORY, WbbseSubject.GEOGRAPHY -> PocketBookCategory.HISTORY_DATES
    WbbseSubject.BENGALI, WbbseSubject.ENGLISH -> PocketBookCategory.LITERATURE_AUTHORS
}

@Composable
private fun ActiveScreenHost(
    uiState: EduAiUiState,
    topperState: TopperUiState,
    plannerState: DailyPlannerUiState,
    spacedRevisionState: SpacedRevisionUiState,
    gamificationState: GamificationUiState,
    onlineAiConfig: OnlineAiConfigState,
    savedPdfCount: Int,
    backupStatusMessage: String?,
    secretRecoveryKey: String,
    brandingState: AppBrandingUiState,
    appLockState: AppLockUiState,
    dateStudyState: com.example.model.DateStudyHubUiState,
    readChapterKeys: Set<String>,
    voiceInjectedText: String?,
    personalAssistantState: com.example.viewmodel.PersonalAiAssistantUiState,
    viewModel: EduAiViewModel,
    onShowSnackbar: (String) -> Unit
) {
    when (uiState.activeTab) {
        AppTab.CHAT -> ChatScreen(
            uiState = uiState,
            plannerState = plannerState,
            spacedRevisionState = spacedRevisionState,
            gamificationState = gamificationState,
            onlineAiConfig = onlineAiConfig,
            savedPdfCount = savedPdfCount,
            onToggleMode = viewModel::toggleInferenceMode,
            onSelectSubject = viewModel::selectChatSubject,
            onSendQuestion = { q -> viewModel.sendQuestion(q) },
            onAttachPhotoUri = viewModel::attachChatPhotoUri,
            onClearPendingPhoto = viewModel::clearPendingChatPhoto,
            onToggleSmartAnswer = viewModel::toggleChatSmartToThePoint,
            onToggleVisualMode = viewModel::toggleChatVisualMode,
            onToggleTranslateMode = viewModel::toggleChatTranslateMode,
            onSelectTargetMarks = viewModel::setChatTargetMarks,
            onToggleSpeakMessage = viewModel::toggleSpeakMessage,
            onClearChat = viewModel::clearChatHistory,
            onOpenModelHub = { viewModel.selectTab(AppTab.MODEL_HUB) },
            onOpenSmartLearning = { subj -> viewModel.openUnifiedReadingLearning(subject = subj) },
            onOpenPlannerSheet = { viewModel.setDailyPlannerSheetOpen(true) },
            onSelectDailyHours = viewModel::generateDailyPlan,
            onToggleDailyTask = viewModel::toggleDailyPlanTask,
            onLaunchDailyTask = viewModel::launchDailyPlanTask,
            onMarkRevisionDone = viewModel::markSpacedRevisionCompleted,
            onFocusWeakSubject = { subj ->
                viewModel.selectTab(AppTab.SUBJECTS)
                viewModel.openSubjectDetail(subj)
            },
            onOpenBrahmastram = {
                viewModel.openBrahmastram(uiState.selectedChatSubject ?: WbbseSubject.PHYSICAL_SCIENCE)
            },
            onOpenPocketBook = { viewModel.openPocketBook() },
            onOpenSavedPdfs = viewModel::openSavedPdfLibrary,
            onOpenFeynmanMode = { viewModel.openFeynmanMode() },
            onOpenBoardExaminer = { viewModel.openBoardExaminer() },
            onOpenShortMaster = viewModel::openShortMaster,
            onGradePendingPhotoAsExaminer = viewModel::openBoardExaminerFromPendingChatPhoto,
            onExportPdf = viewModel::requestPdfExport,
            onShowToast = onShowSnackbar,
            voiceInjectedText = voiceInjectedText,
            onConsumeVoiceInjectedText = viewModel::consumeVoiceInjectedText,
            onOpenHundredSet = viewModel::openHundredSetWorkspace,
            onOpenVault = viewModel::openExamVault
        )

        AppTab.SUBJECTS -> SubjectsScreen(
            masterNotes = uiState.masterNotes,
            selectedSubject = uiState.selectedDetailSubject,
            searchQuery = uiState.subjectSearchQuery,
            onSearchQueryChange = viewModel::updateSubjectSearchQuery,
            onSelectSubject = viewModel::openSubjectDetail,
            onAskTutorFromNote = viewModel::askFromMasterNote,
            onOpenSmartLearningForSubject = { subj -> viewModel.openUnifiedReadingLearning(subject = subj) },
            onOpenSmartLearningForNote = { note -> viewModel.openSmartLearning(autoExplainNote = note) },
            onOpenMapBoard = viewModel::openMapBoard,
            onOpenRapidFire = viewModel::openRapidFire,
            onOpenAudioRevisionForSubject = viewModel::openAudioRevisionForSubject,
            onOpenAudioRevisionForChapter = viewModel::openAudioRevisionForChapter,
            onOpenDiagramLab = viewModel::openDiagramLab,
            onOpenWritingStudio = viewModel::openWritingStudio,
            onOpenLanguageLab = viewModel::openLanguageLab,
            onOpenMathSolver = viewModel::openMathSolver,
            onOpenAiViva = { subj -> viewModel.openAiViva(subj) },
            onOpenConfusionCleaner = viewModel::openConfusionCleaner,
            onOpenPocketBook = { subj -> viewModel.openPocketBook(pocketCategoryForSubject(subj)) },
            onOpenFeynmanForNote = viewModel::openFeynmanForNote,
            onOpenBoardExaminerForSubject = { subj -> viewModel.openBoardExaminer(subject = subj) },
            onExportPdf = viewModel::requestPdfExport,
            onToggleBookmark = viewModel::toggleBookmark,
            onAddCustomNote = viewModel::addCustomNote,
            onDeleteCustomNote = viewModel::deleteCustomNote,
            onOpenOnlineExamCategory = viewModel::openOnlineExamForCategory,
            onOpenBrahmastramCategory = viewModel::openBrahmastramForCategory,
            onOpenTopperCategory = viewModel::openTopperForCategory,
            onOpenRapidFireCategory = viewModel::openRapidFireCategory
        )

        AppTab.EXAMS -> ExamScreen(
            uiState = uiState,
            onSelectSubject = viewModel::selectExamSubject,
            onSelectFormat = viewModel::selectExamFormat,
            onRecordMcqResult = viewModel::recordMcqResult,
            onRecordWrongMcqs = viewModel::recordWrongMcqQuestionsSilently,
            onAttachExamPhotoUri = viewModel::attachExamPhotoUri,
            onClearExamPhoto = viewModel::clearPendingExamPhoto,
            onEvaluateSubjective = viewModel::evaluateSubjectiveExam,
            onClearEvaluation = viewModel::clearLatestExamEvaluation,
            onClearExamHistory = viewModel::clearExamHistory,
            onToggleExamSmartMode = viewModel::toggleExamSmartMode,
            onToggleExamVisualMode = viewModel::toggleExamVisualMode,
            onToggleExamTranslateMode = viewModel::toggleExamTranslateMode,
            onSelectExamTargetMarks = viewModel::setExamTargetMarks,
            onAttachExamChatPhotoUri = viewModel::attachExamChatPhotoUri,
            onClearExamChatPhoto = viewModel::clearPendingExamChatPhoto,
            onToggleExamSessionPause = viewModel::toggleExamSessionPause,
            onEndExamSession = viewModel::endExamSession,
            onClearExamChat = viewModel::clearExamChat,
            onSendExamChatMessage = viewModel::sendExamChatMessage,
            onToggleSpeakMessage = viewModel::toggleSpeakMessage,
            onOpenRapidFire = viewModel::openRapidFire,
            onShowSnackbar = onShowSnackbar,
            voiceInjectedText = voiceInjectedText,
            onConsumeVoiceInjectedText = viewModel::consumeVoiceInjectedText,
            examHallRemainingSeconds = viewModel.examHallRemainingSeconds,
            dateStudyState = dateStudyState,
            gamificationState = gamificationState,
            readChapterKeys = readChapterKeys,
            onChangeExamDate = viewModel::openDateStudyChangeDate,
            onOpenReadingForSubject = { subj -> viewModel.openUnifiedReadingLearning(subject = subj) },
            onOpenVault = viewModel::openExamVault
        )

        AppTab.TOPPER -> TopperScreen(
            topperState = topperState,
            inferenceMode = uiState.inferenceMode,
            scorePredictor = uiState.scorePredictor,
            savedPdfCount = savedPdfCount,
            onSelectTrack = viewModel::selectTopperTrack,
            onToggleTwistedChallenge = viewModel::toggleTopperTwistedChallenge,
            onToggleFullBlueprint = viewModel::toggleTopperFullBlueprint,
            onStartDailySet = viewModel::startDailyTopperSet,
            onStart15MinCapsule = viewModel::start15MinOfflineCapsule,
            onGenerateInlineQuestions = viewModel::generateInlineCustomTopperSet,
            onStartMistakeRecovery = viewModel::startMistakeRecoveryTest,
            onSelectTimingBucket = viewModel::setTopperTimingBucket,
            onToggleTimerPause = viewModel::toggleTopperTimerPause,
            onExitActivePaper = viewModel::exitTopperActivePaper,
            onSelectMcqOption = viewModel::selectTopperMcqAnswer,
            onUpdateTypedAnswer = viewModel::updateTopperTypedAnswer,
            onAddPhotoUri = viewModel::addTopperQuestionPhotoUri,
            onRemovePhoto = viewModel::removeTopperQuestionPhoto,
            onSubmitPaper = viewModel::submitTopperPaper,
            onOpenMapBoard = viewModel::openMapBoard,
            onOpenRapidFire = viewModel::openRapidFire,
            onOpenBrahmastram = {
                viewModel.openBrahmastram(topperState.selectedTrack.linkedSubject)
            },
            onOpenPocketBook = { viewModel.openPocketBook() },
            onOpenSavedPdfs = viewModel::openSavedPdfLibrary,
            onFocusSubject = { subj ->
                viewModel.selectTab(AppTab.SUBJECTS)
                viewModel.openSubjectDetail(subj)
            },
            onShowSnackbar = onShowSnackbar,
            onOpenHundredSet = viewModel::openHundredSetWorkspace
        )

        AppTab.MODEL_HUB -> ModelManagerScreen(
            uiState = uiState,
            onlineAiConfig = onlineAiConfig,
            onSelectOnlineProvider = viewModel::selectOnlineAiProvider,
            onSelectApiKeySlot = viewModel::selectOnlineApiKeySlot,
            onSaveAndVerifyApiKey = viewModel::saveAndVerifyOnlineApiKey,
            onSaveAndVerifyApiKeySlot = viewModel::saveAndVerifyOnlineApiKeySlot,
            onClearApiKey = viewModel::clearOnlineApiKey,
            onClearApiKeySlot = viewModel::clearOnlineApiKeySlot,
            onResetExhaustedApiKeys = viewModel::resetExhaustedOnlineApiKeys,
            onSelectSlotModelOverride = viewModel::selectOnlineSlotModelOverride,
            onRefreshSlotLiveModels = viewModel::refreshOnlineModelsForSlot,
            onImportGgufUri = viewModel::importGgufFromUri,
            onScanModels = viewModel::scanGgufModels,
            onCreateDiagnosticGguf = viewModel::createDiagnosticGgufTestFile,
            onLoadModel = viewModel::loadModelFile,
            onUnloadModel = viewModel::unloadModel,
            onDeleteModel = viewModel::deleteModelFile,
            onToggleInferenceMode = viewModel::toggleInferenceMode,
            onUpdateLlamaConfig = viewModel::updateLlamaConfig,
            onUpdateTtsVoiceSettings = viewModel::updateTtsVoiceSettings,
            onTestTtsVoice = viewModel::testTtsVoice,
            onRefreshTtsVoices = viewModel::refreshTtsVoices,
            onClearChatHistory = viewModel::clearChatHistory,
            onDismissStatusBanner = viewModel::dismissModelStatusBanner,
            backupStatusMessage = backupStatusMessage,
            onExportBackupUri = viewModel::exportProgressBackup,
            onImportBackupUri = viewModel::importProgressBackup,
            onDismissBackupStatus = viewModel::clearBackupStatus,
            secretRecoveryKey = secretRecoveryKey,
            onOpenRecoveryKeyBackup = { viewModel.openRecoveryBackup(0) },
            brandingState = brandingState,
            appLockState = appLockState,
            onSelectLauncherDisguise = viewModel::selectLauncherDisguise,
            onPrepareSystemPicker = viewModel::suppressNextStartLockForSystemPicker,
            onPickCustomLogoUri = viewModel::setCustomGalleryLogo,
            onResetCustomLogo = viewModel::resetCustomGalleryLogo,
            onSaveCustomAppTitle = viewModel::setCustomAppTitle,
            onResetCustomAppTitle = viewModel::resetCustomAppTitle,
            onDismissBrandingStatus = viewModel::clearBrandingStatus,
            onEnableOrUpdateAppLockPin = viewModel::enableOrUpdateAppLockPin,
            onEnableExistingAppLock = viewModel::enableExistingAppLock,
            onDisableAppLockWithPinVerify = viewModel::disableAppLockWithPinVerification,
            onToggleBiometricUnlock = viewModel::setBiometricUnlockEnabled,
            onTestLockNow = viewModel::lockAppNowForTesting,
            onDismissAppLockStatus = viewModel::clearLockStatus,
            personalAssistantState = personalAssistantState,
            onTogglePersonalAssistant = viewModel::setPersonalAssistantEnabled,
            onUpdatePersonalAssistantName = viewModel::updatePersonalAssistantName,
            onImportPersonalAssistantModelUri = viewModel::importPersonalAssistantModelUri,
            onSelectPersonalAssistantVoiceGender = viewModel::selectPersonalAssistantVoiceGender,
            onClearPersonalAssistantMemory = viewModel::clearPersonalAssistantChatMemory,
            onDismissPersonalAssistantStatus = viewModel::dismissPersonalAssistantStatus,
            onToggleFloatingAiHelp = viewModel::toggleFloatingAiHelp,
            onToggleFloatingRaj = viewModel::toggleFloatingRaj,
            onToggleFloatingD = viewModel::toggleFloatingD,
            onSaveUniversalApi = viewModel::saveUniversalApiSettings,
            onTestUniversalApi = viewModel::testUniversalApiConnection
        )
    }
}
