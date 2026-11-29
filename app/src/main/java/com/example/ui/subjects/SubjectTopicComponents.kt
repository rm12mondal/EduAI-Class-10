package com.example.ui.subjects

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MasterDataEntity
import com.example.data.local.TopicImportance
import com.example.data.master.StrictWbbsePrecisionEngine
import com.example.model.WbbseSubject
import com.example.ui.common.PixelArtToolIcon
import com.example.ui.common.PixelToolIcon
import com.example.ui.theme.CoralRedVvi
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.WarmAmberQuiz
import com.example.ui.theme.highContrastAccent
import com.example.ui.theme.isDarkSurfaceTheme
import com.example.ui.theme.splitFormulaLines

internal data class SyllabusChapterGroup(
    val chapterOrder: Int,
    val chapterName: String,
    val topics: List<MasterDataEntity>
) {
    val vviCount: Int get() = topics.count { it.importanceLevel == TopicImportance.VVI }
    val isMapModule: Boolean get() = chapterName.contains("ম্যাপ") || chapterName.contains("মানচিত্র")
}

@Composable
internal fun TopicImportanceBadge(
    importanceLevel: String,
    modifier: Modifier = Modifier
) {
    val isDark = isDarkSurfaceTheme()
    val (label, bgColor, textColor) = when (importanceLevel) {
        TopicImportance.VVI -> Triple(
            "১০০% দরকারি / VVI",
            CoralRedVvi.copy(alpha = 0.22f),
            CoralRedVvi
        )
        TopicImportance.MEDIUM -> Triple(
            "মাঝারি গুরুত্ব",
            WarmAmberQuiz.copy(alpha = 0.22f),
            WarmAmberQuiz
        )
        else -> Triple(
            "কম দরকারি",
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.8.dp, textColor.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            if (importanceLevel == TopicImportance.VVI) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun TopicImportanceFilterBar(
    vviOnly: Boolean,
    totalTopicCount: Int,
    vviTopicCount: Int,
    mediumTopicCount: Int,
    lowTopicCount: Int,
    allExpanded: Boolean,
    accentColor: Color,
    onSelectVviOnly: (Boolean) -> Unit,
    onToggleExpandAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isDarkSurfaceTheme()
    val readableAccent = highContrastAccent(accentColor)
    val vviTextColor = CoralRedVvi
    val mediumTextColor = WarmAmberQuiz

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        imageVector = Icons.Rounded.FilterAlt,
                        contentDescription = null,
                        tint = readableAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "টপিক গুরুত্ব ফিল্টার",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                TextButton(
                    onClick = onToggleExpandAll,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.testTag("toggle_expand_all_chapters_btn")
                ) {
                    Text(
                        text = if (allExpanded) "সব বন্ধ করুন" else "সব অধ্যায় খুলুন",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isDark) Color(0xFFEAF2FF) else accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !vviOnly,
                    onClick = { onSelectVviOnly(false) },
                    label = {
                        Text(
                            text = "সব টপিক দেখুন ($totalTopicCount)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ViewList,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accentColor,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        iconColor = readableAccent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("filter_all_topics_chip")
                )

                FilterChip(
                    selected = vviOnly,
                    onClick = { onSelectVviOnly(true) },
                    label = {
                        Text(
                            text = "শুধুমাত্র দরকারি ($vviTopicCount)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFC62828),
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        iconColor = vviTextColor
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("filter_vvi_only_chip")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "VVI: $vviTopicCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = vviTextColor,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "•",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "মাঝারি গুরুত্ব: $mediumTopicCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = mediumTextColor,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "•",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "কম দরকারি: $lowTopicCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun ChapterAccordionCard(
    chapterIndex: Int,
    group: SyllabusChapterGroup,
    isExpanded: Boolean,
    accentColor: Color,
    onToggleExpand: () -> Unit,
    onAskTutorFromNote: (MasterDataEntity) -> Unit,
    onOpenSmartLearningForNote: (MasterDataEntity) -> Unit,
    onOpenFeynmanForNote: (MasterDataEntity) -> Unit = {},
    onOpenAudioRevision: () -> Unit,
    onExportNotePdf: (MasterDataEntity) -> Unit = {},
    onToggleBookmark: (MasterDataEntity) -> Unit,
    onDeleteCustomNote: (Long) -> Unit
) {
    val isDark = isDarkSurfaceTheme()
    val readableAccent = highContrastAccent(accentColor)
    val audioTint = highContrastAccent(Color(0xFF0E7490))

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isExpanded) 1.3.dp else 1.dp,
            color = if (isExpanded) readableAccent.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chapter_accordion_${group.chapterOrder}_$chapterIndex")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (group.isMapModule) Color(0xFF00796B).copy(alpha = if (isDark) 0.34f else 0.16f)
                            else accentColor.copy(alpha = if (isDark) 0.34f else 0.14f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (group.isMapModule) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = "Map Pointing",
                            tint = if (isDark) Color.White else Color(0xFF00796B),
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Text(
                            text = chapterIndex.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else accentColor
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = group.chapterName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${group.topics.size}টি টপিক",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (group.vviCount > 0) {
                            Surface(
                                color = Color(0xFFD32F2F).copy(alpha = if (isDark) 0.28f else 0.12f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "${group.vviCount}টি VVI",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color(0xFFFFB4AB) else Color(0xFFC62828),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onOpenAudioRevision,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("chapter_audio_revision_btn_${group.chapterOrder}_$chapterIndex")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = "Listen Audio Revision",
                        tint = audioTint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse chapter" else "Expand chapter",
                    tint = readableAccent,
                    modifier = Modifier.size(24.dp)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                        .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = onOpenAudioRevision,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = Color(0xFF0E7490).copy(alpha = if (isDark) 0.28f else 0.13f),
                            contentColor = if (isDark) Color(0xFFB2EBF2) else Color(0xFF0E7490)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Headphones, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "হ্যান্ডস-ফ্রি অডিও রিভিশন শুনুন (পডকাস্ট মোড)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    group.topics.forEach { note ->
                        MasterNoteCard(
                            note = note,
                            accentColor = accentColor,
                            subjectBadge = null,
                            showChapterLabel = false,
                            onAskTutor = { onAskTutorFromNote(note) },
                            onOpenSmartLearning = { onOpenSmartLearningForNote(note) },
                            onOpenFeynman = { onOpenFeynmanForNote(note) },
                            onExportPdf = { onExportNotePdf(note) },
                            onToggleBookmark = { onToggleBookmark(note) },
                            onDeleteCustom = if (note.isUserCreated) {
                                { onDeleteCustomNote(note.id) }
                            } else {
                                null
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun MasterNoteCard(
    note: MasterDataEntity,
    accentColor: Color,
    subjectBadge: String?,
    showChapterLabel: Boolean = true,
    onAskTutor: () -> Unit,
    onOpenSmartLearning: () -> Unit,
    onOpenFeynman: () -> Unit = {},
    onExportPdf: () -> Unit = {},
    onToggleBookmark: () -> Unit,
    onDeleteCustom: (() -> Unit)?
) {
    val isDark = isDarkSurfaceTheme()
    val readableAccent = highContrastAccent(accentColor)
    val formulaLines = remember(note.keyFormulaOrFact) {
        splitFormulaLines(note.keyFormulaOrFact)
    }
    val pyqTrend = remember(note.subjectId, note.chapterName, note.topicTitle, note.importanceLevel) {
        StrictWbbsePrecisionEngine.getPyqTrend(
            subjectId = note.subjectId,
            chapterName = note.chapterName,
            topicTitle = note.topicTitle,
            importanceLevel = note.importanceLevel
        )
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TopicImportanceBadge(importanceLevel = note.importanceLevel)
                        if (subjectBadge != null) {
                            Surface(
                                color = accentColor.copy(alpha = if (isDark) 0.34f else 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = subjectBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDark) Color.White else accentColor,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (pyqTrend.isHotTopic || pyqTrend.yearsBadge.isNotBlank()) {
                        Surface(
                            color = if (pyqTrend.isHotTopic) {
                                Color(0xFFE65100).copy(alpha = if (isDark) 0.28f else 0.13f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                0.8.dp,
                                if (pyqTrend.isHotTopic) Color(0xFFE65100).copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Text(
                                text = "${pyqTrend.yearsBadge} • ${pyqTrend.probabilityBadge}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (pyqTrend.isHotTopic) {
                                    if (isDark) Color(0xFFFFCC80) else Color(0xFFBF360C)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (showChapterLabel) {
                        Text(
                            text = note.chapterName,
                            style = MaterialTheme.typography.labelMedium,
                            color = readableAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = note.topicTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row {
                    IconButton(
                        onClick = onExportPdf,
                        modifier = Modifier.testTag("note_pdf_export_${note.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = "Save note as PDF",
                            tint = if (isDark) Color(0xFFFF9E96) else Color(0xFFC62828)
                        )
                    }
                    if (onDeleteCustom != null) {
                        IconButton(onClick = onDeleteCustom) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete custom note",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (note.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.subjects_bookmark_cd),
                            tint = if (note.isBookmarked) readableAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (formulaLines.isNotEmpty()) {
                Surface(
                    color = accentColor.copy(alpha = if (isDark) 0.22f else 0.08f),
                    border = BorderStroke(0.8.dp, readableAccent.copy(alpha = if (isDark) 0.35f else 0.18f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        formulaLines.forEach { formulaLine ->
                            Text(
                                text = if (formulaLines.size > 1) "• $formulaLine" else formulaLine,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (note.examTip.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = note.examTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpenSmartLearning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("chapter_smart_learning_${note.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "স্মার্ট লার্নিং (সহজ বাংলায় বোঝো)",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onOpenFeynman,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = RoyalBlueStudy.copy(alpha = 0.20f),
                            contentColor = Color(0xFFF8FAFC)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("chapter_feynman_btn_${note.id}")
                    ) {
                        PixelArtToolIcon(
                            tool = PixelToolIcon.FEYNMAN_TEACH,
                            contentDescription = null,
                            size = 18.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AI-কে বোঝাও",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    FilledTonalButton(
                        onClick = onAskTutor,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.subjects_ask_tutor),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AddStudyNoteDialog(
    subject: WbbseSubject,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var chapter by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var formula by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${subject.bengaliName} — নতুন অফলাইন নোট") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = chapter,
                    onValueChange = { chapter = it },
                    label = { Text("অধ্যায়ের নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("টপিক / শিরোনাম *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("মূল বিবরণ *") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = formula,
                    onValueChange = { formula = it },
                    label = { Text("গুরুত্বপূর্ণ সূত্র / সাল / তথ্য") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(chapter, topic, content, formula) },
                enabled = topic.isNotBlank() && content.isNotBlank()
            ) {
                Text("সংরক্ষণ করো")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
