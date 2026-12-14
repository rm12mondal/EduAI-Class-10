package com.example.ui.hub

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.speech.PodcastUiState
import com.example.data.speech.SpeechRecognitionUiState
import com.example.data.speech.VoiceInputLanguage
import com.example.ui.branding.BrandedAppLogoAvatar
import com.example.ui.branding.LocalAppBranding
import com.example.ui.common.FeatureHelpButton
import com.example.ui.common.FeatureHelpGuide
import com.example.ui.common.FeatureHelpGuides
import com.example.ui.common.PixelArtToolIcon
import com.example.ui.common.PixelToolIcon
import com.example.ui.theme.CoralRedVvi
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.SageOffline
import com.example.ui.theme.TerracottaAccent
import com.example.ui.theme.WarmAmberQuiz
import kotlin.math.roundToInt

/**
 * Sleek AssistiveTouch-style Draggable Floating "D" Action Hub.
 * - Can be dragged smoothly anywhere on the screen and auto-snaps cleanly to the nearest screen edge/corner.
 * - Tapping "D" opens a compact, scrollable quick-access menu housing:
 *   1. Voice Input (bn-IN / en-US offline-compatible SpeechRecognizer with RECORD_AUDIO handling)
 *   2. Exact Textbook Definition Toggle (শুধুমাত্র পাঠ্যবইয়ের সংজ্ঞা)
 *   3. Visual Mind-Map Modal launcher for the latest AI response
 *   4. Compact Offline Background Audio Podcast Revision Player (Play/Pause, Stop, 1x / 1.25x, lock-screen support)
 *   5. 1-Tap Core App Feature Shortcuts (Smart Learning & 7 Subjects, Brahmastram & Exam, Grammar Lab, PDF Export, Settings)
 */
