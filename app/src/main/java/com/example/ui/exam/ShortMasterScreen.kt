package com.example.ui.exam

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.exam.ShortMasterLocalBank
import com.example.model.GamificationUiState
import com.example.model.ShortMasterChallengeKind
import com.example.model.ShortMasterChapterMeta
import com.example.model.ShortMasterScopeMode
import com.example.model.ShortMasterStage
import com.example.model.ShortMasterSubjectStats
import com.example.model.ShortMasterTestMode
import com.example.model.ShortMasterUiState
import com.example.model.WbbseSubject
import com.example.ui.common.PixelArtSubjectIcon
import com.example.ui.common.PixelArtToolIcon
import com.example.ui.common.PixelToolIcon
import com.example.ui.common.toPixelToolIcon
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

@Composable
fun ShortMasterScreen(
    state: ShortMasterUiState,
    gamificationState: GamificationUiState = GamificationUiState(),
    onSelectSubject: (WbbseSubject) -> Unit,
    onSelectScopeMode: (ShortMasterScopeMode) -> Unit,
    onSelectChapter: (String) -> Unit,
    onSelectMode: (ShortMasterTestMode) -> Unit,
    onSelectCount: (Int) -> Unit,
    onStartTest: () -> Unit,
    onStartQuickWin: (WbbseSubject?) -> Unit = {},
    onStartBossFight: (String?) -> Unit = {},
    onSelectMcqOption: (String, Int) -> Unit,
    onUpdateSaqAnswer: (String, String) -> Unit,
    onCheckSaqAnswer: (String) -> Unit,
    onSetSaqSelfCheck: (String, Boolean) -> Unit,
    onPrevQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onSubmitTest: () -> Unit,
    onBackToHub: () -> Unit,
    onBackToConfig: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showExitTestDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        when {
            state.stage == ShortMasterStage.HUB || state.selectedSubject == null -> onClose()
            state.stage == ShortMasterStage.CONFIG -> onBackToHub()
            state.stage == ShortMasterStage.ACTIVE_TEST -> showExitTestDialog = true
            state.stage == ShortMasterStage.RESULT -> onBackToHub()
        }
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
            val activeSubject = state.selectedSubject
            when {
                state.stage == ShortMasterStage.HUB || activeSubject == null -> ShortMasterHubView(
                    hubSessionNonce = state.hubSessionNonce,
                    subjectStats = state.subjectStats,
                    isLoading = state.isLoadingBank,
                    onSelectSubject = onSelectSubject,
                    onStartQuickWin = { onStartQuickWin(null) },
                    onClose = onClose
                )

                state.stage == ShortMasterStage.CONFIG -> ShortMasterConfigView(
                    subject = activeSubject,
                    state = state,
                    gamificationState = gamificationState,
                    onSelectScopeMode = onSelectScopeMode,
                    onSelectChapter = onSelectChapter,
                    onSelectMode = onSelectMode,
                    onSelectCount = onSelectCount,
                    onStartTest = onStartTest,
                    onStartQuickWin = { onStartQuickWin(activeSubject) },
                    onStartBossFight = onStartBossFight,
                    onBack = onBackToHub
                )

                state.stage == ShortMasterStage.ACTIVE_TEST -> ShortMasterActiveTestView(
                    state = state,
                    onSelectMcqOption = onSelectMcqOption,
                    onUpdateSaqAnswer = onUpdateSaqAnswer,
                    onCheckSaqAnswer = onCheckSaqAnswer,
                    onSetSaqSelfCheck = onSetSaqSelfCheck,
                    onPrevQuestion = onPrevQuestion,
                    onNextQuestion = onNextQuestion,
                    onJumpToQuestion = onJumpToQuestion,
                    onSubmitTest = onSubmitTest,
                    onRequestExit = { showExitTestDialog = true }
                )

                state.stage == ShortMasterStage.RESULT -> {
                    val summary = state.result
                    if (summary != null) {
                        ShortMasterResultView(
                            summary = summary,
                            onRetake = {
                                when (summary.challengeKind) {
                                    ShortMasterChallengeKind.QUICK_WIN -> onStartQuickWin(summary.subject)
                                    ShortMasterChallengeKind.BOSS_FIGHT -> onStartBossFight(summary.chapterName)
                                    ShortMasterChallengeKind.STANDARD -> onStartTest()
                                }
                            },
                            onChangeConfig = onBackToConfig,
                            onBackToHub = onBackToHub
                        )
                    } else {
                        ShortMasterHubView(
                            hubSessionNonce = state.hubSessionNonce,
                            subjectStats = state.subjectStats,
                            isLoading = state.isLoadingBank,
                            onSelectSubject = onSelectSubject,
                            onStartQuickWin = { onStartQuickWin(null) },
                            onClose = onClose
                        )
                    }
                }
            }
        }
    }

    if (showExitTestDialog) {
        AlertDialog(
            onDismissRequest = { showExitTestDialog = false },
            containerColor = DarkSlateCard,
            titleContentColor = OffWhiteText,
            textContentColor = MutedSlateText,
            title = { Text("পরীক্ষা বন্ধ করবে?", fontWeight = FontWeight.Bold) },
            text = {
                Text("এখন বেরিয়ে গেলে বর্তমান পরীক্ষার উত্তর সংরক্ষণ হবে না। তুমি চাইলে এখনই জমা দিয়ে ফলাফল দেখতে পারো।")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitTestDialog = false
                        onSubmitTest()
                    }
                ) {
                    Text("জমা দাও", color = EmeraldGreenProgress, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(
                        onClick = {
                            showExitTestDialog = false
                            onBackToConfig()
                        }
                    ) {
                        Text("বের হও", color = CoralRedVvi)
                    }
                    TextButton(onClick = { showExitTestDialog = false }) {
                        Text("চালিয়ে যাও", color = RoyalBlueStudy)
                    }
                }
            }
        )
    }
}

