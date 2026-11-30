package com.example.ui.exam

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ShortMasterAnswerState
import com.example.model.ShortMasterChallengeKind
import com.example.model.ShortMasterQuestion
import com.example.model.ShortMasterQuestionKind
import com.example.model.ShortMasterResultItem
import com.example.model.ShortMasterResultSummary
import com.example.model.ShortMasterUiState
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
import com.example.viewmodel.ShortMasterController

@Composable
internal fun ShortMasterActiveTestView(
    state: ShortMasterUiState,
    onSelectMcqOption: (String, Int) -> Unit,
    onUpdateSaqAnswer: (String, String) -> Unit,
    onCheckSaqAnswer: (String) -> Unit,
    onSetSaqSelfCheck: (String, Boolean) -> Unit,
    onPrevQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onSubmitTest: () -> Unit,
    onRequestExit: () -> Unit
) {
    val question = state.currentQuestion ?: return
    val total = state.activeQuestions.size
    val currentNum = state.currentIndex + 1
    val answerState = state.answers[question.id] ?: ShortMasterAnswerState()
    var showSubmitConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Distraction-Free Exam Top Bar with Live Question Counter (e.g., 1/50)
        Surface(
            color = DarkSlateCard,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onRequestExit,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("short_master_test_exit_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Exit Test",
                            tint = OffWhiteText
                        )
                    }

                    // Live Question Counter Pill (e.g., 1/50)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = WarmAmberQuiz.copy(alpha = 0.20f),
                        border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.60f)),
                        modifier = Modifier.testTag("short_master_live_counter")
                    ) {
                        Text(
                            text = "$currentNum/$total",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = WarmAmberQuiz,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (state.scopeMode == com.example.model.ShortMasterScopeMode.CHAPTER_WISE && !state.selectedChapter.isNullOrBlank()) {
                                state.selectedChapter
                            } else {
                                state.selectedSubject?.bengaliName ?: question.subject.bengaliName
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = OffWhiteText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = MutedSlateText,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${ShortMasterController.formatDuration(state.elapsedSeconds)} • উত্তর: ${state.answeredCount}/$total",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlateText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = { showSubmitConfirm = true },
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldGreenProgress,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("short_master_top_submit_btn")
                    ) {
                        Text(
                            text = "জমা দাও",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepNavyBackground,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }

                // Emerald Green Progress Bar
                LinearProgressIndicator(
                    progress = { (currentNum.toFloat() / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                    color = EmeraldGreenProgress,
                    trackColor = DarkSlateElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                )

                // Lightweight Live XP & 2x Combo Gamification Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSlateContainerLow)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.challengeKind != ShortMasterChallengeKind.STANDARD) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = WarmAmberQuiz.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = if (state.challengeKind == ShortMasterChallengeKind.BOSS_FIGHT) {
                                    "👑 বস ফাইট • ৮০%+"
                                } else {
                                    "⚡ ২ মি. কুইক উইন"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = WarmAmberQuiz,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = RoyalBlueStudy.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.55f)),
                        modifier = Modifier.testTag("short_master_live_xp")
                    ) {
                        Text(
                            text = "⚡ +${state.liveEarnedXp} XP",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalBlueStudy,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    if (state.liveConsecutiveCorrect >= 5) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = WarmAmberQuiz,
                            modifier = Modifier.testTag("short_master_2x_combo_badge")
                        ) {
                            Text(
                                text = "🔥 2x Combo! (${state.liveConsecutiveCorrect})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepNavyBackground,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    } else if (state.liveConsecutiveCorrect >= 2) {
                        Text(
                            text = "🔥 ${state.liveConsecutiveCorrect}/5 কম্বো",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = WarmAmberQuiz
                        )
                    } else {
                        Text(
                            text = "সঠিক = +১০ XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlateText
                        )
                    }
                }
            }
        }

        // Quick Question Number Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSlateContainerLow)
        ) {
            itemsIndexed(state.activeQuestions, key = { _, q -> q.id }) { idx, q ->
                val isCurrent = idx == state.currentIndex
                val isAnswered = state.answers[q.id]?.isAnswered(q.kind) == true
                Surface(
                    onClick = { onJumpToQuestion(idx) },
                    shape = CircleShape,
                    color = when {
                        isCurrent -> RoyalBlueStudy
                        isAnswered -> EmeraldGreenContainer
                        else -> DarkSlateElevated
                    },
                    border = BorderStroke(
                        width = if (isCurrent) 1.5.dp else 1.dp,
                        color = when {
                            isCurrent -> OffWhiteText
                            isAnswered -> EmeraldGreenProgress.copy(alpha = 0.7f)
                            else -> DarkSlateBorder
                        }
                    ),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isCurrent -> Color.White
                                isAnswered -> EmeraldGreenProgress
                                else -> MutedSlateText
                            }
                        )
                    }
                }
            }
        }

        // Main Question Body
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Question Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DarkSlateCard,
                border = BorderStroke(1.dp, DarkSlateBorder),
                modifier = Modifier.fillMaxWidth()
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
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (question.kind == ShortMasterQuestionKind.MCQ) {
                                RoyalBlueStudy.copy(alpha = 0.20f)
                            } else {
                                WarmAmberQuiz.copy(alpha = 0.20f)
                            }
                        ) {
                            Text(
                                text = question.kind.badgeBn,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (question.kind == ShortMasterQuestionKind.MCQ) RoyalBlueStudy else WarmAmberQuiz,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = question.chapter,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlateText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = "প্রশ্ন ${toBengaliNumeral(currentNum)}. ${question.questionText}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OffWhiteText,
                        modifier = Modifier.testTag("short_master_question_text")
                    )
                }
            }

            // Answer Interaction Area
            when (question.kind) {
                ShortMasterQuestionKind.MCQ -> McqOptionsBlock(
                    question = question,
                    selectedOptionIndex = answerState.selectedOptionIndex,
                    onSelectOption = { optIdx -> onSelectMcqOption(question.id, optIdx) }
                )

                ShortMasterQuestionKind.SAQ -> SaqAnswerBlock(
                    question = question,
                    answerState = answerState,
                    onUpdateText = { txt -> onUpdateSaqAnswer(question.id, txt) },
                    onCheckKeyword = { onCheckSaqAnswer(question.id) },
                    onSetSelfCheck = { isRight -> onSetSaqSelfCheck(question.id, isRight) }
                )
            }
        }

        // Bottom Navigation Bar
        Surface(
            color = DarkSlateCard,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPrevQuestion,
                    enabled = state.currentIndex > 0,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DarkSlateBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("short_master_prev_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = if (state.currentIndex > 0) OffWhiteText else MutedSlateText
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "পূর্ববর্তী",
                        color = if (state.currentIndex > 0) OffWhiteText else MutedSlateText,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (state.currentIndex < total - 1) {
                    Button(
                        onClick = onNextQuestion,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBlueStudy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("short_master_next_btn")
                    ) {
                        Text("পরবর্তী প্রশ্ন", fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                } else {
                    Button(
                        onClick = { showSubmitConfirm = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldGreenProgress,
                            contentColor = DeepNavyBackground
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("short_master_finish_submit_btn")
                    ) {
                        Icon(Icons.Rounded.DoneAll, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("পরীক্ষা জমা দাও", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }

    if (showSubmitConfirm) {
        val unanswered = (total - state.answeredCount).coerceAtLeast(0)
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            containerColor = DarkSlateCard,
            titleContentColor = OffWhiteText,
            textContentColor = MutedSlateText,
            title = { Text("পরীক্ষা জমা দেবে?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (unanswered > 0) {
                        "মোট $total টি প্রশ্নের মধ্যে ${state.answeredCount} টির উত্তর দিয়েছো ($unanswered টি বাকি আছে)। এখনই জমা দিয়ে ফলাফল ও ভুল প্রশ্ন প্রিভিউ দেখতে চাও?"
                    } else {
                        "দারুণ! সব $total টি প্রশ্নের উত্তর সম্পন্ন হয়েছে। এখন জমা দিয়ে ফলাফল ও ভুল প্রশ্ন প্রিভিউ দেখো।"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitConfirm = false
                        onSubmitTest()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreenProgress,
                        contentColor = DeepNavyBackground
                    ),
                    modifier = Modifier.testTag("short_master_confirm_submit_btn")
                ) {
                    Text("হ্যাঁ, জমা দাও", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirm = false }) {
                    Text("আরেকবার দেখব", color = RoyalBlueStudy)
                }
            }
        )
    }
}

@Composable
private fun McqOptionsBlock(
    question: ShortMasterQuestion,
    selectedOptionIndex: Int?,
    onSelectOption: (Int) -> Unit
) {
    val optionLabels = listOf("A", "B", "C", "D")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        question.options.forEachIndexed { idx, optText ->
            val isSelected = selectedOptionIndex == idx
            Surface(
                onClick = { onSelectOption(idx) },
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) RoyalBlueContainer else DarkSlateCard,
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) RoyalBlueStudy else DarkSlateBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("short_master_mcq_option_$idx")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) RoyalBlueStudy else DarkSlateElevated,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = optionLabels.getOrElse(idx) { "${idx + 1}" },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) Color.White else MutedSlateText
                            )
                        }
                    }
                    Text(
                        text = optText,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = OffWhiteText,
                        modifier = Modifier.weight(1f)
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Selected option",
                            tint = RoyalBlueStudy,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SaqAnswerBlock(
    question: ShortMasterQuestion,
    answerState: ShortMasterAnswerState,
    onUpdateText: (String) -> Unit,
    onCheckKeyword: () -> Unit,
    onSetSelfCheck: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = answerState.saqTypedAnswer,
            onValueChange = onUpdateText,
            label = { Text("তোমার ১ নম্বরের সংক্ষিপ্ত উত্তর লেখো") },
            placeholder = { Text("এখানে এক কথায় বা এক বাক্যে উত্তর লেখো...") },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSlateCard,
                unfocusedContainerColor = DarkSlateCard,
                focusedTextColor = OffWhiteText,
                unfocusedTextColor = OffWhiteText,
                focusedBorderColor = RoyalBlueStudy,
                unfocusedBorderColor = DarkSlateBorder,
                focusedLabelColor = RoyalBlueStudy,
                unfocusedLabelColor = MutedSlateText
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("short_master_saq_input")
        )

        Button(
            onClick = onCheckKeyword,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WarmAmberQuiz,
                contentColor = DeepNavyBackground
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("short_master_saq_check_btn")
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (answerState.saqChecked) "পুনরায় কীওয়ার্ড যাচাই করো" else "উত্তর যাচাই করো (Keyword + Self Check)",
                fontWeight = FontWeight.ExtraBold
            )
        }

        if (answerState.saqChecked) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (answerState.saqMarkedCorrect == true) {
                    EmeraldGreenContainer.copy(alpha = 0.65f)
                } else {
                    CoralRedContainer.copy(alpha = 0.55f)
                },
                border = BorderStroke(
                    width = 1.2.dp,
                    color = if (answerState.saqMarkedCorrect == true) EmeraldGreenProgress else CoralRedVvi
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (answerState.saqKeywordMatched) {
                            "✅ কীওয়ার্ড মিলেছে! তোমার উত্তর সঠিক হয়েছে বলে চিহ্নিত হলো।"
                        } else {
                            "💡 আদর্শ উত্তর দেখে নিজেই যাচাই করো (Self-Check):"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (answerState.saqKeywordMatched) EmeraldGreenProgress else WarmAmberQuiz
                    )

                    Text(
                        text = "সঠিক উত্তর: ${question.idealAnswer}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = OffWhiteText
                    )

                    if (question.explanation.isNotBlank()) {
                        Text(
                            text = "ব্যাখ্যা: ${question.explanation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlateText
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isMarkedRight = answerState.saqMarkedCorrect == true
                        val isMarkedWrong = answerState.saqMarkedCorrect == false

                        Surface(
                            onClick = { onSetSelfCheck(true) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isMarkedRight) EmeraldGreenProgress else DarkSlateElevated,
                            border = BorderStroke(1.dp, EmeraldGreenProgress),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("short_master_saq_mark_correct")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = "✓ ঠিক হয়েছে",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isMarkedRight) DeepNavyBackground else EmeraldGreenProgress
                                )
                            }
                        }

                        Surface(
                            onClick = { onSetSelfCheck(false) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isMarkedWrong) CoralRedVvi else DarkSlateElevated,
                            border = BorderStroke(1.dp, CoralRedVvi),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("short_master_saq_mark_wrong")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = "✗ ভুল হয়েছে",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isMarkedWrong) Color.White else CoralRedVvi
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
internal fun ShortMasterResultView(
    summary: ShortMasterResultSummary,
    onRetake: () -> Unit,
    onChangeConfig: () -> Unit,
    onBackToHub: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Result Header
        Surface(
            color = DarkSlateCard,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToHub,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("short_master_result_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Hub",
                        tint = OffWhiteText
                    )
                }
                PixelArtToolIcon(
                    tool = PixelToolIcon.SHORT_MASTER_TARGET,
                    contentDescription = "Result",
                    size = 26.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "পরীক্ষার ফলাফল ও বিশ্লেষণ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = OffWhiteText
                    )
                    Text(
                        text = buildString {
                            append(summary.subject.bengaliName)
                            if (!summary.chapterName.isNullOrBlank()) {
                                append(" • ")
                                append(summary.chapterName)
                            }
                            append(" • ")
                            append(summary.testMode.shortLabelBn)
                            append(" • সময় ")
                            append(ShortMasterController.formatDuration(summary.elapsedSeconds))
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlateText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("short_master_result_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Score Summary Card
            item(key = "result_score_hero") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DarkSlateCard,
                    border = BorderStroke(
                        1.4.dp,
                        if (summary.accuracyPercent >= 75) EmeraldGreenProgress.copy(alpha = 0.65f)
                        else WarmAmberQuiz.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PixelArtSubjectIcon(
                                subject = summary.subject,
                                contentDescription = summary.subject.englishName,
                                size = 44.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "মোট স্কোর: ${summary.correctCount} / ${summary.totalQuestions}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OffWhiteText,
                                    modifier = Modifier.testTag("short_master_total_score")
                                )
                                Text(
                                    text = "সঠিকতার হার ${summary.accuracyPercent}% • ${
                                        when {
                                            summary.accuracyPercent >= 90 -> "অসাধারণ মাধ্যমিক টপার পারফরম্যান্স!"
                                            summary.accuracyPercent >= 75 -> "খুব ভালো প্রস্তুতি! ভুলগুলো দেখে নিলেই ১০০%।"
                                            summary.accuracyPercent >= 50 -> "ভালো চেষ্টা! ভুল প্রশ্নগুলো রিভাইজ করো।"
                                            else -> "আরও অনুশীলন প্রয়োজন—ভুল উত্তরগুলো এখনই পড়ে নাও।"
                                        }
                                    }",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlateText
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (summary.accuracyPercent / 100f).coerceIn(0f, 1f) },
                            color = EmeraldGreenProgress,
                            trackColor = CoralRedVvi.copy(alpha = 0.35f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )

                        // Correct (Emerald Green #10B981) & Wrong (Coral Red #EF4444) Stat Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = EmeraldGreenContainer.copy(alpha = 0.72f),
                                border = BorderStroke(1.2.dp, EmeraldGreenProgress),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("short_master_correct_count")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${summary.correctCount}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EmeraldGreenProgress
                                    )
                                    Text(
                                        text = "কয়টি ঠিক (Correct)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldGreenProgress
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = CoralRedContainer.copy(alpha = 0.72f),
                                border = BorderStroke(1.2.dp, CoralRedVvi),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("short_master_wrong_count")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${summary.wrongCount}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CoralRedVvi
                                    )
                                    Text(
                                        text = "কয়টি ভুল (Wrong)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CoralRedVvi
                                    )
                                }
                            }
                        }

                        // Lightweight Gamification Rewards Strip (XP + 2x Combo + Boss Golden Crown)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RoyalBlueContainer.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("short_master_result_xp")
                            ) {
                                Text(
                                    text = "⚡ +${summary.earnedXp} XP অর্জিত",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OffWhiteText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                                )
                            }

                            if (summary.hitTwoXCombo) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = WarmAmberQuiz,
                                    modifier = Modifier.testTag("short_master_result_combo")
                                ) {
                                    Text(
                                        text = "🔥 2x Combo! (${summary.maxComboStreak})",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepNavyBackground,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }

                        if (summary.challengeKind == ShortMasterChallengeKind.BOSS_FIGHT) {
                            val wonCrown = summary.bossCrownUnlocked || summary.bossCrownAlreadyOwned
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (wonCrown) {
                                    WarmAmberContainer.copy(alpha = 0.72f)
                                } else {
                                    DarkSlateElevated
                                },
                                border = BorderStroke(
                                    width = 1.2.dp,
                                    color = if (wonCrown) WarmAmberQuiz else DarkSlateBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("short_master_result_boss_crown")
                            ) {
                                Text(
                                    text = if (summary.bossCrownUnlocked) {
                                        "👑 অভিনন্দন! '${summary.chapterName ?: summary.subject.bengaliName}' অধ্যায়ে গোল্ডেন ক্রাউন আনলক হয়েছে (+৫০ XP বোনাস)!"
                                    } else if (summary.bossCrownAlreadyOwned) {
                                        "👑 বস ফাইট জয়ী! এই অধ্যায়ে তোমার গোল্ডেন ক্রাউন সুরক্ষিত আছে।"
                                    } else {
                                        "👑 বস ফাইট জিততে ৮০%+ স্কোর প্রয়োজন (পেয়েছো ${summary.accuracyPercent}%)। আরেকবার চেষ্টা করো!"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (wonCrown) WarmAmberQuiz else MutedSlateText,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }

                        if (summary.autoRevisionQueuedCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RoyalBlueContainer.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PixelArtToolIcon(
                                        tool = PixelToolIcon.AUTO_REVISION,
                                        contentDescription = "Auto Revision",
                                        size = 20.dp
                                    )
                                    Text(
                                        text = "নীরবে ${summary.autoRevisionQueuedCount}টি ভুল প্রশ্ন SQLite ১/৩/৭ দিন অটো-রিভিশন ইঞ্জিনে যুক্ত হয়েছে।",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OffWhiteText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Wrong Answers Preview Header
            item(key = "wrong_preview_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ভুল প্রশ্ন প্রিভিউ (Review Wrong Answers)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = OffWhiteText
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (summary.wrongItems.isEmpty()) EmeraldGreenProgress.copy(alpha = 0.2f) else CoralRedVvi.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "${summary.wrongItems.size}টি",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (summary.wrongItems.isEmpty()) EmeraldGreenProgress else CoralRedVvi,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (summary.wrongItems.isEmpty()) {
                item(key = "perfect_score_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = EmeraldGreenContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.2.dp, EmeraldGreenProgress),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PixelArtToolIcon(
                                tool = PixelToolIcon.TOPPER_CROWN,
                                contentDescription = "Perfect Score",
                                size = 36.dp
                            )
                            Column {
                                Text(
                                    text = "অসাধারণ! একটিও ভুল হয়নি!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldGreenProgress
                                )
                                Text(
                                    text = "তুমি এই টেস্টে ১০০% সঠিক উত্তর দিয়েছো। এবার পরবর্তী বড় সেটে চ্যালেঞ্জ নাও!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OffWhiteText
                                )
                            }
                        }
                    }
                }
            } else {
                items(
                    items = summary.wrongItems,
                    key = { "wrong_${it.indexNumber}_${it.question.id}" }
                ) { item ->
                    WrongAnswerPreviewCard(item = item)
                }
            }
        }

        // Bottom Action Bar
        Surface(
            color = DarkSlateCard,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onChangeConfig,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("short_master_change_config_btn")
                ) {
                    Text(
                        text = "সেট বদলাও",
                        color = WarmAmberQuiz,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onRetake,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalBlueStudy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("short_master_retake_btn")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("নতুন টেস্ট দাও", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun WrongAnswerPreviewCard(item: ShortMasterResultItem) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DarkSlateCard,
        border = BorderStroke(1.dp, CoralRedVvi.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("short_master_wrong_item_${item.indexNumber}")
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
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = CoralRedVvi.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "প্রশ্ন #${item.indexNumber} • ${item.question.kind.badgeBn}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CoralRedVvi,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = item.question.chapter,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = item.question.questionText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = OffWhiteText
            )

            HorizontalDivider(color = DarkSlateBorder)

            // Chosen Wrong Answer (Coral Red #EF4444)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CoralRedContainer.copy(alpha = 0.50f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "✗ তোমার উত্তর: ${item.userAnswerDisplay}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = CoralRedVvi,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }

            // Correct Answer (Emerald Green #10B981)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmeraldGreenContainer.copy(alpha = 0.60f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "✓ সঠিক উত্তর (Correct Answer): ${item.correctAnswerDisplay}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldGreenProgress,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            if (item.question.explanation.isNotBlank()) {
                Text(
                    text = "💡 ব্যাখ্যা: ${item.question.explanation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlateText
                )
            }
        }
    }
}
