package com.example.ui.iq

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MasterDataEntity
import com.example.data.master.IqStudioBlueprint
import com.example.data.master.IqStudioEngine
import com.example.data.media.NotebookImageHelper
import com.example.model.IqBoardExamResult
import com.example.model.IqBoardQuestion
import com.example.model.IqBoardQuestionFormat
import com.example.model.IqTestSize
import com.example.model.WbbseSubject
import com.example.ui.theme.CoralRedVvi
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.WarmAmberQuiz
import kotlinx.coroutines.launch

private val IqIndigoAccent = Color(0xFF4F46E5)
private val IqGoldAccent = Color(0xFFF59E0B)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IqStudioExamTab(
    subject: WbbseSubject,
    chapterFilter: String?,
    masterNotes: List<MasterDataEntity>,
    onPrepareSystemPicker: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val blueprintStatus = remember(subject, chapterFilter) {
        IqStudioBlueprint.getBlueprintStatus(subject, chapterFilter)
    }

    var selectedSize by remember(subject) { mutableStateOf(IqTestSize.TEN) }
    var questions by remember(subject, chapterFilter) { mutableStateOf<List<IqBoardQuestion>>(emptyList()) }
    var examResult by remember(subject, chapterFilter) { mutableStateOf<IqBoardExamResult?>(null) }

    val selectedOptions = remember(subject, chapterFilter) { mutableStateMapOf<String, Int>() }
    val selectedBooleans = remember(subject, chapterFilter) { mutableStateMapOf<String, Boolean>() }
    val typedAnswers = remember(subject, chapterFilter) { mutableStateMapOf<String, String>() }
    val supportingStatements = remember(subject, chapterFilter) { mutableStateMapOf<String, String>() }
    val columnMatchSelections = remember(subject, chapterFilter) { mutableStateMapOf<String, Map<Int, String>>() }
    val attachedPhotoPaths = remember(subject, chapterFilter) { mutableStateMapOf<String, String>() }

    var pendingPhotoQuestionId by remember { mutableStateOf<String?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val qId = pendingPhotoQuestionId
        if (uri != null && qId != null) {
            scope.launch {
                val bmp = NotebookImageHelper.loadScaledBitmap(context, uri)
                val savedPath = bmp?.let { NotebookImageHelper.persistThumbnail(context, it) }
                if (savedPath != null) {
                    attachedPhotoPaths[qId] = savedPath
                    onShowMessage("📷 খাতার ছবি প্রশ্নটিতে যুক্ত হয়েছে")
                }
            }
        }
    }

    fun startNewPaper() {
        selectedOptions.clear()
        selectedBooleans.clear()
        typedAnswers.clear()
        supportingStatements.clear()
        columnMatchSelections.clear()
        attachedPhotoPaths.clear()
        examResult = null
        val paper = IqStudioEngine.buildBoardExamPaper(
            subject = subject,
            chapterFilter = chapterFilter,
            testSize = selectedSize,
            masterNotes = masterNotes
        )
        questions = paper
        val totalM = paper.sumOf { it.marks }
        onShowMessage("📝 ${subject.bengaliName} (${paper.size}টি প্রশ্ন • মোট $totalM নম্বর) প্রশ্নপত্র তৈরি হয়েছে!")
    }

    fun submitPaper() {
        if (questions.isEmpty()) return
        val res = IqStudioEngine.evaluateAndSaveBoardExam(
            context = context,
            subject = subject,
            testSize = selectedSize,
            chapterFilter = chapterFilter,
            questions = questions,
            selectedOptions = selectedOptions.toMap(),
            selectedBooleans = selectedBooleans.toMap(),
            typedAnswers = typedAnswers.toMap(),
            supportingStatements = supportingStatements.toMap(),
            columnMatchSelections = columnMatchSelections.toMap(),
            attachedPhotoPaths = attachedPhotoPaths.toMap()
        )
        examResult = res
        onShowMessage("✔ মূল্যায়ন সম্পন্ন ও ভল্টে সেভ হয়েছে: ${res.obtainedMarks}/${res.maxMarks}")
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("iq_board_exam_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "iq_exam_setup_card") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, IqIndigoAccent.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "📝 হুবহু মাধ্যমিক বোর্ড পরীক্ষা (${subject.bengaliName})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = IqGoldAccent
                    )
                    Text(
                        text = blueprintStatus.allowedFormatsSummaryBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val restriction = blueprintStatus.restrictionBadgeBn
                    Surface(
                        color = (if (restriction != null) WarmAmberQuiz else EmeraldGreenProgress).copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            (if (restriction != null) WarmAmberQuiz else EmeraldGreenProgress).copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = restriction ?: "✔ ${blueprintStatus.marksSummaryBn}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (restriction != null) WarmAmberQuiz else EmeraldGreenProgress,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IqTestSize.entries.forEach { sizeOption ->
                            FilterChip(
                                selected = selectedSize == sizeOption,
                                onClick = { selectedSize = sizeOption },
                                label = { Text(sizeOption.labelBn, fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("iq_test_size_${sizeOption.name.lowercase()}")
                            )
                        }
                    }

                    Button(
                        onClick = { startNewPaper() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IqIndigoAccent,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("iq_start_board_exam_btn")
                    ) {
                        Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (questions.isEmpty()) "▶ বোর্ড পরীক্ষা শুরু করো" else "🔄 নতুন প্রশ্নপত্র তৈরি করো",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        val currentResult = examResult
        if (currentResult != null) {
            item(key = "iq_exam_result_summary") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CoralRedVvi.copy(alpha = 0.10f)),
                    border = BorderStroke(1.5.dp, CoralRedVvi.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldGreenProgress)
                            Text(
                                text = "✒️ লাল-কালি ফলাফল: ${currentResult.obtainedMarks} / ${currentResult.maxMarks} (${currentResult.accuracyPercent}%)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CoralRedVvi
                            )
                        }
                        Text(
                            text = currentResult.verdictBn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "সঠিক: ${currentResult.correctCount} • উন্নয়নযোগ্য: ${currentResult.wrongCount} • 📊 পরীক্ষার ইতিহাস ও ভল্টে সংরক্ষিত ✔",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldGreenProgress,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedButton(
                            onClick = { startNewPaper() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("iq_retake_exam_btn")
                        ) {
                            Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আবার নতুন বোর্ড মক টেস্ট দাও", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            items(currentResult.evaluations, key = { "iq_eval_${it.questionId}" }) { ev ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (ev.isCorrect) EmeraldGreenProgress.copy(alpha = 0.55f) else CoralRedVvi.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "প্রশ্ন ${ev.questionNumber} • ${ev.format.badgeBn}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = OnlineCobalt
                            )
                            Text(
                                text = "${ev.obtainedMarks} / ${ev.maxMarks}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (ev.isCorrect) EmeraldGreenProgress else CoralRedVvi
                            )
                        }
                        Text(
                            text = "তোমার উত্তর: ${ev.userResponseSummary}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = ev.redPenNoteBn,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (ev.isCorrect) EmeraldGreenProgress else CoralRedVvi
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "✅ আদর্শ উত্তর: ${ev.modelAnswerBn}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        } else if (questions.isEmpty()) {
            item(key = "iq_exam_empty_guide") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = IqIndigoAccent.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, IqIndigoAccent.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "🎯 ${subject.bengaliName} — অনুমোদিত WBBSE বোর্ড ফরম্যাট:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = IqGoldAccent
                        )
                        Text(
                            text = buildSubjectGuideBullets(subject, blueprintStatus.restrictionBadgeBn),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            item(key = "iq_paper_header") {
                val totalMarks = questions.sumOf { it.marks }
                Surface(
                    color = IqGoldAccent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, IqGoldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${subject.bengaliName} • ${questions.size}টি প্রশ্ন",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = IqGoldAccent
                        )
                        Text(
                            text = "পূর্ণমান: $totalMarks নম্বর",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreenProgress
                        )
                    }
                }
            }

            items(questions, key = { it.id }) { q ->
                IqBoardQuestionCard(
                    question = q,
                    selectedOption = selectedOptions[q.id],
                    selectedBoolean = selectedBooleans[q.id],
                    typedAnswer = typedAnswers[q.id].orEmpty(),
                    supportingStatement = supportingStatements[q.id].orEmpty(),
                    matchSelections = columnMatchSelections[q.id].orEmpty(),
                    attachedPhotoPath = attachedPhotoPaths[q.id],
                    onSelectOption = { selectedOptions[q.id] = it },
                    onSelectBoolean = { selectedBooleans[q.id] = it },
                    onUpdateTypedAnswer = { typedAnswers[q.id] = it },
                    onUpdateSupportingStatement = { supportingStatements[q.id] = it },
                    onSelectMatchPair = { leftIdx, rightVal ->
                        val updated = columnMatchSelections[q.id].orEmpty().toMutableMap()
                        updated[leftIdx] = rightVal
                        columnMatchSelections[q.id] = updated
                    },
                    onAttachPhoto = {
                        pendingPhotoQuestionId = q.id
                        onPrepareSystemPicker()
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onClearPhoto = { attachedPhotoPaths.remove(q.id) }
                )
            }

            item(key = "iq_submit_exam_row") {
                Button(
                    onClick = { submitPaper() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreenProgress,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("iq_submit_board_exam_btn")
                ) {
                    Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("✔ লাল-কালি মূল্যায়ন ও ভল্টে সেভ করো", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun IqBoardQuestionCard(
    question: IqBoardQuestion,
    selectedOption: Int?,
    selectedBoolean: Boolean?,
    typedAnswer: String,
    supportingStatement: String,
    matchSelections: Map<Int, String>,
    attachedPhotoPath: String?,
    onSelectOption: (Int) -> Unit,
    onSelectBoolean: (Boolean) -> Unit,
    onUpdateTypedAnswer: (String) -> Unit,
    onUpdateSupportingStatement: (String) -> Unit,
    onSelectMatchPair: (Int, String) -> Unit,
    onAttachPhoto: () -> Unit,
    onClearPhoto: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                Surface(
                    color = IqIndigoAccent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "প্রশ্ন ${question.number} • ${question.format.badgeBn}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = IqGoldAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = EmeraldGreenProgress.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${question.marks} নম্বর",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldGreenProgress,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = question.chapter,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (question.passageExcerpt.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OnlineCobalt.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = question.passageExcerpt,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (question.assertionText.isNotBlank()) {
                Surface(
                    color = WarmAmberQuiz.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = question.assertionText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Text(
                text = question.prompt,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            when (question.format) {
                IqBoardQuestionFormat.COLUMN_MATCH -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        question.matchPairs.forEach { pair ->
                            var expanded by remember(question.id, pair.leftIndex) { mutableStateOf(false) }
                            val chosenRight = matchSelections[pair.leftIndex]
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${pair.leftIndex + 1}. ${pair.leftText}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(modifier = Modifier.weight(1.1f)) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (chosenRight != null) IqIndigoAccent.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(
                                                1.dp,
                                                if (chosenRight != null) IqIndigoAccent else MaterialTheme.colorScheme.outline
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .clickable { expanded = true }
                                                .testTag("iq_match_${question.id}_${pair.leftIndex}")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = chosenRight ?: "খ-স্তম্ভ বাছো…",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.ArrowDropDown,
                                                    contentDescription = "Select Column B"
                                                )
                                            }
                                        }
                                        DropdownMenu(
                                            expanded = expanded,
                                            onDismissRequest = { expanded = false }
                                        ) {
                                            question.shuffledRightOptions.forEach { optRight ->
                                                DropdownMenuItem(
                                                    text = { Text(optRight, style = MaterialTheme.typography.bodySmall) },
                                                    onClick = {
                                                        onSelectMatchPair(pair.leftIndex, optRight)
                                                        expanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                IqBoardQuestionFormat.TRUE_FALSE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val trueSelected = selectedBoolean == true
                        val falseSelected = selectedBoolean == false
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (trueSelected) EmeraldGreenProgress.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = BorderStroke(
                                1.5.dp,
                                if (trueSelected) EmeraldGreenProgress else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable { onSelectBoolean(true) }
                                .testTag("iq_tf_true_${question.id}")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "✔ সত্য / শুদ্ধ",
                                    fontWeight = FontWeight.Bold,
                                    color = if (trueSelected) EmeraldGreenProgress else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (falseSelected) CoralRedVvi.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = BorderStroke(
                                1.5.dp,
                                if (falseSelected) CoralRedVvi else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable { onSelectBoolean(false) }
                                .testTag("iq_tf_false_${question.id}")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "✘ মিথ্যা / অশুদ্ধ",
                                    fontWeight = FontWeight.Bold,
                                    color = if (falseSelected) CoralRedVvi else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                IqBoardQuestionFormat.ENGLISH_UNSEEN_TF_SS -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val tSel = selectedBoolean == true
                        val fSel = selectedBoolean == false
                        FilterChip(
                            selected = tSel,
                            onClick = { onSelectBoolean(true) },
                            label = { Text("T (True)", fontWeight = FontWeight.Bold) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("iq_en_t_${question.id}")
                        )
                        FilterChip(
                            selected = fSel,
                            onClick = { onSelectBoolean(false) },
                            label = { Text("F (False)", fontWeight = FontWeight.Bold) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("iq_en_f_${question.id}")
                        )
                    }
                    OutlinedTextField(
                        value = supportingStatement,
                        onValueChange = onUpdateSupportingStatement,
                        label = { Text("Supporting Statement (উদ্ধৃতি লেখো)") },
                        placeholder = { Text("Copy the exact supporting sentence from the passage...") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("iq_en_ss_input_${question.id}")
                    )
                }

                IqBoardQuestionFormat.FILL_IN_BLANK -> {
                    OutlinedTextField(
                        value = typedAnswer,
                        onValueChange = onUpdateTypedAnswer,
                        label = { Text("শূন্যস্থানের সঠিক শব্দটি লেখো") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("iq_blank_input_${question.id}")
                    )
                }

                IqBoardQuestionFormat.ASSERTION_REASON,
                IqBoardQuestionFormat.MCQ -> {
                    val opts = if (question.format == IqBoardQuestionFormat.ASSERTION_REASON) question.reasonOptions else question.options
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        opts.forEachIndexed { optIdx, optText ->
                            val isSel = selectedOption == optIdx
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) IqIndigoAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSel) IqIndigoAccent else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectOption(optIdx) }
                                    .testTag("iq_opt_${question.id}_$optIdx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = isSel, onClick = { onSelectOption(optIdx) })
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                IqBoardQuestionFormat.SAQ,
                IqBoardQuestionFormat.LAQ -> {
                    if (question.diagramTip.isNotBlank()) {
                        Surface(
                            color = WarmAmberQuiz.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "✏️ চিত্র/বিন্যাস টিপস: ${question.diagramTip}",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmAmberQuiz,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = typedAnswer,
                        onValueChange = onUpdateTypedAnswer,
                        placeholder = { Text("বোর্ড স্ট্যান্ডার্ড উত্তর লেখো (${question.marks} নম্বর)...") },
                        minLines = if (question.marks >= 4) 4 else 2,
                        maxLines = 8,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("iq_subj_input_${question.id}")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onAttachPhoto,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("iq_attach_photo_${question.id}")
                        ) {
                            Icon(imageVector = Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (attachedPhotoPath != null) "📷 খাতার ছবি বদলাও" else "📷 খাতার ছবি যুক্ত করো")
                        }
                        if (attachedPhotoPath != null) {
                            IconButton(
                                onClick = onClearPhoto,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(imageVector = Icons.Rounded.Close, contentDescription = "Clear photo")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildSubjectGuideBullets(subject: WbbseSubject, restrictionBadge: String?): String {
    val base = when (subject) {
        WbbseSubject.BENGALI ->
            "• MCQ (১ নম্বর) ও VSAQ (১ নম্বর)\n• ব্যাখ্যামূলক প্রশ্ন (৩ নম্বর — ৬০ শব্দ)\n• নাটক 'মেবার পতন' [2028] / 'সিরাজদ্দৌলা' (৪ নম্বর) ও বঙ্গানুবাদ (৪ নম্বর)\n• গদ্য, পদ্য (শিবাজী উৎসব সহ), প্রবন্ধ, কোনি ও সংলাপ/প্রতিবেদন (৫ নম্বর)\n• প্রবন্ধ রচনা (১০ নম্বর — ৪০০ শব্দ)"
        WbbseSubject.ENGLISH ->
            "• Seen MCQ, Complete Sentences (1m) & Seen SAQ (2m)\n• Unseen MCQ (1m) & Unseen SAQ (2m)\n• Unseen True/False + Exact Supporting Statement (2 Marks)\n• Grammar (1m) & Vocabulary from Unseen (4 × 2 = 8 Marks)\n• Writing Skills (10 Marks)"
        WbbseSubject.MATHEMATICS ->
            "• MCQ (১ নম্বর), শূন্যস্থান পূরণ (১ নম্বর) ও সত্য/মিথ্যা (১ নম্বর)\n• সংক্ষিপ্ত প্রশ্ন / SAQ (strictly ২ নম্বর)\n• অধ্যায়-নির্ধারিত বড় প্রশ্ন (LAQ): পাটিগণিত/উপপাদ্য/সম্পাদ্য/উচ্চতা ও দূরত্ব (৫), পরিমিতি/রাশিবিজ্ঞান (৪), বীজগণিত/ত্রিকোণমিতি (৩)"
        WbbseSubject.PHYSICAL_SCIENCE ->
            "• MCQ (১ নম্বর), VSAQ (১ নম্বর), শূন্যস্থান পূরণ ও সত্য/মিথ্যা (১ নম্বর)\n• ক-স্তম্ভ ও খ-স্তম্ভ ইন্টারেক্টিভ মেলানো\n• SAQ (২ নম্বর) এবং দীর্ঘ গাণিতিক/রশ্মিচিত্র বড় প্রশ্ন (strictly ৩ নম্বর)"
        WbbseSubject.LIFE_SCIENCE ->
            "• MCQ (১ নম্বর), VSAQ (১ নম্বর), শূন্যস্থান পূরণ ও সত্য/মিথ্যা (১ নম্বর)\n• ক-স্তম্ভ ও খ-স্তম্ভ ইন্টারেক্টিভ মেলানো\n• SAQ (২ নম্বর) এবং ৩+২ বিভাজন ও চিহ্নিত চিত্রসহ বড় প্রশ্ন (৫ নম্বর)"
        WbbseSubject.HISTORY ->
            "• MCQ (১), VSAQ (১), শূন্যস্থান পূরণ ও সত্য/মিথ্যা (১)\n• ক-স্তম্ভ ও খ-স্তম্ভ মেলানো + বিবৃতি ও সঠিক ব্যাখ্যা (Assertion-Reason)\n• SAQ (২), বিশ্লেষণধর্মী প্রশ্ন (৪) ও রচনাধর্মী বড় প্রশ্ন (৮ নম্বর — কেবল অধ্যায় ২–৭)"
        WbbseSubject.GEOGRAPHY ->
            "• MCQ (১), VSAQ (১), শূন্যস্থান পূরণ ও শুদ্ধ/অশুদ্ধ (১)\n• ক-স্তম্ভ ও খ-স্তম্ভ ইন্টারেক্টিভ মেলানো\n• SAQ (২), ব্যাখ্যামূলক প্রশ্ন (৩) ও সচিত্র বড় প্রশ্ন (৫ নম্বর — কেবল অধ্যায় ১ ও ৫)"
    }
    return if (restrictionBadge != null) "$base\n\n⚠️ $restrictionBadge" else base
}

