package com.example.ui.crafting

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.exam.ShortMasterLocalBank
import com.example.data.media.NotebookImageHelper
import com.example.model.CraftingFormulaResult
import com.example.model.CraftingMasterAnswerResult
import com.example.model.CraftingPhotoCheckResult
import com.example.model.CraftingSupportedSubjects
import com.example.model.CraftingUiState
import com.example.model.WbbseSubject
import com.example.ui.common.PixelArtSubjectIcon
import com.example.ui.common.PixelArtToolIcon
import com.example.ui.common.PixelToolIcon
import com.example.ui.theme.CoralRedContainer
import com.example.ui.theme.CoralRedVvi
import com.example.ui.theme.DarkSlateBorder
import com.example.ui.theme.DarkSlateCard
import com.example.ui.theme.DarkSlateContainerLow
import com.example.ui.theme.DarkSlateElevated
import com.example.ui.theme.DeepNavyBackground
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.OffWhiteText
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.WarmAmberContainer
import com.example.ui.theme.WarmAmberQuiz

// ==================== TAB 1: "বানিয়ে লেখার কৌশল ও যাচাই" ====================

@Composable
internal fun AnswerCraftingTabContent(
    state: CraftingUiState,
    onSelectSubject: (WbbseSubject) -> Unit,
    onUpdateQuestion: (String) -> Unit,
    onGenerateFormula: () -> Unit,
    onAttachHandwrittenPhoto: (Uri) -> Unit,
    onClearHandwrittenPhoto: () -> Unit,
    onEvaluateHandwrittenPhoto: () -> Unit,
    onPrepareSystemPicker: () -> Unit,
    onExportPdf: (String, String, String, String) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onAttachHandwrittenPhoto(uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onPrepareSystemPicker()
            val uri = NotebookImageHelper.createTempCameraImageUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            onShowToast("খাতার ছবি তোলার জন্য ক্যামেরার অনুমতি (CAMERA) প্রয়োজন।")
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAttachHandwrittenPhoto(uri)
        }
    }

    fun launchCamera() {
        val hasCamera = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCamera) {
            onPrepareSystemPicker()
            val uri = NotebookImageHelper.createTempCameraImageUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun launchGallery() {
        onPrepareSystemPicker()
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    LazyColumn(
        modifier = modifier.testTag("crafting_tab1_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Subject Selector (6 WBBSE Writing Subjects)
        item(key = "craft_subject_picker") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "১. বিষয় বাছাই করো",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = OffWhiteText
                )
                CraftingSubjectChipRow(
                    selectedSubject = state.craftSubject,
                    onSelectSubject = onSelectSubject,
                    tagPrefix = "craft_subj"
                )
            }
        }

        // 2. Question Input Card + Action 1 Button
        item(key = "craft_question_card") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DarkSlateCard,
                border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "২. যেকোনো মাধ্যমিক প্রশ্ন লেখো (${state.craftSubject.bengaliName})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = OffWhiteText
                    )
                    OutlinedTextField(
                        value = state.craftQuestion,
                        onValueChange = onUpdateQuestion,
                        placeholder = {
                            Text(
                                text = "যেমন: নীল বিদ্রোহের কারণ ও ফলাফল আলোচনা করো...",
                                color = MutedSlateText
                            )
                        },
                        minLines = 2,
                        maxLines = 5,
                        colors = craftingTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("crafting_question_input")
                    )

                    Button(
                        onClick = onGenerateFormula,
                        enabled = !state.isGeneratingFormula,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBlueStudy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("crafting_generate_formula_btn")
                    ) {
                        if (state.isGeneratingFormula) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("বানিয়ে লেখার কৌশল তৈরি হচ্ছে...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("কীভাবে বানিয়ে লিখবে দেখো", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Action 1 Result Card: 4-Step WBBSE Writing Formula
        state.formulaResult?.let { formula ->
            item(key = "craft_formula_result") {
                CraftingFormulaResultCard(
                    result = formula,
                    onCopy = {
                        val fullText = formatFormulaAsPlainText(formula)
                        clipboard.setText(AnnotatedString(fullText))
                        onShowToast("বানিয়ে লেখার কৌশল কপি হয়েছে!")
                    },
                    onExportPdf = {
                        onExportPdf(
                            "ক্রাফটিং_${formula.subject.bengaliName}_${formula.question.take(18)}",
                            "${formula.subject.bengaliName} — বানিয়ে লেখার কৌশল",
                            formula.engineSourceLabel,
                            formatFormulaAsPlainText(formula)
                        )
                    }
                )
            }
        }

        // 3. Action 2 Card: Handwritten Answer Photo Upload / Camera & Evaluation
        item(key = "craft_photo_check_card") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DarkSlateCard,
                border = BorderStroke(1.2.dp, WarmAmberQuiz.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelArtToolIcon(
                            tool = PixelToolIcon.BOARD_EXAMINER,
                            contentDescription = "Handwritten Check",
                            size = 24.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "৩. হাতে লেখা উত্তর ছবি তুলে যাচাই করো",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = WarmAmberQuiz
                            )
                            Text(
                                text = "নিজে বানিয়ে খাতায় লিখে ছবি দাও—AI সঠিকতা, সম্ভাব্য নম্বর ও ভুল/বাদ পড়া পয়েন্ট দেখাবে।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlateText
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = ::launchCamera,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("crafting_camera_btn")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = WarmAmberQuiz, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ক্যামেরা", color = OffWhiteText, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = ::launchGallery,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("crafting_gallery_btn")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = RoyalBlueStudy, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("গ্যালারি", color = OffWhiteText, fontWeight = FontWeight.Bold)
                        }
                    }

                    state.photoPreviewBitmap?.let { bmp ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(DeepNavyBackground)
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Handwritten answer preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(180.dp)
                            )
                            IconButton(
                                onClick = onClearHandwrittenPhoto,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .background(DeepNavyBackground.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                                    .testTag("crafting_clear_photo_btn")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = OffWhiteText)
                            }
                        }
                    }

                    Button(
                        onClick = onEvaluateHandwrittenPhoto,
                        enabled = !state.isCheckingPhoto && state.photoPreviewBitmap != null,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarmAmberQuiz,
                            contentColor = DeepNavyBackground
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("crafting_check_photo_btn")
                    ) {
                        if (state.isCheckingPhoto) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.2.dp,
                                color = DeepNavyBackground
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("খাতার ছবি যাচাই হচ্ছে...", fontWeight = FontWeight.ExtraBold)
                        } else {
                            Icon(Icons.Rounded.FactCheck, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("হাতে লেখা উত্তর ছবি তুলে যাচাই করো", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Action 2 Result Card: Handwritten Evaluation Report
        state.photoCheckResult?.let { report ->
            item(key = "craft_photo_result") {
                CraftingPhotoReportCard(report = report)
            }
        }
    }
}

@Composable
private fun CraftingFormulaResultCard(
    result: CraftingFormulaResult,
    onCopy: () -> Unit,
    onExportPdf: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DarkSlateCard,
        border = BorderStroke(1.3.dp, EmeraldGreenProgress.copy(alpha = 0.60f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("crafting_formula_result_card")
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "✍️ বানিয়ে লেখার ৪-ধাপ WBBSE ফর্মুলা",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldGreenProgress
                    )
                    Text(
                        text = result.engineSourceLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlateText
                    )
                }
                Row {
                    IconButton(onClick = onCopy) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy formula", tint = OffWhiteText)
                    }
                    IconButton(onClick = onExportPdf) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Export PDF", tint = CoralRedVvi)
                    }
                }
            }

            FormulaStepBox(
                badge = "১) সূচনা (Introduction Hook)",
                accent = RoyalBlueStudy,
                body = result.introHookBn
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DarkSlateContainerLow,
                border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.40f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "২) মূল পয়েন্টসমূহ ও কী-ওয়ার্ড (মনে রাখার বুলেট)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldGreenProgress
                    )
                    result.keyPointsBn.forEachIndexed { idx, pt ->
                        Text(
                            text = "• $pt",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OffWhiteText
                        )
                    }
                }
            }

            FormulaStepBox(
                badge = "৩) উপসংহার (Smart Conclusion)",
                accent = WarmAmberQuiz,
                body = result.conclusionBn
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = WarmAmberContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TipsAndUpdates,
                        contentDescription = null,
                        tint = WarmAmberQuiz,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "৪) বানিয়ে লেখার গোপন টিপস",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = WarmAmberQuiz
                        )
                        Text(
                            text = result.secretTipsBn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OffWhiteText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormulaStepBox(badge: String, accent: Color, body: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkSlateContainerLow,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.40f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = OffWhiteText
            )
        }
    }
}

