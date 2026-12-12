package com.example.ui.subjects

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MasterDataEntity
import com.example.data.local.TopicImportance
import com.example.model.ALL_WBBSE_EXAM_CATEGORIES
import com.example.model.LanguageLabMode
import com.example.model.MapBoardDomain
import com.example.model.MathSolverModule
import com.example.model.WbbseExamCategory
import com.example.model.WbbseSubject
import com.example.model.WritingLanguage
import com.example.ui.common.PixelArtSubjectIcon
import com.example.ui.common.PixelArtToolIcon
import com.example.ui.common.PixelToolIcon
import com.example.ui.theme.CoralRedVvi
import com.example.ui.theme.DarkSlateElevated
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.OffWhiteText
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.SageOffline
import com.example.ui.theme.TerracottaAccent
import com.example.ui.theme.WarmAmberQuiz
import com.example.ui.theme.highContrastAccent
import com.example.ui.theme.isDarkSurfaceTheme
import com.example.ui.theme.splitFormulaLines

@Composable
fun SubjectsScreen(
    masterNotes: List<MasterDataEntity>,
    selectedSubject: WbbseSubject?,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSelectSubject: (WbbseSubject?) -> Unit,
    onAskTutorFromNote: (MasterDataEntity) -> Unit,
    onOpenSmartLearningForSubject: (WbbseSubject?) -> Unit,
    onOpenSmartLearningForNote: (MasterDataEntity) -> Unit,
    onOpenMapBoard: (MapBoardDomain) -> Unit,
    onOpenRapidFire: (WbbseSubject) -> Unit,
    onOpenAudioRevisionForSubject: (WbbseSubject) -> Unit,
    onOpenAudioRevisionForChapter: (WbbseSubject, String) -> Unit,
    onOpenDiagramLab: (WbbseSubject) -> Unit,
    onOpenWritingStudio: (WritingLanguage) -> Unit,
    onOpenLanguageLab: (LanguageLabMode) -> Unit,
    onOpenMathSolver: (MathSolverModule) -> Unit,
    onOpenAiViva: (WbbseSubject) -> Unit,
    onOpenConfusionCleaner: (WbbseSubject) -> Unit,
    onOpenPocketBook: (WbbseSubject) -> Unit,
    onOpenFeynmanForNote: (MasterDataEntity) -> Unit = {},
    onOpenBoardExaminerForSubject: (WbbseSubject) -> Unit = {},
    onExportPdf: (String, String, String, String) -> Unit,
    onToggleBookmark: (MasterDataEntity) -> Unit,
    onAddCustomNote: (WbbseSubject, String, String, String, String) -> Unit,
    onDeleteCustomNote: (Long) -> Unit,
    onOpenOnlineExamCategory: (WbbseExamCategory) -> Unit = {},
    onOpenBrahmastramCategory: (WbbseExamCategory) -> Unit = {},
    onOpenTopperCategory: (WbbseExamCategory, Boolean) -> Unit = { _, _ -> },
    onOpenRapidFireCategory: (WbbseExamCategory) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showAddNoteDialog by remember { mutableStateOf(false) }

    if (selectedSubject != null) {
        BackHandler { onSelectSubject(null) }

        val allSubjectNotes = remember(masterNotes, selectedSubject) {
            masterNotes.filter { it.subjectId == selectedSubject.id }
        }

        SubjectDetailView(
            subject = selectedSubject,
            allSubjectNotes = allSubjectNotes,
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            onBack = { onSelectSubject(null) },
            onAskTutorFromNote = onAskTutorFromNote,
            onOpenSmartLearningForSubject = { onOpenSmartLearningForSubject(selectedSubject) },
            onOpenSmartLearningForNote = onOpenSmartLearningForNote,
            onOpenMapBoard = onOpenMapBoard,
            onOpenRapidFire = { onOpenRapidFire(selectedSubject) },
            onOpenAudioRevisionForSubject = { onOpenAudioRevisionForSubject(selectedSubject) },
            onOpenAudioRevisionForChapter = { chapter -> onOpenAudioRevisionForChapter(selectedSubject, chapter) },
            onOpenDiagramLab = { onOpenDiagramLab(selectedSubject) },
            onOpenWritingStudio = onOpenWritingStudio,
            onOpenLanguageLab = onOpenLanguageLab,
            onOpenMathSolver = onOpenMathSolver,
            onOpenAiViva = { onOpenAiViva(selectedSubject) },
            onOpenConfusionCleaner = { onOpenConfusionCleaner(selectedSubject) },
            onOpenPocketBook = { onOpenPocketBook(selectedSubject) },
            onOpenFeynmanForNote = onOpenFeynmanForNote,
            onOpenBoardExaminer = { onOpenBoardExaminerForSubject(selectedSubject) },
            onExportPdf = onExportPdf,
            onToggleBookmark = onToggleBookmark,
            onDeleteCustomNote = onDeleteCustomNote,
            modifier = modifier
        )

        if (showAddNoteDialog) {
            AddStudyNoteDialog(
                subject = selectedSubject,
                onDismiss = { showAddNoteDialog = false },
                onConfirm = { chapter, title, content, formula ->
                    onAddCustomNote(selectedSubject, chapter, title, content, formula)
                    showAddNoteDialog = false
                }
            )
        }
    } else {
        SubjectsOverviewList(
            masterNotes = masterNotes,
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            onOpenSubject = onSelectSubject,
            onAskTutorFromNote = onAskTutorFromNote,
            onOpenSmartLearningForSubject = onOpenSmartLearningForSubject,
            onOpenSmartLearningForNote = onOpenSmartLearningForNote,
            onOpenFeynmanForNote = onOpenFeynmanForNote,
            onExportPdf = onExportPdf,
            onToggleBookmark = onToggleBookmark,
            onOpenOnlineExamCategory = onOpenOnlineExamCategory,
            onOpenBrahmastramCategory = onOpenBrahmastramCategory,
            onOpenTopperCategory = onOpenTopperCategory,
            onOpenRapidFireCategory = onOpenRapidFireCategory,
            modifier = modifier
        )
    }
}

