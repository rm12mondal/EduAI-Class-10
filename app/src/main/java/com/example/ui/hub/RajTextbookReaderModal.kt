package com.example.ui.hub

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.textbook.WbbseOfficialTextbook
import com.example.data.textbook.WbbseOfficialTextbookBank
import com.example.data.textbook.WbbseTextbookChapter
import com.example.data.textbook.WbbseTextbookPage
import com.example.model.WbbseSubject
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.SageOffline
import com.example.ui.theme.WarmAmberQuiz
import kotlin.math.roundToInt

/**
 * Action types triggered from the 3 bottom instant action chips inside the "Raj" Page-by-Page Textbook Reader.
 */
enum class RajTextbookPageAction(val chipLabelBn: String) {
    EXPLAIN_SIMPLE("💡 সহজ করে বুঝিয়ে দাও"),
    MAKE_QA("📝 প্রশ্ন-উত্তর বানাও"),
    TAKE_QUIZ("🎯 এই পাতা থেকে পরীক্ষা দাও")
}

/**
 * Payload emitted when the student taps one of the 3 bottom action chips on a textbook page.
 */
data class RajTextbookActionPayload(
    val action: RajTextbookPageAction,
    val subject: WbbseSubject,
    val bookTitleBn: String,
    val chapterNumber: Int,
    val chapterTitleBn: String,
    val pageNumber: Int,
    val pageNumberBn: String,
    val highlightedOrPageText: String
)

/**
 * Floating sheet modal opened by tapping the Royal "Raj" floating quick-access button.
 * Provides:
 * 1. All 7 official WBBSE Class 10 textbooks with realistic cover-like buttons.
 * 2. Authentic WBBSE Textbook Table of Contents (সূচিপত্র) with exact page ranges (e.g., পৃষ্ঠা ১২–২৪).
 * 3. Page-by-Page Textbook Reader with page slider/selector (◀ পৃষ্ঠা নং ▶), structured paragraphs,
 *    key definitions, formulas, draggable/selectable text highlight, and 3 instant bottom action chips.
 */
