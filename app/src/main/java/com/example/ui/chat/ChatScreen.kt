package com.example.ui.chat

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.ai.OnlineAiConfigState
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DailyPlanTaskEntity
import com.example.data.local.SpacedRevisionEntity
import com.example.data.master.MathUnicodeFormatter
import com.example.data.media.NotebookImageHelper
import com.example.model.DailyPlannerUiState
import com.example.model.GamificationUiState
import com.example.model.GgufModelStatus
import com.example.model.InferenceMode
import com.example.model.ScorePredictorSummary
import com.example.model.SpacedRevisionUiState
import com.example.model.WbbseSubject
import com.example.ui.branding.BrandedAiAssistantAvatar
import com.example.ui.branding.BrandedAppLogoAvatar
import com.example.ui.branding.LocalAppBranding
import com.example.ui.common.FeatureHelpButton
import com.example.ui.common.FeatureHelpGuides
import com.example.ui.common.PixelArtSubjectIcon
import com.example.ui.common.PixelArtToolIcon
import com.example.ui.common.PixelToolIcon
import com.example.ui.common.rememberAsyncCachedImageBitmap
import com.example.ui.theme.CoralRedVvi
import com.example.ui.theme.DarkSlateBorder
import com.example.ui.theme.DarkSlateContainerLow
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.WarmAmberQuiz
import com.example.ui.extras.DailyStudyPlannerCard
import com.example.ui.master.ScorePredictorCard
import com.example.ui.master.TodayRevisionCapsuleCard
import com.example.ui.master.TopperAnswerFormatToggleBlock
import com.example.ui.master.WbbseReferenceBadgeChip
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.OnlineCobaltContainer
import com.example.ui.theme.SageOffline
import com.example.ui.theme.SageOfflineContainer
import com.example.ui.theme.TerracottaAccent
import com.example.viewmodel.EduAiUiState
import com.example.viewmodel.PendingPhotoAttachment
import com.example.viewmodel.StreamingDraft

