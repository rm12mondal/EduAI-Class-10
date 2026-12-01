package com.example.ui.exam

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HighlightOff
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.media.NotebookImageHelper
import com.example.model.InferenceMode
import com.example.model.TenYearsExamUiState
import com.example.model.TenYearsItemEvaluation
import com.example.model.TenYearsPaperContent
import com.example.model.TenYearsPaperSlot
import com.example.model.TenYearsQuestionItem
import com.example.model.TenYearsQuestionKind
import com.example.model.TenYearsStage
import com.example.model.TenYearsTestResult
import com.example.model.WbbseSubject
import com.example.ui.common.PixelArtSubjectIcon
import com.example.ui.common.rememberAsyncCachedImageBitmap
import com.example.ui.theme.CoralRedVvi
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.SageOffline
import com.example.ui.theme.TerracottaAccent
import com.example.ui.theme.WarmAmberQuiz
import java.util.Locale

@Composable
fun TenYearsExamScreen(
    state: TenYearsExamUiState,
    inferenceMode: InferenceMode,
    onBack: () -> Unit,
    onSelectSubject: (WbbseSubject) -> Unit,
    onSelectSlot: (TenYearsPaperSlot) -> Unit,
    onToggleShowAnswers: () -> Unit,
    onGenerateOnlineFreshSet: () -> Unit,
    onStartTimedTest: () -> Unit,
    onToggleTimerPause: () -> Unit,
    onSelectMcqOption: (String, Int) -> Unit,
    onUpdateTypedAnswer: (String, String) -> Unit,
    onAttachPhotoUri: (String, Uri) -> Unit,
    onClearPhoto: (String) -> Unit,
    onSubmitTest: () -> Unit,
    onOpenReportCard: () -> Unit,
    onPrepareSystemPicker: () -> Unit,
    onDismissError: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val cameraDeniedMsg = stringResource(R.string.camera_permission_denied)
    var activePhotoQuestionId by remember { mutableStateOf<String?>(null) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = tempCameraUri
        val qId = activePhotoQuestionId
        if (success && uri != null && !qId.isNullOrBlank()) {
            onAttachPhotoUri(qId, uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onPrepareSystemPicker()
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
        val qId = activePhotoQuestionId
        if (uri != null && !qId.isNullOrBlank()) {
            onAttachPhotoUri(qId, uri)
        }
    }

    fun launchCameraFor(qId: String) {
        activePhotoQuestionId = qId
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

    fun launchGalleryFor(qId: String) {
        activePhotoQuestionId = qId
        onPrepareSystemPicker()
        galleryPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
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
                .widthIn(max = 720.dp)
        ) {
            // Top Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ten_years_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "ফিরে যাও"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ten Years Exam",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when (state.stage) {
                                TenYearsStage.READ_REVISE -> "বিগত ১০ বছরের বোর্ড প্রশ্ন (২০১৭–২০২৬) ও টেস্ট পেপার"
                                TenYearsStage.TIMED_TEST -> "${state.selectedSubject.bengaliName} • ${state.selectedSlot.shortChipBn} টাইমড পরীক্ষা"
                                TenYearsStage.TEST_RESULT -> "${state.selectedSubject.bengaliName} • পরীক্ষার রিপোর্ট"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (state.stage == TenYearsStage.TIMED_TEST) {
                        val timerAccent = if (state.remainingSeconds <= 180) CoralRedVvi else WarmAmberQuiz
                        Surface(
                            onClick = onToggleTimerPause,
                            shape = RoundedCornerShape(12.dp),
                            color = timerAccent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, timerAccent.copy(alpha = 0.50f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ten_years_timer_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (state.isTimerPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                    contentDescription = if (state.isTimerPaused) "চালু করো" else "বিরতি",
                                    tint = timerAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = formatMinSec(state.remainingSeconds),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = timerAccent
                                )
                            }
                        }
                    }
                }
            }

            // Error banner
            state.errorMessage?.let { err ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismissError, modifier = Modifier.size(30.dp)) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "বন্ধ করো",
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            when (state.stage) {
                TenYearsStage.READ_REVISE -> TenYearsReadReviseStage(
                    state = state,
                    inferenceMode = inferenceMode,
                    onSelectSubject = onSelectSubject,
                    onSelectSlot = onSelectSlot,
                    onToggleShowAnswers = onToggleShowAnswers,
                    onGenerateOnlineFreshSet = onGenerateOnlineFreshSet,
                    onStartTimedTest = onStartTimedTest,
                    modifier = Modifier.weight(1f)
                )

                TenYearsStage.TIMED_TEST -> TenYearsTimedTestStage(
                    state = state,
                    onSelectMcqOption = onSelectMcqOption,
                    onUpdateTypedAnswer = onUpdateTypedAnswer,
                    onLaunchCamera = ::launchCameraFor,
                    onLaunchGallery = ::launchGalleryFor,
                    onClearPhoto = onClearPhoto,
                    onSubmitTest = onSubmitTest,
                    modifier = Modifier.weight(1f)
                )

                TenYearsStage.TEST_RESULT -> state.testResult?.let { res ->
                    TenYearsResultStage(
                        result = res,
                        onBackToRead = onBack,
                        onOpenReportCard = onOpenReportCard,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TenYearsReadReviseStage(
    state: TenYearsExamUiState,
    inferenceMode: InferenceMode,
    onSelectSubject: (WbbseSubject) -> Unit,
    onSelectSlot: (TenYearsPaperSlot) -> Unit,
    onToggleShowAnswers: () -> Unit,
    onGenerateOnlineFreshSet: () -> Unit,
    onStartTimedTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val paper = state.currentPaper

    Column(modifier = modifier.fillMaxSize()) {
        // 1. 7 Subject Selector Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .testTag("ten_years_subject_row")
        ) {
            items(WbbseSubject.entries, key = { it.id }) { subject ->
                val selected = subject == state.selectedSubject
                FilterChip(
                    selected = selected,
                    onClick = { onSelectSubject(subject) },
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
                    modifier = Modifier.testTag("ten_years_subject_${subject.id}")
                )
            }
        }

        // 2. Year (2017–2026) & Test Paper (1, 2, 3) Selector Chips
        LazyRow(
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .testTag("ten_years_year_row")
        ) {
            items(TenYearsPaperSlot.entries, key = { it.id }) { slot ->
                val selected = slot == state.selectedSlot
                val chipColor = if (slot.isTestPaper) WarmAmberQuiz else RoyalBlueStudy
                FilterChip(
                    selected = selected,
                    onClick = { onSelectSlot(slot) },
                    label = {
                        Text(
                            text = slot.shortChipBn,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = chipColor,
                        selectedLabelColor = if (slot.isTestPaper) Color(0xFF0F172A) else Color.White
                    ),
                    modifier = Modifier.testTag("ten_years_slot_${slot.id}")
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // 3. Curated Questions & Answers Reader List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("ten_years_read_list"),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (paper != null) {
                item(key = "paper_info_banner") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        border = BorderStroke(1.dp, state.selectedSubject.accentColor.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF0F172A),
                                            state.selectedSubject.accentColor.copy(alpha = 0.30f)
                                        )
                                    )
                                )
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${paper.subject.bengaliName} • ${paper.slot.labelBn}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${paper.questions.size}টি প্রশ্ন • পূর্ণমান ${paper.totalMarks} • সময় ${paper.durationMinutes} মিনিট",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = paper.sourceLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldGreenProgress
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.HistoryEdu,
                                    contentDescription = null,
                                    tint = WarmAmberQuiz,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = onToggleShowAnswers,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("ten_years_toggle_answers_btn")
                                ) {
                                    Icon(
                                        imageVector = if (state.showAnswersInReadMode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (state.showAnswersInReadMode) "উত্তর লুকাও" else "উত্তর দেখাও",
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                }

                                OutlinedButton(
                                    onClick = onGenerateOnlineFreshSet,
                                    enabled = !state.isGeneratingOnlinePaper,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    border = BorderStroke(1.dp, Color(0xFF93C5FD).copy(alpha = 0.7f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("ten_years_online_fresh_btn")
                                ) {
                                    if (state.isGeneratingOnlinePaper) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("তৈরি হচ্ছে…", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = WarmAmberQuiz,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (inferenceMode == InferenceMode.ONLINE) "অনলাইন ফ্রেশ সেট" else "অনলাইন সেট",
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                itemsIndexed(paper.questions, key = { _, q -> q.id }) { idx, q ->
                    TenYearsReadQuestionCard(
                        index = idx + 1,
                        question = q,
                        showAnswer = state.showAnswersInReadMode,
                        accentColor = state.selectedSubject.accentColor
                    )
                }
            }
        }

        // 4. Sticky Bottom "স্টার্ট টেস্ট (Start Test)" CTA
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Button(
                    onClick = onStartTimedTest,
                    enabled = paper != null && !state.isGeneratingOnlinePaper,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreenProgress,
                        contentColor = Color(0xFF06281E)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .height(52.dp)
                        .testTag("ten_years_start_test_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "স্টার্ট টেস্ট (Start Test) • ${state.selectedSlot.shortChipBn}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun TenYearsReadQuestionCard(
    index: Int,
    question: TenYearsQuestionItem,
    showAnswer: Boolean,
    accentColor: Color
) {
    val kindColor = when (question.kind) {
        TenYearsQuestionKind.MCQ -> RoyalBlueStudy
        TenYearsQuestionKind.SAQ -> WarmAmberQuiz
        TenYearsQuestionKind.LONG_MATH -> TerracottaAccent
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = kindColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "প্রশ্ন $index • ${question.kind.badgeBn}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = kindColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (question.chapterTagBn.isNotBlank()) {
                        Text(
                            text = question.chapterTagBn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${question.marks} নম্বর",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = question.questionText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (question.kind == TenYearsQuestionKind.MCQ && question.options.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    question.options.forEachIndexed { idx, opt ->
                        val isCorrect = showAnswer && idx == question.correctOptionIndex
                        val letter = listOf("ক", "খ", "গ", "ঘ").getOrElse(idx) { "${idx + 1}" }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isCorrect) EmeraldGreenProgress.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                if (isCorrect) EmeraldGreenProgress else Color.Transparent
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "($letter) $opt",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCorrect) EmeraldGreenProgress else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            if (showAnswer) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SageOffline.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, SageOffline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "আদর্শ বোর্ড উত্তর:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = SageOffline
                        )
                        Text(
                            text = question.modelAnswerBn,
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
private fun TenYearsTimedTestStage(
    state: TenYearsExamUiState,
    onSelectMcqOption: (String, Int) -> Unit,
    onUpdateTypedAnswer: (String, String) -> Unit,
    onLaunchCamera: (String) -> Unit,
    onLaunchGallery: (String) -> Unit,
    onClearPhoto: (String) -> Unit,
    onSubmitTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val paper: TenYearsPaperContent = state.currentPaper ?: return
    val progress = (state.remainingSeconds.toFloat() / state.totalDurationSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
    val answeredCount = paper.questions.count { q ->
        when (q.kind) {
            TenYearsQuestionKind.MCQ -> state.selectedMcqAnswers.containsKey(q.id)
            TenYearsQuestionKind.SAQ -> !state.typedAnswers[q.id].isNullOrBlank()
            TenYearsQuestionKind.LONG_MATH -> !state.typedAnswers[q.id].isNullOrBlank() || !state.attachedPhotoPaths[q.id].isNullOrBlank()
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LinearProgressIndicator(
            progress = { progress },
            color = if (state.remainingSeconds <= 180) CoralRedVvi else EmeraldGreenProgress,
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("ten_years_timed_test_list"),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "test_progress_pill") {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalBlueStudy.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.40f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "উত্তর দেওয়া হয়েছে: $answeredCount / ${paper.questions.size} প্রশ্ন • গণিত/বড় প্রশ্নে খাতার ছবিও জমা দিতে পারবে",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }

            itemsIndexed(paper.questions, key = { _, q -> q.id }) { idx, q ->
                TenYearsInteractiveQuestionCard(
                    index = idx + 1,
                    subject = paper.subject,
                    question = q,
                    selectedOption = state.selectedMcqAnswers[q.id],
                    typedAnswer = state.typedAnswers[q.id].orEmpty(),
                    photoPath = state.attachedPhotoPaths[q.id],
                    onSelectOption = { optIdx -> onSelectMcqOption(q.id, optIdx) },
                    onUpdateTyped = { txt -> onUpdateTypedAnswer(q.id, txt) },
                    onLaunchCamera = { onLaunchCamera(q.id) },
                    onLaunchGallery = { onLaunchGallery(q.id) },
                    onClearPhoto = { onClearPhoto(q.id) }
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Button(
                    onClick = onSubmitTest,
                    enabled = !state.isSubmittingTest,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueStudy),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .height(52.dp)
                        .testTag("ten_years_submit_test_btn")
                ) {
                    if (state.isSubmittingTest) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("খাতা দেখা ও নম্বর হিসাব হচ্ছে…", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "উত্তরপত্র জমা দাও ও নম্বর দেখো ($answeredCount/${paper.questions.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TenYearsInteractiveQuestionCard(
    index: Int,
    subject: WbbseSubject,
    question: TenYearsQuestionItem,
    selectedOption: Int?,
    typedAnswer: String,
    photoPath: String?,
    onSelectOption: (Int) -> Unit,
    onUpdateTyped: (String) -> Unit,
    onLaunchCamera: () -> Unit,
    onLaunchGallery: () -> Unit,
    onClearPhoto: () -> Unit
) {
    val photoBitmap = rememberAsyncCachedImageBitmap(path = photoPath, maxSizePx = 560)

    Card(
        shape = RoundedCornerShape(16.dp),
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
                    text = "প্রশ্ন $index • ${question.kind.badgeBn}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = subject.accentColor
                )
                Text(
                    text = "${question.marks} নম্বর",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = question.questionText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )

            when (question.kind) {
                TenYearsQuestionKind.MCQ -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        question.options.forEachIndexed { idx, opt ->
                            val isSelected = selectedOption == idx
                            Surface(
                                onClick = { onSelectOption(idx) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) subject.accentColor.copy(alpha = 0.14f) else Color.Transparent,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) subject.accentColor else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { onSelectOption(idx) }
                                    )
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                TenYearsQuestionKind.SAQ -> {
                    OutlinedTextField(
                        value = typedAnswer,
                        onValueChange = onUpdateTyped,
                        label = { Text("সংক্ষিপ্ত উত্তর লেখো (বাংলা বা English)") },
                        minLines = 2,
                        maxLines = 5,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                TenYearsQuestionKind.LONG_MATH -> {
                    OutlinedTextField(
                        value = typedAnswer,
                        onValueChange = onUpdateTyped,
                        label = {
                            Text(
                                if (subject == WbbseSubject.MATHEMATICS) {
                                    "ধাপে ধাপে সমাধান লেখো অথবা নিচে খাতার ছবি দাও"
                                } else {
                                    "বড় উত্তর লেখো অথবা নিচে খাতার ছবি দাও"
                                }
                            )
                        },
                        minLines = 3,
                        maxLines = 7,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (photoBitmap != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            Image(
                                bitmap = photoBitmap,
                                contentDescription = "সংযুক্ত খাতার ছবি",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                onClick = onClearPhoto,
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "ছবি মুছো",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onLaunchCamera,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("খাতার ছবি তোলো", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onLaunchGallery,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("গ্যালারি", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TenYearsResultStage(
    result: TenYearsTestResult,
    onBackToRead: () -> Unit,
    onOpenReportCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scoreColor = when {
        result.percentage >= 75 -> EmeraldGreenProgress
        result.percentage >= 50 -> OnlineCobalt
        else -> TerracottaAccent
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("ten_years_result_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "result_hero") {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = scoreColor.copy(alpha = 0.14f)),
                border = BorderStroke(1.5.dp, scoreColor.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${result.subject.bengaliName} • ${result.slot.labelBn}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${result.totalMarksObtained} / ${result.totalMaxMarks} নম্বর (${result.percentage}%)",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = scoreColor
                    )
                    Text(
                        text = "সময় লেগেছে: ${formatMinSec(result.timeSpentSeconds)} • +${result.xpAwarded} XP • ফলাফল ও রিপোর্ট কার্ডে সংরক্ষিত ✓",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBackToRead,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আবার পড়ো", maxLines = 1)
                        }
                        Button(
                            onClick = onOpenReportCard,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueStudy),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("ten_years_open_report_card_btn")
                        ) {
                            Icon(Icons.Rounded.Assessment, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("রিপোর্ট কার্ড", maxLines = 1)
                        }
                    }
                }
            }
        }

        itemsIndexed(result.evaluations, key = { _, ev -> ev.question.id }) { idx, ev ->
            TenYearsEvaluationCard(index = idx + 1, ev = ev)
        }
    }
}

@Composable
private fun TenYearsEvaluationCard(
    index: Int,
    ev: TenYearsItemEvaluation
) {
    val accent = if (ev.isCorrectOrPass) EmeraldGreenProgress else CoralRedVvi
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                        imageVector = if (ev.isCorrectOrPass) Icons.Rounded.CheckCircle else Icons.Rounded.HighlightOff,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "প্রশ্ন $index • ${ev.question.kind.badgeBn}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
                Text(
                    text = "${ev.marksObtained}/${ev.maxMarks} নম্বর",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    fontWeight = FontWeight.ExtraBold,
                    color = accent
                )
            }

            Text(
                text = ev.question.questionText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = ev.feedbackBn,
                style = MaterialTheme.typography.bodySmall,
                color = accent
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "আদর্শ উত্তর: ${ev.question.modelAnswerBn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

private fun formatMinSec(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}
