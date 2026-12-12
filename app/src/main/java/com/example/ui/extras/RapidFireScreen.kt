package com.example.ui.extras

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.HighlightOff
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ALL_WBBSE_EXAM_CATEGORIES
import com.example.model.RapidFireQuestionType
import com.example.model.RapidFireResult
import com.example.model.RapidFireTimerMode
import com.example.model.RapidFireUiState
import com.example.model.WbbseExamCategory
import com.example.model.WbbseSubject
import com.example.ui.common.PixelArtSubjectIcon
import com.example.ui.common.PixelArtToolIcon
import com.example.ui.common.PixelToolIcon
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.SageOffline
import com.example.ui.theme.TerracottaAccent
import com.example.ui.theme.WarmAmberQuiz
import java.util.Locale

/**
 * Exam Hall Speed Booster — "র্যাপিড ফায়ার (Rapid Fire MCQ & SAQ)" Screen.
 * Works 100% Offline with 20 or 30 WBBSE MCQ / 1-2 mark SAQ / Mixed questions,
 * strict countdown timer (30s/question or 15 min total), instant checking & Mistake Notebook sync.
 */
@Composable
fun RapidFireScreen(
    state: RapidFireUiState,
    onSelectSubject: (WbbseSubject?) -> Unit,
    onSelectCategory: (WbbseExamCategory?) -> Unit = {},
    onSelectQuestionType: (RapidFireQuestionType) -> Unit = {},
    onSelectQuestionCount: (Int) -> Unit,
    onSelectTimerMode: (RapidFireTimerMode) -> Unit,
    onStartDrill: () -> Unit,
    onAnswerOption: (Int) -> Unit,
    onUpdateSaqInput: (String) -> Unit = {},
    onSubmitSaqAnswer: () -> Unit = {},
    onNextQuestion: () -> Unit,
    onFinishEarly: () -> Unit,
    onOpenMistakeRecovery: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("rapid_fire_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    PixelArtToolIcon(
                        tool = PixelToolIcon.RAPID_FIRE,
                        contentDescription = "Rapid Fire",
                        size = 26.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "র্যাপিড ফায়ার (Speed Booster)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = state.selectedCategory?.let {
                                "${it.shortPillBn} • ১০–৬০ প্রশ্ন স্পিড চ্যালেঞ্জ"
                            } ?: "সকল ১৬টি বিভাগ • ১০–৬০ প্রশ্ন স্পিড ও নির্ভুলতা",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (state.isRunning) {
                        TextButton(onClick = onFinishEarly) {
                            Text("শেষ করো", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            when {
                state.isRunning -> RapidFireActiveRunner(
                    state = state,
                    onAnswerOption = onAnswerOption,
                    onUpdateSaqInput = onUpdateSaqInput,
                    onSubmitSaqAnswer = onSubmitSaqAnswer,
                    onNextQuestion = onNextQuestion,
                    modifier = Modifier.weight(1f)
                )

                state.result != null -> RapidFireAnalyticsReport(
                    result = state.result,
                    onPlayAgain = onStartDrill,
                    onOpenMistakeRecovery = onOpenMistakeRecovery,
                    onBackToSetup = { onSelectCategory(state.selectedCategory) },
                    modifier = Modifier.weight(1f)
                )

                else -> RapidFireSetupView(
                    state = state,
                    onSelectSubject = onSelectSubject,
                    onSelectCategory = onSelectCategory,
                    onSelectQuestionType = onSelectQuestionType,
                    onSelectQuestionCount = onSelectQuestionCount,
                    onSelectTimerMode = onSelectTimerMode,
                    onStartDrill = onStartDrill,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RapidFireSetupView(
    state: RapidFireUiState,
    onSelectSubject: (WbbseSubject?) -> Unit,
    onSelectCategory: (WbbseExamCategory?) -> Unit,
    onSelectQuestionType: (RapidFireQuestionType) -> Unit,
    onSelectQuestionCount: (Int) -> Unit,
    onSelectTimerMode: (RapidFireTimerMode) -> Unit,
    onStartDrill: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.2.dp, TerracottaAccent.copy(alpha = 0.45f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF7C2D12), Color(0xFFB45309), Color(0xFF9A3412))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PixelArtToolIcon(tool = PixelToolIcon.RAPID_FIRE, contentDescription = null, size = 30.dp)
                            Text(
                                text = "মাধ্যমিক স্পিড বুস্টার চ্যালেঞ্জ",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "১৬টি মাধ্যমিক বিভাগ থেকেই ১০–৬০টি WBBSE MCQ, ১-২ নম্বরের SAQ বা মিক্সড প্রশ্ন খেলো! প্রতিটা ভুল উত্তর ‘ভুলের খাতা’য় এবং স্কোর ‘Exam Vault’-এ সেভ হবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        // All 16 WBBSE Exam Categories Picker
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "১. সম্পূর্ণ ১৬টি মাধ্যমিক বিভাগ (Subject & Section):",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = state.selectedCategory == null && state.selectedSubject == null,
                            onClick = {
                                onSelectSubject(null)
                                onSelectCategory(null)
                            },
                            leadingIcon = {
                                PixelArtToolIcon(tool = PixelToolIcon.RAPID_FIRE, contentDescription = null, size = 16.dp)
                            },
                            label = { Text("সব ১৬টি বিভাগ মিক্স") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WarmAmberQuiz.copy(alpha = 0.24f),
                                selectedLabelColor = WarmAmberQuiz
                            ),
                            modifier = Modifier.testTag("rf_category_all")
                        )
                    }
                    items(ALL_WBBSE_EXAM_CATEGORIES, key = { it.id }) { cat ->
                        val isSelected = state.selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectCategory(cat) },
                            leadingIcon = {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (isSelected) Color.White else cat.accentColor
                                )
                            },
                            label = { Text("${cat.orderNumber}. ${cat.shortPillBn}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = cat.accentColor.copy(alpha = 0.28f),
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("rf_category_${cat.id}")
                        )
                    }
                }
                val activeCat = state.selectedCategory
                if (activeCat != null) {
                    Text(
                        text = "${activeCat.titleBn} • ${activeCat.marksSummaryBn}",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmAmberQuiz,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Question Type Selector (MCQ / SAQ / Mixed)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "২. প্রশ্নের ধরন (MCQ / SAQ / মিক্সড):",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RapidFireQuestionType.entries.forEach { qType ->
                        val selected = state.questionType == qType
                        Card(
                            onClick = { onSelectQuestionType(qType) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) TerracottaAccent.copy(alpha = 0.14f)
                                else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                width = if (selected) 1.6.dp else 1.dp,
                                color = if (selected) TerracottaAccent else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("rf_type_${qType.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { onSelectQuestionType(qType) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = qType.labelBn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) TerracottaAccent else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = qType.subtitleBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Question Count Picker (10..60)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "৩. প্রশ্নের সংখ্যা (১০ থেকে ৬০টি):",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(10, 20, 30, 40, 50, 60).forEach { count ->
                        val selected = state.questionCountTarget == count
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectQuestionCount(count) },
                            label = {
                                Text(
                                    text = "${count}টি ${state.questionType.shortLabelBn}",
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("rf_count_$count")
                        )
                    }
                }
            }
        }

        // Timer Mode Picker
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "৪. কাউন্টডাউন টাইমার মোড:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RapidFireTimerMode.entries.forEach { mode ->
                        val selected = state.timerMode == mode
                        Card(
                            onClick = { onSelectTimerMode(mode) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) OnlineCobalt.copy(alpha = 0.14f)
                                else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) OnlineCobalt else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("rf_timer_${mode.name}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = if (selected) OnlineCobalt else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = mode.labelBn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) OnlineCobalt else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = mode.subtitleBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onStartDrill,
                enabled = !state.isGenerating,
                colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("start_rapid_fire_btn")
            ) {
                if (state.isGenerating) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${state.questionCountTarget}টি প্রশ্ন লোড হচ্ছে...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "⚡ র্যাপিড ফায়ার শুরু করো (${state.questionCountTarget}টি ${state.questionType.shortLabelBn})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun RapidFireActiveRunner(
    state: RapidFireUiState,
    onAnswerOption: (Int) -> Unit,
    onUpdateSaqInput: (String) -> Unit,
    onSubmitSaqAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val question = state.questions.getOrNull(state.currentIndex) ?: return
    val maxTimer = if (state.timerMode == RapidFireTimerMode.PER_QUESTION_30S) 30f else 900f
    val timerFraction = (state.secondsRemaining / maxTimer).coerceIn(0f, 1f)
    val timerColor = when {
        state.secondsRemaining <= 8 -> Color(0xFFDC2626)
        state.secondsRemaining <= 15 -> Color(0xFFEA580C)
        else -> SageOffline
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Timer + Progress + Combo Streak
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                        Text(
                            text = "প্রশ্ন ${state.currentIndex + 1} / ${state.questions.size}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        if (state.currentStreakCombo >= 2) {
                            Surface(
                                color = Color(0xFFFF6D00).copy(alpha = 0.15f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFE65100), modifier = Modifier.size(15.dp))
                                    Text(
                                        text = "${state.currentStreakCombo}x কম্বো",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE65100)
                                    )
                                }
                            }
                        }

                        Surface(
                            color = timerColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = timerColor, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                val mins = state.secondsRemaining / 60
                                val secs = state.secondsRemaining % 60
                                Text(
                                    text = if (state.timerMode == RapidFireTimerMode.TOTAL_15_MIN) {
                                        String.format(Locale.US, "%02d:%02d", mins, secs)
                                    } else {
                                        "${state.secondsRemaining}s"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = timerColor
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { timerFraction },
                        color = timerColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }
            }
        }

        // Question Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, question.subject.accentColor.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = question.subject.accentColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${question.subject.bengaliName} • ${question.chapterLabel} • ${if (question.isSaq) "SAQ (${question.marks} নম্বর)" else "MCQ (১ নম্বর)"}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = question.subject.accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = question.questionText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Question Answer Input: 1-Line SAQ Text Box OR 4-Option MCQ Cards
        if (question.isSaq) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = state.currentSaqInput,
                        onValueChange = onUpdateSaqInput,
                        enabled = !state.showFeedbackForCurrent,
                        label = { Text("১-লাইনে অতিসংক্ষিপ্ত উত্তর লেখো (বাংলা বা English)") },
                        placeholder = { Text("এখানে সংক্ষিপ্ত উত্তর টাইপ করো...") },
                        minLines = 2,
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (!state.showFeedbackForCurrent && state.currentSaqInput.isNotBlank()) {
                                    onSubmitSaqAnswer()
                                }
                            }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rf_saq_input")
                    )

                    if (!state.showFeedbackForCurrent) {
                        Button(
                            onClick = onSubmitSaqAnswer,
                            enabled = state.currentSaqInput.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = OnlineCobalt),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("rf_saq_submit_btn")
                        ) {
                            Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("✔ উত্তর যাচাই করো (Instant Check)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            itemsIndexed(question.options) { idx, optionText ->
                val labels = listOf("A", "B", "C", "D")
                val isAnswered = state.showFeedbackForCurrent
                val isCorrectOption = idx == question.correctIndex
                val isUserChoice = idx == state.selectedOptionForCurrent

                val bgColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.surface
                    isCorrectOption -> Color(0xFF16A34A).copy(alpha = 0.15f)
                    isUserChoice && !isCorrectOption -> Color(0xFFDC2626).copy(alpha = 0.15f)
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                    isCorrectOption -> Color(0xFF16A34A)
                    isUserChoice && !isCorrectOption -> Color(0xFFDC2626)
                    else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                }

                Card(
                    onClick = { if (!isAnswered) onAnswerOption(idx) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = bgColor),
                    border = BorderStroke(if (isAnswered && (isCorrectOption || isUserChoice)) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rf_option_$idx")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = borderColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = labels.getOrElse(idx) { "${idx + 1}" },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        if (isAnswered && isCorrectOption) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = Color(0xFF16A34A))
                        } else if (isAnswered && isUserChoice) {
                            Icon(Icons.Rounded.HighlightOff, contentDescription = "Wrong", tint = Color(0xFFDC2626))
                        }
                    }
                }
            }
        }

        // Instant Explanation + Next Button
        if (state.showFeedbackForCurrent) {
            item {
                val latestRecord = state.answeredRecords.lastOrNull { it.question.id == question.id }
                val wasCorrect = if (question.isSaq) {
                    latestRecord?.isCorrect == true
                } else {
                    state.selectedOptionForCurrent == question.correctIndex
                }
                val timedOut = if (question.isSaq) {
                    latestRecord?.typedSaqAnswer.isNullOrBlank() && !wasCorrect
                } else {
                    state.selectedOptionForCurrent == null
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (wasCorrect) SageOffline.copy(alpha = 0.12f)
                        else TerracottaAccent.copy(alpha = 0.12f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = when {
                                wasCorrect -> "✅ দারুণ স্পিড! একদম সঠিক উত্তর।"
                                timedOut -> "⏱️ সময় শেষ! ভুলের খাতায় যুক্ত হবে।"
                                question.isSaq -> "❌ উত্তরে মূল শব্দ/তথ্য বাদ পড়েছে — আদর্শ উত্তর দেখে নাও।"
                                else -> "❌ ভুল উত্তর — ভুলের খাতায় যুক্ত হবে।"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (question.isSaq) {
                            Surface(
                                color = EmeraldGreenProgress.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "📌 আদর্শ উত্তর: ${question.modelAnswer}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = EmeraldGreenProgress,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        if (question.explanation.isNotBlank() && question.explanation != question.modelAnswer) {
                            Text(
                                text = "💡 ব্যাখ্যা: ${question.explanation}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Button(
                            onClick = onNextQuestion,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("rf_next_btn")
                        ) {
                            Text(if (state.currentIndex < state.questions.lastIndex) "পরবর্তী প্রশ্ন" else "ফলাফল ও স্পিড রিপোর্ট দেখো")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RapidFireAnalyticsReport(
    result: RapidFireResult,
    onPlayAgain: () -> Unit,
    onOpenMistakeRecovery: () -> Unit,
    onBackToSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.4.dp, OnlineCobalt.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = OnlineCobalt, modifier = Modifier.size(38.dp))
                    Text(
                        text = result.speedRatingBn,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OnlineCobalt
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatTile("সঠিক উত্তর", "${result.correctCount}/${result.totalQuestions}", SageOffline)
                        StatTile("নির্ভুলতার হার", "${result.accuracyPercent}%", OnlineCobalt)
                        StatTile(
                            "গড় সময়/প্রশ্ন",
                            String.format(Locale.US, "%.1fs", result.avgSecondsPerQuestion),
                            TerracottaAccent
                        )
                    }

                    if (result.mistakesSavedCount > 0) {
                        Surface(
                            color = TerracottaAccent.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "📒 ${result.mistakesSavedCount}টি ভুল/টাইমআউট প্রশ্ন স্বয়ংক্রিয়ভাবে ‘ভুলের খাতা’য় (Mistake Notebook) সেভ করা হয়েছে!",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = TerracottaAccent,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onPlayAgain,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আবার খেলো")
                        }

                        if (result.mistakesSavedCount > 0) {
                            FilledTonalButton(
                                onClick = onOpenMistakeRecovery,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("rf_open_mistakes_btn")
                            ) {
                                Text("ভুলের খাতা খোলো", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        } else {
                            OutlinedButton(
                                onClick = onBackToSetup,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Text("সেটিংস বদলাও")
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "প্রশ্নভিত্তিক স্পিড বিশ্লেষণ (${result.records.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        itemsIndexed(result.records) { idx, rec ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (rec.isCorrect) SageOffline.copy(alpha = 0.45f) else Color(0xFFDC2626).copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (rec.isCorrect) "✅ প্রশ্ন ${idx + 1} (সঠিক)" else "❌ প্রশ্ন ${idx + 1} (ভুল)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (rec.isCorrect) SageOffline else Color(0xFFC62828)
                        )
                        Text(
                            text = "${rec.timeTakenSec.toInt()} সেকেন্ড",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(text = rec.question.questionText, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    if (rec.question.isSaq) {
                        Text(
                            text = "তোমার উত্তর: ${rec.typedSaqAnswer.orEmpty().ifBlank { "সময় শেষ / লেখা হয়নি" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (rec.isCorrect) SageOffline else TerracottaAccent
                        )
                        Text(
                            text = "আদর্শ উত্তর: ${rec.question.modelAnswer}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageOffline,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            text = "সঠিক উত্তর: ${rec.question.options.getOrElse(rec.question.correctIndex) { "" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageOffline
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
