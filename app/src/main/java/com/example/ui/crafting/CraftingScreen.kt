package com.example.ui.crafting

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ai.OnlineAiConfigState
import com.example.data.gguf.GgufManagerState
import com.example.model.CraftingAiEngine
import com.example.model.CraftingTab
import com.example.model.CraftingUiState
import com.example.model.GgufModelStatus
import com.example.model.WbbseSubject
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
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.WarmAmberContainer
import com.example.ui.theme.WarmAmberQuiz

@Composable
fun CraftingScreen(
    state: CraftingUiState,
    ggufState: GgufManagerState,
    onlineAiConfig: OnlineAiConfigState = OnlineAiConfigState(),
    onSelectEngine: (CraftingAiEngine) -> Unit,
    onSelectTab: (CraftingTab) -> Unit,
    onSelectCraftSubject: (WbbseSubject) -> Unit,
    onUpdateCraftQuestion: (String) -> Unit,
    onGenerateFormula: () -> Unit,
    onAttachHandwrittenPhoto: (Uri) -> Unit,
    onClearHandwrittenPhoto: () -> Unit,
    onEvaluateHandwrittenPhoto: () -> Unit,
    onSelectMergeSubject: (WbbseSubject) -> Unit,
    onUpdateMergeChapter: (String) -> Unit,
    onUpdateMergeQuestion: (Int, String) -> Unit,
    onGenerateMasterAnswer: () -> Unit,
    onOpenModelHub: () -> Unit,
    onExportPdf: (String, String, String, String) -> Unit,
    onPrepareSystemPicker: () -> Unit,
    onDismissError: () -> Unit,
    onShowToast: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = true) { onClose() }

    val isGgufLoaded = ggufState.status == GgufModelStatus.READY_LOADED && ggufState.activeMetadata != null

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
            // 1. Top Header with Back Arrow (←), Pixel Art Quill Icon, Mode Selector & 2 Tabs
            Surface(
                color = DarkSlateCard,
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("crafting_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = OffWhiteText
                            )
                        }
                        PixelArtToolIcon(
                            tool = PixelToolIcon.CRAFTING_QUILL,
                            contentDescription = "Crafting Quill",
                            size = 28.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ক্রাফটিং (Crafting)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = OffWhiteText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "বানিয়ে লেখার কৌশল, খাতা যাচাই ও অল-ইন-ওয়ান মাস্টার উত্তর",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmAmberQuiz,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Prominent Online / Offline AI Mode Selector Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CraftingAiEngine.entries.forEach { engine ->
                            val selected = state.selectedEngine == engine
                            val accent = if (engine == CraftingAiEngine.ONLINE) {
                                RoyalBlueStudy
                            } else {
                                EmeraldGreenProgress
                            }
                            val containerColor = if (selected) {
                                if (engine == CraftingAiEngine.ONLINE) RoyalBlueContainer else EmeraldGreenContainer
                            } else {
                                DarkSlateContainerLow
                            }

                            Surface(
                                onClick = { onSelectEngine(engine) },
                                shape = RoundedCornerShape(14.dp),
                                color = containerColor,
                                border = BorderStroke(
                                    width = if (selected) 1.8.dp else 1.dp,
                                    color = if (selected) accent else DarkSlateBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("crafting_engine_${engine.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Icon(
                                        imageVector = if (engine == CraftingAiEngine.ONLINE) {
                                            Icons.Rounded.Cloud
                                        } else {
                                            Icons.Rounded.OfflineBolt
                                        },
                                        contentDescription = engine.titleBn,
                                        tint = if (selected) accent else MutedSlateText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = engine.titleBn,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) OffWhiteText else MutedSlateText,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Online API Key Hint when Online AI is selected without a saved API key
                    if (state.selectedEngine == CraftingAiEngine.ONLINE && !onlineAiConfig.hasActiveApiKey) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WarmAmberContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, WarmAmberQuiz.copy(alpha = 0.70f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .testTag("crafting_missing_api_key_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 11.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = WarmAmberQuiz,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "অনলাইন AI ব্যবহার করতে 'মডেল' সেটিংসে Gemini / ChatGPT / Claude API Key সেভ করো।",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OffWhiteText,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    onClick = onOpenModelHub,
                                    shape = RoundedCornerShape(8.dp),
                                    color = WarmAmberQuiz,
                                    modifier = Modifier.testTag("crafting_set_api_key_btn")
                                ) {
                                    Text(
                                        text = "API Key দিন",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepNavyBackground,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Offline GGUF Model Status / Clear Bengali Hint when Offline AI is selected
                    if (state.selectedEngine == CraftingAiEngine.OFFLINE) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isGgufLoaded) {
                                EmeraldGreenContainer.copy(alpha = 0.55f)
                            } else {
                                WarmAmberContainer.copy(alpha = 0.65f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isGgufLoaded) EmeraldGreenProgress.copy(alpha = 0.55f) else WarmAmberQuiz.copy(alpha = 0.70f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .testTag("crafting_offline_gguf_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 11.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isGgufLoaded) Icons.Rounded.OfflineBolt else Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = if (isGgufLoaded) EmeraldGreenProgress else WarmAmberQuiz,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isGgufLoaded) {
                                        "অফলাইন Llama প্রস্তুত: ${ggufState.activeMetadata?.fileName}"
                                    } else {
                                        "কোনো অফলাইন .gguf মডেল এখনো লোড করা নেই। ইন্টারনেট ছাড়া চালাতে 'মডেল হাব' থেকে .gguf লোড করো অথবা 'অনলাইন AI' ব্যবহার করো।"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OffWhiteText,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!isGgufLoaded) {
                                    Surface(
                                        onClick = onOpenModelHub,
                                        shape = RoundedCornerShape(8.dp),
                                        color = WarmAmberQuiz,
                                        modifier = Modifier.testTag("crafting_load_gguf_btn")
                                    ) {
                                        Text(
                                            text = "লোড করো",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DeepNavyBackground,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Two Interactive Crafting Tabs below the Mode Selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CraftingTab.entries.forEach { tab ->
                            val selected = state.selectedTab == tab
                            val accent = if (tab == CraftingTab.ANSWER_CRAFTING) {
                                WarmAmberQuiz
                            } else {
                                RoyalBlueStudy
                            }
                            Surface(
                                onClick = { onSelectTab(tab) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) accent.copy(alpha = 0.22f) else DarkSlateContainerLow,
                                border = BorderStroke(
                                    width = if (selected) 1.6.dp else 1.dp,
                                    color = if (selected) accent else DarkSlateBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("crafting_tab_${tab.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    PixelArtToolIcon(
                                        tool = if (tab == CraftingTab.ANSWER_CRAFTING) {
                                            PixelToolIcon.CRAFTING_QUILL
                                        } else {
                                            PixelToolIcon.WRITING_STUDIO
                                        },
                                        contentDescription = tab.titleBn,
                                        size = 20.dp
                                    )
                                    Text(
                                        text = tab.titleBn,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (selected) accent else OffWhiteText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Inline Error Banner (transparently surfaces real Online/Offline errors)
            state.errorMessage?.let { err ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CoralRedContainer.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, CoralRedVvi.copy(alpha = 0.70f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("crafting_error_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = OffWhiteText,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.selectedEngine == CraftingAiEngine.OFFLINE) {
                            TextButton(
                                onClick = {
                                    onSelectEngine(CraftingAiEngine.ONLINE)
                                }
                            ) {
                                Text("অনলাইন AI", color = WarmAmberQuiz, fontWeight = FontWeight.Bold)
                            }
                        }
                        IconButton(onClick = onDismissError) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss error",
                                tint = OffWhiteText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 3. Active Tab Content
            when (state.selectedTab) {
                CraftingTab.ANSWER_CRAFTING -> AnswerCraftingTabContent(
                    state = state,
                    onSelectSubject = onSelectCraftSubject,
                    onUpdateQuestion = onUpdateCraftQuestion,
                    onGenerateFormula = onGenerateFormula,
                    onAttachHandwrittenPhoto = onAttachHandwrittenPhoto,
                    onClearHandwrittenPhoto = onClearHandwrittenPhoto,
                    onEvaluateHandwrittenPhoto = onEvaluateHandwrittenPhoto,
                    onPrepareSystemPicker = onPrepareSystemPicker,
                    onExportPdf = onExportPdf,
                    onShowToast = onShowToast,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )

                CraftingTab.ALL_IN_ONE_MERGER -> AllInOneMergerTabContent(
                    state = state,
                    onSelectSubject = onSelectMergeSubject,
                    onUpdateChapter = onUpdateMergeChapter,
                    onUpdateQuestion = onUpdateMergeQuestion,
                    onGenerateMasterAnswer = onGenerateMasterAnswer,
                    onExportPdf = onExportPdf,
                    onShowToast = onShowToast,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }
        }
    }
}