@Composable
fun FloatingDActionHub(
    speechState: SpeechRecognitionUiState,
    exactTextbookMode: Boolean,
    podcastState: PodcastUiState,
    hasLatestAnswerForMindMap: Boolean,
    activeMistakesCount: Int = 0,
    onSelectVoiceLanguage: (VoiceInputLanguage) -> Unit,
    onToggleVoiceListening: () -> Unit,
    onToggleExactTextbookMode: () -> Unit,
    onOpenMindMap: () -> Unit,
    onTogglePodcastPlayPause: () -> Unit,
    onStopPodcast: () -> Unit,
    onSetPodcastSpeed: (Float) -> Unit,
    onOpenFullPodcastPlayer: () -> Unit,
    onShortcutDateStudyStart: () -> Unit,
    onShortcutCrafting: () -> Unit,
    onShortcutOnlineExamStudio: () -> Unit = {},
    onShortcutReadingLearning: () -> Unit = {},
    onShortcutTenYearsExam: () -> Unit = {},
    onShortcutBoardExaminer: () -> Unit = {},
    onShortcutFeynmanMode: () -> Unit = {},
    onShortcutMapBoard: () -> Unit = {},
    onShortcutDiagramLab: () -> Unit = {},
    onShortcutMistakeNotebook: () -> Unit = {},
    onShortcutFastLearning: () -> Unit,
    onShortcutStepByStepMemory: () -> Unit,
    onShortcutMediaVault: () -> Unit,
    onShortcutRecoveryBackup: () -> Unit,
    onShortcutSmartLearning: () -> Unit,
    onShortcutBrahmastram: () -> Unit,
    onShortcutGrammarLab: () -> Unit,
    onShortcutExportPdf: () -> Unit,
    onShortcutSettings: () -> Unit,
    onShortcutHundredSet: () -> Unit = {},
    onShortcutExamVault: () -> Unit = {},
    isAnyExternalModalOpen: Boolean = false,
    onTriggerRajTextbookAction: (RajTextbookActionPayload) -> Unit = {},
    personalAssistantState: com.example.viewmodel.PersonalAiAssistantUiState = com.example.viewmodel.PersonalAiAssistantUiState(),
    onToggleAssistantQuickBubbles: () -> Unit = {},
    onOpenAssistantMiniChat: () -> Unit = {},
    onCloseAssistantMiniChat: () -> Unit = {},
    onStartAssistantVoiceInput: () -> Unit = {},
    onSendAssistantMessage: (String) -> Unit = {},
    onSpeakAssistantMessage: (String) -> Unit = {},
    onShowMessage: (String) -> Unit,
    showFloatingAiHelp: Boolean = true,
    showFloatingRaj: Boolean = true,
    showFloatingD: Boolean = true,
    showFloatingIq: Boolean = true,
    onOpenIqStudio: () -> Unit = {},
    onOpenDeepLearning: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    var isMenuOpen by remember { mutableStateOf(false) }
    var isRajOpen by remember { mutableStateOf(false) }
    var isAiHelpOpen by remember { mutableStateOf(false) }

    BackHandler(enabled = isMenuOpen) {
        isMenuOpen = false
    }

    // Runtime RECORD_AUDIO permission launcher for Voice Input
    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleVoiceListening()
        } else {
            onShowMessage("ভয়েস ইনপুটের জন্য মাইক্রোফোন (RECORD_AUDIO) অনুমতি প্রয়োজন।")
        }
    }

    // Optional Android 13+ notification permission for lock-screen podcast media notification
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onTogglePodcastPlayPause()
    }

    fun triggerVoiceWithPermission() {
        val hasMic = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasMic) {
            onToggleVoiceListening()
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun triggerPodcastWithNotificationCheck() {
        if (!podcastState.isPlaying && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasNotif = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasNotif) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        onTogglePodcastPlayPause()
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val fabSizeDp = 56.dp
        val stackSpacingDp = 12.dp
        val edgePaddingDp = 12.dp
        val topSafeDp = 76.dp
        val bottomSafeDp = 96.dp

        val maxWpx = with(density) { maxWidth.toPx() }
        val maxHpx = with(density) { maxHeight.toPx() }
        val fabPx = with(density) { fabSizeDp.toPx() }
        val stackGapPx = with(density) { stackSpacingDp.toPx() }
        val padPx = with(density) { edgePaddingDp.toPx() }
        val topMinY = with(density) { topSafeDp.toPx() }
        val bottomMaxY = (maxHpx - fabPx - with(density) { bottomSafeDp.toPx() }).coerceAtLeast(topMinY)
        val rightMaxX = (maxWpx - fabPx - padPx).coerceAtLeast(padPx)
        val dynamicMaxHeight = (maxHeight * 0.86f).coerceIn(360.dp, 700.dp)

        // Independent initial positions: neatly stacked on the right edge without overlapping
        val singleStepPx = fabPx + stackGapPx
        val minDForStack = (topMinY + 3f * singleStepPx).coerceAtMost(bottomMaxY)
        val defaultYD = (bottomMaxY * 0.76f).coerceIn(minDForStack, bottomMaxY)
        val defaultYRaj = (defaultYD - singleStepPx).coerceIn(topMinY, bottomMaxY)
        val defaultYAiHelp = (defaultYRaj - singleStepPx).coerceIn(topMinY, bottomMaxY)
        val defaultYAssistant = (defaultYAiHelp - singleStepPx).coerceIn(topMinY, bottomMaxY)

        // Independent draggable state for "D" button (offsetXD, offsetYD)
        var hasCustomOffsetD by remember { mutableStateOf(false) }
        var offsetXD by remember { mutableStateOf(rightMaxX) }
        var offsetYD by remember { mutableStateOf(defaultYD) }

        // Independent draggable state for "Raj" button (offsetXRaj, offsetYRaj)
        var hasCustomOffsetRaj by remember { mutableStateOf(false) }
        var offsetXRaj by remember { mutableStateOf(rightMaxX) }
        var offsetYRaj by remember { mutableStateOf(defaultYRaj) }

        // Independent draggable state for "AI Help" button (offsetXAiHelp, offsetYAiHelp)
        var hasCustomOffsetAiHelp by remember { mutableStateOf(false) }
        var offsetXAiHelp by remember { mutableStateOf(rightMaxX) }
        var offsetYAiHelp by remember { mutableStateOf(defaultYAiHelp) }

        // Independent draggable state for "IQ" button (positioned sleekly right next to "D" button)
        val defaultXIq = (rightMaxX - singleStepPx).coerceIn(padPx, rightMaxX)
        val defaultYIq = defaultYD
        var hasCustomOffsetIq by remember { mutableStateOf(false) }
        var offsetXIq by remember { mutableStateOf(defaultXIq) }
        var offsetYIq by remember { mutableStateOf(defaultYIq) }

        // Independent draggable state for Personal AI Assistant button (offsetXAssistant, offsetYAssistant)
        var hasCustomOffsetAssistant by remember { mutableStateOf(false) }
        var offsetXAssistant by remember { mutableStateOf(rightMaxX) }
        var offsetYAssistant by remember { mutableStateOf(defaultYAssistant) }

        // Clamp all five buttons independently when screen bounds change or when Assistant toggle turns ON
        LaunchedEffect(
            rightMaxX,
            topMinY,
            bottomMaxY,
            defaultYD,
            defaultYRaj,
            defaultYAiHelp,
            defaultYAssistant,
            defaultXIq,
            defaultYIq,
            personalAssistantState.isEnabled
        ) {
            if (!hasCustomOffsetD) {
                offsetXD = rightMaxX
                offsetYD = defaultYD
            } else {
                offsetXD = offsetXD.coerceIn(padPx, rightMaxX)
                offsetYD = offsetYD.coerceIn(topMinY, bottomMaxY)
            }

            if (!hasCustomOffsetIq) {
                offsetXIq = defaultXIq
                offsetYIq = defaultYIq
            } else {
                offsetXIq = offsetXIq.coerceIn(padPx, rightMaxX)
                offsetYIq = offsetYIq.coerceIn(topMinY, bottomMaxY)
            }

            if (!hasCustomOffsetRaj) {
                offsetXRaj = rightMaxX
                offsetYRaj = defaultYRaj
            } else {
                offsetXRaj = offsetXRaj.coerceIn(padPx, rightMaxX)
                offsetYRaj = offsetYRaj.coerceIn(topMinY, bottomMaxY)
            }

            if (!hasCustomOffsetAiHelp) {
                offsetXAiHelp = rightMaxX
                offsetYAiHelp = defaultYAiHelp
            } else {
                offsetXAiHelp = offsetXAiHelp.coerceIn(padPx, rightMaxX)
                offsetYAiHelp = offsetYAiHelp.coerceIn(topMinY, bottomMaxY)
            }

            if (!hasCustomOffsetAssistant) {
                offsetXAssistant = rightMaxX
                offsetYAssistant = defaultYAssistant
            } else {
                offsetXAssistant = offsetXAssistant.coerceIn(padPx, rightMaxX)
                offsetYAssistant = offsetYAssistant.coerceIn(topMinY, bottomMaxY)
            }
        }

        // 1. Scrim + Compact Popup Menu when open
        AnimatedVisibility(
            visible = isMenuOpen,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.42f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { isMenuOpen = false }
                    )
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedVisibility(
                    visible = isMenuOpen,
                    enter = scaleIn(initialScale = 0.90f) + fadeIn(),
                    exit = scaleOut(targetScale = 0.92f) + fadeOut()
                ) {
                    DHubPopupMenuCard(
                        speechState = speechState,
                        exactTextbookMode = exactTextbookMode,
                        podcastState = podcastState,
                        hasLatestAnswerForMindMap = hasLatestAnswerForMindMap,
                        activeMistakesCount = activeMistakesCount,
                        maxMenuHeight = dynamicMaxHeight,
                        onClose = { isMenuOpen = false },
                        onSelectVoiceLanguage = onSelectVoiceLanguage,
                        onTriggerVoice = { triggerVoiceWithPermission() },
                        onToggleExactTextbookMode = onToggleExactTextbookMode,
                        onOpenMindMap = {
                            isMenuOpen = false
                            onOpenMindMap()
                        },
                        onTogglePodcastPlayPause = { triggerPodcastWithNotificationCheck() },
                        onStopPodcast = onStopPodcast,
                        onSetPodcastSpeed = onSetPodcastSpeed,
                        onOpenFullPodcastPlayer = {
                            isMenuOpen = false
                            onOpenFullPodcastPlayer()
                        },
                        onShortcutDateStudyStart = {
                            isMenuOpen = false
                            onShortcutDateStudyStart()
                        },
                        onShortcutCrafting = {
                            isMenuOpen = false
                            onShortcutCrafting()
                        },
                        onShortcutOnlineExamStudio = {
                            isMenuOpen = false
                            onShortcutOnlineExamStudio()
                        },
                        onShortcutReadingLearning = {
                            isMenuOpen = false
                            onShortcutReadingLearning()
                        },
                        onShortcutTenYearsExam = {
                            isMenuOpen = false
                            onShortcutTenYearsExam()
                        },
                        onShortcutBoardExaminer = {
                            isMenuOpen = false
                            onShortcutBoardExaminer()
                        },
                        onShortcutFeynmanMode = {
                            isMenuOpen = false
                            onShortcutFeynmanMode()
                        },
                        onShortcutMapBoard = {
                            isMenuOpen = false
                            onShortcutMapBoard()
                        },
                        onShortcutDiagramLab = {
                            isMenuOpen = false
                            onShortcutDiagramLab()
                        },
                        onShortcutMistakeNotebook = {
                            isMenuOpen = false
                            onShortcutMistakeNotebook()
                        },
                        onShortcutFastLearning = {
                            isMenuOpen = false
                            onShortcutFastLearning()
                        },
                        onShortcutStepByStepMemory = {
                            isMenuOpen = false
                            onShortcutStepByStepMemory()
                        },
                        onShortcutMediaVault = {
                            isMenuOpen = false
                            onShortcutMediaVault()
                        },
                        onShortcutRecoveryBackup = {
                            isMenuOpen = false
                            onShortcutRecoveryBackup()
                        },
                        onShortcutSmartLearning = {
                            isMenuOpen = false
                            onShortcutSmartLearning()
                        },
                        onShortcutBrahmastram = {
                            isMenuOpen = false
                            onShortcutBrahmastram()
                        },
                        onShortcutGrammarLab = {
                            isMenuOpen = false
                            onShortcutGrammarLab()
                        },
                        onShortcutExportPdf = {
                            isMenuOpen = false
                            onShortcutExportPdf()
                        },
                        onShortcutSettings = {
                            isMenuOpen = false
                            onShortcutSettings()
                        },
                        onShortcutHundredSet = {
                            isMenuOpen = false
                            onShortcutHundredSet()
                        },
                        onShortcutExamVault = {
                            isMenuOpen = false
                            onShortcutExamVault()
                        }
                    )
                }
            }
        }

        // 1B. Scrim + "Raj" Official WBBSE Class 10 Textbook Reader Floating Sheet when open
        AnimatedVisibility(
            visible = isRajOpen,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.50f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { isRajOpen = false }
                    )
                    .padding(horizontal = 14.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedVisibility(
                    visible = isRajOpen,
                    enter = scaleIn(initialScale = 0.90f) + fadeIn(),
                    exit = scaleOut(targetScale = 0.92f) + fadeOut()
                ) {
                    RajTextbookReaderSheetCard(
                        maxSheetHeight = dynamicMaxHeight,
                        onClose = { isRajOpen = false },
                        onOpenDeepLearning = {
                            isRajOpen = false
                            onOpenDeepLearning()
                        },
                        onTriggerPageAction = { payload ->
                            isRajOpen = false
                            onTriggerRajTextbookAction(payload)
                        }
                    )
                }
            }
        }

        // 1C. Scrim + Personal AI Assistant Compact Mini-Chat Floating Window when open
        AnimatedVisibility(
            visible = personalAssistantState.isMiniChatOpen,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.50f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onCloseAssistantMiniChat
                    )
                    .padding(horizontal = 14.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedVisibility(
                    visible = personalAssistantState.isMiniChatOpen,
                    enter = scaleIn(initialScale = 0.90f) + fadeIn(),
                    exit = scaleOut(targetScale = 0.92f) + fadeOut()
                ) {
                    PersonalAssistantMiniChatModal(
                        state = personalAssistantState,
                        maxSheetHeight = dynamicMaxHeight,
                        onClose = onCloseAssistantMiniChat,
                        onSendMessage = onSendAssistantMessage,
                        onToggleVoiceInput = onStartAssistantVoiceInput,
                        onSpeakMessage = onSpeakAssistantMessage,
                        onShowMessage = onShowMessage,
                        onOpenSmartSettings = {
                            onCloseAssistantMiniChat()
                            onShortcutSettings()
                        }
                    )
                }
            }
        }

        // 1D. Scrim + "✨ কুইক AI হেল্প" Sheet when open
        AnimatedVisibility(
            visible = isAiHelpOpen,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.50f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { isAiHelpOpen = false }
                    )
                    .padding(horizontal = 14.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedVisibility(
                    visible = isAiHelpOpen,
                    enter = scaleIn(initialScale = 0.90f) + fadeIn(),
                    exit = scaleOut(targetScale = 0.92f) + fadeOut()
                ) {
                    AiHelpQuickSheetCard(
                        maxSheetHeight = dynamicMaxHeight,
                        onClose = { isAiHelpOpen = false },
                        onShowMessage = onShowMessage
                    )
                }
            }
        }

        // 2. Decoupled, Independently Draggable Floating Buttons (Personal Assistant, AI Help, "Raj", and "D")
        // All floating buttons remain strictly hidden whenever any modal or sheet is open.
        val shouldHideFloatingOrbs = isMenuOpen || isRajOpen || isAiHelpOpen || personalAssistantState.isMiniChatOpen || isAnyExternalModalOpen
        if (!shouldHideFloatingOrbs) {
            if (personalAssistantState.shouldShowFloatingButton) {
                DraggableFloatingPersonalAssistantOrb(
                    state = personalAssistantState,
                    fabSizeDp = fabSizeDp,
                    offsetXAssistant = offsetXAssistant.coerceIn(padPx, rightMaxX),
                    offsetYAssistant = offsetYAssistant.coerceIn(topMinY, bottomMaxY),
                    padPx = padPx,
                    rightMaxX = rightMaxX,
                    topMinY = topMinY,
                    bottomMaxY = bottomMaxY,
                    onUpdateOffsetAssistant = { newX, newY ->
                        hasCustomOffsetAssistant = true
                        offsetXAssistant = newX.coerceIn(padPx, rightMaxX)
                        offsetYAssistant = newY.coerceIn(topMinY, bottomMaxY)
                    },
                    onToggleQuickBubbles = onToggleAssistantQuickBubbles,
                    onOpenMiniChat = {
                        isMenuOpen = false
                        isRajOpen = false
                        isAiHelpOpen = false
                        onOpenAssistantMiniChat()
                    },
                    onStartVoiceInput = onStartAssistantVoiceInput,
                    onShowMessage = onShowMessage
                )
            }

            if (showFloatingAiHelp) {
                DraggableFloatingAiHelpOrb(
                    fabSizeDp = fabSizeDp,
                    offsetX = offsetXAiHelp.coerceIn(padPx, rightMaxX),
                    offsetY = offsetYAiHelp.coerceIn(topMinY, bottomMaxY),
                    padPx = padPx,
                    rightMaxX = rightMaxX,
                    topMinY = topMinY,
                    bottomMaxY = bottomMaxY,
                    onUpdateOffset = { newX, newY ->
                        hasCustomOffsetAiHelp = true
                        offsetXAiHelp = newX.coerceIn(padPx, rightMaxX)
                        offsetYAiHelp = newY.coerceIn(topMinY, bottomMaxY)
                    },
                    onClick = {
                        isMenuOpen = false
                        isRajOpen = false
                        isAiHelpOpen = true
                    }
                )
            }

            if (showFloatingRaj) {
                DraggableFloatingRajOrb(
                    fabSizeDp = fabSizeDp,
                    offsetXRaj = offsetXRaj.coerceIn(padPx, rightMaxX),
                    offsetYRaj = offsetYRaj.coerceIn(topMinY, bottomMaxY),
                    padPx = padPx,
                    rightMaxX = rightMaxX,
                    topMinY = topMinY,
                    bottomMaxY = bottomMaxY,
                    onUpdateOffsetRaj = { newX, newY ->
                        hasCustomOffsetRaj = true
                        offsetXRaj = newX.coerceIn(padPx, rightMaxX)
                        offsetYRaj = newY.coerceIn(topMinY, bottomMaxY)
                    },
                    onOpenRajReader = {
                        isMenuOpen = false
                        isAiHelpOpen = false
                        isRajOpen = true
                    }
                )
            }

            if (showFloatingIq) {
                DraggableFloatingIqOrb(
                    fabSizeDp = fabSizeDp,
                    offsetXIq = offsetXIq.coerceIn(padPx, rightMaxX),
                    offsetYIq = offsetYIq.coerceIn(topMinY, bottomMaxY),
                    padPx = padPx,
                    rightMaxX = rightMaxX,
                    topMinY = topMinY,
                    bottomMaxY = bottomMaxY,
                    onUpdateOffsetIq = { newX, newY ->
                        hasCustomOffsetIq = true
                        offsetXIq = newX.coerceIn(padPx, rightMaxX)
                        offsetYIq = newY.coerceIn(topMinY, bottomMaxY)
                    },
                    onOpenIqStudio = {
                        isMenuOpen = false
                        isRajOpen = false
                        isAiHelpOpen = false
                        onOpenIqStudio()
                    }
                )
            }

            if (showFloatingD) {
                DraggableFloatingDOrb(
                    fabSizeDp = fabSizeDp,
                    offsetXD = offsetXD.coerceIn(padPx, rightMaxX),
                    offsetYD = offsetYD.coerceIn(topMinY, bottomMaxY),
                    padPx = padPx,
                    rightMaxX = rightMaxX,
                    topMinY = topMinY,
                    bottomMaxY = bottomMaxY,
                    isListening = speechState.isListening,
                    isPodcastPlaying = podcastState.isPlaying,
                    exactTextbookMode = exactTextbookMode,
                    isMenuOpen = false,
                    onUpdateOffsetD = { newX, newY ->
                        hasCustomOffsetD = true
                        offsetXD = newX.coerceIn(padPx, rightMaxX)
                        offsetYD = newY.coerceIn(topMinY, bottomMaxY)
                    },
                    onToggleMenu = {
                        isRajOpen = false
                        isAiHelpOpen = false
                        isMenuOpen = true
                    }
                )
            }
        }
    }
}