@Composable
private fun CraftingPhotoReportCard(report: CraftingPhotoCheckResult) {
    val scoreColor = when {
        report.accuracyPercent >= 75 -> EmeraldGreenProgress
        report.accuracyPercent >= 50 -> WarmAmberQuiz
        else -> CoralRedVvi
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DarkSlateCard,
        border = BorderStroke(1.4.dp, scoreColor.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("crafting_photo_report_card")
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "📋 হাতে লেখা উত্তর যাচাই রিপোর্ট",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MutedSlateText
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = scoreColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, scoreColor.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = report.scoreHeadlineBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = scoreColor
                    )
                    LinearProgressIndicator(
                        progress = { (report.accuracyPercent / 100f).coerceIn(0f, 1f) },
                        color = scoreColor,
                        trackColor = DarkSlateElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                    Text(
                        text = report.engineSourceLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlateText
                    )
                }
            }

            // Strengths
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldGreenContainer.copy(alpha = 0.40f),
                border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldGreenProgress, modifier = Modifier.size(18.dp))
                        Text(
                            text = "কী কী ঠিক হয়েছে",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldGreenProgress
                        )
                    }
                    report.strengthsBn.forEach { item ->
                        Text(text = "✓ $item", style = MaterialTheme.typography.bodyMedium, color = OffWhiteText)
                    }
                }
            }

            // Corrections & Missing WBBSE keywords
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CoralRedContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, CoralRedVvi.copy(alpha = 0.50f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "⚠️ কী কী ভুল হয়েছে বা কী বাদ পড়েছে (WBBSE কী-ওয়ার্ড)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = CoralRedVvi
                    )
                    report.correctionsAndMissingBn.forEach { item ->
                        Text(text = "• $item", style = MaterialTheme.typography.bodyMedium, color = OffWhiteText)
                    }
                }
            }
        }
    }
}