@Composable
private fun SubjectsOverviewList(
    masterNotes: List<MasterDataEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpenSubject: (WbbseSubject) -> Unit,
    onAskTutorFromNote: (MasterDataEntity) -> Unit,
    onOpenSmartLearningForSubject: (WbbseSubject?) -> Unit,
    onOpenSmartLearningForNote: (MasterDataEntity) -> Unit,
    onOpenFeynmanForNote: (MasterDataEntity) -> Unit = {},
    onExportPdf: (String, String, String, String) -> Unit,
    onToggleBookmark: (MasterDataEntity) -> Unit,
    onOpenOnlineExamCategory: (WbbseExamCategory) -> Unit = {},
    onOpenBrahmastramCategory: (WbbseExamCategory) -> Unit = {},
    onOpenTopperCategory: (WbbseExamCategory, Boolean) -> Unit = { _, _ -> },
    onOpenRapidFireCategory: (WbbseExamCategory) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeCategoryForDialog by remember { mutableStateOf<WbbseExamCategory?>(null) }
    val totalDistinctChapters = remember(masterNotes) {
        masterNotes.map { "${it.subjectId}|${it.chapterName}" }.distinct().size
    }

    val searchResults = remember(masterNotes, searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else {
            val q = searchQuery.trim().lowercase()
            masterNotes.filter {
                it.topicTitle.lowercase().contains(q) ||
                    it.chapterName.lowercase().contains(q) ||
                    it.keywords.lowercase().contains(q) ||
                    it.content.lowercase().contains(q)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("subjects_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.subjects_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "সম্পূর্ণ WBBSE ক্লাস ১০ সিলেবাস • ${totalDistinctChapters}টি অধ্যায় • ${masterNotes.size}টি অফলাইন টপিক",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Flagship Smart Learning Launcher Banner on Subjects Overview
            item(key = "subjects_smart_learning_banner") {
                Card(
                    onClick = { onOpenSmartLearningForSubject(null) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.2.dp, OnlineCobalt.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subjects_smart_learning_banner")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        OnlineCobalt.copy(alpha = 0.16f),
                                        SageOffline.copy(alpha = 0.14f)
                                    )
                                )
                            )
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = DarkSlateElevated,
                                border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    PixelArtToolIcon(
                                        tool = PixelToolIcon.SMART_LEARNING,
                                        contentDescription = "Smart Learning",
                                        size = 30.dp
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "স্মার্ট রিডিং ও লার্নিং (৭৭ অধ্যায়)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "রিডিং ও অডিও • ২ডি ডায়াগ্রাম • সহজ পয়েন্ট ও AI ডিপ-ডাইভ • ফেইনম্যান চেক ও কুইক টেস্ট",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(stringResource(R.string.subjects_search_hint)) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subjects_search_field")
                )
            }

            if (searchQuery.isNotBlank()) {
                item {
                    Text(
                        text = "অনুসন্ধানের ফলাফল (${searchResults.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(searchResults, key = { it.id }) { note ->
                    val subj = WbbseSubject.fromId(note.subjectId) ?: WbbseSubject.BENGALI
                    MasterNoteCard(
                        note = note,
                        accentColor = subj.accentColor,
                        subjectBadge = subj.bengaliName,
                        onAskTutor = { onAskTutorFromNote(note) },
                        onOpenSmartLearning = { onOpenSmartLearningForNote(note) },
                        onOpenFeynman = { onOpenFeynmanForNote(note) },
                        onExportPdf = {
                            onExportPdf(
                                "${subj.bengaliName}_${note.topicTitle}",
                                note.topicTitle,
                                "${subj.bengaliName} • ${note.chapterName}",
                                buildString {
                                    appendLine(note.content)
                                    if (note.keyFormulaOrFact.isNotBlank()) {
                                        appendLine()
                                        appendLine("মূল সূত্র / তথ্য:")
                                        appendLine(note.keyFormulaOrFact)
                                    }
                                    if (note.examTip.isNotBlank()) {
                                        appendLine()
                                        appendLine("পরীক্ষার টিপ:")
                                        appendLine(note.examTip)
                                    }
                                }
                            )
                        },
                        onToggleBookmark = { onToggleBookmark(note) },
                        onDeleteCustom = null
                    )
                }
            } else {
                items(WbbseSubject.entries, key = { it.id }) { subject ->
                    val subjectNotes = remember(masterNotes, subject.id) {
                        masterNotes.filter { it.subjectId == subject.id }
                    }
                    val distinctChapterCount = remember(subjectNotes) {
                        subjectNotes.map { it.chapterName }.distinct().size
                    }
                    val vviCount = remember(subjectNotes) {
                        subjectNotes.count { it.importanceLevel == TopicImportance.VVI }
                    }
                    val bookmarkedCount = remember(subjectNotes) {
                        subjectNotes.count { it.isBookmarked }
                    }
                    SubjectOverviewCard(
                        subject = subject,
                        chapterCount = distinctChapterCount,
                        topicCount = subjectNotes.size,
                        vviCount = vviCount,
                        bookmarkedCount = bookmarkedCount,
                        onClick = { onOpenSubject(subject) },
                        onSmartLearningClick = { onOpenSmartLearningForSubject(subject) }
                    )
                }

                item(key = "subjects_all_16_categories_header") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = OnlineCobalt.copy(alpha = 0.12f)),
                        border = BorderStroke(1.dp, OnlineCobalt.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "📚 সম্পূর্ণ ১৬টি WBBSE পরীক্ষার বিভাগ (All 16 Exam Sections)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnlineCobalt
                            )
                            Text(
                                text = "যেকোনো বিভাগ বেছে সরাসরি অনলাইন MCQ/SAQ/LAQ, ব্রহ্মাস্ত্র, টপার চ্যালেঞ্জ, ১৫-মিনিট ক্যাপসুল বা র্যাপিড ফায়ার শুরু করো।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(ALL_WBBSE_EXAM_CATEGORIES, key = { "subj_cat_${it.id}" }) { category ->
                    Card(
                        onClick = { activeCategoryForDialog = category },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, category.accentColor.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("subjects_category_${category.id}")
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
                                    .background(category.accentColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = null,
                                    tint = category.accentColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "${category.orderNumber}. ${category.titleBn}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = category.marksSummaryBn,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = category.accentColor
                                )
                                Text(
                                    text = category.focusHintBn,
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

        activeCategoryForDialog?.let { cat ->
            AlertDialog(
                onDismissRequest = { activeCategoryForDialog = null },
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${cat.orderNumber}. ${cat.titleBn}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = cat.marksSummaryBn,
                            style = MaterialTheme.typography.labelMedium,
                            color = cat.accentColor
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = cat.blueprintSummaryBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                activeCategoryForDialog = null
                                onOpenOnlineExamCategory(cat)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("subj_cat_launch_online_${cat.id}")
                        ) {
                            Text("অনলাইন MCQ, SAQ ও বড় প্রশ্ন")
                        }
                        FilledTonalButton(
                            onClick = {
                                activeCategoryForDialog = null
                                onOpenBrahmastramCategory(cat)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("subj_cat_launch_brahma_${cat.id}")
                        ) {
                            Text("ব্রহ্মাস্ত্র (সাজেশন ও লাল-কালি)")
                        }
                        FilledTonalButton(
                            onClick = {
                                activeCategoryForDialog = null
                                onOpenTopperCategory(cat, false)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("subj_cat_launch_topper_${cat.id}")
                        ) {
                            Text("টপার সেট ১ / ঘোরানো প্রশ্ন চ্যালেঞ্জ")
                        }
                        OutlinedButton(
                            onClick = {
                                activeCategoryForDialog = null
                                onOpenTopperCategory(cat, true)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("subj_cat_launch_capsule_${cat.id}")
                        ) {
                            Text("১৫-মিনিট টপার ক্যাপসুল")
                        }
                        OutlinedButton(
                            onClick = {
                                activeCategoryForDialog = null
                                onOpenRapidFireCategory(cat)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("subj_cat_launch_rapid_${cat.id}")
                        ) {
                            Text("র্যাপিড ফায়ার")
                        }
                        TextButton(
                            onClick = {
                                activeCategoryForDialog = null
                                onOpenSubject(cat.linkedSubject)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                        ) {
                            Text("${cat.linkedSubject.bengaliName} সম্পূর্ণ অধ্যায় দেখো")
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeCategoryForDialog = null }) {
                        Text("বন্ধ করো")
                    }
                }
            )
        }
    }
}

@Composable
private fun SubjectOverviewCard(
    subject: WbbseSubject,
    chapterCount: Int,
    topicCount: Int,
    vviCount: Int,
    bookmarkedCount: Int,
    onClick: () -> Unit,
    onSmartLearningClick: () -> Unit
) {
    val isDark = isDarkSurfaceTheme()
    val readableAccent = highContrastAccent(subject.accentColor)

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_card_${subject.id}")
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
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(subject.accentColor.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    PixelArtSubjectIcon(
                        subject = subject,
                        contentDescription = subject.englishName,
                        size = 36.dp
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = subject.bengaliName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = subject.accentColor.copy(alpha = if (isDark) 0.34f else 0.12f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = subject.shortCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDark) Color.White else subject.accentColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = subject.descriptionBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = buildString {
                            append("${chapterCount}টি অধ্যায় • ${topicCount}টি টপিক • ${vviCount}টি VVI")
                            if (bookmarkedCount > 0) append(" • $bookmarkedCount বুকমার্ক")
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = readableAccent
                    )
                }
            }

            // Direct Smart Learning entry inside EVERY WBBSE Subject Card
            Button(
                onClick = onSmartLearningClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = subject.accentColor,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("subject_smart_learning_${subject.id}")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${subject.bengaliName} — স্মার্ট লার্নিং (সহজ বাংলায় পড়া বোঝো)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SubjectDetailView(
    subject: WbbseSubject,
    allSubjectNotes: List<MasterDataEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onAskTutorFromNote: (MasterDataEntity) -> Unit,
    onOpenSmartLearningForSubject: () -> Unit,
    onOpenSmartLearningForNote: (MasterDataEntity) -> Unit,
    onOpenMapBoard: (MapBoardDomain) -> Unit,
    onOpenRapidFire: () -> Unit,
    onOpenAudioRevisionForSubject: () -> Unit,
    onOpenAudioRevisionForChapter: (String) -> Unit,
    onOpenDiagramLab: () -> Unit,
    onOpenWritingStudio: (WritingLanguage) -> Unit,
    onOpenLanguageLab: (LanguageLabMode) -> Unit,
    onOpenMathSolver: (MathSolverModule) -> Unit,
    onOpenAiViva: () -> Unit,
    onOpenConfusionCleaner: () -> Unit,
    onOpenPocketBook: () -> Unit,
    onOpenFeynmanForNote: (MasterDataEntity) -> Unit = {},
    onOpenBoardExaminer: () -> Unit = {},
    onExportPdf: (String, String, String, String) -> Unit,
    onToggleBookmark: (MasterDataEntity) -> Unit,
    onDeleteCustomNote: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isDarkSurfaceTheme()
    val readableAccent = highContrastAccent(subject.accentColor)
    var vviOnly by remember(subject.id) { mutableStateOf(false) }

    val searchFilteredNotes = remember(allSubjectNotes, searchQuery) {
        if (searchQuery.isBlank()) allSubjectNotes
        else {
            val q = searchQuery.trim().lowercase()
            allSubjectNotes.filter { note ->
                note.chapterName.lowercase().contains(q) ||
                    note.topicTitle.lowercase().contains(q) ||
                    note.content.lowercase().contains(q) ||
                    note.keywords.lowercase().contains(q)
            }
        }
    }

    val vviCount = remember(searchFilteredNotes) {
        searchFilteredNotes.count { it.importanceLevel == TopicImportance.VVI }
    }
    val mediumCount = remember(searchFilteredNotes) {
        searchFilteredNotes.count { it.importanceLevel == TopicImportance.MEDIUM }
    }
    val lowCount = remember(searchFilteredNotes) {
        searchFilteredNotes.count { it.importanceLevel == TopicImportance.LOW }
    }

    val displayedNotes = remember(searchFilteredNotes, vviOnly) {
        if (vviOnly) searchFilteredNotes.filter { it.importanceLevel == TopicImportance.VVI }
        else searchFilteredNotes
    }

    val chapterGroups = remember(displayedNotes) {
        displayedNotes
            .groupBy { it.chapterName }
            .map { (chapterName, items) ->
                SyllabusChapterGroup(
                    chapterOrder = items.minOfOrNull { it.chapterOrder } ?: 0,
                    chapterName = chapterName,
                    topics = items
                )
            }
            .sortedWith(compareBy<SyllabusChapterGroup> { it.chapterOrder }.thenBy { it.chapterName })
    }

    val totalDistinctChapters = remember(allSubjectNotes) {
        allSubjectNotes.map { it.chapterName }.distinct().size
    }

    var expandedChapters by remember(subject.id) {
        mutableStateOf(
            chapterGroups.firstOrNull()?.chapterName?.let { setOf(it) } ?: emptySet()
        )
    }

    val allExpanded = chapterGroups.isNotEmpty() && chapterGroups.all { it.chapterName in expandedChapters }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("subject_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.subjects_back_cd)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    PixelArtSubjectIcon(
                        subject = subject,
                        contentDescription = subject.englishName,
                        size = 32.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${subject.bengaliName} (${subject.englishName})",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "মোট ${totalDistinctChapters}টি অধ্যায় • ${allSubjectNotes.size}টি সিলেবাস টপিক",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDark) Color(0xFFEAF2FF) else subject.accentColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("subject_chapters_list"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Dedicated Smart Learning Banner inside Subject Detail
                item(key = "subject_detail_smart_learning_banner") {
                    Card(
                        onClick = onOpenSmartLearningForSubject,
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = subject.accentColor.copy(alpha = if (isDark) 0.28f else 0.12f)
                        ),
                        border = BorderStroke(1.2.dp, readableAccent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("subject_detail_smart_learning_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = DarkSlateElevated,
                                border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    PixelArtToolIcon(
                                        tool = PixelToolIcon.SMART_LEARNING,
                                        contentDescription = null,
                                        size = 28.dp
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${subject.bengaliName} — স্মার্ট রিডিং ও লার্নিং",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = OffWhiteText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "রিডিং, অডিও, ২ডি ডায়াগ্রাম, স্মার্ট পয়েন্ট, AI ডিপ-ডাইভ, ফেইনম্যান ও কুইক টেস্ট — একসাথে।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Rapid Fire Speed Booster + Hands-Free Audio Revision Quick Action Row
                item(key = "subject_detail_topper_tools_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onOpenRapidFire,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = WarmAmberQuiz.copy(alpha = 0.22f),
                                contentColor = WarmAmberQuiz
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("subject_rapid_fire_btn_${subject.id}")
                        ) {
                            PixelArtToolIcon(tool = PixelToolIcon.RAPID_FIRE, contentDescription = null, size = 20.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "র্যাপিড ফায়ার MCQ",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        FilledTonalButton(
                            onClick = onOpenAudioRevisionForSubject,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = RoyalBlueStudy.copy(alpha = 0.22f),
                                contentColor = RoyalBlueStudy
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("subject_audio_revision_btn_${subject.id}")
                        ) {
                            PixelArtToolIcon(tool = PixelToolIcon.AUDIO_PODCAST, contentDescription = null, size = 20.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "অডিও রিভিশন",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Universal Subject Tools Row: AI Viva Oral Tutor + Confusion Cleaner + Pocket Book
                item(key = "subject_detail_master_tools_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onOpenAiViva,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = RoyalBlueStudy.copy(alpha = 0.22f),
                                contentColor = RoyalBlueStudy
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("subject_ai_viva_btn_${subject.id}")
                        ) {
                            PixelArtToolIcon(tool = PixelToolIcon.AI_VIVA, contentDescription = null, size = 18.dp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "AI Viva",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        FilledTonalButton(
                            onClick = onOpenConfusionCleaner,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = WarmAmberQuiz.copy(alpha = 0.22f),
                                contentColor = WarmAmberQuiz
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .minimumInteractiveComponentSize()
                                .testTag("subject_confusion_cleaner_btn_${subject.id}")
                        ) {
                            PixelArtToolIcon(tool = PixelToolIcon.CONFUSION_CLEANER, contentDescription = null, size = 18.dp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "পার্থক্য ছক",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        FilledTonalButton(
                            onClick = onOpenPocketBook,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = EmeraldGreenProgress.copy(alpha = 0.22f),
                                contentColor = EmeraldGreenProgress
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("subject_pocket_book_btn_${subject.id}")
                        ) {
                            PixelArtToolIcon(tool = PixelToolIcon.POCKET_BOOK, contentDescription = null, size = 18.dp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "পকেট বুক",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Feature #15: Interactive Science Diagram Labelling Lab (Life Science & Physical Science)
                if (subject == WbbseSubject.LIFE_SCIENCE || subject == WbbseSubject.PHYSICAL_SCIENCE) {
                    item(key = "subject_diagram_lab_banner") {
                        Card(
                            onClick = onOpenDiagramLab,
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = RoyalBlueStudy.copy(alpha = 0.20f)
                            ),
                            border = BorderStroke(1.2.dp, RoyalBlueStudy.copy(alpha = 0.60f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("subject_diagram_lab_btn_${subject.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = DarkSlateElevated,
                                    border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        PixelArtToolIcon(tool = PixelToolIcon.DIAGRAM_LAB, contentDescription = null, size = 28.dp)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ছবি চিহ্নিতকরণ ল্যাব (Interactive Diagram Lab)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isDark) Color(0xFFBBDEFB) else Color(0xFF0D47A1),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (subject == WbbseSubject.LIFE_SCIENCE) {
                                            "নিউরন, প্রতিবর্ত চাপ, ক্রোমোজোম ও মানবচক্ষুর অঙ্কন-চিহ্নিতকরণ প্র্যাকটিস (৫ নম্বর নিশ্চিত)।"
                                        } else {
                                            "প্রিজমে আলোর বিচ্ছুরণ ও উত্তল লেন্সের রশ্মিচিত্র লেবেলিং প্র্যাকটিস।"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isDark) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Feature #19: Offline Math & Mensuration Solver (Mathematics)
                if (subject == WbbseSubject.MATHEMATICS) {
                    item(key = "subject_math_solver_banner") {
                        Card(
                            onClick = { onOpenMathSolver(MathSolverModule.SPHERE) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = RoyalBlueStudy.copy(alpha = 0.20f)
                            ),
                            border = BorderStroke(1.2.dp, RoyalBlueStudy.copy(alpha = 0.60f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("subject_math_solver_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = DarkSlateElevated,
                                    border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        PixelArtToolIcon(tool = PixelToolIcon.MATH_SOLVER, contentDescription = null, size = 28.dp)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "স্মার্ট ম্যাথ ও পরিমিতি সলভার (১০০% অফলাইন)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = OffWhiteText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "সরল/চক্রবৃদ্ধি সুদ, শ্রীধর আচার্য, গোলক, চোঙ ও শঙ্কুর ৩ডি চিত্রসহ ধাপে ধাপে সমাধান + PDF।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Features #17 & #18: Bengali Writing Studio + Bengali Grammar Lab
                if (subject == WbbseSubject.BENGALI) {
                    item(key = "subject_bengali_mastery_banners") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Card(
                                onClick = { onOpenLanguageLab(LanguageLabMode.BENGALI_GRAMMAR_LAB) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = CoralRedVvi.copy(alpha = 0.18f)
                                ),
                                border = BorderStroke(1.2.dp, CoralRedVvi.copy(alpha = 0.58f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("subject_bengali_grammar_lab_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        color = DarkSlateElevated,
                                        border = BorderStroke(1.dp, CoralRedVvi.copy(alpha = 0.6f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            PixelArtToolIcon(tool = PixelToolIcon.GRAMMAR_LAB, contentDescription = null, size = 28.dp)
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "বাংলা ব্যাকরণ গুরু (Grammar Lab — ১৬ নম্বর)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = OffWhiteText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "কারক-বিভক্তি, সমাস, বাক্য ও বাচ্য পরিবর্তন — উদাহরণ ও ইন্টারেক্টিভ বিশ্লেষক।",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Card(
                                onClick = { onOpenWritingStudio(WritingLanguage.BENGALI) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = WarmAmberQuiz.copy(alpha = 0.18f)
                                ),
                                border = BorderStroke(1.2.dp, WarmAmberQuiz.copy(alpha = 0.58f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("subject_bengali_writing_studio_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        color = DarkSlateElevated,
                                        border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.6f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            PixelArtToolIcon(tool = PixelToolIcon.WRITING_STUDIO, contentDescription = null, size = 28.dp)
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "রাইটিং ও রচনা স্টুডিও (প্রবন্ধ, সংলাপ, প্রতিবেদন, বঙ্গানুবাদ)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = OffWhiteText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "মাধ্যমিক ফরম্যাট অনুযায়ী সম্পূর্ণ বাংলা নির্মিতি তৈরি ও PDF সেভ করো।",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Features #17 & #18: English Seen/Unseen/Grammar Lab + English Writing Studio
                if (subject == WbbseSubject.ENGLISH) {
                    item(key = "subject_english_mastery_banners") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Card(
                                onClick = { onOpenLanguageLab(LanguageLabMode.ENGLISH_LAB) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = RoyalBlueStudy.copy(alpha = 0.20f)
                                ),
                                border = BorderStroke(1.2.dp, RoyalBlueStudy.copy(alpha = 0.60f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("subject_english_grammar_lab_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        color = DarkSlateElevated,
                                        border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.6f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            PixelArtToolIcon(tool = PixelToolIcon.GRAMMAR_LAB, contentDescription = null, size = 28.dp)
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "ইংলিশ সিন, আনসিন ও গ্রামার ল্যাব (৬০ নম্বর)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = OffWhiteText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Seen/Unseen Passage Solver, Phrasal Verbs, Voice, Narration ও Do as Directed।",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Card(
                                onClick = { onOpenWritingStudio(WritingLanguage.ENGLISH) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = EmeraldGreenProgress.copy(alpha = 0.18f)
                                ),
                                border = BorderStroke(1.2.dp, EmeraldGreenProgress.copy(alpha = 0.58f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("subject_english_writing_studio_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        color = DarkSlateElevated,
                                        border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.6f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            PixelArtToolIcon(tool = PixelToolIcon.WRITING_STUDIO, contentDescription = null, size = 28.dp)
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "English Writing Studio (Notice, Report, Letter, Process)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = OffWhiteText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "WBBSE Box Notice, Editorial Letter, Report, Biography ও Story — ১ ক্লিকে PDF!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Dedicated Interactive Map Pointing Board Banner for History (4 Marks) & Geography (10 Marks)
                if (subject == WbbseSubject.HISTORY || subject == WbbseSubject.GEOGRAPHY) {
                    val mapDomain = if (subject == WbbseSubject.HISTORY) {
                        MapBoardDomain.HISTORY
                    } else {
                        MapBoardDomain.GEOGRAPHY
                    }
                    item(key = "subject_interactive_map_board_banner") {
                        Card(
                            onClick = { onOpenMapBoard(mapDomain) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = EmeraldGreenProgress.copy(alpha = 0.20f)
                            ),
                            border = BorderStroke(1.2.dp, EmeraldGreenProgress.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("subject_map_board_btn_${subject.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = DarkSlateElevated,
                                    border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.7f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        PixelArtToolIcon(tool = PixelToolIcon.MAP_POINTING, contentDescription = null, size = 28.dp)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (mapDomain == MapBoardDomain.HISTORY) {
                                            "ইতিহাস ম্যাপ পয়েন্টিং বোর্ড (৪ নম্বর নিশ্চিত)"
                                        } else {
                                            "ভূগোল ম্যাপ পয়েন্টিং বোর্ড (১০ নম্বর নিশ্চিত)"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = EmeraldGreenProgress,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "জুম-যোগ্য ভারতের মানচিত্রে ট্যাপ করে প্র্যাকটিস করো, সঠিক অবস্থান ও বোর্ড প্রতীক (▲ 〰 ▓ ★) শেখো।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OffWhiteText.copy(alpha = 0.88f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Topper AI Coach Quick Strip inside Subject Detail: Board Examiner + Feynman
                item(key = "subject_board_examiner_strip") {
                    Card(
                        onClick = onOpenBoardExaminer,
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = WarmAmberQuiz.copy(alpha = 0.16f)),
                        border = BorderStroke(1.2.dp, WarmAmberQuiz.copy(alpha = 0.60f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("subject_board_examiner_btn_${subject.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = DarkSlateElevated,
                                border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    PixelArtToolIcon(tool = PixelToolIcon.BOARD_EXAMINER, contentDescription = null, size = 24.dp)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${subject.bengaliName} লিখিত খাতা চেকার (Board Examiner)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OffWhiteText
                                )
                                Text(
                                    text = "হাতে লেখা উত্তরের ছবি দাও — WBBSE রুব্রিক স্কোর ও পূর্ণ নম্বরের টিপস পাও।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item(key = "subject_search_field") {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("${subject.bengaliName} অধ্যায় বা টপিক খুঁজো…") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("subject_detail_search_field")
                    )
                }

                item(key = "subject_importance_filter_bar") {
                    TopicImportanceFilterBar(
                        vviOnly = vviOnly,
                        totalTopicCount = searchFilteredNotes.size,
                        vviTopicCount = vviCount,
                        mediumTopicCount = mediumCount,
                        lowTopicCount = lowCount,
                        allExpanded = allExpanded,
                        accentColor = subject.accentColor,
                        onSelectVviOnly = { vviOnly = it },
                        onToggleExpandAll = {
                            expandedChapters = if (allExpanded) {
                                emptySet()
                            } else {
                                chapterGroups.map { it.chapterName }.toSet()
                            }
                        }
                    )
                }

                if (chapterGroups.isEmpty()) {
                    item(key = "empty_syllabus_results") {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Text(
                                text = "এই ফিল্টারে কোনো অধ্যায় বা টপিক পাওয়া যায়নি। ‘সব টপিক দেখুন’ বেছে নাও অথবা সার্চ ক্লিয়ার করো।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = chapterGroups,
                        key = { _, group -> "${group.chapterOrder}_${group.chapterName}" }
                    ) { index, group ->
                        val isExpanded = searchQuery.isNotBlank() || group.chapterName in expandedChapters
                        ChapterAccordionCard(
                            chapterIndex = index + 1,
                            group = group,
                            isExpanded = isExpanded,
                            accentColor = subject.accentColor,
                            onToggleExpand = {
                                expandedChapters = if (group.chapterName in expandedChapters) {
                                    expandedChapters - group.chapterName
                                } else {
                                    expandedChapters + group.chapterName
                                }
                            },
                            onAskTutorFromNote = onAskTutorFromNote,
                            onOpenSmartLearningForNote = onOpenSmartLearningForNote,
                            onOpenFeynmanForNote = onOpenFeynmanForNote,
                            onOpenAudioRevision = { onOpenAudioRevisionForChapter(group.chapterName) },
                            onExportNotePdf = { note ->
                                onExportPdf(
                                    "${subject.bengaliName}_${note.topicTitle}",
                                    note.topicTitle,
                                    "${subject.bengaliName} • ${note.chapterName}",
                                    buildString {
                                        appendLine(note.content)
                                        if (note.keyFormulaOrFact.isNotBlank()) {
                                            appendLine()
                                            appendLine("মূল সূত্র / তথ্য:")
                                            splitFormulaLines(note.keyFormulaOrFact).forEach { line ->
                                                appendLine("• $line")
                                            }
                                        }
                                        if (note.examTip.isNotBlank()) {
                                            appendLine()
                                            appendLine("পরীক্ষার টিপ:")
                                            appendLine(note.examTip)
                                        }
                                    }
                                )
                            },
                            onToggleBookmark = onToggleBookmark,
                            onDeleteCustomNote = onDeleteCustomNote
                        )
                    }
                }
            }
        }
    }
}
