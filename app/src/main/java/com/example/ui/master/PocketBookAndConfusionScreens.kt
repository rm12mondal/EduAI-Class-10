package com.example.ui.master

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.master.PocketBookAndConfusionBank
import com.example.model.ConfusionCleanerUiState
import com.example.model.PocketBookCategory
import com.example.model.PocketBookUiState
import com.example.model.WbbseSubject
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.SageOffline
import com.example.ui.theme.TerracottaAccent
import com.example.ui.theme.WarmAmberQuiz
import com.example.ui.theme.highContrastAccent
import com.example.ui.theme.isDarkSurfaceTheme
import com.example.ui.theme.splitFormulaLines

/**
 * Feature #5: "পকেট বুক ভল্ট (Pocket Book Vault)" — Rich 7-Subject Offline Knowledge Base for WBBSE Class 10:
 * - 7-Subject Selector Bar (গণিত, ভৌত বিজ্ঞান, জীবন বিজ্ঞান, ইতিহাস, ভূগোল, বাংলা, ইংরেজি)
 * - Real-time Search bar & "★ গুরুত্বপূর্ণ বুকমার্ক" filter
 * - Rich 3-Part Knowledge Cards (Key Formula / VVI Q + Exact Answer / Formula + Madhyamik Importance & Tips)
 * - TTS Audio ("🔊 শুনে মনে রাখো") & 1-tap PDF Export on every card.
 */
