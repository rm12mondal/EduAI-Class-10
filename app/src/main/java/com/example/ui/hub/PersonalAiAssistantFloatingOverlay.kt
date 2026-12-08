package com.example.ui.hub

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.SageOffline
import com.example.viewmodel.PersonalAiAssistantUiState
import kotlin.math.roundToInt

/**
 * Standalone, independently draggable Floating Personal AI Assistant Button (`offsetXAssistant`, `offsetYAssistant`)
 * with two compact floating quick-action bubbles right beside it:
 * - 💬 মেসেজ (Message): Opens the compact floating mini-chat window with persistent conversation memory.
 * - 🎙️ মাইক্রোফোন (Mic): Starts speech-to-text voice input, processes the query with conversation memory,
 *   and speaks the reply aloud using the chosen Male/Female voice.
 */
@Composable
fun DraggableFloatingPersonalAssistantOrb(
    state: PersonalAiAssistantUiState,
    fabSizeDp: Dp,
    offsetXAssistant: Float,
    offsetYAssistant: Float,
    padPx: Float,
    rightMaxX: Float,
    topMinY: Float,
    bottomMaxY: Float,
    onUpdateOffsetAssistant: (Float, Float) -> Unit,
    onToggleQuickBubbles: () -> Unit,
    onOpenMiniChat: () -> Unit,
    onStartVoiceInput: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    var isDraggingAssistant by remember { mutableStateOf(false) }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartVoiceInput()
        } else {
            onShowMessage("ভয়েস কথোপকথনের জন্য মাইক্রোফোন (RECORD_AUDIO) অনুমতি প্রয়োজন।")
        }
    }

    fun triggerVoiceBubbleWithPermission() {
        val hasMic = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasMic) {
            onStartVoiceInput()
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val clampedX = offsetXAssistant.coerceIn(padPx, rightMaxX)
    val clampedY = offsetYAssistant.coerceIn(topMinY, bottomMaxY)

    val animatedOffsetAssistant by animateOffsetAsState(
        targetValue = Offset(x = clampedX, y = clampedY),
        animationSpec = if (isDraggingAssistant) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "assistant_fab_independent_offset"
    )

    // Render the two compact floating bubbles ("💬 মেসেজ" and "🎙️ মাইক্রোফোন") right beside the Assistant button
    if (state.isQuickBubblesExpanded) {
        val fabPx = with(density) { fabSizeDp.toPx() }
        val bubbleWidthPx = with(density) { 132.dp.toPx() }
        val bubbleBlockHeightPx = with(density) { 86.dp.toPx() }
        val gapPx = with(density) { 10.dp.toPx() }
        val isOnRightHalf = animatedOffsetAssistant.x > (rightMaxX * 0.48f)

        val bubbleX = if (isOnRightHalf) {
            (animatedOffsetAssistant.x - bubbleWidthPx - gapPx).coerceAtLeast(padPx)
        } else {
            (animatedOffsetAssistant.x + fabPx + gapPx).coerceAtMost((rightMaxX - bubbleWidthPx + fabPx).coerceAtLeast(padPx))
        }
        val bubbleY = (animatedOffsetAssistant.y - with(density) { 14.dp.toPx() })
            .coerceIn(topMinY, (bottomMaxY - bubbleBlockHeightPx + fabPx).coerceAtLeast(topMinY))

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = if (isOnRightHalf) Alignment.End else Alignment.Start,
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = bubbleX.roundToInt(),
                        y = bubbleY.roundToInt()
                    )
                }
                .testTag("personal_assistant_quick_bubbles")
        ) {
            // Bubble 1: 💬 মেসেজ (Message)
            Surface(
                color = Color(0xFF0F172A),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.2.dp, OnlineCobalt),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .clickable(onClick = onOpenMiniChat)
                    .minimumInteractiveComponentSize()
                    .testTag("personal_assistant_bubble_message")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubble,
                        contentDescription = null,
                        tint = Color(0xFF93C5FD),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "💬 মেসেজ",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }

            // Bubble 2: 🎙️ মাইক্রোফোন (Mic)
            Surface(
                color = Color(0xFF0F172A),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.2.dp, SageOffline),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .clickable(onClick = { triggerVoiceBubbleWithPermission() })
                    .minimumInteractiveComponentSize()
                    .testTag("personal_assistant_bubble_mic")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = Color(0xFF86EFAC),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "🎙️ মাইক্রোফোন",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }

    // Main Independent Draggable Assistant Floating Button
    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = animatedOffsetAssistant.x.roundToInt(),
                    y = animatedOffsetAssistant.y.roundToInt()
                )
            }
            .size(fabSizeDp)
            .graphicsLayer {
                val scale = if (isDraggingAssistant) 1.08f else 1f
                scaleX = scale
                scaleY = scale
                alpha = if (isDraggingAssistant || state.isQuickBubblesExpanded || state.isVoiceListening) 1f else 0.94f
            }
            .pointerInput(padPx, rightMaxX, topMinY, bottomMaxY) {
                var liveX = clampedX
                var liveY = clampedY
                detectDragGestures(
                    onDragStart = {
                        liveX = offsetXAssistant.coerceIn(padPx, rightMaxX)
                        liveY = offsetYAssistant.coerceIn(topMinY, bottomMaxY)
                        isDraggingAssistant = true
                    },
                    onDragEnd = {
                        isDraggingAssistant = false
                        onUpdateOffsetAssistant(
                            liveX.coerceIn(padPx, rightMaxX),
                            liveY.coerceIn(topMinY, bottomMaxY)
                        )
                    },
                    onDragCancel = {
                        isDraggingAssistant = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        liveX = (liveX + dragAmount.x).coerceIn(padPx, rightMaxX)
                        liveY = (liveY + dragAmount.y).coerceIn(topMinY, bottomMaxY)
                        onUpdateOffsetAssistant(liveX, liveY)
                    }
                )
            }
            .shadow(elevation = 10.dp, shape = CircleShape, clip = false)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF065F46),
                        Color(0xFF059669),
                        Color(0xFF2563EB)
                    )
                )
            )
            .clickable(onClick = onToggleQuickBubbles)
            .testTag("floating_personal_assistant_button"),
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
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SmartToy,
                    contentDescription = state.effectiveAssistantName,
                    tint = Color(0xFFA7F3D0),
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = state.effectiveAssistantName.take(6),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        letterSpacing = 0.2.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Compact Floating Mini-Chat Window for the Personal AI Assistant with persistent conversation memory,
 * keyboard input, and Male/Female voice speech-to-text & text-to-speech playback.
 */