// ==================== TAB 2: "অল-ইন-ওয়ান মাস্টার উত্তর" ====================

@Composable
internal fun AllInOneMergerTabContent(
    state: CraftingUiState,
    onSelectSubject: (WbbseSubject) -> Unit,
    onUpdateChapter: (String) -> Unit,
    onUpdateQuestion: (Int, String) -> Unit,
    onGenerateMasterAnswer: () -> Unit,
    onExportPdf: (String, String, String, String) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val subjectChapters = remember(state.mergeSubject) {
        ShortMasterLocalBank.getChaptersForSubject(state.mergeSubject)
    }

    LazyColumn(
        modifier = modifier.testTag("crafting_tab2_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Subject & Chapter Selector
        item(key = "merge_subject_chapter") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DarkSlateCard,
                border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "১. বিষয় ও অধ্যায় নির্বাচন করো",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = OffWhiteText
                    )
                    CraftingSubjectChipRow(
                        selectedSubject = state.mergeSubject,
                        onSelectSubject = onSelectSubject,
                        tagPrefix = "merge_subj"
                    )

                    if (subjectChapters.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(subjectChapters, key = { it.chapterName }) { ch ->
                                val selected = state.mergeChapter == ch.chapterName
                                FilterChip(
                                    selected = selected,
                                    onClick = { onUpdateChapter(ch.chapterName) },
                                    label = {
                                        Text(
                                            text = ch.chapterName,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldGreenContainer,
                                        selectedLabelColor = EmeraldGreenProgress
                                    )
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.mergeChapter,
                        onValueChange = onUpdateChapter,
                        singleLine = true,
                        label = { Text("অধ্যায়ের নাম (ঐচ্ছিক)", color = MutedSlateText) },
                        placeholder = { Text("যেমন: প্রতিরোধ ও বিদ্রোহ / নদীর কাজ", color = MutedSlateText) },
                        colors = craftingTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("crafting_merge_chapter_input")
                    )
                }
            }
        }

        // 2. Four Dynamic Question Boxes (min 2 required, up to 4 optional)
        item(key = "merge_questions_card") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DarkSlateCard,
                border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.50f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "২. ২ থেকে ৪টি সম্পর্কিত বড় প্রশ্ন (৫/৮ নম্বর) লেখো",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = OffWhiteText
                    )
                    Text(
                        text = "কমপক্ষে প্রশ্ন ১ ও প্রশ্ন ২ আবশ্যিক — প্রশ্ন ৩ ও ৪ ঐচ্ছিক। সব মিলিয়ে ১টি স্মার্ট মাস্টার উত্তর তৈরি হবে!",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlateText
                    )

                    val questionInputs = listOf(
                        Triple(1, "প্রশ্ন ১ (আবশ্যিক) *", state.mergeQuestion1),
                        Triple(2, "প্রশ্ন ২ (আবশ্যিক) *", state.mergeQuestion2),
                        Triple(3, "প্রশ্ন ৩ (ঐচ্ছিক)", state.mergeQuestion3),
                        Triple(4, "প্রশ্ন ৪ (ঐচ্ছিক)", state.mergeQuestion4)
                    )
                    questionInputs.forEach { (idx, label, value) ->
                        OutlinedTextField(
                            value = value,
                            onValueChange = { onUpdateQuestion(idx, it) },
                            label = { Text(label, color = MutedSlateText) },
                            minLines = 1,
                            maxLines = 3,
                            colors = craftingTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("crafting_merge_q$idx")
                        )
                    }

                    Button(
                        onClick = onGenerateMasterAnswer,
                        enabled = !state.isGeneratingMasterAnswer && state.enteredMergeQuestions.size >= 2,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBlueStudy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("crafting_generate_master_btn")
                    ) {
                        if (state.isGeneratingMasterAnswer) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("অল-ইন-ওয়ান মাস্টার উত্তর তৈরি হচ্ছে...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Rounded.MergeType, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("একটি মাস্টার উত্তর তৈরি করো", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // 3. Unified Master Answer Result Card + Bottom Exam Hall Guide
        state.masterAnswerResult?.let { master ->
            item(key = "merge_master_result") {
                CraftingMasterAnswerCard(
                    result = master,
                    onCopy = {
                        val plain = formatMasterAnswerAsPlainText(master)
                        clipboard.setText(AnnotatedString(plain))
                        onShowToast("অল-ইন-ওয়ান মাস্টার উত্তর কপি হয়েছে!")
                    },
                    onExportPdf = {
                        onExportPdf(
                            "মাস্টার_উত্তর_${master.subject.bengaliName}_${master.chapterName.take(18)}",
                            master.titleBn,
                            "${master.subject.bengaliName} • ${master.engineSourceLabel}",
                            formatMasterAnswerAsPlainText(master)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun CraftingMasterAnswerCard(
    result: CraftingMasterAnswerResult,
    onCopy: () -> Unit,
    onExportPdf: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DarkSlateCard,
        border = BorderStroke(1.4.dp, RoyalBlueStudy.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("crafting_master_result_card")
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = result.titleBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = OffWhiteText
                    )
                    Text(
                        text = "${result.subject.bengaliName} • ${result.mergedQuestions.size}টি প্রশ্নের সমন্বিত উত্তর • ${result.engineSourceLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGreenProgress
                    )
                }
                Row {
                    IconButton(onClick = onCopy) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy master answer", tint = OffWhiteText)
                    }
                    IconButton(onClick = onExportPdf) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Export master answer PDF", tint = CoralRedVvi)
                    }
                }
            }

            HorizontalDivider(color = DarkSlateBorder)

            result.sections.forEach { section ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkSlateContainerLow,
                    border = BorderStroke(1.dp, DarkSlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = section.headingBn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalBlueStudy
                        )
                        Text(
                            text = section.bodyBn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OffWhiteText
                        )
                    }
                }
            }

            // Highlighted Exam Hall Guide at the Bottom
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = WarmAmberContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.3.dp, WarmAmberQuiz.copy(alpha = 0.70f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("crafting_exam_hall_guide")
            ) {
                Column(
                    modifier = Modifier.padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, tint = WarmAmberQuiz, modifier = Modifier.size(19.dp))
                        Text(
                            text = "পরীক্ষার হলে কোন প্রশ্ন এলে কোন প্যারাগ্রাফ লিখবে",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = WarmAmberQuiz
                        )
                    }
                    result.examHallGuideBn.forEach { guideLine ->
                        Text(
                            text = "➤ $guideLine",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = OffWhiteText
                        )
                    }
                }
            }
        }
    }
}