@Composable
private fun ShortMasterHubView(
    hubSessionNonce: Long,
    subjectStats: Map<WbbseSubject, ShortMasterSubjectStats>,
    isLoading: Boolean,
    onSelectSubject: (WbbseSubject) -> Unit,
    onStartQuickWin: () -> Unit,
    onClose: () -> Unit
) {
    val hubListState = rememberLazyListState()
    // Guard against accidental double-tap / touch pass-through from the Home Screen Short Master card
    var acceptsSubjectTaps by remember(hubSessionNonce) { mutableStateOf(false) }

    LaunchedEffect(hubSessionNonce) {
        hubListState.scrollToItem(0)
        acceptsSubjectTaps = false
        delay(260L)
        acceptsSubjectTaps = true
    }

    Column(modifier = Modifier.fillMaxSize()) {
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
                    onClick = onClose,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("short_master_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = OffWhiteText
                    )
                }
                PixelArtToolIcon(
                    tool = PixelToolIcon.SHORT_MASTER_TARGET,
                    contentDescription = "Short Master",
                    size = 28.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "শর্ট মাস্টার (Short Master)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = OffWhiteText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "৭,০০০+ WBBSE MCQ ও SAQ • অধ্যায়ভিত্তিক ও সম্পূর্ণ সিলেবাস",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmAmberQuiz,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        LazyColumn(
            state = hubListState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("short_master_hub_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "short_master_hero") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DarkSlateCard,
                    border = BorderStroke(1.2.dp, WarmAmberQuiz.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        RoyalBlueContainer.copy(alpha = 0.72f),
                                        DarkSlateCard,
                                        WarmAmberContainer.copy(alpha = 0.55f)
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = DeepNavyBackground.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.65f)),
                                modifier = Modifier.size(58.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    PixelArtToolIcon(
                                        tool = PixelToolIcon.SHORT_MASTER_TARGET,
                                        contentDescription = "Short Master Target",
                                        size = 38.dp
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = WarmAmberQuiz.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "⚡ অধ্যায়ভিত্তিক + সম্পূর্ণ সিলেবাস টেস্ট",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = WarmAmberQuiz,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "বিষয় বাছাই করো (৭টি মাধ্যমিক বিষয়)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OffWhiteText
                                )
                                Text(
                                    text = "প্রতিটি বিষয়ে ১,০০০+ প্রশ্ন ব্যাংক • অধ্যায় ধরে ১০–৩০ প্রশ্ন বা সম্পূর্ণ বইয়ের ৩০–১০০ প্রশ্নের পরীক্ষা দাও!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlateText
                                )
                            }
                        }
                    }
                }
            }

            // 2-Min Quick Win Rapid 5-Question MCQ Card for Instant XP
            item(key = "short_master_quick_win") {
                Surface(
                    onClick = {
                        if (acceptsSubjectTaps && !isLoading) {
                            onStartQuickWin()
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = WarmAmberContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.2.dp, WarmAmberQuiz.copy(alpha = 0.72f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("short_master_quick_win_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WarmAmberQuiz.copy(alpha = 0.22f),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "⚡",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "২ মিনিটের কুইক উইন (2-Min Quick Win)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = OffWhiteText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "৫টি দ্রুত MCQ কুইজ • তাৎক্ষণিক XP ও 🔥 স্ট্রিক বাড়াও!",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmAmberQuiz,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = WarmAmberQuiz
                        ) {
                            Text(
                                text = "শুরু",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepNavyBackground,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                item(key = "hub_loading") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = WarmAmberQuiz
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "অফলাইন প্রশ্ন ব্যাংক প্রস্তুত হচ্ছে...",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSlateText
                        )
                    }
                }
            }

            items(WbbseSubject.entries, key = { it.id }) { subject ->
                val meta = subjectStats[subject]
                val cap = (meta?.bankCapacity ?: 1000).coerceAtLeast(1000)
                val readyCount = ((meta?.loadedMcqCount ?: 60) + (meta?.loadedSaqCount ?: 50)).coerceAtLeast(100)
                SubjectBankCard(
                    subject = subject,
                    bankCapacity = cap,
                    readyQuestionCount = readyCount,
                    onClick = {
                        if (acceptsSubjectTaps) {
                            onSelectSubject(subject)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SubjectBankCard(
    subject: WbbseSubject,
    bankCapacity: Int,
    readyQuestionCount: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = DarkSlateCard,
        border = BorderStroke(1.dp, subject.accentColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("short_master_subject_${subject.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = subject.accentColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, subject.accentColor.copy(alpha = 0.45f)),
                modifier = Modifier.size(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    PixelArtSubjectIcon(
                        subject = subject,
                        contentDescription = subject.englishName,
                        size = 32.dp
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = subject.bengaliName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OffWhiteText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subject.shortCode,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = subject.accentColor
                    )
                }
                Text(
                    text = subject.descriptionBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = WarmAmberQuiz.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "🎯 ${bankCapacity}+ প্রশ্ন",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = WarmAmberQuiz,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = EmeraldGreenProgress.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "MCQ & SAQ • ${toBengaliNumeral(readyQuestionCount)}+ রেডি",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreenProgress,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RoyalBlueStudy.copy(alpha = 0.18f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Open ${subject.englishName}",
                        tint = RoyalBlueStudy
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShortMasterConfigView(
    subject: WbbseSubject,
    state: ShortMasterUiState,
    gamificationState: GamificationUiState,
    onSelectScopeMode: (ShortMasterScopeMode) -> Unit,
    onSelectChapter: (String) -> Unit,
    onSelectMode: (ShortMasterTestMode) -> Unit,
    onSelectCount: (Int) -> Unit,
    onStartTest: () -> Unit,
    onStartQuickWin: () -> Unit,
    onStartBossFight: (String?) -> Unit,
    onBack: () -> Unit
) {
    val resolvedChapters = remember(subject, state.availableChapters) {
        state.availableChapters.ifEmpty { ShortMasterLocalBank.getChaptersForSubject(subject) }
    }
    val effectiveSelectedChapter = state.selectedChapter ?: resolvedChapters.firstOrNull()?.chapterName
    val crownedCountInSubject = remember(subject, gamificationState.crownedChapterKeys) {
        gamificationState.crownedCountForSubject(subject)
    }
    val isChapterMode = state.scopeMode == ShortMasterScopeMode.CHAPTER_WISE
    val countsList = if (isChapterMode) state.chapterAvailableCounts else state.availableCounts
    val activeCount = state.activeRequestedCount

    Column(modifier = Modifier.fillMaxSize()) {
        // Header + Dual Exam Mode Tabs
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("short_master_config_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Subjects",
                            tint = OffWhiteText
                        )
                    }
                    PixelArtSubjectIcon(
                        subject = subject,
                        contentDescription = subject.englishName,
                        size = 28.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${subject.bengaliName} — শর্ট মাস্টার",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = OffWhiteText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "1000+ প্রশ্ন • MCQ ও SAQ • WBBSE ক্লাস ১০",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmAmberQuiz
                        )
                    }
                    Surface(
                        onClick = onStartQuickWin,
                        shape = RoundedCornerShape(10.dp),
                        color = WarmAmberQuiz.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("short_master_subject_quick_win_btn")
                    ) {
                        Text(
                            text = "⚡ ২ মি. কুইক",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = WarmAmberQuiz,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                        )
                    }
                }

                // Dual Mode Selector Tabs at Top
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShortMasterScopeMode.entries.forEach { scopeTab ->
                        val selected = state.scopeMode == scopeTab
                        val accent = if (scopeTab == ShortMasterScopeMode.CHAPTER_WISE) {
                            EmeraldGreenProgress
                        } else {
                            WarmAmberQuiz
                        }
                        Surface(
                            onClick = { onSelectScopeMode(scopeTab) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) accent.copy(alpha = 0.22f) else DarkSlateContainerLow,
                            border = BorderStroke(
                                width = if (selected) 1.6.dp else 1.dp,
                                color = if (selected) accent else DarkSlateBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("short_master_scope_tab_${scopeTab.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                PixelArtToolIcon(
                                    tool = if (scopeTab == ShortMasterScopeMode.CHAPTER_WISE) {
                                        PixelToolIcon.SUBJECTS_LIBRARY
                                    } else {
                                        PixelToolIcon.SHORT_MASTER_TARGET
                                    },
                                    contentDescription = scopeTab.titleBn,
                                    size = 20.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = scopeTab.titleBn,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (selected) accent else OffWhiteText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (scopeTab == ShortMasterScopeMode.CHAPTER_WISE) {
                                            "১০ / ২০ / ৩০টি প্রশ্ন"
                                        } else {
                                            "৩০ / ৪০ / ৫০ / ৬০ / ১০০ Qs"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSlateText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("short_master_config_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isChapterMode) {
                // Step 1 (Chapter Mode): Official WBBSE Class 10 Chapter List with 2D Pixel Art Mini-Icons
                item(key = "chapter_list_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "১. অধ্যায় নির্বাচন করো (WBBSE অফিসিয়াল)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = OffWhiteText
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = EmeraldGreenProgress.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "${toBengaliNumeral(resolvedChapters.size)}টি অধ্যায়",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreenProgress,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                items(
                    items = resolvedChapters,
                    key = { "ch_${it.orderIndex}_${it.chapterName}" }
                ) { chapterMeta ->
                    val isSelected = effectiveSelectedChapter == chapterMeta.chapterName
                    val hasCrown = gamificationState.hasGoldenCrown(subject, chapterMeta.chapterName)
                    ChapterSelectionRow(
                        subject = subject,
                        meta = chapterMeta,
                        isSelected = isSelected,
                        hasGoldenCrown = hasCrown,
                        onClick = { onSelectChapter(chapterMeta.chapterName) }
                    )
                }

                // Chapter Boss Challenge at the end of the chapter list
                item(key = "chapter_boss_fight_card") {
                    val selectedHasCrown = effectiveSelectedChapter != null &&
                        gamificationState.hasGoldenCrown(subject, effectiveSelectedChapter)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSlateCard,
                        border = BorderStroke(1.4.dp, WarmAmberQuiz.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("short_master_boss_fight_card")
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
                                Text(
                                    text = "👑 বস ফাইট (Chapter Boss Challenge)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = WarmAmberQuiz,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = WarmAmberQuiz.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = "👑 ${toBengaliNumeral(crownedCountInSubject)}/${toBengaliNumeral(resolvedChapters.size)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = WarmAmberQuiz,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = "অধ্যায়: ${effectiveSelectedChapter ?: "অধ্যায় বাছাই করো"} • ১০টি চ্যালেঞ্জ প্রশ্ন। ৮০%+ স্কোর করলে এই অধ্যায়ে গোল্ডেন ক্রাউন 👑 আনলক হবে (+৫০ XP বোনাস)!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlateText
                            )
                            Button(
                                onClick = { onStartBossFight(effectiveSelectedChapter) },
                                enabled = !state.isLoadingBank && !effectiveSelectedChapter.isNullOrBlank(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WarmAmberQuiz,
                                    contentColor = DeepNavyBackground
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("short_master_boss_fight_btn")
                            ) {
                                Text(
                                    text = if (selectedHasCrown) {
                                        "👑 বস ফাইট আবার খেলো (ক্রাউন অর্জিত)"
                                    } else {
                                        "👑 বস ফাইট শুরু করো (৮০%+ = গোল্ডেন ক্রাউন)"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            } else {
                // Full Syllabus Hero Banner
                item(key = "config_subject_banner") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = DarkSlateCard,
                        border = BorderStroke(1.2.dp, subject.accentColor.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PixelArtSubjectIcon(
                                subject = subject,
                                contentDescription = subject.englishName,
                                size = 42.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${subject.bengaliName} — সম্পূর্ণ সিলেবাস টেস্ট",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OffWhiteText
                                )
                                Text(
                                    text = "সম্পূর্ণ বই থেকে ৩০–১০০টি প্রশ্নের বোর্ড পরীক্ষা। ভুল উত্তর নীরবে ১/৩/৭ দিন অটো-রিভিশনে যুক্ত হবে।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldGreenProgress
                                )
                            }
                        }
                    }
                }
            }

            // Question Type Selector (MCQ / SAQ / Mixed)
            item(key = "config_mode_section") {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(
                        text = if (isChapterMode) "২. প্রশ্নের ধরন বেছে নাও" else "১. পরীক্ষার ধরন বেছে নাও",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = OffWhiteText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShortMasterTestMode.entries.forEach { mode ->
                            val selected = state.selectedMode == mode
                            Surface(
                                onClick = { onSelectMode(mode) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) RoyalBlueContainer else DarkSlateCard,
                                border = BorderStroke(
                                    width = if (selected) 1.8.dp else 1.dp,
                                    color = if (selected) RoyalBlueStudy else DarkSlateBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("short_master_mode_${mode.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 11.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    PixelArtToolIcon(
                                        tool = when (mode) {
                                            ShortMasterTestMode.MCQ -> PixelToolIcon.EXAMS_QUIZ
                                            ShortMasterTestMode.SAQ -> PixelToolIcon.WRITING_STUDIO
                                            ShortMasterTestMode.MIXED -> PixelToolIcon.SHORT_MASTER_TARGET
                                        },
                                        contentDescription = mode.titleBn,
                                        size = 24.dp
                                    )
                                    Text(
                                        text = mode.shortLabelBn,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (selected) OffWhiteText else MutedSlateText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Question Count Chips (10/20/30 for Chapter-wise, 30/40/50/60/100 for Full Syllabus)
            item(key = "config_count_section") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isChapterMode) "৩. প্রশ্নের সংখ্যা বেছে নাও (অধ্যায়ভিত্তিক)" else "২. প্রশ্নের সংখ্যা বাছাই করো",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = OffWhiteText
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        countsList.forEach { count ->
                            val selected = activeCount == count
                            Surface(
                                onClick = { onSelectCount(count) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) WarmAmberQuiz else DarkSlateElevated,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) WarmAmberQuiz else DarkSlateBorder
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("short_master_count_$count")
                            ) {
                                Text(
                                    text = "${toBengaliNumeral(count)}টি প্রশ্ন",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) DeepNavyBackground else OffWhiteText,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Summary Preview Strip
            item(key = "config_summary_strip") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldGreenContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isChapterMode) "তোমার নির্বাচিত অধ্যায় পরীক্ষা:" else "তোমার নির্বাচিত সম্পূর্ণ সিলেবাস পরীক্ষা:",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldGreenProgress,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isChapterMode) {
                                "${effectiveSelectedChapter ?: "অধ্যায় বাছাই করো"} • ${state.selectedMode.shortLabelBn} • ${toBengaliNumeral(activeCount)}টি প্রশ্ন"
                            } else {
                                "${subject.bengaliName} • ${state.selectedMode.titleBn} • মোট ${toBengaliNumeral(activeCount)}টি প্রশ্ন"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = OffWhiteText
                        )
                    }
                }
            }

            state.errorMessage?.let { err ->
                item(key = "config_err") {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = CoralRedVvi
                    )
                }
            }
        }

        // Bottom CTA Button ("Start Chapter Test" vs "Start Test")
        Surface(
            color = DarkSlateCard,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onStartTest,
                enabled = !state.isLoadingBank && (!isChapterMode || !effectiveSelectedChapter.isNullOrBlank()),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isChapterMode) EmeraldGreenProgress else RoyalBlueStudy,
                    contentColor = if (isChapterMode) DeepNavyBackground else Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(54.dp)
                    .testTag(if (isChapterMode) "short_master_start_chapter_test_btn" else "short_master_start_test_btn")
            ) {
                if (state.isLoadingBank) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                        color = if (isChapterMode) DeepNavyBackground else Color.White
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("প্রশ্নপত্র তৈরি হচ্ছে...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isChapterMode) {
                            "Start Chapter Test (${toBengaliNumeral(activeCount)}টি প্রশ্ন)"
                        } else {
                            "Start Test • পরীক্ষা শুরু করো (${toBengaliNumeral(activeCount)}টি)"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ChapterSelectionRow(
    subject: WbbseSubject,
    meta: ShortMasterChapterMeta,
    isSelected: Boolean,
    hasGoldenCrown: Boolean = false,
    onClick: () -> Unit
) {
    val miniPixelIcon = remember(subject, meta.chapterName) {
        pickChapterMiniPixelIcon(subject, meta.chapterName)
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) EmeraldGreenContainer.copy(alpha = 0.65f) else DarkSlateCard,
        border = BorderStroke(
            width = if (isSelected) 1.6.dp else 1.dp,
            color = if (isSelected) EmeraldGreenProgress else if (hasGoldenCrown) WarmAmberQuiz.copy(alpha = 0.55f) else DarkSlateBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("short_master_chapter_item_${meta.orderIndex}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) DeepNavyBackground else DarkSlateElevated,
                border = BorderStroke(
                    1.dp,
                    if (isSelected) EmeraldGreenProgress.copy(alpha = 0.7f) else subject.accentColor.copy(alpha = 0.35f)
                ),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    PixelArtToolIcon(
                        tool = miniPixelIcon,
                        contentDescription = meta.chapterName,
                        size = 22.dp
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = meta.chapterName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = OffWhiteText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = WarmAmberQuiz.copy(alpha = 0.16f),
                        border = BorderStroke(0.8.dp, WarmAmberQuiz.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "${toBengaliNumeral(meta.taggedBankCount.coerceAtLeast(30))}+ প্রশ্ন",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = WarmAmberQuiz,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    if (hasGoldenCrown) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = WarmAmberQuiz.copy(alpha = 0.24f),
                            border = BorderStroke(0.9.dp, WarmAmberQuiz)
                        ) {
                            Text(
                                text = "👑 ক্রাউন",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = WarmAmberQuiz,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "MCQ + SAQ • তাৎক্ষণিক ফিল্টার",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) EmeraldGreenProgress else MutedSlateText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected chapter",
                    tint = EmeraldGreenProgress,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

private fun pickChapterMiniPixelIcon(subject: WbbseSubject, chapterName: String): PixelToolIcon {
    val lower = chapterName.lowercase()
    return when {
        lower.contains("ব্যাকরণ") || lower.contains("grammar") || lower.contains("কারক") || lower.contains("সমাস") ->
            PixelToolIcon.GRAMMAR_LAB
        lower.contains("ম্যাপ") || lower.contains("মানচিত্র") || lower.contains("উপগ্রহ") ->
            PixelToolIcon.MAP_POINTING
        lower.contains("উপপাদ্য") || lower.contains("ত্রিকোণমিতি") || lower.contains("শঙ্কু") || lower.contains("গোলক") || lower.contains("চোঙ") ->
            PixelToolIcon.MATH_SOLVER
        lower.contains("আলো") || lower.contains("চলতড়িৎ") || lower.contains("নিউক্লিয়াস") || lower.contains("রসায়ন") ->
            PixelToolIcon.DIAGRAM_LAB
        lower.contains("কবিতা") || lower.contains("নাটক") || lower.contains("fable") || lower.contains("fever") || lower.contains("snail") ->
            PixelToolIcon.WRITING_STUDIO
        lower.contains("বিদ্রোহ") || lower.contains("আন্দোলন") ->
            PixelToolIcon.BRAHMASTRAM_VVI
        lower.contains("পরিবেশ") || lower.contains("অভিযোজন") ->
            PixelToolIcon.SUBJECT_LIFE_SCIENCE
        else -> subject.toPixelToolIcon()
    }
}

internal fun toBengaliNumeral(number: Int): String {
    val s = number.toString()
    val sb = StringBuilder(s.length)
    for (ch in s) {
        sb.append(
            when (ch) {
                '0' -> '০'
                '1' -> '১'
                '2' -> '২'
                '3' -> '৩'
                '4' -> '৪'
                '5' -> '৫'
                '6' -> '৬'
                '7' -> '৭'
                '8' -> '৮'
                '9' -> '৯'
                else -> ch
            }
        )
    }
    return sb.toString()
}

private fun formatWithComma(value: Int): String =
    if (value >= 1000) "${value / 1000},${String.format("%03d", value % 1000)}" else value.toString()
