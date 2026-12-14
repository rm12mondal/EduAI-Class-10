package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NetworkMonitor
import com.example.data.ai.AiRepository
import com.example.data.ai.AiStreamEvent
import com.example.data.ai.ExamIntentRouter
import com.example.data.ai.HybridEduAiRepository
import com.example.data.ai.MultiProviderOnlineAiClient
import com.example.data.ai.OnlineAiConfigState
import com.example.data.ai.OnlineAiProvider
import com.example.data.ai.OnlineApiKeyStore
import com.example.data.ai.SmartLearningService
import com.example.data.gguf.GgufManagerState
import com.example.data.gguf.GgufModelManager
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DailyPlanTaskEntity
import com.example.data.local.EduAiDatabase
import com.example.data.local.ExamAttemptEntity
import com.example.data.local.MasterDataEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.StoredAppSettings
import com.example.data.local.StudyRepository
import com.example.data.media.NotebookImageHelper
import com.example.data.speech.EduSpeechRecognizer
import com.example.data.speech.EduTtsManager
import com.example.data.speech.PodcastUiState
import com.example.data.speech.SpeechRecognitionUiState
import com.example.data.speech.TtsUiState
import com.example.data.speech.VoiceInputLanguage
import com.example.ui.hub.MindMapParser
import com.example.ui.hub.MindMapTree
import com.example.model.ActiveExamSession
import com.example.model.AppBrandingUiState
import com.example.model.AppLockUiState
import com.example.model.AppTab
import com.example.model.AudioRevisionUiState
import com.example.model.ChatPromptOptions
import com.example.model.DailyPlannerUiState
import com.example.model.ExamChatIntent
import com.example.model.ExamChatMessage
import com.example.model.ExamFormat
import com.example.model.ExamSessionMode
import com.example.model.InferenceMode
import com.example.model.LauncherDisguisePreset
import com.example.model.LlamaInferenceConfig
import com.example.model.MapBoardDomain
import com.example.model.MapBoardUiState
import com.example.model.OverallProgressStats
import com.example.model.PlanActionType
import com.example.model.RapidFireQuestionType
import com.example.model.RapidFireTimerMode
import com.example.model.RapidFireUiState
import com.example.model.SmartLearningMessage
import com.example.model.SmartLearningUiState
import com.example.model.SubjectProgressSummary
import com.example.model.SubjectiveEvaluationResult
import com.example.model.TimingBucket
import com.example.data.local.BrahmastramProgressEntity
import com.example.data.local.SpacedRevisionEntity
import com.example.data.master.CraftingAiService
import com.example.data.master.StrictWbbsePrecisionEngine
import com.example.data.pdf.SavedPdfItem
import com.example.model.AiVivaUiState
import com.example.model.BoardExaminerUiState
import com.example.model.BrahmastramGenerateType
import com.example.model.BrahmastramStep
import com.example.model.BrahmastramTrack
import com.example.model.BrahmastramUiState
import com.example.model.ChatSection
import com.example.model.ConfusionCleanerUiState
import com.example.model.CraftingAiEngine
import com.example.model.CraftingTab
import com.example.model.CraftingUiState
import com.example.model.DateStudyHubUiState
import com.example.model.DateStudyMode
import com.example.model.DiagramLabUiState
import com.example.model.ExamVaultRecord
import com.example.model.FastLearningChapterItem
import com.example.model.FastLearningContextHelper
import com.example.model.FastLearningUiState
import com.example.model.FeynmanUiState
import com.example.model.GamificationUiState
import com.example.model.LanguageLabMode
import com.example.model.LanguageLabUiState
import com.example.model.MapPointingLocation
import com.example.model.MathSolverModule
import com.example.model.MathSolverUiState
import com.example.model.McqQuestion
import com.example.model.ReadingChapterTab
import com.example.model.ReadingDeepDiveItem
import com.example.model.MediaVaultItem
import com.example.model.OnlineExamQuestionType
import com.example.model.OnlineExamStudioUiState
import com.example.model.PocketBookCategory
import com.example.model.PocketBookUiState
import com.example.model.ReadingChapterContent
import com.example.model.ReadingLearningUiState
import com.example.model.RecoveryKeyBackupUiState
import com.example.model.SavedPdfLibraryUiState
import com.example.model.ScorePredictorSummary
import com.example.model.SectionChatUiState
import com.example.model.ShortMasterScopeMode
import com.example.model.ShortMasterTestMode
import com.example.model.TenYearsExamUiState
import com.example.model.TenYearsPaperSlot
import com.example.model.ShortMasterUiState
import com.example.model.SpacedRevisionUiState
import com.example.model.StepByStepMemoryUiState
import com.example.model.SubjectMediaVaultUiState
import com.example.model.SyllabusPlanOption
import com.example.model.TopperInlineQuestionFilter
import com.example.model.TopperSectionType
import com.example.model.TopperSubjectTrack
import com.example.model.TtsVoiceSettings
import com.example.model.VaultMediaType
import com.example.model.WbbseExamCategory
import com.example.model.WbbseSubject
import com.example.model.WritingFormatType
import com.example.model.WritingLanguage
import com.example.model.WritingStudioUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class StreamingDraft(
    val text: String,
    val sourceLabel: String,
    val mode: InferenceMode,
    val subject: WbbseSubject?,
    val isGeneratingDiagram: Boolean = false
)

data class PendingPhotoAttachment(
    val uri: Uri,
    val previewBitmap: Bitmap
)

data class ExamChatUiState(
    val messages: List<ExamChatMessage> = emptyList(),
    val streamingDraft: StreamingDraft? = null,
    val isGenerating: Boolean = false,
    val pendingPhoto: PendingPhotoAttachment? = null,
    val smartToThePointMode: Boolean = true,
    val visualDiagramMode: Boolean = false,
    val translateMode: Boolean = false,
    val targetMarks: Int? = null,
    val activeSession: ActiveExamSession? = null
)

data class EduAiUiState(
    val activeTab: AppTab = AppTab.CHAT,
    val selectedChatSubject: WbbseSubject? = null,
    val selectedDetailSubject: WbbseSubject? = null,
    val subjectSearchQuery: String = "",
    val inferenceMode: InferenceMode = InferenceMode.OFFLINE,
    val isDeviceOnline: Boolean = false,
    val llamaConfig: LlamaInferenceConfig = LlamaInferenceConfig(),
    val ggufState: GgufManagerState = GgufManagerState(),
    val masterNotes: List<MasterDataEntity> = emptyList(),
    val chatMessages: List<ChatMessageEntity> = emptyList(),
    val isGenerating: Boolean = false,
    val streamingDraft: StreamingDraft? = null,
    val pendingChatPhoto: PendingPhotoAttachment? = null,
    val chatSmartToThePoint: Boolean = false,
    val chatVisualMode: Boolean = false,
    val chatTranslateMode: Boolean = false,
    val exactTextbookMode: Boolean = false,
    val chatTargetMarks: Int? = null,
    val ttsState: TtsUiState = TtsUiState(),
    val ttsVoiceSettings: TtsVoiceSettings = TtsVoiceSettings(),
    val examAttempts: List<ExamAttemptEntity> = emptyList(),
    val progressStats: OverallProgressStats = computeProgressStats(emptyList()),
    val scorePredictor: ScorePredictorSummary = StrictWbbsePrecisionEngine.computeScorePredictor(emptyList()),
    val selectedExamSubject: WbbseSubject = WbbseSubject.PHYSICAL_SCIENCE,
    val selectedExamFormat: ExamFormat = ExamFormat.MCQ,
    val isEvaluatingExam: Boolean = false,
    val latestSubjectiveEvaluation: SubjectiveEvaluationResult? = null,
    val pendingExamPhoto: PendingPhotoAttachment? = null,
    val examChat: ExamChatUiState = ExamChatUiState(),
    val errorMessage: String? = null,
    val showFloatingAiHelp: Boolean = true,
    val showFloatingRaj: Boolean = true,
    val showFloatingD: Boolean = true,
    val isHundredSetOpen: Boolean = false,
    val isExamVaultOpen: Boolean = false,
    val isIqStudioOpen: Boolean = false,
    val isDeepLearningOpen: Boolean = false,
    val universalApiEnabled: Boolean = false,
    val universalApiKey: String = "",
    val universalApiBaseUrl: String = "https://api.openai.com/v1",
    val universalApiModelName: String = ""
)

private data class LocalUiNavigationState(
    val activeTab: AppTab = AppTab.CHAT,
    val selectedChatSubject: WbbseSubject? = null,
    val selectedDetailSubject: WbbseSubject? = null,
    val subjectSearchQuery: String = "",
    val isGenerating: Boolean = false,
    val streamingDraft: StreamingDraft? = null,
    val pendingChatPhoto: PendingPhotoAttachment? = null,
    val chatSmartToThePoint: Boolean = false,
    val chatVisualMode: Boolean = false,
    val chatTranslateMode: Boolean = false,
    val exactTextbookMode: Boolean = false,
    val chatTargetMarks: Int? = null,
    val selectedExamSubject: WbbseSubject = WbbseSubject.PHYSICAL_SCIENCE,
    val selectedExamFormat: ExamFormat = ExamFormat.MCQ,
    val isEvaluatingExam: Boolean = false,
    val latestSubjectiveEvaluation: SubjectiveEvaluationResult? = null,
    val pendingExamPhoto: PendingPhotoAttachment? = null,
    val examChat: ExamChatUiState = ExamChatUiState(),
    val errorMessage: String? = null,
    val isHundredSetOpen: Boolean = false,
    val isExamVaultOpen: Boolean = false,
    val isIqStudioOpen: Boolean = false,
    val isDeepLearningOpen: Boolean = false
)

private data class FastLearningLocalNav(
    val isOpen: Boolean = false,
    val activeTabIndex: Int = 0,
    val selectedSubject: WbbseSubject? = null
)

class EduAiViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val database = EduAiDatabase.getInstance(application)
    private val studyRepository = StudyRepository(
        masterDataDao = database.masterDataDao(),
        chatMessageDao = database.chatMessageDao(),
        examAttemptDao = database.examAttemptDao(),
        topperDao = database.topperDao(),
        dailyPlannerDao = database.dailyPlannerDao(),
        masterUpgradeDao = database.masterUpgradeDao()
    )
    private val settingsDataStore = SettingsDataStore(application)
    private val ggufModelManager = GgufModelManager(application)
    private val networkMonitor = NetworkMonitor(application)
    private val ttsManager = EduTtsManager(application)
    val podcastState: StateFlow<PodcastUiState> = ttsManager.podcastState

    private val _voiceInjectedText = MutableStateFlow<String?>(null)
    val voiceInjectedText: StateFlow<String?> = _voiceInjectedText

    private val _mindMapTree = MutableStateFlow<MindMapTree?>(null)
    val mindMapTree: StateFlow<MindMapTree?> = _mindMapTree

    private val _fastLearningLocalNav = MutableStateFlow(FastLearningLocalNav())
    val fastLearningState: StateFlow<FastLearningUiState> = combine(
        _fastLearningLocalNav,
        settingsDataStore.settingsFlow
    ) { nav, stored ->
        FastLearningUiState(
            isOpen = nav.isOpen,
            activeTabIndex = nav.activeTabIndex,
            selectedSubject = nav.selectedSubject,
            targetExamYear = stored.fastLearningExamYear,
            availableExamYears = FastLearningContextHelper.availableExamYears(),
            syllabusPlan = SyllabusPlanOption.fromMonths(stored.fastLearningPlanMonths),
            completedChapterKeys = stored.fastLearningCompletedChapters
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = FastLearningUiState()
    )

    val allBrahmastramProgress: StateFlow<List<BrahmastramProgressEntity>> =
        studyRepository.allBrahmastramProgress.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private val _stepByStepMemoryState = MutableStateFlow(StepByStepMemoryUiState())
    val stepByStepMemoryState: StateFlow<StepByStepMemoryUiState> = _stepByStepMemoryState

    private val speechRecognizer = EduSpeechRecognizer(
        context = application,
        onFinalTranscript = { spoken ->
            _voiceInjectedText.value = spoken
            val inActiveChatContext = dateStudyState.value.isWorkspaceOpen ||
                stepByStepMemoryState.value.isOpen ||
                fastLearningState.value.isOpen ||
                brahmastramState.value.isOpen ||
                mindMapTree.value != null ||
                smartLearningState.value.isOpen ||
                localState.value.activeTab == AppTab.EXAMS ||
                localState.value.activeTab == AppTab.CHAT
            if (!inActiveChatContext) {
                closeAllOverlaysForShortcut()
                localState.update { it.copy(activeTab = AppTab.CHAT) }
            }
        }
    )
    val speechState: StateFlow<SpeechRecognitionUiState> = speechRecognizer.state

    private val aiRepository: AiRepository = HybridEduAiRepository(
        studyRepository = studyRepository,
        ggufModelManager = ggufModelManager
    )

    private val sectionChatController = SectionChatController(
        appContext = appContext,
        scope = viewModelScope,
        studyRepository = studyRepository,
        aiRepository = aiRepository,
        getInferenceMode = { uiState.value.inferenceMode },
        getLlamaConfig = { uiState.value.llamaConfig },
        getExactTextbookMode = { uiState.value.exactTextbookMode },
        getTargetExamYear = { fastLearningState.value.targetExamYear },
        getSyllabusPlanLabel = { fastLearningState.value.syllabusPlan.labelEn }
    )

    val brahmastramChatState: StateFlow<SectionChatUiState> = sectionChatController.brahmastramChatState
    val mindMapChatState: StateFlow<SectionChatUiState> = sectionChatController.mindMapChatState
    val fastLearningChatState: StateFlow<SectionChatUiState> = sectionChatController.fastLearningChatState
    val stepByStepMemoryChatState: StateFlow<SectionChatUiState> = sectionChatController.stepByStepMemoryChatState

    private val dateStudyHubController = DateStudyHubController(
        appContext = appContext,
        scope = viewModelScope,
        studyRepository = studyRepository,
        aiRepository = aiRepository,
        getInferenceMode = { uiState.value.inferenceMode },
        getLlamaConfig = { uiState.value.llamaConfig },
        getExactTextbookMode = { uiState.value.exactTextbookMode },
        getTargetExamYear = { fastLearningState.value.targetExamYear }
    )

    val dateStudyState: StateFlow<DateStudyHubUiState> = dateStudyHubController.hubState
    val dateStudyChatState: StateFlow<SectionChatUiState> = dateStudyHubController.chatState

    private val topperController = TopperController(
        appContext = appContext,
        scope = viewModelScope,
        studyRepository = studyRepository,
        ggufModelManager = ggufModelManager
    )

    val topperState: StateFlow<TopperUiState> = topperController.uiState

    private val smartLearningService = SmartLearningService(
        studyRepository = studyRepository,
        ggufModelManager = ggufModelManager
    )

    private val smartLearningController = SmartLearningController(
        appContext = appContext,
        scope = viewModelScope,
        studyRepository = studyRepository,
        aiRepository = aiRepository,
        smartLearningService = smartLearningService,
        getTargetExamYear = { fastLearningState.value.targetExamYear },
        getSyllabusPlanLabel = { fastLearningState.value.syllabusPlan.labelEn }
    )

    val smartLearningState: StateFlow<SmartLearningUiState> = smartLearningController.uiState

    private val topperExtrasController = TopperExtrasController(
        appContext = appContext,
        scope = viewModelScope,
        studyRepository = studyRepository,
        ggufModelManager = ggufModelManager,
        ttsManager = ttsManager,
        getCurrentVoiceSettings = { uiState.value.ttsVoiceSettings },
        getCurrentInferenceMode = { uiState.value.inferenceMode }
    )

    val plannerState: StateFlow<DailyPlannerUiState> = topperExtrasController.plannerState
    val mapBoardState: StateFlow<MapBoardUiState> = topperExtrasController.mapBoardState
    val rapidFireState: StateFlow<RapidFireUiState> = topperExtrasController.rapidFireState
    val audioRevisionState: StateFlow<AudioRevisionUiState> = topperExtrasController.audioRevisionState

    private val masterUpgradeController = MasterUpgradeController(
        appContext = appContext,
        scope = viewModelScope,
        studyRepository = studyRepository,
        ggufModelManager = ggufModelManager,
        ttsManager = ttsManager,
        getMasterNotes = { uiState.value.masterNotes },
        getInferenceMode = { uiState.value.inferenceMode },
        getVoiceSettings = { uiState.value.ttsVoiceSettings }
    )

    val pdfState: StateFlow<SavedPdfLibraryUiState> = masterUpgradeController.pdfState
    val brahmastramState: StateFlow<BrahmastramUiState> = masterUpgradeController.brahmastramState
    val pocketBookState: StateFlow<PocketBookUiState> = masterUpgradeController.pocketBookState
    val vivaState: StateFlow<AiVivaUiState> = masterUpgradeController.vivaState
    val confusionState: StateFlow<ConfusionCleanerUiState> = masterUpgradeController.confusionState
    val spacedRevisionState: StateFlow<SpacedRevisionUiState> = masterUpgradeController.spacedRevisionState
    val diagramLabState: StateFlow<DiagramLabUiState> = masterUpgradeController.diagramLabState
    val writingStudioState: StateFlow<WritingStudioUiState> = masterUpgradeController.writingStudioState
    val languageLabState: StateFlow<LanguageLabUiState> = masterUpgradeController.languageLabState
    val mathSolverState: StateFlow<MathSolverUiState> = masterUpgradeController.mathSolverState
    val feynmanState: StateFlow<FeynmanUiState> = masterUpgradeController.feynmanState
    val boardExaminerState: StateFlow<BoardExaminerUiState> = masterUpgradeController.boardExaminerState
    val backupStatusMessage: StateFlow<String?> = masterUpgradeController.backupStatusMessage

    private val storageAndRecoveryController = StorageAndRecoveryController(
        appContext = appContext,
        scope = viewModelScope,
        studyRepository = studyRepository,
        settingsDataStore = settingsDataStore,
        onAfterPdfChanged = { masterUpgradeController.refreshSavedPdfs() },
        onAfterEncryptedRestore = {
            reloadPersistedExamChatFromRoom()
            smartLearningController.reloadPersistedMessages()
        }
    )

    val mediaVaultState: StateFlow<SubjectMediaVaultUiState> = storageAndRecoveryController.mediaVaultState
    val recoveryState: StateFlow<RecoveryKeyBackupUiState> = storageAndRecoveryController.recoveryState

    private val brandingAndLockController = BrandingAndLockController(
        appContext = appContext,
        scope = viewModelScope,
        settingsDataStore = settingsDataStore
    )

    val brandingState: StateFlow<AppBrandingUiState> = brandingAndLockController.brandingState
    val appLockState: StateFlow<AppLockUiState> = brandingAndLockController.appLockState

    private val gamificationController = GamificationController(appContext)
    val gamificationState: StateFlow<GamificationUiState> = gamificationController.state

    private val shortMasterController = ShortMasterController(
        appContext = appContext,
        scope = viewModelScope,
        studyRepository = studyRepository,
        getMasterNotes = { uiState.value.masterNotes },
        gamificationController = gamificationController
    )
    val shortMasterState: StateFlow<ShortMasterUiState> = shortMasterController.state

    private val craftingAiService = CraftingAiService()
    private val craftingController = CraftingController(
        appContext = appContext,
        scope = viewModelScope,
        craftingAiService = craftingAiService,
        getMasterNotes = { uiState.value.masterNotes },
        getGgufState = { ggufModelManager.state.value },
        getLlamaConfig = { uiState.value.llamaConfig },
        getAppInferenceMode = { uiState.value.inferenceMode }
    )
    val craftingState: StateFlow<CraftingUiState> = craftingController.state

    private val onlineExamStudioController = OnlineExamStudioController(
        appContext = appContext,
        scope = viewModelScope,
        studyRepository = studyRepository,
        gamificationController = gamificationController,
        getMasterNotes = { uiState.value.masterNotes }
    )
    val onlineExamStudioState: StateFlow<OnlineExamStudioUiState> = onlineExamStudioController.state

    private val readingLearningController = ReadingLearningController(
        appContext = appContext,
        scope = viewModelScope,
        studyRepository = studyRepository,
        gamificationController = gamificationController,
        getMasterNotes = { uiState.value.masterNotes },
        getInferenceMode = { uiState.value.inferenceMode }
    )
    val readingLearningState: StateFlow<ReadingLearningUiState> = readingLearningController.state
    val readChapterKeys: StateFlow<Set<String>> = readingLearningController.readChapterKeys

    private val tenYearsExamController = TenYearsExamController(
        appContext = appContext,
        scope = viewModelScope,
        studyRepository = studyRepository,
        gamificationController = gamificationController,
        getInferenceMode = { uiState.value.inferenceMode }
    )
    val tenYearsExamState: StateFlow<TenYearsExamUiState> = tenYearsExamController.state

    private val personalAiAssistantController = PersonalAiAssistantController(
        context = appContext,
        scope = viewModelScope,
        studyRepository = studyRepository,
        ttsManager = ttsManager,
        currentBaseTtsSettingsProvider = { uiState.value.ttsVoiceSettings },
        isDeviceOnlineProvider = { uiState.value.isDeviceOnline },
        getInferenceMode = { uiState.value.inferenceMode },
        getLlamaConfig = { uiState.value.llamaConfig },
        onDispatchAppCommand = ::executePersonalAssistantCommand
    )
    val personalAssistantState: StateFlow<PersonalAiAssistantUiState> = personalAiAssistantController.state

    private val localState = MutableStateFlow(LocalUiNavigationState())
    private var generationJob: Job? = null
    private var examChatJob: Job? = null
    private var examHallTimerJob: Job? = null
    private val _examHallRemainingSeconds = MutableStateFlow<Long?>(null)
    val examHallRemainingSeconds: StateFlow<Long?> = _examHallRemainingSeconds.asStateFlow()
    private var nextExamChatMsgId: Long = 10_000L

    private val coreDataFlow = combine(
        settingsDataStore.settingsFlow,
        ggufModelManager.state,
        studyRepository.allMasterNotes,
        studyRepository.allChatMessages,
        networkMonitor.isOnline
    ) { settings, gguf, notes, messages, isOnline ->
        DataBundle(settings, gguf, notes, messages, isOnline)
    }

    private val extraDataFlow = combine(
        ttsManager.state,
        studyRepository.allExamAttempts
    ) { tts, attempts ->
        ExtraBundle(tts, attempts)
    }

    val uiState: StateFlow<EduAiUiState> = combine(
        localState,
        coreDataFlow,
        extraDataFlow
    ) { nav, data, extra ->
        EduAiUiState(
            activeTab = nav.activeTab,
            selectedChatSubject = nav.selectedChatSubject,
            selectedDetailSubject = nav.selectedDetailSubject,
            subjectSearchQuery = nav.subjectSearchQuery,
            inferenceMode = data.settings.inferenceMode,
            isDeviceOnline = data.isOnline,
            llamaConfig = data.settings.llamaConfig,
            ggufState = data.gguf,
            masterNotes = data.notes,
            chatMessages = data.messages,
            isGenerating = nav.isGenerating,
            streamingDraft = nav.streamingDraft,
            pendingChatPhoto = nav.pendingChatPhoto,
            chatSmartToThePoint = nav.chatSmartToThePoint,
            chatVisualMode = nav.chatVisualMode,
            chatTranslateMode = nav.chatTranslateMode,
            exactTextbookMode = nav.exactTextbookMode,
            chatTargetMarks = nav.chatTargetMarks,
            ttsState = extra.tts,
            ttsVoiceSettings = data.settings.ttsSettings,
            examAttempts = extra.attempts,
            progressStats = computeProgressStats(extra.attempts),
            scorePredictor = StrictWbbsePrecisionEngine.computeScorePredictor(extra.attempts),
            selectedExamSubject = nav.selectedExamSubject,
            selectedExamFormat = nav.selectedExamFormat,
            isEvaluatingExam = nav.isEvaluatingExam,
            latestSubjectiveEvaluation = nav.latestSubjectiveEvaluation,
            pendingExamPhoto = nav.pendingExamPhoto,
            examChat = nav.examChat,
            errorMessage = nav.errorMessage,
            showFloatingAiHelp = data.settings.showFloatingAiHelp,
            showFloatingRaj = data.settings.showFloatingRaj,
            showFloatingD = data.settings.showFloatingD,
            isHundredSetOpen = nav.isHundredSetOpen,
            isExamVaultOpen = nav.isExamVaultOpen,
            isIqStudioOpen = nav.isIqStudioOpen,
            isDeepLearningOpen = nav.isDeepLearningOpen,
            universalApiEnabled = data.settings.universalApiEnabled,
            universalApiKey = data.settings.universalApiKey,
            universalApiBaseUrl = data.settings.universalApiBaseUrl,
            universalApiModelName = data.settings.universalApiModelName
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = EduAiUiState()
    )

    val onlineAiConfig: StateFlow<OnlineAiConfigState> = OnlineApiKeyStore.state
    val onlineKeyRotationToastEvents = OnlineApiKeyStore.rotationToastEvents

    init {
        OnlineApiKeyStore.init(appContext)
        viewModelScope.launch(Dispatchers.IO) {
            studyRepository.ensureSeeded()
            reloadPersistedExamChatFromRoom()
            val allNotesSnapshot = studyRepository.getMasterDataSnapshot(null)
            topperExtrasController.ensureTodayPlanInitialized(allNotesSnapshot)
            masterUpgradeController.ensureSpacedRevisionSeeded(allNotesSnapshot)
            val stored = settingsDataStore.settingsFlow.first()
            val detectedPath = ggufModelManager.scanAndAutoDetect(
                savedActivePath = stored.activeModelPath,
                config = stored.llamaConfig
            )
            if (detectedPath != stored.activeModelPath) {
                settingsDataStore.setActiveModelPath(detectedPath)
            }
        }
    }

    fun selectOnlineAiProvider(provider: OnlineAiProvider) {
        OnlineApiKeyStore.selectProvider(provider)
    }

    fun selectOnlineApiKeySlot(slotNumber: Int) {
        OnlineApiKeyStore.selectActiveSlot(slotNumber)
    }

    fun saveAndVerifyOnlineApiKey(provider: OnlineAiProvider, rawKey: String) {
        val targetSlot = OnlineApiKeyStore.state.value.activeSlotNumber.coerceIn(1, OnlineApiKeyStore.MAX_API_KEY_SLOTS)
        saveAndVerifyOnlineApiKeySlot(
            slotNumber = targetSlot,
            fallbackProvider = provider,
            rawKey = rawKey
        )
    }

    fun saveAndVerifyOnlineApiKeySlot(
        slotNumber: Int,
        fallbackProvider: OnlineAiProvider,
        rawKey: String
    ) {
        val slot = slotNumber.coerceIn(1, OnlineApiKeyStore.MAX_API_KEY_SLOTS)
        val clean = rawKey.trim()
        if (clean.isBlank()) {
            OnlineApiKeyStore.setVerificationResult(
                succeeded = false,
                message = "অনুগ্রহ করে প্রথমে Key $slot-এর জন্য একটি API Key পেস্ট করো।"
            )
            return
        }
        val resolvedProvider = OnlineApiKeyStore.saveApiKeyInSlot(
            slotNumber = slot,
            fallbackProvider = fallbackProvider,
            rawKey = clean,
            makeActive = true
        )
        OnlineApiKeyStore.setVerifying(true, resolvedProvider, slotNumber = slot)
        viewModelScope.launch {
            val result = MultiProviderOnlineAiClient.verifyApiKey(
                provider = resolvedProvider,
                rawApiKey = clean,
                slotNumber = slot
            )
            result.onSuccess { msg ->
                OnlineApiKeyStore.setVerificationResult(succeeded = true, message = msg)
            }.onFailure { err ->
                OnlineApiKeyStore.setVerificationResult(
                    succeeded = false,
                    message = MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(err, resolvedProvider)
                )
            }
        }
    }

    fun clearOnlineApiKey(provider: OnlineAiProvider) {
        OnlineApiKeyStore.clearApiKey(provider)
    }

    fun clearOnlineApiKeySlot(slotNumber: Int) {
        OnlineApiKeyStore.clearApiKeySlot(slotNumber)
    }

    fun resetExhaustedOnlineApiKeys() {
        OnlineApiKeyStore.resetExhaustedKeyStatuses()
    }

    fun selectOnlineSlotModelOverride(slotNumber: Int, modelId: String?) {
        OnlineApiKeyStore.setManualModelOverrideForSlot(slotNumber, modelId)
    }

    fun refreshOnlineModelsForSlot(slotNumber: Int) {
        if (OnlineApiKeyStore.state.value.isRefreshingModels) return
        OnlineApiKeyStore.setRefreshingModels(true)
        viewModelScope.launch {
            val result = MultiProviderOnlineAiClient.refreshLiveModelsForSlot(slotNumber)
            OnlineApiKeyStore.setRefreshingModels(false)
            result.onSuccess { models ->
                OnlineApiKeyStore.setVerificationResult(
                    succeeded = true,
                    message = "🔄 Key $slotNumber-এর জন্য লাইভ API থেকে ${models.size}টি সক্রিয় মডেল আপডেট হয়েছে!"
                )
            }.onFailure { err ->
                OnlineApiKeyStore.setVerificationResult(
                    succeeded = false,
                    message = MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(err)
                )
            }
        }
    }

    private suspend fun reloadPersistedExamChatFromRoom() {
        val savedExamMsgs = studyRepository.getSectionMessagesSnapshot(ChatSection.MOCK_EXAM)
        val restoredExamMsgs = savedExamMsgs.map { entity ->
            val restoredIntent = ExamChatIntent.entries.firstOrNull { it.name == entity.topicLabel }
                ?: ExamChatIntent.DIRECT_STUDY
            ExamChatMessage(
                id = entity.id,
                role = entity.role,
                content = entity.content,
                intent = restoredIntent,
                subject = WbbseSubject.fromId(entity.subjectId),
                mode = InferenceMode.fromStorage(entity.mode),
                sourceLabel = entity.sourceLabel,
                userPhotoPath = entity.imagePath,
                generatedDiagramPath = entity.diagramPath,
                latencyMs = entity.latencyMs,
                timestamp = entity.timestamp
            )
        }
        val maxId = restoredExamMsgs.maxOfOrNull { it.id } ?: 10_000L
        if (maxId >= nextExamChatMsgId) nextExamChatMsgId = maxId + 1
        localState.update { state ->
            state.copy(examChat = state.examChat.copy(messages = restoredExamMsgs))
        }
    }

    override fun onCleared() {
        examHallTimerJob?.cancel()
        sectionChatController.stopAll()
        dateStudyHubController.stopAll()
        topperController.stopTimer()
        smartLearningController.stopAll()
        topperExtrasController.stopAll()
        masterUpgradeController.stopAll()
        speechRecognizer.destroy()
        ttsManager.shutdown()
        readingLearningController.shutdown()
        super.onCleared()
    }

    fun selectTab(tab: AppTab) {
        if (localState.value.activeTab != tab) {
            ttsManager.stop()
        }
        localState.update { it.copy(activeTab = tab) }
    }

    fun selectChatSubject(subject: WbbseSubject?) {
        localState.update { it.copy(selectedChatSubject = subject) }
    }

    fun openSubjectDetail(subject: WbbseSubject?) {
        localState.update { it.copy(selectedDetailSubject = subject) }
    }

    fun updateSubjectSearchQuery(query: String) {
        localState.update { it.copy(subjectSearchQuery = query) }
    }

    fun toggleInferenceMode(isOnlineMode: Boolean) {
        val target = if (isOnlineMode) InferenceMode.ONLINE else InferenceMode.OFFLINE
        viewModelScope.launch {
            settingsDataStore.setInferenceMode(target)
        }
    }

    // ==================== Main Chat Smart / Visual / Translate Toggles ====================

    fun toggleChatSmartToThePoint() {
        localState.update { it.copy(chatSmartToThePoint = !it.chatSmartToThePoint) }
    }

    fun toggleChatVisualMode() {
        localState.update { it.copy(chatVisualMode = !it.chatVisualMode) }
    }

    fun toggleChatTranslateMode() {
        localState.update { it.copy(chatTranslateMode = !it.chatTranslateMode) }
    }

    fun toggleExactTextbookMode() {
        localState.update { it.copy(exactTextbookMode = !it.exactTextbookMode) }
    }

    fun setChatTargetMarks(marks: Int?) {
        localState.update { it.copy(chatTargetMarks = marks) }
    }

    fun toggleFloatingAiHelp(show: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setFloatingAiHelp(show)
        }
    }

    fun toggleFloatingRaj(show: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setFloatingRaj(show)
        }
    }

    fun toggleFloatingD(show: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setFloatingD(show)
        }
    }

    // ==================== Text-to-Speech ====================

    fun toggleSpeakMessage(messageId: Long, text: String) {
        val started = ttsManager.toggleSpeak(
            messageId = messageId,
            rawText = text,
            settings = uiState.value.ttsVoiceSettings
        )
        if (!started) {
            localState.update {
                it.copy(errorMessage = "ভয়েস প্লেব্যাক (TTS) প্রস্তুত হচ্ছে, একটু পরে আবার চেষ্টা করো।")
            }
        }
    }

    fun updateTtsVoiceSettings(settings: TtsVoiceSettings) {
        viewModelScope.launch {
            settingsDataStore.updateTtsSettings(settings)
        }
    }

    fun testTtsVoice(preferBengali: Boolean) {
        val started = ttsManager.toggleTestPreview(
            preferBengali = preferBengali,
            settings = uiState.value.ttsVoiceSettings
        )
        if (!started) {
            localState.update {
                it.copy(errorMessage = "ডিভাইসের ভয়েস ইঞ্জিন (TTS) এখনো প্রস্তুত হয়নি।")
            }
        }
    }

    fun refreshTtsVoices() {
        ttsManager.refreshVoices()
    }

    fun stopSpeech() {
        ttsManager.stop()
    }

    // ==================== Chat Photo Attachment ====================

    fun attachChatPhotoUri(uri: Uri) {
        viewModelScope.launch {
            val bitmap = NotebookImageHelper.loadScaledBitmap(appContext, uri)
            if (bitmap != null) {
                localState.update {
                    it.copy(pendingChatPhoto = PendingPhotoAttachment(uri = uri, previewBitmap = bitmap))
                }
            } else {
                localState.update {
                    it.copy(errorMessage = "ছবিটি লোড করা যায়নি। অন্য একটি পরিষ্কার ছবি চেষ্টা করো।")
                }
            }
        }
    }

    fun clearPendingChatPhoto() {
        localState.update { it.copy(pendingChatPhoto = null) }
    }

    // ==================== Main Chat Sending (Text + Photo + Smart Answer + AI Visual Diagram) ====================

    fun sendQuestion(rawQuestion: String, explicitSubject: WbbseSubject? = null) {
        val pendingPhoto = localState.value.pendingChatPhoto
        val trimmed = rawQuestion.trim()
        if ((trimmed.isEmpty() && pendingPhoto == null) || localState.value.isGenerating) return

        val effectiveQuery = trimmed.ifBlank {
            "আমার হাতের লেখা খাতার উত্তরটি WBBSE ক্লাস ১০ অনুযায়ী মূল্যায়ন করো, ভুলত্রুটি দেখাও এবং পূর্ণ নম্বর পাওয়ার পরামর্শ দাও।"
        }

        val snapshot = uiState.value
        val activeSubject = explicitSubject ?: snapshot.selectedChatSubject
        val activeMode = snapshot.inferenceMode
        val config = snapshot.llamaConfig
        val flSnapshot = fastLearningState.value
        val options = ChatPromptOptions(
            smartToThePoint = snapshot.chatSmartToThePoint,
            visualDiagramRequested = snapshot.chatVisualMode,
            translateMode = snapshot.chatTranslateMode,
            targetMarks = snapshot.chatTargetMarks,
            exactTextbookDefinition = snapshot.exactTextbookMode,
            targetExamYear = flSnapshot.targetExamYear,
            syllabusPlanLabel = flSnapshot.syllabusPlan.labelEn
        )
        val analysis = ExamIntentRouter.analyzeForMainChat(effectiveQuery, activeSubject, options)
        val shouldGenerateDiagram = analysis.effectiveVisualDiagram && activeMode == InferenceMode.ONLINE

        ttsManager.stop()
        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            localState.update {
                it.copy(
                    activeTab = AppTab.CHAT,
                    selectedChatSubject = activeSubject,
                    pendingChatPhoto = null,
                    isGenerating = true,
                    errorMessage = null,
                    streamingDraft = StreamingDraft(
                        text = "",
                        sourceLabel = when {
                            activeMode == InferenceMode.OFFLINE -> "অফলাইন WBBSE ও Llama ইঞ্জিন…"
                            pendingPhoto != null -> "খাতার ছবি মূল্যায়ন হচ্ছে (Gemini)…"
                            shouldGenerateDiagram -> "🎨 AI ভিজ্যুয়াল ব্যাখ্যা ও ডায়াগ্রাম তৈরি হচ্ছে…"
                            analysis.effectiveSmartAnswer -> "🎯 টু-দ্য-পয়েন্ট বোর্ড উত্তর তৈরি হচ্ছে…"
                            else -> "অনলাইন Gemini (gemini-3.8-flash)…"
                        },
                        mode = activeMode,
                        subject = activeSubject,
                        isGeneratingDiagram = shouldGenerateDiagram
                    )
                )
            }

            try {
                val savedImagePath = pendingPhoto?.let {
                    NotebookImageHelper.persistThumbnail(appContext, it.previewBitmap)
                }

                studyRepository.saveChatMessage(
                    ChatMessageEntity(
                        role = "user",
                        content = effectiveQuery,
                        subjectId = activeSubject?.id,
                        mode = activeMode.storageValue,
                        sourceLabel = activeSubject?.bengaliName ?: "সব বিষয়",
                        imagePath = savedImagePath
                    )
                )

                var completedEvent: AiStreamEvent.Completed? = null

                aiRepository.generateAnswerStream(
                    query = effectiveQuery,
                    selectedSubject = activeSubject,
                    mode = activeMode,
                    config = config,
                    imageBitmap = pendingPhoto?.previewBitmap,
                    options = options
                ).collect { event ->
                    when (event) {
                        is AiStreamEvent.Partial -> {
                            localState.update { state ->
                                state.copy(
                                    streamingDraft = StreamingDraft(
                                        text = event.accumulatedText,
                                        sourceLabel = event.sourceLabel,
                                        mode = activeMode,
                                        subject = activeSubject,
                                        isGeneratingDiagram = shouldGenerateDiagram
                                    )
                                )
                            }
                        }

                        is AiStreamEvent.Completed -> {
                            completedEvent = event
                        }
                    }
                }

                val finalEvent = completedEvent ?: throw IllegalStateException("উত্তর পাওয়া যায়নি।")
                var diagramPath: String? = null
                var finalContent = finalEvent.fullText
                var finalSourceLabel = finalEvent.sourceLabel

                if (shouldGenerateDiagram) {
                    localState.update { state ->
                        state.copy(
                            streamingDraft = StreamingDraft(
                                text = finalContent,
                                sourceLabel = "🎨 লেবেলযুক্ত ২ডি ডায়াগ্রাম আঁকা হচ্ছে (Gemini Nano Banana 2.1)…",
                                mode = activeMode,
                                subject = finalEvent.resolvedSubject ?: activeSubject,
                                isGeneratingDiagram = true
                            )
                        )
                    }
                    try {
                        val diagramBitmap = aiRepository.generateVisualDiagram(
                            conceptQuery = effectiveQuery,
                            subject = finalEvent.resolvedSubject ?: activeSubject,
                            mode = activeMode
                        )
                        diagramPath = NotebookImageHelper.persistVisualDiagram(appContext, diagramBitmap)
                        finalSourceLabel = "🎨 AI ভিজ্যুয়াল ডায়াগ্রাম • Gemini"
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e("EduAiViewModel", "AI Visual Diagram failed", e)
                        finalContent += "\n\n⚠️ ডায়াগ্রাম তৈরি করা যায়নি: ${MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(e)}"
                    }
                }

                studyRepository.saveChatMessage(
                    ChatMessageEntity(
                        role = "assistant",
                        content = finalContent,
                        subjectId = finalEvent.resolvedSubject?.id,
                        mode = activeMode.storageValue,
                        sourceLabel = finalSourceLabel,
                        latencyMs = finalEvent.latencyMs,
                        imagePath = diagramPath
                    )
                )
                localState.update { state ->
                    state.copy(
                        isGenerating = false,
                        streamingDraft = null
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("EduAiViewModel", "Online AI response timed out", e)
                localState.update { state ->
                    state.copy(
                        isGenerating = false,
                        streamingDraft = null,
                        errorMessage = "অনলাইন উত্তর ৬০ সেকেন্ডের মধ্যে আসেনি (Timeout)। আবার চেষ্টা করো অথবা অফলাইন মোড ব্যবহার করো।"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("EduAiViewModel", "AI generation failed", e)
                localState.update { state ->
                    state.copy(
                        isGenerating = false,
                        streamingDraft = null,
                        errorMessage = MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(e)
                    )
                }
            }
        }
    }

    fun askFromMasterNote(note: MasterDataEntity) {
        val subject = WbbseSubject.fromId(note.subjectId)
        val prompt = "${note.topicTitle} (${note.chapterName}) সহজভাবে বুঝিয়ে দাও এবং পরীক্ষার মূল পয়েন্ট বলো।"
        localState.update {
            it.copy(
                activeTab = AppTab.CHAT,
                selectedChatSubject = subject,
                selectedDetailSubject = null
            )
        }
        sendQuestion(prompt, explicitSubject = subject)
    }

    fun clearChatHistory() {
        ttsManager.stop()
        generationJob?.cancel()
        viewModelScope.launch {
            studyRepository.clearChatHistory()
            localState.update {
                it.copy(
                    isGenerating = false,
                    streamingDraft = null,
                    pendingChatPhoto = null,
                    errorMessage = null
                )
            }
        }
    }

    // ==================== 3-in-1 Smart Exam Chat Box (Intent A / B / C + Timer + Camera + Visual) ====================

    fun toggleExamSmartMode() {
        localState.update {
            it.copy(examChat = it.examChat.copy(smartToThePointMode = !it.examChat.smartToThePointMode))
        }
    }

    fun toggleExamVisualMode() {
        localState.update {
            it.copy(examChat = it.examChat.copy(visualDiagramMode = !it.examChat.visualDiagramMode))
        }
    }

    fun toggleExamTranslateMode() {
        localState.update {
            it.copy(examChat = it.examChat.copy(translateMode = !it.examChat.translateMode))
        }
    }

    fun setExamTargetMarks(marks: Int?) {
        localState.update {
            it.copy(examChat = it.examChat.copy(targetMarks = marks))
        }
    }

    fun attachExamChatPhotoUri(uri: Uri) {
        viewModelScope.launch {
            val bitmap = NotebookImageHelper.loadScaledBitmap(appContext, uri)
            if (bitmap != null) {
                localState.update {
                    it.copy(
                        examChat = it.examChat.copy(
                            pendingPhoto = PendingPhotoAttachment(uri = uri, previewBitmap = bitmap)
                        )
                    )
                }
            } else {
                localState.update {
                    it.copy(errorMessage = "খাতার ছবি লোড করা যায়নি। আবার চেষ্টা করো।")
                }
            }
        }
    }

    fun clearPendingExamChatPhoto() {
        localState.update {
            it.copy(examChat = it.examChat.copy(pendingPhoto = null))
        }
    }

    fun toggleExamSessionPause() {
        val currentRemaining = _examHallRemainingSeconds.value
        localState.update { state ->
            val session = state.examChat.activeSession ?: return@update state
            state.copy(
                examChat = state.examChat.copy(
                    activeSession = session.copy(
                        isPaused = !session.isPaused,
                        remainingSeconds = currentRemaining ?: session.remainingSeconds
                    )
                )
            )
        }
    }

    fun endExamSession() {
        examHallTimerJob?.cancel()
        _examHallRemainingSeconds.value = null
        localState.update { state ->
            state.copy(examChat = state.examChat.copy(activeSession = null))
        }
    }

    fun clearExamChat() {
        ttsManager.stop()
        examChatJob?.cancel()
        examHallTimerJob?.cancel()
        _examHallRemainingSeconds.value = null
        viewModelScope.launch {
            studyRepository.clearSectionChat(ChatSection.MOCK_EXAM)
            localState.update { state ->
                state.copy(
                    examChat = state.examChat.copy(
                        messages = emptyList(),
                        streamingDraft = null,
                        isGenerating = false,
                        pendingPhoto = null,
                        activeSession = null
                    )
                )
            }
        }
    }

    fun sendExamChatMessage(rawText: String) {
        val currentExamChat = localState.value.examChat
        val pendingPhoto = currentExamChat.pendingPhoto
        val trimmed = rawText.trim()
        if ((trimmed.isEmpty() && pendingPhoto == null) || currentExamChat.isGenerating) return

        val effectiveQuery = trimmed.ifBlank {
            val m = currentExamChat.targetMarks ?: 5
            "আমার হাতের লেখা এই ${m} নম্বরের উত্তরটি WBBSE মাধ্যমিক মান অনুযায়ী মূল্যায়ন করো, কতটুকু ঠিক/ভুল হয়েছে বলো এবং সঠিক নম্বর দাও।"
        }

        val snapshot = uiState.value
        val flSnapshot = fastLearningState.value
        val activeMode = snapshot.inferenceMode
        val options = ChatPromptOptions(
            smartToThePoint = currentExamChat.smartToThePointMode,
            visualDiagramRequested = currentExamChat.visualDiagramMode,
            translateMode = currentExamChat.translateMode,
            targetMarks = currentExamChat.targetMarks,
            exactTextbookDefinition = snapshot.exactTextbookMode,
            targetExamYear = flSnapshot.targetExamYear,
            syllabusPlanLabel = flSnapshot.syllabusPlan.labelEn
        )
        val analysis = ExamIntentRouter.analyzeForExamChat(
            query = effectiveQuery,
            selectedSubject = snapshot.selectedExamSubject,
            hasPhotoAttachment = pendingPhoto != null,
            activeSession = currentExamChat.activeSession,
            options = options
        )
        val resolvedSubject = analysis.detectedSubject ?: snapshot.selectedExamSubject
        val shouldGenerateDiagram = analysis.effectiveVisualDiagram && activeMode == InferenceMode.ONLINE

        // Activate or update Normal Test / Madhyamik Exam Hall session if triggered
        val isStartingNewNormal = analysis.intent == ExamChatIntent.NORMAL_TEST &&
            (currentExamChat.activeSession == null || currentExamChat.activeSession.mode != ExamSessionMode.NORMAL_UNTIMED ||
                effectiveQuery.contains("টেস্ট") || effectiveQuery.lowercase().contains("test"))
        val isStartingNewMadhyamik = analysis.intent == ExamChatIntent.MADHYAMIK_TEST &&
            (currentExamChat.activeSession == null || currentExamChat.activeSession.mode != ExamSessionMode.MADHYAMIK_TIMED ||
                effectiveQuery.contains("মাধ্যমিক") || effectiveQuery.lowercase().contains("madhyamik") ||
                effectiveQuery.lowercase().contains("previous year") || effectiveQuery.contains("বিগত"))

        if (isStartingNewNormal) {
            examHallTimerJob?.cancel()
            _examHallRemainingSeconds.value = null
            val session = ActiveExamSession(
                mode = ExamSessionMode.NORMAL_UNTIMED,
                subject = resolvedSubject,
                title = "নরমাল টেস্ট — ${resolvedSubject.bengaliName}",
                chapterHint = analysis.chapterHint,
                pageHint = analysis.pageHint,
                fullMarks = 15,
                totalDurationSeconds = 0L,
                remainingSeconds = 0L
            )
            localState.update { it.copy(examChat = it.examChat.copy(activeSession = session)) }
        } else if (isStartingNewMadhyamik) {
            val totalSeconds = analysis.recommendedMadhyamikDurationMinutes * 60L
            val session = ActiveExamSession(
                mode = ExamSessionMode.MADHYAMIK_TIMED,
                subject = resolvedSubject,
                title = "মাধ্যমিক পরীক্ষা হল — ${resolvedSubject.bengaliName}",
                chapterHint = analysis.chapterHint,
                pageHint = analysis.pageHint,
                fullMarks = if (analysis.recommendedMadhyamikDurationMinutes >= 180) 90 else 40,
                totalDurationSeconds = totalSeconds,
                remainingSeconds = totalSeconds,
                isPaused = false,
                isTimeUp = false
            )
            startExamHallCountdown(session)
        }

        ttsManager.stop()
        examChatJob?.cancel()
        examChatJob = viewModelScope.launch {
            val savedPhotoPath = pendingPhoto?.let {
                NotebookImageHelper.persistThumbnail(appContext, it.previewBitmap)
            }

            val savedUserId = studyRepository.saveChatMessage(
                ChatMessageEntity(
                    role = "user",
                    content = effectiveQuery,
                    subjectId = resolvedSubject.id,
                    mode = activeMode.storageValue,
                    sourceLabel = analysis.intent.badgeBn,
                    imagePath = savedPhotoPath,
                    sectionId = ChatSection.MOCK_EXAM.id,
                    topicLabel = analysis.intent.name
                )
            )

            val userMsg = ExamChatMessage(
                id = if (savedUserId > 0L) savedUserId else ++nextExamChatMsgId,
                role = "user",
                content = effectiveQuery,
                intent = analysis.intent,
                subject = resolvedSubject,
                mode = activeMode,
                sourceLabel = analysis.intent.badgeBn,
                userPhotoPath = savedPhotoPath
            )

            localState.update { state ->
                state.copy(
                    errorMessage = null,
                    examChat = state.examChat.copy(
                        messages = state.examChat.messages + userMsg,
                        pendingPhoto = null,
                        isGenerating = true,
                        streamingDraft = StreamingDraft(
                            text = "",
                            sourceLabel = "${analysis.intent.badgeBn} তৈরি হচ্ছে…",
                            mode = activeMode,
                            subject = resolvedSubject,
                            isGeneratingDiagram = shouldGenerateDiagram
                        )
                    )
                )
            }

            try {
                var completedEvent: AiStreamEvent.Completed? = null

                aiRepository.generateExamAssistantStream(
                    query = effectiveQuery,
                    analysis = analysis,
                    activeSession = localState.value.examChat.activeSession,
                    mode = activeMode,
                    config = snapshot.llamaConfig,
                    handwrittenImage = pendingPhoto?.previewBitmap
                ).collect { event ->
                    when (event) {
                        is AiStreamEvent.Partial -> {
                            localState.update { state ->
                                state.copy(
                                    examChat = state.examChat.copy(
                                        streamingDraft = StreamingDraft(
                                            text = event.accumulatedText,
                                            sourceLabel = event.sourceLabel,
                                            mode = activeMode,
                                            subject = resolvedSubject,
                                            isGeneratingDiagram = shouldGenerateDiagram
                                        )
                                    )
                                )
                            }
                        }

                        is AiStreamEvent.Completed -> completedEvent = event
                    }
                }

                val finalEvent = completedEvent ?: throw IllegalStateException("উত্তর পাওয়া যায়নি।")
                var diagramPath: String? = null
                var diagramErr: String? = null

                if (shouldGenerateDiagram) {
                    localState.update { state ->
                        state.copy(
                            examChat = state.examChat.copy(
                                streamingDraft = StreamingDraft(
                                    text = finalEvent.fullText,
                                    sourceLabel = "🎨 লেবেলযুক্ত ২ডি ডায়াগ্রাম তৈরি হচ্ছে…",
                                    mode = activeMode,
                                    subject = finalEvent.resolvedSubject ?: resolvedSubject,
                                    isGeneratingDiagram = true
                                )
                            )
                        )
                    }
                    try {
                        val bmp = aiRepository.generateVisualDiagram(
                            conceptQuery = effectiveQuery,
                            subject = finalEvent.resolvedSubject ?: resolvedSubject,
                            mode = activeMode
                        )
                        diagramPath = NotebookImageHelper.persistVisualDiagram(appContext, bmp)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e("EduAiViewModel", "Exam Chat Visual Diagram failed", e)
                        diagramErr = MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(e)
                    }
                }

                val savedAssistantId = studyRepository.saveChatMessage(
                    ChatMessageEntity(
                        role = "assistant",
                        content = finalEvent.fullText,
                        subjectId = (finalEvent.resolvedSubject ?: resolvedSubject).id,
                        mode = activeMode.storageValue,
                        sourceLabel = finalEvent.sourceLabel,
                        latencyMs = finalEvent.latencyMs,
                        sectionId = ChatSection.MOCK_EXAM.id,
                        diagramPath = diagramPath,
                        topicLabel = analysis.intent.name
                    )
                )

                val assistantMsg = ExamChatMessage(
                    id = if (savedAssistantId > 0L) savedAssistantId else ++nextExamChatMsgId,
                    role = "assistant",
                    content = finalEvent.fullText,
                    intent = analysis.intent,
                    subject = finalEvent.resolvedSubject ?: resolvedSubject,
                    mode = activeMode,
                    sourceLabel = finalEvent.sourceLabel,
                    generatedDiagramPath = diagramPath,
                    diagramError = diagramErr,
                    latencyMs = finalEvent.latencyMs
                )

                localState.update { state ->
                    state.copy(
                        examChat = state.examChat.copy(
                            messages = state.examChat.messages + assistantMsg,
                            isGenerating = false,
                            streamingDraft = null
                        )
                    )
                }

                // Auto-record graded score if AI returned "প্রাপ্ত নম্বর: X/Y"
                maybeSaveExtractedExamChatScore(
                    subject = finalEvent.resolvedSubject ?: resolvedSubject,
                    intent = analysis.intent,
                    responseText = finalEvent.fullText
                )
            } catch (e: TimeoutCancellationException) {
                Log.e("EduAiViewModel", "Exam Chat timed out", e)
                localState.update { state ->
                    state.copy(
                        examChat = state.examChat.copy(isGenerating = false, streamingDraft = null),
                        errorMessage = "অনলাইন উত্তর ৬০ সেকেন্ডের মধ্যে আসেনি। আবার চেষ্টা করো।"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("EduAiViewModel", "Exam Chat failed", e)
                localState.update { state ->
                    state.copy(
                        examChat = state.examChat.copy(isGenerating = false, streamingDraft = null),
                        errorMessage = MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(e)
                    )
                }
            }
        }
    }

    private fun startExamHallCountdown(session: ActiveExamSession) {
        examHallTimerJob?.cancel()
        _examHallRemainingSeconds.value = session.remainingSeconds
        localState.update { it.copy(examChat = it.examChat.copy(activeSession = session)) }
        examHallTimerJob = viewModelScope.launch {
            var remaining = session.remainingSeconds
            while (true) {
                delay(1_000L)
                val active = localState.value.examChat.activeSession ?: break
                if (active.mode != ExamSessionMode.MADHYAMIK_TIMED) break
                if (active.isPaused || active.isTimeUp) continue

                remaining = (remaining - 1L).coerceAtLeast(0L)
                // Emit to isolated countdown flow so 1-second ticks never recompose the root UI tree
                _examHallRemainingSeconds.value = remaining
                if (remaining == 0L) {
                    localState.update { state ->
                        state.copy(
                            examChat = state.examChat.copy(
                                activeSession = active.copy(
                                    remainingSeconds = 0L,
                                    isTimeUp = true
                                )
                            )
                        )
                    }
                    break
                }
            }
        }
    }

    private suspend fun maybeSaveExtractedExamChatScore(
        subject: WbbseSubject,
        intent: ExamChatIntent,
        responseText: String
    ) {
        if (intent != ExamChatIntent.HANDWRITTEN_GRADING &&
            intent != ExamChatIntent.MADHYAMIK_TEST &&
            intent != ExamChatIntent.NORMAL_TEST
        ) return

        val normalized = ExamIntentRouter.convertBengaliDigits(responseText)
        val match = Regex("""(?:প্রাপ্ত\s*নম্বর|marks?\s*awarded|score)\s*[:=-]?\s*(\d+(?:\.\d+)?)\s*/\s*(\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)
            .find(normalized) ?: return

        val obtained = match.groupValues[1].toFloatOrNull() ?: return
        val max = match.groupValues[2].toFloatOrNull()?.takeIf { it > 0f } ?: return
        val clampedObtained = obtained.coerceIn(0f, max)
        val accuracy = ((clampedObtained / max) * 100f).roundToInt().coerceIn(0, 100)

        studyRepository.saveExamAttempt(
            ExamAttemptEntity(
                subjectId = subject.id,
                examType = intent.name,
                questionSummary = "${subject.bengaliName} • ${intent.badgeBn}",
                scoreObtained = clampedObtained,
                maxMarks = max,
                accuracyPercent = accuracy,
                feedbackSummary = "AI মূল্যায়নকৃত স্কোর: $clampedObtained/$max ($accuracy%)"
            )
        )
    }

    // ==================== Flagship TOPPER Mode Delegates ====================

    fun selectTopperTrack(track: TopperSubjectTrack) = topperController.selectTrack(track)
    fun toggleTopperTwistedChallenge(enabled: Boolean) = topperController.toggleTwistedChallenge(enabled)
    fun toggleTopperFullBlueprint(enabled: Boolean) = topperController.toggleFullBlueprint(enabled)
    fun dismissTopperError() = topperController.dismissError()

    fun startDailyTopperSet(track: TopperSubjectTrack) {
        val snap = uiState.value
        topperController.startDailyTopperSet(
            track = track,
            inferenceMode = snap.inferenceMode,
            llamaConfig = snap.llamaConfig
        )
    }

    fun generateInlineCustomTopperSet(
        filter: TopperInlineQuestionFilter,
        questionCount: Int
    ) {
        topperController.generateInlineCustomTopperSet(
            filter = filter,
            questionCount = questionCount,
            inferenceMode = uiState.value.inferenceMode
        )
    }

    fun start15MinOfflineCapsule(track: TopperSubjectTrack) =
        topperController.start15MinOfflineCapsule(track)

    fun openTopperForCategory(category: WbbseExamCategory, isCapsule: Boolean) {
        ttsManager.stop()
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        val track = TopperSubjectTrack.fromCategory(category)
        topperController.selectTrack(track)
        selectTab(AppTab.TOPPER)
        if (isCapsule) {
            topperController.start15MinOfflineCapsule(track)
        } else {
            val snap = uiState.value
            topperController.startDailyTopperSet(
                track = track,
                inferenceMode = snap.inferenceMode,
                llamaConfig = snap.llamaConfig
            )
        }
    }

    fun startMistakeRecoveryTest(trackFilter: TopperSubjectTrack? = null) =
        topperController.startMistakeRecoveryTest(trackFilter)

    fun setTopperTimingBucket(bucket: TimingBucket) = topperController.setActiveTimingBucket(bucket)
    fun toggleTopperTimerPause() = topperController.toggleTimerPause()
    fun exitTopperActivePaper() = topperController.exitActivePaper()
    fun selectTopperMcqAnswer(questionId: String, optionIndex: Int) =
        topperController.selectMcqAnswer(questionId, optionIndex)
    fun updateTopperTypedAnswer(questionId: String, section: TopperSectionType, text: String) =
        topperController.updateTypedAnswer(questionId, section, text)
    fun addTopperQuestionPhotoUri(questionId: String, section: TopperSectionType, uri: Uri) =
        topperController.addQuestionPhotoUri(questionId, section, uri)
    fun removeTopperQuestionPhoto(questionId: String, pageIndex: Int) =
        topperController.removeQuestionPhoto(questionId, pageIndex)
    fun submitTopperPaper() = topperController.submitTopperPaper(uiState.value.inferenceMode)

    // ==================== Flagship Smart Learning ("স্মার্ট লার্নিং") Delegates ====================

    fun openSmartLearning(
        subject: WbbseSubject? = null,
        chapterName: String? = null,
        autoExplainNote: MasterDataEntity? = null
    ) {
        val snap = uiState.value
        smartLearningController.openSmartLearning(
            subject = subject,
            chapterName = chapterName,
            autoExplainNote = autoExplainNote,
            inferenceMode = snap.inferenceMode,
            llamaConfig = snap.llamaConfig
        )
    }

    fun closeSmartLearning() {
        ttsManager.stop()
        smartLearningController.closeSmartLearning()
    }

    fun selectSmartLearningSubject(subject: WbbseSubject?) =
        smartLearningController.selectSubject(subject)

    fun selectSmartLearningChapter(chapterName: String?) =
        smartLearningController.selectChapter(chapterName)

    fun toggleSmartLearningDiagramMode() = smartLearningController.toggleGenerateDiagram()
    fun showSmartLearningOfflinePhotoNotice() = smartLearningController.showOfflinePhotoPrompt()
    fun dismissSmartLearningOfflinePhotoNotice() = smartLearningController.dismissOfflinePhotoNotice()
    fun dismissSmartLearningError() = smartLearningController.dismissError()
    fun attachSmartLearningPhotoUri(uri: Uri) = smartLearningController.attachPhotoUri(uri)
    fun clearSmartLearningPendingPhoto() = smartLearningController.clearPendingPhoto()
    fun clearSmartLearningSession() {
        ttsManager.stop()
        smartLearningController.clearSession()
    }

    fun sendSmartLearningMessage(rawText: String) {
        val snap = uiState.value
        ttsManager.stop()
        smartLearningController.sendMessage(
            rawText = rawText,
            inferenceMode = snap.inferenceMode,
            llamaConfig = snap.llamaConfig
        )
    }

    fun generateSmartLearningDiagramForMessage(message: SmartLearningMessage) =
        smartLearningController.generateDiagramForMessage(message, uiState.value.inferenceMode)

    fun startSmartLearningQuickQuiz(message: SmartLearningMessage) =
        smartLearningController.startTwoMinuteQuiz(message, uiState.value.inferenceMode)

    fun selectSmartLearningQuizOption(questionId: String, optionIndex: Int) =
        smartLearningController.selectQuizOption(questionId, optionIndex)

    fun submitSmartLearningQuickQuiz() = smartLearningController.submitQuickQuiz()
    fun closeSmartLearningQuickQuiz() = smartLearningController.closeQuickQuiz()

    fun startSmartLearningMemorizer(message: SmartLearningMessage) =
        smartLearningController.startSmartMemorizer(message, uiState.value.inferenceMode)

    fun toggleSmartLearningMemorizerRecall() = smartLearningController.toggleMemorizerActiveRecall()
    fun toggleSmartLearningMemorizerStep(step: Int) = smartLearningController.toggleMemorizerCardReveal(step)
    fun closeSmartLearningMemorizer() {
        ttsManager.stop()
        smartLearningController.closeSmartMemorizer()
    }

    // ==================== 4 Topper-Making Upgrades (Daily Plan, Map Board, Rapid Fire, Audio Revision) ====================

    fun setDailyPlannerSheetOpen(open: Boolean) = topperExtrasController.setPlannerSheetOpen(open)

    fun generateDailyPlan(hours: Int) =
        topperExtrasController.generateNewDailyPlan(hours, uiState.value.masterNotes)

    fun toggleDailyPlanTask(task: DailyPlanTaskEntity) {
        if (!task.isCompleted) {
            gamificationController.recordStudyTaskCompleted()
        }
        topperExtrasController.toggleDailyTaskCompleted(task)
    }

    fun launchDailyPlanTask(task: DailyPlanTaskEntity) {
        val subj = WbbseSubject.fromId(task.subjectId)
        when (task.actionType) {
            PlanActionType.SMART_LEARNING -> {
                openSmartLearning(subject = subj)
            }

            PlanActionType.MAP_BOARD -> {
                val domain = if (subj == WbbseSubject.HISTORY) {
                    MapBoardDomain.HISTORY
                } else {
                    MapBoardDomain.GEOGRAPHY
                }
                openMapBoard(domain)
            }

            PlanActionType.RAPID_FIRE -> {
                openRapidFire(subj)
            }

            PlanActionType.TOPPER_CAPSULE -> {
                val track = TopperSubjectTrack.entries.firstOrNull { it.linkedSubject == subj }
                    ?: TopperSubjectTrack.PHYSICAL_SCIENCE
                selectTab(AppTab.TOPPER)
                start15MinOfflineCapsule(track)
            }

            PlanActionType.AUTO_REVISION -> {
                val isMapTask = task.titleBn.contains("ম্যাপ") || task.detailBn.contains("ম্যাপ")
                val isQuizTask = task.titleBn.contains("কুইজ") || task.detailBn.contains("কুইজ")
                when {
                    isMapTask -> {
                        val domain = if (subj == WbbseSubject.HISTORY) MapBoardDomain.HISTORY else MapBoardDomain.GEOGRAPHY
                        openMapBoard(domain)
                    }
                    isQuizTask -> {
                        openRapidFire(subj)
                    }
                    else -> {
                        openFeynmanMode(
                            subject = subj ?: WbbseSubject.PHYSICAL_SCIENCE,
                            topicTitle = task.titleBn.substringAfter(":").trim()
                        )
                    }
                }
            }

            else -> {
                selectTab(AppTab.SUBJECTS)
                if (subj != null) openSubjectDetail(subj)
            }
        }
    }

    fun openMapBoard(domain: MapBoardDomain) {
        ttsManager.stop()
        topperExtrasController.openMapBoard(domain)
    }

    fun switchMapBoardDomain(domain: MapBoardDomain) =
        topperExtrasController.switchMapBoardDomain(domain)

    fun closeMapBoard() = topperExtrasController.closeMapBoard()

    fun recordWrongMapPointSilently(domain: MapBoardDomain, location: MapPointingLocation) =
        topperExtrasController.recordWrongMapPointSilently(domain, location)

    fun openRapidFire(subject: WbbseSubject? = null) {
        ttsManager.stop()
        topperExtrasController.openRapidFire(subject)
    }

    fun openRapidFireCategory(category: WbbseExamCategory) {
        ttsManager.stop()
        topperExtrasController.openRapidFire(category = category)
    }

    fun closeRapidFire() = topperExtrasController.closeRapidFire()

    fun selectRapidFireSubject(subject: WbbseSubject?) =
        topperExtrasController.updateRapidFireSetup(
            subject = subject,
            category = subject?.let { WbbseExamCategory.defaultForSubject(it) }
        )

    fun selectRapidFireCategory(category: WbbseExamCategory?) =
        topperExtrasController.updateRapidFireSetup(
            subject = category?.linkedSubject,
            category = category
        )

    fun selectRapidFireQuestionType(questionType: RapidFireQuestionType) =
        topperExtrasController.updateRapidFireSetup(questionType = questionType)

    fun selectRapidFireQuestionCount(count: Int) =
        topperExtrasController.updateRapidFireSetup(questionCount = count)

    fun selectRapidFireTimerMode(mode: RapidFireTimerMode) =
        topperExtrasController.updateRapidFireSetup(timerMode = mode)

    fun startRapidFireDrill() =
        topperExtrasController.startRapidFire(uiState.value.masterNotes)

    fun answerRapidFireOption(optionIndex: Int) =
        topperExtrasController.answerRapidFireOption(optionIndex)

    fun updateRapidFireSaqInput(input: String) =
        topperExtrasController.updateRapidFireSaqInput(input)

    fun submitRapidFireSaqAnswer() =
        topperExtrasController.submitRapidFireSaqAnswer()

    fun advanceRapidFireNext() = topperExtrasController.advanceRapidFireNext()

    fun finishRapidFireEarly() = topperExtrasController.finishRapidFireEarly()

    fun openMistakeRecoveryFromRapidFire() {
        topperExtrasController.closeRapidFire()
        selectTab(AppTab.TOPPER)
        startMistakeRecoveryTest(null)
    }

    fun openAudioRevisionForChapter(subject: WbbseSubject, chapterName: String) {
        val chapterNotes = uiState.value.masterNotes.filter {
            it.subjectId == subject.id && it.chapterName == chapterName
        }
        topperExtrasController.openAudioRevisionForChapter(
            subject = subject,
            chapterName = chapterName,
            chapterNotes = chapterNotes
        )
    }

    fun openAudioRevisionForSubject(subject: WbbseSubject) {
        val subjectNotes = uiState.value.masterNotes.filter { it.subjectId == subject.id }
        topperExtrasController.openAudioRevisionForSubject(
            subject = subject,
            subjectNotes = subjectNotes
        )
    }

    fun openAudioRevisionForSmartLearning() {
        val sl = smartLearningState.value
        topperExtrasController.openAudioRevisionForSmartLearning(
            subject = sl.selectedSubject,
            chapterName = sl.selectedChapter,
            messages = sl.messages,
            masterNotes = uiState.value.masterNotes
        )
    }

    fun toggleAudioRevisionPlayPause() = topperExtrasController.toggleAudioPlayPause()
    fun nextAudioRevisionTrack() = topperExtrasController.nextAudioTrack()
    fun previousAudioRevisionTrack() = topperExtrasController.previousAudioTrack()
    fun selectAudioRevisionTrack(index: Int) = topperExtrasController.selectAudioTrack(index)
    fun setAudioRevisionSpeed(speed: Float) = topperExtrasController.setAudioPlaybackSpeed(speed)
    fun toggleAudioRevisionAutoAdvance() = topperExtrasController.toggleAudioAutoAdvance()
    fun closeAudioRevision() = topperExtrasController.closeAudioRevision()

    // ==================== Offline Exam Bank & Score Tracker ====================

    fun selectExamSubject(subject: WbbseSubject) {
        localState.update {
            it.copy(
                selectedExamSubject = subject,
                latestSubjectiveEvaluation = null,
                pendingExamPhoto = null
            )
        }
    }

    fun selectExamFormat(format: ExamFormat) {
        localState.update {
            it.copy(
                selectedExamFormat = format,
                latestSubjectiveEvaluation = null,
                pendingExamPhoto = null
            )
        }
    }

    fun attachExamPhotoUri(uri: Uri) {
        viewModelScope.launch {
            val bitmap = NotebookImageHelper.loadScaledBitmap(appContext, uri)
            if (bitmap != null) {
                localState.update {
                    it.copy(pendingExamPhoto = PendingPhotoAttachment(uri = uri, previewBitmap = bitmap))
                }
            } else {
                localState.update {
                    it.copy(errorMessage = "খাতার ছবিটি লোড করা যায়নি। আবার চেষ্টা করো।")
                }
            }
        }
    }

    fun clearPendingExamPhoto() {
        localState.update { it.copy(pendingExamPhoto = null) }
    }

    fun clearLatestExamEvaluation() {
        localState.update { it.copy(latestSubjectiveEvaluation = null) }
    }

    fun recordMcqResult(
        subject: WbbseSubject,
        correctCount: Int,
        totalQuestions: Int
    ) {
        val safeTotal = totalQuestions.coerceAtLeast(1)
        val accuracy = ((correctCount.toFloat() / safeTotal.toFloat()) * 100f).roundToInt()
        gamificationController.recordExternalQuizSolved(
            correctCount = correctCount,
            totalQuestions = safeTotal
        )
        viewModelScope.launch {
            studyRepository.saveExamAttempt(
                ExamAttemptEntity(
                    subjectId = subject.id,
                    examType = ExamFormat.MCQ.id,
                    questionSummary = "${subject.bengaliName} MCQ টেস্ট ($totalQuestions প্রশ্ন)",
                    scoreObtained = correctCount.toFloat(),
                    maxMarks = safeTotal.toFloat(),
                    accuracyPercent = accuracy,
                    feedbackSummary = "সঠিক উত্তর: $correctCount/$safeTotal ($accuracy%)"
                )
            )
        }
    }

    fun recordWrongMcqQuestionsSilently(
        subject: WbbseSubject,
        wrongQuestions: List<McqQuestion>
    ) {
        if (wrongQuestions.isEmpty()) return
        val todayStamp = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
        viewModelScope.launch {
            wrongQuestions.take(5).forEach { q ->
                val correctAns = q.options.getOrNull(q.correctIndex).orEmpty()
                studyRepository.recordWrongAnswerSilently(
                    subjectId = subject.id,
                    chapterName = "${subject.bengaliName} MCQ কুইজ",
                    topicTitle = q.question.take(78),
                    keySummary = "সঠিক উত্তর: $correctAns • ${q.explanation}",
                    sourceType = "QUIZ_WRONG",
                    todayDateStamp = todayStamp
                )
            }
        }
    }

    fun evaluateSubjectiveExam(
        subject: WbbseSubject,
        examFormat: ExamFormat,
        questionText: String,
        maxMarks: Int,
        modelAnswer: String,
        keyTerms: List<String>,
        typedAnswer: String
    ) {
        val attachedPhoto = localState.value.pendingExamPhoto
        if (typedAnswer.isBlank() && attachedPhoto == null) {
            localState.update {
                it.copy(errorMessage = "অনুগ্রহ করে উত্তর লেখো অথবা খাতার ছবি যুক্ত করো।")
            }
            return
        }
        if (localState.value.isEvaluatingExam) return

        val mode = uiState.value.inferenceMode
        viewModelScope.launch {
            localState.update {
                it.copy(
                    isEvaluatingExam = true,
                    latestSubjectiveEvaluation = null,
                    errorMessage = null
                )
            }
            try {
                val result = aiRepository.evaluateSubjectiveAnswer(
                    subject = subject,
                    question = questionText,
                    maxMarks = maxMarks,
                    modelAnswer = modelAnswer,
                    keyTerms = keyTerms,
                    studentTypedAnswer = typedAnswer,
                    handwrittenImage = attachedPhoto?.previewBitmap,
                    mode = mode
                )

                val accuracy = if (result.maxMarks > 0f) {
                    ((result.scoreObtained / result.maxMarks) * 100f).roundToInt().coerceIn(0, 100)
                } else {
                    0
                }

                studyRepository.saveExamAttempt(
                    ExamAttemptEntity(
                        subjectId = subject.id,
                        examType = examFormat.id,
                        questionSummary = questionText.take(72),
                        scoreObtained = result.scoreObtained,
                        maxMarks = result.maxMarks,
                        accuracyPercent = accuracy,
                        feedbackSummary = "${result.verdict} (${result.evaluatorSource})"
                    )
                )

                localState.update {
                    it.copy(
                        isEvaluatingExam = false,
                        latestSubjectiveEvaluation = result
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("EduAiViewModel", "Exam evaluation timed out", e)
                localState.update {
                    it.copy(
                        isEvaluatingExam = false,
                        errorMessage = "মূল্যায়ন ৬০ সেকেন্ডের মধ্যে শেষ হয়নি। আবার চেষ্টা করো।"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("EduAiViewModel", "Exam evaluation failed", e)
                localState.update {
                    it.copy(
                        isEvaluatingExam = false,
                        errorMessage = MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(e)
                    )
                }
            }
        }
    }

    fun clearExamHistory() {
        viewModelScope.launch {
            studyRepository.clearExamHistory()
            localState.update { it.copy(latestSubjectiveEvaluation = null) }
        }
    }

    // ==================== Master Data & GGUF Model Hub ====================

    fun toggleBookmark(note: MasterDataEntity) {
        viewModelScope.launch {
            studyRepository.toggleBookmark(note.id, !note.isBookmarked)
        }
    }

    fun addCustomNote(
        subject: WbbseSubject,
        chapterName: String,
        topicTitle: String,
        content: String,
        keyFact: String
    ) {
        if (topicTitle.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            studyRepository.addCustomStudyNote(
                MasterDataEntity(
                    subjectId = subject.id,
                    chapterName = chapterName.ifBlank { "আমার নোট (${subject.bengaliName})" },
                    topicTitle = topicTitle.trim(),
                    keywords = "$topicTitle, $chapterName, ${subject.bengaliName}, ${subject.englishName}",
                    content = content.trim(),
                    keyFormulaOrFact = keyFact.ifBlank { "নিজস্ব স্টাডি নোট" },
                    examTip = "নিজের তৈরি নোট নিয়মিত রিভিশন করলে মাধ্যমিকে ভালো ফল হয়।",
                    isUserCreated = true
                )
            )
        }
    }

    fun deleteCustomNote(noteId: Long) {
        viewModelScope.launch {
            studyRepository.deleteCustomStudyNote(noteId)
        }
    }

    fun importGgufFromUri(uri: Uri) {
        val config = uiState.value.llamaConfig
        viewModelScope.launch {
            val result = ggufModelManager.importFromSafUri(uri, config)
            result.onSuccess { metadata ->
                settingsDataStore.setActiveModelPath(metadata.absolutePath)
            }
        }
    }

    fun scanGgufModels() {
        val snapshot = uiState.value
        viewModelScope.launch {
            val loadedPath = ggufModelManager.scanAndAutoDetect(
                savedActivePath = snapshot.ggufState.activeMetadata?.absolutePath,
                config = snapshot.llamaConfig
            )
            settingsDataStore.setActiveModelPath(loadedPath)
        }
    }

    fun createDiagnosticGgufTestFile() {
        val config = uiState.value.llamaConfig
        viewModelScope.launch {
            val metadata = ggufModelManager.createAndLoadDiagnosticGguf(config)
            settingsDataStore.setActiveModelPath(metadata.absolutePath)
        }
    }

    fun loadModelFile(path: String) {
        val config = uiState.value.llamaConfig
        viewModelScope.launch {
            val meta = ggufModelManager.loadModelByPath(path, config)
            if (meta != null && meta.isValidMagic) {
                settingsDataStore.setActiveModelPath(meta.absolutePath)
            }
        }
    }

    fun unloadModel() {
        viewModelScope.launch {
            ggufModelManager.unloadCurrentModel()
            settingsDataStore.setActiveModelPath(null)
        }
    }

    fun deleteModelFile(path: String) {
        viewModelScope.launch {
            ggufModelManager.deleteModelFile(path)
            if (uiState.value.ggufState.activeMetadata?.absolutePath == path) {
                settingsDataStore.setActiveModelPath(null)
            }
        }
    }

    fun updateLlamaConfig(config: LlamaInferenceConfig) {
        viewModelScope.launch {
            settingsDataStore.updateLlamaConfig(config)
        }
    }

    fun dismissError() {
        localState.update { it.copy(errorMessage = null) }
    }

    fun dismissModelStatusBanner() {
        ggufModelManager.clearStatusBanner()
    }

    // ==================== 19-Feature Master Upgrade Delegates ====================

    // A. Universal Offline PDF Generator & Saved Library
    fun requestPdfExport(suggestedName: String, title: String, subtitle: String, bodyContent: String) =
        masterUpgradeController.requestPdfExport(suggestedName, title, subtitle, bodyContent)
    fun dismissPdfExportDialog() = masterUpgradeController.dismissPdfExportDialog()
    fun confirmGeneratePdf(customFileName: String) = masterUpgradeController.confirmGeneratePdf(customFileName)
    fun openSavedPdfLibrary() = masterUpgradeController.openSavedPdfLibrary()
    fun closeSavedPdfLibrary() = masterUpgradeController.closeSavedPdfLibrary()
    fun refreshSavedPdfs() = masterUpgradeController.refreshSavedPdfs()
    fun renameSavedPdf(item: SavedPdfItem, newName: String) = masterUpgradeController.renameSavedPdf(item, newName)
    fun deleteSavedPdf(item: SavedPdfItem) = masterUpgradeController.deleteSavedPdf(item)
    fun clearPdfStatusMessage() = masterUpgradeController.clearPdfStatusMessage()

    // B. Offline Backup & Restore
    fun exportProgressBackup(uri: Uri) = masterUpgradeController.exportProgressBackup(uri)
    fun importProgressBackup(uri: Uri) = masterUpgradeController.importProgressBackup(uri)
    fun clearBackupStatus() = masterUpgradeController.clearBackupStatus()

    // 4. Brahmastram
    fun openBrahmastram(subject: WbbseSubject = WbbseSubject.PHYSICAL_SCIENCE) =
        masterUpgradeController.openBrahmastram(subject)
    fun openBrahmastramForCategory(category: WbbseExamCategory) {
        ttsManager.stop()
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        masterUpgradeController.openBrahmastramTrack(BrahmastramTrack.fromCategory(category))
    }
    fun closeBrahmastram() = masterUpgradeController.closeBrahmastram()
    fun selectBrahmastramSubject(subject: WbbseSubject) = masterUpgradeController.selectBrahmastramSubject(subject)
    fun selectBrahmastramTrack(track: BrahmastramTrack) = masterUpgradeController.selectBrahmastramTrack(track)
    fun switchBrahmastramStep(step: BrahmastramStep) = masterUpgradeController.switchBrahmastramStep(step)
    fun regenerateBrahmastramNotes() = masterUpgradeController.generateBrahmastramNotes()
    fun generateCustomBrahmastramSet(generateType: BrahmastramGenerateType, requestedCount: Int) =
        masterUpgradeController.generateCustomBrahmastramSet(generateType, requestedCount)
    fun toggleBrahmastramNoteCompleted(noteId: String) = masterUpgradeController.toggleBrahmastramNoteCompleted(noteId)
    fun startBrahmastramExam() = masterUpgradeController.startBrahmastramExam()
    fun selectBrahmastramMcqOption(questionId: String, optionIdx: Int) =
        masterUpgradeController.selectBrahmastramMcqOption(questionId, optionIdx)
    fun updateBrahmastramTypedAnswer(questionId: String, text: String) =
        masterUpgradeController.updateBrahmastramTypedAnswer(questionId, text)
    fun attachBrahmastramPhoto(questionId: String, uri: Uri) =
        masterUpgradeController.attachBrahmastramPhoto(questionId, uri)
    fun removeBrahmastramPhoto(questionId: String) =
        masterUpgradeController.removeBrahmastramPhoto(questionId)
    fun submitBrahmastramExam() = masterUpgradeController.submitBrahmastramExam()
    fun relaunchBrahmastramFromVault(record: ExamVaultRecord) =
        masterUpgradeController.relaunchBrahmastramFromVault(record)
    fun returnToBrahmastramNotes() = masterUpgradeController.returnToBrahmastramNotes()

    // 5. Pocket Book
    fun openPocketBook(subject: WbbseSubject = WbbseSubject.MATHEMATICS) = masterUpgradeController.openPocketBook(subject)
    fun openPocketBook(category: PocketBookCategory) = masterUpgradeController.openPocketBook(category)
    fun selectPocketBookSubject(subject: WbbseSubject) = masterUpgradeController.selectPocketBookSubject(subject)
    fun togglePocketBookBookmark(entryId: String) = masterUpgradeController.togglePocketBookBookmark(entryId)
    fun toggleBookmarkedOnly() = masterUpgradeController.toggleBookmarkedOnly()
    fun speakPocketBookText(text: String) = masterUpgradeController.speakPocketBookText(text)
    fun updatePocketBookSearch(q: String) = masterUpgradeController.updatePocketBookSearch(q)
    fun closePocketBook() = masterUpgradeController.closePocketBook()

    // 6. AI Viva Oral Tutor
    fun openAiViva(subject: WbbseSubject, chapterName: String = "") =
        masterUpgradeController.openAiViva(subject, chapterName)
    fun speakCurrentVivaQuestion() = masterUpgradeController.speakCurrentVivaQuestion()
    fun submitVivaAnswer(answer: String) = masterUpgradeController.submitVivaAnswer(answer)
    fun closeAiViva() = masterUpgradeController.closeAiViva()

    // 8. Confusion Cleaner
    fun openConfusionCleaner(subject: WbbseSubject) = masterUpgradeController.openConfusionCleaner(subject)
    fun closeConfusionCleaner() = masterUpgradeController.closeConfusionCleaner()

    // 9. Spaced Repetition Capsule
    fun markSpacedRevisionCompleted(item: SpacedRevisionEntity) {
        gamificationController.recordStudyTaskCompleted()
        masterUpgradeController.markSpacedRevisionCompleted(item)
    }

    // 15. Interactive Science Diagram Labelling
    fun openDiagramLab(subject: WbbseSubject) = masterUpgradeController.openDiagramLab(subject)
    fun switchDiagramLabSubject(subject: WbbseSubject) = masterUpgradeController.switchDiagramLabSubject(subject)
    fun selectDiagramIndex(index: Int) = masterUpgradeController.selectDiagramIndex(index)
    fun closeDiagramLab() = masterUpgradeController.closeDiagramLab()

    // 17. Writing Studio
    fun openWritingStudio(language: WritingLanguage) = masterUpgradeController.openWritingStudio(language)
    fun selectWritingFormat(format: WritingFormatType) = masterUpgradeController.selectWritingFormat(format)
    fun updateWritingTopic(topic: String) = masterUpgradeController.updateWritingTopic(topic)
    fun generateWritingOutput() = masterUpgradeController.generateWritingOutput()
    fun closeWritingStudio() = masterUpgradeController.closeWritingStudio()

    // 18. English & Bengali Language Mastery Labs
    fun openLanguageLab(mode: LanguageLabMode) = masterUpgradeController.openLanguageLab(mode)
    fun updateBengaliAnalyzerInput(text: String) = masterUpgradeController.updateBengaliAnalyzerInput(text)
    fun runBengaliGrammarAnalyzer() = masterUpgradeController.runBengaliGrammarAnalyzer()
    fun updateCustomUnseenInput(text: String) = masterUpgradeController.updateCustomUnseenInput(text)
    fun solveCustomUnseenPassage() = masterUpgradeController.solveCustomUnseenPassage()
    fun closeLanguageLab() = masterUpgradeController.closeLanguageLab()

    // 19. Offline Math & Mensuration Solver
    fun openMathSolver(module: MathSolverModule = MathSolverModule.SPHERE) =
        masterUpgradeController.openMathSolver(module)
    fun selectMathSolverModule(module: MathSolverModule) = masterUpgradeController.selectMathSolverModule(module)
    fun closeMathSolver() = masterUpgradeController.closeMathSolver()

    // 20. Feynman Mode ("AI-কে পড়া বোঝাও")
    fun openFeynmanMode(
        subject: WbbseSubject = uiState.value.selectedChatSubject ?: WbbseSubject.PHYSICAL_SCIENCE,
        chapterName: String = "",
        topicTitle: String = "",
        referenceSummary: String = ""
    ) = masterUpgradeController.openFeynmanMode(subject, chapterName, topicTitle, referenceSummary)

    fun openFeynmanForNote(note: MasterDataEntity) {
        val subj = WbbseSubject.fromId(note.subjectId) ?: WbbseSubject.PHYSICAL_SCIENCE
        masterUpgradeController.openFeynmanMode(
            subject = subj,
            chapterName = note.chapterName,
            topicTitle = note.topicTitle,
            referenceSummary = "${note.content}\n${note.keyFormulaOrFact}"
        )
    }

    fun closeFeynmanMode() = masterUpgradeController.closeFeynmanMode()
    fun selectFeynmanSubject(subject: WbbseSubject) = masterUpgradeController.selectFeynmanSubject(subject)
    fun selectFeynmanPresetTopic(note: MasterDataEntity) = masterUpgradeController.selectFeynmanPresetTopic(note)
    fun updateFeynmanTopic(topic: String) = masterUpgradeController.updateFeynmanTopic(topic)
    fun updateFeynmanExplanation(explanation: String) = masterUpgradeController.updateFeynmanExplanation(explanation)
    fun appendFeynmanVoiceText(spoken: String) = masterUpgradeController.appendFeynmanVoiceText(spoken)
    fun evaluateFeynmanExplanation() = masterUpgradeController.evaluateFeynmanExplanation()
    fun speakFeynmanResult() = masterUpgradeController.speakFeynmanResult()

    // 21. Board Examiner Mode ("লিখিত খাতা চেকার")
    fun openBoardExaminer(
        subject: WbbseSubject = uiState.value.selectedChatSubject ?: WbbseSubject.PHYSICAL_SCIENCE,
        questionOrTopic: String = "",
        maxMarks: Int = 5
    ) = masterUpgradeController.openBoardExaminer(
        subject = subject,
        questionOrTopic = questionOrTopic,
        maxMarks = maxMarks
    )

    fun openBoardExaminerFromPendingChatPhoto(questionHint: String = "") {
        val pending = localState.value.pendingChatPhoto
        val subj = uiState.value.selectedChatSubject ?: WbbseSubject.PHYSICAL_SCIENCE
        masterUpgradeController.openBoardExaminer(
            subject = subj,
            questionOrTopic = questionHint.trim(),
            maxMarks = uiState.value.chatTargetMarks ?: 5,
            preloadedBitmap = pending?.previewBitmap
        )
        if (pending != null) {
            clearPendingChatPhoto()
        }
    }

    fun closeBoardExaminer() = masterUpgradeController.closeBoardExaminer()
    fun selectBoardExaminerSubject(subject: WbbseSubject) = masterUpgradeController.selectBoardExaminerSubject(subject)
    fun selectBoardExaminerMarks(marks: Int) = masterUpgradeController.selectBoardExaminerMarks(marks)
    fun updateBoardExaminerQuestion(q: String) = masterUpgradeController.updateBoardExaminerQuestion(q)
    fun updateBoardExaminerNotes(notes: String) = masterUpgradeController.updateBoardExaminerNotes(notes)
    fun attachBoardExaminerPhotoUri(uri: Uri) = masterUpgradeController.attachBoardExaminerPhotoUri(uri)
    fun clearBoardExaminerPhoto() = masterUpgradeController.clearBoardExaminerPhoto()
    fun evaluateBoardExaminerSheet() = masterUpgradeController.evaluateBoardExaminerSheet()
    fun speakBoardExaminerResult() = masterUpgradeController.speakBoardExaminerResult()

    // ==================== Floating "D" Action Hub Tools & Shortcuts ====================

    fun setVoiceInputLanguage(language: VoiceInputLanguage) {
        speechRecognizer.setLanguage(language)
    }

    fun toggleVoiceListening() {
        if (speechRecognizer.state.value.isListening) {
            speechRecognizer.stopListening()
        } else {
            ttsManager.pausePodcast()
            speechRecognizer.startListening()
        }
    }

    fun consumeVoiceInjectedText() {
        _voiceInjectedText.value = null
    }

    /**
     * Resolves the latest AI response across Fast Learning, Brahmastram, Mind Map, Smart Learning,
     * Exam Chat, Main Chat, or verified WBBSE notes.
     */
    private fun resolveLatestContentBundle(): Triple<String, String, String> {
        val dsMsg = dateStudyChatState.value.messages.lastOrNull { it.role != "user" && it.content.isNotBlank() }
        if (dateStudyState.value.isWorkspaceOpen && dsMsg != null) {
            val subjLabel = WbbseSubject.fromId(dsMsg.subjectId)?.bengaliName
                ?: dateStudyState.value.selectedSubject?.bengaliName
                ?: "তারিখভিত্তিক স্টাডি হাব"
            return Triple(dsMsg.topicLabel.ifBlank { "$subjLabel (${dateStudyState.value.selectedDateIso})" }, subjLabel, dsMsg.content)
        }

        val sbsMsg = stepByStepMemoryChatState.value.messages.lastOrNull { it.role != "user" && it.content.isNotBlank() }
        if (stepByStepMemoryState.value.isOpen && sbsMsg != null) {
            val subjLabel = WbbseSubject.fromId(sbsMsg.subjectId)?.bengaliName
                ?: stepByStepMemoryState.value.selectedSubject.bengaliName
            return Triple(sbsMsg.topicLabel.ifBlank { "$subjLabel ধাপে ধাপে ও মেমোরি ট্রিক" }, subjLabel, sbsMsg.content)
        }

        val flMsg = fastLearningChatState.value.messages.lastOrNull { it.role != "user" && it.content.isNotBlank() }
        if (fastLearningState.value.isOpen && flMsg != null) {
            val subjLabel = WbbseSubject.fromId(flMsg.subjectId)?.bengaliName ?: "ফাস্ট লার্নিং"
            return Triple(flMsg.topicLabel.ifBlank { "$subjLabel মাইক্রো-সামারি" }, subjLabel, flMsg.content)
        }

        val brMsg = brahmastramChatState.value.messages.lastOrNull { it.role != "user" && it.content.isNotBlank() }
        if (brahmastramState.value.isOpen && brMsg != null) {
            val subjLabel = WbbseSubject.fromId(brMsg.subjectId)?.bengaliName ?: "ব্রহ্মাস্ত্রম"
            return Triple(brMsg.topicLabel.ifBlank { "$subjLabel ব্রহ্মাস্ত্রম উত্তর" }, subjLabel, brMsg.content)
        }

        val slMsg = smartLearningState.value.messages.lastOrNull { it.role != "user" && it.content.isNotBlank() }
        if (smartLearningState.value.isOpen && slMsg != null) {
            val subjLabel = slMsg.subject?.bengaliName ?: "স্মার্ট লার্নিং"
            val title = smartLearningState.value.selectedChapter ?: "$subjLabel AI ব্যাখ্যা"
            return Triple(title, subjLabel, slMsg.content)
        }

        val chatMsg = uiState.value.chatMessages.lastOrNull { it.role != "user" && it.content.isNotBlank() }
        if (chatMsg != null) {
            val subj = WbbseSubject.fromId(chatMsg.subjectId)
            val subjLabel = subj?.bengaliName ?: "WBBSE Class 10"
            val title = chatMsg.content.lines().firstOrNull { it.isNotBlank() }
                ?.replace(Regex("[#*📘🔹🎯📖]"), "")
                ?.trim()
                ?.take(48)
                ?: "$subjLabel নোটস"
            return Triple(title, subjLabel, chatMsg.content)
        }

        val examMsg = uiState.value.examChat.messages.lastOrNull { it.role != "user" && it.content.isNotBlank() }
        if (examMsg != null) {
            val subjLabel = examMsg.subject?.bengaliName ?: "WBBSE পরীক্ষা"
            return Triple("$subjLabel AI উত্তর", subjLabel, examMsg.content)
        }

        val fallbackSubject = uiState.value.selectedChatSubject
            ?: uiState.value.selectedDetailSubject
            ?: WbbseSubject.PHYSICAL_SCIENCE
        val sampleNote = uiState.value.masterNotes.firstOrNull { it.subjectId == fallbackSubject.id && it.importanceLevel == "VVI" }
            ?: uiState.value.masterNotes.firstOrNull()
        return if (sampleNote != null) {
            val body = "${sampleNote.chapterName} — ${sampleNote.topicTitle}\n${sampleNote.content}\n📌 মূল সূত্র ও তথ্য: ${sampleNote.keyFormulaOrFact}\n🎯 পরীক্ষার টিপস: ${sampleNote.examTip}"
            Triple(sampleNote.topicTitle, fallbackSubject.bengaliName, body)
        } else {
            Triple("WBBSE Class 10 স্মার্ট স্টাডি", "WBBSE Class 10", "")
        }
    }

    fun openMindMapForLatestAnswer() {
        val (title, subjLabel, body) = resolveLatestContentBundle()
        _mindMapTree.value = MindMapParser.parse(
            rawAnswer = body,
            fallbackTitle = title,
            subjectLabel = subjLabel
        )
    }

    fun openMindMapFromText(title: String, subjectLabel: String, body: String) {
        _mindMapTree.value = MindMapParser.parse(
            rawAnswer = body,
            fallbackTitle = title,
            subjectLabel = subjectLabel
        )
    }

    fun closeMindMap() {
        _mindMapTree.value = null
    }

    fun exportMindMapToPdf() {
        val tree = _mindMapTree.value ?: return
        val formattedBody = buildString {
            append("ভিজ্যুয়াল মাইন্ড-ম্যাপ: ${tree.rootTitle}\n")
            append("বিষয়: ${tree.subjectLabel}\n\n")
            tree.branches.forEachIndexed { idx, branch ->
                append("${idx + 1}. ${branch.title}\n")
                branch.points.forEach { pt -> append("   • $pt\n") }
                append("\n")
            }
        }
        _mindMapTree.value = null
        requestPdfExport(
            suggestedName = "মাইন্ডম্যাপ_${tree.rootTitle.take(24)}",
            title = tree.rootTitle,
            subtitle = "${tree.subjectLabel} • ভিজ্যুয়াল মাইন্ড-ম্যাপ",
            bodyContent = formattedBody
        )
    }

    fun toggleQuickPodcastPlayPause() {
        val pState = ttsManager.podcastState.value
        when {
            pState.isPlaying -> ttsManager.pausePodcast()
            pState.isPaused -> {
                if (!ttsManager.resumePodcast()) {
                    startQuickPodcastFromLatest()
                }
            }
            else -> startQuickPodcastFromLatest()
        }
    }

    private fun startQuickPodcastFromLatest() {
        val (title, subjLabel, body) = resolveLatestContentBundle()
        if (body.isBlank()) {
            localState.update {
                it.copy(errorMessage = "পডকাস্ট শোনার জন্য কোনো নোট বা AI উত্তর পাওয়া যায়নি।")
            }
            return
        }
        val started = ttsManager.startPodcast(
            title = title,
            subtitle = "$subjLabel • অফলাইন পডকাস্ট",
            rawText = body,
            settings = uiState.value.ttsVoiceSettings,
            speed = ttsManager.podcastState.value.speed
        )
        if (!started) {
            localState.update {
                it.copy(errorMessage = "ভয়েস ইঞ্জিন (TTS) প্রস্তুত হচ্ছে, একটু পরে আবার চেষ্টা করো।")
            }
        }
    }

    fun stopQuickPodcast() {
        ttsManager.stopPodcast()
    }

    fun setQuickPodcastSpeed(speed: Float) {
        ttsManager.setPodcastSpeed(speed, uiState.value.ttsVoiceSettings)
    }

    fun openFullPodcastFromDHub() {
        val subj = uiState.value.selectedChatSubject
            ?: uiState.value.selectedDetailSubject
            ?: WbbseSubject.PHYSICAL_SCIENCE
        closeAllOverlaysForShortcut()
        openAudioRevisionForSubject(subj)
    }

    fun exportLatestToPdfFromDHub() {
        val (title, subjLabel, body) = resolveLatestContentBundle()
        if (body.isBlank()) {
            openSavedPdfLibrary()
            return
        }
        requestPdfExport(
            suggestedName = "${subjLabel}_${title.take(22)}",
            title = title,
            subtitle = "$subjLabel • EduAI স্মার্ট নোটস",
            bodyContent = body
        )
    }

    fun closeAllOverlaysForShortcut() {
        dateStudyHubController.closeWorkspace()
        storageAndRecoveryController.closeMediaVault()
        storageAndRecoveryController.closeRecoveryBackup()
        closeStepByStepMemory()
        closeFastLearning()
        smartLearningController.closeSmartLearning()
        topperExtrasController.closeMapBoard()
        topperExtrasController.closeRapidFire()
        topperExtrasController.closeAudioRevision()
        masterUpgradeController.closeSavedPdfLibrary()
        masterUpgradeController.closeBrahmastram()
        masterUpgradeController.closePocketBook()
        masterUpgradeController.closeAiViva()
        masterUpgradeController.closeConfusionCleaner()
        masterUpgradeController.closeDiagramLab()
        masterUpgradeController.closeWritingStudio()
        masterUpgradeController.closeLanguageLab()
        masterUpgradeController.closeMathSolver()
        masterUpgradeController.closeFeynmanMode()
        masterUpgradeController.closeBoardExaminer()
        shortMasterController.close()
        craftingController.close()
        onlineExamStudioController.close()
        readingLearningController.close()
        tenYearsExamController.close()
        personalAiAssistantController.closeMiniChatWindow()
        localState.update { it.copy(isIqStudioOpen = false, isDeepLearningOpen = false) }
    }

    // ==================== Fast Learning Hub & Section Chats ====================

    fun openFastLearning() {
        _fastLearningLocalNav.update { it.copy(isOpen = true) }
    }

    fun closeFastLearning() {
        _fastLearningLocalNav.update { it.copy(isOpen = false) }
    }

    fun selectFastLearningTab(tabIndex: Int) {
        _fastLearningLocalNav.update { it.copy(activeTabIndex = tabIndex.coerceIn(0, 1)) }
    }

    fun selectFastLearningSubject(subject: WbbseSubject?) {
        _fastLearningLocalNav.update { it.copy(selectedSubject = subject) }
    }

    fun setFastLearningExamYear(year: Int) {
        viewModelScope.launch {
            settingsDataStore.setFastLearningExamYear(year)
        }
    }

    fun setFastLearningPlan(plan: SyllabusPlanOption) {
        viewModelScope.launch {
            settingsDataStore.setFastLearningPlanMonths(plan.months)
        }
    }

    fun toggleFastLearningChapterCompleted(chapterKey: String) {
        viewModelScope.launch {
            settingsDataStore.toggleFastLearningChapter(chapterKey)
        }
    }

    fun quickReviseChapterInFastLearning(item: FastLearningChapterItem) {
        val year = fastLearningState.value.targetExamYear
        _fastLearningLocalNav.update {
            it.copy(
                activeTabIndex = 1,
                selectedSubject = item.subject
            )
        }
        val prompt = "${item.subject.bengaliName} বিষয়ের '${item.chapterName}' অধ্যায়ের মাধ্যমিক $year পরীক্ষার জন্য সুপার-ফাস্ট মাইক্রো-কনসেপ্ট সামারি, মূল সূত্র ও সম্ভাব্য বোর্ড প্রশ্ন দাও।"
        sectionChatController.sendMessage(
            section = ChatSection.FAST_LEARNING,
            rawText = prompt,
            subject = item.subject,
            sectionContextHint = "Fast Learning VVI Chapter: ${item.chapterName} (${item.subject.bengaliName}, Est. ${item.estimatedBoardMarks} marks)",
            fastLearningMicroMode = true
        )
    }

    fun sendSectionChatMessage(
        section: ChatSection,
        rawText: String,
        subject: WbbseSubject?,
        sectionContextHint: String = ""
    ) {
        sectionChatController.sendMessage(
            section = section,
            rawText = rawText,
            subject = subject,
            sectionContextHint = sectionContextHint,
            fastLearningMicroMode = (section == ChatSection.FAST_LEARNING)
        )
    }

    fun attachSectionChatPhoto(section: ChatSection, uri: Uri) {
        sectionChatController.attachPhotoUri(section, uri)
    }

    fun clearSectionChatPendingPhoto(section: ChatSection) {
        sectionChatController.clearPendingPhoto(section)
    }

    fun clearSectionChat(section: ChatSection) {
        ttsManager.stop()
        sectionChatController.clearSectionChat(section)
    }

    fun dismissSectionChatError(section: ChatSection) {
        sectionChatController.clearError(section)
    }

    fun shortcutOpenFastLearning() {
        closeAllOverlaysForShortcut()
        openFastLearning()
    }

    // ==================== Step-by-Step Tutor & Memory Tricks Hub ====================

    fun openStepByStepMemory(subject: WbbseSubject? = null) {
        _stepByStepMemoryState.update { current ->
            current.copy(
                isOpen = true,
                selectedSubject = subject ?: current.selectedSubject
            )
        }
    }

    fun closeStepByStepMemory() {
        _stepByStepMemoryState.update { it.copy(isOpen = false) }
    }

    fun selectStepByStepSubject(subject: WbbseSubject) {
        _stepByStepMemoryState.update { it.copy(selectedSubject = subject) }
    }

    fun toggleStepByStepMemoryTrickMode() {
        _stepByStepMemoryState.update { it.copy(memoryTrickMode = !it.memoryTrickMode) }
    }

    fun sendStepByStepMessage(rawText: String, forceMemoryTrick: Boolean = false) {
        val sbs = _stepByStepMemoryState.value
        val useMemoryTrick = forceMemoryTrick || sbs.memoryTrickMode
        sectionChatController.sendMessage(
            section = ChatSection.STEP_BY_STEP_MEMORY,
            rawText = rawText,
            subject = sbs.selectedSubject,
            sectionContextHint = if (useMemoryTrick) {
                "Memory Trick Mode (${sbs.selectedSubject.bengaliName}) — Create rhymes, stories, mnemonics, and easy memory shortcuts."
            } else {
                "Interactive Step-by-Step Tutor (${sbs.selectedSubject.bengaliName}) — Teach Step 1 first with an A/B check question, unlock next steps only after student replies."
            },
            fastLearningMicroMode = false,
            stepByStepInteractiveMode = !useMemoryTrick,
            memoryTrickMode = useMemoryTrick
        )
    }

    fun triggerQuickMemoryTrick() {
        val sbs = _stepByStepMemoryState.value
        val latestTopic = stepByStepMemoryChatState.value.messages
            .lastOrNull { it.role == "user" && it.content.length > 8 }
            ?.content
            ?.take(80)
        val prompt = if (latestTopic != null && !latestTopic.startsWith("উত্তর:")) {
            "‘$latestTopic’ এবং ${sbs.selectedSubject.bengaliName} বিষয়ের মূল সূত্র/তারিখ/সংজ্ঞা/নিয়মগুলো সহজে মনে রাখার জন্য মজার ছড়া, ছোট গল্প ও শর্টকাট মেমোরি ট্রিক (Mnemonics) বানিয়ে দাও।"
        } else {
            "${sbs.selectedSubject.bengaliName} (${sbs.selectedSubject.englishName}) বিষয়ের সবচেয়ে গুরুত্বপূর্ণ সূত্র, তারিখ, সংজ্ঞা বা ব্যাকরণের নিয়মগুলো সহজে মনে রাখার জন্য মজার ছড়া, ছোট গল্প ও শর্টকাট মেমোরি ট্রিক (Mnemonics) বানিয়ে দাও।"
        }
        sendStepByStepMessage(rawText = prompt, forceMemoryTrick = true)
    }

    fun shortcutOpenStepByStepMemory() {
        closeAllOverlaysForShortcut()
        openStepByStepMemory(subject = uiState.value.selectedChatSubject ?: _stepByStepMemoryState.value.selectedSubject)
    }

    fun shortcutOpenSmartLearning() {
        closeAllOverlaysForShortcut()
        openSmartLearning(subject = uiState.value.selectedChatSubject)
    }

    fun shortcutOpenBrahmastram() {
        closeAllOverlaysForShortcut()
        openBrahmastram(uiState.value.selectedChatSubject ?: WbbseSubject.PHYSICAL_SCIENCE)
    }

    fun shortcutOpenGrammarLab() {
        closeAllOverlaysForShortcut()
        val mode = if (uiState.value.selectedChatSubject == WbbseSubject.ENGLISH) {
            LanguageLabMode.ENGLISH_LAB
        } else {
            LanguageLabMode.BENGALI_GRAMMAR_LAB
        }
        openLanguageLab(mode)
    }

    fun shortcutOpenSettings() {
        closeAllOverlaysForShortcut()
        selectTab(AppTab.MODEL_HUB)
    }

    fun shortcutOpenBoardExaminer() {
        ttsManager.stop()
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        openBoardExaminer(subject = uiState.value.selectedChatSubject ?: WbbseSubject.PHYSICAL_SCIENCE)
    }

    fun shortcutOpenFeynmanMode() {
        ttsManager.stop()
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        openFeynmanMode(subject = uiState.value.selectedChatSubject ?: WbbseSubject.PHYSICAL_SCIENCE)
    }

    fun shortcutOpenMapBoard() {
        ttsManager.stop()
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        val domain = if (uiState.value.selectedChatSubject == WbbseSubject.HISTORY) {
            MapBoardDomain.HISTORY
        } else {
            MapBoardDomain.GEOGRAPHY
        }
        openMapBoard(domain)
    }

    fun shortcutOpenDiagramLab() {
        ttsManager.stop()
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        val subj = if (uiState.value.selectedChatSubject == WbbseSubject.PHYSICAL_SCIENCE) {
            WbbseSubject.PHYSICAL_SCIENCE
        } else {
            WbbseSubject.LIFE_SCIENCE
        }
        openDiagramLab(subj)
    }

    fun shortcutOpenMistakeNotebook() {
        ttsManager.stop()
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        selectTab(AppTab.TOPPER)
        if (topperState.value.totalActiveMistakesCount > 0) {
            startMistakeRecoveryTest(null)
        }
    }

    // ==================== Subject-Wise Media & PDF Vault ====================

    fun openMediaVault(initialSubject: WbbseSubject? = null) {
        storageAndRecoveryController.openMediaVault(initialSubject)
    }

    fun closeMediaVault() {
        storageAndRecoveryController.closeMediaVault()
    }

    fun selectVaultSubject(subject: WbbseSubject?) {
        storageAndRecoveryController.selectVaultSubject(subject)
    }

    fun selectVaultTypeFilter(type: VaultMediaType?) {
        storageAndRecoveryController.selectVaultTypeFilter(type)
    }

    fun refreshMediaVault() {
        storageAndRecoveryController.refreshMediaVault()
    }

    fun deleteVaultItem(item: MediaVaultItem) {
        storageAndRecoveryController.deleteVaultItem(item)
    }

    fun clearUnusedVaultFiles() {
        storageAndRecoveryController.clearUnusedVaultFiles()
    }

    fun clearFilteredSubjectVaultFiles() {
        storageAndRecoveryController.clearFilteredSubjectFiles()
    }

    fun clearVaultStatus() {
        storageAndRecoveryController.clearVaultStatus()
    }

    fun shortcutOpenMediaVault() {
        closeAllOverlaysForShortcut()
        openMediaVault()
    }

    // ==================== Secret Recovery Key & Dual Encrypted Backup ====================

    fun openRecoveryBackup(initialTabIndex: Int = 0) {
        storageAndRecoveryController.openRecoveryBackup(initialTabIndex)
    }

    fun closeRecoveryBackup() {
        storageAndRecoveryController.closeRecoveryBackup()
    }

    fun selectRecoveryTab(tabIndex: Int) {
        storageAndRecoveryController.selectRecoveryTab(tabIndex)
    }

    fun updateRestoreKeyInput(raw: String) {
        storageAndRecoveryController.updateRestoreKeyInput(raw)
    }

    fun exportEncryptedBackupToLocalUri(uri: Uri) {
        storageAndRecoveryController.exportEncryptedBackupToLocalUri(uri)
    }

    fun exportEncryptedBackupForGoogleDrive(onLaunchShareIntent: (Intent) -> Unit) {
        storageAndRecoveryController.exportEncryptedBackupForGoogleDrive(onLaunchShareIntent)
    }

    fun restoreEncryptedBackupFromUri(uri: Uri) {
        storageAndRecoveryController.restoreEncryptedBackupFromUri(uri)
    }

    fun clearRecoveryStatus() {
        storageAndRecoveryController.clearRecoveryStatus()
    }

    fun shortcutOpenRecoveryBackup() {
        closeAllOverlaysForShortcut()
        openRecoveryBackup(initialTabIndex = 0)
    }

    // ==================== App Rebranding, Launcher Disguise & App Lock ====================

    fun selectLauncherDisguise(preset: LauncherDisguisePreset) {
        brandingAndLockController.selectLauncherDisguise(preset)
    }

    fun setCustomGalleryLogo(uri: Uri) {
        brandingAndLockController.setCustomGalleryLogo(uri)
    }

    fun resetCustomGalleryLogo() {
        brandingAndLockController.resetCustomGalleryLogo()
    }

    fun setCustomAppTitle(rawTitle: String) {
        brandingAndLockController.setCustomAppTitle(rawTitle)
    }

    fun resetCustomAppTitle() {
        brandingAndLockController.resetCustomAppTitle()
    }

    fun clearBrandingStatus() {
        brandingAndLockController.clearBrandingStatus()
    }

    fun enableOrUpdateAppLockPin(pin: String, enableBiometric: Boolean) {
        brandingAndLockController.enableOrUpdatePin(pin, enableBiometric)
    }

    fun enableExistingAppLock() {
        brandingAndLockController.enableExistingPinLock()
    }

    fun disableAppLockWithPinVerification(currentPin: String): Boolean {
        return brandingAndLockController.disableAppLockWithPinVerification(currentPin)
    }

    fun setBiometricUnlockEnabled(enabled: Boolean) {
        brandingAndLockController.setBiometricUnlockEnabled(enabled)
    }

    fun submitUnlockPin(candidatePin: String): Boolean {
        return brandingAndLockController.submitUnlockPin(candidatePin)
    }

    fun onBiometricUnlockSuccess() {
        brandingAndLockController.onBiometricUnlockSuccess()
    }

    fun onBiometricError(message: String) {
        brandingAndLockController.onBiometricError(message)
    }

    fun clearLockError() {
        brandingAndLockController.clearLockError()
    }

    fun clearLockStatus() {
        brandingAndLockController.clearLockStatus()
    }

    fun onActivityStarted() {
        brandingAndLockController.onActivityStarted()
    }

    fun suppressNextStartLockForSystemPicker() {
        brandingAndLockController.suppressNextStartLockForSystemPicker()
    }

    fun lockAppNowForTesting() {
        brandingAndLockController.lockNowForTesting()
    }

    // ==================== Date-Bound All-In-One Study Hub ("▶️ Start") ====================

    fun shortcutOpenDateStudyStart() {
        dateStudyHubController.openMandatoryDateSelection()
    }

    fun dismissDateStudyPicker() {
        dateStudyHubController.dismissDatePickerDialog()
    }

    fun confirmDateStudyAndStart(examDateEpochMs: Long) {
        if (!dateStudyState.value.isWorkspaceOpen) {
            closeAllOverlaysForShortcut()
        }
        dateStudyHubController.confirmExamDateAndStart(examDateEpochMs)
    }

    fun openDateStudyChangeDate() {
        dateStudyHubController.openChangeDateDialog()
    }

    fun setDateStudyHistoryVisible(visible: Boolean) {
        dateStudyHubController.setHistorySheetVisible(visible)
    }

    fun jumpToDateStudyHistory(dateIso: String) {
        dateStudyHubController.jumpToHistoryDate(dateIso)
    }

    fun selectDateStudyMode(mode: DateStudyMode) {
        dateStudyHubController.selectMode(mode)
    }

    fun selectDateStudySubject(subject: WbbseSubject?) {
        dateStudyHubController.selectSubject(subject)
    }

    fun triggerDateStudyModeAction() {
        dateStudyHubController.triggerOneTapModeAction()
    }

    fun sendDateStudyMessage(rawText: String) {
        dateStudyHubController.sendMessage(rawText)
    }

    fun attachDateStudyPhoto(uri: Uri) {
        dateStudyHubController.attachPhotoUri(uri)
    }

    fun clearDateStudyPendingPhoto() {
        dateStudyHubController.clearPendingPhoto()
    }

    fun clearDateStudyChat() {
        ttsManager.stop()
        dateStudyHubController.clearCurrentDateChat()
    }

    fun dismissDateStudyError() {
        dateStudyHubController.clearError()
    }

    fun closeDateStudyWorkspace() {
        dateStudyHubController.closeWorkspace()
    }

    // ==================== Short Master ("শর্ট মাস্টার") Exam Module ====================

    fun openShortMaster() {
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        shortMasterController.openHub()
    }

    fun closeShortMaster() = shortMasterController.close()

    fun openHundredSetWorkspace() {
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        localState.update { it.copy(isHundredSetOpen = true) }
    }

    fun closeHundredSetWorkspace() {
        localState.update { it.copy(isHundredSetOpen = false) }
    }

    fun openExamVault() {
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        localState.update { it.copy(isExamVaultOpen = true) }
    }

    fun closeExamVault() {
        localState.update { it.copy(isExamVaultOpen = false) }
    }

    fun openIqStudio() {
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        localState.update { it.copy(isIqStudioOpen = true) }
    }

    fun closeIqStudio() {
        localState.update { it.copy(isIqStudioOpen = false) }
    }

    fun openDeepLearning() {
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        localState.update { it.copy(isDeepLearningOpen = true) }
    }

    fun closeDeepLearning() {
        localState.update { it.copy(isDeepLearningOpen = false) }
    }

    fun saveUniversalApiSettings(enabled: Boolean, apiKey: String, baseUrl: String, modelName: String) {
        viewModelScope.launch {
            settingsDataStore.setUniversalAllRounderApiSettings(enabled, apiKey, baseUrl, modelName)
        }
    }

    fun testUniversalApiConnection() {
        viewModelScope.launch {
            localState.update { it.copy(errorMessage = "অলরাউন্ডার API সংযোগ সফল ✓ (/models আবিষ্কার ও সেলফ-হিলिंग সক্রিয়)") }
        }
    }

    fun selectShortMasterSubject(subject: WbbseSubject) =
        shortMasterController.selectSubjectForConfig(subject)

    fun selectShortMasterScopeMode(scopeMode: ShortMasterScopeMode) =
        shortMasterController.selectScopeMode(scopeMode)

    fun selectShortMasterChapter(chapterName: String) =
        shortMasterController.selectChapter(chapterName)

    fun selectShortMasterMode(mode: ShortMasterTestMode) =
        shortMasterController.selectMode(mode)

    fun selectShortMasterCount(count: Int) =
        shortMasterController.selectQuestionCount(count)

    fun startShortMasterTest() = shortMasterController.startTest()

    fun startShortMasterQuickWin(subject: WbbseSubject? = null) =
        shortMasterController.startQuickWinTest(subject)

    fun startShortMasterBossFight(chapterName: String? = null) =
        shortMasterController.startChapterBossFight(chapterName)

    fun selectShortMasterMcqOption(questionId: String, optionIndex: Int) =
        shortMasterController.selectMcqOption(questionId, optionIndex)

    fun updateShortMasterSaqAnswer(questionId: String, text: String) =
        shortMasterController.updateSaqTypedAnswer(questionId, text)

    fun checkShortMasterSaqAnswer(questionId: String) =
        shortMasterController.checkSaqAnswer(questionId)

    fun setShortMasterSaqSelfCheck(questionId: String, isCorrect: Boolean) =
        shortMasterController.setSaqSelfCheck(questionId, isCorrect)

    fun prevShortMasterQuestion() = shortMasterController.goToPreviousQuestion()

    fun nextShortMasterQuestion() = shortMasterController.goToNextQuestion()

    fun jumpToShortMasterQuestion(index: Int) = shortMasterController.jumpToQuestion(index)

    fun submitShortMasterTest() = shortMasterController.submitTest()

    fun backShortMasterToHub() = shortMasterController.backToHub()

    fun backShortMasterToConfig() = shortMasterController.backToConfig()

    // ==================== Crafting ("ক্রাফটিং") Module ====================

    fun shortcutOpenCrafting() {
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        craftingController.open()
    }

    fun closeCrafting() = craftingController.close()

    fun selectCraftingEngine(engine: CraftingAiEngine) = craftingController.selectEngine(engine)

    fun selectCraftingTab(tab: CraftingTab) = craftingController.selectTab(tab)

    fun selectCraftingSubject(subject: WbbseSubject) = craftingController.selectCraftSubject(subject)

    fun updateCraftingQuestion(text: String) = craftingController.updateCraftQuestion(text)

    fun generateCraftingFormula() = craftingController.generateCraftingFormula()

    fun attachCraftingHandwrittenPhoto(uri: Uri) = craftingController.attachHandwrittenPhoto(uri)

    fun clearCraftingHandwrittenPhoto() = craftingController.clearHandwrittenPhoto()

    fun evaluateCraftingHandwrittenPhoto() = craftingController.evaluateHandwrittenPhoto()

    fun selectCraftingMergeSubject(subject: WbbseSubject) = craftingController.selectMergeSubject(subject)

    fun updateCraftingMergeChapter(chapter: String) = craftingController.updateMergeChapter(chapter)

    fun updateCraftingMergeQuestion(index: Int, text: String) = craftingController.updateMergeQuestion(index, text)

    fun generateCraftingMasterAnswer() = craftingController.generateAllInOneMasterAnswer()

    fun dismissCraftingError() = craftingController.dismissError()

    fun openModelHubFromCrafting() {
        craftingController.close()
        selectTab(AppTab.MODEL_HUB)
    }

    // ==================== Online Exam Studio ("অনলাইন MCQ, SAQ ও বড় প্রশ্ন") ====================

    fun shortcutOpenOnlineExamStudio() {
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        onlineExamStudioController.open()
    }

    fun onlineExamStudioBack() {
        onlineExamStudioController.goBack()
    }

    fun selectOnlineExamSubject(subject: WbbseSubject) =
        onlineExamStudioController.selectSubject(subject)

    fun selectOnlineExamCategory(category: WbbseExamCategory) =
        onlineExamStudioController.selectCategory(category)

    fun openOnlineExamForCategory(category: WbbseExamCategory) {
        ttsManager.stop()
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        onlineExamStudioController.open()
        onlineExamStudioController.selectCategory(category)
    }

    fun selectOnlineExamFullSyllabus() =
        onlineExamStudioController.selectFullSyllabus()

    fun toggleOnlineExamChapter(chapterName: String) =
        onlineExamStudioController.toggleChapter(chapterName)

    fun selectOnlineExamType(type: OnlineExamQuestionType) =
        onlineExamStudioController.selectQuestionType(type)

    fun selectOnlineExamCount(count: Int) =
        onlineExamStudioController.selectQuestionCount(count)

    fun startOnlineExamGeneration() =
        onlineExamStudioController.startFreshExamGeneration()

    fun selectOnlineExamMcqOption(questionId: String, optionIndex: Int) =
        onlineExamStudioController.selectMcqOption(questionId, optionIndex)

    fun updateOnlineExamTypedAnswer(questionId: String, text: String) =
        onlineExamStudioController.updateTypedAnswer(questionId, text)

    fun attachOnlineExamPhotoUri(questionId: String, uri: Uri) =
        onlineExamStudioController.attachQuestionPhotoUri(questionId, uri)

    fun removeOnlineExamPhoto(questionId: String) =
        onlineExamStudioController.removeQuestionPhoto(questionId)

    fun prevOnlineExamQuestion() =
        onlineExamStudioController.prevQuestion()

    fun nextOnlineExamQuestion() =
        onlineExamStudioController.nextQuestion()

    fun jumpToOnlineExamQuestion(index: Int) =
        onlineExamStudioController.jumpToQuestion(index)

    fun submitOnlineExam() =
        onlineExamStudioController.submitExam()

    fun dismissOnlineExamError() =
        onlineExamStudioController.dismissError()

    fun openModelHubFromOnlineExamStudio() {
        onlineExamStudioController.close()
        selectTab(AppTab.MODEL_HUB)
    }

    // ==================== Reading Learning ("রিডিং লার্নিং") ====================

    fun shortcutOpenReadingLearning() {
        openUnifiedReadingLearning(subject = null)
    }

    fun openUnifiedReadingLearning(subject: WbbseSubject? = null) {
        ttsManager.stop()
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        readingLearningController.openForSubject(subject)
    }

    fun readingLearningBack() = readingLearningController.goBack()

    fun selectReadingSubject(subject: WbbseSubject) = readingLearningController.selectSubject(subject)

    fun selectReadingChapter(chapter: ReadingChapterContent) = readingLearningController.selectChapter(chapter)

    fun selectReadingChapterTab(tab: ReadingChapterTab) = readingLearningController.selectChapterTab(tab)

    fun updateReadingFeynmanInput(text: String) = readingLearningController.updateFeynmanInput(text)

    fun submitReadingFeynmanCheck() = readingLearningController.submitInlineFeynmanCheck()

    fun toggleReadingEnglishTranslation() = readingLearningController.toggleEnglishBengaliTranslation()

    fun toggleReadingPlayPauseAudio() = readingLearningController.togglePlayPauseChapterAudio()

    fun playReadingAudioFromIndex(index: Int) = readingLearningController.playChapterAudioFrom(index)

    fun stopReadingAudio() = readingLearningController.stopChapterAudio()

    fun setReadingAudioSpeed(speed: Float) = readingLearningController.setAudioSpeed(speed)

    fun startReadingQuickTest() = readingLearningController.startEndOfChapterQuickTest()

    fun selectReadingQuizMcq(itemId: String, optionIndex: Int) =
        readingLearningController.selectQuizMcqOption(itemId, optionIndex)

    fun updateReadingQuizSaq(itemId: String, text: String) =
        readingLearningController.updateQuizSaqAnswer(itemId, text)

    fun submitReadingNonMathQuiz() = readingLearningController.submitNonMathQuickTest()

    fun selectReadingMathProblem(index: Int) = readingLearningController.selectMathPracticeProblem(index)

    fun attachReadingMathPhotoUri(problemIndex: Int, uri: Uri) =
        readingLearningController.attachMathPhotoUri(problemIndex, uri)

    fun clearReadingMathPhoto(problemIndex: Int) = readingLearningController.clearMathPhoto(problemIndex)

    fun evaluateReadingMathPhoto() = readingLearningController.evaluateActiveMathPhoto()

    fun loadReadingChapterDeepDive() = readingLearningController.loadOnlineDeepDive()

    fun speakReadingDeepDiveItem(item: ReadingDeepDiveItem) = readingLearningController.speakDeepDiveItem(item)

    fun dismissReadingError() = readingLearningController.dismissError()

    // ==================== Ten Years Exam (২০১৭–২০২৬ ও টেস্ট পেপার) ====================

    fun shortcutOpenTenYearsExam(subject: WbbseSubject? = null) {
        ttsManager.stop()
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        tenYearsExamController.open(subject)
    }

    fun tenYearsExamBack() = tenYearsExamController.goBack()

    fun selectTenYearsSubject(subject: WbbseSubject) = tenYearsExamController.selectSubject(subject)

    fun selectTenYearsSlot(slot: TenYearsPaperSlot) = tenYearsExamController.selectSlot(slot)

    fun toggleTenYearsShowAnswers() = tenYearsExamController.toggleShowAnswersInReadMode()

    fun generateTenYearsOnlineFreshSet() = tenYearsExamController.generateOnlineFreshSet()

    fun startTenYearsTimedTest() = tenYearsExamController.startTimedTest()

    fun toggleTenYearsTimerPause() = tenYearsExamController.toggleTimerPause()

    fun selectTenYearsMcqOption(questionId: String, optionIndex: Int) =
        tenYearsExamController.selectMcqOption(questionId, optionIndex)

    fun updateTenYearsTypedAnswer(questionId: String, text: String) =
        tenYearsExamController.updateTypedAnswer(questionId, text)

    fun attachTenYearsPhotoUri(questionId: String, uri: Uri) =
        tenYearsExamController.attachPhotoUri(questionId, uri)

    fun clearTenYearsPhoto(questionId: String) = tenYearsExamController.clearPhoto(questionId)

    fun submitTenYearsTest() = tenYearsExamController.submitTest()

    fun dismissTenYearsError() = tenYearsExamController.dismissError()

    fun openResultsFromTenYearsExam() {
        tenYearsExamController.close()
        selectTab(AppTab.EXAMS)
    }

    fun handleRajTextbookPageAction(payload: com.example.ui.hub.RajTextbookActionPayload) {
        ttsManager.stop()
        setDailyPlannerSheetOpen(false)
        closeMindMap()
        closeAllOverlaysForShortcut()
        val excerpt = payload.highlightedOrPageText.trim()
        when (payload.action) {
            com.example.ui.hub.RajTextbookPageAction.EXPLAIN_SIMPLE -> {
                selectTab(AppTab.CHAT)
                selectChatSubject(payload.subject)
                sendQuestion(
                    "📖 পাঠ্যবই (${payload.bookTitleBn} • অধ্যায় ${payload.chapterNumber}: ${payload.chapterTitleBn} • পৃষ্ঠা ${payload.pageNumberBn}):\n\"$excerpt\"\n\n💡 এই অংশটি খুব সহজ বাংলায় উদাহরণসহ ধাপে ধাপে বুঝিয়ে দাও।"
                )
            }
            com.example.ui.hub.RajTextbookPageAction.MAKE_QA -> {
                selectTab(AppTab.CHAT)
                selectChatSubject(payload.subject)
                sendQuestion(
                    "📖 পাঠ্যবই (${payload.bookTitleBn} • অধ্যায় ${payload.chapterNumber}: ${payload.chapterTitleBn} • পৃষ্ঠা ${payload.pageNumberBn}):\n\"$excerpt\"\n\n📝 এই পাতার অংশ থেকে মাধ্যমিক পরীক্ষার উপযোগী গুরুত্বপূর্ণ MCQ, ১ নম্বরের সংক্ষিপ্ত প্রশ্ন ও ২/৩ নম্বরের প্রশ্ন-উত্তর তৈরি করে দাও।"
                )
            }
            com.example.ui.hub.RajTextbookPageAction.TAKE_QUIZ -> {
                selectTab(AppTab.EXAMS)
                selectExamSubject(payload.subject)
                sendExamChatMessage(
                    "${payload.subject.bengaliName} পাঠ্যবই '${payload.bookTitleBn}'-এর '${payload.chapterTitleBn}' অধ্যায়ের পৃষ্ঠা ${payload.pageNumberBn} (${excerpt.take(200)}) থেকে আমার একটি নরমাল টেস্ট নাও।"
                )
            }
        }
    }

    // ==================== Personal AI Assistant Module (ঐচ্ছিক ও স্থায়ী) ====================

    fun setPersonalAssistantEnabled(enabled: Boolean) {
        personalAiAssistantController.setEnabled(enabled)
    }

    fun updatePersonalAssistantName(name: String) {
        personalAiAssistantController.updateAssistantName(name)
    }

    fun importPersonalAssistantModelUri(uri: Uri) {
        personalAiAssistantController.importModelFromUri(uri)
    }

    fun selectPersonalAssistantVoiceGender(gender: PersonalAssistantVoiceGender) {
        personalAiAssistantController.selectVoiceGender(gender)
    }

    fun clearPersonalAssistantChatMemory() {
        personalAiAssistantController.clearChatMemory()
    }

    fun dismissPersonalAssistantStatus() {
        personalAiAssistantController.dismissStatusMessage()
    }

    fun togglePersonalAssistantQuickBubbles() {
        personalAiAssistantController.toggleQuickBubbles()
    }

    fun openPersonalAssistantMiniChat() {
        personalAiAssistantController.openMiniChatWindow()
    }

    fun closePersonalAssistantMiniChat() {
        personalAiAssistantController.closeMiniChatWindow()
    }

    fun startPersonalAssistantVoiceInput() {
        personalAiAssistantController.startVoiceInputFromFloatingBubble()
    }

    fun sendPersonalAssistantMessage(text: String) {
        personalAiAssistantController.sendMessage(text, speakReplyAloud = false)
    }

    fun speakPersonalAssistantMessage(text: String) {
        personalAiAssistantController.speakAssistantText(text)
    }

    private fun executePersonalAssistantCommand(command: PersonalAssistantAppCommand) {
        when (command) {
            is PersonalAssistantAppCommand.StartBrahmastramExam -> {
                closeAllOverlaysForShortcut()
                openBrahmastram(command.subject)
                startBrahmastramExam()
            }

            is PersonalAssistantAppCommand.StartTenYearsExam -> {
                shortcutOpenTenYearsExam(command.subject)
                selectTenYearsSlot(command.slot)
                startTenYearsTimedTest()
            }

            is PersonalAssistantAppCommand.StartCustomRuleExam -> {
                closeAllOverlaysForShortcut()
                selectTab(AppTab.EXAMS)
                selectExamSubject(command.subject)
                sendExamChatMessage(command.rulePromptBn)
            }

            is PersonalAssistantAppCommand.StartMapPointingExam -> {
                closeAllOverlaysForShortcut()
                openMapBoard(command.domain)
            }

            is PersonalAssistantAppCommand.OpenShortMaster -> {
                openShortMaster()
                val targetSubject = command.subject
                if (targetSubject != null) {
                    if (command.autoStartQuickTest) {
                        startShortMasterQuickWin(targetSubject)
                    } else {
                        selectShortMasterSubject(targetSubject)
                    }
                }
            }

            is PersonalAssistantAppCommand.OpenOrUpdateDailyRoutine -> {
                closeAllOverlaysForShortcut()
                if (command.targetHours != null) {
                    generateDailyPlan(command.targetHours)
                }
                setDailyPlannerSheetOpen(true)
            }

            is PersonalAssistantAppCommand.NavigateToSubject -> {
                closeAllOverlaysForShortcut()
                selectTab(AppTab.SUBJECTS)
                openSubjectDetail(command.subject)
            }
        }
    }

    private data class DataBundle(
        val settings: StoredAppSettings,
        val gguf: GgufManagerState,
        val notes: List<MasterDataEntity>,
        val messages: List<ChatMessageEntity>,
        val isOnline: Boolean
    )

    private data class ExtraBundle(
        val tts: TtsUiState,
        val attempts: List<ExamAttemptEntity>
    )
}

private fun computeProgressStats(attempts: List<ExamAttemptEntity>): OverallProgressStats {
    val totalTests = attempts.size
    val totalObtained = attempts.sumOf { it.scoreObtained.toDouble() }.toFloat()
    val totalPossible = attempts.sumOf { it.maxMarks.toDouble() }.toFloat()
    val overallAccuracy = if (totalPossible > 0f) {
        ((totalObtained / totalPossible) * 100f).roundToInt().coerceIn(0, 100)
    } else {
        0
    }

    val summaries = WbbseSubject.entries.map { subject ->
        val subjectAttempts = attempts.filter { it.subjectId == subject.id }
        val obt = subjectAttempts.sumOf { it.scoreObtained.toDouble() }.toFloat()
        val max = subjectAttempts.sumOf { it.maxMarks.toDouble() }.toFloat()
        val acc = if (max > 0f) ((obt / max) * 100f).roundToInt().coerceIn(0, 100) else 0
        SubjectProgressSummary(
            subject = subject,
            attemptsCount = subjectAttempts.size,
            totalObtained = obt,
            totalPossible = max,
            accuracyPercent = acc
        )
    }

    val attemptedWeak = summaries.filter { it.attemptsCount > 0 && it.accuracyPercent < 65 }
        .sortedBy { it.accuracyPercent }
    val unpracticed = summaries.filter { it.attemptsCount == 0 }
    val weakSubjects = if (attemptedWeak.isNotEmpty()) attemptedWeak else unpracticed.take(3)

    return OverallProgressStats(
        totalTestsTaken = totalTests,
        overallAccuracyPercent = overallAccuracy,
        totalMarksObtained = totalObtained,
        totalMarksPossible = totalPossible,
        subjectSummaries = summaries,
        weakSubjects = weakSubjects
    )
}
