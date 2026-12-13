package com.example.ui.iq

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MasterDataEntity
import com.example.data.master.IqStudioBlueprint
import com.example.model.IqStudioTab
import com.example.model.WbbseSubject
import com.example.ui.master.HundredSetRepository

private val IqDeepIndigo = Color(0xFF1E1B4B)
private val IqIndigo = Color(0xFF4F46E5)
private val IqGold = Color(0xFFF59E0B)

@Composable
fun IqStudioScreen(
    masterNotes: List<MasterDataEntity>,
    universalApiEnabled: Boolean,
    universalApiKey: String,
    universalApiBaseUrl: String,
    universalApiModelName: String,
    onPrepareSystemPicker: () -> Unit,
    onShowMessage: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    var selectedSubject by remember { mutableStateOf(WbbseSubject.BENGALI) }
    var selectedChapter by remember { mutableStateOf<String?>(null) }
    var activeTab by remember { mutableStateOf(IqStudioTab.BOARD_EXAM) }
    var isChapterDropdownOpen by remember { mutableStateOf(false) }

    val subjectChapters = remember(selectedSubject) {
        HundredSetRepository.getChapterTitlesForSubject(selectedSubject)
    }
    val blueprintStatus = remember(selectedSubject, selectedChapter) {
        IqStudioBlueprint.getBlueprintStatus(selectedSubject, selectedChapter)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("iq_studio_screen")
    ) {
        // Glowing Indigo/Gold Header
        Surface(
            color = Color.Transparent,
            shadowElevation = 6.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                IqDeepIndigo,
                                IqIndigo.copy(alpha = 0.88f),
                                Color(0xFF78350F)
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("iq_studio_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back from IQ Studio",
                            tint = Color.White
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = IqGold.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, IqGold.copy(alpha = 0.75f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Psychology,
                                contentDescription = null,
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🧠 Madhyamik Real-Life IQ Studio",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "WBBSE ব্লুপ্রিন্ট (৮৩ অধ্যায়) • ${selectedSubject.bengaliName} (${subjectChapters.size}টি অধ্যায়)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFDE68A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Subject Selector Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WbbseSubject.entries.forEach { subj ->
                val isSelected = selectedSubject == subj
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedSubject = subj
                        selectedChapter = null
                    },
                    label = {
                        Text(
                            text = subj.bengaliName,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = IqIndigo.copy(alpha = 0.25f),
                        selectedLabelColor = Color(0xFFFDE68A)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("iq_subject_chip_${subj.id}")
                )
            }
        }

        // Chapter / Topic Selector Bar (All 83 Official WBBSE Chapters via HundredSetRepository)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, IqGold.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable { isChapterDropdownOpen = true }
                    .testTag("iq_chapter_selector")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedChapter ?: "📚 সব অধ্যায় / সম্পূর্ণ ${selectedSubject.bengaliName} (${subjectChapters.size}টি অধ্যায়)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = "Select Chapter",
                        tint = IqGold
                    )
                }
            }
            DropdownMenu(
                expanded = isChapterDropdownOpen,
                onDismissRequest = { isChapterDropdownOpen = false }
            ) {
                DropdownMenuItem(
                    text = { Text("📚 সব অধ্যায় (${subjectChapters.size}টি সম্পূর্ণ)", fontWeight = FontWeight.Bold) },
                    onClick = {
                        selectedChapter = null
                        isChapterDropdownOpen = false
                    }
                )
                subjectChapters.forEach { chapterTitle ->
                    val chapterMarkHint = when (selectedSubject) {
                        WbbseSubject.MATHEMATICS -> " [LAQ: ${IqStudioBlueprint.getMathLaqMark(chapterTitle)} নম্বর]"
                        WbbseSubject.GEOGRAPHY -> if (IqStudioBlueprint.isGeographyFiveMarkAllowed(chapterTitle)) " [৩ ও ৫ নম্বর]" else " [১, ২ ও ৩ নম্বর]"
                        WbbseSubject.HISTORY -> if (IqStudioBlueprint.isHistoryEightMarkAllowed(chapterTitle)) " [৪ ও ৮ নম্বর]" else " [১, ২ ও ৪ নম্বর]"
                        else -> ""
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "$chapterTitle$chapterMarkHint",
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        onClick = {
                            selectedChapter = chapterTitle
                            isChapterDropdownOpen = false
                        }
                    )
                }
            }
        }

        // Strict Blueprint Info / Chapter Restriction Badge
        val badgeMessage = blueprintStatus.restrictionBadgeBn
        if (badgeMessage != null) {
            Surface(
                color = IqGold.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, IqGold.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("iq_blueprint_restriction_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = IqGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = badgeMessage,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        } else {
            Text(
                text = "🎯 ${blueprintStatus.marksSummaryBn}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFFDE68A),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .testTag("iq_blueprint_marks_hint")
            )
        }

        // 4 Specialized Tabs
        ScrollableTabRow(
            selectedTabIndex = activeTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 12.dp,
            indicator = { tabPositions ->
                if (activeTab.ordinal < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab.ordinal]),
                        color = IqGold
                    )
                }
            },
            modifier = Modifier.padding(top = 6.dp)
        ) {
            IqStudioTab.entries.forEach { tab ->
                Tab(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    text = {
                        Text(
                            text = "${tab.emoji} ${tab.titleBn}",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("iq_tab_${tab.name.lowercase()}")
                )
            }
        }

        // Tab Body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeTab) {
                IqStudioTab.BOARD_EXAM -> IqStudioExamTab(
                    subject = selectedSubject,
                    chapterFilter = selectedChapter,
                    masterNotes = masterNotes,
                    onPrepareSystemPicker = onPrepareSystemPicker,
                    onShowMessage = onShowMessage,
                    modifier = Modifier.fillMaxSize()
                )

                IqStudioTab.SMART_READING -> IqStudioSmartReadingTab(
                    subject = selectedSubject,
                    chapterFilter = selectedChapter,
                    masterNotes = masterNotes,
                    modifier = Modifier.fillMaxSize()
                )

                IqStudioTab.MEMORIZER -> IqStudioMemorizerTab(
                    subject = selectedSubject,
                    chapterFilter = selectedChapter,
                    masterNotes = masterNotes,
                    modifier = Modifier.fillMaxSize()
                )

                IqStudioTab.ASK_MENTOR -> IqStudioAskMentorTab(
                    subject = selectedSubject,
                    chapterFilter = selectedChapter,
                    masterNotes = masterNotes,
                    universalApiEnabled = universalApiEnabled,
                    universalApiKey = universalApiKey,
                    universalApiBaseUrl = universalApiBaseUrl,
                    universalApiModelName = universalApiModelName,
                    onPrepareSystemPicker = onPrepareSystemPicker,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