@Composable
fun ChatScreen(
    uiState: EduAiUiState,
    plannerState: DailyPlannerUiState,
    spacedRevisionState: SpacedRevisionUiState,
    gamificationState: GamificationUiState = GamificationUiState(),
    onlineAiConfig: OnlineAiConfigState = OnlineAiConfigState(),
    savedPdfCount: Int,
    onToggleMode: (Boolean) -> Unit,
    onSelectSubject: (WbbseSubject?) -> Unit,
    onSendQuestion: (String) -> Unit,
    onAttachPhotoUri: (Uri) -> Unit,
    onClearPendingPhoto: () -> Unit,
    onToggleSmartAnswer: () -> Unit,
    onToggleVisualMode: () -> Unit,
    onToggleTranslateMode: () -> Unit,
    onSelectTargetMarks: (Int?) -> Unit,
    onToggleSpeakMessage: (Long, String) -> Unit,
    onClearChat: () -> Unit,
    onOpenModelHub: () -> Unit,
    onOpenSmartLearning: (WbbseSubject?) -> Unit,
    onOpenPlannerSheet: () -> Unit,
    onSelectDailyHours: (Int) -> Unit,
    onToggleDailyTask: (DailyPlanTaskEntity) -> Unit,
    onLaunchDailyTask: (DailyPlanTaskEntity) -> Unit,
    onMarkRevisionDone: (SpacedRevisionEntity) -> Unit,
    onFocusWeakSubject: (WbbseSubject) -> Unit,
    onOpenBrahmastram: () -> Unit,
    onOpenPocketBook: () -> Unit,
    onOpenSavedPdfs: () -> Unit,
    onOpenFeynmanMode: () -> Unit = {},
    onOpenBoardExaminer: () -> Unit = {},
    onOpenShortMaster: () -> Unit = {},
    onGradePendingPhotoAsExaminer: (String) -> Unit = {},
    onExportPdf: (String, String, String, String) -> Unit,
    onShowToast: (String) -> Unit,
    voiceInjectedText: String? = null,
    onConsumeVoiceInjectedText: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var inputText by rememberSaveable { mutableStateOf("") }
    var isPopupChatOpen by rememberSaveable { mutableStateOf(false) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var zoomedDiagramPath by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(voiceInjectedText) {
        if (!voiceInjectedText.isNullOrBlank()) {
            inputText = if (inputText.isBlank()) voiceInjectedText else "$inputText $voiceInjectedText"
            isPopupChatOpen = true
            onConsumeVoiceInjectedText()
        }
    }

    LaunchedEffect(uiState.streamingDraft != null) {
        if (uiState.streamingDraft != null) {
            isPopupChatOpen = true
        }
    }

    val listState = rememberLazyListState()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val copiedToastMsg = stringResource(R.string.chat_copied_toast)
    val cameraDeniedMsg = stringResource(R.string.camera_permission_denied)

    val launchVoiceInput = rememberVoiceInputLauncher(
        onResultText = { spoken ->
            inputText = if (inputText.isBlank()) spoken else "$inputText $spoken"
        },
        onUnavailable = onShowToast
    )

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = tempCameraUri
        if (success && uri != null) {
            onAttachPhotoUri(uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = NotebookImageHelper.createTempCameraImageUri(context)
            tempCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            onShowToast(cameraDeniedMsg)
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAttachPhotoUri(uri)
        }
    }

    fun launchDirectCamera() {
        val hasCamera = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCamera) {
            val uri = NotebookImageHelper.createTempCameraImageUri(context)
            tempCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun launchDirectGallery() {
        galleryPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val totalItems = uiState.chatMessages.size + if (uiState.streamingDraft != null) 1 else 0
    LaunchedEffect(totalItems, uiState.streamingDraft?.text?.length) {
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 1. Header with EduAI branding + Daily Plan pill + Smart Reading + Compact Popup Chat Icon + Hybrid Toggle
        HybridChatHeader(
            uiState = uiState,
            onlineAiConfig = onlineAiConfig,
            streakDays = maxOf(plannerState.streak.currentStreak, gamificationState.streakDays),
            onToggleMode = onToggleMode,
            onOpenPopupChat = { isPopupChatOpen = true },
            onOpenModelHub = onOpenModelHub,
            onOpenSmartLearning = { onOpenSmartLearning(uiState.selectedChatSubject) },
            onOpenPlannerSheet = onOpenPlannerSheet
        )

        // 1b. Slim Single-Row Gamification Progress Strip ("পড়াশোনার চ্যালেঞ্জ")
        HomeGamificationStrip(state = gamificationState)

        // 1c. Clear Bengali Prompt Card if Online Mode is ON without a saved API Key
        if (uiState.inferenceMode == InferenceMode.ONLINE && !onlineAiConfig.hasActiveApiKey) {
            Surface(
                color = WarmAmberQuiz.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.50f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("missing_api_key_prompt_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Key,
                        contentDescription = null,
                        tint = WarmAmberQuiz,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "অনলাইন AI চালাতে API Key প্রয়োজন",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Gemini, ChatGPT বা Claude-এর নিজের API Key সেভ করলেই অনলাইন মোড ও খাতা চেকার চালু হবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onOpenModelHub,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarmAmberQuiz,
                            contentColor = Color(0xFF0F172A)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_settings_for_api_key_btn")
                    ) {
                        Text(
                            text = "API Key দিন",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 2. 7-Subject WBBSE Filter Strip
        SubjectFilterRow(
            selectedSubject = uiState.selectedChatSubject,
            onSelectSubject = onSelectSubject
        )

        if (uiState.exactTextbookMode) {
            Surface(
                color = Color(0xFFD97706).copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "📖 শুধুমাত্র পাঠ্যবইয়ের সংজ্ঞা মোড চালু (WBBSE হুবহু সংজ্ঞা + মানক একক)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF92400E),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            thickness = 1.dp
        )

        // 3. Clean, Uncluttered Home Dashboard (No inline bottom chat composer)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            ChatWelcomeState(
                selectedSubject = uiState.selectedChatSubject,
                inferenceMode = uiState.inferenceMode,
                plannerState = plannerState,
                scorePredictor = uiState.scorePredictor,
                spacedRevisionState = spacedRevisionState,
                savedPdfCount = savedPdfCount,
                onSelectDailyHours = onSelectDailyHours,
                onToggleDailyTask = onToggleDailyTask,
                onLaunchDailyTask = onLaunchDailyTask,
                onMarkRevisionDone = onMarkRevisionDone,
                onFocusWeakSubject = onFocusWeakSubject,
                onOpenBrahmastram = onOpenBrahmastram,
                onOpenPocketBook = onOpenPocketBook,
                onOpenSavedPdfs = onOpenSavedPdfs,
                onOpenFeynmanMode = onOpenFeynmanMode,
                onOpenBoardExaminer = onOpenBoardExaminer,
                onOpenShortMaster = onOpenShortMaster,
                onQuickPromptClick = { prompt ->
                    isPopupChatOpen = true
                    onSendQuestion(prompt)
                },
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            )
        }
    }

    // 4. Compact Popup Study Chat Sheet (Triggered by 💬 icon, voice, or starter prompts)
    BackHandler(enabled = isPopupChatOpen) {
        isPopupChatOpen = false
    }
    AnimatedVisibility(
        visible = isPopupChatOpen,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 3 }),
        modifier = Modifier.fillMaxSize()
    ) {
        PopupStudyChatSheet(
            uiState = uiState,
            onlineAiConfig = onlineAiConfig,
            inputText = inputText,
            onInputTextChange = { inputText = it },
            listState = listState,
            onToggleSpeakMessage = onToggleSpeakMessage,
            onCopyMessage = { content ->
                clipboard.setText(AnnotatedString(content))
                onShowToast(copiedToastMsg)
            },
            onExportPdf = onExportPdf,
            onZoomDiagram = { path -> zoomedDiagramPath = path },
            onToggleSmartAnswer = onToggleSmartAnswer,
            onToggleVisualMode = onToggleVisualMode,
            onToggleTranslateMode = onToggleTranslateMode,
            onSelectTargetMarks = onSelectTargetMarks,
            onCameraClick = ::launchDirectCamera,
            onGalleryClick = ::launchDirectGallery,
            onVoiceInputClick = launchVoiceInput,
            onClearPhoto = onClearPendingPhoto,
            onOpenFeynmanMode = {
                isPopupChatOpen = false
                onOpenFeynmanMode()
            },
            onOpenBoardExaminer = {
                isPopupChatOpen = false
                onOpenBoardExaminer()
            },
            onGradePendingPhotoAsExaminer = {
                val hint = inputText
                inputText = ""
                isPopupChatOpen = false
                onGradePendingPhotoAsExaminer(hint)
            },
            onSendQuestion = { q ->
                onSendQuestion(q)
            },
            onClearChat = onClearChat,
            onOpenSettings = {
                isPopupChatOpen = false
                onOpenModelHub()
            },
            onDismiss = { isPopupChatOpen = false }
        )
    }
    }

    zoomedDiagramPath?.let { path ->
        FullScreenDiagramDialog(
            imagePath = path,
            onDismiss = { zoomedDiagramPath = null }
        )
    }

    if (showPhotoSourceDialog) {
        NotebookPhotoSourceDialog(
            isOnlineMode = uiState.inferenceMode == InferenceMode.ONLINE,
            onDismiss = { showPhotoSourceDialog = false },
            onTakePhoto = {
                showPhotoSourceDialog = false
                val hasCamera = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (hasCamera) {
                    val uri = NotebookImageHelper.createTempCameraImageUri(context)
                    tempCameraUri = uri
                    takePictureLauncher.launch(uri)
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onPickGallery = {
                showPhotoSourceDialog = false
                galleryPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
        )
    }
}

@Composable
private fun NotebookPhotoSourceDialog(
    isOnlineMode: Boolean,
    onDismiss: () -> Unit,
    onTakePhoto: () -> Unit,
    onPickGallery: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.photo_picker_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isOnlineMode) {
                        "খাতার হাতের লেখার পরিষ্কার ছবি তুলে বা গ্যালারি থেকে বেছে পাঠাও—Gemini AI বানান, তথ্য ও মাধ্যমিক মান অনুযায়ী মূল্যায়ন করবে।"
                    } else {
                        "দ্রষ্টব্য: খাতার ছবি মূল্যায়ন করতে উপরের হাইব্রিড সুইচ দিয়ে অনলাইন মোড (Online) চালু রেখো।"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FilledTonalButton(
                    onClick = onTakePhoto,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("chat_camera_option_button")
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.photo_take_camera))
                }

                OutlinedButton(
                    onClick = onPickGallery,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("chat_gallery_option_button")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.photo_choose_gallery))
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
private fun HybridChatHeader(
    uiState: EduAiUiState,
    onlineAiConfig: OnlineAiConfigState,
    streakDays: Int,
    onToggleMode: (Boolean) -> Unit,
    onOpenPopupChat: () -> Unit,
    onOpenModelHub: () -> Unit,
    onOpenSmartLearning: () -> Unit,
    onOpenPlannerSheet: () -> Unit
) {
    val isOnlineMode = uiState.inferenceMode == InferenceMode.ONLINE
    val pillColor by animateColorAsState(
        targetValue = if (isOnlineMode) OnlineCobaltContainer else SageOfflineContainer,
        animationSpec = spring(),
        label = "hybrid_pill_bg"
    )
    val accentColor by animateColorAsState(
        targetValue = if (isOnlineMode) OnlineCobalt else SageOffline,
        animationSpec = spring(),
        label = "hybrid_pill_fg"
    )

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val branding = LocalAppBranding.current
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    BrandedAppLogoAvatar(
                        size = 40.dp,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = branding.effectiveTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("home_app_title")
                        )
                        Text(
                            text = if (branding.isRebrandedOrDisguised) {
                                "স্মার্ট অফলাইন স্টাডি ওয়ার্কস্পেস"
                            } else {
                                stringResource(R.string.app_subtitle)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        onClick = onOpenPlannerSheet,
                        shape = RoundedCornerShape(999.dp),
                        color = TerracottaAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, TerracottaAccent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_daily_plan_pill_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Open Daily Plan",
                                tint = TerracottaAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${streakDays} • রুটিন",
                                style = MaterialTheme.typography.labelMedium,
                                color = TerracottaAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenSmartLearning,
                        shape = RoundedCornerShape(999.dp),
                        color = OnlineCobalt.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, OnlineCobalt.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_smart_learning_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Open Smart Learning",
                                tint = OnlineCobalt,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.smart_learning_short),
                                style = MaterialTheme.typography.labelMedium,
                                color = OnlineCobalt,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Sleek Compact Popup Study Chat Icon Button (💬)
                    val msgCount = uiState.chatMessages.size
                    Surface(
                        onClick = onOpenPopupChat,
                        shape = CircleShape,
                        color = RoyalBlueStudy,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .size(44.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("home_popup_chat_icon_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ChatBubble,
                                contentDescription = "পপ-আপ স্টাডি চ্যাট খোলো",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            if (msgCount > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = EmeraldGreenProgress,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 4.dp, end = 4.dp)
                                        .size(10.dp)
                                ) {}
                            }
                        }
                    }
                }
            }

            // Hybrid Offline / Online Toggle Bar
            Surface(
                color = pillColor,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenModelHub)
                            .padding(vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (isOnlineMode) Icons.Rounded.Cloud else Icons.Rounded.OfflineBolt,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isOnlineMode) {
                                        "অনলাইন মোড (Online)"
                                    } else {
                                        "অফলাইন মোড (Offline)"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accentColor
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(accentColor)
                                )
                            }
                            val statusSubtext = if (isOnlineMode) {
                                if (!onlineAiConfig.hasActiveApiKey) {
                                    "API Key সেট করা নেই • সেটিংস খুলতে ট্যাপ করো"
                                } else if (uiState.isDeviceOnline) {
                                    "${onlineAiConfig.activeProviderBadge} • WBBSE স্টাডি মোড"
                                } else {
                                    "নেটওয়ার্ক বিচ্ছিন্ন • অফলাইন মোডে সুইচ করো"
                                }
                            } else {
                                val gguf = uiState.ggufState
                                if (gguf.status == GgufModelStatus.READY_LOADED && gguf.activeMetadata != null) {
                                    "GGUF লোড: ${gguf.activeMetadata.fileName}"
                                } else {
                                    "WBBSE মাস্টার ডেটা • GGUF সেটআপ করতে ট্যাপ করো"
                                }
                            }
                            Text(
                                text = statusSubtext,
                                style = MaterialTheme.typography.bodySmall,
                                color = accentColor.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isOnlineMode) stringResource(R.string.mode_online) else stringResource(R.string.mode_offline),
                            style = MaterialTheme.typography.labelMedium,
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = isOnlineMode,
                            onCheckedChange = onToggleMode,
                            modifier = Modifier.testTag("hybrid_mode_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = OnlineCobalt,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = SageOffline,
                                uncheckedBorderColor = Color.Transparent
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectFilterRow(
    selectedSubject: WbbseSubject?,
    onSelectSubject: (WbbseSubject?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .testTag("subject_filter_row")
    ) {
        item(key = "all") {
            FilterChip(
                selected = selectedSubject == null,
                onClick = { onSelectSubject(null) },
                label = { Text(stringResource(R.string.subject_all)) },
                leadingIcon = {
                    PixelArtToolIcon(
                        tool = PixelToolIcon.SMART_LEARNING,
                        contentDescription = null,
                        size = 18.dp
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RoyalBlueStudy,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("subject_chip_all")
            )
        }

        items(WbbseSubject.entries, key = { it.id }) { subject ->
            val isSelected = selectedSubject == subject
            FilterChip(
                selected = isSelected,
                onClick = { onSelectSubject(if (isSelected) null else subject) },
                label = { Text(subject.bengaliName) },
                leadingIcon = {
                    PixelArtSubjectIcon(
                        subject = subject,
                        contentDescription = null,
                        size = 18.dp
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = subject.accentColor,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                ),
                modifier = Modifier.testTag("subject_chip_${subject.id}")
            )
        }
    }
}

@Composable
private fun ChatWelcomeState(
    selectedSubject: WbbseSubject?,
    inferenceMode: InferenceMode,
    plannerState: DailyPlannerUiState,
    scorePredictor: ScorePredictorSummary,
    spacedRevisionState: SpacedRevisionUiState,
    savedPdfCount: Int,
    onSelectDailyHours: (Int) -> Unit,
    onToggleDailyTask: (DailyPlanTaskEntity) -> Unit,
    onLaunchDailyTask: (DailyPlanTaskEntity) -> Unit,
    onMarkRevisionDone: (SpacedRevisionEntity) -> Unit,
    onFocusWeakSubject: (WbbseSubject) -> Unit,
    onOpenBrahmastram: () -> Unit,
    onOpenPocketBook: () -> Unit,
    onOpenSavedPdfs: () -> Unit,
    onOpenFeynmanMode: () -> Unit = {},
    onOpenBoardExaminer: () -> Unit = {},
    onOpenShortMaster: () -> Unit = {},
    onQuickPromptClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val starterPrompts = if (selectedSubject != null) {
        listOf(
            selectedSubject.sampleQuestion,
            "${selectedSubject.bengaliName} বিষয়ের গুরুত্বপূর্ণ সূত্র ও পরীক্ষার টিপস বলো",
            "${selectedSubject.englishName} key chapters summary for WBBSE Class 10"
        )
    } else {
        listOf(
            WbbseSubject.PHYSICAL_SCIENCE.sampleQuestion,
            WbbseSubject.MATHEMATICS.sampleQuestion,
            WbbseSubject.BENGALI.sampleQuestion,
            WbbseSubject.LIFE_SCIENCE.sampleQuestion,
            WbbseSubject.HISTORY.sampleQuestion,
            WbbseSubject.GEOGRAPHY.sampleQuestion,
            WbbseSubject.ENGLISH.sampleQuestion
        )
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(155.dp)
                    ) {
                        val welcomeBranding = LocalAppBranding.current
                        Image(
                            painter = painterResource(id = R.drawable.img_study_banner_1795374668926),
                            contentDescription = "${welcomeBranding.effectiveTitle} Study Desk",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0xCC1B365D)
                                        )
                                    )
                                )
                        )
                        if (welcomeBranding.isRebrandedOrDisguised) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xAA0F172A),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    BrandedAppLogoAvatar(
                                        size = 26.dp,
                                        shape = RoundedCornerShape(7.dp)
                                    )
                                    Text(
                                        text = welcomeBranding.effectiveTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Surface(
                                color = if (inferenceMode == InferenceMode.OFFLINE) SageOffline else OnlineCobalt,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = if (inferenceMode == InferenceMode.OFFLINE) {
                                        "OFFLINE • 7 SUBJECTS READY"
                                    } else {
                                        "ONLINE LIVE • GEMINI 3.8 FLASH"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (welcomeBranding.hasCustomTitle) {
                                    welcomeBranding.effectiveTitle
                                } else {
                                    stringResource(R.string.chat_welcome_title)
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.chat_welcome_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // Prominent Home Entry: "শর্ট মাস্টার (Short Master)" 7,000+ MCQ & SAQ Bank Card
        item(key = "home_short_master_card") {
            Surface(
                onClick = onOpenShortMaster,
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1E293B),
                border = BorderStroke(1.5.dp, WarmAmberQuiz.copy(alpha = 0.75f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("home_short_master_btn")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    RoyalBlueStudy.copy(alpha = 0.24f),
                                    Color(0xFF1E293B),
                                    WarmAmberQuiz.copy(alpha = 0.22f)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF0F172A),
                            border = BorderStroke(1.2.dp, WarmAmberQuiz.copy(alpha = 0.70f)),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                PixelArtToolIcon(
                                    tool = PixelToolIcon.SHORT_MASTER_TARGET,
                                    contentDescription = "Short Master Target Trophy",
                                    size = 34.dp
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "শর্ট মাস্টার",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFF8FAFC),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = WarmAmberQuiz.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "৭,০০০+ ব্যাংক",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = WarmAmberQuiz,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                FeatureHelpButton(
                                    guide = FeatureHelpGuides.SHORT_MASTER,
                                    accentColor = WarmAmberQuiz
                                )
                            }
                            Text(
                                text = "৭টি বিষয়ে ১,০০০+ MCQ ও SAQ • ৩০–১০০টি প্রশ্নের অফলাইন টেস্ট",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RoyalBlueStudy
                        ) {
                            Text(
                                text = "শুরু করো",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Daily Study Planner & Streak Tracker Card on Home Dashboard
        item(key = "home_daily_study_planner_card") {
            DailyStudyPlannerCard(
                state = plannerState,
                inferenceMode = inferenceMode,
                onSelectHoursAndGenerate = onSelectDailyHours,
                onToggleTask = onToggleDailyTask,
                onLaunchTaskAction = onLaunchDailyTask
            )
        }

        // Compact Quick-Launch Row: Brahmastram, Pocket Book & Saved PDF Library
        item(key = "home_master_quick_launch_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onOpenBrahmastram,
                    shape = RoundedCornerShape(14.dp),
                    color = CoralRedVvi.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, CoralRedVvi.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_brahmastram_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PixelArtToolIcon(
                            tool = PixelToolIcon.BRAHMASTRAM_VVI,
                            contentDescription = "Brahmastram",
                            size = 24.dp
                        )
                        Text(
                            text = "ব্রহ্মাস্ত্রম",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CoralRedVvi,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    onClick = onOpenPocketBook,
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalBlueStudy.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_pocket_book_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PixelArtToolIcon(
                            tool = PixelToolIcon.POCKET_BOOK,
                            contentDescription = "Pocket Book",
                            size = 24.dp
                        )
                        Text(
                            text = "পকেট বুক",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlueStudy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    onClick = onOpenSavedPdfs,
                    shape = RoundedCornerShape(14.dp),
                    color = WarmAmberQuiz.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_saved_pdfs_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PixelArtToolIcon(
                            tool = PixelToolIcon.PDF_DOCUMENT,
                            contentDescription = "Saved PDFs",
                            size = 24.dp
                        )
                        Text(
                            text = "আমার PDF ($savedPdfCount)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = WarmAmberQuiz,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Topper-Building AI Coach Row: Feynman Mode ("AI-কে পড়া বোঝাও") & Board Examiner ("লিখিত খাতা চেকার")
        item(key = "home_topper_ai_coach_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onOpenFeynmanMode,
                    shape = RoundedCornerShape(16.dp),
                    color = RoyalBlueStudy.copy(alpha = 0.16f),
                    border = BorderStroke(1.2.dp, RoyalBlueStudy.copy(alpha = 0.60f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_feynman_mode_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelArtToolIcon(
                            tool = PixelToolIcon.FEYNMAN_TEACH,
                            contentDescription = "Feynman Mode",
                            size = 26.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI-কে পড়া বোঝাও",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF8FAFC),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "০–১০০% স্বচ্ছতা যাচাই",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalBlueStudy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    onClick = onOpenBoardExaminer,
                    shape = RoundedCornerShape(16.dp),
                    color = WarmAmberQuiz.copy(alpha = 0.16f),
                    border = BorderStroke(1.2.dp, WarmAmberQuiz.copy(alpha = 0.60f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_board_examiner_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelArtToolIcon(
                            tool = PixelToolIcon.BOARD_EXAMINER,
                            contentDescription = "Board Examiner Mode",
                            size = 26.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "লিখিত খাতা চেকার",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF8FAFC),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "WBBSE রুব্রিক মার্কিং",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmAmberQuiz,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Feature #7: Compact Score Predictor (/700) Card on Home
        item(key = "home_score_predictor_card") {
            ScorePredictorCard(
                summary = scorePredictor,
                onFocusSubject = onFocusWeakSubject,
                compact = true
            )
        }

        // Feature #9: Today's Spaced Repetition Capsule (3/7/21-day)
        item(key = "home_spaced_revision_card") {
            TodayRevisionCapsuleCard(
                state = spacedRevisionState,
                onMarkReviewed = onMarkRevisionDone
            )
        }

        item {
            Text(
                text = if (selectedSubject != null) {
                    "${selectedSubject.bengaliName} — প্রস্তাবিত প্রশ্ন"
                } else {
                    stringResource(R.string.chat_quick_prompts)
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }

        items(starterPrompts, key = { it }) { prompt ->
            Surface(
                onClick = { onQuickPromptClick(prompt) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = selectedSubject?.accentColor ?: MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessageEntity,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onCopyClick: () -> Unit,
    onExportPdf: () -> Unit,
    onZoomDiagram: (String) -> Unit
) {
    val isUser = message.role == "user"
    val subject = WbbseSubject.fromId(message.subjectId)
    val isOnlineMsg = message.mode == InferenceMode.ONLINE.storageValue
    val attachedBitmap = rememberAsyncCachedImageBitmap(
        path = if (isUser) message.imagePath else null,
        maxSizePx = 480
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 20.dp
            ),
            color = if (isUser) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            tonalElevation = if (isUser) 0.dp else 1.dp,
            modifier = Modifier.widthIn(max = 335.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!isUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            BrandedAiAssistantAvatar(
                                size = 22.dp,
                                defaultIcon = if (isOnlineMsg) Icons.Rounded.Cloud else Icons.Rounded.Memory,
                                defaultTint = if (isOnlineMsg) OnlineCobalt else SageOffline
                            )
                            Text(
                                text = message.sourceLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isOnlineMsg) OnlineCobalt else SageOffline,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Offline Native Text-to-Speech (Play / Stop) Button
                            IconButton(
                                onClick = onToggleSpeak,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .testTag("tts_button_${message.id}")
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = if (isSpeaking) {
                                        stringResource(R.string.tts_stop_cd)
                                    } else {
                                        stringResource(R.string.tts_play_cd)
                                    },
                                    tint = if (isSpeaking) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            IconButton(
                                onClick = onCopyClick,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = stringResource(R.string.chat_copy_cd),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            IconButton(
                                onClick = onExportPdf,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                                    .testTag("chat_pdf_export_${message.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = "Save as PDF",
                                    tint = Color(0xFFC62828),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                } else if (subject != null) {
                    Text(
                        text = subject.bengaliName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }

                if (isUser && attachedBitmap != null) {
                    Image(
                        bitmap = attachedBitmap,
                        contentDescription = "Uploaded handwritten notebook photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else if (!isUser && !message.imagePath.isNullOrBlank()) {
                    GeneratedDiagramCard(
                        imagePath = message.imagePath,
                        onZoomClick = { onZoomDiagram(message.imagePath) }
                    )
                }

                if (!isUser) {
                    val formattedContent = remember(message.content) {
                        MathUnicodeFormatter.format(message.content)
                    }
                    WbbseReferenceBadgeChip(
                        answerText = formattedContent,
                        subject = subject
                    )
                    Text(
                        text = formattedContent,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TopperAnswerFormatToggleBlock(
                        rawAnswer = formattedContent,
                        subject = subject
                    )
                } else {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                if (!isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isSpeaking) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "🔊 পড়ে শোনানো হচ্ছে…",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (subject != null) {
                            Surface(
                                color = subject.accentColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${subject.bengaliName} • ${subject.shortCode}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = subject.accentColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (message.latencyMs > 0L) {
                            Text(
                                text = "${message.latencyMs}ms",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamingBubbleItem(draft: StreamingDraft) {
    val isOnline = draft.mode == InferenceMode.ONLINE
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 6.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, (if (isOnline) OnlineCobalt else SageOffline).copy(alpha = 0.4f)),
            modifier = Modifier.widthIn(max = 335.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isOnline) Icons.Rounded.Cloud else Icons.Rounded.Memory,
                        contentDescription = null,
                        tint = if (isOnline) OnlineCobalt else SageOffline,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = draft.sourceLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isOnline) OnlineCobalt else SageOffline
                    )
                }
                Text(
                    text = if (draft.text.isBlank()) {
                        stringResource(R.string.chat_thinking)
                    } else {
                        MathUnicodeFormatter.format(draft.text)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (draft.isGeneratingDiagram) {
                    DiagramGeneratingBanner()
                }
            }
        }
    }
}

@Composable
private fun ChatComposerBar(
    value: String,
    onValueChange: (String) -> Unit,
    selectedSubject: WbbseSubject?,
    pendingPhoto: PendingPhotoAttachment?,
    smartToThePoint: Boolean,
    visualMode: Boolean,
    translateMode: Boolean,
    targetMarks: Int?,
    isGenerating: Boolean,
    onToggleSmartAnswer: () -> Unit,
    onToggleVisualMode: () -> Unit,
    onToggleTranslateMode: () -> Unit,
    onSelectMarks: (Int?) -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onVoiceInputClick: () -> Unit,
    onClearPhoto: () -> Unit,
    onOpenFeynmanMode: () -> Unit = {},
    onOpenBoardExaminer: () -> Unit = {},
    onGradePendingPhotoAsExaminer: () -> Unit = {},
    onSend: () -> Unit
) {
    val canSend = (value.isNotBlank() || pendingPhoto != null) && !isGenerating

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Smart To-The-Point Answer + Marks + Translate Strip right above input
            SmartAnswerAndToolsStrip(
                smartToThePoint = smartToThePoint,
                translateMode = translateMode,
                targetMarks = targetMarks,
                onToggleSmartAnswer = onToggleSmartAnswer,
                onToggleTranslate = onToggleTranslateMode,
                onSelectMarks = onSelectMarks,
                testTagPrefix = "main_chat"
            )

            // Compact 1-tap Feynman & Board Examiner Coach Pills inside active chat
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = onOpenFeynmanMode,
                    shape = RoundedCornerShape(10.dp),
                    color = RoyalBlueStudy.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.50f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_composer_feynman_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        PixelArtToolIcon(tool = PixelToolIcon.FEYNMAN_TEACH, contentDescription = null, size = 16.dp)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "AI-কে পড়া বোঝাও",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF8FAFC),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    onClick = onOpenBoardExaminer,
                    shape = RoundedCornerShape(10.dp),
                    color = WarmAmberQuiz.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.50f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_composer_examiner_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        PixelArtToolIcon(tool = PixelToolIcon.BOARD_EXAMINER, contentDescription = null, size = 16.dp)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "লিখিত খাতা চেকার",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = WarmAmberQuiz,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Pending Handwritten Notebook Photo Preview Chip
            if (pendingPhoto != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            bitmap = pendingPhoto.previewBitmap.asImageBitmap(),
                            contentDescription = "Selected notebook photo preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "খাতার ছবি যুক্ত হয়েছে",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "চ্যাটে পাঠাও অথবা WBBSE রুব্রিকে চেক করো",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            onClick = onGradePendingPhotoAsExaminer,
                            shape = RoundedCornerShape(10.dp),
                            color = WarmAmberQuiz,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("chat_pending_photo_examiner_btn")
                        ) {
                            Text(
                                text = "খাতা চেক",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(
                            onClick = onClearPhoto,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove attached photo",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Quick Action Icon Bar: Direct Camera + Direct Gallery + Mic + AI Visual Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Direct Camera Capture Button
                Surface(
                    onClick = onCameraClick,
                    enabled = !isGenerating,
                    shape = CircleShape,
                    color = if (pendingPhoto != null) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chat_camera_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = stringResource(R.string.photo_take_camera),
                            tint = if (pendingPhoto != null) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Direct Gallery Upload Button
                Surface(
                    onClick = onGalleryClick,
                    enabled = !isGenerating,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chat_gallery_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = stringResource(R.string.photo_choose_gallery),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Mic / Voice Input Button
                Surface(
                    onClick = onVoiceInputClick,
                    enabled = !isGenerating,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chat_voice_input_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = stringResource(R.string.voice_input_cd),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Dedicated "AI Visual / ছবি দিয়ে বুঝিয়ে দাও" Toggle Button right next to Camera & Mic
                Surface(
                    onClick = onToggleVisualMode,
                    enabled = !isGenerating,
                    shape = RoundedCornerShape(24.dp),
                    color = if (visualMode) OnlineCobalt else MaterialTheme.colorScheme.surfaceVariant,
                    border = if (visualMode) null else BorderStroke(1.dp, OnlineCobalt.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("chat_ai_visual_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoGraph,
                            contentDescription = stringResource(R.string.ai_visual_cd),
                            tint = if (visualMode) Color.White else OnlineCobalt,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.ai_visual_toggle),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (visualMode) Color.White else OnlineCobalt,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = {
                        Text(
                            text = when {
                                pendingPhoto != null -> "খাতার ছবি নিয়ে কিছু বলো (ঐচ্ছিক)…"
                                visualMode -> "ডায়াগ্রাম দেখতে টপিক লেখো (যেমন: অ্যানাফেজ, বয়েলের সূত্র)…"
                                smartToThePoint -> "টু-দ্য-পয়েন্ট বোর্ড উত্তরের প্রশ্ন লেখো…"
                                selectedSubject != null -> "${selectedSubject.bengaliName} নিয়ে প্রশ্ন লেখো…"
                                else -> stringResource(R.string.chat_input_placeholder)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { if (canSend) onSend() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field")
                )

                Surface(
                    onClick = onSend,
                    enabled = canSend,
                    shape = CircleShape,
                    color = if (canSend) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chat_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = stringResource(R.string.chat_send_cd),
                            tint = if (canSend) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeGamificationStrip(
    state: GamificationUiState
) {
    Surface(
        color = DarkSlateContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_gamification_strip")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // 1. Daily Study Streak Flame
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = WarmAmberQuiz.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("home_gamification_streak")
            ) {
                Text(
                    text = "🔥 ${toBnGamificationDigits(state.streakDays)} দিন স্ট্রিক",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = WarmAmberQuiz,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // 2. Total XP & Rank Badge
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = RoyalBlueStudy.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.45f)),
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_gamification_xp_rank")
            ) {
                Text(
                    text = "⚡ ${state.totalXp} XP • ${state.rank.titleBn}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // 3. Overall Board Readiness Meter %
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = EmeraldGreenProgress.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("home_gamification_readiness")
            ) {
                Text(
                    text = "🎯 ${toBnGamificationDigits(state.boardReadinessPercent)}% রেডি",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = EmeraldGreenProgress,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun toBnGamificationDigits(value: Int): String {
    val raw = value.toString()
    val sb = StringBuilder(raw.length)
    for (c in raw) {
        sb.append(
            when (c) {
                '0' -> '০'
                '1' -> '১'
                '2' -> '২'
                '3' -> '৩'
                '4' -> '৪'
                '5' -> '৫'
                '6' -> '৬'
                '7' -> '৭'
                '8' -> '৮'
                '9' -> '৯'
                else -> c
            }
        )
    }
    return sb.toString()
}

@Composable
private fun PopupStudyChatSheet(
    uiState: EduAiUiState,
    onlineAiConfig: OnlineAiConfigState,
    inputText: String,
    onInputTextChange: (String) -> Unit,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onToggleSpeakMessage: (Long, String) -> Unit,
    onCopyMessage: (String) -> Unit,
    onExportPdf: (String, String, String, String) -> Unit,
    onZoomDiagram: (String) -> Unit,
    onToggleSmartAnswer: () -> Unit,
    onToggleVisualMode: () -> Unit,
    onToggleTranslateMode: () -> Unit,
    onSelectTargetMarks: (Int?) -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onVoiceInputClick: () -> Unit,
    onClearPhoto: () -> Unit,
    onOpenFeynmanMode: () -> Unit,
    onOpenBoardExaminer: () -> Unit,
    onGradePendingPhotoAsExaminer: () -> Unit,
    onSendQuestion: (String) -> Unit,
    onClearChat: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val isOnlineMode = uiState.inferenceMode == InferenceMode.ONLINE
    val activeEngineText = if (isOnlineMode) {
        if (onlineAiConfig.hasActiveApiKey) {
            "অনলাইন AI • ${onlineAiConfig.activeProviderBadge}"
        } else {
            "অনলাইন মোড • API Key সেট করো"
        }
    } else {
        val meta = uiState.ggufState.activeMetadata
        if (uiState.ggufState.status == GgufModelStatus.READY_LOADED && meta != null) {
            "অফলাইন GGUF • ${meta.fileName}"
        } else {
            "অফলাইন WBBSE স্টাডি ইঞ্জিন"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.58f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            tonalElevation = 6.dp,
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .fillMaxHeight(0.92f)
                .imePadding()
                .clickable(enabled = false, onClick = {})
                .testTag("popup_study_chat_sheet")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Sheet Top Handle + Header
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(42.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isOnlineMode) OnlineCobaltContainer else SageOfflineContainer,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isOnlineMode) Icons.Rounded.Cloud else Icons.Rounded.Memory,
                                        contentDescription = null,
                                        tint = if (isOnlineMode) OnlineCobalt else SageOffline,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable(onClick = onOpenSettings)
                            ) {
                                Text(
                                    text = "পপ-আপ স্টাডি চ্যাট (WBBSE Class 10)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = activeEngineText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isOnlineMode) OnlineCobalt else SageOffline,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (uiState.chatMessages.isNotEmpty()) {
                                IconButton(
                                    onClick = onClearChat,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("popup_clear_chat_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteSweep,
                                        contentDescription = stringResource(R.string.chat_clear_cd),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("popup_close_chat_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "পপ-আপ চ্যাট বন্ধ করো",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Strict WBBSE Study-Only Guardrail Pill
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldGreenProgress.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = EmeraldGreenProgress,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = buildString {
                                        append("শুধুমাত্র WBBSE ক্লাস ১০ পড়াশোনার উত্তর (স্টাডি গার্ডরেল সক্রিয়)")
                                        uiState.selectedChatSubject?.let {
                                            append(" • ")
                                            append(it.bengaliName)
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldGreenProgress,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Scrollable Chat Messages Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (uiState.chatMessages.isEmpty() && uiState.streamingDraft == null) {
                        val quickStarters = remember(uiState.selectedChatSubject) {
                            val subj = uiState.selectedChatSubject
                            if (subj != null) {
                                listOf(
                                    subj.sampleQuestion,
                                    "${subj.bengaliName}-এর সবচেয়ে গুরুত্বপূর্ণ ৩টি বোর্ড প্রশ্ন ও উত্তর বলো",
                                    "${subj.bengaliName}-এর অধ্যায়ভিত্তিক মূল সূত্রগুলো সংক্ষেপে দেখাও"
                                )
                            } else {
                                listOf(
                                    WbbseSubject.PHYSICAL_SCIENCE.sampleQuestion,
                                    WbbseSubject.MATHEMATICS.sampleQuestion,
                                    WbbseSubject.LIFE_SCIENCE.sampleQuestion
                                )
                            }
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "💬 তোমার পড়াশোনার প্রশ্ন জিজ্ঞেস করো",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "বাংলা বা ইংরেজিতে যেকোনো মাধ্যমিক অধ্যায়, সূত্র, অঙ্ক বা খাতার ছবি পাঠাও — অ্যাক্টিভ অফলাইন GGUF বা অনলাইন AI সাথে সাথে সহজ বাংলায় উত্তর দেবে।",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            items(quickStarters) { starter ->
                                Surface(
                                    onClick = { onSendQuestion(starter) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = RoyalBlueStudy,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = starter,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("chat_messages_list"),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = uiState.chatMessages,
                                key = { it.id }
                            ) { message ->
                                ChatBubbleItem(
                                    message = message,
                                    isSpeaking = uiState.ttsState.speakingMessageId == message.id,
                                    onToggleSpeak = {
                                        onToggleSpeakMessage(message.id, message.content)
                                    },
                                    onCopyClick = { onCopyMessage(message.content) },
                                    onExportPdf = {
                                        val subjName = WbbseSubject.fromId(message.subjectId)?.bengaliName ?: "EduAI"
                                        onExportPdf(
                                            "${subjName}_চ্যাট_উত্তর_${message.id}",
                                            "$subjName — AI টিউটর উত্তর",
                                            message.sourceLabel,
                                            message.content
                                        )
                                    },
                                    onZoomDiagram = onZoomDiagram
                                )
                            }

                            uiState.streamingDraft?.let { draft ->
                                item(key = "streaming_draft") {
                                    StreamingBubbleItem(draft = draft)
                                }
                            }
                        }
                    }
                }

                // Bottom Composer Bar inside the Popup Chat Sheet
                ChatComposerBar(
                    value = inputText,
                    onValueChange = onInputTextChange,
                    selectedSubject = uiState.selectedChatSubject,
                    pendingPhoto = uiState.pendingChatPhoto,
                    smartToThePoint = uiState.chatSmartToThePoint,
                    visualMode = uiState.chatVisualMode,
                    translateMode = uiState.chatTranslateMode,
                    targetMarks = uiState.chatTargetMarks,
                    isGenerating = uiState.isGenerating,
                    onToggleSmartAnswer = onToggleSmartAnswer,
                    onToggleVisualMode = onToggleVisualMode,
                    onToggleTranslateMode = onToggleTranslateMode,
                    onSelectMarks = onSelectTargetMarks,
                    onCameraClick = onCameraClick,
                    onGalleryClick = onGalleryClick,
                    onVoiceInputClick = onVoiceInputClick,
                    onClearPhoto = onClearPhoto,
                    onOpenFeynmanMode = onOpenFeynmanMode,
                    onOpenBoardExaminer = onOpenBoardExaminer,
                    onGradePendingPhotoAsExaminer = onGradePendingPhotoAsExaminer,
                    onSend = {
                        if (inputText.isNotBlank() || uiState.pendingChatPhoto != null) {
                            val toSend = inputText
                            onInputTextChange("")
                            onSendQuestion(toSend)
                        }
                    }
                )
            }
        }
    }
}


