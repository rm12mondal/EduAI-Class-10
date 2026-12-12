package com.example.ui.exam

import android.net.Uri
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ai.OnlineAiConfigState
import com.example.model.OnlineExamQuestionType
import com.example.model.OnlineExamStudioStage
import com.example.model.OnlineExamStudioUiState
import com.example.model.WbbseMarkDistribution
import com.example.model.WbbseSubject
import com.example.ui.common.PixelArtSubjectIcon
import com.example.ui.common.PixelArtToolIcon
import com.example.ui.common.PixelToolIcon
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
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.WarmAmberContainer
import com.example.ui.theme.WarmAmberQuiz

@Composable
fun OnlineExamStudioScreen(
    state: OnlineExamStudioUiState,
    onlineAiConfig: OnlineAiConfigState,
    onBack: () -> Unit,
    onSelectSubject: (WbbseSubject) -> Unit,
    onSelectFullSyllabus: () -> Unit,
    onToggleChapter: (String) -> Unit,
    onSelectQuestionType: (OnlineExamQuestionType) -> Unit,
    onSelectQuestionCount: (Int) -> Unit,
    onStartFreshExam: () -> Unit,
    onSelectMcqOption: (String, Int) -> Unit,
    onUpdateTypedAnswer: (String, String) -> Unit,
    onAttachPhotoUri: (String, Uri) -> Unit,
    onRemovePhoto: (String) -> Unit,
    onPrevQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onSubmitExam: () -> Unit,
    onOpenModelSettings: () -> Unit,
    onPrepareSystemPicker: () -> Unit,
    onDismissError: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = true) { onBack() }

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
                .widthIn(max = 720.dp)
        ) {
            // Top Bar
            Surface(
                color = DarkSlateCard,
                tonalElevation = 3.dp,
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
                                .testTag("online_exam_studio_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = OffWhiteText
                            )
                        }
                        PixelArtToolIcon(
                            tool = PixelToolIcon.EXAMS_QUIZ,
                            contentDescription = "Online Exam Studio",
                            size = 28.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "অনলাইন MCQ, SAQ ও বড় প্রশ্ন",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = OffWhiteText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subLine = when (state.stage) {
                                OnlineExamStudioStage.SUBJECT_SELECT ->
                                    "ধাপ ১/৩ • বিষয় বাছাই করো (প্রতিবার ১০০% নতুন প্রশ্ন)"
                                OnlineExamStudioStage.CONFIG ->
                                    "${state.selectedSubject?.bengaliName.orEmpty()} • অধ্যায়, ধরন ও প্রশ্ন সংখ্যা"
                                OnlineExamStudioStage.GENERATING ->
                                    "অনলাইন AI ইউনিক প্রশ্নপত্র তৈরি করছে..."
                                OnlineExamStudioStage.ACTIVE_EXAM -> {
                                    val subj = state.selectedSubject
                                    val typeLabel = if (subj != null) {
                                        val s = WbbseMarkDistribution.getSpec(subj, state.selectedType)
                                        "${s.labelBn} (${s.marksBadgeBn})"
                                    } else {
                                        state.selectedType.labelBn
                                    }
                                    "${subj?.bengaliName.orEmpty()} • $typeLabel (${state.answeredCount}/${state.questions.size} উত্তর দেওয়া)"
                                }
                                OnlineExamStudioStage.EVALUATING ->
                                    "AI পরীক্ষক খাতা মূল্যায়ন করছে..."
                                OnlineExamStudioStage.RESULT ->
                                    "পরীক্ষার পূর্ণাঙ্গ ফলাফল ও মডেল উত্তর"
                            }
                            Text(
                                text = subLine,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmAmberQuiz,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (onlineAiConfig.hasActiveApiKey) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = EmeraldGreenContainer.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = onlineAiConfig.activeProvider.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldGreenProgress,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // API Key Missing Banner (1-tap jump to Model Settings)
                    if (!onlineAiConfig.hasActiveApiKey) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WarmAmberContainer.copy(alpha = 0.70f),
                            border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.75f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
                                .testTag("online_exam_missing_api_key_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 11.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Key,
                                    contentDescription = null,
                                    tint = WarmAmberQuiz,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "প্রতিবার নতুন অনলাইন পরীক্ষা ও খাতা যাচাইয়ের জন্য 'মডেল' সেটিংসে Gemini, ChatGPT বা Claude-এর API Key সেভ করো।",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OffWhiteText,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    onClick = onOpenModelSettings,
                                    shape = RoundedCornerShape(9.dp),
                                    color = WarmAmberQuiz,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("online_exam_open_settings_btn")
                                ) {
                                    Text(
                                        text = "API Key দিন",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepNavyBackground,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Error Banner
                    if (!state.errorMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CoralRedContainer.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, CoralRedVvi.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
                                .testTag("online_exam_error_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = CoralRedVvi,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = state.errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OffWhiteText,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onDismissError,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss error",
                                        tint = OffWhiteText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Stage Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (state.stage) {
                    OnlineExamStudioStage.SUBJECT_SELECT -> {
                        OnlineExamSubjectSelectionView(
                            onlineAiConfig = onlineAiConfig,
                            onSelectSubject = onSelectSubject
                        )
                    }

                    OnlineExamStudioStage.CONFIG -> {
                        OnlineExamConfigView(
                            state = state,
                            hasApiKey = onlineAiConfig.hasActiveApiKey,
                            onSelectFullSyllabus = onSelectFullSyllabus,
                            onToggleChapter = onToggleChapter,
                            onSelectType = onSelectQuestionType,
                            onSelectCount = onSelectQuestionCount,
                            onStartFreshExam = onStartFreshExam,
                            onOpenModelSettings = onOpenModelSettings
                        )
                    }

                    OnlineExamStudioStage.GENERATING -> {
                        OnlineExamProgressView(
                            titleBn = "১০০% নতুন ও ইউনিক প্রশ্নপত্র তৈরি হচ্ছে...",
                            subtitleBn = state.generationStatusBn,
                            progress = if (state.generationProgressTotal > 0) {
                                state.generationProgressCurrent.toFloat() / state.generationProgressTotal.toFloat()
                            } else null,
                            detailBn = "অ্যান্টি-রিপিট ইঞ্জিন আগের সব প্রশ্ন বাদ দিয়ে নতুন অ্যাঙ্গেলে প্রশ্ন বানাচ্ছে (${state.generationProgressCurrent}/${state.generationProgressTotal})।",
                            onCancel = onBack
                        )
                    }

                    OnlineExamStudioStage.ACTIVE_EXAM -> {
                        OnlineExamActiveRunnerView(
                            state = state,
                            onSelectMcqOption = onSelectMcqOption,
                            onUpdateTypedAnswer = onUpdateTypedAnswer,
                            onAttachPhotoUri = onAttachPhotoUri,
                            onRemovePhoto = onRemovePhoto,
                            onPrevQuestion = onPrevQuestion,
                            onNextQuestion = onNextQuestion,
                            onJumpToQuestion = onJumpToQuestion,
                            onSubmitExam = onSubmitExam,
                            onPrepareSystemPicker = onPrepareSystemPicker,
                            onShowToast = onShowToast
                        )
                    }

                    OnlineExamStudioStage.EVALUATING -> {
                        OnlineExamProgressView(
                            titleBn = "AI পরীক্ষক খাতা মূল্যায়ন করছে...",
                            subtitleBn = state.evaluationProgressBn,
                            progress = null,
                            detailBn = "তোমার লিখিত উত্তর ও খাতার ছবি WBBSE বোর্ড রুব্রিকে চেক করে 'ফলাফল' ও 'ভুলের খাতায়' সেভ করা হচ্ছে।",
                            onCancel = onBack
                        )
                    }

                    OnlineExamStudioStage.RESULT -> {
                        OnlineExamResultScorecardView(
                            state = state,
                            onGenerateAnotherUniquePaper = onStartFreshExam,
                            onChangeSubject = onBack
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnlineExamSubjectSelectionView(
    onlineAiConfig: OnlineAiConfigState,
    onSelectSubject: (WbbseSubject) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("online_exam_subject_list")
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF1E293B),
                                    Color(0xFF1E3A8A),
                                    Color(0xFF0F766E)
                                )
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = WarmAmberQuiz,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "জিরো-চ্যাটিং ইউনিক পরীক্ষা স্টুডিও",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "কোনো প্রম্পট লিখতে হবে না! শুধু বিষয়, অধ্যায়, MCQ/SAQ/বড় প্রশ্ন ও সংখ্যা (১০–১২০) বেছে নাও — প্রতিবার ১০০% নতুন, রিপিট-মুক্ত বোর্ড প্রশ্নপত্র তৈরি হবে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE2E8F0)
                    )
                    if (onlineAiConfig.hasActiveApiKey) {
                        Text(
                            text = "সক্রিয় ইঞ্জিন: ${onlineAiConfig.activeProviderBadge} • WBBSE স্টাডি-অনলি মোড",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF86EFAC)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "ধাপ ১: মাধ্যমিকের বিষয় বাছাই করো (৭টি বিষয়)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = OffWhiteText
            )
        }

        items(WbbseSubject.entries.size, key = { WbbseSubject.entries[it].id }) { idx ->
            val subject = WbbseSubject.entries[idx]
            Surface(
                onClick = { onSelectSubject(subject) },
                shape = RoundedCornerShape(16.dp),
                color = DarkSlateCard,
                border = BorderStroke(1.2.dp, subject.accentColor.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("online_exam_subject_${subject.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                subject.accentColor.copy(alpha = 0.16f),
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelArtSubjectIcon(
                            subject = subject,
                            size = 30.dp
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = subject.bengaliName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = OffWhiteText
                        )
                        val typeSummary = WbbseMarkDistribution.getTypesForSubject(subject)
                            .joinToString(" • ") { "${it.labelBn.substringBefore(" /")} (${it.marksBadgeBn})" }
                        Text(
                            text = typeSummary,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlateText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = subject.accentColor.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "বাছাই →",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = OffWhiteText,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnlineExamConfigView(
    state: OnlineExamStudioUiState,
    hasApiKey: Boolean,
    onSelectFullSyllabus: () -> Unit,
    onToggleChapter: (String) -> Unit,
    onSelectType: (OnlineExamQuestionType) -> Unit,
    onSelectCount: (Int) -> Unit,
    onStartFreshExam: () -> Unit,
    onOpenModelSettings: () -> Unit
) {
    val subject = state.selectedSubject ?: return

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("online_exam_config_list")
    ) {
        // Selected Subject Header Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                border = BorderStroke(1.dp, subject.accentColor.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PixelArtSubjectIcon(subject = subject, size = 34.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${subject.bengaliName} (${subject.englishName})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = OffWhiteText
                        )
                        Text(
                            text = "অ্যান্টি-রিপিট ইঞ্জিন চালু • প্রতিবার ১০০% নতুন প্রশ্নপত্র",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldGreenProgress
                        )
                    }
                }
            }
        }

        // Step 2A: Subject-Wise Authentic WBBSE Question Type Selector
        item {
            val typeSpecs = WbbseMarkDistribution.getTypesForSubject(subject)
            val activeSpec = WbbseMarkDistribution.getSpec(subject, state.selectedType)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ধাপ ২: প্রশ্নের ধরন ও WBBSE পূর্ণমান বেছে নাও",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = OffWhiteText
                )
                val rows = if (typeSpecs.size == 4) typeSpecs.chunked(2) else listOf(typeSpecs)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { rowSpecs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowSpecs.forEach { spec ->
                                val selected = state.selectedType == spec.type
                                val accent = when (spec.type) {
                                    OnlineExamQuestionType.MCQ -> RoyalBlueStudy
                                    OnlineExamQuestionType.SAQ -> EmeraldGreenProgress
                                    OnlineExamQuestionType.ANALYTICAL -> OnlineCobalt
                                    OnlineExamQuestionType.LAQ -> WarmAmberQuiz
                                }
                                Surface(
                                    onClick = { onSelectType(spec.type) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) accent.copy(alpha = 0.22f) else DarkSlateCard,
                                    border = BorderStroke(
                                        width = if (selected) 1.8.dp else 1.dp,
                                        color = if (selected) accent else DarkSlateBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("online_exam_type_${spec.type.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = spec.labelBn,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) OffWhiteText else MutedSlateText,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = spec.marksBadgeBn,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) accent else MutedSlateText,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Text(
                    text = activeSpec.subtitleBn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlateText
                )
            }
        }

        // Step 2B: Chapter Picker (Full Syllabus or Multi-Select Chapters)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                border = BorderStroke(1.dp, DarkSlateBorder)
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
                            text = "অধ্যায় নির্বাচন (১ বা একাধিক)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OffWhiteText
                        )
                        Text(
                            text = if (state.isFullSyllabus) {
                                "সম্পূর্ণ সিলেবাস"
                            } else {
                                "${state.selectedChapters.size}টি বাছাই"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = WarmAmberQuiz
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = state.isFullSyllabus,
                            onClick = onSelectFullSyllabus,
                            label = {
                                Text(
                                    text = "সম্পূর্ণ সিলেবাস (সব অধ্যায়)",
                                    fontWeight = if (state.isFullSyllabus) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlueContainer,
                                selectedLabelColor = OffWhiteText
                            ),
                            modifier = Modifier.testTag("online_exam_full_syllabus_chip")
                        )

                        state.availableChapters.forEachIndexed { idx, chapter ->
                            val isSelected = !state.isFullSyllabus && chapter in state.selectedChapters
                            FilterChip(
                                selected = isSelected,
                                onClick = { onToggleChapter(chapter) },
                                label = {
                                    Text(
                                        text = chapter,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldGreenContainer,
                                    selectedLabelColor = EmeraldGreenProgress
                                ),
                                modifier = Modifier.testTag("online_exam_chapter_chip_$idx")
                            )
                        }
                    }
                }
            }
        }

        // Step 3: Question Count Selector (10..120)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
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
                        text = "ধাপ ৩: মোট প্রশ্ন সংখ্যা বাছাই করো (১০ – ১২০)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = OffWhiteText
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OnlineExamStudioUiState.ALLOWED_COUNTS.forEach { count ->
                            val selected = state.selectedCount == count
                            Surface(
                                onClick = { onSelectCount(count) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) WarmAmberQuiz else DarkSlateContainerLow,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (selected) WarmAmberQuiz else DarkSlateBorder
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("online_exam_count_$count")
                            ) {
                                Text(
                                    text = "$count টি",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) DeepNavyBackground else OffWhiteText,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    if (state.selectedCount >= 40) {
                        Text(
                            text = "⚡ স্মার্ট ব্যাচিং চালু: ${state.selectedCount}টি প্রশ্ন নিরাপদ ${state.selectedType.batchSize}টি করে ব্যাচে তৈরি হবে যাতে টাইমআউট না হয়।",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldGreenProgress
                        )
                    }
                }
            }
        }

        // Start Exam CTA Button
        item {
            if (hasApiKey) {
                Button(
                    onClick = onStartFreshExam,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreenProgress,
                        contentColor = Color(0xFF06281E)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("online_exam_start_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val activeSpec = WbbseMarkDistribution.getSpec(subject, state.selectedType)
                    Text(
                        text = "পরীক্ষা শুরু করুন (${state.selectedCount}টি ${activeSpec.labelBn} • ${activeSpec.marksBadgeBn})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Button(
                    onClick = onOpenModelSettings,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarmAmberQuiz,
                        contentColor = DeepNavyBackground
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("online_exam_setup_key_cta_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Key,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "মডেল সেটিংসে API Key সেটআপ করুন",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun OnlineExamProgressView(
    titleBn: String,
    subtitleBn: String,
    progress: Float?,
    detailBn: String,
    onCancel: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
            border = BorderStroke(1.2.dp, RoyalBlueStudy.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CircularProgressIndicator(
                    color = WarmAmberQuiz,
                    strokeWidth = 3.5.dp,
                    modifier = Modifier.size(46.dp)
                )
                Text(
                    text = titleBn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = OffWhiteText,
                    textAlign = TextAlign.Center
                )
                if (subtitleBn.isNotBlank()) {
                    Text(
                        text = subtitleBn,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldGreenProgress,
                        textAlign = TextAlign.Center
                    )
                }
                if (progress != null) {
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        color = EmeraldGreenProgress,
                        trackColor = DarkSlateContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )
                }
                Text(
                    text = detailBn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlateText,
                    textAlign = TextAlign.Center
                )
                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("online_exam_cancel_progress_btn")
                ) {
                    Text("বাতিল করো", color = OffWhiteText)
                }
            }
        }
    }
}
