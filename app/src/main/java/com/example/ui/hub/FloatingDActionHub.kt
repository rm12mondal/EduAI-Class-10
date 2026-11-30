package com.example.ui.hub

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
    onShortcutFastLearning: () -> Unit,
    onShortcutStepByStepMemory: () -> Unit,
    onShortcutMediaVault: () -> Unit,
    onShortcutRecoveryBackup: () -> Unit,
    onShortcutSmartLearning: () -> Unit,
    onShortcutBrahmastram: () -> Unit,
    onShortcutGrammarLab: () -> Unit,
    onShortcutExportPdf: () -> Unit,
    onShortcutSettings: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    var isMenuOpen by remember { mutableStateOf(false) }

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
        val edgePaddingDp = 12.dp
        val topSafeDp = 76.dp
        val bottomSafeDp = 96.dp

        val maxWpx = with(density) { maxWidth.toPx() }
        val maxHpx = with(density) { maxHeight.toPx() }
        val fabPx = with(density) { fabSizeDp.toPx() }
        val padPx = with(density) { edgePaddingDp.toPx() }
        val topMinY = with(density) { topSafeDp.toPx() }
        val bottomMaxY = (maxHpx - fabPx - with(density) { bottomSafeDp.toPx() }).coerceAtLeast(topMinY)
        val rightMaxX = (maxWpx - fabPx - padPx).coerceAtLeast(padPx)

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
                        }
                    )
                }
            }
        }

        // 2. Isolated Draggable AssistiveTouch-Style Circular "D" Floating Button
        // Hidden while the Quick Action Hub sheet is open so it never overlaps menu cards.
        if (!isMenuOpen) {
            DraggableFloatingDOrb(
                fabSizeDp = fabSizeDp,
                padPx = padPx,
                rightMaxX = rightMaxX,
                topMinY = topMinY,
                bottomMaxY = bottomMaxY,
                isListening = speechState.isListening,
                isPodcastPlaying = podcastState.isPlaying,
                exactTextbookMode = exactTextbookMode,
                isMenuOpen = false,
                onToggleMenu = { isMenuOpen = true }
            )
        }
    }
}

/**
 * Independent lightweight composable scope for the draggable floating "D" orb.
 * Isolates drag offsets, spring snap animations, and live pulse transitions so
 * dragging or pulsing never triggers recomposition of the popup menu or parent UI.
 */
