package com.example.ui.master

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ALL_WBBSE_EXAM_CATEGORIES
import com.example.model.WbbseExamCategory
import com.example.model.WbbseMarkDistribution
import com.example.model.WbbseSubject
import com.example.ui.common.PixelArtSubjectIcon
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.WarmAmberQuiz
import kotlinx.coroutines.launch

@Composable
fun HundredSetScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    onPrepareSystemPicker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var selectedSubject by remember { mutableStateOf<WbbseSubject?>(null) }
    var selectedChapter by remember { mutableStateOf<HundredSetChapterData?>(null) }
    var selectedCategory by remember { mutableStateOf<WbbseExamCategory?>(null) }
    var activeTab by remember { mutableStateOf(0) } // 0: Suggestions, 1: QBank, 2: AI Chat
    var isBlueprintExpanded by remember { mutableStateOf(false) }

    // Extra AI-generated questions keyed by "${subject.id}_${chapterTitle}"
    val generatedQuestionsMap = remember { mutableStateMapOf<String, List<HundredQBankItem>>() }
    var isGeneratingQuestions by remember { mutableStateOf(false) }

    // 100/100 Answer Evaluator modal state
    var showEvaluatorDialog by remember { mutableStateOf(false) }
    var evaluatorInitialQuestion by remember { mutableStateOf("") }
    var evaluatorInitialMarks by remember { mutableStateOf(5) }

    BackHandler {
        when {
            showEvaluatorDialog -> showEvaluatorDialog = false
            selectedChapter != null -> selectedChapter = null
            selectedSubject != null -> selectedSubject = null
            selectedCategory != null -> selectedCategory = null
            else -> onBack()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top App Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (selectedChapter != null) selectedChapter = null
                            else if (selectedSubject != null) selectedSubject = null
                            else if (selectedCategory != null) selectedCategory = null
                            else onBack()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hundred_set_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "১০০-তে ১০০ সেট ✔ (100/100 Master Hub)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreenProgress
                        )
                        Text(
                            text = when {
                                selectedCategory != null -> "${selectedCategory?.titleBn} • ${selectedCategory?.marksSummaryBn}"
                                selectedChapter != null -> "${selectedSubject?.bengaliName} • ${selectedChapter?.chapterTitle}"
                                selectedSubject != null -> "${selectedSubject?.bengaliName} • সম্পূর্ণ WBBSE সিলেবাস (${HundredSetRepository.getChaptersForSubject(selectedSubject!!).size}টি অধ্যায়)"
                                else -> "মাধ্যমিক ২০২৬ শতভাগ নিশ্চিতকরণ সেট (৭টি বিষয় • ৮৩টি অধ্যায় • ১৬টি পরীক্ষার বিভাগ)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Content Flow
            when {
                selectedCategory != null -> {
                    HundredCategoryPracticeView(
                        category = selectedCategory!!,
                        onShowMessage = onShowMessage,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                selectedChapter != null -> {
                    val subj = selectedSubject ?: WbbseSubject.BENGALI
                    val chapter = selectedChapter!!
                    val mapKey = "${subj.id}_${chapter.chapterTitle}"
                    val combinedQuestions = remember(chapter, generatedQuestionsMap[mapKey]) {
                        chapter.questionBank + (generatedQuestionsMap[mapKey] ?: emptyList())
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Top Quick Evaluator Action Banner inside EVERY chapter
                        Surface(
                            color = EmeraldGreenProgress.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        evaluatorInitialQuestion = "${chapter.chapterTitle} — ১০০/১০০ অনুশীলন"
                                        evaluatorInitialMarks = WbbseMarkDistribution.defaultEvaluatorMark(subj)
                                        showEvaluatorDialog = true
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EditNote,
                                    contentDescription = null,
                                    tint = EmeraldGreenProgress,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "✍️ উত্তর লিখে বা ছবি তুলে ১০০/১০০ যাচাই করো",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldGreenProgress
                                    )
                                    Text(
                                        text = "হাতের লেখার ছবি বা টাইপ করা উত্তর বোর্ড রুব্রিকে যাচাই ও ভল্টে সেভ করো",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        ScrollableTabRow(
                            selectedTabIndex = activeTab,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            edgePadding = 16.dp,
                            indicator = { tabPositions ->
                                if (activeTab < tabPositions.size) {
                                    TabRowDefaults.SecondaryIndicator(
                                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                                        color = EmeraldGreenProgress
                                    )
                                }
                            }
                        ) {
                            Tab(
                                selected = activeTab == 0,
                                onClick = { activeTab = 0 },
                                text = { Text("🎯 ১০০/১০০ সাজেশন ও রুলস", fontWeight = FontWeight.Bold) }
                            )
                            Tab(
                                selected = activeTab == 1,
                                onClick = { activeTab = 1 },
                                text = { Text("📚 কোয়েশ্চেন ব্যাংক (${combinedQuestions.size})", fontWeight = FontWeight.Bold) }
                            )
                            Tab(
                                selected = activeTab == 2,
                                onClick = { activeTab = 2 },
                                text = { Text("🤖 চ্যাপ্টার AI চ্যাট", fontWeight = FontWeight.Bold) }
                            )
                        }

                        when (activeTab) {
                            0 -> {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("hundred_rules_list"),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    item {
                                        Surface(
                                            color = EmeraldGreenProgress.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.4f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(imageVector = Icons.Rounded.Verified, contentDescription = null, tint = EmeraldGreenProgress)
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${chapter.chapterTitle} • ${chapter.boardMarksTag}",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = EmeraldGreenProgress
                                                    )
                                                    Text(
                                                        text = "এই অধ্যায় থেকে মাধ্যমিক পরীক্ষায় ১০০-তে ১০০ পাওয়ার জন্য নিখুঁত শব্দসীমা, ডায়াগ্রাম ও মূল পয়েন্ট নিচে দেওয়া হলো।",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    items(chapter.rulesAndSuggestions) { rule ->
                                        Card(
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.5.dp, EmeraldGreenProgress.copy(alpha = 0.45f))
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Verified,
                                                        contentDescription = null,
                                                        tint = EmeraldGreenProgress,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                    Text(
                                                        text = rule.title,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }

                                                Surface(
                                                    color = EmeraldGreenProgress.copy(alpha = 0.12f),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Text(
                                                        text = rule.wordLimitAndPoints,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = EmeraldGreenProgress,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                    )
                                                }

                                                Surface(
                                                    color = WarmAmberQuiz.copy(alpha = 0.12f),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Text(
                                                        text = "💡 টিপস: ${rule.diagramOrUnderlineTip}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                                    )
                                                }

                                                Surface(
                                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(12.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Text(
                                                            text = "আদর্শ ১০০/১০০ কৌশল:",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                        Text(
                                                            text = rule.modelAnswer,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // One-Tap AI Question Generator Button for Chapter
                                    item {
                                        Button(
                                            onClick = {
                                                if (!isGeneratingQuestions) {
                                                    isGeneratingQuestions = true
                                                    scope.launch {
                                                        val (newItems, statusMsg) = HundredSetAiEngine.generateMoreQuestions(
                                                            subject = subj,
                                                            chapterTitle = chapter.chapterTitle
                                                        )
                                                        val current = generatedQuestionsMap[mapKey] ?: emptyList()
                                                        generatedQuestionsMap[mapKey] = current + newItems
                                                        isGeneratingQuestions = false
                                                        activeTab = 1
                                                        onShowMessage(statusMsg)
                                                    }
                                                }
                                            },
                                            enabled = !isGeneratingQuestions,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = OnlineCobalt,
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .testTag("ai_generate_chapter_questions_btn")
                                        ) {
                                            if (isGeneratingQuestions) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(18.dp),
                                                    color = Color.White,
                                                    strokeWidth = 2.dp
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("AI নতুন প্রশ্ন ও উত্তর তৈরি করছে...", fontWeight = FontWeight.Bold)
                                            } else {
                                                Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "✨ এই অধ্যায়ের আরও ১০০/১০০ প্রশ্ন তৈরি করো (AI)",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            1 -> {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("hundred_qbank_list"),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(combinedQuestions) { qb ->
                                        Card(
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                                                        color = OnlineCobalt.copy(alpha = 0.16f),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text(
                                                            text = "${qb.mark} নম্বর",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = OnlineCobalt,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = "মাধ্যমিক স্ট্যান্ডার্ড",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Text(
                                                    text = qb.question,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                                Text(
                                                    text = "উত্তর কৌশল: ${qb.answer}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                OutlinedButton(
                                                    onClick = {
                                                        evaluatorInitialQuestion = qb.question
                                                        evaluatorInitialMarks = qb.mark.coerceIn(1, 10)
                                                        showEvaluatorDialog = true
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .minimumInteractiveComponentSize()
                                                ) {
                                                    Text(
                                                        text = "✍️ এই প্রশ্নের উত্তর লিখে বা ছবি তুলে যাচাই করো",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = EmeraldGreenProgress
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    item {
                                        Button(
                                            onClick = {
                                                if (!isGeneratingQuestions) {
                                                    isGeneratingQuestions = true
                                                    scope.launch {
                                                        val (newItems, statusMsg) = HundredSetAiEngine.generateMoreQuestions(
                                                            subject = subj,
                                                            chapterTitle = chapter.chapterTitle
                                                        )
                                                        val current = generatedQuestionsMap[mapKey] ?: emptyList()
                                                        generatedQuestionsMap[mapKey] = current + newItems
                                                        isGeneratingQuestions = false
                                                        onShowMessage(statusMsg)
                                                    }
                                                }
                                            },
                                            enabled = !isGeneratingQuestions,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = OnlineCobalt,
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                        ) {
                                            Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("✨ আরও নতুন প্রশ্ন জেনারেট করো (AI)", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            2 -> {
                                HundredAiChatTab(
                                    subject = subj,
                                    chapterTitle = chapter.chapterTitle
                                )
                            }
                        }
                    }
                }
                selectedSubject != null -> {
                    val subj = selectedSubject!!
                    val chapters = remember(subj) { HundredSetRepository.getChaptersForSubject(subj) }
                    val blueprintText = remember(subj) { HundredSetRepository.getSubjectBlueprint(subj) }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("hundred_chapters_list"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Subject Blueprint Banner Card (Expandable)
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.2.dp, EmeraldGreenProgress.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { isBlueprintExpanded = !isBlueprintExpanded },
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Psychology,
                                                contentDescription = null,
                                                tint = EmeraldGreenProgress,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Text(
                                                text = "📊 বোর্ড মার্কস ডিস্ট্রিবিউশন ও কোন অধ্যায় কেন গুরুত্বপূর্ণ",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldGreenProgress
                                            )
                                        }
                                        Icon(
                                            imageVector = if (isBlueprintExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = null,
                                            tint = EmeraldGreenProgress
                                        )
                                    }

                                    AnimatedVisibility(visible = isBlueprintExpanded) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                            Text(
                                                text = blueprintText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${subj.bengaliName} • সমস্ত সরকারি অধ্যায়",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    color = EmeraldGreenProgress.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "${chapters.size}টি অধ্যায়",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldGreenProgress,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        items(chapters, key = { it.chapterTitle }) { ch ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(
                                    width = if (ch.isVviHighWeight) 1.5.dp else 1.dp,
                                    color = if (ch.isVviHighWeight) EmeraldGreenProgress.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        activeTab = 0
                                        selectedChapter = ch
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(EmeraldGreenProgress.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = EmeraldGreenProgress,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = ch.chapterTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (ch.isVviHighWeight) {
                                                Surface(
                                                    color = WarmAmberQuiz.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = "⭐ VVI",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = WarmAmberQuiz,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                color = OnlineCobalt.copy(alpha = 0.12f),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = ch.boardMarksTag,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = OnlineCobalt,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                text = "✍️ পরীক্ষক ও AI জেনারেটর",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldGreenProgress,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("hundred_subjects_grid"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Surface(
                                color = EmeraldGreenProgress.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "🎯 ১০০-তে ১০০ কনফার্মেশন মাস্টার হাব (৭টি বিষয় • ৮৩টি অধ্যায়)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldGreenProgress
                                    )
                                    Text(
                                        text = "যেকোনো বিষয় নির্বাচন করুন। প্রতিটি বিষয়ের সম্পূর্ণ WBBSE Class 10 অধ্যায়ের জন্য রয়েছে ১০০/১০০ Answer Evaluator, বোর্ড সাজেশন এবং এক-ট্যাপ AI প্রশ্ন জেনারেটর।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        items(WbbseSubject.entries, key = { it.id }) { subj ->
                            val chapters = remember(subj) { HundredSetRepository.getChaptersForSubject(subj) }
                            val chCount = chapters.size
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedSubject = subj }
                                    .testTag("hundred_subject_card_${subj.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    PixelArtSubjectIcon(
                                        subject = subj,
                                        size = 42.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = subj.bengaliName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${subj.englishName} • $chCount টি সম্পূর্ণ অধ্যায়",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = EmeraldGreenProgress.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            text = "$chCount টি অধ্যায়",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldGreenProgress,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "hundred_all_16_categories_header") {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                color = OnlineCobalt.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, OnlineCobalt.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "🎯 সম্পূর্ণ ১৬টি WBBSE পরীক্ষার বিভাগ (প্রশ্ন জেনারেটর ও প্র্যাকটিস)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnlineCobalt
                                    )
                                    Text(
                                        text = "সিরাজদ্দৌলা (৪), কোনি (৫), বঙ্গানুবাদ (৪), সংলাপ/প্রতিবেদন/প্রবন্ধ (৫/১০), English Seen/Unseen/Grammar/Vocab (৮)/Writing (১০) সহ সব ১৬টি বিভাগের প্র্যাকটিস।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        items(ALL_WBBSE_EXAM_CATEGORIES, key = { "hundred_cat_${it.id}" }) { cat ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, cat.accentColor.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedCategory = cat }
                                    .testTag("hundred_category_card_${cat.id}")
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
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(cat.accentColor.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = cat.icon,
                                            contentDescription = null,
                                            tint = cat.accentColor,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "${cat.orderNumber}. ${cat.titleBn}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = cat.marksSummaryBn,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = cat.accentColor
                                        )
                                        Text(
                                            text = cat.focusHintBn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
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

    if (showEvaluatorDialog && selectedChapter != null) {
        HundredSetAnswerEvaluatorDialog(
            subject = selectedSubject ?: WbbseSubject.BENGALI,
            chapterTitle = selectedChapter!!.chapterTitle,
            initialQuestion = evaluatorInitialQuestion,
            initialMarks = evaluatorInitialMarks,
            onPrepareSystemPicker = onPrepareSystemPicker,
            onShowMessage = onShowMessage,
            onDismiss = { showEvaluatorDialog = false }
        )
    }
}

@Composable
private fun HundredAiChatTab(
    subject: WbbseSubject,
    chapterTitle: String
) {
    val scope = rememberCoroutineScope()
    var userInput by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }
    var chatLog by remember(subject, chapterTitle) {
        mutableStateOf(
            listOf(
                "🤖 চ্যাপ্টার AI মেন্টর: আমি ${subject.bengaliName} এর '$chapterTitle' অধ্যায়ের জন্য প্রস্তুত। এই অধ্যায়ের কোনো কঠিন প্রশ্ন, ডায়াগ্রাম বা বোর্ড ফরম্যাট জানতে আমাকে প্রশ্ন করো।"
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(chatLog) { msg ->
                Surface(
                    color = if (msg.startsWith("🤖")) MaterialTheme.colorScheme.surfaceVariant else OnlineCobalt.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = userInput,
                onValueChange = { userInput = it },
                placeholder = { Text("এই অধ্যায় সম্পর্কে AI-কে কিছু জিজ্ঞাসা করো...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("hundred_ai_chat_input"),
                singleLine = true
            )
            IconButton(
                onClick = {
                    if (userInput.isNotBlank() && !isThinking) {
                        val q = userInput.trim()
                        userInput = ""
                        chatLog = chatLog + "👤 আপনি: $q"
                        isThinking = true
                        scope.launch {
                            val reply = HundredSetAiEngine.chatAboutChapter(
                                subject = subject,
                                chapterTitle = chapterTitle,
                                userQuestion = q
                            )
                            chatLog = chatLog + reply
                            isThinking = false
                        }
                    }
                },
                enabled = !isThinking,
                modifier = Modifier
                    .size(48.dp)
                    .background(OnlineCobalt, CircleShape)
                    .testTag("hundred_ai_chat_send_btn")
            ) {
                if (isThinking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
