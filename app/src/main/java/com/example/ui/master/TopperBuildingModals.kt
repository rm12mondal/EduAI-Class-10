package com.example.ui.master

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.MasterDataEntity
import com.example.data.local.TopicImportance
import com.example.data.master.TopperAiCoachService
import com.example.data.media.NotebookImageHelper
import com.example.ui.chat.rememberVoiceInputLauncher
import com.example.model.BoardExaminerUiState
import com.example.model.FeynmanUiState
import com.example.model.InferenceMode
import com.example.model.WbbseMarkDistribution
import com.example.model.WbbseSubject
import com.example.ui.common.PixelArtSubjectIcon
import com.example.ui.common.PixelArtToolIcon
import com.example.ui.common.PixelToolIcon
import com.example.ui.theme.CoralRedVvi
import com.example.ui.theme.DarkSlateBorder
import com.example.ui.theme.DarkSlateCard
import com.example.ui.theme.DarkSlateElevated
import com.example.ui.theme.DeepNavyBackground
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.OffWhiteText
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.WarmAmberQuiz

/**
 * Feature 1: Feynman Mode ("AI-কে পড়া বোঝাও")
 * Students explain any WBBSE Class 10 topic in their own words (via text or voice).
 * The AI grades conceptual clarity (0–100%) and highlights missing WBBSE board-exam points in Bengali.
 */