@Composable
fun PocketBookScreen(
    state: PocketBookUiState,
    savedPdfCount: Int,
    onSelectSubject: (WbbseSubject) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleBookmarkedOnly: () -> Unit,
    onSpeak: (String) -> Unit,
    onOpenSavedPdfLibrary: () -> Unit,
    onExportCardPdf: (String, String, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val filtered = remember(state.selectedSubject, state.searchQuery, state.bookmarkedOnly, state.bookmarkedIds) {
        val base = PocketBookAndConfusionBank.getPocketBookBySubject(state.selectedSubject)
        val searched = if (state.searchQuery.isBlank()) {
            base
        } else {
            val q = state.searchQuery.trim().lowercase()
            base.filter {
                it.title.lowercase().contains(q) ||
                    it.keyQuestionOrFormula.lowercase().contains(q) ||
                    it.formulaOrFact.lowercase().contains(q) ||
                    it.examTip.lowercase().contains(q)
            }
        }
        if (state.bookmarkedOnly) {
            searched.filter { state.bookmarkedIds.contains(it.id) }
        } else {
            searched
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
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
                            .testTag("pocket_book_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "পকেট বুক ভল্ট (অফলাইন মাস্টার নলেজ)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "৭টি বিষয় • ৩-পার্ট সমৃদ্ধ কার্ড • অডিও TTS ও বুকমার্ক",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    val isDark = isDarkSurfaceTheme()
                    val pdfBadgeTint = if (isDark) Color(0xFFFF9E96) else Color(0xFFC62828)
                    Surface(
                        onClick = onOpenSavedPdfLibrary,
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFC62828).copy(alpha = if (isDark) 0.25f else 0.12f),
                        border = BorderStroke(1.dp, pdfBadgeTint.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pocket_book_saved_pdfs_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = pdfBadgeTint, modifier = Modifier.size(16.dp))
                            Text(
                                text = "আমার PDF ($savedPdfCount)",
                                style = MaterialTheme.typography.labelSmall,
                                color = pdfBadgeTint,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. Search Bar + Bookmark Filter Pill
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text("সূত্র, প্রশ্ন, সাল বা টপিক খুঁজো...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = state.bookmarkedOnly,
                            onClick = onToggleBookmarkedOnly,
                            label = { Text("★ বুকমার্ক") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WarmAmberQuiz,
                                selectedLabelColor = Color(0xFF0F172A)
                            )
                        )
                    }
                }

                // 2. 7-Subject Selector Bar
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(WbbseSubject.entries, key = { it.id }) { subj ->
                            val selected = subj == state.selectedSubject
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSubject(subj) },
                                label = { Text(subj.bengaliName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = subj.accentColor,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                // 3. Export Department/Subject PDF button
                item {
                    FilledTonalButton(
                        onClick = {
                            val combined = filtered.joinToString("\n\n────────────────────\n\n") { e ->
                                "■ ${e.title}\n১. প্রশ্ন/সূত্র: ${e.keyQuestionOrFormula}\n২. সঠিক উত্তর: ${e.formulaOrFact}\n৩. গুরুত্ব: ${e.examTip}"
                            }
                            onExportCardPdf(
                                "পকেট_বুক_${state.selectedSubject.bengaliName}",
                                "পকেট বুক — ${state.selectedSubject.bengaliName}",
                                combined
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("এই বিষয়ের সম্পূর্ণ ভল্ট PDF-এ সেভ করুন", fontWeight = FontWeight.Bold)
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "কোনো নোট বা সূত্র পাওয়া যায়নি।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 4. Rich 3-Part Knowledge Cards
                items(filtered, key = { it.id }) { entry ->
                    val isDark = isDarkSurfaceTheme()
                    val readableAccent = highContrastAccent(entry.subject.accentColor)
                    val isBookmarked = state.bookmarkedIds.contains(entry.id)

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, readableAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Card Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = readableAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onToggleBookmark(entry.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = "Bookmark",
                                            tint = if (isBookmarked) WarmAmberQuiz else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            onExportCardPdf(
                                                "পকেট_বুক_${entry.title}",
                                                entry.title,
                                                "১. প্রশ্ন/সূত্র:\n${entry.keyQuestionOrFormula}\n\n২. সঠিক উত্তর/রূপ:\n${entry.formulaOrFact}\n\n৩. পরীক্ষার গুরুত্ব:\n${entry.examTip}"
                                            )
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PictureAsPdf,
                                            contentDescription = "Save PDF",
                                            tint = if (isDark) Color(0xFFFF9E96) else Color(0xFFC62828),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            // Part 1: মূল সূত্র / অতি-গুরুত্বপূর্ণ প্রশ্ন
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(readableAccent.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "📌 মূল সূত্র / অতি-গুরুত্বপূর্ণ প্রশ্ন (Key Formula / VVI Q):",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = readableAccent
                                )
                                Text(
                                    text = entry.keyQuestionOrFormula,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                                    color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // Part 2: সঠিক উত্তর / সূত্রের রূপ
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "✅ সঠিক উত্তর / সূত্রের রূপ (Exact Answer / Formula):",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnlineCobalt
                                )
                                Text(
                                    text = entry.formulaOrFact,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // Part 3: কেন এটি মুখস্থ করবে ও পরীক্ষার গুরুত্ব
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(TerracottaAccent.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "💡 কেন এটি মুখস্থ করবে ও পরীক্ষার গুরুত্ব (Madhyamik Importance):",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TerracottaAccent
                                )
                                Text(
                                    text = entry.examTip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // TTS Audio Button
                            FilledTonalButton(
                                onClick = {
                                    val textToSpeak = "${entry.title}। মূল প্রশ্ন বা সূত্র: ${entry.keyQuestionOrFormula}। সঠিক উত্তর: ${entry.formulaOrFact}। পরীক্ষার গুরুত্ব: ${entry.examTip}"
                                    onSpeak(textToSpeak)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = readableAccent.copy(alpha = 0.18f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = readableAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "🔊 শুনে মনে রাখো (TTS Audio)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = readableAccent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Feature #8: "কনফিউশন ক্লিনার (Confusion Cleaner)"
 * Side-by-side comparison tables and Bengali memory tricks for confusing WBBSE pairs inside every subject.
 */
@Composable
fun ConfusionCleanerScreen(
    state: ConfusionCleanerUiState,
    onExportPdf: (String, String, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val pairs = remember(state.subject) {
        PocketBookAndConfusionBank.getConfusionsForSubject(state.subject)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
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
                            .testTag("confusion_cleaner_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "কনফিউশন ক্লিনার — ${state.subject.bengaliName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "পাশাপাশি পার্থক্য ছক ও চটজলদি মনে রাখার মেমোরি ট্রিক",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(pairs, key = { it.id }) { pair ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, state.subject.accentColor.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = state.subject.accentColor)
                                    Text(
                                        text = "${pair.leftTitle}  vs  ${pair.rightTitle}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val body = buildString {
                                            appendLine("■ ${pair.leftTitle} বনাম ${pair.rightTitle}")
                                            appendLine()
                                            pair.rows.forEach { r ->
                                                appendLine("🔹 ${r.basis}:")
                                                appendLine("   • ${pair.leftTitle}: ${r.leftValue}")
                                                appendLine("   • ${pair.rightTitle}: ${r.rightValue}")
                                                appendLine()
                                            }
                                            appendLine("💡 ${pair.memoryTrickBn}")
                                        }
                                        onExportPdf(
                                            "পার্থক্য_${pair.leftTitle}_${pair.rightTitle}",
                                            "${pair.leftTitle} বনাম ${pair.rightTitle}",
                                            body
                                        )
                                    }
                                ) {
                                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = "PDF", tint = Color(0xFFC62828))
                                }
                            }

                            // Table Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(state.subject.accentColor.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "বিষয়",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(0.75f)
                                )
                                Text(
                                    text = pair.leftTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnlineCobalt,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = pair.rightTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TerracottaAccent,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            pair.rows.forEachIndexed { idx, row ->
                                if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = row.basis,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(0.75f)
                                    )
                                    Text(
                                        text = row.leftValue,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = row.rightValue,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Surface(
                                color = SageOffline.copy(alpha = 0.13f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "🧠 ${pair.memoryTrickBn}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SageOffline,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
