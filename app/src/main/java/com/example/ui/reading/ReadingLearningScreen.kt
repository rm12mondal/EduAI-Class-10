package com.example.ui.reading

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.reading.ReadingScienceMathSstBank
import com.example.model.MathSolvedProblem
import com.example.model.ReadingAudioState
import com.example.model.ReadingChapterContent
import com.example.model.ReadingChapterTab
import com.example.model.ReadingDeepDiveItem
import com.example.model.ReadingLearningUiState
import com.example.model.ReadingSegment
import com.example.model.ReadingStage
import com.example.model.VoiceSpeakerRole
import com.example.model.WbbseSubject
import com.example.ui.common.PixelArtSubjectIcon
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
fun ReadingLearningScreen(
    state: ReadingLearningUiState,
    onBack: () -> Unit,
    onSelectSubject: (WbbseSubject) -> Unit,
    onSelectChapter: (ReadingChapterContent) -> Unit,
    onSelectChapterTab: (ReadingChapterTab) -> Unit,
    onToggleEnglishBengaliTranslation: () -> Unit,
    onTogglePlayPauseAudio: () -> Unit,
    onPlayAudioFromIndex: (Int) -> Unit,
    onStopAudio: () -> Unit,
    onSetAudioSpeed: (Float) -> Unit,
    onStartQuickTest: () -> Unit,
    onSelectQuizMcq: (String, Int) -> Unit,
    onUpdateQuizSaq: (String, String) -> Unit,
    onSubmitNonMathQuiz: () -> Unit,
    onSelectMathPracticeProblem: (Int) -> Unit,
    onAttachMathPhotoUri: (Int, Uri) -> Unit,
    onClearMathPhoto: (Int) -> Unit,
    onEvaluateActiveMathPhoto: () -> Unit,
    onLoadDeepDive: () -> Unit,
    onSpeakDeepDive: (ReadingDeepDiveItem) -> Unit,
    onUpdateFeynmanInput: (String) -> Unit,
    onSubmitFeynmanCheck: () -> Unit,
    onOpenFullFeynmanMode: () -> Unit = {},
    onPrepareSystemPicker: () -> Unit,
    onDismissError: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = true) { onBack() }

    val headerTitle = when (state.stage) {
        ReadingStage.SUBJECT_GRID -> "স্মার্ট রিডিং ও লার্নিং"
        ReadingStage.CHAPTER_LIST -> "${state.selectedSubject?.bengaliName.orEmpty()} • অধ্যায় তালিকা"
        ReadingStage.READER -> state.selectedChapter?.title ?: "অধ্যায় পাঠ"
        ReadingStage.QUICK_TEST -> if (state.isMathSelected) "গণিত খাতা চেকার টেস্ট" else "অধ্যায় শেষের কুইক টেস্ট"
        ReadingStage.TEST_RESULT -> "কুইক টেস্ট ফলাফল"
    }

    val headerSubtitle = when (state.stage) {
        ReadingStage.SUBJECT_GRID -> "রিডিং, অডিও, ২ডি ডায়াগ্রাম, স্মার্ট লার্নিং, ফেইনম্যান ও কুইক টেস্ট"
        ReadingStage.CHAPTER_LIST -> "যেকোনো অধ্যায়ে ট্যাপ করে রিডিং, অডিও ও স্মার্ট লার্নিং শুরু করো"
        ReadingStage.READER -> state.selectedChapter?.let { ch ->
            listOf(ch.categoryTag, ch.authorOrPoet).filter { it.isNotBlank() }.joinToString(" • ")
        } ?: ""
        ReadingStage.QUICK_TEST -> state.selectedChapter?.title.orEmpty()
        ReadingStage.TEST_RESULT -> state.selectedChapter?.title.orEmpty()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepNavyBackground)
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // Top Bar
            Surface(
                color = DarkSlateCard,
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("reading_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "ফিরে যাও",
                            tint = OffWhiteText
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = OffWhiteText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (headerSubtitle.isNotBlank()) {
                            Text(
                                text = headerSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlateText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (state.stage == ReadingStage.READER && state.audioState.isPlaying) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = EmeraldGreenContainer,
                            border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = EmeraldGreenProgress,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "অডিও চালু",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldGreenProgress
                                )
                            }
                        }
                    }
                }
            }

            // Dismissible Error Banner
            state.errorMessage?.let { err ->
                Surface(
                    color = CoralRedContainer,
                    border = BorderStroke(1.dp, CoralRedVvi.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = OffWhiteText,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismissError,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "বন্ধ করো",
                                tint = OffWhiteText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Stage Body
            when (state.stage) {
                ReadingStage.SUBJECT_GRID -> ReadingSubjectGridStage(
                    onSelectSubject = onSelectSubject,
                    modifier = Modifier.weight(1f)
                )

                ReadingStage.CHAPTER_LIST -> ReadingChapterListStage(
                    subject = state.selectedSubject ?: WbbseSubject.BENGALI,
                    chapters = state.chaptersForSubject,
                    onSelectChapter = onSelectChapter,
                    modifier = Modifier.weight(1f)
                )

                ReadingStage.READER -> {
                    val chapter = state.selectedChapter
                    if (chapter != null) {
                        ReadingInteractiveChapterStage(
                            chapter = chapter,
                            activeChapterTab = state.activeChapterTab,
                            audioState = state.audioState,
                            showEnglishBengaliTranslation = state.showEnglishBengaliTranslation,
                            isLoadingDeepDive = state.isLoadingDeepDive,
                            deepDiveItems = state.deepDiveItems,
                            feynmanInputText = state.feynmanInputText,
                            isEvaluatingFeynman = state.isEvaluatingFeynman,
                            feynmanScoreOutOf10 = state.feynmanScoreOutOf10,
                            feynmanFeedbackBn = state.feynmanFeedbackBn,
                            onSelectChapterTab = onSelectChapterTab,
                            onToggleEnglishBengaliTranslation = onToggleEnglishBengaliTranslation,
                            onTogglePlayPauseAudio = onTogglePlayPauseAudio,
                            onPlayAudioFromIndex = onPlayAudioFromIndex,
                            onStopAudio = onStopAudio,
                            onSetAudioSpeed = onSetAudioSpeed,
                            onLoadDeepDive = onLoadDeepDive,
                            onSpeakDeepDive = onSpeakDeepDive,
                            onUpdateFeynmanInput = onUpdateFeynmanInput,
                            onSubmitFeynmanCheck = onSubmitFeynmanCheck,
                            onOpenFullFeynmanMode = onOpenFullFeynmanMode,
                            onStartQuickTest = onStartQuickTest,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                ReadingStage.QUICK_TEST -> {
                    val chapter = state.selectedChapter
                    if (chapter != null) {
                        if (chapter.subject == WbbseSubject.MATHEMATICS) {
                            ReadingMathQuickTestView(
                                chapter = chapter,
                                state = state,
                                onSelectProblem = onSelectMathPracticeProblem,
                                onAttachPhotoUri = onAttachMathPhotoUri,
                                onClearPhoto = onClearMathPhoto,
                                onEvaluatePhoto = onEvaluateActiveMathPhoto,
                                onPrepareSystemPicker = onPrepareSystemPicker,
                                onShowToast = onShowToast,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            ReadingNonMathQuickTestView(
                                chapter = chapter,
                                state = state,
                                onSelectMcq = onSelectQuizMcq,
                                onUpdateSaq = onUpdateQuizSaq,
                                onSubmit = onSubmitNonMathQuiz,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                ReadingStage.TEST_RESULT -> {
                    state.testResult?.let { result ->
                        ReadingQuickTestResultView(
                            result = result,
                            onRetakeTest = onStartQuickTest,
                            onBackToReader = onBack,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadingSubjectGridStage(
    onSelectSubject: (WbbseSubject) -> Unit,
    modifier: Modifier = Modifier
) {
    val subjects = remember { WbbseSubject.entries.toList() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Banner
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF0F766E))
                        )
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "স্মার্ট রিডিং ও লার্নিং — ৭ বিষয়ের ৭৭টি অধ্যায়",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "১ম ট্যাবে রিডিং, অডিও ও ২ডি ডায়াগ্রাম; ২য় ট্যাবে সহজ পয়েন্ট, AI ডিপ-ডাইভ ও ফেইনম্যান চেক; শেষে কুইক টেস্ট।",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE2E8F0),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("reading_subject_grid")
        ) {
            items(subjects, key = { it.id }) { subject ->
                val highlightTag = remember(subject) {
                    when (subject) {
                        WbbseSubject.BENGALI -> "পুরুষ/নারী কণ্ঠ • কোনি"
                        WbbseSubject.ENGLISH -> "English + বাংলা অনুবাদ"
                        WbbseSubject.MATHEMATICS -> "সমাধান + খাতা চেকার"
                        WbbseSubject.PHYSICAL_SCIENCE -> "সহজ ব্যাখ্যা + অডিও"
                        WbbseSubject.LIFE_SCIENCE -> "সহজ ব্যাখ্যা + অডিও"
                        WbbseSubject.HISTORY -> "গল্পের মতো অডিও পাঠ"
                        WbbseSubject.GEOGRAPHY -> "সহজ ব্যাখ্যা + অডিও"
                    }
                }
                val accent = remember(subject) { subjectAccentColor(subject) }

                Surface(
                    onClick = { onSelectSubject(subject) },
                    shape = RoundedCornerShape(18.dp),
                    color = DarkSlateCard,
                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("reading_subject_card_${subject.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                PixelArtSubjectIcon(
                                    subject = subject,
                                    size = 30.dp
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = DarkSlateContainerLow,
                                    border = BorderStroke(0.8.dp, accent.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = ReadingScienceMathSstBank.chapterCountLabelBn(subject),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = OffWhiteText,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = subject.bengaliName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = OffWhiteText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = highlightTag,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadingChapterListStage(
    subject: WbbseSubject,
    chapters: List<ReadingChapterContent>,
    onSelectChapter: (ReadingChapterContent) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = remember(subject) { subjectAccentColor(subject) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("reading_chapter_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(chapters, key = { it.id }) { chapter ->
            Surface(
                onClick = { onSelectChapter(chapter) },
                shape = RoundedCornerShape(16.dp),
                color = DarkSlateCard,
                border = BorderStroke(1.dp, DarkSlateBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("reading_chapter_card_${chapter.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${chapter.chapterNumber}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = accent.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = chapter.categoryTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            if (chapter.authorOrPoet.isNotBlank()) {
                                Text(
                                    text = chapter.authorOrPoet,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmAmberQuiz,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = OffWhiteText
                        )
                        if (chapter.summaryBn.isNotBlank()) {
                            Text(
                                text = chapter.summaryBn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlateText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = 0.2f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "পড়া শুরু করো",
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadingInteractiveChapterStage(
    chapter: ReadingChapterContent,
    activeChapterTab: ReadingChapterTab,
    audioState: ReadingAudioState,
    showEnglishBengaliTranslation: Boolean,
    isLoadingDeepDive: Boolean,
    deepDiveItems: List<ReadingDeepDiveItem>,
    feynmanInputText: String,
    isEvaluatingFeynman: Boolean,
    feynmanScoreOutOf10: Int?,
    feynmanFeedbackBn: String?,
    onSelectChapterTab: (ReadingChapterTab) -> Unit,
    onToggleEnglishBengaliTranslation: () -> Unit,
    onTogglePlayPauseAudio: () -> Unit,
    onPlayAudioFromIndex: (Int) -> Unit,
    onStopAudio: () -> Unit,
    onSetAudioSpeed: (Float) -> Unit,
    onLoadDeepDive: () -> Unit,
    onSpeakDeepDive: (ReadingDeepDiveItem) -> Unit,
    onUpdateFeynmanInput: (String) -> Unit,
    onSubmitFeynmanCheck: () -> Unit,
    onOpenFullFeynmanMode: () -> Unit,
    onStartQuickTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = remember(chapter.subject) { subjectAccentColor(chapter.subject) }
    val speeds = remember { listOf(0.75f, 1.0f, 1.25f, 1.5f) }

    Column(modifier = modifier.fillMaxSize()) {
        // Unified Chapter Top 2-Tab Switcher: Tab 1 (রিডিং ও অডিও) | Tab 2 (স্মার্ট লার্নিং ও ফেইনম্যান)
        Surface(
            color = DarkSlateContainerLow,
            border = BorderStroke(1.dp, DarkSlateBorder),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .testTag("reading_chapter_tab_switcher")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ReadingChapterTab.entries.forEach { tab ->
                    val selected = tab == activeChapterTab
                    Surface(
                        onClick = { onSelectChapterTab(tab) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) RoyalBlueStudy else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("reading_chapter_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (tab == ReadingChapterTab.READING_AUDIO) {
                                    Icons.AutoMirrored.Rounded.MenuBook
                                } else {
                                    Icons.Rounded.Psychology
                                },
                                contentDescription = null,
                                tint = if (selected) Color.White else MutedSlateText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = tab.labelBn,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) Color.White else MutedSlateText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Sticky Multi-Voice Audio Player Bar (shown in Tab 1: রিডিং ও অডিও)
        if (activeChapterTab == ReadingChapterTab.READING_AUDIO) {
        Surface(
            color = DarkSlateContainerLow,
            border = BorderStroke(1.dp, DarkSlateBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onTogglePlayPauseAudio,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (audioState.isPlaying) WarmAmberQuiz else EmeraldGreenProgress,
                            contentColor = Color(0xFF0F172A)
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("reading_audio_play_pause_btn")
                    ) {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (audioState.isPlaying) "বিরতি" else "শুনুন",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                audioState.isPlaying -> "বিরতি"
                                audioState.isPaused -> "চালিয়ে যাও"
                                else -> "অডিও শুনুন"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (audioState.isPlaying || audioState.isPaused) {
                        IconButton(
                            onClick = onStopAudio,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CoralRedContainer)
                                .testTag("reading_audio_stop_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = "অডিও বন্ধ করো",
                                tint = CoralRedVvi,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Speed chips
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        speeds.forEach { spd ->
                            val selected = kotlin.math.abs(audioState.speed - spd) < 0.05f
                            Surface(
                                onClick = { onSetAudioSpeed(spd) },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) RoyalBlueStudy else DarkSlateCard,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) RoyalBlueStudy else DarkSlateBorder
                                ),
                                modifier = Modifier.testTag("reading_speed_$spd")
                            ) {
                                Text(
                                    text = "${if (spd == 1.0f) "1" else spd}x",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else MutedSlateText,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Active Voice Profile Indicator (e.g., Male/Female voice in Bengali dialogues)
                if (audioState.activeVoiceLabel.isNotBlank() || chapter.subject == WbbseSubject.BENGALI) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = if (audioState.isPlaying) EmeraldGreenProgress else MutedSlateText,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (audioState.activeVoiceLabel.isNotBlank()) {
                                "সক্রিয় কণ্ঠ: ${audioState.activeVoiceLabel}"
                            } else {
                                "যেকোনো অনুচ্ছেদ বা সংলাপে ট্যাপ করে শোনা শুরু করো (পুরুষ/নারী অটো-ভয়েস সক্রিয়)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (audioState.isPlaying) EmeraldGreenProgress else MutedSlateText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // English 1-tap "বাংলা অনুবাদ পড়ুন ও শুনুন" toggle
                if (chapter.subject == WbbseSubject.ENGLISH) {
                    HorizontalDivider(color = DarkSlateBorder)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleEnglishBengaliTranslation() }
                            .testTag("reading_english_bn_translation_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                tint = WarmAmberQuiz,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "বাংলা অনুবাদ পড়ুন ও শুনুন",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OffWhiteText
                                )
                                Text(
                                    text = if (showEnglishBengaliTranslation) {
                                        "লাইন-বাই-লাইন বাংলা অনুবাদ ও বাংলা অডিও চালু আছে"
                                    } else {
                                        "চালু করলে প্রতিটি লাইনের বাংলা অর্থ দেখবে ও বাংলায় শুনবে"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlateText
                                )
                            }
                        }
                        Switch(
                            checked = showEnglishBengaliTranslation,
                            onCheckedChange = { onToggleEnglishBengaliTranslation() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF0F172A),
                                checkedTrackColor = WarmAmberQuiz
                            )
                        )
                    }
                }
            }
        }
        } // end if activeChapterTab == READING_AUDIO

        // Scrollable Chapter Content (Tab 1: রিডিং ও অডিও | Tab 2: স্মার্ট লার্নিং ও ফেইনম্যান)
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("reading_chapter_content_list"),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (activeChapterTab == ReadingChapterTab.READING_AUDIO) {
                // Author / Poet / Source / Summary Header Card
                item(key = "chapter_meta_header") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSlateCard,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = chapter.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = OffWhiteText
                            )
                            if (chapter.authorOrPoet.isNotBlank()) {
                                Text(
                                    text = "লেখক / কবি: ${chapter.authorOrPoet}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = WarmAmberQuiz
                                )
                            }
                            if (chapter.sourceInfo.isNotBlank()) {
                                Text(
                                    text = chapter.sourceInfo,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldGreenProgress
                                )
                            }
                            if (chapter.summaryBn.isNotBlank()) {
                                Text(
                                    text = chapter.summaryBn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlateText,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }

                // 2D Zero-Bloat Vector Illustration & Diagram Card for EVERY chapter
                item(key = "chapter_2d_illustration") {
                    ReadingChapterIllustrationCard(chapter = chapter)
                }

                if (chapter.subject == WbbseSubject.MATHEMATICS) {
                    itemsIndexed(chapter.mathProblems, key = { _, p -> p.id }) { idx, problem ->
                        MathSolvedProblemCard(
                            problem = problem,
                            isCurrentlySpeaking = audioState.isPlaying && audioState.activeSegmentIndex == idx,
                            onPlayProblemAudio = { onPlayAudioFromIndex(idx) }
                        )
                    }
                } else {
                    itemsIndexed(chapter.segments, key = { _, seg -> seg.id }) { idx, segment ->
                        ReadingSegmentCard(
                            segment = segment,
                            isEnglishSubject = chapter.subject == WbbseSubject.ENGLISH,
                            showBengaliTranslation = showEnglishBengaliTranslation,
                            isCurrentlySpeaking = audioState.isPlaying && audioState.activeSegmentIndex == idx,
                            onTapPlayFromHere = { onPlayAudioFromIndex(idx) }
                        )
                    }
                }
            } else {
                // ==================== TAB 2: স্মার্ট লার্নিং ও ফেইনম্যান ====================
                item(key = "smart_bullet_summary_card") {
                    val bulletPoints = remember(chapter.id) {
                        buildList {
                            if (chapter.summaryBn.isNotBlank()) {
                                add("মূল সারাংশ: ${chapter.summaryBn}")
                            }
                            if (chapter.subject == WbbseSubject.MATHEMATICS) {
                                chapter.mathProblems.forEach { prob ->
                                    add("${prob.title}: ${prob.methodAndFormulaBn}")
                                }
                            } else {
                                chapter.segments.forEach { seg ->
                                    val keyNote = seg.keyLineMeaning.ifBlank { seg.bengaliTranslation }
                                    if (keyNote.isNotBlank()) {
                                        add(keyNote)
                                    }
                                }
                            }
                        }.distinct().take(10)
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSlateCard,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("smart_learning_bullet_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = EmeraldGreenProgress,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "সহজ বুলেট-পয়েন্ট ব্যাখ্যা ও মূল সূত্র",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldGreenProgress
                                )
                            }
                            bulletPoints.forEachIndexed { idx, pt ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = WarmAmberQuiz
                                    )
                                    Text(
                                        text = pt,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OffWhiteText,
                                        lineHeight = 20.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Online AI Deep-Dive CTA Button ("AI দিয়ে আরও বিস্তারিত পড়ো")
                item(key = "chapter_online_deep_dive_cta") {
                    OutlinedButton(
                        onClick = onLoadDeepDive,
                        enabled = !isLoadingDeepDive,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, WarmAmberQuiz.copy(alpha = 0.75f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = WarmAmberContainer.copy(alpha = 0.25f),
                            contentColor = WarmAmberQuiz
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("reading_deep_dive_btn")
                    ) {
                        if (isLoadingDeepDive) {
                            CircularProgressIndicator(
                                color = WarmAmberQuiz,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AI আরও বিস্তারিত পাঠ তৈরি করছে...",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (chapter.subject == WbbseSubject.MATHEMATICS) {
                                    "AI দিয়ে আরও বোর্ড অঙ্ক সমাধান পড়ো (Deep Dive)"
                                } else {
                                    "AI দিয়ে আরও বিস্তারিত পড়ো (Deep Dive)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Loaded Online AI Deep-Dive Expansion Cards
                items(deepDiveItems, key = { it.id }) { deepItem ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = RoyalBlueContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.2.dp, RoyalBlueStudy.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reading_deep_dive_card_${deepItem.id}")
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
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = EmeraldGreenContainer
                                ) {
                                    Text(
                                        text = deepItem.sourceBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldGreenProgress,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onSpeakDeepDive(deepItem) },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(RoyalBlueStudy.copy(alpha = 0.25f))
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "ডিপ-ডাইভ অডিও শোনো",
                                        tint = OffWhiteText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = deepItem.titleBn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = WarmAmberQuiz
                            )
                            Text(
                                text = deepItem.bodyBn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = OffWhiteText,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }

                // Inline "AI-কে পড়া বোঝাও" Feynman Technique Check Card
                item(key = "chapter_inline_feynman_card") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSlateCard,
                        border = BorderStroke(1.2.dp, RoyalBlueStudy.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reading_inline_feynman_card")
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Psychology,
                                        contentDescription = null,
                                        tint = RoyalBlueStudy,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "AI-কে পড়া বোঝাও (ফেইনম্যান চেক)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = OffWhiteText
                                    )
                                }
                                if (feynmanScoreOutOf10 != null) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = EmeraldGreenContainer
                                    ) {
                                        Text(
                                            text = "স্কোর: $feynmanScoreOutOf10/10",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = EmeraldGreenProgress,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "‘${chapter.title}’ থেকে তুমি যা বুঝেছো তা ২-৪ লাইনে নিজের সহজ ভাষায় লেখো — AI বলে দেবে কোথায় কনসেপ্টের ফাঁক রয়েছে!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlateText,
                                lineHeight = 18.sp
                            )

                            OutlinedTextField(
                                value = feynmanInputText,
                                onValueChange = onUpdateFeynmanInput,
                                placeholder = {
                                    Text(
                                        text = "যেমন: এই অধ্যায়ের মূল সূত্র বা বিষয়বস্তু হল...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSlateText
                                    )
                                },
                                minLines = 3,
                                maxLines = 6,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = OffWhiteText,
                                    unfocusedTextColor = OffWhiteText,
                                    focusedBorderColor = RoyalBlueStudy,
                                    unfocusedBorderColor = DarkSlateBorder
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reading_feynman_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onSubmitFeynmanCheck,
                                    enabled = !isEvaluatingFeynman && feynmanInputText.isNotBlank(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoyalBlueStudy,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("reading_feynman_submit_btn")
                                ) {
                                    if (isEvaluatingFeynman) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("যাচাই হচ্ছে...", style = MaterialTheme.typography.labelMedium)
                                    } else {
                                        Text(
                                            text = "AI-কে বোঝাও ও যাচাই করো",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = onOpenFullFeynmanMode,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, DarkSlateBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("reading_open_full_feynman_btn")
                                ) {
                                    Text(
                                        text = "ভয়েস মোড",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = OffWhiteText
                                    )
                                }
                            }

                            feynmanFeedbackBn?.let { fb ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmeraldGreenContainer.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = fb,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OffWhiteText,
                                        lineHeight = 20.sp,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // Bright Pinned End-of-Chapter Quick Test CTA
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
                    onClick = onStartQuickTest,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreenProgress,
                        contentColor = Color(0xFF0F172A)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("reading_start_quick_test_btn")
                ) {
                    Icon(
                        imageVector = if (chapter.subject == WbbseSubject.MATHEMATICS) {
                            Icons.Rounded.Calculate
                        } else {
                            Icons.Rounded.Quiz
                        },
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "পড়া শেষ — কুইক টেস্ট দাও",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadingSegmentCard(
    segment: ReadingSegment,
    isEnglishSubject: Boolean,
    showBengaliTranslation: Boolean,
    isCurrentlySpeaking: Boolean,
    onTapPlayFromHere: () -> Unit
) {
    val roleAccent = when (segment.speakerRole) {
        VoiceSpeakerRole.MALE -> Color(0xFF38BDF8)
        VoiceSpeakerRole.FEMALE -> Color(0xFFF472B6)
        VoiceSpeakerRole.NARRATOR -> RoyalBlueStudy
    }

    Surface(
        onClick = onTapPlayFromHere,
        shape = RoundedCornerShape(16.dp),
        color = if (isCurrentlySpeaking) RoyalBlueContainer.copy(alpha = 0.65f) else DarkSlateCard,
        border = BorderStroke(
            width = if (isCurrentlySpeaking) 1.6.dp else 1.dp,
            color = if (isCurrentlySpeaking) EmeraldGreenProgress else DarkSlateBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (segment.speakerName.isNotBlank() || isCurrentlySpeaking) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (segment.speakerName.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = roleAccent.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, roleAccent.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "${segment.speakerName} • ${segment.speakerRole.badgeBn}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = roleAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (isCurrentlySpeaking) {
                        Text(
                            text = "🔊 চলছে...",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldGreenProgress
                        )
                    }
                }
            }

            Text(
                text = segment.text,
                style = MaterialTheme.typography.bodyMedium,
                color = OffWhiteText,
                lineHeight = 24.sp
            )

            if (isEnglishSubject && showBengaliTranslation && segment.bengaliTranslation.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarmAmberContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "বাংলা অনুবাদ:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = WarmAmberQuiz
                        )
                        Text(
                            text = segment.bengaliTranslation,
                            style = MaterialTheme.typography.bodySmall,
                            color = OffWhiteText,
                            lineHeight = 21.sp
                        )
                    }
                }
            }

            if (segment.keyLineMeaning.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldGreenContainer.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💡 মূল ভাব / Key Meaning: ${segment.keyLineMeaning}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGreenProgress,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MathSolvedProblemCard(
    problem: MathSolvedProblem,
    isCurrentlySpeaking: Boolean,
    onPlayProblemAudio: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DarkSlateCard,
        border = BorderStroke(
            width = if (isCurrentlySpeaking) 1.6.dp else 1.dp,
            color = if (isCurrentlySpeaking) EmeraldGreenProgress else DarkSlateBorder
        ),
        modifier = Modifier.fillMaxWidth()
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
                Text(
                    text = problem.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = WarmAmberQuiz,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    onClick = onPlayProblemAudio,
                    shape = RoundedCornerShape(999.dp),
                    color = if (isCurrentlySpeaking) EmeraldGreenProgress else RoyalBlueContainer,
                    modifier = Modifier.testTag("math_problem_audio_${problem.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "পদ্ধতি ও সমাধান শুনুন",
                            tint = if (isCurrentlySpeaking) Color(0xFF0F172A) else OffWhiteText,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isCurrentlySpeaking) "চলছে..." else "শুনুন",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isCurrentlySpeaking) Color(0xFF0F172A) else OffWhiteText
                        )
                    }
                }
            }

            // Problem Statement
            Text(
                text = problem.problemStatement,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OffWhiteText,
                lineHeight = 22.sp
            )

            // "কীভাবে অঙ্কটি করবে (পদ্ধতি ও সূত্র)" Box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RoyalBlueContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF93C5FD),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "কীভাবে অঙ্কটি করবে (পদ্ধতি ও সূত্র)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF93C5FD)
                        )
                    }
                    Text(
                        text = problem.methodAndFormulaBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = OffWhiteText,
                        lineHeight = 21.sp
                    )
                }
            }

            // Step-by-Step Solution
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "ধাপে ধাপে সমাধান (Step-by-Step Solution):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = EmeraldGreenProgress
                )
                problem.steps.forEach { step ->
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodySmall,
                        color = OffWhiteText,
                        lineHeight = 20.sp
                    )
                }
            }

            // Final Answer Highlight
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmeraldGreenContainer,
                border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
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
                        text = problem.finalAnswer,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldGreenProgress
                    )
                }
            }
        }
    }
}

internal fun subjectAccentColor(subject: WbbseSubject): Color = when (subject) {
    WbbseSubject.BENGALI -> Color(0xFFF43F5E)
    WbbseSubject.ENGLISH -> Color(0xFF3B82F6)
    WbbseSubject.MATHEMATICS -> Color(0xFFF59E0B)
    WbbseSubject.PHYSICAL_SCIENCE -> Color(0xFF06B6D4)
    WbbseSubject.LIFE_SCIENCE -> Color(0xFF10B981)
    WbbseSubject.HISTORY -> Color(0xFFA855F7)
    WbbseSubject.GEOGRAPHY -> Color(0xFF14B8A6)
}