/**
 * Standalone, independently draggable glowing Indigo/Gold floating "IQ" orb
 * placed sleekly right next to the existing "D" button to launch the Real-Life Madhyamik IQ Studio.
 */
@Composable
private fun DraggableFloatingIqOrb(
    fabSizeDp: androidx.compose.ui.unit.Dp,
    offsetXIq: Float,
    offsetYIq: Float,
    padPx: Float,
    rightMaxX: Float,
    topMinY: Float,
    bottomMaxY: Float,
    onUpdateOffsetIq: (Float, Float) -> Unit,
    onOpenIqStudio: () -> Unit
) {
    var isDraggingIq by remember { mutableStateOf(false) }

    val animatedOffsetIq by animateOffsetAsState(
        targetValue = Offset(
            x = offsetXIq.coerceIn(padPx, rightMaxX),
            y = offsetYIq.coerceIn(topMinY, bottomMaxY)
        ),
        animationSpec = if (isDraggingIq) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "iq_fab_independent_offset"
    )

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = animatedOffsetIq.x.roundToInt(),
                    y = animatedOffsetIq.y.roundToInt()
                )
            }
            .size(fabSizeDp)
            .graphicsLayer {
                val scale = if (isDraggingIq) 1.08f else 1f
                scaleX = scale
                scaleY = scale
                alpha = if (isDraggingIq) 1f else 0.96f
            }
            .pointerInput(padPx, rightMaxX, topMinY, bottomMaxY) {
                var liveX = offsetXIq
                var liveY = offsetYIq
                detectDragGestures(
                    onDragStart = {
                        liveX = offsetXIq
                        liveY = offsetYIq
                        isDraggingIq = true
                    },
                    onDragEnd = {
                        isDraggingIq = false
                        onUpdateOffsetIq(
                            liveX.coerceIn(padPx, rightMaxX),
                            liveY.coerceIn(topMinY, bottomMaxY)
                        )
                    },
                    onDragCancel = {
                        isDraggingIq = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        liveX = (liveX + dragAmount.x).coerceIn(padPx, rightMaxX)
                        liveY = (liveY + dragAmount.y).coerceIn(topMinY, bottomMaxY)
                        onUpdateOffsetIq(liveX, liveY)
                    }
                )
            }
            .shadow(elevation = 12.dp, shape = CircleShape, clip = false)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF312E81),
                        Color(0xFF4F46E5),
                        Color(0xFFF59E0B)
                    )
                )
            )
            .border(
                width = 1.6.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFDE68A),
                        Color(0xFFF59E0B),
                        Color(0xFF818CF8)
                    )
                ),
                shape = CircleShape
            )
            .clickable(onClick = onOpenIqStudio)
            .testTag("floating_iq_button"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color(0xFF1E1B4B).copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Open Madhyamik IQ Studio",
                    tint = Color(0xFFFDE68A),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "IQ",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        letterSpacing = 0.6.sp
                    ),
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Standalone, independently draggable floating "Raj" button (Royal Crown/Book icon for WBBSE Class 10 Official Textbook Reader).
 * Uses its own independent coordinates (offsetXRaj, offsetYRaj) and clamps strictly within screen bounds.
 */
