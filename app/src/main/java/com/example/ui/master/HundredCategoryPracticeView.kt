package com.example.ui.master

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.OnlineApiKeyStore
import com.example.data.exam.ExamVaultManager
import com.example.data.master.WbbseCategoryQuestionEngine
import com.example.model.ExamVaultQuestionItem
import com.example.model.OnlineExamQuestion
import com.example.model.OnlineExamQuestionType
import com.example.model.OnlineExamResultReport
import com.example.model.WbbseExamCategory
import com.example.model.WbbseMarkDistribution
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.WarmAmberQuiz
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HundredCategoryPracticeView(
    category: WbbseExamCategory,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val availableSpecs = remember(category) { WbbseMarkDistribution.getTypesForCategory(category) }
    var selectedType by remember(category) {
        mutableStateOf(availableSpecs.firstOrNull()?.type ?: OnlineExamQuestionType.MCQ)
    }
    val countChoices = remember { listOf(10, 20, 30, 40, 50, 60) }
    var selectedCount by remember(category) { mutableStateOf(10) }

    var isGenerating by remember(category) { mutableStateOf(false) }
    var questions by remember(category) { mutableStateOf<List<OnlineExamQuestion>>(emptyList()) }
    val mcqAnswers = remember(category) { mutableStateMapOf<String, Int>() }
    val typedAnswers = remember(category) { mutableStateMapOf<String, String>() }
    val revealedHints = remember(category) { mutableStateMapOf<String, Boolean>() }
    var resultReport by remember(category) { mutableStateOf<OnlineExamResultReport?>(null) }

    fun generateSet() {
        if (isGenerating) return
        isGenerating = true
        resultReport = null
        mcqAnswers.clear()
        typedAnswers.clear()
        revealedHints.clear()

        scope.launch {
            val normalizedType = WbbseMarkDistribution.normalizeType(category, selectedType)
            val onlineList = if (OnlineApiKeyStore.hasActiveApiKey()) {
                runCatching {
                    WbbseCategoryQuestionEngine.generateOnlineCategoryQuestions(
                        appContext = context.applicationContext,
                        category = category,
                        questionType = normalizedType,
                        count = selectedCount
                    )
                }.getOrDefault(emptyList())
            } else {
                emptyList()
            }

            val finalPaper = if (onlineList.size >= selectedCount) {
                onlineList.take(selectedCount)
            } else {
                val offlinePool = WbbseCategoryQuestionEngine.buildOnlineQuestions(
                    category = category,
                    questionType = normalizedType,
                    count = selectedCount
                )
                val seenStems = onlineList.map { it.questionText.trim().lowercase() }.toMutableSet()
                val combined = onlineList.toMutableList()
                for (item in offlinePool) {
                    if (combined.size >= selectedCount) break
                    if (seenStems.add(item.questionText.trim().lowercase())) {
                        combined.add(item.copy(number = combined.size + 1))
                    }
                }
                combined.mapIndexed { idx, q -> q.copy(number = idx + 1) }
            }

            questions = finalPaper
            isGenerating = false
            val modeMsg = if (onlineList.isNotEmpty()) {
                "✨ ${category.shortPillBn}-এর ${finalPaper.size}টি নতুন প্রশ্ন তৈরি হয়েছে"
            } else {
                "⚡ ${category.shortPillBn}-এর ${finalPaper.size}টি WBBSE প্রশ্ন লোড হয়েছে"
            }
            onShowMessage(modeMsg)
        }
    }

    fun submitAndEvaluate() {
        if (questions.isEmpty()) return
        val normalizedType = WbbseMarkDistribution.normalizeType(category, selectedType)
        val report = WbbseCategoryQuestionEngine.gradeOnlineQuestionsOffline(
            sessionId = "hundred_cat_${System.currentTimeMillis()}",
            category = category,
            questionType = normalizedType,
            chaptersLabelBn = category.titleBn,
            questions = questions,
            mcqAnswers = mcqAnswers.toMap(),
            typedAnswers = typedAnswers.toMap(),
            attachedPhotoPaths = emptyMap()
        )
        resultReport = report

        val vaultQuestions = questions.mapIndexed { idx, q ->
            val eval = report.questionResults.getOrNull(idx)
            val userAns = if (q.options.size >= 4) {
                mcqAnswers[q.id]?.let { optIdx -> q.options.getOrNull(optIdx) } ?: "উত্তর দেওয়া হয়নি"
            } else {
                typedAnswers[q.id]?.trim().takeUnless { it.isNullOrBlank() } ?: "উত্তর লেখা হয়নি"
            }
            val correctAns = if (q.options.size >= 4) {
                q.options.getOrElse(q.correctOptionIndex) { q.modelAnswerBn }
            } else {
                q.modelAnswerBn
            }
            ExamVaultQuestionItem(
                questionText = q.questionText,
                options = q.options,
                userSelectedAnswer = userAns,
                correctAnswer = correctAns,
                isCorrect = eval?.isCorrect ?: false,
                explanation = eval?.mistakeSummaryBn?.ifBlank { eval.feedbackBn } ?: q.explanationBn
            )
        }

        ExamVaultManager.saveExamRecord(
            context = context,
            examTitle = "${category.shortPillBn} (${questions.size} প্রশ্ন)",
            sourceChannel = "১০০-তে ১০০ সেট",
            subjectNameBn = category.subjectHintLabelBn(),
            chapterName = category.titleBn,
            score = report.totalObtained,
            maxMarks = report.totalMaxMarks,
            correctCount = report.correctCount,
            wrongCount = report.wrongCount,
            questions = vaultQuestions
        )
        onShowMessage("✔ ফলাফল ভল্টে সংরক্ষিত হয়েছে: ${report.totalObtained}/${report.totalMaxMarks}")
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("hundred_category_practice_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Category Summary Header
        item(key = "cat_header") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = category.accentColor.copy(alpha = 0.12f)),
                border = BorderStroke(1.dp, category.accentColor.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = category.titleBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = category.accentColor
                    )
                    Text(
                        text = category.marksSummaryBn,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = category.blueprintSummaryBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Configuration Card (Question Type + Count + Generate CTA)
        item(key = "cat_config") {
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
                    Text(
                        text = "১. প্রশ্নের ধরন (বোর্ড মার্কস সহ):",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableSpecs.forEach { spec ->
                            FilterChip(
                                selected = selectedType == spec.type,
                                onClick = { selectedType = spec.type },
                                label = { Text("${spec.labelBn} (${spec.marksBadgeBn})") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("hundred_cat_type_${spec.type.id}")
                            )
                        }
                    }

                    Text(
                        text = "২. প্রশ্নের সংখ্যা:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        countChoices.forEach { count ->
                            FilterChip(
                                selected = selectedCount == count,
                                onClick = { selectedCount = count },
                                label = { Text("${count}টি") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("hundred_cat_count_$count")
                            )
                        }
                    }

                    Button(
                        onClick = { generateSet() },
                        enabled = !isGenerating,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldGreenProgress,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("hundred_cat_generate_btn")
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("প্রশ্নপত্র তৈরি হচ্ছে...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "✨ জেনারেট ও প্র্যাকটিস শুরু করো",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        val activeReport = resultReport
        if (activeReport != null) {
            item(key = "cat_result_banner") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldGreenProgress.copy(alpha = 0.14f)),
                    border = BorderStroke(1.5.dp, EmeraldGreenProgress.copy(alpha = 0.55f))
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
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldGreenProgress
                            )
                            Text(
                                text = "প্রাপ্ত নম্বর: ${activeReport.totalObtained} / ${activeReport.totalMaxMarks} (${activeReport.accuracyPercent}%)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreenProgress
                            )
                        }
                        Text(
                            text = activeReport.overallVerdictBn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "সঠিক: ${activeReport.correctCount}টি • ভুল/উন্নয়নযোগ্য: ${activeReport.wrongCount}টি • ভল্টে সংরক্ষিত ✔",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { generateSet() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("hundred_cat_restart_btn")
                        ) {
                            Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("🔄 নতুন সেট শুরু করো", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            items(activeReport.questionResults, key = { "res_${it.questionId}" }) { eval ->
                val q = questions.firstOrNull { it.id == eval.questionId }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (eval.isCorrect) EmeraldGreenProgress.copy(alpha = 0.5f)
                        else WarmAmberQuiz.copy(alpha = 0.6f)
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
                                text = "প্রশ্ন ${eval.questionNumber}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = OnlineCobalt
                            )
                            Text(
                                text = "${eval.obtainedMarks} / ${eval.maxMarks} নম্বর",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (eval.isCorrect) EmeraldGreenProgress else WarmAmberQuiz
                            )
                        }
                        if (q != null) {
                            Text(
                                text = q.questionText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = eval.mistakeSummaryBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "✅ আদর্শ উত্তর: ${eval.modelAnswerBn}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        } else if (questions.isNotEmpty()) {
            items(questions, key = { it.id }) { q ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "প্রশ্ন ${q.number} • ${q.chapterName}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnlineCobalt,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = EmeraldGreenProgress.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${q.marks} নম্বর",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldGreenProgress,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = q.questionText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (q.options.size >= 4) {
                            val selectedOpt = mcqAnswers[q.id]
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                q.options.forEachIndexed { optIdx, optText ->
                                    val isSelected = selectedOpt == optIdx
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) OnlineCobalt.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) OnlineCobalt else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { mcqAnswers[q.id] = optIdx }
                                            .testTag("hundred_cat_q_${q.number}_opt_$optIdx")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { mcqAnswers[q.id] = optIdx }
                                            )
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
                        } else {
                            OutlinedTextField(
                                value = typedAnswers[q.id].orEmpty(),
                                onValueChange = { typedAnswers[q.id] = it },
                                placeholder = { Text("এখানে বোর্ড স্ট্যান্ডার্ড উত্তর লেখো (${q.marks} নম্বর)...") },
                                minLines = 3,
                                maxLines = 6,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("hundred_cat_q_${q.number}_input")
                            )

                            val hintVisible = revealedHints[q.id] == true
                            TextButton(
                                onClick = { revealedHints[q.id] = !hintVisible },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (hintVisible) "আদর্শ উত্তর লুকাও" else "💡 আদর্শ উত্তর ও পয়েন্ট দেখো")
                            }

                            if (hintVisible) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Text(
                                    text = q.modelAnswerBn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item(key = "cat_submit_row") {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = { submitAndEvaluate() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OnlineCobalt,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("hundred_cat_submit_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "✔ উত্তর জমা দাও ও স্কোর দেখো",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