@Composable
fun PersonalAssistantMiniChatModal(
    state: PersonalAiAssistantUiState,
    maxSheetHeight: Dp,
    onClose: () -> Unit,
    onSendMessage: (String) -> Unit,
    onToggleVoiceInput: () -> Unit,
    onSpeakMessage: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onOpenSmartSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var inputText by rememberSaveable { mutableStateOf("") }

    BackHandler {
        onClose()
    }

    val recordAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleVoiceInput()
        } else {
            onShowMessage("ভয়েস ইনপুটের জন্য মাইক্রোফোন (RECORD_AUDIO) অনুমতি প্রয়োজন।")
        }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.5.dp, Color(0xFF10B981).copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .heightIn(max = maxSheetHeight)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("personal_assistant_mini_chat_modal")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header displaying Custom Assistant Name, Loaded Model, and Male/Female Voice Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF059669), Color(0xFF2563EB))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SmartToy,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${state.effectiveAssistantName} • পার্সোনাল AI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (state.hasLoadedModel) {
                                "${state.savedModelFileName} (${state.formattedModelSize}) • কণ্ঠ: ${state.voiceGender.labelBn}"
                            } else {
                                "অফলাইন মডেল আপলোড বাকি • কণ্ঠ: ${state.voiceGender.labelBn}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.hasLoadedModel) Color(0xFF86EFAC) else Color(0xFFFDE68A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("personal_assistant_mini_chat_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "বন্ধ করুন",
                        tint = Color.White.copy(alpha = 0.80f)
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

            // Helpful Prompt Banner when user opens Mini-Chat before uploading an offline model
            AnimatedVisibility(visible = !state.hasLoadedModel) {
                Surface(
                    color = Color(0xFF78350F).copy(alpha = 0.35f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.70f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("personal_assistant_upload_model_prompt_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "💡 অফলাইন মডেল (.gguf / .bin) এখনো আপলোড করা হয়নি! 'স্মার্ট সেটিংস' থেকে তোমার লোকাল অফলাইন মডেল (সর্বোচ্চ ৫০০ MB) আপলোড করে নাও।",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFDE68A)
                        )
                        Surface(
                            color = OnlineCobalt,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clickable(onClick = onOpenSmartSettings)
                                .testTag("personal_assistant_open_smart_settings_btn")
                        ) {
                            Text(
                                text = "⚙️ স্মার্ট সেটিংসে গিয়ে মডেল আপলোড করুন",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Live Speech-to-Text Listening Banner
            AnimatedVisibility(visible = state.isVoiceListening || state.voiceLiveTranscript.isNotBlank()) {
                Surface(
                    color = Color(0xFF059669).copy(alpha = 0.20f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF10B981)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = Color(0xFF86EFAC),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = state.voiceLiveTranscript.ifBlank {
                                "🎙️ শুনছি... তোমার প্রশ্নটি স্বাভাবিকভাবে বলো (${state.effectiveAssistantName} কণ্ঠে উত্তর দেবে)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Quick Master App Agent Command Suggestions (One-tap or Voice examples)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val quickCommands = listOf(
                    "🎯 ব্রহ্মাস্ত্র পরীক্ষা" to "ব্রহ্মাস্ত্র থেকে পরীক্ষা নাও",
                    "🗺️ ম্যাপ পয়েন্টিং" to "ভূগোলের ম্যাপ পয়েন্টিংয়ের পরীক্ষা নাও",
                    "📖 ইতিহাস ১৫ পাতা" to "ইতিহাসের ২য় অধ্যায়ের ১৫ নম্বর পেজে কী আছে বোঝাও"
                )
                quickCommands.forEach { (label, fullCmd) ->
                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = !state.isGenerating) {
                                onSendMessage(fullCmd)
                            }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFBAE6FD),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Persistent Conversation History List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 310.dp)
                    .testTag("personal_assistant_chat_history_list"),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.messages, key = { it.id }) { msg ->
                    val isUser = msg.role == "user"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (isUser) {
                                OnlineCobalt.copy(alpha = 0.28f)
                            } else {
                                Color(0xFF1E293B)
                            },
                            shape = RoundedCornerShape(
                                topStart = 14.dp,
                                topEnd = 14.dp,
                                bottomStart = if (isUser) 14.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 14.dp
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isUser) {
                                    OnlineCobalt.copy(alpha = 0.55f)
                                } else {
                                    Color(0xFF10B981).copy(alpha = 0.35f)
                                }
                            ),
                            modifier = Modifier.widthIn(max = 340.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (isUser) "তুমি" else state.effectiveAssistantName,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isUser) Color(0xFF93C5FD) else Color(0xFF86EFAC)
                                        )
                                        if (!isUser && msg.engineBadgeBn.isNotBlank()) {
                                            Surface(
                                                color = Color(0xFF059669).copy(alpha = 0.25f),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = msg.engineBadgeBn,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFA7F3D0),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (!isUser) {
                                        IconButton(
                                            onClick = { onSpeakMessage(msg.content) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = "কণ্ঠে শুনুন",
                                                tint = Color(0xFF86EFAC),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = msg.content,
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                if (state.isGenerating) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(4.dp)
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = Color(0xFF10B981),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${state.effectiveAssistantName} উত্তর তৈরি করছে...",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF86EFAC)
                            )
                        }
                    }
                }
            }

            // Bottom Input Row (Mic Button + Keyboard Text Field + Send Button)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        val hasMic = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasMic) {
                            onToggleVoiceInput()
                        } else {
                            recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (state.isVoiceListening) {
                                Color(0xFFDC2626)
                            } else {
                                Color(0xFF059669).copy(alpha = 0.25f)
                            }
                        )
                        .testTag("personal_assistant_mini_chat_mic_btn")
                ) {
                    Icon(
                        imageVector = if (state.isVoiceListening) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = "ভয়েস ইনপুট",
                        tint = Color.White
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "${state.effectiveAssistantName}-কে প্রশ্ন লেখো...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("personal_assistant_mini_chat_input")
                )

                IconButton(
                    onClick = {
                        val trimmed = inputText.trim()
                        if (trimmed.isNotBlank()) {
                            inputText = ""
                            onSendMessage(trimmed)
                        }
                    },
                    enabled = inputText.isNotBlank() && !state.isGenerating,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(OnlineCobalt)
                        .testTag("personal_assistant_mini_chat_send_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "পাঠান",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