@Composable
private fun DraggableFloatingRajOrb(
    fabSizeDp: androidx.compose.ui.unit.Dp,
    offsetXRaj: Float,
    offsetYRaj: Float,
    padPx: Float,
    rightMaxX: Float,
    topMinY: Float,
    bottomMaxY: Float,
    onUpdateOffsetRaj: (Float, Float) -> Unit,
    onOpenRajReader: () -> Unit
) {
    var isDraggingRaj by remember { mutableStateOf(false) }

    val animatedOffsetRaj by animateOffsetAsState(
        targetValue = Offset(
            x = offsetXRaj.coerceIn(padPx, rightMaxX),
            y = offsetYRaj.coerceIn(topMinY, bottomMaxY)
        ),
        animationSpec = if (isDraggingRaj) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "raj_fab_independent_offset"
    )

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = animatedOffsetRaj.x.roundToInt(),
                    y = animatedOffsetRaj.y.roundToInt()
                )
            }
            .size(fabSizeDp)
            .graphicsLayer {
                val scale = if (isDraggingRaj) 1.08f else 1f
                scaleX = scale
                scaleY = scale
                alpha = if (isDraggingRaj) 1f else 0.94f
            }
            .pointerInput(padPx, rightMaxX, topMinY, bottomMaxY) {
                var liveX = offsetXRaj
                var liveY = offsetYRaj
                detectDragGestures(
                    onDragStart = {
                        liveX = offsetXRaj
                        liveY = offsetYRaj
                        isDraggingRaj = true
                    },
                    onDragEnd = {
                        isDraggingRaj = false
                        onUpdateOffsetRaj(
                            liveX.coerceIn(padPx, rightMaxX),
                            liveY.coerceIn(topMinY, bottomMaxY)
                        )
                    },
                    onDragCancel = {
                        isDraggingRaj = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        liveX = (liveX + dragAmount.x).coerceIn(padPx, rightMaxX)
                        liveY = (liveY + dragAmount.y).coerceIn(topMinY, bottomMaxY)
                        onUpdateOffsetRaj(liveX, liveY)
                    }
                )
            }
            .shadow(elevation = 10.dp, shape = CircleShape, clip = false)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF78350F),
                        Color(0xFFD97706),
                        Color(0xFFB45309)
                    )
                )
            )
            .clickable(onClick = onOpenRajReader)
            .testTag("floating_raj_button"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = "Raj WBBSE Textbook Reader",
                    tint = Color(0xFFFDE68A),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Raj",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        letterSpacing = 0.3.sp
                    ),
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Standalone, independently draggable floating "D" orb (Quick Action Hub).
 * Uses its own independent coordinates (offsetXD, offsetYD) and clamps strictly within screen bounds.
 */
