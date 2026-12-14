package com.example.ui.deeplearning

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.MasterDataEntity
import com.example.data.master.DeepLearningCatalog
import com.example.data.master.DeepLearningRepository
import com.example.model.DeepChapterContent
import com.example.model.DeepChatMessage
import com.example.model.DeepChatQuickAction
import com.example.model.DeepLearningChapterItem
import com.example.model.WbbseSubject
import kotlinx.coroutines.launch

/**
 * Dedicated full-screen "📚 ডিপ লার্নিং (পুরো অধ্যায় পড়া ও AI শিক্ষক)" opened from the floating Raj hub.
 * Provides all 7 WBBSE subjects + explicit Bengali & English sub-sections, multi-page offline-cached
 * Deep Textbook Reader (Saved Study Vault), Bengali TTS Audio Narrator, and Context-Aware Chapter Chat.
 */
@Composable
fun DeepLearningScreen(
    masterNotes: List<MasterDataEntity>,
    universalApiEnabled: Boolean,
    universalApiKey: String,
    universalApiBaseUrl: String,
    universalApiModelName: String,
    onShowMessage: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val audioController = remember(context) { DeepLearningAudioController(context) }
    val audioState by audioController.state.collectAsStateWithLifecycle()

    DisposableEffect(audioController) {
        onDispose {
            audioController.shutdown()
        }
    }

    var selectedSubjectId by rememberSaveable { mutableStateOf(WbbseSubject.BENGALI.id) }
    val selectedSubject = remember(selectedSubjectId) {
        WbbseSubject.fromId(selectedSubjectId) ?: WbbseSubject.BENGALI
    }

    val subSections = remember(selectedSubject) {
        DeepLearningCatalog.getSubSections(selectedSubject)
    }
    var selectedSubSection by rememberSaveable(selectedSubjectId) {
        mutableStateOf(subSections.firstOrNull().orEmpty())
    }
    LaunchedEffect(selectedSubject) {
        val subs = DeepLearningCatalog.getSubSections(selectedSubject)
        if (selectedSubSection !in subs) {
            selectedSubSection = subs.firstOrNull().orEmpty()
        }
    }

    val chapters = remember(selectedSubject, selectedSubSection) {
        DeepLearningCatalog.getFilteredChapters(selectedSubject, selectedSubSection)
    }

    var cachedChapterIds by remember {
        mutableStateOf(DeepLearningRepository.listCachedChapterIds(context))
    }

    var activeChapter by remember { mutableStateOf<DeepLearningChapterItem?>(null) }
    var activeChapterContent by remember { mutableStateOf<DeepChapterContent?>(null) }
    var isLoadingChapter by remember { mutableStateOf(false) }

    var chatMessages by remember { mutableStateOf<List<DeepChatMessage>>(emptyList()) }
    var isChatLoading by remember { mutableStateOf(false) }

    fun openChapter(chapter: DeepLearningChapterItem, forceRegenerate: Boolean = false) {
        activeChapter = chapter
        if (!forceRegenerate) {
            activeChapterContent = null
        }
        isLoadingChapter = true
        chatMessages = listOf(
            DeepChatMessage(
                id = System.currentTimeMillis(),
                isUser = false,
                text = "নমস্কার! আমি তোমার ‘${chapter.titleBn}’ (${chapter.subject.bengaliName}) অধ্যায়ের AI শিক্ষক।\n\nযেকোনো লাইন, সূত্র, বা প্রশ্ন বুঝতে নিচের ৩টি দ্রুত বাটনে ট্যাপ করো অথবা প্রশ্ন লিখে পাঠাও।",
                sourceBadge = "👑 Raj Deep AI শিক্ষক"
            )
        )
        scope.launch {
            val loaded = DeepLearningRepository.loadOrGenerateChapter(
                context = context,
                chapter = chapter,
                masterNotes = masterNotes,
                universalApiEnabled = universalApiEnabled,
                universalApiKey = universalApiKey,
                universalApiBaseUrl = universalApiBaseUrl,
                universalApiModelName = universalApiModelName,
                forceRegenerateOnline = forceRegenerate
            )
            activeChapterContent = loaded
            cachedChapterIds = DeepLearningRepository.listCachedChapterIds(context)
            isLoadingChapter = false
            if (forceRegenerate) {
                onShowMessage("অধ্যায়টি আপডেট করে Saved Study Vault-এ সেভ করা হয়েছে ✔")
            }
        }
    }

    BackHandler {
        if (activeChapter != null) {
            audioController.stop()
            activeChapter = null
            activeChapterContent = null
        } else {
            audioController.stop()
            onClose()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A101F))
            .testTag("deep_learning_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        val openChap = activeChapter
        if (openChap != null) {
            DeepLearningChapterReaderView(
                chapter = openChap,
                content = activeChapterContent,
                isLoadingContent = isLoadingChapter,
                audioState = audioState,
                chatMessages = chatMessages,
                isChatLoading = isChatLoading,
                onBackToChapters = {
                    audioController.stop()
                    activeChapter = null
                    activeChapterContent = null
                },
                onRegenerateOnline = { openChapter(openChap, forceRegenerate = true) },
                onSpeakText = { srcId, titleBn, text ->
                    audioController.speakText(srcId, titleBn, text)
                },
                onToggleAudioPlayPause = audioController::togglePlayPause,
                onStopAudio = audioController::stop,
                onSetAudioSpeed = audioController::setSpeed,
                onSendChat = { quickAction, typedText ->
                    val userDisplay = when (quickAction) {
                        DeepChatQuickAction.SIMPLIFY_WRITING -> "✍️ আরও সহজ করে লিখে বোঝাও"
                        DeepChatQuickAction.AUDIO_EXPLAIN -> "🔊 অডিওতে পড়ে ও বুঝিয়ে শোনাও"
                        DeepChatQuickAction.DIAGRAM_VISUAL -> if (typedText.isBlank()) "🖼️ ছবি / ডায়াগ্রাম তৈরি করে বোঝাও" else "🖼️ ডায়াগ্রাম: $typedText"
                        null -> typedText
                    }
                    chatMessages = chatMessages + DeepChatMessage(
                        id = System.currentTimeMillis(),
                        isUser = true,
                        text = userDisplay
                    )
                    isChatLoading = true
                    scope.launch {
                        val (replyText, badge, diagram) = DeepLearningRepository.askChapterTutor(
                            chapter = openChap,
                            chapterContent = activeChapterContent,
                            quickAction = quickAction,
                            userMessage = typedText,
                            universalApiEnabled = universalApiEnabled,
                            universalApiKey = universalApiKey,
                            universalApiBaseUrl = universalApiBaseUrl,
                            universalApiModelName = universalApiModelName
                        )
                        val msgId = System.currentTimeMillis() + 1
                        chatMessages = chatMessages + DeepChatMessage(
                            id = msgId,
                            isUser = false,
                            text = replyText,
                            sourceBadge = badge,
                            diagramSpec = diagram
                        )
                        isChatLoading = false
                        if (quickAction == DeepChatQuickAction.AUDIO_EXPLAIN) {
                            audioController.speakText("chat_$msgId", openChap.chapterMatchKey, replyText)
                        }
                    }
                },
                modifier = Modifier.widthIn(max = 720.dp)
            )
            return@Box
        }

        // Catalog Browser: 7 WBBSE Subjects + All Bengali/English Sub-sections + All Chapters
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Top Banner Header
            Surface(
                color = Color(0xFF111A2E),
                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("deep_learning_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "ফিরে যান",
                                    tint = Color(0xFFFBBF24)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "📚 ডিপ লার্নিং (পুরো অধ্যায় পড়া ও AI শিক্ষক)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "৭টি WBBSE বিষয় • গভীর পাঠ্যবই ব্যাখ্যা, সূত্র, বোর্ড উত্তর, অডিও ও ডায়াগ্রাম",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFDE68A),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("deep_learning_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "বন্ধ করুন",
                                tint = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }

                    // Offline Saved Study Vault Status Banner
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF064E3B).copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkAdded,
                                contentDescription = null,
                                tint = Color(0xFF6EE7B7),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "💾 Saved Study Vault: ${cachedChapterIds.size}টি অধ্যায় অফলাইনে সেভ আছে — একবার পড়লেই যেকোনো সময় ইন্টারনেট ছাড়াই পড়া যাবে।",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFA7F3D0)
                            )
                        }
                    }

                    // All 7 WBBSE Subjects Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WbbseSubject.entries.forEach { subj ->
                            val selected = subj == selectedSubject
                            FilterChip(
                                selected = selected,
                                onClick = { selectedSubjectId = subj.id },
                                label = {
                                    Text(
                                        text = subj.bengaliName,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFF59E0B),
                                    selectedLabelColor = Color(0xFF0F172A),
                                    containerColor = Color(0xFF1E293B),
                                    labelColor = Color.White
                                ),
                                modifier = Modifier.testTag("deep_subject_pill_${subj.id}")
                            )
                        }
                    }

                    // Explicit Sub-sections for Bengali & English
                    if (subSections.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            subSections.forEach { subSec ->
                                val selected = subSec == selectedSubSection
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedSubSection = subSec },
                                    label = { Text(subSec, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF4F46E5),
                                        selectedLabelColor = Color.White,
                                        containerColor = Color(0xFF0F172A),
                                        labelColor = Color(0xFFCBD5E1)
                                    ),
                                    modifier = Modifier.testTag("deep_subsection_pill_${subSec.hashCode()}")
                                )
                            }
                        }
                    }
                }
            }

            // Chapter Cards List
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(chapters, key = { it.id }) { chapter ->
                    val isCached = chapter.id in cachedChapterIds
                    Card(
                        onClick = { openChapter(chapter) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131D35)),
                        border = BorderStroke(
                            1.dp,
                            if (isCached) Color(0xFF10B981).copy(alpha = 0.55f) else Color(0xFF334155)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deep_chapter_card_${chapter.id}")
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
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
                                        ),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFF1E3A8A)
                                    ) {
                                        Text(
                                            text = chapter.sectionLabelBn,
                                            color = Color(0xFF93C5FD),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFFF59E0B).copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = chapter.authenticMarksHintBn,
                                            color = Color(0xFFFDE68A),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (isCached) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFF065F46)
                                        ) {
                                            Text(
                                                text = "💾 সেভ ✔",
                                                color = Color(0xFF6EE7B7),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = chapter.titleBn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = chapter.subtitleBn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF94A3B8),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "পড়ুন",
                                tint = Color(0xFFFBBF24)
                            )
                        }
                    }
                }
            }
        }
    }
}
