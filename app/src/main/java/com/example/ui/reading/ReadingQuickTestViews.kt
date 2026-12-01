package com.example.ui.reading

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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.media.NotebookImageHelper
import com.example.model.ReadingChapterContent
import com.example.model.ReadingLearningUiState
import com.example.model.ReadingMathPhotoEvaluation
import com.example.model.ReadingQuickTestResult
import com.example.ui.common.rememberAsyncCachedImageBitmap
import com.example.ui.theme.CoralRedContainer
import com.example.ui.theme.CoralRedVvi
import com.example.ui.theme.DarkSlateBorder
import com.example.ui.theme.DarkSlateCard
import com.example.ui.theme.DarkSlateContainerLow
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.OffWhiteText
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.WarmAmberContainer
import com.example.ui.theme.WarmAmberQuiz

/**
 * End-of-Chapter Non-Math Quick Test (5-8 chapter-locked MCQ & SAQ questions).
 */
@Composable
internal fun ReadingNonMathQuickTestView(
    chapter: ReadingChapterContent,
    state: ReadingLearningUiState,
    onSelectMcq: (String, Int) -> Unit,
    onUpdateSaq: (String, String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.isPreparingQuiz) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                CircularProgressIndicator(color = EmeraldGreenProgress)
                Text(
                    text = "'${chapter.title}' অধ্যায়ের কুইক টেস্ট তৈরি হচ্ছে...",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OffWhiteText
                )
            }
        }
        return
    }

    val optLabels = remember { listOf("ক", "খ", "গ", "ঘ") }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("reading_quick_test_list"),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "quiz_source_banner") {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalBlueContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${state.quizSourceLabel} • মোট ${state.quizItems.size}টি প্রশ্ন",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OffWhiteText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }

            itemsIndexed(state.quizItems, key = { _, q -> q.id }) { idx, item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSlateCard,
                    border = BorderStroke(1.dp, DarkSlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (item.isMcq) RoyalBlueContainer else WarmAmberContainer
                            ) {
                                Text(
                                    text = if (item.isMcq) "MCQ • প্রশ্ন ${idx + 1}" else "SAQ • প্রশ্ন ${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (item.isMcq) Color(0xFF93C5FD) else WarmAmberQuiz,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = item.question,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = OffWhiteText,
                            lineHeight = 22.sp
                        )

                        if (item.isMcq && item.options.size == 4) {
                            val selected = state.mcqAnswers[item.id]
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                item.options.forEachIndexed { optIdx, optText ->
                                    val isSelected = selected == optIdx
                                    Surface(
                                        onClick = { onSelectMcq(item.id, optIdx) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) RoyalBlueContainer else DarkSlateContainerLow,
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) RoyalBlueStudy else DarkSlateBorder
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("reading_quiz_${idx}_opt_$optIdx")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = "${optLabels.getOrElse(optIdx) { (optIdx + 1).toString() }}.",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isSelected) Color(0xFF93C5FD) else WarmAmberQuiz
                                            )
                                            Text(
                                                text = optText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OffWhiteText,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = state.saqAnswers[item.id].orEmpty(),
                                onValueChange = { onUpdateSaq(item.id, it) },
                                label = { Text("সংক্ষিপ্ত উত্তর লেখো") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reading_saq_input_$idx")
                            )
                        }
                    }
                }
            }
        }

        Surface(
            color = DarkSlateCard,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Button(
                    onClick = onSubmit,
                    enabled = state.quizItems.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreenProgress,
                        contentColor = Color(0xFF0F172A)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("reading_submit_quick_test_btn")
                ) {
                    Text(
                        text = "উত্তর জমা দাও ও ফলাফল দেখো",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

/**
 * End-of-Chapter Quick Test Scorecard + Per-Question Feedback.
 */
@Composable
internal fun ReadingQuickTestResultView(
    result: ReadingQuickTestResult,
    onRetakeTest: () -> Unit,
    onBackToReader: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("reading_quick_test_result"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "result_hero") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DarkSlateCard,
                border = BorderStroke(1.3.dp, EmeraldGreenProgress.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎉 কুইক টেস্ট সম্পন্ন!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldGreenProgress
                    )
                    Text(
                        text = "${result.correctCount} / ${result.totalQuestions} (${result.percentage}%)",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = OffWhiteText
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = WarmAmberContainer
                        ) {
                            Text(
                                text = "⚡ +${result.xpAwarded} XP",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = WarmAmberQuiz,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = EmeraldGreenContainer
                        ) {
                            Text(
                                text = "✓ ফলাফল ট্যাবে সেভ হয়েছে",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreenProgress,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBackToReader,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Text("আবার পড়ো", color = OffWhiteText, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onRetakeTest,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueStudy),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("নতুন টেস্ট", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        itemsIndexed(result.itemFeedbacks, key = { idx, fb -> "${fb.item.id}_$idx" }) { idx, fb ->
            val borderCol = if (fb.isCorrect) EmeraldGreenProgress else CoralRedVvi
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DarkSlateCard,
                border = BorderStroke(1.dp, borderCol.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${if (fb.isCorrect) "✅" else "❌"} প্রশ্ন ${idx + 1}: ${fb.item.question}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = OffWhiteText
                    )
                    if (!fb.isCorrect) {
                        val yours = if (fb.item.isMcq) {
                            fb.userSelectedMcqIndex?.let { fb.item.options.getOrNull(it) } ?: "উত্তর দেওয়া হয়নি"
                        } else {
                            fb.userTypedSaq.ifBlank { "উত্তর দেওয়া হয়নি" }
                        }
                        Text(
                            text = "তোমার উত্তর: $yours",
                            style = MaterialTheme.typography.labelMedium,
                            color = CoralRedVvi
                        )
                    }
                    Text(
                        text = "সঠিক উত্তর: ${fb.item.modelAnswer}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldGreenProgress
                    )
                    if (fb.item.explanationBn.isNotBlank()) {
                        Text(
                            text = "ব্যাখ্যা: ${fb.item.explanationBn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlateText
                        )
                    }
                }
            }
        }
    }
}

/**
 * Math End-of-Chapter Quick Test with Camera & Gallery Notebook Photo Upload ("খাতায় অঙ্ক করে ছবি দিন")
 * and teacher-style Step-by-Step Evaluation (✅ / ❌) saved directly to the Results tab.
 */
@Composable
internal fun ReadingMathQuickTestView(
    chapter: ReadingChapterContent,
    state: ReadingLearningUiState,
    onSelectProblem: (Int) -> Unit,
    onAttachPhotoUri: (Int, Uri) -> Unit,
    onClearPhoto: (Int) -> Unit,
    onEvaluatePhoto: () -> Unit,
    onPrepareSystemPicker: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val problems = chapter.mathPracticePrompts
    val activeIndex = state.activeMathProblemIndex.coerceIn(0, (problems.lastIndex).coerceAtLeast(0))
    val activeProblem = problems.getOrElse(activeIndex) {
        "এই অধ্যায়ের যেকোনো একটি মাধ্যমিক অঙ্ক খাতায় সমাধান করে ছবি আপলোড করো।"
    }
    val attachedPath = state.mathPhotoPaths[activeIndex]
    val evaluation = state.mathEvaluations[activeIndex]

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { saved ->
        val uri = pendingCameraUri
        if (saved && uri != null) {
            onAttachPhotoUri(activeIndex, uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = NotebookImageHelper.createTempCameraImageUri(context)
            if (uri != null) {
                pendingCameraUri = uri
                onPrepareSystemPicker()
                takePictureLauncher.launch(uri)
            } else {
                onShowToast("ক্যামেরা ফাইল তৈরি করা যায়নি।")
            }
        } else {
            onShowToast("খাতার ছবি তুলতে ক্যামেরা অনুমতি প্রয়োজন।")
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAttachPhotoUri(activeIndex, uri)
        }
    }

    fun launchCameraCapture() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = NotebookImageHelper.createTempCameraImageUri(context)
            if (uri != null) {
                pendingCameraUri = uri
                onPrepareSystemPicker()
                takePictureLauncher.launch(uri)
            } else {
                onShowToast("ক্যামেরা চালু করা যায়নি।")
            }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("reading_math_photo_checker"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Problem Selector Pills
        if (problems.size > 1) {
            item(key = "math_problem_selector") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(problems) { idx, _ ->
                        val selected = idx == activeIndex
                        val done = state.mathEvaluations.containsKey(idx)
                        Surface(
                            onClick = { onSelectProblem(idx) },
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                selected -> WarmAmberQuiz
                                done -> EmeraldGreenContainer
                                else -> DarkSlateCard
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    selected -> WarmAmberQuiz
                                    done -> EmeraldGreenProgress
                                    else -> DarkSlateBorder
                                }
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = if (done) "অঙ্ক ${idx + 1} ✓" else "অঙ্ক ${idx + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    selected -> Color(0xFF0F172A)
                                    done -> EmeraldGreenProgress
                                    else -> OffWhiteText
                                },
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Active Practice Problem Card
        item(key = "math_active_problem") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DarkSlateCard,
                border = BorderStroke(1.2.dp, WarmAmberQuiz.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "✍️ অনুশীলনী অঙ্ক ${activeIndex + 1} (${chapter.title})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = WarmAmberQuiz
                    )
                    Text(
                        text = activeProblem,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = OffWhiteText,
                        lineHeight = 23.sp
                    )
                    Text(
                        text = "খাতায় পরিষ্কার করে ধাপে ধাপে অঙ্কটি করো, তারপর নিচের ক্যামেরা বা গ্যালারি বাটনে ছবি দাও — শিক্ষক প্রতিটি ধাপ যাচাই করে নম্বর দেবেন!",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlateText
                    )
                }
            }
        }

        // Camera & Gallery Upload Buttons ("খাতায় অঙ্ক করে ছবি দিন")
        item(key = "math_upload_controls") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DarkSlateCard,
                border = BorderStroke(1.dp, DarkSlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "📸 খাতায় অঙ্ক করে ছবি দিন",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = OffWhiteText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { launchCameraCapture() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueStudy),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reading_math_camera_btn")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ক্যামেরা", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                onPrepareSystemPicker()
                                galleryPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldGreenProgress),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reading_math_gallery_btn")
                        ) {
                            Icon(
                                Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                tint = EmeraldGreenProgress,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("গ্যালারি", color = EmeraldGreenProgress, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Attached Photo Preview + Submit Button
                    if (!attachedPath.isNullOrBlank()) {
                        val previewBmp = rememberAsyncCachedImageBitmap(attachedPath)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkSlateContainerLow)
                        ) {
                            if (previewBmp != null) {
                                Image(
                                    bitmap = previewBmp,
                                    contentDescription = "হাতে লেখা অঙ্কের খাতার ছবি",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            IconButton(
                                onClick = { onClearPhoto(activeIndex) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.65f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "ছবি মুছুন",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Button(
                            onClick = onEvaluatePhoto,
                            enabled = !state.isEvaluatingMathPhoto,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldGreenProgress,
                                contentColor = Color(0xFF0F172A)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("reading_math_evaluate_btn")
                        ) {
                            if (state.isEvaluatingMathPhoto) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF0F172A),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("ধাপে ধাপে খাতা যাচাই চলছে...", fontWeight = FontWeight.ExtraBold)
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("খাতা যাচাই করো (Step-by-Step)", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }

        // Evaluation Result Card
        if (evaluation != null) {
            item(key = "math_eval_result_$activeIndex") {
                MathPhotoEvaluationCard(evaluation = evaluation)
            }
        }
    }
}

@Composable
private fun MathPhotoEvaluationCard(evaluation: ReadingMathPhotoEvaluation) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DarkSlateCard,
        border = BorderStroke(1.3.dp, EmeraldGreenProgress.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reading_math_eval_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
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
                        text = "শিক্ষকের খাতা মূল্যায়ন",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldGreenProgress
                    )
                    Text(
                        text = evaluation.evaluatorSource,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlateText
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldGreenContainer
                ) {
                    Text(
                        text = "${evaluation.marksObtained} / ${evaluation.maxMarks}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldGreenProgress,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Step-by-Step Checkmarks (✅ / ❌)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "প্রতিটি ধাপের বিশ্লেষণ:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = OffWhiteText
                )
                evaluation.stepAnalysis.forEach { step ->
                    val isWrong = step.startsWith("❌")
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isWrong) CoralRedContainer.copy(alpha = 0.6f) else DarkSlateContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodySmall,
                            color = OffWhiteText,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Mistakes & Improvement
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = WarmAmberContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "ভুল ও সংশোধন:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = WarmAmberQuiz
                    )
                    Text(
                        text = evaluation.mistakesBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = OffWhiteText
                    )
                }
            }

            // Complete Model Solution
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = RoyalBlueContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "সঠিক মডেল সমাধান:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF93C5FD)
                    )
                    Text(
                        text = evaluation.modelSolutionBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = OffWhiteText,
                        lineHeight = 20.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = EmeraldGreenProgress,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${evaluation.overallFeedbackBn} (ফলাফল ট্যাবে সেভ হয়েছে)",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldGreenProgress
                )
            }
        }
    }
}
