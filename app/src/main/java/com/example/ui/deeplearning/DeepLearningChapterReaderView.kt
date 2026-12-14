package com.example.ui.deeplearning

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DeepChapterContent
import com.example.model.DeepChatMessage
import com.example.model.DeepChatQuickAction
import com.example.model.DeepLearningAudioState
import com.example.model.DeepLearningChapterItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeepLearningChapterReaderView(
    chapter: DeepLearningChapterItem,
    content: DeepChapterContent?,
    isLoadingContent: Boolean,
    audioState: DeepLearningAudioState,
    chatMessages: List<DeepChatMessage>,
    isChatLoading: Boolean,
    onBackToChapters: () -> Unit,
    onRegenerateOnline: () -> Unit,
    onSpeakText: (sourceId: String, titleBn: String, text: String) -> Unit,
    onToggleAudioPlayPause: () -> Unit,
    onStopAudio: () -> Unit,
    onSetAudioSpeed: (Float) -> Unit,
    onSendChat: (DeepChatQuickAction?, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTabIndex by rememberSaveable(chapter.id) { mutableIntStateOf(0) }
    var currentPageIndex by rememberSaveable(chapter.id) { mutableIntStateOf(0) }
    var chatInput by rememberSaveable(chapter.id) { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A101F))
    ) {
        // Chapter Reader Header
        Surface(
            color = Color(0xFF111A2E),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBackToChapters,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("deep_chapter_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "অধ্যায় তালিকায় ফিরুন",
                            tint = Color(0xFFFBBF24)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = chapter.titleBn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${chapter.subject.bengaliName} • ${chapter.sectionLabelBn} • ${chapter.authenticMarksHintBn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF93C5FD),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onRegenerateOnline,
                        enabled = !isLoadingContent,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("deep_chapter_refresh_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "নতুন করে সাজাও",
                            tint = Color(0xFF38BDF8)
                        )
                    }
                }

                // Source & Vault Badge + Listen to Full Chapter button
                if (content != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF10B981).copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = if (content.isFromVaultCache) "💾 Saved Study Vault (অফলাইন ✔)" else content.sourceBadge,
                                color = Color(0xFF6EE7B7),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        TextButton(
                            onClick = {
                                val fullScript = buildString {
                                    appendLine(content.chapterTitleBn)
                                    appendLine(content.overviewSummaryBn)
                                    content.explanationPages.forEach { p ->
                                        appendLine(p.headingBn)
                                        appendLine(p.bodyParagraphs.joinToString(" "))
                                    }
                                }
                                onSpeakText("chapter_${chapter.id}", chapter.titleBn, fullScript)
                            },
                            modifier = Modifier.testTag("deep_listen_full_chapter_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = "পুরো অধ্যায় অডিওতে শোনো",
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = " অডিওতে পড়ো",
                                color = Color(0xFFFDE68A),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Audio Controller Bar (shown whenever playing or paused)
                if (audioState.isPlaying || audioState.isPaused) {
                    DeepAudioPlayerBar(
                        audioState = audioState,
                        onTogglePlayPause = onToggleAudioPlayPause,
                        onStop = onStopAudio,
                        onSetSpeed = onSetAudioSpeed
                    )
                }

                // 4 Rich Section Tabs
                val tabLabels = listOf(
                    "📖 গভীর ব্যাখ্যা",
                    "📌 সূত্র ও নিয়ম",
                    "📝 বোর্ড উত্তর",
                    "💬 AI শিক্ষক চ্যাট"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabLabels.forEachIndexed { idx, label ->
                        val selected = activeTabIndex == idx
                        FilterChip(
                            selected = selected,
                            onClick = { activeTabIndex = idx },
                            label = {
                                Text(
                                    text = label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF4F46E5),
                                selectedLabelColor = Color.White,
                                containerColor = Color(0xFF1E293B),
                                labelColor = Color(0xFFCBD5E1)
                            ),
                            modifier = Modifier.testTag("deep_reader_tab_$idx")
                        )
                    }
                }
            }
        }

        if (isLoadingContent && content == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    CircularProgressIndicator(color = Color(0xFFFBBF24))
                    Text(
                        text = "‘${chapter.titleBn}’-এর গভীর পাঠ্যবই ব্যাখ্যা, সূত্র ও বোর্ড উত্তর তৈরি হচ্ছে ও Study Vault-এ সেভ হচ্ছে…",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            return@Column
        }

        val loaded = content ?: return@Column

        when (activeTabIndex) {
            // Tab 0: Multi-Page Textbook-Depth Explanation
            0 -> {
                val pages = loaded.explanationPages
                val safePageIdx = currentPageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
                val page = pages.getOrNull(safePageIdx)

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        // Page Selector Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pages.forEachIndexed { idx, p ->
                                val selected = idx == safePageIdx
                                FilterChip(
                                    selected = selected,
                                    onClick = { currentPageIndex = idx },
                                    label = { Text("পৃষ্ঠা ${p.pageNumber}", fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFF59E0B),
                                        selectedLabelColor = Color(0xFF0F172A),
                                        containerColor = Color(0xFF1E293B),
                                        labelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("deep_page_pill_$idx")
                                )
                            }
                        }
                    }

                    if (page != null) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF131D35)),
                                border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = page.headingBn,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFFDE68A),
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = {
                                                onSpeakText(
                                                    "page_${chapter.id}_${page.pageNumber}",
                                                    page.headingBn,
                                                    "${page.headingBn}. ${page.bodyParagraphs.joinToString(" ")}. ${page.realLifeExampleBn}"
                                                )
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.VolumeUp,
                                                contentDescription = "এই পৃষ্ঠা শোনো",
                                                tint = Color(0xFF38BDF8)
                                            )
                                        }
                                    }

                                    page.bodyParagraphs.forEach { para ->
                                        Text(
                                            text = para,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = Color(0xFFE2E8F0),
                                            lineHeight = 24.sp
                                        )
                                    }

                                    if (page.realLifeExampleBn.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color(0xFF1E293B),
                                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.45f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "💡 সহজ উদাহরণ ও টিপস: ${page.realLifeExampleBn}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color(0xFFA7F3D0),
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }

                                    if (page.underlineKeywordsBn.isNotEmpty()) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            page.underlineKeywordsBn.forEach { kw ->
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Color(0xFF4F46E5).copy(alpha = 0.25f)
                                                ) {
                                                    Text(
                                                        text = "# $kw",
                                                        color = Color(0xFFC7D2FE),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        OutlinedButton(
                                            onClick = { currentPageIndex = (safePageIdx - 1).coerceAtLeast(0) },
                                            enabled = safePageIdx > 0,
                                            modifier = Modifier.testTag("deep_prev_page_btn")
                                        ) {
                                            Text("◀ আগের পৃষ্ঠা")
                                        }
                                        OutlinedButton(
                                            onClick = { currentPageIndex = (safePageIdx + 1).coerceAtMost(pages.lastIndex) },
                                            enabled = safePageIdx < pages.lastIndex,
                                            modifier = Modifier.testTag("deep_next_page_btn")
                                        ) {
                                            Text("পরের পৃষ্ঠা ▶")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        DeepLearningDiagramCanvas(spec = loaded.defaultDiagram)
                    }

                    item {
                        Button(
                            onClick = { activeTabIndex = 3 },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("deep_jump_to_chat_btn")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                            Text("  💬 এই অধ্যায় নিয়ে AI শিক্ষক চ্যাট, অডিও ও ডায়াগ্রাম খুলুন", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Tab 1: Formulas, Definitions, Dates & Grammar Rules
            1 -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(loaded.keyRulesAndFormulas) { rule ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF131D35)),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFF59E0B).copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = rule.badgeBn,
                                            color = Color(0xFFFDE68A),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            onSpeakText(
                                                "rule_${rule.titleBn.hashCode()}",
                                                rule.titleBn,
                                                "${rule.titleBn}. ${rule.formulaOrRuleText}. ${rule.exampleOrUseBn}"
                                            )
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VolumeUp,
                                            contentDescription = "নিয়মটি শোনো",
                                            tint = Color(0xFFFBBF24)
                                        )
                                    }
                                }
                                Text(
                                    text = rule.titleBn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = rule.formulaOrRuleText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF93C5FD),
                                    lineHeight = 22.sp
                                )
                                if (rule.exampleOrUseBn.isNotBlank()) {
                                    Text(
                                        text = "উদাহরণ / প্রয়োগ: ${rule.exampleOrUseBn}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFA7F3D0)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Tab 2: Subject-Authentic WBBSE Board Q&A
            2 -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(loaded.boardModelAnswers) { qa ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF131D35)),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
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
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFF4F46E5)
                                    ) {
                                        Text(
                                            text = "বোর্ড মান: ${qa.marksLabelBn}",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            onSpeakText(
                                                "qa_${qa.questionBn.hashCode()}",
                                                qa.marksLabelBn,
                                                "প্রশ্ন: ${qa.questionBn}. উত্তর: ${qa.modelAnswerBn}"
                                            )
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VolumeUp,
                                            contentDescription = "উত্তর শোনো",
                                            tint = Color(0xFF34D399)
                                        )
                                    }
                                }
                                Text(
                                    text = "প্রশ্ন: ${qa.questionBn}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFDE68A)
                                )
                                Text(
                                    text = qa.modelAnswerBn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE2E8F0),
                                    lineHeight = 22.sp
                                )
                                if (qa.boardScoringTipBn.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF0F172A)
                                    ) {
                                        Text(
                                            text = "✒️ পরীক্ষক টিপস: ${qa.boardScoringTipBn}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF6EE7B7),
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tab 3: Context-Aware Chapter Chat Box + 3 Quick Action Chips + Audio + Diagrams
            else -> {
                val chatListState = rememberLazyListState()
                LaunchedEffect(chatMessages.size) {
                    if (chatMessages.isNotEmpty()) {
                        chatListState.animateScrollToItem(chatMessages.lastIndex)
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    LazyColumn(
                        state = chatListState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(chatMessages, key = { it.id }) { msg ->
                            val alignEnd = msg.isUser
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (msg.isUser) Color(0xFF312E81) else Color(0xFF131D35),
                                    border = BorderStroke(
                                        1.dp,
                                        if (msg.isUser) Color(0xFF6366F1) else Color.White.copy(alpha = 0.12f)
                                    ),
                                    modifier = Modifier.widthIn(max = 330.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (!msg.isUser && msg.sourceBadge.isNotBlank()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = msg.sourceBadge,
                                                    color = Color(0xFF38BDF8),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                IconButton(
                                                    onClick = {
                                                        onSpeakText(
                                                            "chat_${msg.id}",
                                                            chapter.chapterMatchKey,
                                                            msg.text
                                                        )
                                                    },
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.VolumeUp,
                                                        contentDescription = "উত্তরটি শোনো",
                                                        tint = Color(0xFFFBBF24),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White,
                                            lineHeight = 21.sp
                                        )
                                        msg.diagramSpec?.let { spec ->
                                            DeepLearningDiagramCanvas(spec = spec)
                                        }
                                    }
                                }
                            }
                        }

                        if (isChatLoading) {
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = Color(0xFFFBBF24)
                                    )
                                    Text(
                                        text = "AI শিক্ষক উত্তর ও ডায়াগ্রাম তৈরি করছেন…",
                                        color = Color(0xFFFDE68A),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }

                    // 3 Quick Action Chips + Chat Input Bar
                    Surface(
                        color = Color(0xFF111A2E),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DeepChatQuickAction.entries.forEach { action ->
                                    Surface(
                                        onClick = {
                                            if (!isChatLoading) {
                                                onSendChat(action, chatInput)
                                            }
                                        },
                                        shape = RoundedCornerShape(20.dp),
                                        color = when (action) {
                                            DeepChatQuickAction.SIMPLIFY_WRITING -> Color(0xFF1E3A8A)
                                            DeepChatQuickAction.AUDIO_EXPLAIN -> Color(0xFF065F46)
                                            DeepChatQuickAction.DIAGRAM_VISUAL -> Color(0xFF6D28D9)
                                        },
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("deep_quick_action_${action.name.lowercase()}")
                                    ) {
                                        Text(
                                            text = action.labelBn,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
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
                                    value = chatInput,
                                    onValueChange = { chatInput = it },
                                    placeholder = {
                                        Text(
                                            text = "‘${chapter.chapterMatchKey}’ নিয়ে প্রশ্ন লেখো…",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = Color(0xFF94A3B8),
                                            fontSize = 13.sp
                                        )
                                    },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFF6366F1),
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("deep_chat_input")
                                )
                                IconButton(
                                    onClick = {
                                        val msg = chatInput.trim()
                                        if (msg.isNotEmpty() && !isChatLoading) {
                                            chatInput = ""
                                            onSendChat(null, msg)
                                        }
                                    },
                                    enabled = chatInput.isNotBlank() && !isChatLoading,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(Color(0xFF4F46E5), CircleShape)
                                        .testTag("deep_chat_send_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = "পাঠাও",
                                        tint = Color.White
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

@Composable
private fun DeepAudioPlayerBar(
    audioState: DeepLearningAudioState,
    onTogglePlayPause: () -> Unit,
    onStop: () -> Unit,
    onSetSpeed: (Float) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF064E3B),
        border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("deep_audio_player_bar")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = Color(0xFF6EE7B7),
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = audioState.activeTitleBn.ifBlank { "অডিও ব্যাখ্যা চলছে" },
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val progress = if (audioState.totalChunks > 0) {
                        "অংশ ${audioState.currentChunkIndex + 1}/${audioState.totalChunks} • ${audioState.voiceStatusBn}"
                    } else {
                        audioState.voiceStatusBn
                    }
                    Text(
                        text = progress,
                        color = Color(0xFFA7F3D0),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (audioState.isPlaying) "বিরতি" else "চালু করুন",
                        tint = Color.White
                    )
                }
                IconButton(
                    onClick = onStop,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = "বন্ধ করুন",
                        tint = Color(0xFFFCA5A5)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("গতি:", color = Color(0xFFA7F3D0), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { spd ->
                    val selected = kotlin.math.abs(audioState.speed - spd) < 0.05f
                    Surface(
                        onClick = { onSetSpeed(spd) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) Color(0xFF10B981) else Color.White.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "${spd}x",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
