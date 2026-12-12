package com.example.ui.exam

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.media.NotebookImageHelper
import com.example.model.OnlineExamQuestionType
import com.example.model.OnlineExamStudioUiState
import com.example.model.WbbseMarkDistribution
import com.example.ui.common.rememberAsyncCachedImageBitmap
import com.example.ui.theme.CoralRedContainer
import com.example.ui.theme.CoralRedVvi
import com.example.ui.theme.DarkSlateBorder
import com.example.ui.theme.DarkSlateCard
import com.example.ui.theme.DarkSlateContainerLow
import com.example.ui.theme.DeepNavyBackground
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.OffWhiteText
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.WarmAmberContainer
import com.example.ui.theme.WarmAmberQuiz

@Composable
internal fun OnlineExamActiveRunnerView(
    state: OnlineExamStudioUiState,
    onSelectMcqOption: (String, Int) -> Unit,
    onUpdateTypedAnswer: (String, String) -> Unit,
    onAttachPhotoUri: (String, Uri) -> Unit,
    onRemovePhoto: (String) -> Unit,
    onPrevQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onSubmitExam: () -> Unit,
    onPrepareSystemPicker: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val questions = state.questions
    if (questions.isEmpty()) return

    val safeIndex = state.currentQuestionIndex.coerceIn(0, questions.lastIndex)
    val currentQuestion = questions[safeIndex]
    var showSubmitConfirm by remember { mutableStateOf(false) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingPhotoQuestionId by remember { mutableStateOf<String?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = tempCameraUri
        val qId = pendingPhotoQuestionId
        if (success && uri != null && qId != null) {
            onAttachPhotoUri(qId, uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val qId = pendingPhotoQuestionId
        if (granted && qId != null) {
            onPrepareSystemPicker()
            val uri = NotebookImageHelper.createTempCameraImageUri(context)
            tempCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            onShowToast("ক্যামেরার অনুমতি দেওয়া হয়নি। গ্যালারি থেকে খাতার ছবি আপলোড করতে পারো।")
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val qId = pendingPhotoQuestionId
        if (uri != null && qId != null) {
            onAttachPhotoUri(qId, uri)
        }
    }

    fun launchCameraFor(questionId: String) {
        pendingPhotoQuestionId = questionId
        val hasCamera = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCamera) {
            onPrepareSystemPicker()
            val uri = NotebookImageHelper.createTempCameraImageUri(context)
            tempCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun launchGalleryFor(questionId: String) {
        pendingPhotoQuestionId = questionId
        onPrepareSystemPicker()
        galleryPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Horizontal Question Number Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSlateContainerLow)
        ) {
            itemsIndexed(questions, key = { _, q -> q.id }) { idx, q ->
                val isCurrent = idx == safeIndex
                val isAnswered = when (q.type) {
                    OnlineExamQuestionType.MCQ -> state.mcqAnswers.containsKey(q.id)
                    OnlineExamQuestionType.SAQ,
                    OnlineExamQuestionType.ANALYTICAL,
                    OnlineExamQuestionType.LAQ ->
                        !state.typedAnswers[q.id].isNullOrBlank() || !state.attachedPhotoPaths[q.id].isNullOrBlank()
                }
                val bg = when {
                    isCurrent -> WarmAmberQuiz
                    isAnswered -> EmeraldGreenContainer
                    else -> DarkSlateCard
                }
                val fg = when {
                    isCurrent -> DeepNavyBackground
                    isAnswered -> EmeraldGreenProgress
                    else -> MutedSlateText
                }
                Surface(
                    onClick = { onJumpToQuestion(idx) },
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    border = BorderStroke(
                        1.dp,
                        if (isCurrent) WarmAmberQuiz else if (isAnswered) EmeraldGreenProgress.copy(alpha = 0.6f) else DarkSlateBorder
                    ),
                    modifier = Modifier.testTag("online_exam_q_pill_${idx + 1}")
                ) {
                    Text(
                        text = "${idx + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = fg,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Question & Answer Workspace
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "q_card_${currentQuestion.id}") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                    border = BorderStroke(1.2.dp, RoyalBlueStudy.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = RoyalBlueContainer
                            ) {
                                Text(
                                    text = "প্রশ্ন ${currentQuestion.number} / ${questions.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OffWhiteText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = WarmAmberContainer
                            ) {
                                Text(
                                    text = "${currentQuestion.marks} নম্বর",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = WarmAmberQuiz,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (currentQuestion.chapterName.isNotBlank()) {
                            Text(
                                text = "অধ্যায়: ${currentQuestion.chapterName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlateText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = currentQuestion.questionText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OffWhiteText
                        )
                    }
                }
            }

            if (currentQuestion.type == OnlineExamQuestionType.MCQ) {
                val selectedIdx = state.mcqAnswers[currentQuestion.id]
                val optionLetters = listOf("A", "B", "C", "D")
                itemsIndexed(currentQuestion.options, key = { idx, _ -> "${currentQuestion.id}_opt_$idx" }) { optIdx, optText ->
                    val isSelected = selectedIdx == optIdx
                    Surface(
                        onClick = { onSelectMcqOption(currentQuestion.id, optIdx) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) RoyalBlueContainer else DarkSlateCard,
                        border = BorderStroke(
                            width = if (isSelected) 1.8.dp else 1.dp,
                            color = if (isSelected) RoyalBlueStudy else DarkSlateBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("online_exam_mcq_opt_$optIdx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) RoyalBlueStudy else DarkSlateContainerLow
                            ) {
                                Text(
                                    text = optionLetters.getOrElse(optIdx) { "${optIdx + 1}" },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OffWhiteText,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                            Text(
                                text = optText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = OffWhiteText,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                // SAQ & LAQ: Text Answer Box + Camera & Gallery Handwritten Image Upload per Question
                item(key = "subj_input_${currentQuestion.id}") {
                    val typedVal = state.typedAnswers[currentQuestion.id].orEmpty()
                    val photoPath = state.attachedPhotoPaths[currentQuestion.id]

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                        border = BorderStroke(1.dp, DarkSlateBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "তোমার উত্তর লেখো অথবা খাতার ছবি আপলোড করো",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreenProgress
                            )

                            OutlinedTextField(
                                value = typedVal,
                                onValueChange = { onUpdateTypedAnswer(currentQuestion.id, it) },
                                minLines = when (currentQuestion.type) {
                                    OnlineExamQuestionType.LAQ -> 6
                                    OnlineExamQuestionType.ANALYTICAL -> 4
                                    else -> 3
                                },
                                maxLines = 12,
                                placeholder = {
                                    Text(
                                        text = when (currentQuestion.type) {
                                            OnlineExamQuestionType.LAQ,
                                            OnlineExamQuestionType.ANALYTICAL ->
                                                "এখানে বোর্ড ফরম্যাটে পয়েন্ট করে উত্তর টাইপ করো, অথবা নিচে খাতায় লিখে ক্যামেরা/গ্যালারি থেকে ছবি দাও..."
                                            else ->
                                                "সংক্ষিপ্ত উত্তর টাইপ করো বা খাতার ছবি দাও..."
                                        },
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("online_exam_typed_answer_${currentQuestion.number}")
                            )

                            // Camera & Gallery Upload Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { launchCameraFor(currentQuestion.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("online_exam_camera_btn_${currentQuestion.number}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = "Camera photo",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ক্যামেরা ছবি",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                OutlinedButton(
                                    onClick = { launchGalleryFor(currentQuestion.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("online_exam_gallery_btn_${currentQuestion.number}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoLibrary,
                                        contentDescription = "Gallery photo",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "গ্যালারি ছবি",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Attached Handwritten Answer Photo Preview
                            if (!photoPath.isNullOrBlank()) {
                                val bmp = rememberAsyncCachedImageBitmap(path = photoPath, maxSizePx = 640)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = DarkSlateContainerLow,
                                    border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "✅ খাতার ছবি যুক্ত হয়েছে (AI খাতা চেক করবে)",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldGreenProgress
                                            )
                                            IconButton(
                                                onClick = { onRemovePhoto(currentQuestion.id) },
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .testTag("online_exam_remove_photo_${currentQuestion.number}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Remove photo",
                                                    tint = CoralRedVvi,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp,
                                                contentDescription = "Attached handwritten answer",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(170.dp)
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
        }

        // Bottom Navigation & Submit Bar
        Surface(
            color = DarkSlateCard,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPrevQuestion,
                    enabled = safeIndex > 0,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("online_exam_prev_btn")
                ) {
                    Text("আগে")
                }

                if (safeIndex < questions.lastIndex) {
                    FilledTonalButton(
                        onClick = onNextQuestion,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("online_exam_next_btn")
                    ) {
                        Text("পরের প্রশ্ন →", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                Button(
                    onClick = {
                        if (state.answeredCount < questions.size) {
                            showSubmitConfirm = true
                        } else {
                            onSubmitExam()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreenProgress,
                        contentColor = Color(0xFF06281E)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("online_exam_submit_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("জমা দিন", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }

    if (showSubmitConfirm) {
        val unanswered = (questions.size - state.answeredCount).coerceAtLeast(0)
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            containerColor = DarkSlateCard,
            titleContentColor = OffWhiteText,
            textContentColor = MutedSlateText,
            title = { Text("পরীক্ষা জমা দেবে?", fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    text = "মোট ${questions.size}টি প্রশ্নের মধ্যে ${state.answeredCount}টির উত্তর দিয়েছ ($unanswered টি বাকি)। এখন জমা দিলে AI খাতা মূল্যায়ন করে ফলাফল ও ভুলের খাতায় সেভ করে দেবে।"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitConfirm = false
                        onSubmitExam()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreenProgress,
                        contentColor = Color(0xFF06281E)
                    )
                ) {
                    Text("হ্যাঁ, জমা দাও", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirm = false }) {
                    Text("ফিরে যাও", color = OffWhiteText)
                }
            }
        )
    }
}

@Composable
internal fun OnlineExamResultScorecardView(
    state: OnlineExamStudioUiState,
    onGenerateAnotherUniquePaper: () -> Unit,
    onChangeSubject: () -> Unit
) {
    val report = state.resultReport ?: return
    val questionsById = remember(state.questions) { state.questions.associateBy { it.id } }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("online_exam_result_list")
    ) {
        // 1. Scorecard Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                border = BorderStroke(1.2.dp, EmeraldGreenProgress.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0F172A), Color(0xFF1E3A8A))
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val spec = WbbseMarkDistribution.getSpec(report.subject, report.questionType)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${report.subject.bengaliName} • ${spec.labelBn} (${spec.marksBadgeBn})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = report.chaptersLabelBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCBD5E1),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WarmAmberQuiz
                        ) {
                            Text(
                                text = "⚡ +${report.xpAwarded} XP",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepNavyBackground,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ScoreStatPill(
                            label = "প্রাপ্ত নম্বর",
                            value = "${formatScore(report.totalObtained)} / ${formatScore(report.totalMaxMarks)}",
                            accent = EmeraldGreenProgress,
                            modifier = Modifier.weight(1f)
                        )
                        ScoreStatPill(
                            label = "সঠিকতা",
                            value = "${report.accuracyPercent}%",
                            accent = WarmAmberQuiz,
                            modifier = Modifier.weight(1f)
                        )
                        ScoreStatPill(
                            label = "সঠিক / ভুল",
                            value = "${report.correctCount} / ${report.wrongCount}",
                            accent = Color(0xFF93C5FD),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = report.overallVerdictBn,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldGreenContainer.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = "✓ ফলাফল ট্যাবে সেভ হয়েছে",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreenProgress,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        if (report.wrongCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CoralRedContainer.copy(alpha = 0.85f)
                            ) {
                                Text(
                                    text = "✓ ${report.wrongCount}টি ভুলের খাতায় যুক্ত",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CoralRedVvi,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Action Buttons (Generate Another 100% Unique Paper / Change Config)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onGenerateAnotherUniquePaper,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalBlueStudy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("online_exam_generate_fresh_again_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("নতুন ইউনিক পরীক্ষা", fontWeight = FontWeight.Bold, maxLines = 1)
                }

                OutlinedButton(
                    onClick = onChangeSubject,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("online_exam_back_to_config_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("সেটিংস বদলাও", maxLines = 1)
                }
            }
        }

        // 3. Detailed Question-by-Question Review
        item {
            Text(
                text = "প্রশ্নভিত্তিক মূল্যায়ন, ভুল সংশোধন ও মডেল উত্তর",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = OffWhiteText
            )
        }

        itemsIndexed(report.questionResults, key = { _, item -> item.questionId }) { _, eval ->
            val q = questionsById[eval.questionId]
            val accent = if (eval.isCorrect) EmeraldGreenProgress else CoralRedVvi
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (eval.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "প্রশ্ন ${eval.questionNumber}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "${formatScore(eval.obtainedMarks)} / ${formatScore(eval.maxMarks)} নম্বর",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (q != null) {
                        Text(
                            text = q.questionText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = OffWhiteText
                        )

                        // MCQ option green/red highlight
                        if (q.type == OnlineExamQuestionType.MCQ && q.options.isNotEmpty()) {
                            val picked = state.mcqAnswers[q.id]
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                q.options.forEachIndexed { idx, opt ->
                                    val isRight = idx == q.correctOptionIndex
                                    val isWrongPicked = picked == idx && !isRight
                                    val bgColor = when {
                                        isRight -> EmeraldGreenContainer.copy(alpha = 0.75f)
                                        isWrongPicked -> CoralRedContainer.copy(alpha = 0.75f)
                                        else -> DarkSlateContainerLow
                                    }
                                    val textColor = when {
                                        isRight -> EmeraldGreenProgress
                                        isWrongPicked -> CoralRedVvi
                                        else -> MutedSlateText
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = bgColor,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "${if (isRight) "✓ " else if (isWrongPicked) "✗ " else "• "}$opt",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (isRight || isWrongPicked) FontWeight.Bold else FontWeight.Normal,
                                            color = textColor,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = DarkSlateBorder)

                    Text(
                        text = if (eval.isCorrect) "✅ মূল্যায়ন: ${eval.mistakeSummaryBn}" else "⚠️ ভুল / ঘাটতি: ${eval.mistakeSummaryBn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (eval.isCorrect) EmeraldGreenProgress else CoralRedVvi
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkSlateContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "📘 আদর্শ মডেল উত্তর / ব্যাখ্যা:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = WarmAmberQuiz
                            )
                            Text(
                                text = eval.modelAnswerBn,
                                style = MaterialTheme.typography.bodySmall,
                                color = OffWhiteText
                            )
                            if (eval.feedbackBn.isNotBlank() && eval.feedbackBn != eval.modelAnswerBn) {
                                Text(
                                    text = "💡 টিপ: ${eval.feedbackBn}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlateText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.08f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1),
                maxLines = 1
            )
        }
    }
}

private fun formatScore(value: Float): String {
    return if (value % 1f == 0f) value.toInt().toString() else String.format("%.1f", value)
}