// ==================== Shared Helpers ====================

@Composable
private fun CraftingSubjectChipRow(
    selectedSubject: WbbseSubject,
    onSelectSubject: (WbbseSubject) -> Unit,
    tagPrefix: String
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(CraftingSupportedSubjects, key = { it.id }) { subject ->
            val selected = selectedSubject == subject
            FilterChip(
                selected = selected,
                onClick = { onSelectSubject(subject) },
                label = { Text(subject.bengaliName, fontWeight = FontWeight.Bold) },
                leadingIcon = {
                    PixelArtSubjectIcon(
                        subject = subject,
                        contentDescription = null,
                        size = 18.dp
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = DarkSlateContainerLow,
                    labelColor = OffWhiteText,
                    selectedContainerColor = subject.accentColor,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("${tagPrefix}_${subject.id}")
            )
        }
    }
}

@Composable
private fun craftingTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = OffWhiteText,
    unfocusedTextColor = OffWhiteText,
    focusedBorderColor = RoyalBlueStudy,
    unfocusedBorderColor = DarkSlateBorder,
    focusedContainerColor = DeepNavyBackground,
    unfocusedContainerColor = DeepNavyBackground,
    cursorColor = WarmAmberQuiz
)

private fun formatFormulaAsPlainText(r: CraftingFormulaResult): String = buildString {
    appendLine("প্রশ্ন (${r.subject.bengaliName}): ${r.question}")
    appendLine()
    appendLine("১) সূচনা (Introduction Hook):")
    appendLine(r.introHookBn)
    appendLine()
    appendLine("২) মূল পয়েন্টসমূহ ও কী-ওয়ার্ড:")
    r.keyPointsBn.forEach { appendLine("• $it") }
    appendLine()
    appendLine("৩) উপসংহার (Smart Conclusion):")
    appendLine(r.conclusionBn)
    appendLine()
    appendLine("৪) বানিয়ে লেখার গোপন টিপস:")
    appendLine(r.secretTipsBn)
}

private fun formatMasterAnswerAsPlainText(r: CraftingMasterAnswerResult): String = buildString {
    appendLine(r.titleBn)
    appendLine("বিষয়: ${r.subject.bengaliName} • অধ্যায়: ${r.chapterName}")
    appendLine()
    r.sections.forEach { sec ->
        appendLine("## ${sec.headingBn}")
        appendLine(sec.bodyBn)
        appendLine()
    }
    appendLine("পরীক্ষার হলে কোন প্রশ্ন এলে কোন প্যারাগ্রাফ লিখবে:")
    r.examHallGuideBn.forEach { appendLine("➤ $it") }
}
