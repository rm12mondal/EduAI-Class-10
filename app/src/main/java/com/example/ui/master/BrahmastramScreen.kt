package com.example.ui.master

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BrahmastramGenerateType
import com.example.model.BrahmastramStep
import com.example.model.BrahmastramTrack
import com.example.model.BrahmastramUiState
import com.example.model.InferenceMode
import com.example.model.SectionChatUiState
import com.example.ui.chat.SectionChatPanel
import com.example.ui.common.PixelArtToolIcon
import com.example.ui.common.PixelToolIcon
import com.example.ui.theme.CoralRedVvi
import com.example.ui.theme.DarkSlateElevated
import com.example.ui.theme.DeepNavyBackground
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.SageOffline
import com.example.ui.theme.WarmAmberQuiz
import com.example.ui.theme.isDarkSurfaceTheme
import com.example.ui.theme.splitFormulaLines
import java.util.Locale

/**
 * Feature #4: "ব্রহ্মাস্ত্র (Sure-Shot সাজেশন ও পরীক্ষা)"
 *   Tab 1: ১. শিওর-শট নোটস (All 12 Madhyamik subjects/sections + TTS + PDF + Generate 10–60)
 *   Tab 2: ২. ব্রহ্মাস্ত্র প্রশ্নপত্র (MCQ, SAQ & Subject-Authentic LAQ + Photo Upload)
 *   Tab 3: ৩. লাল-কালি ফলাফল (Strict WBBSE Head Examiner Red-Pen Grading + Exam Vault Auto-Save)
 */