@Composable
fun FeynmanModeScreen(
    state: FeynmanUiState,
    masterNotes: List<MasterDataEntity>,
    inferenceMode: InferenceMode,
    onSelectSubject: (WbbseSubject) -> Unit,
    onSelectPresetTopic: (MasterDataEntity) -> Unit,
    onUpdateTopic: (String) -> Unit,
    onUpdateExplanation: (String) -> Unit,
    onAppendVoiceText: (String) -> Unit,
    onEvaluate: () -> Unit,
    onSpeakFeedback: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    val launchVoiceInput = rememberVoiceInputLauncher(
        onResultText = onAppendVoiceText,
        onUnavailable = onShowSnackbar
    )

    val quickTopics = remember(masterNotes, state.subject) {
        masterNotes
            .filter { it.subjectId == state.subject.id }
            .sortedByDescending { it.importanceLevel == TopicImportance.VVI }
            .take(8)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepNavyBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Top Bar
            Surface(
                color = DarkSlateCard,
                border = BorderStroke(1.dp, DarkSlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = DarkSlateElevated,
                        border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PixelArtToolIcon(
                                tool = PixelToolIcon.FEYNMAN_TEACH,
                                contentDescription = "Feynman Mode",
                                size = 26.dp
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI-কে পড়া বোঝাও (Feynman Mode)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OffWhiteText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (inferenceMode == InferenceMode.ONLINE) {
                                "🌐 Gemini AI • স্বচ্ছতা (০–১০০%) ও বোর্ডের বাদ পড়া পয়েন্ট"
                            } else {
                                "⚡ অফলাইন বিশ্লেষক • নিজের ভাষায় লিখে বা বলে যাচাই করো"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlateText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("feynman_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Feynman Mode",
                            tint = OffWhiteText
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("feynman_content_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Subject Chips
                item(key = "feynman_subjects") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(WbbseSubject.entries, key = { it.id }) { subject ->
                            val selected = state.subject == subject
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSubject(subject) },
                                label = {
                                    Text(
                                        text = subject.bengaliName,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                leadingIcon = {
                                    PixelArtSubjectIcon(
                                        subject = subject,
                                        contentDescription = null,
                                        size = 18.dp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = DarkSlateCard,
                                    labelColor = OffWhiteText,
                                    selectedContainerColor = RoyalBlueStudy,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("feynman_subject_${subject.id}")
                            )
                        }
                    }
                }

                // Topic Input + VVI Quick Picks
                item(key = "feynman_topic_card") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                        border = BorderStroke(1.dp, DarkSlateBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "১. কোন টপিকটি AI-কে বোঝাবে?",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = OffWhiteText
                            )
                            OutlinedTextField(
                                value = state.topicTitle,
                                onValueChange = onUpdateTopic,
                                placeholder = {
                                    Text(
                                        text = "যেমন: বয়েলের সূত্র, প্রতিবর্ত ক্রিয়া, সাঁওতাল বিদ্রোহ…",
                                        color = MutedSlateText
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = DeepNavyBackground,
                                    unfocusedContainerColor = DeepNavyBackground,
                                    focusedTextColor = OffWhiteText,
                                    unfocusedTextColor = OffWhiteText,
                                    focusedBorderColor = RoyalBlueStudy,
                                    unfocusedBorderColor = DarkSlateBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("feynman_topic_input")
                            )

                            if (quickTopics.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(quickTopics, key = { it.id }) { note ->
                                        val isCurrent = state.topicTitle == note.topicTitle
                                        Surface(
                                            onClick = { onSelectPresetTopic(note) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isCurrent) RoyalBlueStudy.copy(alpha = 0.28f) else DarkSlateElevated,
                                            border = BorderStroke(
                                                1.dp,
                                                if (isCurrent) RoyalBlueStudy else DarkSlateBorder
                                            ),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(
                                                text = note.topicTitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OffWhiteText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Student Own-Words Explanation Input + Voice Mic
                item(key = "feynman_explanation_card") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                        border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "২. নিজের ভাষায় সহজ করে বোঝাও",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = OffWhiteText
                                    )
                                    Text(
                                        text = "বই না দেখে লিখে অথবা মাইকে বলে AI-কে পড়াও!",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSlateText
                                    )
                                }

                                Surface(
                                    onClick = launchVoiceInput,
                                    shape = CircleShape,
                                    color = WarmAmberQuiz.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, WarmAmberQuiz),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("feynman_voice_mic_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Mic,
                                            contentDescription = "Speak explanation using voice",
                                            tint = WarmAmberQuiz,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = state.studentExplanation,
                                onValueChange = onUpdateExplanation,
                                placeholder = {
                                    Text(
                                        text = "এখানে নিজের ভাষায় ব্যাখ্যা লেখো বা উপরের মাইকে ট্যাপ করে মুখে বলো…",
                                        color = MutedSlateText
                                    )
                                },
                                minLines = 4,
                                maxLines = 8,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = DeepNavyBackground,
                                    unfocusedContainerColor = DeepNavyBackground,
                                    focusedTextColor = OffWhiteText,
                                    unfocusedTextColor = OffWhiteText,
                                    focusedBorderColor = RoyalBlueStudy,
                                    unfocusedBorderColor = DarkSlateBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("feynman_explanation_input")
                            )

                            state.errorMessage?.let { err ->
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CoralRedVvi
                                )
                            }

                            Button(
                                onClick = onEvaluate,
                                enabled = !state.isEvaluating && state.studentExplanation.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalBlueStudy,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("feynman_submit_btn")
                            ) {
                                if (state.isEvaluating) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("AI তোমার ব্যাখ্যা যাচাই করছে…", fontWeight = FontWeight.Bold)
                                } else {
                                    PixelArtToolIcon(
                                        tool = PixelToolIcon.FEYNMAN_TEACH,
                                        contentDescription = null,
                                        size = 20.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("স্বচ্ছতা যাচাই করো (০–১০০%)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Evaluation Result Card
                state.result?.let { res ->
                    item(key = "feynman_result_card") {
                        val scoreColor = when {
                            res.clarityPercent >= 80 -> EmeraldGreenProgress
                            res.clarityPercent >= 55 -> WarmAmberQuiz
                            else -> CoralRedVvi
                        }
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                            border = BorderStroke(1.5.dp, scoreColor.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feynman_result_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "বোঝানোর স্বচ্ছতা (Clarity Score)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MutedSlateText
                                        )
                                        Text(
                                            text = "${res.clarityPercent}%",
                                            style = MaterialTheme.typography.displaySmall.copy(fontFamily = MonoFontFamily),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = scoreColor
                                        )
                                        Text(
                                            text = res.evaluatorSource,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedSlateText
                                        )
                                    }

                                    IconButton(
                                        onClick = onSpeakFeedback,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("feynman_speak_result_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Listen to Feynman feedback",
                                            tint = RoyalBlueStudy
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { (res.clarityPercent / 100f).coerceIn(0f, 1f) },
                                    color = scoreColor,
                                    trackColor = DarkSlateElevated,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                )

                                Text(
                                    text = res.verdictBn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OffWhiteText
                                )

                                // Strong Points (Emerald Green)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = EmeraldGreenProgress.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = EmeraldGreenProgress,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "যা দারুণ বুঝিয়েছ",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldGreenProgress
                                            )
                                        }
                                        res.strongPointsBn.forEach { pt ->
                                            Text(
                                                text = "• $pt",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OffWhiteText
                                            )
                                        }
                                    }
                                }

                                // Missing Board-Exam Points (Coral Red)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = CoralRedVvi.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, CoralRedVvi.copy(alpha = 0.50f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.WarningAmber,
                                                contentDescription = null,
                                                tint = CoralRedVvi,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "বোর্ড পরীক্ষায় যে পয়েন্টগুলো বাদ পড়েছে",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = CoralRedVvi
                                            )
                                        }
                                        res.missingBoardPointsBn.forEach { miss ->
                                            Text(
                                                text = "• $miss",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OffWhiteText
                                            )
                                        }
                                    }
                                }

                                // Full-Marks Tip (Warm Amber)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = WarmAmberQuiz.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.50f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lightbulb,
                                            contentDescription = null,
                                            tint = WarmAmberQuiz,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "টপার টিপস: ${res.fullMarksTipBn}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OffWhiteText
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

/**
 * Feature 3: Board Examiner Mode ("লিখিত খাতা চেকার")
 * Students upload a handwritten answer photo (Camera or zero-permission Android Photo Picker),
 * and the AI strictly grades it using WBBSE marking rubrics, showing the exact score and tips for full marks.
 */
@Composable
fun BoardExaminerScreen(
    state: BoardExaminerUiState,
    inferenceMode: InferenceMode,
    onSelectSubject: (WbbseSubject) -> Unit,
    onSelectMarks: (Int) -> Unit,
    onUpdateQuestion: (String) -> Unit,
    onAttachPhotoUri: (Uri) -> Unit,
    onClearPhoto: () -> Unit,
    onEvaluateSheet: () -> Unit,
    onSpeakResult: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    val cameraDeniedMsg = stringResource(R.string.camera_permission_denied)
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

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
            onShowSnackbar(cameraDeniedMsg)
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAttachPhotoUri(uri)
        }
    }

    fun launchCamera() {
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

    fun launchGallery() {
        galleryPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepNavyBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Top Bar
            Surface(
                color = DarkSlateCard,
                border = BorderStroke(1.dp, DarkSlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = DarkSlateElevated,
                        border = BorderStroke(1.dp, CoralRedVvi.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PixelArtToolIcon(
                                tool = PixelToolIcon.BOARD_EXAMINER,
                                contentDescription = "Board Examiner Mode",
                                size = 26.dp
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "লিখিত খাতা চেকার (Board Examiner)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OffWhiteText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (inferenceMode == InferenceMode.ONLINE) {
                                "🌐 কঠোর WBBSE মার্কিং রুব্রিক • স্কোর ও পূর্ণ নম্বরের টিপস"
                            } else {
                                "⚡ অফলাইন রুব্রিক প্রিভিউ • খাতা পড়তে অনলাইন মোড চালু করো"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlateText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("board_examiner_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Board Examiner",
                            tint = OffWhiteText
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("board_examiner_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Subject Selector
                item(key = "examiner_subjects") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(WbbseSubject.entries, key = { it.id }) { subject ->
                            val selected = state.subject == subject
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSubject(subject) },
                                label = { Text(subject.bengaliName, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    PixelArtSubjectIcon(subject = subject, contentDescription = null, size = 18.dp)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = DarkSlateCard,
                                    labelColor = OffWhiteText,
                                    selectedContainerColor = WarmAmberQuiz,
                                    selectedLabelColor = DeepNavyBackground
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("examiner_subject_${subject.id}")
                            )
                        }
                    }
                }

                // Marks & Optional Question
                item(key = "examiner_config_card") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                        border = BorderStroke(1.dp, DarkSlateBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "১. প্রশ্নের পূর্ণমান (WBBSE Marks) বেছে নাও",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = OffWhiteText
                            )
                            val markChoices = WbbseMarkDistribution.getEvaluatorMarkChoices(state.subject)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                markChoices.forEach { m ->
                                    val selected = state.maxMarks == m
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectMarks(m) },
                                        label = { Text("$m নম্বর", fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = DarkSlateElevated,
                                            labelColor = OffWhiteText,
                                            selectedContainerColor = WarmAmberQuiz,
                                            selectedLabelColor = DeepNavyBackground
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("examiner_marks_$m")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = state.questionOrTopic,
                                onValueChange = onUpdateQuestion,
                                placeholder = {
                                    Text(
                                        text = "প্রশ্ন বা টপিক লেখো (ঐচ্ছিক — খাতা থেকেও AI পড়তে পারে)…",
                                        color = MutedSlateText
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = DeepNavyBackground,
                                    unfocusedContainerColor = DeepNavyBackground,
                                    focusedTextColor = OffWhiteText,
                                    unfocusedTextColor = OffWhiteText,
                                    focusedBorderColor = WarmAmberQuiz,
                                    unfocusedBorderColor = DarkSlateBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("examiner_question_input")
                            )
                        }
                    }
                }

                // Handwritten Photo Upload Card
                item(key = "examiner_photo_card") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                        border = BorderStroke(1.2.dp, WarmAmberQuiz.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "২. হাতে লেখা উত্তরপত্রের ছবি আপলোড করো",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = OffWhiteText
                            )

                            if (state.previewBitmap != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(210.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(DeepNavyBackground)
                                ) {
                                    Image(
                                        bitmap = state.previewBitmap.asImageBitmap(),
                                        contentDescription = "Handwritten answer sheet preview",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        onClick = onClearPhoto,
                                        shape = CircleShape,
                                        color = DeepNavyBackground.copy(alpha = 0.85f),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .size(48.dp)
                                            .testTag("examiner_clear_photo_btn")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove photo",
                                                tint = CoralRedVvi
                                            )
                                        }
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = DeepNavyBackground,
                                    border = BorderStroke(1.dp, DarkSlateBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PixelArtToolIcon(
                                            tool = PixelToolIcon.BOARD_EXAMINER,
                                            contentDescription = null,
                                            size = 38.dp
                                        )
                                        Text(
                                            text = "খাতার পরিষ্কার ছবি তুলুন বা গ্যালারি থেকে দিন",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedSlateText
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = ::launchCamera,
                                    border = BorderStroke(1.dp, RoyalBlueStudy),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalBlueStudy),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("examiner_camera_btn")
                                ) {
                                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ক্যামেরা", fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = ::launchGallery,
                                    border = BorderStroke(1.dp, EmeraldGreenProgress),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldGreenProgress),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("examiner_gallery_btn")
                                ) {
                                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("গ্যালারি", fontWeight = FontWeight.Bold)
                                }
                            }

                            state.errorMessage?.let { err ->
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CoralRedVvi
                                )
                            }

                            Button(
                                onClick = onEvaluateSheet,
                                enabled = !state.isGrading && state.previewBitmap != null,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WarmAmberQuiz,
                                    contentColor = DeepNavyBackground
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("examiner_grade_btn")
                            ) {
                                if (state.isGrading) {
                                    CircularProgressIndicator(
                                        color = DeepNavyBackground,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("WBBSE বোর্ড এক্সামিনার খাতা দেখছেন…", fontWeight = FontWeight.Bold)
                                } else {
                                    PixelArtToolIcon(
                                        tool = PixelToolIcon.BOARD_EXAMINER,
                                        contentDescription = null,
                                        size = 20.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("WBBSE রুব্রিকে খাতা চেক করো", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Graded WBBSE Examiner Sheet Result
                state.result?.let { res ->
                    item(key = "examiner_result_card") {
                        val pct = ((res.obtainedMarks / res.maxMarks.toDouble()) * 100.0).toInt().coerceIn(0, 100)
                        val scoreAccent = when {
                            pct >= 80 -> EmeraldGreenProgress
                            pct >= 55 -> WarmAmberQuiz
                            else -> CoralRedVvi
                        }
                        val formattedMarks = TopperAiCoachService.formatHalfMark(res.obtainedMarks)

                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                            border = BorderStroke(1.5.dp, scoreAccent.copy(alpha = 0.75f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("examiner_result_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = scoreAccent.copy(alpha = 0.20f),
                                            border = BorderStroke(1.dp, scoreAccent)
                                        ) {
                                            Text(
                                                text = res.gradeBadgeBn,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = scoreAccent,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "$formattedMarks / ${res.maxMarks} নম্বর",
                                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = scoreAccent
                                        )
                                        Text(
                                            text = res.evaluatorSource,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedSlateText
                                        )
                                    }

                                    IconButton(
                                        onClick = onSpeakResult,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("examiner_speak_result_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Listen to examiner report",
                                            tint = WarmAmberQuiz
                                        )
                                    }
                                }

                                Text(
                                    text = res.verdictBn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OffWhiteText
                                )

                                // WBBSE Rubric Breakdown Bars
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = DeepNavyBackground,
                                    border = BorderStroke(1.dp, DarkSlateBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "WBBSE মার্কিং রুব্রিক বিভাজন",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = OffWhiteText
                                        )
                                        res.rubricBreakdown.forEach { crit ->
                                            val frac = if (crit.max > 0.0) (crit.awarded / crit.max).toFloat().coerceIn(0f, 1f) else 0f
                                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = crit.labelBn,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = OffWhiteText,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Text(
                                                        text = "${TopperAiCoachService.formatHalfMark(crit.awarded)} / ${TopperAiCoachService.formatHalfMark(crit.max)}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                                        fontWeight = FontWeight.Bold,
                                                        color = EmeraldGreenProgress
                                                    )
                                                }
                                                LinearProgressIndicator(
                                                    progress = { frac },
                                                    color = if (frac >= 0.7f) EmeraldGreenProgress else WarmAmberQuiz,
                                                    trackColor = DarkSlateElevated,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(999.dp))
                                                )
                                                Text(
                                                    text = crit.noteBn,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MutedSlateText
                                                )
                                            }
                                        }
                                    }
                                }

                                // Strengths
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = EmeraldGreenProgress.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldGreenProgress, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("খাতার ভালো দিক", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldGreenProgress)
                                        }
                                        res.strengthsBn.forEach { s ->
                                            Text("• $s", style = MaterialTheme.typography.bodySmall, color = OffWhiteText)
                                        }
                                    }
                                }

                                // Deductions
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = CoralRedVvi.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, CoralRedVvi.copy(alpha = 0.50f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CoralRedVvi, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("যে কারণে নম্বর কাটা গেছে", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = CoralRedVvi)
                                        }
                                        res.deductionsBn.forEach { d ->
                                            Text("• $d", style = MaterialTheme.typography.bodySmall, color = OffWhiteText)
                                        }
                                    }
                                }

                                // Exact Tips for Full Marks
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = WarmAmberQuiz.copy(alpha = 0.15f),
                                    border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = WarmAmberQuiz, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("পূর্ণ নম্বর (${res.maxMarks}/${res.maxMarks}) পাওয়ার এক্স্যাক্ট টিপস", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = WarmAmberQuiz)
                                        }
                                        res.fullMarksTipsBn.forEachIndexed { idx, tip ->
                                            Text("${idx + 1}. $tip", style = MaterialTheme.typography.bodySmall, color = OffWhiteText)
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
}
