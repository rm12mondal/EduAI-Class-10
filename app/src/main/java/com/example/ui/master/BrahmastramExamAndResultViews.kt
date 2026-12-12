package com.example.ui.master

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.media.NotebookImageHelper
import com.example.model.BrahmastramGenerateType
import com.example.model.BrahmastramTrack
import com.example.model.BrahmastramUiState
import com.example.model.InferenceMode
import com.example.model.OnlineExamQuestionType
import com.example.ui.common.rememberAsyncCachedImageBitmap
import com.example.ui.theme.CoralRedVvi
import com.example.ui.theme.DeepNavyBackground
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.SageOffline
import com.example.ui.theme.WarmAmberQuiz
import com.example.ui.theme.isDarkSurfaceTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BrahmastramGenerateModal(
    track: BrahmastramTrack,
    inferenceMode: InferenceMode,
    onDismiss: () -> Unit,
    onConfirm: (BrahmastramGenerateType, Int) -> Unit
) {
    var selectedType by remember { mutableStateOf(BrahmastramGenerateType.MIXED_PAPER) }
    var selectedCount by remember { mutableIntStateOf(20) }
    val countChoices = listOf(
        10 to "১০টি",
        20 to "২০টি",
        30 to "৩০টি",
        40 to "৪০টি",
        50 to "৫০টি",
        60 to "৬০টি"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "✨ জেনারেট প্রশ্ন ও নোটস",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${track.pillLabelBn} • ${track.focusHintBn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = track.accentColor
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = if (inferenceMode == InferenceMode.ONLINE) {
                        OnlineCobalt.copy(alpha = 0.12f)
                    } else {
                        SageOffline.copy(alpha = 0.14f)
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (inferenceMode == InferenceMode.ONLINE) {
                            "🌐 অনলাইন All-Rounder API সক্রিয় — নতুন বোর্ড প্রশ্ন ও নোটস তৈরি হয়ে ট্যাব ১ ও ২-এ লোড হবে।"
                        } else {
                            "⚡ অফলাইন ভান্ডার সক্রিয় — শাফেল করা অ-পুনরাবৃত্ত WBBSE সেট ট্যাব ১ ও ২-এ লোড হবে।"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (inferenceMode == InferenceMode.ONLINE) OnlineCobalt else SageOffline,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }

                Text(
                    text = "১. ধরন বেছে নাও:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BrahmastramGenerateType.entries.forEach { genType ->
                        val isSelected = selectedType == genType
                        Surface(
                            onClick = { selectedType = genType },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) {
                                track.accentColor.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) track.accentColor else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("brahmastram_gen_type_${genType.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedType = genType }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = genType.labelBn,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) track.accentColor else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = genType.subtitleBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "২. সংখ্যা বেছে নাও:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    countChoices.forEach { (countVal, labelBn) ->
                        val selected = selectedCount == countVal
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCount = countVal },
                            label = {
                                Text(
                                    text = labelBn,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = track.accentColor,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("brahmastram_gen_count_$countVal")
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedType, selectedCount) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = OnlineCobalt,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("brahmastram_gen_confirm_btn")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("তৈরি করো", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
internal fun BrahmastramExamStep(
    state: BrahmastramUiState,
    onSelectMcqOption: (String, Int) -> Unit,
    onUpdateTypedAnswer: (String, String) -> Unit,
    onAttachPhoto: (String, Uri) -> Unit,
    onRemovePhoto: (String) -> Unit,
    onOpenGenerateModal: () -> Unit,
    onSubmitExam: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isDarkSurfaceTheme()
    val context = LocalContext.current
    var pendingPhotoQuestionId by remember { mutableStateOf<String?>(null) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val qId = pendingPhotoQuestionId
        val uri = tempCameraUri
        if (success && qId != null && uri != null) {
            onAttachPhoto(qId, uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val qId = pendingPhotoQuestionId
        if (granted && qId != null) {
            val uri = NotebookImageHelper.createTempCameraImageUri(context)
            tempCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            onShowSnackbar("ক্যামেরার অনুমতি পাওয়া যায়নি। গ্যালারি থেকে খাতার ছবি আপলোড করো।")
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val qId = pendingPhotoQuestionId
        if (uri != null && qId != null) {
            onAttachPhoto(qId, uri)
        }
    }

    fun launchCamera(questionId: String) {
        pendingPhotoQuestionId = questionId
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = NotebookImageHelper.createTempCameraImageUri(context)
            tempCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun launchGallery(questionId: String) {
        pendingPhotoQuestionId = questionId
        galleryPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    if (state.isGenerating || state.isEvaluatingExam) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                CircularProgressIndicator(color = CoralRedVvi)
                Text(
                    text = if (state.isEvaluatingExam) {
                        "✒️ প্রধান পরীক্ষক লাল-কালি দিয়ে উত্তরপত্র ও ছবি মূল্যায়ন করছেন…"
                    } else {
                        "✨ ${state.selectedTrack.pillLabelBn} ব্রহ্মাস্ত্র প্রশ্নপত্র তৈরি হচ্ছে…"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        return
    }

    val totalMarks = remember(state.examQuestions) { state.examQuestions.sumOf { it.marks } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF880E4F).copy(alpha = if (isDark) 0.25f else 0.09f)
                ),
                border = BorderStroke(1.dp, CoralRedVvi.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${state.selectedTrack.pillLabelBn} • ${state.examQuestions.size}টি প্রশ্ন (পূর্ণমান: $totalMarks)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "MCQ সিলেক্ট করো, SAQ/বড় প্রশ্ন টাইপ করো অথবা হাতে লেখা খাতার ছবি দাও।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = onOpenGenerateModal,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = OnlineCobalt,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("brahmastram_exam_generate_btn")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("✨ জেনারেট করো", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        itemsIndexed(state.examQuestions, key = { _, q -> q.id }) { idx, q ->
            val typeBadge = when {
                q.options.isNotEmpty() -> "MCQ"
                q.questionType == OnlineExamQuestionType.SAQ -> "SAQ"
                q.questionType == OnlineExamQuestionType.ANALYTICAL -> "বিশ্লেষণধর্মী"
                else -> "বড় প্রশ্ন (LAQ)"
            }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "প্রশ্ন ${idx + 1} • ${q.chapter}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isDark) Color(0xFF90CAF9) else OnlineCobalt,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            color = WarmAmberQuiz.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "$typeBadge • ${q.marks} নম্বর",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFFFD54F) else Color(0xFF6A1B9A),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = q.questionText,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (q.options.isNotEmpty()) {
                        val chosen = state.selectedOptions[q.id]
                        q.options.forEachIndexed { optIdx, optText ->
                            val isSelected = chosen == optIdx
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) OnlineCobalt.copy(alpha = 0.14f) else Color.Transparent,
                                border = if (isSelected) BorderStroke(1.dp, OnlineCobalt.copy(alpha = 0.6f)) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectMcqOption(q.id, optIdx) }
                                    .testTag("brahmastram_q_${idx + 1}_opt_$optIdx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { onSelectMcqOption(q.id, optIdx) }
                                    )
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = state.typedAnswers[q.id].orEmpty(),
                            onValueChange = { onUpdateTypedAnswer(q.id, it) },
                            label = {
                                Text(
                                    text = if (q.marks >= 5) {
                                        "ভূমিকা, পয়েন্ট ও উপসংহারসহ ${q.marks} নম্বরের উত্তর লেখো…"
                                    } else {
                                        "তোমার উত্তর এখানে লেখো (সূত্র, একক ও মূল পয়েন্টসহ)…"
                                    }
                                )
                            },
                            minLines = if (q.marks >= 5) 4 else 2,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("brahmastram_typed_q_${idx + 1}")
                        )

                        // Handwritten Answer Sheet Photo Upload (Camera + Zero-Permission Gallery Photo Picker)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { launchCamera(q.id) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("brahmastram_cam_q_${idx + 1}")
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = "Camera photo", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("📷 খাতার ছবি", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = { launchGallery(q.id) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("brahmastram_gal_q_${idx + 1}")
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Gallery photo", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("🖼️ গ্যালারি ছবি", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        val photoPath = state.attachedPhotoPaths[q.id]
                        if (!photoPath.isNullOrBlank()) {
                            val bmp = rememberAsyncCachedImageBitmap(path = photoPath, maxSizePx = 640)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldGreenProgress.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "✅ হাতে লেখা খাতার ছবি সংযুক্ত হয়েছে",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldGreenProgress
                                        )
                                        IconButton(
                                            onClick = { onRemovePhoto(q.id) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                Icons.Rounded.Close,
                                                contentDescription = "Remove attached photo",
                                                tint = CoralRedVvi
                                            )
                                        }
                                    }
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = "Uploaded handwritten answer photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(150.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onSubmitExam,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFAD1457),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("submit_brahmastram_exam_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "উত্তরপত্র জমা দাও ও লাল-কালি মূল্যায়ন দেখো",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
internal fun BrahmastramResultStep(
    state: BrahmastramUiState,
    onBackToNotes: () -> Unit,
    onRetakeExam: () -> Unit,
    onOpenExamVault: () -> Unit,
    onExportReportPdf: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isDarkSurfaceTheme()
    val report = state.latestReport
    if (report == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, CoralRedVvi.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "✒️ লাল-কালি মূল্যায়ন ফলাফল",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "এখনও কোনো ব্রহ্মাস্ত্র পরীক্ষা জমা দেওয়া হয়নি। প্রথমে ‘২. ব্রহ্মাস্ত্র প্রশ্নপত্র’ থেকে উত্তর দাও — জমা দেওয়ার সাথে সাথেই লাল-কালির ফলাফল ও ১০০/১০০ আদর্শ উত্তর এখানে দেখাবে!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onRetakeExam,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarmAmberQuiz,
                            contentColor = DeepNavyBackground
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("brahmastram_empty_result_start_btn")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ব্রহ্মাস্ত্র প্রশ্নপত্রে যাও", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val redAccent = if (isDark) Color(0xFFFF9E96) else Color(0xFFC62828)
    val greenAccent = if (isDark) Color(0xFF81DFB5) else SageOffline
    val blueAccent = if (isDark) Color(0xFF90CAF9) else OnlineCobalt
    val isTopperReady = report.accuracyPercent >= 80

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Strict WBBSE Head Examiner Red-Pen Evaluation Summary Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF880E4F).copy(alpha = if (isDark) 0.26f else 0.10f)
                ),
                border = BorderStroke(1.3.dp, Color(0xFFAD1457).copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✒️ WBBSE হেড এক্সামিনার লাল-কালি মূল্যায়ন",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = redAccent
                        )
                        Surface(
                            color = if (isTopperReady) greenAccent.copy(alpha = 0.20f) else WarmAmberQuiz.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, if (isTopperReady) greenAccent else WarmAmberQuiz)
                        ) {
                            Text(
                                text = report.verdictBadgeBn,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isTopperReady) greenAccent else if (isDark) Color(0xFFFFD54F) else Color(0xFF6D4C00),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "স্কোর: ${report.obtainedMarks} / ${report.maxMarks} (${report.accuracyPercent}%)",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFFFFC1E3) else Color(0xFF880E4F)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = greenAccent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "✅ সঠিক: ${report.correctCount}টি",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = greenAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        Surface(
                            color = redAccent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "❌ ভুল/সংশোধন: ${report.wrongCount}টি",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = redAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Text(
                        text = report.redPenSummaryBn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Surface(
                        color = OnlineCobalt.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "📊 এই পরীক্ষার সম্পূর্ণ রেকর্ড ‘আমার পরীক্ষার ইতিহাস ও ভল্ট’-এ স্বয়ংক্রিয়ভাবে সেভ হয়েছে। (${report.evaluatorSourceBadge})",
                            style = MaterialTheme.typography.labelSmall,
                            color = blueAccent,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }

                    if (report.trapAlertsCount > 0) {
                        Surface(
                            color = Color(0xFFC62828).copy(alpha = if (isDark) 0.28f else 0.14f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = redAccent)
                                Text(
                                    text = "🚨 লাল-কালি ও ট্র্যাপ অ্যালার্ট: এই পত্রে ${report.trapAlertsCount}টি নেতিবাচক ট্র্যাপ প্রশ্ন ছিল!",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = redAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBackToNotes,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Text("নোটসে ফিরুন", maxLines = 1)
                        }
                        Button(
                            onClick = onRetakeExam,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFAD1457),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Text("আবার পরীক্ষা", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onOpenExamVault,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("brahmastram_open_vault_btn")
                        ) {
                            Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("📊 পরীক্ষার ভল্ট দেখো", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        FilledTonalButton(
                            onClick = {
                                val body = buildString {
                                    appendLine("প্রাপ্ত নম্বর: ${report.obtainedMarks}/${report.maxMarks} (${report.accuracyPercent}%)")
                                    appendLine("রায়: ${report.verdictBadgeBn} | সঠিক: ${report.correctCount}টি | ভুল: ${report.wrongCount}টি")
                                    appendLine(report.redPenSummaryBn)
                                    appendLine()
                                    report.gradedItems.forEachIndexed { i, it ->
                                        appendLine("${i + 1}. ${it.question.questionText} [${it.obtainedMarks}/${it.maxMarks}]")
                                        it.redPenDeductions.forEach { d -> appendLine("   $d") }
                                        it.unitOrGrammarAudit.forEach { u -> appendLine("   $u") }
                                        appendLine("   🏆 ১০০/১০০ আদর্শ উত্তর: ${it.topperModelAnswerBn}")
                                        appendLine()
                                    }
                                }
                                onExportReportPdf(
                                    "ব্রহ্মাস্ত্র_ফলাফল_${report.track.pillLabelBn}",
                                    "ব্রহ্মাস্ত্র লাল-কালি মূল্যায়ন রিপোর্ট — ${report.track.pillLabelBn}",
                                    body
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PDF রিপোর্ট", maxLines = 1)
                        }
                    }
                }
            }
        }

        itemsIndexed(report.gradedItems, key = { _, it -> it.question.id }) { idx, item ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (item.isCorrect) greenAccent.copy(alpha = 0.55f) else redAccent.copy(alpha = 0.55f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${if (item.isCorrect) "✅" else "❌"} প্রশ্ন ${idx + 1} (${item.question.chapter})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${item.obtainedMarks}/${item.maxMarks}",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                            color = if (item.isCorrect) greenAccent else redAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = item.question.questionText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (item.question.trapKeywords.isNotEmpty()) {
                        Surface(
                            color = if (isDark) Color(0xFFC62828).copy(alpha = 0.25f) else Color(0xFFFFEBEE),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "🚨 প্রশ্ন ট্র্যাপ শব্দ: ${item.question.trapKeywords.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = redAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Exact Red-Pen Mistake Analysis
                    Surface(
                        color = Color(0xFFC62828).copy(alpha = if (isDark) 0.18f else 0.07f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "✒️ লাল-কালি মন্তব্য ও ভুলের বিশ্লেষণ:",
                                style = MaterialTheme.typography.labelSmall,
                                color = redAccent,
                                fontWeight = FontWeight.Bold
                            )
                            item.redPenDeductions.forEach { d ->
                                Text(
                                    text = d,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            item.unitOrGrammarAudit.forEach { u ->
                                Text(
                                    text = u,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = blueAccent
                                )
                            }
                        }
                    }

                    // How to write a 100/100 Model Answer
                    Surface(
                        color = EmeraldGreenProgress.copy(alpha = if (isDark) 0.16f else 0.09f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "🏆 ১০০/১০০ পাওয়ার মতো আদর্শ উত্তর যেভাবে লিখবে:",
                                style = MaterialTheme.typography.labelSmall,
                                color = greenAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item.topperModelAnswerBn.ifBlank { item.question.modelAnswer },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