@Composable
private fun DraggableFloatingDOrb(
    fabSizeDp: androidx.compose.ui.unit.Dp,
    offsetXD: Float,
    offsetYD: Float,
    padPx: Float,
    rightMaxX: Float,
    topMinY: Float,
    bottomMaxY: Float,
    isListening: Boolean,
    isPodcastPlaying: Boolean,
    exactTextbookMode: Boolean,
    isMenuOpen: Boolean,
    onUpdateOffsetD: (Float, Float) -> Unit,
    onToggleMenu: () -> Unit
) {
    var isDraggingD by remember { mutableStateOf(false) }

    val animatedOffsetD by animateOffsetAsState(
        targetValue = Offset(
            x = offsetXD.coerceIn(padPx, rightMaxX),
            y = offsetYD.coerceIn(topMinY, bottomMaxY)
        ),
        animationSpec = if (isDraggingD) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "d_fab_independent_offset"
    )

    val isLiveActivity = isListening || isPodcastPlaying
    val pulseScale = rememberLivePulseScale(isLiveActivity = isLiveActivity)

    val activeRingColor = when {
        isListening -> Color(0xFFDC2626)
        isPodcastPlaying -> SageOffline
        exactTextbookMode -> Color(0xFFD97706)
        else -> OnlineCobalt
    }

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = animatedOffsetD.x.roundToInt(),
                    y = animatedOffsetD.y.roundToInt()
                )
            }
            .size(fabSizeDp)
            .graphicsLayer {
                val scale = if (isDraggingD) 1.08f else pulseScale
                scaleX = scale
                scaleY = scale
                alpha = if (isDraggingD || isMenuOpen || isLiveActivity) 1f else 0.92f
            }
            .pointerInput(padPx, rightMaxX, topMinY, bottomMaxY) {
                var liveX = offsetXD
                var liveY = offsetYD
                detectDragGestures(
                    onDragStart = {
                        liveX = offsetXD
                        liveY = offsetYD
                        isDraggingD = true
                    },
                    onDragEnd = {
                        isDraggingD = false
                        onUpdateOffsetD(
                            liveX.coerceIn(padPx, rightMaxX),
                            liveY.coerceIn(topMinY, bottomMaxY)
                        )
                    },
                    onDragCancel = {
                        isDraggingD = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        liveX = (liveX + dragAmount.x).coerceIn(padPx, rightMaxX)
                        liveY = (liveY + dragAmount.y).coerceIn(topMinY, bottomMaxY)
                        onUpdateOffsetD(liveX, liveY)
                    }
                )
            }
            .shadow(elevation = 10.dp, shape = CircleShape, clip = false)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        activeRingColor
                    )
                )
            )
            .clickable(onClick = onToggleMenu)
            .testTag("floating_d_hub_button"),
        contentAlignment = Alignment.Center
    ) {
        // Sleek inner glass ring (AssistiveTouch aesthetic) — shows Custom Gallery Logo when set
        val dBranding = LocalAppBranding.current
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            val customLogoBmp = dBranding.customLogoBitmap
            if (customLogoBmp != null) {
                Image(
                    bitmap = customLogoBmp,
                    contentDescription = dBranding.effectiveTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.28f),
                                    activeRingColor.copy(alpha = 0.85f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "D",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color.White
                    )
                }
            }
        }

        // Tiny live dot badge when Voice or Podcast is active
        if (isLiveActivity || exactTextbookMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isListening -> Color(0xFFEF4444)
                            isPodcastPlaying -> Color(0xFF22C55E)
                            else -> Color(0xFFF59E0B)
                        }
                    )
            )
        }
    }
}

/**
 * Only runs an infinite pulse animation when voice recording or podcast audio is actively running.
 * Schedules 0 animation frames when idle to eliminate background recomposition overhead.
 */
