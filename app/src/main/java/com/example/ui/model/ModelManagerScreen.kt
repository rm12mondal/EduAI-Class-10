package com.example.ui.model

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ai.ApiKeySlotInfo
import com.example.data.ai.ApiKeySlotStatus
import com.example.data.ai.OnlineAiConfigState
import com.example.data.ai.OnlineAiProvider
import com.example.data.gguf.GgufFileInspector
import com.example.model.AppBrandingUiState
import com.example.model.AppLockUiState
import com.example.model.DiscoveredGgufFile
import com.example.model.GgufFileMetadata
import com.example.model.GgufModelStatus
import com.example.model.InferenceMode
import com.example.model.LauncherDisguisePreset
import com.example.model.LlamaInferenceConfig
import com.example.model.TtsVoiceSettings
import com.example.ui.branding.BrandedAppLogoAvatar
import com.example.ui.branding.LocalAppBranding
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.SageOffline
import com.example.ui.theme.SageOfflineContainer
import com.example.viewmodel.EduAiUiState
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ModelManagerScreen(
    uiState: EduAiUiState,
    onlineAiConfig: OnlineAiConfigState = OnlineAiConfigState(),
    onSelectOnlineProvider: (OnlineAiProvider) -> Unit = {},
    onSelectApiKeySlot: (Int) -> Unit = {},
    onSaveAndVerifyApiKey: (OnlineAiProvider, String) -> Unit = { _, _ -> },
    onSaveAndVerifyApiKeySlot: (Int, OnlineAiProvider, String) -> Unit = { _, p, k ->
        onSaveAndVerifyApiKey(p, k)
    },
    onClearApiKey: (OnlineAiProvider) -> Unit = {},
    onClearApiKeySlot: (Int) -> Unit = {},
    onResetExhaustedApiKeys: () -> Unit = {},
    onSelectSlotModelOverride: (Int, String?) -> Unit = { _, _ -> },
    onRefreshSlotLiveModels: (Int) -> Unit = {},
    onImportGgufUri: (android.net.Uri) -> Unit,
    onScanModels: () -> Unit,
    onCreateDiagnosticGguf: () -> Unit,
    onLoadModel: (String) -> Unit,
    onUnloadModel: () -> Unit,
    onDeleteModel: (String) -> Unit,
    onToggleInferenceMode: (Boolean) -> Unit,
    onUpdateLlamaConfig: (LlamaInferenceConfig) -> Unit,
    onUpdateTtsVoiceSettings: (TtsVoiceSettings) -> Unit,
    onTestTtsVoice: (Boolean) -> Unit,
    onRefreshTtsVoices: () -> Unit,
    onClearChatHistory: () -> Unit,
    onDismissStatusBanner: () -> Unit,
    backupStatusMessage: String? = null,
    onExportBackupUri: (android.net.Uri) -> Unit = {},
    onImportBackupUri: (android.net.Uri) -> Unit = {},
    onDismissBackupStatus: () -> Unit = {},
    secretRecoveryKey: String = "",
    onOpenRecoveryKeyBackup: () -> Unit = {},
    brandingState: AppBrandingUiState = AppBrandingUiState(),
    appLockState: AppLockUiState = AppLockUiState(),
    onSelectLauncherDisguise: (LauncherDisguisePreset) -> Unit = {},
    onPrepareSystemPicker: () -> Unit = {},
    onPickCustomLogoUri: (android.net.Uri) -> Unit = {},
    onResetCustomLogo: () -> Unit = {},
    onSaveCustomAppTitle: (String) -> Unit = {},
    onResetCustomAppTitle: () -> Unit = {},
    onDismissBrandingStatus: () -> Unit = {},
    onEnableOrUpdateAppLockPin: (String, Boolean) -> Unit = { _, _ -> },
    onEnableExistingAppLock: () -> Unit = {},
    onDisableAppLockWithPinVerify: (String) -> Boolean = { false },
    onToggleBiometricUnlock: (Boolean) -> Unit = {},
    onTestLockNow: () -> Unit = {},
    onDismissAppLockStatus: () -> Unit = {},
    personalAssistantState: com.example.viewmodel.PersonalAiAssistantUiState = com.example.viewmodel.PersonalAiAssistantUiState(),
    onTogglePersonalAssistant: (Boolean) -> Unit = {},
    onUpdatePersonalAssistantName: (String) -> Unit = {},
    onImportPersonalAssistantModelUri: (android.net.Uri) -> Unit = {},
    onSelectPersonalAssistantVoiceGender: (com.example.viewmodel.PersonalAssistantVoiceGender) -> Unit = {},
    onClearPersonalAssistantMemory: () -> Unit = {},
    onDismissPersonalAssistantStatus: () -> Unit = {},
    onToggleFloatingAiHelp: (Boolean) -> Unit = {},
    onToggleFloatingRaj: (Boolean) -> Unit = {},
    onToggleFloatingD: (Boolean) -> Unit = {},
    onSaveUniversalApi: (Boolean, String, String, String) -> Unit = { _, _, _, _ -> },
    onTestUniversalApi: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Zero-permission Android Storage Access Framework (SAF) file picker
    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportGgufUri(uri)
        }
    }

    val createBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            onExportBackupUri(uri)
        }
    }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportBackupUri(uri)
        }
    }

    val ggufState = uiState.ggufState
    val isOnlineMode = uiState.inferenceMode == InferenceMode.ONLINE
    var showAdvancedGguf by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        com.example.data.ai.OnlineApiKeyStore.autoResetExpiredExhaustedSlots()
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
                .testTag("model_manager_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                val branding = LocalAppBranding.current
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BrandedAppLogoAvatar(
                        size = 46.dp,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (branding.isRebrandedOrDisguised) {
                                "${branding.effectiveTitle} • স্মার্ট সেটিংস"
                            } else {
                                stringResource(R.string.model_title)
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (branding.isRebrandedOrDisguised) {
                                "অ্যাপ প্রাইভেসি, লোগো, ডিসগাইজ, লক ও মডেল সেটিংস"
                            } else {
                                stringResource(R.string.model_subtitle)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Status Notification Banner
            item {
                AnimatedVisibility(visible = !ggufState.importStatusMessage.isNullOrBlank()) {
                    Surface(
                        color = SageOfflineContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SageOffline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = ggufState.importStatusMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = SageOffline,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onDismissStatusBanner,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss status",
                                    tint = SageOffline,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 1. Hybrid Switch + Multi-Provider API Key + Live Online AI Model Details Card
            item(key = "online_ai_setup_and_details_card") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OnlineCobalt.copy(alpha = 0.38f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Cloud,
                                    contentDescription = null,
                                    tint = OnlineCobalt,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column {
                                    Text(
                                        text = "হাইব্রিড ও অনলাইন AI সেটিংস",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isOnlineMode) {
                                            if (onlineAiConfig.hasActiveApiKey) {
                                                "অনলাইন AI সক্রিয় • ${onlineAiConfig.activeProviderBadge}"
                                            } else {
                                                "অনলাইন মোড চালু • নিচে API Key সেভ করো"
                                            }
                                        } else {
                                            "সম্পূর্ণ অফলাইন WBBSE + GGUF মোড সক্রিয়"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = isOnlineMode,
                                onCheckedChange = onToggleInferenceMode,
                                modifier = Modifier.testTag("settings_hybrid_switch")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // Multi-Key Failover Pool & Online AI API Key Setup (Key 1, Key 2, Key 3, Key 4)
                        var selectedEditingSlot by rememberSaveable(onlineAiConfig.activeSlotNumber) {
                            mutableStateOf(onlineAiConfig.activeSlotNumber.coerceIn(1, 4))
                        }
                        val currentSlotInfo = onlineAiConfig.keySlots.firstOrNull {
                            it.slotNumber == selectedEditingSlot
                        } ?: ApiKeySlotInfo(
                            slotNumber = selectedEditingSlot,
                            provider = onlineAiConfig.activeProvider,
                            hasKey = false,
                            maskedKey = "",
                            cachedModelId = "",
                            status = ApiKeySlotStatus.EMPTY
                        )
                        var apiKeyInput by remember(selectedEditingSlot) { mutableStateOf("") }
                        var showApiKeyPlain by remember { mutableStateOf(false) }
                        var preferredFallbackProvider by remember(selectedEditingSlot, currentSlotInfo.provider) {
                            mutableStateOf(currentSlotInfo.provider)
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("multi_provider_api_key_section")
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
                                    Icon(
                                        imageVector = Icons.Rounded.Key,
                                        contentDescription = null,
                                        tint = OnlineCobalt,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "৪টি API Key পুল ও অটো-ফেইলওভার রোটেশন",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Key 1–4 সেভ রাখলে লিমিট শেষ হলে স্বয়ংক্রিয়ভাবে পরের Key চালু হবে",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Surface(
                                    color = OnlineCobalt.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "${onlineAiConfig.availableKeysCount}/${onlineAiConfig.savedKeysCount.coerceAtLeast(1)} সক্রিয়",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnlineCobalt,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // 4 API Key Slots (Key 1, Key 2, Key 3, Key 4) Grid / Row
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("api_key_slots_grid")
                            ) {
                                val slotPairs = onlineAiConfig.keySlots.chunked(2)
                                slotPairs.forEach { rowSlots ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        rowSlots.forEach { slot ->
                                            ApiKeySlotCard(
                                                slot = slot,
                                                isEditingSelected = slot.slotNumber == selectedEditingSlot,
                                                onClick = {
                                                    selectedEditingSlot = slot.slotNumber
                                                    if (slot.hasKey) {
                                                        onSelectApiKeySlot(slot.slotNumber)
                                                    }
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("api_key_slot_card_${slot.slotNumber}")
                                            )
                                        }
                                    }
                                }
                            }

                            // Reset Exhausted Keys Button if any saved key hit 429/exhausted
                            if (onlineAiConfig.keySlots.any { it.hasKey && it.status == ApiKeySlotStatus.EXHAUSTED }) {
                                OutlinedButton(
                                    onClick = onResetExhaustedApiKeys,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("reset_exhausted_api_keys_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "সব লিমিট-শেষ (Exhausted) Key পুনরায় সক্রিয় করুন",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }

                            // Latest auto-rotation notice banner
                            onlineAiConfig.latestRotationNoticeBn?.let { rotationNotice ->
                                Surface(
                                    color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("api_key_rotation_notice_banner")
                                ) {
                                    Text(
                                        text = rotationNotice,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFFBBF24),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            // Provider selector chips for the currently selected slot (auto-detects on paste too)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(OnlineAiProvider.entries, key = { it.id }) { provider ->
                                    val selected = provider == preferredFallbackProvider
                                    val hasSavedKeyForProvider = onlineAiConfig.hasKeyFor(provider)
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            preferredFallbackProvider = provider
                                            onSelectOnlineProvider(provider)
                                        },
                                        label = {
                                            Text(
                                                text = if (hasSavedKeyForProvider) "${provider.chipLabel} ✓" else provider.chipLabel,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = OnlineCobalt.copy(alpha = 0.20f),
                                            selectedLabelColor = OnlineCobalt
                                        ),
                                        modifier = Modifier.testTag("ai_provider_chip_${provider.id}")
                                    )
                                }
                            }

                            if (currentSlotInfo.hasKey) {
                                val slotStatusColor = when (currentSlotInfo.status) {
                                    ApiKeySlotStatus.ACTIVE -> SageOffline
                                    ApiKeySlotStatus.READY -> OnlineCobalt
                                    ApiKeySlotStatus.EXHAUSTED -> MaterialTheme.colorScheme.error
                                    ApiKeySlotStatus.EMPTY -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                Surface(
                                    color = slotStatusColor.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, slotStatusColor.copy(alpha = 0.38f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = if (currentSlotInfo.status == ApiKeySlotStatus.EXHAUSTED) {
                                                    Icons.Rounded.ErrorOutline
                                                } else {
                                                    Icons.Rounded.CheckCircle
                                                },
                                                contentDescription = null,
                                                tint = slotStatusColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "${currentSlotInfo.slotLabel} (${currentSlotInfo.provider.displayName}): ${currentSlotInfo.maskedKey}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = slotStatusColor,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "স্ট্যাটাস: ${currentSlotInfo.status.badgeBn}" +
                                                        if (currentSlotInfo.lastStatusNoteBn.isNotBlank()) " • ${currentSlotInfo.lastStatusNoteBn}" else "",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            if (currentSlotInfo.status != ApiKeySlotStatus.ACTIVE) {
                                                TextButton(
                                                    onClick = { onSelectApiKeySlot(currentSlotInfo.slotNumber) },
                                                    modifier = Modifier.testTag("activate_api_key_slot_btn_${currentSlotInfo.slotNumber}")
                                                ) {
                                                    Text(
                                                        text = "সক্রিয় করুন",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = OnlineCobalt
                                                    )
                                                }
                                            }
                                            TextButton(
                                                onClick = {
                                                    apiKeyInput = ""
                                                    onClearApiKeySlot(currentSlotInfo.slotNumber)
                                                },
                                                modifier = Modifier.testTag("clear_online_api_key_btn")
                                            ) {
                                                Text(
                                                    text = "মুছুন",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                }

                                // Subtle Auto-Detected Active Model Status Badge + Live Model Selector Dropdown
                                var modelMenuExpanded by remember(currentSlotInfo.slotNumber) { mutableStateOf(false) }
                                val modelModeSuffix = if (currentSlotInfo.isAutoModelMode) "(Auto-Detected)" else "(Manual)"
                                val availableDropdownModels = remember(
                                    currentSlotInfo.discoveredModels,
                                    currentSlotInfo.cachedModelId,
                                    currentSlotInfo.manualModelOverride
                                ) {
                                    buildList {
                                        addAll(currentSlotInfo.discoveredModels)
                                        if (currentSlotInfo.cachedModelId.isNotBlank()) add(currentSlotInfo.cachedModelId)
                                        if (currentSlotInfo.manualModelOverride.isNotBlank()) add(currentSlotInfo.manualModelOverride)
                                    }.distinct()
                                }

                                Surface(
                                    color = OnlineCobalt.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, OnlineCobalt.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("active_model_auto_detect_badge")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                                Icon(
                                                    imageVector = Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = OnlineCobalt,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = "সক্রিয় মডেল: ${currentSlotInfo.resolvedModelLabel} $modelModeSuffix",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = OnlineCobalt,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            IconButton(
                                                onClick = { onRefreshSlotLiveModels(currentSlotInfo.slotNumber) },
                                                enabled = !onlineAiConfig.isRefreshingModels && !onlineAiConfig.isVerifying,
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .testTag("refresh_live_models_btn_${currentSlotInfo.slotNumber}")
                                            ) {
                                                if (onlineAiConfig.isRefreshingModels) {
                                                    CircularProgressIndicator(
                                                        strokeWidth = 2.dp,
                                                        color = OnlineCobalt,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Refresh,
                                                        contentDescription = "লাইভ মডেল তালিকা রিফ্রেশ করুন",
                                                        tint = OnlineCobalt,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.surface,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { modelMenuExpanded = true }
                                                    .testTag("online_model_selector_dropdown_${currentSlotInfo.slotNumber}")
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = if (currentSlotInfo.isAutoModelMode) {
                                                            "Auto (সবচেয়ে নতুন ও ফাস্ট মডেল)"
                                                        } else {
                                                            currentSlotInfo.manualModelOverride
                                                        },
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Medium,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Rounded.ArrowDropDown,
                                                        contentDescription = "মডেল নির্বাচন করুন",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            DropdownMenu(
                                                expanded = modelMenuExpanded,
                                                onDismissRequest = { modelMenuExpanded = false }
                                            ) {
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = if (currentSlotInfo.isAutoModelMode) {
                                                                "✓ Auto (সবচেয়ে নতুন ও ফাস্ট মডেল)"
                                                            } else {
                                                                "Auto (সবচেয়ে নতুন ও ফাস্ট মডেল)"
                                                            },
                                                            fontWeight = if (currentSlotInfo.isAutoModelMode) FontWeight.Bold else FontWeight.Normal,
                                                            color = if (currentSlotInfo.isAutoModelMode) OnlineCobalt else MaterialTheme.colorScheme.onSurface
                                                        )
                                                    },
                                                    onClick = {
                                                        modelMenuExpanded = false
                                                        onSelectSlotModelOverride(currentSlotInfo.slotNumber, null)
                                                    }
                                                )
                                                if (availableDropdownModels.isNotEmpty()) {
                                                    HorizontalDivider()
                                                    availableDropdownModels.forEach { liveModelId ->
                                                        val isSelected = !currentSlotInfo.isAutoModelMode &&
                                                            currentSlotInfo.manualModelOverride == liveModelId
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text(
                                                                    text = if (isSelected) "✓ $liveModelId" else liveModelId,
                                                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                                    color = if (isSelected) OnlineCobalt else MaterialTheme.colorScheme.onSurface
                                                                )
                                                            },
                                                            onClick = {
                                                                modelMenuExpanded = false
                                                                onSelectSlotModelOverride(currentSlotInfo.slotNumber, liveModelId)
                                                            }
                                                        )
                                                    }
                                                }
                                                HorizontalDivider()
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = "🔄 লাইভ API থেকে সব মডেল রিফ্রেশ করুন",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = OnlineCobalt
                                                        )
                                                    },
                                                    onClick = {
                                                        modelMenuExpanded = false
                                                        onRefreshSlotLiveModels(currentSlotInfo.slotNumber)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            val detectedInputProvider = remember(apiKeyInput) {
                                OnlineAiProvider.detectFromApiKey(apiKeyInput)
                            }

                            OutlinedTextField(
                                value = apiKeyInput,
                                onValueChange = { apiKeyInput = it },
                                singleLine = true,
                                label = {
                                    Text(
                                        text = "${currentSlotInfo.slotLabel}-এ API Key দিন (Gemini / ChatGPT / Claude / OpenRouter)",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                placeholder = {
                                    Text(
                                        text = "${currentSlotInfo.slotLabel} • ${preferredFallbackProvider.chipLabel} (${preferredFallbackProvider.placeholderHint})",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily)
                                    )
                                },
                                supportingText = if (detectedInputProvider != null) {
                                    {
                                        Text(
                                            text = "অটো-ডিটেক্ট (${currentSlotInfo.slotLabel}): ${detectedInputProvider.chipLabel} Key শনাক্ত হয়েছে ✓",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnlineCobalt
                                        )
                                    }
                                } else {
                                    null
                                },
                                visualTransformation = if (showApiKeyPlain) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { showApiKeyPlain = !showApiKeyPlain },
                                        modifier = Modifier.testTag("toggle_api_key_visibility_btn")
                                    ) {
                                        Icon(
                                            imageVector = if (showApiKeyPlain) {
                                                Icons.Rounded.VisibilityOff
                                            } else {
                                                Icons.Rounded.Visibility
                                            },
                                            contentDescription = if (showApiKeyPlain) "Hide API Key" else "Show API Key"
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("online_api_key_input")
                            )

                            Button(
                                onClick = {
                                    val targetProvider = detectedInputProvider ?: preferredFallbackProvider
                                    onSaveAndVerifyApiKeySlot(
                                        selectedEditingSlot,
                                        targetProvider,
                                        apiKeyInput
                                    )
                                },
                                enabled = !onlineAiConfig.isVerifying && apiKeyInput.isNotBlank(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("save_verify_api_key_btn")
                            ) {
                                if (onlineAiConfig.isVerifying) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("${currentSlotInfo.slotLabel} যাচাই করা হচ্ছে...")
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("${currentSlotInfo.slotLabel}-এ সেভ ও যাচাই করুন")
                                }
                            }

                            onlineAiConfig.verificationMessage?.let { statusMsg ->
                                val isOk = onlineAiConfig.verificationSucceeded == true
                                val isErr = onlineAiConfig.verificationSucceeded == false
                                Surface(
                                    color = when {
                                        isOk -> SageOfflineContainer
                                        isErr -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("api_key_verification_status")
                                ) {
                                    Text(
                                        text = statusMsg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = when {
                                            isOk -> SageOffline
                                            isErr -> MaterialTheme.colorScheme.onErrorContainer
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            // Real-Time Online AI Model Info Card right below API Key box
                            OnlineAiModelInfoCard(
                                onlineAiConfig = onlineAiConfig,
                                isOnlineMode = isOnlineMode,
                                isDeviceOnline = uiState.isDeviceOnline
                            )

                            Text(
                                text = "🔒 অটো-ফেইলওভার ও WBBSE গার্ডরেল সক্রিয়: সক্রিয় Key-এর লিমিট (429) শেষ হলে স্বয়ংক্রিয়ভাবে পরের সেভ করা Key চালু হবে; সব Key ব্যর্থ হলে অফলাইন ইঞ্জিন উত্তর দেবে।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 2. Offline Model Info Card ("অফলাইন মডেলের বিস্তারিত তথ্য")
            item(key = "offline_model_info_card") {
                val activeMeta = ggufState.activeMetadata
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, SageOffline.copy(alpha = 0.40f)),
                    modifier = Modifier.testTag("offline_model_info_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Memory,
                                contentDescription = null,
                                tint = SageOffline,
                                modifier = Modifier.size(24.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "অফলাইন মডেলের বিস্তারিত তথ্য",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Offline Model Info • ইন্টারনেট ছাড়াই ১০০% লোকাল",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ModelStatusChip(status = ggufState.status)
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ModelSpecRow(
                                    label = "সক্রিয় মডেল",
                                    value = activeMeta?.fileName ?: "বিল্ট-ইন WBBSE অফলাইন স্টাডি ইঞ্জিন"
                                )
                                ModelSpecRow(
                                    label = "ফরম্যাট ও কোয়ান্টাইজেশন",
                                    value = activeMeta?.quantizationHint?.ifBlank { null } ?: "GGUF - INT4 / Q4_K_M"
                                )
                                ModelSpecRow(
                                    label = "ফাইল সাইজ",
                                    value = activeMeta?.let { formatByteSize(it.fileSizeBytes) }
                                        ?: "~৩০ MB (হালকা বিল্ট-ইন • ১–২ GB GGUF সাপোর্ট)"
                                )
                                ModelSpecRow(
                                    label = "টোকেন লিমিট",
                                    value = "${formatContextTokens(uiState.llamaConfig.contextLength)} Tokens Context Window"
                                )
                                ModelSpecRow(
                                    label = "সাপোর্টেড ভাষা",
                                    value = "বাংলা ও ইংরেজি — ১০০% অফলাইন"
                                )
                            }
                        }

                        if (ggufState.isImporting) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                LinearProgressIndicator(
                                    progress = { ggufState.importProgress.coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "ইম্পোর্ট চলছে: ${(ggufState.importProgress * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onPrepareSystemPicker()
                                openDocumentLauncher.launch(arrayOf("*/*"))
                            },
                            enabled = !ggufState.isImporting,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("import_gguf_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FileUpload,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.model_import_button))
                        }
                    }
                }
            }

            // 2B. Optional Personal AI Assistant Module (Non-Destructive Toggle & Persistence)
            item(key = "personal_ai_assistant_card") {
                PersonalAiAssistantSettingsCard(
                    state = personalAssistantState,
                    onToggleEnabled = onTogglePersonalAssistant,
                    onUpdateAssistantName = onUpdatePersonalAssistantName,
                    onImportModelUri = onImportPersonalAssistantModelUri,
                    onPrepareSystemPicker = onPrepareSystemPicker,
                    onSelectVoiceGender = onSelectPersonalAssistantVoiceGender,
                    onClearChatMemory = onClearPersonalAssistantMemory,
                    onDismissStatus = onDismissPersonalAssistantStatus
                )
            }

            // 3. Collapsible "অ্যাডভান্সড GGUF সেটিংস" (Collapsed by default)
            item(key = "advanced_gguf_collapsible_card") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAdvancedGguf = !showAdvancedGguf }
                                .minimumInteractiveComponentSize()
                                .testTag("advanced_gguf_settings_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column {
                                    Text(
                                        text = "অ্যাডভান্সড GGUF সেটিংস",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "ফোল্ডার স্ক্যান, GGUF চেক, বাইনারি ইন্সপেক্টর ও ইনফারেন্স স্লাইডার",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (showAdvancedGguf) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (showAdvancedGguf) "বন্ধ করো" else "খোলো",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(visible = showAdvancedGguf) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = onScanModels,
                                        enabled = !ggufState.isImporting,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("scan_gguf_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.model_scan_button),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = onCreateDiagnosticGguf,
                                        enabled = !ggufState.isImporting,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("create_diagnostic_gguf_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Science,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.model_test_gguf_button),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.FolderOpen,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "লোকাল মডেল ফোল্ডার (Target: ${GgufFileInspector.TARGET_MODEL_FILENAME})",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "Internal: ${ggufState.internalModelsDirPath}\nExternal: ${ggufState.externalModelsDirPath}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (ggufState.isNativeLlamaEngineBundled) {
                                                "Native JNI Runtime (libllama_jni.so): Active"
                                            } else {
                                                "Runtime: GGUF Binary Inspector + WBBSE RAG Engine (JNI bridge ready)"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                ggufState.activeMetadata?.let { meta ->
                                    GgufBinaryInspectorCard(
                                        metadata = meta,
                                        onUnload = onUnloadModel
                                    )
                                }

                                if (ggufState.discoveredFiles.isNotEmpty()) {
                                    Text(
                                        text = "পাওয়া গেছে (${ggufState.discoveredFiles.size}টি .gguf ফাইল)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ggufState.discoveredFiles.forEach { file ->
                                            DiscoveredModelRow(
                                                file = file,
                                                onLoad = { onLoadModel(file.absolutePath) },
                                                onDelete = { onDeleteModel(file.absolutePath) }
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                val cfg = uiState.llamaConfig
                                SliderSettingRow(
                                    label = "Context Window (n_ctx)",
                                    valueText = "${cfg.contextLength} tokens",
                                    value = cfg.contextLength.toFloat(),
                                    valueRange = 512f..4096f,
                                    steps = 6,
                                    onValueChange = {
                                        val snapped = ((it / 512f).roundToInt() * 512).coerceIn(512, 4096)
                                        onUpdateLlamaConfig(cfg.copy(contextLength = snapped))
                                    }
                                )

                                SliderSettingRow(
                                    label = "Temperature",
                                    valueText = String.format(Locale.US, "%.2f", cfg.temperature),
                                    value = cfg.temperature,
                                    valueRange = 0.1f..1.0f,
                                    steps = 8,
                                    onValueChange = {
                                        onUpdateLlamaConfig(cfg.copy(temperature = it))
                                    }
                                )

                                SliderSettingRow(
                                    label = "CPU Threads (n_threads)",
                                    valueText = "${cfg.cpuThreads} cores",
                                    value = cfg.cpuThreads.toFloat(),
                                    valueRange = 1f..8f,
                                    steps = 6,
                                    onValueChange = {
                                        onUpdateLlamaConfig(cfg.copy(cpuThreads = it.roundToInt().coerceIn(1, 8)))
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 4. Voice & Speech Settings Card (Bengali bn-IN & English en-US TTS)
            item(key = "voice_speech_settings_card") {
                VoiceSpeechSettingsCard(
                    ttsState = uiState.ttsState,
                    voiceSettings = uiState.ttsVoiceSettings,
                    onUpdateSettings = onUpdateTtsVoiceSettings,
                    onTestVoice = onTestTtsVoice,
                    onRefreshVoices = onRefreshTtsVoices
                )
            }

            // 5. Strict App Lock Security (4-Digit PIN + Fingerprint / Face Biometric)
            item(key = "settings_app_lock_item") {
                AppLockSecuritySettingsCard(
                    lockState = appLockState,
                    onEnableOrUpdatePin = onEnableOrUpdateAppLockPin,
                    onEnableExistingPin = onEnableExistingAppLock,
                    onDisableWithPinVerify = onDisableAppLockWithPinVerify,
                    onToggleBiometric = onToggleBiometricUnlock,
                    onTestLockNow = onTestLockNow,
                    onDismissStatus = onDismissAppLockStatus
                )
            }

            // 6. Home Screen Launcher Icon & Name Disguise (5 Activity-Alias Presets)
            item(key = "settings_launcher_disguise_item") {
                LauncherDisguiseSettingsCard(
                    brandingState = brandingState,
                    onSelectPreset = onSelectLauncherDisguise,
                    onDismissStatus = onDismissBrandingStatus
                )
            }

            // 7. Complete In-App Logo & Name Replacement (Gallery Logo + Custom App Title)
            item(key = "settings_full_rebranding_item") {
                FullAppRebrandingSettingsCard(
                    brandingState = brandingState,
                    onPrepareSystemPicker = onPrepareSystemPicker,
                    onPickCustomLogoUri = onPickCustomLogoUri,
                    onResetCustomLogo = onResetCustomLogo,
                    onSaveCustomAppTitle = onSaveCustomAppTitle,
                    onResetCustomAppTitle = onResetCustomAppTitle
                )
            }

            // 5. Local Room Storage Summary & Maintenance
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "অফলাইন ডেটাবেস স্থিতি (Room SQLite)",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Text(
                            text = "• WBBSE ক্লাস ১০ মাস্টার ডেটা: ৭টি বিষয়, ${uiState.masterNotes.size}টি নোট\n• সংরক্ষিত চ্যাট বার্তা: ${uiState.chatMessages.size}টি",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedButton(
                            onClick = onClearChatHistory,
                            enabled = uiState.chatMessages.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("settings_clear_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.model_clear_chat))
                        }
                    }
                }
            }

            // 6. Secret Recovery Key & Dual Encrypted Backup (.edukey — Local Storage + Google Drive)
            item(key = "secret_recovery_key_backup_card") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, Color(0xFF0F766E).copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF0F766E).copy(alpha = 0.14f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Key,
                                        contentDescription = null,
                                        tint = Color(0xFF0F766E),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🔑 রিকভারি কী ও ব্যাকআপ (.edukey)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "সব চ্যাট, রিপোর্ট কার্ড, স্কোর ও নোট AES-256 এনক্রিপ্টেড ফোনে ও Google Drive-এ সেভ করুন",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (secretRecoveryKey.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF064E3B).copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, Color(0xFF0F766E).copy(alpha = 0.30f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "তোমার চাবি:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = secretRecoveryKey,
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF0F766E)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onOpenRecoveryKeyBackup,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0F766E),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("settings_open_recovery_key_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "🔑 রিকভারি কী, Google Drive ব্যাকআপ ও রিস্টোর খুলুন",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 7. Offline Study Progress Backup & Restore (EduAI_Backup.json via SAF)
            item(key = "progress_backup_restore_card") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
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
                                imageVector = Icons.Rounded.Backup,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "প্রোগ্রেস ব্যাকআপ ও রিস্টোর (১০০% অফলাইন)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "EduAI_Backup.json • পরীক্ষার স্কোর, টপার সেট, ভুলের খাতা, ব্রহ্মাস্ত্রম, রিভিশন ও স্ট্রিক",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (!backupStatusMessage.isNullOrBlank()) {
                            Surface(
                                color = SageOfflineContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = backupStatusMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SageOffline,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = onDismissBackupStatus,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = SageOffline, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onPrepareSystemPicker()
                                    createBackupLauncher.launch("EduAI_Backup.json")
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("backup_export_btn")
                            ) {
                                Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ব্যাকআপ সেভ", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    onPrepareSystemPicker()
                                    restoreBackupLauncher.launch(arrayOf("application/json", "*/*"))
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("backup_restore_btn")
                            ) {
                                Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("রিস্টোর করুন", maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Floating Assistants Control Card
            item(key = "floating_assistants_control_card") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OnlineCobalt.copy(alpha = 0.38f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("floating_assistants_settings_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = OnlineCobalt,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = "ভাসমান কুইক বাটন কন্ট্রোল (Floating Assistants)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "যেকোনো স্ক্রিন থেকে দ্রুত AI হেল্প, Raj মেন্টর ও D ডায়াগ্রাম",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "✨ AI হেল্প বাটন",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "ডান পাশে ইম্যারা্ল্ড গ্লোসহ কুইক AI হেল্প বাটন দেখাও",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = uiState.showFloatingAiHelp,
                                onCheckedChange = onToggleFloatingAiHelp,
                                modifier = Modifier.testTag("switch_floating_ai_help")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "👑 Raj মেন্টর বাটন",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "ডান পাশে ওয়ার্ম গোল্ডেন Raj টেক্সটবুক মেন্টর বাটন দেখাও",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = uiState.showFloatingRaj,
                                onCheckedChange = onToggleFloatingRaj,
                                modifier = Modifier.testTag("switch_floating_raj")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🔵 D অ্যাকশন হাব বাটন",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "ডান পাশে রয়াল ব্লু D সংজ্ঞা ও ২ডি ডায়াগ্রাম হাব বাটন দেখাও",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = uiState.showFloatingD,
                                onCheckedChange = onToggleFloatingD,
                                modifier = Modifier.testTag("switch_floating_d")
                            )
                        }
                    }
                }
            }

            // 1b. Universal All-Rounder API Engine Card
            item(key = "universal_all_rounder_api_card") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, OnlineCobalt.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("universal_all_rounder_api_card")
                ) {
                    var universalEnabled by rememberSaveable { mutableStateOf(uiState.universalApiEnabled) }
                    var universalKeyInput by rememberSaveable { mutableStateOf(uiState.universalApiKey) }
                    var universalBaseUrlInput by rememberSaveable { mutableStateOf(uiState.universalApiBaseUrl) }
                    var universalModelNameInput by rememberSaveable { mutableStateOf(uiState.universalApiModelName) }
                    var showUniversalKey by remember { mutableStateOf(false) }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeveloperBoard,
                                    contentDescription = null,
                                    tint = OnlineCobalt,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column {
                                    Text(
                                        text = "অলরাউন্ডার API (Universal All-Rounder API)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "যেকোনো OpenAI-compatible বা কাস্টম Base URL মডেল ব্যবহার করুন",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = universalEnabled,
                                onCheckedChange = { en ->
                                    universalEnabled = en
                                    onSaveUniversalApi(en, universalKeyInput, universalBaseUrlInput, universalModelNameInput)
                                },
                                modifier = Modifier.testTag("switch_universal_api_enabled")
                            )
                        }

                        if (universalEnabled) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            OutlinedTextField(
                                value = universalBaseUrlInput,
                                onValueChange = {
                                    universalBaseUrlInput = it
                                    onSaveUniversalApi(universalEnabled, universalKeyInput, it, universalModelNameInput)
                                },
                                label = { Text("Base URL (যেমন: https://api.openai.com/v1)") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("universal_api_base_url_input")
                            )

                            OutlinedTextField(
                                value = universalKeyInput,
                                onValueChange = {
                                    universalKeyInput = it
                                    onSaveUniversalApi(universalEnabled, it, universalBaseUrlInput, universalModelNameInput)
                                },
                                label = { Text("API Key / Bearer Token") },
                                singleLine = true,
                                visualTransformation = if (showUniversalKey) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showUniversalKey = !showUniversalKey }) {
                                        Icon(
                                            imageVector = if (showUniversalKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = "Toggle visibility"
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("universal_api_key_input")
                            )

                            OutlinedTextField(
                                value = universalModelNameInput,
                                onValueChange = {
                                    universalModelNameInput = it
                                    onSaveUniversalApi(universalEnabled, universalKeyInput, universalBaseUrlInput, it)
                                },
                                label = { Text("মডেল নাম (যেমন: gpt-4o, claude-3-5-sonnet বা ফাঁকা রাখলে auto-discovery)") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("universal_api_model_name_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onTestUniversalApi,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("test_universal_api_btn")
                                ) {
                                    Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("টেস্ট সংযোগ ও /models আবিষ্কার")
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun ModelStatusChip(status: GgufModelStatus) {
    val (label, bg, fg) = when (status) {
        GgufModelStatus.READY_LOADED -> Triple("READY", SageOfflineContainer, SageOffline)
        GgufModelStatus.VALIDATING -> Triple("CHECKING", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
        GgufModelStatus.CORRUPT_OR_INVALID -> Triple("INVALID", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.error)
        GgufModelStatus.NOT_FOUND -> Triple("NOT LOADED", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun GgufBinaryInspectorCard(
    metadata: GgufFileMetadata,
    onUnload: () -> Unit
) {
    val accent = if (metadata.isValidMagic) SageOffline else MaterialTheme.colorScheme.error
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gguf_inspector_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (metadata.isValidMagic) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = accent
                    )
                    Text(
                        text = "GGUF বাইনারি হেডার ইন্সপেক্টর",
                        style = MaterialTheme.typography.titleMedium,
                        color = accent
                    )
                }

                TextButton(onClick = onUnload) {
                    Text(stringResource(R.string.model_unload_button))
                }
            }

            Text(
                text = metadata.validationMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MetadataLine("File", metadata.fileName)
                    MetadataLine("Size", formatByteSize(metadata.fileSizeBytes))
                    MetadataLine("Magic / Ver", if (metadata.isValidMagic) "GGUF v${metadata.ggufVersion}" else "Invalid")
                    MetadataLine("Architecture", metadata.architecture)
                    MetadataLine("Model Name", metadata.modelName)
                    MetadataLine("Quantization", metadata.quantizationHint)
                    MetadataLine("Tensors / KV", "${metadata.tensorCount} tensors • ${metadata.metadataKvCount} KV pairs")
                    MetadataLine("Context Len", "${metadata.contextLength} tokens")
                }
            }
        }
    }
}

@Composable
private fun MetadataLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DiscoveredModelRow(
    file: DiscoveredGgufFile,
    onLoad: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (file.isLoaded) SageOffline else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.DeveloperBoard,
                contentDescription = null,
                tint = if (file.isLoaded) SageOffline else OnlineCobalt
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.fileName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatByteSize(file.sizeBytes) + if (file.isLoaded) " • সক্রিয়" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!file.isLoaded) {
                FilledTonalButton(
                    onClick = onLoad,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(stringResource(R.string.model_load_button), style = MaterialTheme.typography.labelMedium)
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.model_delete_button),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun SliderSettingRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps
        )
    }
}

private fun formatByteSize(bytes: Long): String {
    return when {
        bytes >= 1_073_741_824L -> String.format(Locale.US, "%.2f GB", bytes / 1_073_741_824.0)
        bytes >= 1_048_576L -> String.format(Locale.US, "%.1f MB", bytes / 1_048_576.0)
        bytes >= 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        else -> "$bytes B"
    }
}

private fun formatContextTokens(tokens: Int): String {
    return String.format(Locale.US, "%,d", tokens)
}

@Composable
private fun OnlineAiModelInfoCard(
    onlineAiConfig: OnlineAiConfigState,
    isOnlineMode: Boolean,
    isDeviceOnline: Boolean
) {
    val provider = onlineAiConfig.activeProvider
    val resolvedModel = onlineAiConfig.activeModelId
    val providerTitle = when (provider) {
        OnlineAiProvider.GEMINI -> "Google Gemini • $resolvedModel"
        OnlineAiProvider.OPENAI -> "OpenAI ChatGPT • $resolvedModel"
        OnlineAiProvider.CLAUDE -> "Anthropic Claude • $resolvedModel"
        OnlineAiProvider.OPENROUTER -> "OpenRouter Universal • $resolvedModel"
    }
    val tokenLimitText = when (provider) {
        OnlineAiProvider.GEMINI -> "ইনপুট: ১০ লক্ষ+ (1M) টোকেন • আউটপুট: ৬৫,৫৩৬ টোকেন"
        OnlineAiProvider.OPENAI -> "ইনপুট: ১,২৮,০০০+ টোকেন • আউটপুট: ১৬,৩৮৪ টোকেন"
        OnlineAiProvider.CLAUDE -> "ইনপুট: ২,০০,০০০ টোকেন • আউটপুট: ৮,১৯২ টোকেন"
        OnlineAiProvider.OPENROUTER -> "নির্বাচিত লাইভ মডেল অনুযায়ী (১২৮K–১M টোকেন)"
    }
    val dailyQuotaText = when (provider) {
        OnlineAiProvider.GEMINI -> "~২৫০–১,৫০০ রিকোয়েস্ট/দিন (ফ্রি টিয়ার) + অটো-ফ্যালব্যাক"
        OnlineAiProvider.OPENAI -> "OpenAI API ক্রেডিট / টিয়ার অনুযায়ী"
        OnlineAiProvider.CLAUDE -> "Anthropic API ক্রেডিট / টিয়ার অনুযায়ী"
        OnlineAiProvider.OPENROUTER -> "OpenRouter ফ্রি/পেইড ক্রেডিট ও অটো-রুট অনুযায়ী"
    }
    val statusText = when {
        !onlineAiConfig.hasActiveApiKey -> "API Key সেট করা নেই"
        !isDeviceOnline -> "ইন্টারনেট সংযোগ বিচ্ছিন্ন"
        isOnlineMode -> "সংযুক্ত ও সক্রিয় ✓"
        else -> "API Key প্রস্তুত (অফলাইন মোডে আছে)"
    }
    val statusColor = when {
        onlineAiConfig.hasActiveApiKey && isDeviceOnline && isOnlineMode -> SageOffline
        onlineAiConfig.hasActiveApiKey -> OnlineCobalt
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = OnlineCobalt.copy(alpha = 0.08f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, OnlineCobalt.copy(alpha = 0.30f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("online_ai_model_info_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "অনলাইন AI মডেলের বিস্তারিত তথ্য",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = OnlineCobalt
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            ModelSpecRow(label = "প্রোভাইডার ও মডেল", value = "Key ${onlineAiConfig.activeSlotNumber} • $providerTitle")
            ModelSpecRow(
                label = "৪-Key ফেইলওভার পুল",
                value = "সেভ করা: ${onlineAiConfig.savedKeysCount}/4 • সক্রিয়/প্রস্তুত: ${onlineAiConfig.availableKeysCount}টি Key"
            )
            ModelSpecRow(label = "টোকেন লিমিট", value = tokenLimitText)
            ModelSpecRow(label = "দৈনিক লিমিট / কোটা", value = dailyQuotaText)
            ModelSpecRow(label = "সক্ষমতা", value = "বাংলা, ইংরেজি • টেক্সট + খাতার ছবি Vision")
        }
    }
}

@Composable
private fun ApiKeySlotCard(
    slot: ApiKeySlotInfo,
    isEditingSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeColor = when (slot.status) {
        ApiKeySlotStatus.ACTIVE -> SageOffline
        ApiKeySlotStatus.READY -> OnlineCobalt
        ApiKeySlotStatus.EXHAUSTED -> MaterialTheme.colorScheme.error
        ApiKeySlotStatus.EMPTY -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val borderColor = when {
        isEditingSelected -> OnlineCobalt
        slot.status == ApiKeySlotStatus.ACTIVE -> SageOffline.copy(alpha = 0.65f)
        slot.status == ApiKeySlotStatus.EXHAUSTED -> MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val containerColor = when {
        isEditingSelected -> OnlineCobalt.copy(alpha = 0.12f)
        slot.status == ApiKeySlotStatus.ACTIVE -> SageOfflineContainer.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (isEditingSelected) 1.5.dp else 1.dp, borderColor),
        modifier = modifier
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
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
                Text(
                    text = slot.slotLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = badgeColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = when (slot.status) {
                            ApiKeySlotStatus.ACTIVE -> "সক্রিয়"
                            ApiKeySlotStatus.READY -> "প্রস্তুত"
                            ApiKeySlotStatus.EXHAUSTED -> "লিমিট শেষ"
                            ApiKeySlotStatus.EMPTY -> "খালি"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = if (slot.hasKey) {
                    "${slot.provider.displayName} • ${slot.maskedKey}"
                } else {
                    "Key যোগ করতে ট্যাপ করুন"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (slot.hasKey) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ModelSpecRow(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