@Composable
private fun DraggableFloatingDOrb(
    fabSizeDp: androidx.compose.ui.unit.Dp,
    padPx: Float,
    rightMaxX: Float,
    topMinY: Float,
    bottomMaxY: Float,
    isListening: Boolean,
    isPodcastPlaying: Boolean,
    exactTextbookMode: Boolean,
    isMenuOpen: Boolean,
    onToggleMenu: () -> Unit
) {
    var isDragging by remember { mutableStateOf(false) }
    var targetOffset by remember { mutableStateOf<Offset?>(null) }
    val resolvedTarget = targetOffset ?: Offset(
        x = rightMaxX,
        y = (bottomMaxY * 0.72f).coerceIn(topMinY, bottomMaxY)
    )

    // Clamp cleanly when screen rotates / resizes
    LaunchedEffect(rightMaxX, bottomMaxY) {
        targetOffset?.let { current ->
            targetOffset = Offset(
                x = current.x.coerceIn(padPx, rightMaxX),
                y = current.y.coerceIn(topMinY, bottomMaxY)
            )
        }
    }

    val animatedOffset by animateOffsetAsState(
        targetValue = resolvedTarget,
        animationSpec = if (isDragging) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "d_fab_snap_offset"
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
                    x = animatedOffset.x.roundToInt(),
                    y = animatedOffset.y.roundToInt()
                )
            }
            .size(fabSizeDp)
            .graphicsLayer {
                val scale = if (isDragging) 1.08f else pulseScale
                scaleX = scale
                scaleY = scale
                alpha = if (isDragging || isMenuOpen || isLiveActivity) 1f else 0.90f
            }
            .pointerInput(rightMaxX, topMinY, bottomMaxY) {
                detectDragGestures(
                    onDragStart = {
                        isDragging = true
                    },
                    onDragEnd = {
                        isDragging = false
                        val cur = targetOffset ?: resolvedTarget
                        // Snap cleanly to the nearest screen edge (left, right, top, or bottom)
                        val distLeft = cur.x - padPx
                        val distRight = rightMaxX - cur.x
                        val distTop = cur.y - topMinY
                        val distBottom = bottomMaxY - cur.y
                        val minEdge = minOf(distLeft, distRight, distTop, distBottom)

                        val snapped = when {
                            minEdge == distTop && distTop < 72f -> Offset(
                                x = cur.x.coerceIn(padPx, rightMaxX),
                                y = topMinY
                            )
                            minEdge == distBottom && distBottom < 72f -> Offset(
                                x = cur.x.coerceIn(padPx, rightMaxX),
                                y = bottomMaxY
                            )
                            distLeft <= distRight -> Offset(
                                x = padPx,
                                y = cur.y.coerceIn(topMinY, bottomMaxY)
                            )
                            else -> Offset(
                                x = rightMaxX,
                                y = cur.y.coerceIn(topMinY, bottomMaxY)
                            )
                        }
                        targetOffset = snapped
                    },
                    onDragCancel = {
                        isDragging = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val current = targetOffset ?: resolvedTarget
                        targetOffset = Offset(
                            x = (current.x + dragAmount.x).coerceIn(padPx, rightMaxX),
                            y = (current.y + dragAmount.y).coerceIn(topMinY, bottomMaxY)
                        )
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
    onShortcutFastLearning: () -> Unit,
    onShortcutStepByStepMemory: () -> Unit,
    onShortcutMediaVault: () -> Unit,
    onShortcutRecoveryBackup: () -> Unit,
    onShortcutSmartLearning: () -> Unit,
    onShortcutBrahmastram: () -> Unit,
    onShortcutGrammarLab: () -> Unit,
    onShortcutExportPdf: () -> Unit,
    onShortcutSettings: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 350.dp)
            .heightIn(max = 560.dp)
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
                                OnlineCobalt.copy(alpha = 0.12f),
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
                            text = "স্মার্ট টুলস ও ১-ট্যাপ শর্টকাট",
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

            // Scrollable Tools & Shortcuts
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // TOP PRIMARY ENTRY: ▶️ Start (তারিখ দিয়ে পড়া শুরু করুন)
                Surface(
                    onClick = onShortcutDateStudyStart,
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    shadowElevation = 4.dp,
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

                // PROMINENT CRAFTING ENTRY: "ক্রাফটিং (Crafting)" with 2D Pixel Art Quill Icon
                Surface(
                    onClick = onShortcutCrafting,
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.3.dp, WarmAmberQuiz.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("d_hub_shortcut_crafting")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF1E293B),
                                        Color(0xFF1E3A8A),
                                        Color(0xFF78350F)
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
                                .background(Color(0xFF0F172A).copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelArtToolIcon(
                                tool = PixelToolIcon.CRAFTING_QUILL,
                                contentDescription = "Crafting Quill",
                                size = 28.dp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "ক্রাফটিং (Crafting)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                FeatureHelpButton(
                                    guide = FeatureHelpGuides.CRAFTING,
                                    accentColor = WarmAmberQuiz
                                )
                            }
                            Text(
                                text = "বানিয়ে লেখার কৌশল, খাতা যাচাই ও অল-ইন-ওয়ান মাস্টার উত্তর",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE2E8F0),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = WarmAmberQuiz
                        ) {
                            Text(
                                text = "নতুন",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F172A),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // PROMINENT ONLINE EXAM STUDIO ENTRY: "অনলাইন MCQ, SAQ ও বড় প্রশ্ন"
                Surface(
                    onClick = onShortcutOnlineExamStudio,
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.3.dp, EmeraldGreenProgress.copy(alpha = 0.78f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("d_hub_shortcut_online_exam_studio")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF0F172A),
                                        Color(0xFF065F46),
                                        Color(0xFF1D4ED8)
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
                                .background(Color(0xFF0F172A).copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelArtToolIcon(
                                tool = PixelToolIcon.EXAMS_QUIZ,
                                contentDescription = "অনলাইন পরীক্ষা স্টুডিও",
                                size = 28.dp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "অনলাইন MCQ, SAQ ও বড় প্রশ্ন",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                FeatureHelpButton(
                                    guide = FeatureHelpGuides.ONLINE_EXAM_STUDIO,
                                    accentColor = EmeraldGreenProgress
                                )
                            }
                            Text(
                                text = "চ্যাটিং ছাড়াই বিষয়, অধ্যায় ও প্রশ্ন সংখ্যা বেছে প্রতিবার নতুন পরীক্ষা",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE2E8F0),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldGreenProgress
                        ) {
                            Text(
                                text = "ইউনিক",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F172A),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // SECTION 1: NEW SMART STUDY TOOLS
                Text(
                    text = "স্মার্ট স্টাডি টুলস",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Tool 1: Voice Input (bn-IN & en-US SpeechRecognizer)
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

                // Tool 2: Exact Textbook Definition Toggle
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

                // Tool 3: Visual Mind-Map Button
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

                // Tool 4: Offline Background Audio Podcast Revision Player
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
                            // Play / Pause Button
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

                            // Speed Chips: 1x and 1.25x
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

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                // SECTION 2: CORE APP FEATURE SHORTCUTS (1-TAP ACCESS)
                Text(
                    text = "১-ট্যাপ দ্রুত শর্টকাট",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                DHubShortcutRow(
                    pixelIcon = PixelToolIcon.FAST_LEARNING,
                    tint = RoyalBlueStudy,
                    title = "🚀 ফাস্ট লার্নিং (Fast Learning)",
                    subtitle = "VVI ওয়েটেজ সিলেবাস, পরীক্ষার বছর, সেলফ-রিপোর্ট ও চ্যাট",
                    tag = "d_hub_shortcut_fast_learning",
                    helpGuide = FeatureHelpGuides.FAST_LEARNING,
                    onClick = onShortcutFastLearning
                )

                DHubShortcutRow(
                    pixelIcon = PixelToolIcon.STEP_BY_STEP,
                    tint = WarmAmberQuiz,
                    title = "🧠 ধাপে ধাপে শিখি ও মনে রাখার টেকনিক",
                    subtitle = "Step-by-Step অঙ্ক (A/B) ও ছড়া-গল্পে মেমোরি ট্রিক",
                    tag = "d_hub_shortcut_step_by_step_memory",
                    onClick = onShortcutStepByStepMemory
                )

                DHubShortcutRow(
                    pixelIcon = PixelToolIcon.MEDIA_VAULT,
                    tint = EmeraldGreenProgress,
                    title = "📚 সাবজেক্ট অনুযায়ী ছবি ও PDF",
                    subtitle = "সব চ্যাটের ছবি, ডায়াগ্রাম ও PDF ভল্ট ও স্টোরেজ ক্লিনার",
                    tag = "d_hub_shortcut_media_vault",
                    onClick = onShortcutMediaVault
                )

                DHubShortcutRow(
                    pixelIcon = PixelToolIcon.RECOVERY_KEY,
                    tint = WarmAmberQuiz,
                    title = "🔑 রিকভারি কী ও ব্যাকআপ",
                    subtitle = "Secret Key দিয়ে ফোন ও Google Drive-এ .edukey ব্যাকআপ",
                    tag = "d_hub_shortcut_recovery_backup",
                    onClick = onShortcutRecoveryBackup
                )

                DHubShortcutRow(
                    pixelIcon = PixelToolIcon.SMART_LEARNING,
                    tint = RoyalBlueStudy,
                    title = "স্মার্ট লার্নিং ও ৭টি বিষয়",
                    subtitle = "AI টিউটর ও ১০৩ অধ্যায়ের সম্পূর্ণ সিলেবাস",
                    tag = "d_hub_shortcut_smart_learning",
                    onClick = onShortcutSmartLearning
                )

                DHubShortcutRow(
                    pixelIcon = PixelToolIcon.BRAHMASTRAM_VVI,
                    tint = CoralRedVvi,
                    title = "ব্রহ্মাস্ত্রম ও পরীক্ষা",
                    subtitle = "নিশ্চিত সাজেশন নোটস ও টাইমড বোর্ড মক টেস্ট",
                    tag = "d_hub_shortcut_brahmastram",
                    helpGuide = FeatureHelpGuides.BRAHMASTRAM,
                    onClick = onShortcutBrahmastram
                )

                DHubShortcutRow(
                    pixelIcon = PixelToolIcon.GRAMMAR_LAB,
                    tint = RoyalBlueStudy,
                    title = "ব্যাকরণ ও গ্রামার ল্যাব",
                    subtitle = "বাংলা কারক-সমাস-বাচ্য ও English Grammar",
                    tag = "d_hub_shortcut_grammar_lab",
                    onClick = onShortcutGrammarLab
                )

                DHubShortcutRow(
                    pixelIcon = PixelToolIcon.PDF_DOCUMENT,
                    tint = CoralRedVvi,
                    title = "PDF সেভ করুন",
                    subtitle = "চ্যাট ও নোটস অফলাইনে কাস্টম নামে PDF বানাও",
                    tag = "d_hub_shortcut_pdf_export",
                    onClick = onShortcutExportPdf
                )

                DHubShortcutRow(
                    pixelIcon = PixelToolIcon.MODEL_HUB_SETTINGS,
                    tint = EmeraldGreenProgress,
                    title = "অফলাইন মডেল ও সেটিংস",
                    subtitle = "GGUF Llama মডেল, ভয়েস ও প্রোগ্রেস ব্যাকআপ",
                    tag = "d_hub_shortcut_settings",
                    helpGuide = FeatureHelpGuides.OFFLINE_MODEL_SETTINGS,
                    onClick = onShortcutSettings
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
            if (helpGuide != null) {
                FeatureHelpButton(
                    guide = helpGuide,
                    accentColor = tint
                )
            }
        }
    }
}