@Composable
fun BrahmastramScreen(
    state: BrahmastramUiState,
    chatState: SectionChatUiState,
    inferenceMode: InferenceMode,
    speakingMessageId: Long?,
    voiceInjectedText: String?,
    onSelectTrack: (BrahmastramTrack) -> Unit,
    onSwitchStep: (BrahmastramStep) -> Unit,
    onRegenerateNotes: () -> Unit,
    onGenerateCustomSet: (BrahmastramGenerateType, Int) -> Unit,
    onToggleNoteCompleted: (String) -> Unit,
    onToggleSpeak: (Long, String) -> Unit,
    onExportNotesPdf: (String, String, String) -> Unit,
    onStartTimedExam: () -> Unit,
    onSelectMcqOption: (String, Int) -> Unit,
    onUpdateTypedAnswer: (String, String) -> Unit,
    onAttachPhoto: (String, Uri) -> Unit,
    onRemovePhoto: (String) -> Unit,
    onSubmitExam: () -> Unit,
    onBackToNotes: () -> Unit,
    onOpenExamVault: () -> Unit,
    onSendChatMessage: (String) -> Unit,
    onAttachChatPhoto: (Uri) -> Unit,
    onClearChatPendingPhoto: () -> Unit,
    onClearChat: () -> Unit,
    onDismissChatError: () -> Unit,
    onConsumeVoiceInjectedText: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showChatView by remember { mutableStateOf(false) }
    var showGenerateModal by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showGenerateModal -> showGenerateModal = false
            showChatView -> showChatView = false
            state.currentStep != BrahmastramStep.NOTES -> onBackToNotes()
            else -> onClose()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // Coral-Red / Deep-Navy Top Header + Clickable 3-Tab Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(DeepNavyBackground, Color(0xFF7F1D1D), CoralRedVvi)
                        )
                    )
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                when {
                                    showChatView -> showChatView = false
                                    state.currentStep != BrahmastramStep.NOTES -> onBackToNotes()
                                    else -> onClose()
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("brahmastram_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        PixelArtToolIcon(
                            tool = PixelToolIcon.BRAHMASTRAM_VVI,
                            contentDescription = "Brahmastram",
                            size = 26.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ব্রহ্মাস্ত্র (Sure-Shot সাজেশন ও পরীক্ষা)",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = state.sourceBadge.ifBlank { "পড়ো → শোনো → ব্রহ্মাস্ত্র প্রশ্নপত্রে পরীক্ষা দাও" },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (state.currentStep == BrahmastramStep.EXAM && !showChatView) {
                            val min = state.remainingSeconds / 60
                            val sec = state.remainingSeconds % 60
                            Surface(
                                color = Color(0xFFFFD54F).copy(alpha = 0.25f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(16.dp))
                                    Text(
                                        text = String.format(Locale.US, "%02d:%02d", min, sec),
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                        color = Color(0xFFFFD54F),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else {
                            Surface(
                                onClick = { showChatView = !showChatView },
                                color = if (showChatView) Color(0xFFFFD54F) else Color.White.copy(alpha = 0.20f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("brahmastram_toggle_chat_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (showChatView) Icons.Rounded.MenuBook else Icons.Rounded.Chat,
                                        contentDescription = if (showChatView) "Notes View" else "Brahmastram Chat",
                                        tint = if (showChatView) Color(0xFF3E0A49) else Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (showChatView) "নোটস" else "চ্যাট (${chatState.messages.size})",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (showChatView) Color(0xFF3E0A49) else Color.White
                                    )
                                }
                            }
                        }
                    }

                    // 3 Fully Clickable, Non-Truncating Top Tabs (Horizontal Scroll + Clean Wrapping)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BrahmastramStep.entries.forEach { step ->
                            val active = !showChatView && state.currentStep == step
                            Surface(
                                onClick = {
                                    showChatView = false
                                    onSwitchStep(step)
                                },
                                color = if (active) Color(0xFFFFD54F) else Color.White.copy(alpha = 0.18f),
                                border = if (active) BorderStroke(1.2.dp, Color.White) else BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("brahmastram_tab_${step.name.lowercase()}")
                            ) {
                                Text(
                                    text = step.titleBn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color(0xFF3E0A49) else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (showChatView) {
                val starterPrompts = remember(state.selectedTrack) {
                    val s = state.selectedTrack.pillLabelBn
                    listOf(
                        "$s বিষয়ের ব্রহ্মাস্ত্র শিওর-শট নোটস থেকে সবচেয়ে গুরুত্বপূর্ণ প্রশ্নটা বুঝিয়ে দাও।",
                        "$s বিষয়ের কোন সূত্র বা পয়েন্টগুলো মাধ্যমিকে একদম বাদ দেওয়া যাবে না?",
                        "$s-এর একটি ব্রহ্মাস্ত্র সাজেশন উত্তর টপারের খাতার মতো পয়েন্ট করে সাজিয়ে দাও।"
                    )
                }
                SectionChatPanel(
                    state = chatState,
                    inferenceMode = inferenceMode,
                    speakingMessageId = speakingMessageId,
                    accentColor = RoyalBlueStudy,
                    starterPrompts = starterPrompts,
                    onSendMessage = onSendChatMessage,
                    onAttachPhotoUri = onAttachChatPhoto,
                    onClearPendingPhoto = onClearChatPendingPhoto,
                    onClearChat = onClearChat,
                    onToggleSpeak = onToggleSpeak,
                    onShowToast = onShowSnackbar,
                    onDismissError = onDismissChatError,
                    voiceInjectedText = voiceInjectedText,
                    onConsumeVoiceInjectedText = onConsumeVoiceInjectedText,
                    modifier = Modifier.weight(1f)
                )
            } else {
                when (state.currentStep) {
                    BrahmastramStep.NOTES -> BrahmastramNotesStep(
                        state = state,
                        speakingMessageId = speakingMessageId,
                        onSelectTrack = onSelectTrack,
                        onRegenerateNotes = onRegenerateNotes,
                        onOpenGenerateModal = { showGenerateModal = true },
                        onToggleNoteCompleted = onToggleNoteCompleted,
                        onToggleSpeak = onToggleSpeak,
                        onExportNotesPdf = onExportNotesPdf,
                        onStartTimedExam = onStartTimedExam,
                        modifier = Modifier.weight(1f)
                    )

                    BrahmastramStep.EXAM -> BrahmastramExamStep(
                        state = state,
                        onSelectMcqOption = onSelectMcqOption,
                        onUpdateTypedAnswer = onUpdateTypedAnswer,
                        onAttachPhoto = onAttachPhoto,
                        onRemovePhoto = onRemovePhoto,
                        onOpenGenerateModal = { showGenerateModal = true },
                        onSubmitExam = onSubmitExam,
                        onShowSnackbar = onShowSnackbar,
                        modifier = Modifier.weight(1f)
                    )

                    BrahmastramStep.RESULT -> BrahmastramResultStep(
                        state = state,
                        onBackToNotes = onBackToNotes,
                        onRetakeExam = { onSwitchStep(BrahmastramStep.EXAM) },
                        onOpenExamVault = onOpenExamVault,
                        onExportReportPdf = onExportNotesPdf,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showGenerateModal) {
        BrahmastramGenerateModal(
            track = state.selectedTrack,
            inferenceMode = inferenceMode,
            onDismiss = { showGenerateModal = false },
            onConfirm = { genType, count ->
                showGenerateModal = false
                onGenerateCustomSet(genType, count)
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BrahmastramNotesStep(
    state: BrahmastramUiState,
    speakingMessageId: Long?,
    onSelectTrack: (BrahmastramTrack) -> Unit,
    onRegenerateNotes: () -> Unit,
    onOpenGenerateModal: () -> Unit,
    onToggleNoteCompleted: (String) -> Unit,
    onToggleSpeak: (Long, String) -> Unit,
    onExportNotesPdf: (String, String, String) -> Unit,
    onStartTimedExam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isDarkSurfaceTheme()
    val completedCount = state.notes.count { it.isCompleted }
    val progress = if (state.notes.isEmpty()) 0f else completedCount.toFloat() / state.notes.size.toFloat()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // All 12 Madhyamik Subjects & Scoring Sections Strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BrahmastramTrack.entries, key = { it.id }) { track ->
                    val selected = track == state.selectedTrack
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectTrack(track) },
                        leadingIcon = {
                            Icon(
                                imageVector = track.icon,
                                contentDescription = null,
                                tint = if (selected) Color.White else track.accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = {
                            Text(
                                text = track.pillLabelBn,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = track.accentColor,
                            selectedLabelColor = Color.White,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("brahmastram_track_${track.id}")
                    )
                }
            }
        }

        // Progress + Action Bar: Exam + Generate (MCQ / SAQ / বড় প্রশ্ন) + PDF
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, CoralRedVvi.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "পড়া সম্পন্ন: $completedCount / ${state.notes.size}টি শিওর-শট নোট",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = state.selectedTrack.focusHintBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onRegenerateNotes,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = "Refresh Brahmastram",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        color = EmeraldGreenProgress,
                        trackColor = DarkSlateElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onStartTimedExam,
                            enabled = (state.notes.isNotEmpty() || state.examQuestions.isNotEmpty()) && !state.isGenerating,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmAmberQuiz,
                                contentColor = DeepNavyBackground,
                                disabledContainerColor = WarmAmberQuiz.copy(alpha = 0.40f),
                                disabledContentColor = DeepNavyBackground.copy(alpha = 0.72f)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("start_brahmastram_exam_button")
                        ) {
                            PixelArtToolIcon(tool = PixelToolIcon.EXAMS_QUIZ, contentDescription = null, size = 18.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ব্রহ্মাস্ত্র পরীক্ষা দাও",
                                color = DeepNavyBackground,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = onOpenGenerateModal,
                            enabled = !state.isGenerating,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OnlineCobalt,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("brahmastram_generate_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "✨ জেনারেট করো (MCQ / SAQ / বড় প্রশ্ন)",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                val fullText = state.notes.joinToString("\n\n════════════════════\n\n") { n ->
                                    val formulasFormatted = splitFormulaLines(n.keyFormulaOrFact)
                                        .joinToString("\n") { "• $it" }
                                    "■ ${n.title} (${n.chapter} • ${n.marksWeight} নম্বর • ${n.pyqBadge})\n${n.sureShotNoteBn}\n📌 মূল সূত্র/তথ্য:\n$formulasFormatted\n\n${n.topperWritingStructureBn}"
                                }
                                onExportNotesPdf(
                                    "ব্রহ্মাস্ত্র_${state.selectedTrack.pillLabelBn}_সাজেশন",
                                    "ব্রহ্মাস্ত্র শিওর-শট সাজেশন — ${state.selectedTrack.pillLabelBn}",
                                    fullText
                                )
                            },
                            enabled = state.notes.isNotEmpty(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("export_brahmastram_pdf_button")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDF তৈরি", maxLines = 1)
                        }
                    }
                }
            }
        }

        if (state.isGenerating) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("${state.selectedTrack.pillLabelBn} ব্রহ্মাস্ত্র শিওর-শট নোটস তৈরি হচ্ছে…")
                }
            }
        } else {
            itemsIndexed(state.notes, key = { _, n -> n.id }) { idx, note ->
                var showTopperTab by remember(note.id) { mutableStateOf(false) }
                val ttsId = 91_000L + idx
                val isSpeaking = speakingMessageId == ttsId

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (note.isCompleted) {
                            SageOffline.copy(alpha = 0.08f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (note.isCompleted) SageOffline.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Checkbox(
                                    checked = note.isCompleted,
                                    onCheckedChange = { onToggleNoteCompleted(note.id) }
                                )
                                Column {
                                    Text(
                                        text = "${idx + 1}. ${note.title}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        color = CoralRedVvi.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, CoralRedVvi.copy(alpha = 0.55f)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.padding(top = 3.dp)
                                    ) {
                                        Text(
                                            text = "VVI • ${note.chapter} • ${note.marksWeight} নম্বর • ${note.pyqBadge}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CoralRedVvi,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = {
                                    onToggleSpeak(ttsId, "${note.title}। ${note.sureShotNoteBn}। মূল তথ্য: ${note.keyFormulaOrFact}")
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Listen Note",
                                    tint = if (isSpeaking) CoralRedVvi else RoyalBlueStudy
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !showTopperTab,
                                onClick = { showTopperTab = false },
                                label = { Text("শিওর-শট নোটস", fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CoralRedVvi,
                                    selectedLabelColor = Color.White,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                            FilterChip(
                                selected = showTopperTab,
                                onClick = { showTopperTab = true },
                                label = { Text("🏆 টপারের খাতায় যেভাবে লিখবে", fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = WarmAmberQuiz,
                                    selectedLabelColor = DeepNavyBackground,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }

                        Text(
                            text = if (showTopperTab) note.topperWritingStructureBn else note.sureShotNoteBn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        val formulaLines = remember(note.keyFormulaOrFact) {
                            splitFormulaLines(note.keyFormulaOrFact)
                        }
                        if (formulaLines.isNotEmpty()) {
                            Surface(
                                color = OnlineCobalt.copy(alpha = if (isDark) 0.22f else 0.1f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "📌 মূল সূত্র / তথ্য:",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color(0xFFBBDEFB) else OnlineCobalt
                                    )
                                    formulaLines.forEach { line ->
                                        Text(
                                            text = if (formulaLines.size > 1) "• $line" else line,
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isDark) Color.White else OnlineCobalt
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