@Composable
fun RajTextbookReaderSheetCard(
    maxSheetHeight: Dp,
    onClose: () -> Unit,
    onTriggerPageAction: (RajTextbookActionPayload) -> Unit,
    onOpenDeepLearning: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val textbooks = remember { WbbseOfficialTextbookBank.allTextbooks }
    var selectedBookSubjectId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedChapterId by rememberSaveable { mutableStateOf<String?>(null) }
    var currentPageIndex by rememberSaveable { mutableIntStateOf(0) }
    var highlightedText by rememberSaveable { mutableStateOf("") }
    var showCustomHighlightBox by rememberSaveable { mutableStateOf(false) }

    val selectedBook = remember(selectedBookSubjectId, textbooks) {
        selectedBookSubjectId?.let { id ->
            textbooks.firstOrNull { it.subject.id == id }
        }
    }
    val selectedChapter = remember(selectedBook, selectedChapterId) {
        selectedBook?.chapters?.firstOrNull { it.id == selectedChapterId }
    }

    // Intercept system back to step back cleanly: Page Reader -> Table of Contents -> 7 Textbooks -> Close
    BackHandler {
        when {
            selectedChapter != null -> {
                selectedChapterId = null
                highlightedText = ""
            }
            selectedBook != null -> {
                selectedBookSubjectId = null
            }
            else -> onClose()
        }
    }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.5.dp, Color(0xFFF59E0B).copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .heightIn(max = maxSheetHeight)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("raj_textbook_reader_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Royal Header Bar
            RajSheetTopBar(
                selectedBook = selectedBook,
                selectedChapter = selectedChapter,
                onNavigateBack = {
                    when {
                        selectedChapter != null -> {
                            selectedChapterId = null
                            highlightedText = ""
                        }
                        selectedBook != null -> {
                            selectedBookSubjectId = null
                        }
                        else -> onClose()
                    }
                },
                onClose = onClose
            )

            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

            when {
                // Screen 1: All 7 Official WBBSE Class 10 Textbooks (Realistic Cover Cards)
                selectedBook == null -> {
                    RajSevenTextbooksGrid(
                        textbooks = textbooks,
                        onOpenDeepLearning = onOpenDeepLearning,
                        onSelectBook = { book ->
                            selectedBookSubjectId = book.subject.id
                            selectedChapterId = null
                        }
                    )
                }

                // Screen 2: Authentic WBBSE Textbook Table of Contents (সূচিপত্র)
                selectedChapter == null -> {
                    RajTableOfContentsView(
                        book = selectedBook,
                        onSelectChapter = { chapter ->
                            selectedChapterId = chapter.id
                            currentPageIndex = 0
                            highlightedText = chapter.pages.firstOrNull()?.paragraphs?.firstOrNull().orEmpty()
                        }
                    )
                }

                // Screen 3: Page-by-Page WBBSE Textbook Reader
                else -> {
                    val safePageIdx = currentPageIndex.coerceIn(0, (selectedChapter.pages.size - 1).coerceAtLeast(0))
                    val activePage = selectedChapter.pages.getOrElse(safePageIdx) {
                        selectedChapter.pages.first()
                    }

                    RajPageByPageReaderView(
                        book = selectedBook,
                        chapter = selectedChapter,
                        page = activePage,
                        pageIndex = safePageIdx,
                        totalPagesInChapter = selectedChapter.pages.size,
                        highlightedText = highlightedText,
                        showCustomHighlightBox = showCustomHighlightBox,
                        onToggleCustomHighlightBox = { showCustomHighlightBox = !showCustomHighlightBox },
                        onSelectPageIndex = { newIdx ->
                            val clamped = newIdx.coerceIn(0, (selectedChapter.pages.size - 1).coerceAtLeast(0))
                            currentPageIndex = clamped
                            val nextPage = selectedChapter.pages.getOrNull(clamped)
                            highlightedText = nextPage?.paragraphs?.firstOrNull().orEmpty()
                        },
                        onHighlightExcerpt = { excerpt ->
                            highlightedText = if (highlightedText == excerpt) "" else excerpt
                        },
                        onUpdateHighlightText = { highlightedText = it },
                        onTriggerAction = { actionType ->
                            val effectiveText = highlightedText.trim().ifBlank {
                                activePage.fullPageText()
                            }
                            onTriggerPageAction(
                                RajTextbookActionPayload(
                                    action = actionType,
                                    subject = selectedBook.subject,
                                    bookTitleBn = selectedBook.bookTitleBn,
                                    chapterNumber = selectedChapter.chapterNumber,
                                    chapterTitleBn = selectedChapter.titleBn,
                                    pageNumber = activePage.pageNumber,
                                    pageNumberBn = activePage.pageNumberBn,
                                    highlightedOrPageText = effectiveText
                                )
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RajSheetTopBar(
    selectedBook: WbbseOfficialTextbook?,
    selectedChapter: WbbseTextbookChapter?,
    onNavigateBack: () -> Unit,
    onClose: () -> Unit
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
            if (selectedBook != null) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .testTag("raj_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "পিছনে যান",
                        tint = Color(0xFFFBBF24)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFD97706), Color(0xFFB45309))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = "Raj WBBSE Textbook Reader",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when {
                            selectedChapter != null -> "${selectedBook?.bookTitleBn} • অধ্যায় ${WbbseOfficialTextbookBank.toBengaliDigits(selectedChapter.chapterNumber)}"
                            selectedBook != null -> "${selectedBook.bookTitleBn} — সূচিপত্র"
                            else -> "👑 Raj • WBBSE দশম শ্রেণির পাঠ্যবই"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = when {
                        selectedChapter != null -> "${selectedChapter.titleBn} (${selectedChapter.pageRangeLabelBn})"
                        selectedBook != null -> "${selectedBook.subject.bengaliName} • মোট ${WbbseOfficialTextbookBank.toBengaliDigits(selectedBook.chapters.size)}টি অধ্যায় • পৃষ্ঠা ১–${WbbseOfficialTextbookBank.toBengaliDigits(selectedBook.totalPages)}"
                        else -> "পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ অনুমোদিত ৭টি অফিশিয়াল পাঠ্যবই ও পাতা-ভিত্তিক রিডার"
                    },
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
                .size(36.dp)
                .testTag("raj_close_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "বন্ধ করুন",
                tint = Color.White.copy(alpha = 0.80f)
            )
        }
    }
}

@Composable
private fun RajSevenTextbooksGrid(
    textbooks: List<WbbseOfficialTextbook>,
    onOpenDeepLearning: () -> Unit,
    onSelectBook: (WbbseOfficialTextbook) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("raj_seven_textbooks_list")
    ) {
        // Prominent Top Card: 📚 ডিপ লার্নিং (পুরো অধ্যায় পড়া ও AI শিক্ষক)
        item {
            Card(
                onClick = onOpenDeepLearning,
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.5.dp, Color(0xFFFBBF24)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("raj_deep_learning_entry_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF312E81), Color(0xFF4F46E5), Color(0xFF7C3AED))
                            )
                        )
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFBBF24).copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "📚 ডিপ লার্নিং (পুরো অধ্যায় পড়া ও AI শিক্ষক)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "৭টি বিষয় (শিবাজী উৎসব ও মেবার পতন [2028], প্রবন্ধ, সিরাজ, কোনি, ব্যাকরণ সহ) • গভীর ব্যাখ্যা, চ্যাট, অডিও ও ডায়াগ্রাম • অফলাইন Vault",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFDE68A),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "ডিপ লার্নিং খুলুন",
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        item {
            Surface(
                color = Color(0xFFF59E0B).copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "যেকোনো পাঠ্যবইয়ে ট্যাপ করে অফিশিয়াল সূচিপত্র ও পৃষ্ঠা অনুযায়ী পড়া শুরু করো:",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFDE68A)
                    )
                }
            }
        }

        items(textbooks, key = { it.subject.id }) { book ->
            RealisticTextbookCoverButton(
                book = book,
                onClick = { onSelectBook(book) }
            )
        }
    }
}

@Composable
private fun RealisticTextbookCoverButton(
    book: WbbseOfficialTextbook,
    onClick: () -> Unit
) {
    val coverPrimary = Color(book.coverPrimaryHex)
    val coverSecondary = Color(book.coverSecondaryHex)
    val coverAccent = Color(book.coverAccentHex)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, coverAccent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag("raj_book_cover_${book.subject.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            coverPrimary,
                            coverSecondary,
                            Color(0xFF1E293B)
                        )
                    )
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Realistic Mini 3D Book Cover Emblem with Spine
            Box(
                modifier = Modifier
                    .width(58.dp)
                    .height(74.dp)
                    .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(coverSecondary, coverPrimary)
                        )
                    ),
            ) {
                // Book Spine binding strip on the left
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(7.dp)
                        .background(Color.Black.copy(alpha = 0.38f))
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 9.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "WBBSE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = coverAccent
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Surface(
                        color = Color.Black.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "CLASS X",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            // Book Title, Subject Badge, and Page Count
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = coverAccent.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = book.subject.bengaliName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = coverAccent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "• ${WbbseOfficialTextbookBank.toBengaliDigits(book.chapters.size)}টি অধ্যায়",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Text(
                    text = book.bookTitleBn,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = book.bookSubtitleBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "📖 সূচিপত্র: পৃষ্ঠা ১–${WbbseOfficialTextbookBank.toBengaliDigits(book.totalPages)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = coverAccent
                )
            }

            Surface(
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "খুলুন",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = coverAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RajTableOfContentsView(
    book: WbbseOfficialTextbook,
    onSelectChapter: (WbbseTextbookChapter) -> Unit
) {
    val coverAccent = Color(book.coverAccentHex)
    val coverSecondary = Color(book.coverSecondaryHex)

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("raj_toc_list_${book.subject.id}")
    ) {
        item {
            Surface(
                color = coverSecondary.copy(alpha = 0.22f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, coverAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "📜 অফিশিয়াল পাঠ্যবই সূচিপত্র (Table of Contents)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = coverAccent
                    )
                    Text(
                        text = "${book.bookTitleBn} • ${book.boardEditionTagBn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        items(book.chapters, key = { it.id }) { chapter ->
            Surface(
                color = Color(0xFF1E293B),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectChapter(chapter) }
                    .minimumInteractiveComponentSize()
                    .testTag("raj_toc_chapter_${chapter.chapterNumber}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Chapter number badge
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(coverSecondary.copy(alpha = 0.30f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = WbbseOfficialTextbookBank.toBengaliDigits(chapter.chapterNumber),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = coverAccent
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = chapter.titleBn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = chapter.summaryBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.72f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Exact WBBSE Textbook Page Range Badge (e.g., পৃষ্ঠা ১২–২৪)
                    Surface(
                        color = Color(0xFFF59E0B).copy(alpha = 0.18f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = chapter.pageRangeLabelBn,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFDE68A),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RajPageByPageReaderView(
    book: WbbseOfficialTextbook,
    chapter: WbbseTextbookChapter,
    page: WbbseTextbookPage,
    pageIndex: Int,
    totalPagesInChapter: Int,
    highlightedText: String,
    showCustomHighlightBox: Boolean,
    onToggleCustomHighlightBox: () -> Unit,
    onSelectPageIndex: (Int) -> Unit,
    onHighlightExcerpt: (String) -> Unit,
    onUpdateHighlightText: (String) -> Unit,
    onTriggerAction: (RajTextbookPageAction) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Page Selector Bar (◀ পৃষ্ঠা নং ▶ + Interactive Page Slider)
        Surface(
            color = Color(0xFF1E293B),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.40f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("raj_page_selector_bar")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { onSelectPageIndex(pageIndex - 1) },
                        enabled = pageIndex > 0,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("raj_prev_page_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "আগের পৃষ্ঠা",
                            tint = if (pageIndex > 0) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.28f)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "◀ পৃষ্ঠা নং ${page.pageNumberBn} ▶",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFDE68A)
                        )
                        Text(
                            text = "অধ্যায়ের পাতা ${WbbseOfficialTextbookBank.toBengaliDigits(pageIndex + 1)} / ${WbbseOfficialTextbookBank.toBengaliDigits(totalPagesInChapter)} (${chapter.pageRangeLabelBn})",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }

                    IconButton(
                        onClick = { onSelectPageIndex(pageIndex + 1) },
                        enabled = pageIndex < totalPagesInChapter - 1,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("raj_next_page_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "পরের পৃষ্ঠা",
                            tint = if (pageIndex < totalPagesInChapter - 1) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.28f)
                        )
                    }
                }

                if (totalPagesInChapter > 1) {
                    Slider(
                        value = pageIndex.toFloat(),
                        onValueChange = { raw ->
                            onSelectPageIndex(raw.roundToInt())
                        },
                        valueRange = 0f..(totalPagesInChapter - 1).toFloat(),
                        steps = (totalPagesInChapter - 2).coerceAtLeast(0),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFFFBBF24),
                            activeTrackColor = Color(0xFFF59E0B),
                            inactiveTrackColor = Color.White.copy(alpha = 0.20f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .testTag("raj_page_slider")
                    )
                }
            }
        }

        // 2. Scrollable Textbook Page Body with Interactive 2D Illustration, Summary Card, Selectable Paragraphs, Definitions, and Formulas
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .heightIn(min = 200.dp, max = 350.dp)
                .testTag("raj_page_content_scroll"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Interactive Subject-Specific 2D Vector/Canvas Illustration right above the Textbook Summary Card on every page
            item(key = "raj_page_2d_illustration_${chapter.id}_${page.pageNumber}") {
                RajTextbookPage2dIllustrationCard(
                    book = book,
                    chapter = chapter,
                    page = page,
                    pageIndex = pageIndex,
                    onSelectConceptForHighlight = onHighlightExcerpt
                )
            }

            // Textbook Page Summary & Heading Card
            item(key = "raj_page_summary_card_${chapter.id}_${page.pageNumber}") {
                Surface(
                    color = Color(book.coverPrimaryHex).copy(alpha = 0.35f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(book.coverAccentHex).copy(alpha = 0.40f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("raj_page_summary_card")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "📖 ${page.pageHeadingBn}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(book.coverAccentHex),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "পৃষ্ঠা ${page.pageNumberBn}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "পাঠ্যবই সারসংক্ষেপ: ${chapter.summaryBn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            // Instruction hint for text selection / highlighting
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "✍️ যেকোনো অনুচ্ছেদে ট্যাপ করে বা টেক্সট সিলেক্ট করে হাইলাইট করো:",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFDE68A)
                    )
                    TextButton(
                        onClick = onToggleCustomHighlightBox,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = null,
                            tint = OnlineCobalt,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showCustomHighlightBox) "হাইলাইট বক্স লুকান" else "কাস্টম হাইলাইট",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnlineCobalt
                        )
                    }
                }
            }

            // Structured WBBSE Textbook Paragraphs (Wrapped in SelectionContainer + 1-Tap Highlight)
            itemsIndexed(page.paragraphs) { idx, paragraph ->
                val isHighlighted = highlightedText.trim() == paragraph.trim()
                SelectionContainer {
                    Surface(
                        color = if (isHighlighted) {
                            Color(0xFFF59E0B).copy(alpha = 0.24f)
                        } else {
                            Color(0xFF1E293B).copy(alpha = 0.85f)
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isHighlighted) 1.5.dp else 1.dp,
                            color = if (isHighlighted) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.10f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onHighlightExcerpt(paragraph) }
                            .testTag("raj_page_paragraph_$idx")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "অনুচ্ছেদ ${WbbseOfficialTextbookBank.toBengaliDigits(idx + 1)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isHighlighted) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.60f)
                                )
                                Surface(
                                    color = if (isHighlighted) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.10f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (isHighlighted) "✓ হাইলাইটেড" else "✨ হাইলাইট করুন",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isHighlighted) Color(0xFF0F172A) else Color(0xFFFDE68A),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = paragraph,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    lineHeight = 21.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Key Definitions Card (মূল সংজ্ঞা ও ধারণা)
            if (page.keyDefinitions.isNotEmpty()) {
                item {
                    SelectionContainer {
                        Surface(
                            color = OnlineCobalt.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, OnlineCobalt.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "📌 পাঠ্যবইয়ের মূল সংজ্ঞা ও ধারণা (ট্যাপ করে হাইলাইট করুন)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF93C5FD)
                                )
                                page.keyDefinitions.forEach { defText ->
                                    val isDefHighlighted = highlightedText.trim() == defText.trim()
                                    Surface(
                                        color = if (isDefHighlighted) {
                                            Color(0xFFF59E0B).copy(alpha = 0.25f)
                                        } else {
                                            Color.Black.copy(alpha = 0.24f)
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onHighlightExcerpt(defText) }
                                    ) {
                                        Text(
                                            text = "• $defText",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isDefHighlighted) Color(0xFFFDE68A) else Color.White,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Formulas & Board Facts Card (সূত্র ও গুরুত্বপূর্ণ তথ্য)
            if (page.formulasAndFacts.isNotEmpty()) {
                item {
                    SelectionContainer {
                        Surface(
                            color = SageOffline.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SageOffline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "📐 সূত্র, সমীকরণ ও বোর্ড পরীক্ষার মূলতথ্য",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF86EFAC)
                                )
                                page.formulasAndFacts.forEach { formulaText ->
                                    val isFormulaHighlighted = highlightedText.trim() == formulaText.trim()
                                    Surface(
                                        color = if (isFormulaHighlighted) {
                                            Color(0xFFF59E0B).copy(alpha = 0.25f)
                                        } else {
                                            Color.Black.copy(alpha = 0.24f)
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onHighlightExcerpt(formulaText) }
                                    ) {
                                        Text(
                                            text = "★ $formulaText",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isFormulaHighlighted) Color(0xFFFDE68A) else Color.White,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Optional Editable/Draggable Highlight Box + Active Highlight Banner
        AnimatedVisibility(visible = showCustomHighlightBox || highlightedText.isNotBlank()) {
            Surface(
                color = Color(0xFFF59E0B).copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✨ নির্বাচিত হাইলাইট অংশ (নিচের যেকোনো বাটনে পাঠান):",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFBBF24)
                        )
                        if (highlightedText.isNotBlank()) {
                            Text(
                                text = "পুরো পাতা নিন",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF93C5FD),
                                modifier = Modifier.clickable { onUpdateHighlightText("") }
                            )
                        }
                    }

                    if (showCustomHighlightBox) {
                        OutlinedTextField(
                            value = highlightedText,
                            onValueChange = onUpdateHighlightText,
                            maxLines = 2,
                            placeholder = {
                                Text(
                                    text = "পাতার যেকোনো লাইন কপি-পেস্ট বা এডিট করুন...",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("raj_custom_highlight_input")
                        )
                    } else {
                        Text(
                            text = highlightedText.ifBlank { "এই পাতার সম্পূর্ণ অংশ নির্বাচিত আছে (পৃষ্ঠা ${page.pageNumberBn})" },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 3. Three Instant Action Chips at the Bottom
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("raj_bottom_action_chips")
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                RajInstantActionChip(
                    label = RajTextbookPageAction.EXPLAIN_SIMPLE.chipLabelBn,
                    containerColor = OnlineCobalt.copy(alpha = 0.24f),
                    borderColor = OnlineCobalt,
                    textColor = Color(0xFF93C5FD),
                    onClick = { onTriggerAction(RajTextbookPageAction.EXPLAIN_SIMPLE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("raj_action_explain_simple")
                )
                RajInstantActionChip(
                    label = RajTextbookPageAction.MAKE_QA.chipLabelBn,
                    containerColor = SageOffline.copy(alpha = 0.24f),
                    borderColor = SageOffline,
                    textColor = Color(0xFF86EFAC),
                    onClick = { onTriggerAction(RajTextbookPageAction.MAKE_QA) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("raj_action_make_qa")
                )
            }

            RajInstantActionChip(
                label = RajTextbookPageAction.TAKE_QUIZ.chipLabelBn,
                containerColor = WarmAmberQuiz.copy(alpha = 0.24f),
                borderColor = WarmAmberQuiz,
                textColor = Color(0xFFFDE68A),
                onClick = { onTriggerAction(RajTextbookPageAction.TAKE_QUIZ) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("raj_action_take_quiz")
            )
        }
    }
}

@Composable
private fun RajInstantActionChip(
    label: String,
    containerColor: Color,
    borderColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.2.dp, borderColor),
        modifier = modifier
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