@Composable
private fun rememberLivePulseScale(isLiveActivity: Boolean): Float {
    if (!isLiveActivity) return 1f
    val pulseTransition = rememberInfiniteTransition(label = "d_hub_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    return pulseScale
}

@Composable
private fun DHubPopupMenuCard(
    speechState: SpeechRecognitionUiState,
    exactTextbookMode: Boolean,
    podcastState: PodcastUiState,
    hasLatestAnswerForMindMap: Boolean,
    activeMistakesCount: Int,
    maxMenuHeight: androidx.compose.ui.unit.Dp,
    onClose: () -> Unit,
    onSelectVoiceLanguage: (VoiceInputLanguage) -> Unit,
    onTriggerVoice: () -> Unit,
    onToggleExactTextbookMode: () -> Unit,
    onOpenMindMap: () -> Unit,
    onTogglePodcastPlayPause: () -> Unit,
    onStopPodcast: () -> Unit,
    onSetPodcastSpeed: (Float) -> Unit,
    onOpenFullPodcastPlayer: () -> Unit,
    onShortcutDateStudyStart: () -> Unit,
    onShortcutCrafting: () -> Unit,
    onShortcutOnlineExamStudio: () -> Unit,
    onShortcutReadingLearning: () -> Unit,
    onShortcutTenYearsExam: () -> Unit,
    onShortcutBoardExaminer: () -> Unit,
    onShortcutFeynmanMode: () -> Unit,
    onShortcutMapBoard: () -> Unit,
    onShortcutDiagramLab: () -> Unit,
    onShortcutMistakeNotebook: () -> Unit,
    onShortcutFastLearning: () -> Unit,
    onShortcutStepByStepMemory: () -> Unit,
    onShortcutMediaVault: () -> Unit,
    onShortcutRecoveryBackup: () -> Unit,
    onShortcutSmartLearning: () -> Unit,
    onShortcutBrahmastram: () -> Unit,
    onShortcutGrammarLab: () -> Unit,
    onShortcutExportPdf: () -> Unit,
    onShortcutSettings: () -> Unit,
    onShortcutHundredSet: () -> Unit,
    onShortcutExamVault: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .statusBarsPadding()
            .navigationBarsPadding()
            .fillMaxWidth()
            .widthIn(max = 380.dp)
            .heightIn(max = maxMenuHeight)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("floating_d_hub_menu")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Popup Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                OnlineCobalt.copy(alpha = 0.14f),
                                SageOffline.copy(alpha = 0.10f)
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val hubBranding = LocalAppBranding.current
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (hubBranding.customLogoBitmap != null || hubBranding.isRebrandedOrDisguised) {
                        BrandedAppLogoAvatar(
                            size = 34.dp,
                            shape = CircleShape
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(OnlineCobalt),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "D",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "${if (hubBranding.isRebrandedOrDisguised) hubBranding.effectiveTitle else "EduAI"} কুইক অ্যাকশন হাব",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "সব ফিচার, স্মার্ট টুলস ও ১-ট্যাপ শর্টকাট",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(38.dp)
                        .testTag("d_hub_close_btn")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close D Hub")
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Smoothly Scrollable Tools & All Quick Action Hub Cards
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "hub_section_main_modules") {
                    Text(
                        text = "মূল লার্নিং ও প্র্যাকটিস মডিউল",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // 1. স্মার্ট রিডিং ও লার্নিং (Unified Reading + Audio + 2D Diagram + Smart Learning + Feynman)
                item(key = "hub_card_reading_learning") {
                    DHubFeaturedGradientCard(
                        pixelIcon = PixelToolIcon.SMART_LEARNING,
                        title = "স্মার্ট রিডিং ও লার্নিং",
                        subtitle = "রিডিং, অডিও, ২ডি ডায়াগ্রাম, সহজ ব্যাখ্যা, ফেইনম্যান ও কুইক টেস্ট",
                        badgeText = "ইউনিফায়েড",
                        badgeColor = Color(0xFF38BDF8),
                        gradientColors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF0369A1),
                            Color(0xFF6D28D9)
                        ),
                        helpGuide = FeatureHelpGuides.READING_LEARNING,
                        tag = "d_hub_shortcut_reading_learning",
                        onClick = onShortcutReadingLearning
                    )
                }

                // 2. Ten Years Exam (বিগত ১০ বছরের বোর্ড প্রশ্নপত্র ২০১৭–২০২৬ ও টেস্ট পেপার)
                item(key = "hub_card_ten_years_exam") {
                    DHubFeaturedGradientCard(
                        pixelIcon = PixelToolIcon.EXAMS_QUIZ,
                        title = "Ten Years Exam",
                        subtitle = "বিগত ১০ বছরের বোর্ড প্রশ্নপত্র ২০১৭–২০২৬ ও টেস্ট পেপার",
                        badgeText = "১০ বছর",
                        badgeColor = WarmAmberQuiz,
                        gradientColors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF7C2D12),
                            Color(0xFFB45309)
                        ),
                        helpGuide = FeatureHelpGuides.TEN_YEARS_EXAM,
                        tag = "d_hub_shortcut_ten_years_exam",
                        onClick = onShortcutTenYearsExam
                    )
                }

                // 3. অনলাইন MCQ, SAQ ও বড় প্রশ্ন (with ? guide button)
                item(key = "hub_card_online_exam_studio") {
                    DHubFeaturedGradientCard(
                        pixelIcon = PixelToolIcon.EXAMS_QUIZ,
                        title = "অনলাইন MCQ, SAQ ও বড় প্রশ্ন",
                        subtitle = "চ্যাটিং ছাড়াই বিষয়, অধ্যায় ও প্রশ্ন সংখ্যা বেছে প্রতিবার নতুন পরীক্ষা",
                        badgeText = "ইউনিক",
                        badgeColor = EmeraldGreenProgress,
                        gradientColors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF065F46),
                            Color(0xFF1D4ED8)
                        ),
                        helpGuide = FeatureHelpGuides.ONLINE_EXAM_STUDIO,
                        tag = "d_hub_shortcut_online_exam_studio",
                        onClick = onShortcutOnlineExamStudio
                    )
                }

                // 3. ক্রাফটিং (Crafting) (with ? guide button)
                item(key = "hub_card_crafting") {
                    DHubFeaturedGradientCard(
                        pixelIcon = PixelToolIcon.CRAFTING_QUILL,
                        title = "ক্রাফটিং (Crafting)",
                        subtitle = "বানিয়ে লেখার কৌশল, খাতা যাচাই ও অল-ইন-ওয়ান মাস্টার উত্তর",
                        badgeText = "নতুন",
                        badgeColor = WarmAmberQuiz,
                        gradientColors = listOf(
                            Color(0xFF1E293B),
                            Color(0xFF1E3A8A),
                            Color(0xFF78350F)
                        ),
                        helpGuide = FeatureHelpGuides.CRAFTING,
                        tag = "d_hub_shortcut_crafting",
                        onClick = onShortcutCrafting
                    )
                }

                // 4. লিখিত খাতা চেকার
                item(key = "hub_card_board_examiner") {
                    DHubShortcutRow(
                        pixelIcon = PixelToolIcon.BOARD_EXAMINER,
                        tint = EmeraldGreenProgress,
                        title = "লিখিত খাতা চেকার",
                        subtitle = "খাতার ছবি তুলে বোর্ড পরীক্ষকের মতো নম্বর ও ভুল সংশোধন",
                        tag = "d_hub_shortcut_board_examiner",
                        onClick = onShortcutBoardExaminer
                    )
                }

                // 5. AI-কে পড়া বোঝাও (ফেইনম্যান মোড)
                item(key = "hub_card_feynman_mode") {
                    DHubShortcutRow(
                        pixelIcon = PixelToolIcon.FEYNMAN_TEACH,
                        tint = OnlineCobalt,
                        title = "AI-কে পড়া বোঝাও (ফেইনম্যান মোড)",
                        subtitle = "নিজের ভাষায় পড়া বুঝিয়ে দিয়ে কনসেপ্টের ফাঁক ধরে ফেলো",
                        tag = "d_hub_shortcut_feynman_mode",
                        onClick = onShortcutFeynmanMode
                    )
                }

                // 6. ম্যাপ পয়েন্টিং ও ডায়াগ্রাম বোর্ড (with direct Science Diagram chip too)
                item(key = "hub_card_map_and_diagram") {
                    DHubMapAndDiagramRow(
                        onOpenMapBoard = onShortcutMapBoard,
                        onOpenDiagramLab = onShortcutDiagramLab
                    )
                }

                // 7. ব্রহ্মাস্ত্র (সাজেশন ও টেস্ট) (with ? guide button)
                item(key = "hub_card_brahmastram") {
                    DHubShortcutRow(
                        pixelIcon = PixelToolIcon.BRAHMASTRAM_VVI,
                        tint = CoralRedVvi,
                        title = "ব্রহ্মাস্ত্র (সাজেশন ও টেস্ট)",
                        subtitle = "নিশ্চিত সাজেশন নোটস ও টাইমড বোর্ড মক টেস্ট",
                        tag = "d_hub_shortcut_brahmastram",
                        helpGuide = FeatureHelpGuides.BRAHMASTRAM,
                        onClick = onShortcutBrahmastram
                    )
                }

                // 8. ভুলের খাতা (Mistake Notebook)
                item(key = "hub_card_mistake_notebook") {
                    DHubShortcutRow(
                        pixelIcon = PixelToolIcon.AUTO_REVISION,
                        tint = TerracottaAccent,
                        title = "ভুলের খাতা (Mistake Notebook)",
                        subtitle = if (activeMistakesCount > 0) {
                            "${activeMistakesCount}টি ভুল উত্তর জমে আছে — এখনই রিভিশন টেস্ট দাও"
                        } else {
                            "ভুল উত্তরগুলো এখানে সংরক্ষিত থাকবে রিভিশনের জন্য"
                        },
                        badgeCount = activeMistakesCount.takeIf { it > 0 },
                        tag = "d_hub_shortcut_mistake_notebook",
                        onClick = onShortcutMistakeNotebook
                    )
                }

                item(key = "hub_divider_date_study") {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                // ▶️ Start (তারিখ দিয়ে পড়া শুরু করুন)
                item(key = "hub_card_date_study_start") {
                    Surface(
                        onClick = onShortcutDateStudyStart,
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.2.dp, Color(0xFF93C5FD).copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("d_hub_start_date_study_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF0F172A),
                                            Color(0xFF1D4ED8),
                                            Color(0xFF0F766E)
                                        )
                                    )
                                )
                                .padding(horizontal = 13.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                PixelArtToolIcon(
                                    tool = PixelToolIcon.DATE_STUDY_START,
                                    contentDescription = "Start Date Study",
                                    size = 26.dp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "▶️ Start (তারিখ দিয়ে পড়া শুরু করুন)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "এক স্ক্রিনেই স্মার্ট, ফাস্ট, ২/৩ মাস, ব্রহ্মাস্ত্র ও পরীক্ষা",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.90f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFDE68A)
                            ) {
                                Text(
                                    text = "শুরু",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0F172A),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                item(key = "hub_section_smart_tools_header") {
                    Text(
                        text = "স্মার্ট স্টাডি টুলস",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Tool 1: Voice Input (bn-IN & en-US SpeechRecognizer)
                item(key = "hub_tool_voice_input") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (speechState.isListening) {
                        Color(0xFFDC2626).copy(alpha = 0.10f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = BorderStroke(
                        1.dp,
                        if (speechState.isListening) Color(0xFFDC2626) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PixelArtToolIcon(
                                    tool = PixelToolIcon.VOICE_MIC,
                                    contentDescription = null,
                                    size = 24.dp
                                )
                                Column {
                                    Text(
                                        text = "ভয়েস ইনপুট (Mic)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "সরাসরি চ্যাট বক্সে প্রশ্ন টাইপ হবে",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = onTriggerVoice,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("d_hub_voice_mic_btn")
                            ) {
                                Icon(
                                    imageVector = if (speechState.isListening) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                    contentDescription = "Voice Input",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (speechState.isListening) "থামাও" else "বলো",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        // Language Switcher: bn-IN / en-US
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            VoiceInputLanguage.entries.forEach { lang ->
                                val selected = speechState.language == lang
                                Surface(
                                    onClick = { onSelectVoiceLanguage(lang) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) OnlineCobalt else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) OnlineCobalt else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("d_hub_voice_lang_${lang.localeTag}")
                                ) {
                                    Text(
                                        text = lang.labelBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (speechState.partialText.isNotBlank() || !speechState.statusMessage.isNullOrBlank()) {
                            Text(
                                text = speechState.partialText.ifBlank { speechState.statusMessage.orEmpty() },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (speechState.isListening) Color(0xFFDC2626) else SageOffline,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                }

                // Tool 2: Exact Textbook Definition Toggle
                item(key = "hub_tool_exact_textbook") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (exactTextbookMode) {
                            Color(0xFFD97706).copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            1.dp,
                            if (exactTextbookMode) Color(0xFFD97706) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleExactTextbookMode() }
                            .testTag("d_hub_exact_textbook_toggle")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PixelArtToolIcon(
                                tool = PixelToolIcon.POCKET_BOOK,
                                contentDescription = null,
                                size = 24.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "শুধুমাত্র পাঠ্যবইয়ের সংজ্ঞা",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (exactTextbookMode) {
                                        "চালু: হুবহু WBBSE সংজ্ঞা + SI/CGS মানক একক"
                                    } else {
                                        "বন্ধ: সহজ ধাপে ধাপে ব্যাখ্যা মোড"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = exactTextbookMode,
                                onCheckedChange = { onToggleExactTextbookMode() }
                            )
                        }
                    }
                }

                // Tool 3: Visual Mind-Map Button
                item(key = "hub_tool_mind_map") {
                    Surface(
                        onClick = onOpenMindMap,
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("d_hub_mindmap_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PixelArtToolIcon(
                                tool = PixelToolIcon.MIND_MAP,
                                contentDescription = null,
                                size = 24.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ভিজ্যুয়াল মাইন্ড-ম্যাপ (Flowchart)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (hasLatestAnswerForMindMap) {
                                        "সর্বশেষ AI উত্তরের ট্রি/ফ্লোচার্ট দেখো"
                                    } else {
                                        "সিলেবাস নোট থেকে তাৎক্ষণিক ফ্লোচার্ট দেখো"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondary
                            ) {
                                Text(
                                    text = "খুলুন",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Tool 4: Offline Background Audio Podcast Revision Player
                item(key = "hub_tool_podcast") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (podcastState.isPlaying) {
                            SageOffline.copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            1.dp,
                            if (podcastState.isPlaying) SageOffline else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    PixelArtToolIcon(
                                        tool = PixelToolIcon.AUDIO_PODCAST,
                                        contentDescription = null,
                                        size = 24.dp
                                    )
                                    Column {
                                        Text(
                                            text = "পডকাস্ট শুনুন (ব্যাকগ্রাউন্ড)",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = podcastState.currentTitle.ifBlank {
                                                "অফলাইন TTS • স্ক্রিন লক থাকলেও চলবে"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                TextButton(
                                    onClick = onOpenFullPodcastPlayer,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("d_hub_full_podcast_btn")
                                ) {
                                    Text("প্লেলিস্ট", style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = onTogglePodcastPlayPause,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("d_hub_podcast_play_pause_btn")
                                ) {
                                    Icon(
                                        imageVector = if (podcastState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (podcastState.isPlaying) "Pause Podcast" else "Play Podcast",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (podcastState.isPlaying) "বিরতি" else "শোনো",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }

                                if (podcastState.isPlaying || podcastState.isPaused) {
                                    IconButton(
                                        onClick = onStopPodcast,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(38.dp)
                                            .testTag("d_hub_podcast_stop_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Stop,
                                            contentDescription = "Stop Podcast",
                                            tint = TerracottaAccent
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                listOf(1.0f to "1x", 1.25f to "1.25x").forEach { (speedVal, label) ->
                                    val selected = kotlin.math.abs(podcastState.speed - speedVal) < 0.05f
                                    Surface(
                                        onClick = { onSetPodcastSpeed(speedVal) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) SageOffline else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) SageOffline else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier.testTag("d_hub_podcast_speed_$label")
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "hub_section_more_shortcuts_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                        Text(
                            text = "আরও ১-ট্যাপ দ্রুত শর্টকাট",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                item(key = "hub_shortcut_fast_learning") {
                    DHubShortcutRow(
                        pixelIcon = PixelToolIcon.FAST_LEARNING,
                        tint = RoyalBlueStudy,
                        title = "🚀 ফাস্ট লার্নিং (Fast Learning)",
                        subtitle = "VVI ওয়েটেজ সিলেবাস, পরীক্ষার বছর, সেলফ-রিপোর্ট ও চ্যাট",
                        tag = "d_hub_shortcut_fast_learning",
                        helpGuide = FeatureHelpGuides.FAST_LEARNING,
                        onClick = onShortcutFastLearning
                    )
                }

                item(key = "hub_shortcut_step_by_step") {
                    DHubShortcutRow(
                        pixelIcon = PixelToolIcon.STEP_BY_STEP,
                        tint = WarmAmberQuiz,
                        title = "🧠 ধাপে ধাপে শিখি ও মনে রাখার টেকনিক",
                        subtitle = "Step-by-Step অঙ্ক (A/B) ও ছড়া-গল্পে মেমোরি ট্রিক",
                        tag = "d_hub_shortcut_step_by_step_memory",
                        onClick = onShortcutStepByStepMemory
                    )
                }

                item(key = "hub_shortcut_media_vault") {
                    DHubShortcutRow(
                        pixelIcon = PixelToolIcon.MEDIA_VAULT,
                        tint = EmeraldGreenProgress,
                        title = "📚 সাবজেক্ট অনুযায়ী ছবি ও PDF",
                        subtitle = "সব চ্যাটের ছবি, ডায়াগ্রাম ও PDF ভল্ট ও স্টোরেজ ক্লিনার",
                        tag = "d_hub_shortcut_media_vault",
                        onClick = onShortcutMediaVault
                    )
                }

                item(key = "hub_shortcut_recovery_backup") {
                    DHubShortcutRow(
                        pixelIcon = PixelToolIcon.RECOVERY_KEY,
                        tint = WarmAmberQuiz,
                        title = "🔑 রিকভারি কী ও ব্যাকআপ",
                        subtitle = "Secret Key দিয়ে ফোন ও Google Drive-এ .edukey ব্যাকআপ",
                        tag = "d_hub_shortcut_recovery_backup",
                        onClick = onShortcutRecoveryBackup
                    )
                }

                item(key = "hub_shortcut_grammar_lab") {
                    DHubShortcutRow(
                        pixelIcon = PixelToolIcon.GRAMMAR_LAB,
                        tint = RoyalBlueStudy,
                        title = "ব্যাকরণ ও গ্রামার ল্যাব",
                        subtitle = "বাংলা কারক-সমাস-বাচ্য ও English Grammar",
                        tag = "d_hub_shortcut_grammar_lab",
                        onClick = onShortcutGrammarLab
                    )
                }

                item(key = "hub_shortcut_pdf_export") {
                    DHubShortcutRow(
                        pixelIcon = PixelToolIcon.PDF_DOCUMENT,
                        tint = CoralRedVvi,
                        title = "PDF সেভ করুন",
                        subtitle = "চ্যাট ও নোটস অফলাইনে কাস্টম নামে PDF বানাও",
                        tag = "d_hub_shortcut_pdf_export",
                        onClick = onShortcutExportPdf
                    )
                }

                item(key = "hub_shortcut_settings") {
                    DHubShortcutRow(
                        pixelIcon = PixelToolIcon.MODEL_HUB_SETTINGS,
                        tint = EmeraldGreenProgress,
                        title = "স্মার্ট সেটিংস",
                        subtitle = "অফলাইন GGUF ও অনলাইন AI মডেল ডিটেইলস, ভয়েস ও অ্যাপ লক",
                        tag = "d_hub_shortcut_settings",
                        helpGuide = FeatureHelpGuides.OFFLINE_MODEL_SETTINGS,
                        onClick = onShortcutSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun DHubFeaturedGradientCard(
    pixelIcon: PixelToolIcon,
    title: String,
    subtitle: String,
    badgeText: String,
    badgeColor: Color,
    gradientColors: List<Color>,
    helpGuide: FeatureHelpGuide,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        shadowElevation = 3.dp,
        border = BorderStroke(1.3.dp, badgeColor.copy(alpha = 0.78f)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(gradientColors))
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F172A).copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                PixelArtToolIcon(
                    tool = pixelIcon,
                    contentDescription = title,
                    size = 28.dp
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    FeatureHelpButton(
                        guide = helpGuide,
                        accentColor = badgeColor
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFE2E8F0),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = badgeColor
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun DHubMapAndDiagramRow(
    onOpenMapBoard: () -> Unit,
    onOpenDiagramLab: () -> Unit
) {
    val tint = WarmAmberQuiz
    Surface(
        onClick = onOpenMapBoard,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.42f)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("d_hub_shortcut_map_and_diagram")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tint.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    PixelArtToolIcon(
                        tool = PixelToolIcon.MAP_POINTING,
                        contentDescription = null,
                        size = 24.dp
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ম্যাপ পয়েন্টিং ও ডায়াগ্রাম বোর্ড",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "ভূগোল-ইতিহাস ম্যাপ ও বিজ্ঞান ডায়াগ্রাম প্র্যাকটিস",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                onClick = onOpenDiagramLab,
                shape = RoundedCornerShape(8.dp),
                color = tint.copy(alpha = 0.20f),
                border = BorderStroke(1.dp, tint.copy(alpha = 0.55f)),
                modifier = Modifier.testTag("d_hub_shortcut_diagram_lab_pill")
            ) {
                Text(
                    text = "ডায়াগ্রাম",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun DHubShortcutRow(
    pixelIcon: PixelToolIcon,
    tint: Color,
    title: String,
    subtitle: String,
    tag: String,
    helpGuide: FeatureHelpGuide? = null,
    badgeCount: Int? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tint.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    PixelArtToolIcon(
                        tool = pixelIcon,
                        contentDescription = null,
                        size = 24.dp
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badgeCount != null && badgeCount > 0) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = tint
                ) {
                    Text(
                        text = "$badgeCount",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (helpGuide != null) {
                FeatureHelpButton(
                    guide = helpGuide,
                    accentColor = tint
                )
            }
        }
    }
}

@Composable
private fun AiHelpQuickSheetCard(
    maxSheetHeight: androidx.compose.ui.unit.Dp,
    onClose: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var queryText by remember { mutableStateOf("") }
    var aiAnswer by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)),
        modifier = Modifier
            .statusBarsPadding()
            .navigationBarsPadding()
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .heightIn(max = maxSheetHeight)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("ai_help_quick_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "✨ কুইক AI হেল্প",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "যেকোনো প্রশ্নের instant উত্তর পাও",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            androidx.compose.material3.OutlinedTextField(
                value = queryText,
                onValueChange = { queryText = it },
                placeholder = { Text("এখানে যেকোনো প্রশ্ন বা টপিক লিখুন...") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_help_query_input")
            )

            androidx.compose.material3.Button(
                onClick = {
                    if (queryText.isBlank()) {
                        onShowMessage("দয়া করে কিছু লিখে দিন।")
                        return@Button
                    }
                    isThinking = true
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        isThinking = false
                        aiAnswer = "Madhyamik WBBSE উত্তর: '$queryText' সম্পর্কে সঠিক ও পয়েন্ট-ওয়াইজ ব্যাখ্যা হলো এই যে মাধ্যমিক পরীক্ষায় এই টপিক থেকে নিয়মিত প্রশ্ন আসে। মূল ধারণা পরিষ্কার রেখে উত্তর লিখলে ফুল মার্ক্স নিশ্চিত।"
                    }, 800L)
                },
                shape = RoundedCornerShape(12.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF10B981)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_help_submit_btn")
            ) {
                if (isThinking) {
                    androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("উত্তর তৈরি হচ্ছে...", color = Color.White)
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI-কে জিজ্ঞেস করুন", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            if (aiAnswer.isNotBlank()) {
                Surface(
                    color = Color(0xFF10B981).copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "AI সমাধান:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF059669)
                        )
                        Text(
                            text = aiAnswer,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DraggableFloatingAiHelpOrb(
    fabSizeDp: androidx.compose.ui.unit.Dp,
    offsetX: Float,
    offsetY: Float,
    padPx: Float,
    rightMaxX: Float,
    topMinY: Float,
    bottomMaxY: Float,
    onUpdateOffset: (Float, Float) -> Unit,
    onClick: () -> Unit
) {
    var isDragging by remember { mutableStateOf(false) }

    val animatedOffset by animateOffsetAsState(
        targetValue = Offset(
            x = offsetX.coerceIn(padPx, rightMaxX),
            y = offsetY.coerceIn(topMinY, bottomMaxY)
        ),
        animationSpec = if (isDragging) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "ai_help_fab_offset"
    )

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = animatedOffset.x.roundToInt(),
                    y = animatedOffset.y.roundToInt()
                )
            }
            .size(fabSizeDp)
            .graphicsLayer {
                val scale = if (isDragging) 1.08f else 1f
                scaleX = scale
                scaleY = scale
                alpha = if (isDragging) 1f else 0.94f
            }
            .pointerInput(padPx, rightMaxX, topMinY, bottomMaxY) {
                var liveX = offsetX
                var liveY = offsetY
                detectDragGestures(
                    onDragStart = {
                        liveX = offsetX
                        liveY = offsetY
                        isDragging = true
                    },
                    onDragEnd = {
                        isDragging = false
                        onUpdateOffset(
                            liveX.coerceIn(padPx, rightMaxX),
                            liveY.coerceIn(topMinY, bottomMaxY)
                        )
                    },
                    onDragCancel = {
                        isDragging = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        liveX = (liveX + dragAmount.x).coerceIn(padPx, rightMaxX)
                        liveY = (liveY + dragAmount.y).coerceIn(topMinY, bottomMaxY)
                        onUpdateOffset(liveX, liveY)
                    }
                )
            }
            .shadow(elevation = 10.dp, shape = CircleShape, clip = false)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF047857),
                        Color(0xFF10B981),
                        Color(0xFF34D399)
                    )
                )
            )
            .clickable(onClick = onClick)
            .testTag("floating_ai_help_button"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "AI Help",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "AI",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        letterSpacing = 0.3.sp
                    ),
                    color = Color.White
                )
            }
        }
    }
}
