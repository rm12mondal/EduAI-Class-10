package com.example.ui.model

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.SageOffline
import com.example.ui.theme.SageOfflineContainer
import com.example.viewmodel.PersonalAiAssistantUiState
import com.example.viewmodel.PersonalAssistantVoiceGender
import kotlin.math.roundToInt

/**
 * Smart Settings Card for the optional, persistent Personal AI Assistant module:
 * - Non-destructive toggle switch: "পার্সোনাল AI অ্যাসিস্ট্যান্ট (ঐচ্ছিক)" (default OFF).
 * - Turning it OFF only hides the floating button without deleting the saved model file,
 *   custom name, voice preference, or chat memory.
 * - When toggled ON, reveals:
 *   1. অ্যাসিস্ট্যান্টের নাম (Assistant Name)
 *   2. মডেল আপলোড (৫০–৮০ MB অফলাইন মডেল) (.gguf / .bin) + "মডেল পরিবর্তন করুন"
 *   3. কণ্ঠস্বর নির্বাচন (Choose Voice): ছেলে (Male) / মেয়ে (Female)
 *   4. মেমোরি ম্যানেজমেন্ট: "চ্যাট মেমোরি মুছুন"
 */
@Composable
fun PersonalAiAssistantSettingsCard(
    state: PersonalAiAssistantUiState,
    onToggleEnabled: (Boolean) -> Unit,
    onUpdateAssistantName: (String) -> Unit,
    onImportModelUri: (Uri) -> Unit,
    onSelectVoiceGender: (PersonalAssistantVoiceGender) -> Unit,
    onClearChatMemory: () -> Unit,
    onDismissStatus: () -> Unit,
    onPrepareSystemPicker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val modelPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportModelUri(uri)
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (state.isEnabled) OnlineCobalt.copy(alpha = 0.50f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("personal_ai_assistant_settings_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row + Non-Destructive Toggle Switch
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
                    Icon(
                        imageVector = Icons.Rounded.SmartToy,
                        contentDescription = null,
                        tint = if (state.isEnabled) OnlineCobalt else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "পার্সোনাল AI অ্যাসিস্ট্যান্ট (ঐচ্ছিক)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (state.isEnabled) {
                                if (state.hasLoadedModel) {
                                    "সক্রিয় • '${state.effectiveAssistantName}' ফ্লোটিং বাটন পর্দায় চালু আছে (${state.formattedModelSize})"
                                } else {
                                    "সক্রিয় • '${state.effectiveAssistantName}' ফ্লোটিং বাটন পর্দায় চালু আছে (নিচে অফলাইন মডেল আপলোড করুন)"
                                }
                            } else {
                                "বন্ধ করলে শুধু বাটন লুকাবে; মডেল, নাম ও চ্যাট মেমোরি সংরক্ষিত থাকবে"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Switch(
                    checked = state.isEnabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("personal_ai_assistant_toggle_switch")
                )
            }

            // Status Banner (shown when toggled or when model/memory updates)
            AnimatedVisibility(visible = !state.statusMessage.isNullOrBlank()) {
                Surface(
                    color = SageOfflineContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SageOffline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.statusMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = SageOffline,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismissStatus,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss",
                                tint = SageOffline,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Reveal 4 Controls when toggled ON
            AnimatedVisibility(visible = state.isEnabled) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // 1. অ্যাসিস্ট্যান্টের নাম (Assistant Name)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "১. অ্যাসিস্ট্যান্টের নাম (Assistant Name)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = state.assistantName,
                            onValueChange = onUpdateAssistantName,
                            singleLine = true,
                            label = {
                                Text("কাস্টম নাম লিখুন (ডিফল্ট: AI)")
                            },
                            placeholder = {
                                Text("AI")
                            },
                            supportingText = {
                                Text(
                                    text = "ফ্লোটিং বাটন ও মিনি-চ্যাট হেডারে '${state.effectiveAssistantName}' নাম দেখাবে",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnlineCobalt
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("personal_ai_name_input")
                        )
                    }

                    // 2. মডেল আপলোড (সর্বোচ্চ ৫০০ MB অফলাইন মডেল) (.gguf / .bin)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "২. মডেল আপলোড (সর্বোচ্চ ৫০০ MB অফলাইন মডেল)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                color = if (state.hasLoadedModel) {
                                    SageOfflineContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (state.hasLoadedModel) {
                                        "লোডেড ✓ (${state.formattedModelSize})"
                                    } else {
                                        "সর্বোচ্চ ৫০০ MB (.gguf / .bin)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (state.hasLoadedModel) {
                                        SageOffline
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "৩৫৫ MB Qwen2.5 বা সর্বোচ্চ ৫০০ MB পর্যন্ত লোকাল .gguf / .bin অফলাইন মডেল সাপোর্টেড (স্মার্ট হাইব্রিড ইঞ্জিন + WBBSE পাঠ্যবই JSON ডেটাবেস)।",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (state.hasLoadedModel) {
                            Surface(
                                color = SageOfflineContainer.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SageOffline.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = SageOffline,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = state.savedModelFileName,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "সঠিক সাইজ: ${state.formattedModelSize} (সর্বোচ্চ ৫০০ MB) • স্টোরেজে সংরক্ষিত",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SageOffline
                                            )
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            onPrepareSystemPicker()
                                            modelPickerLauncher.launch(arrayOf("*/*"))
                                        },
                                        enabled = !state.isImportingModel,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("personal_ai_change_model_btn")
                                    ) {
                                        Text(
                                            text = "মডেল পরিবর্তন করুন",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        } else {
                            Button(
                                onClick = {
                                    onPrepareSystemPicker()
                                    modelPickerLauncher.launch(arrayOf("*/*"))
                                },
                                enabled = !state.isImportingModel,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("personal_ai_upload_model_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FileUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("মডেল আপলোড করুন (.gguf / .bin • সর্বোচ্চ ৫০০ MB)")
                            }
                        }

                        if (state.isImportingModel) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                LinearProgressIndicator(
                                    progress = { state.importProgress.coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "মডেল সংরক্ষণ চলছে: ${(state.importProgress * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnlineCobalt
                                )
                            }
                        }
                    }

                    // 3. কণ্ঠস্বর নির্বাচন (Choose Voice): ছেলে (Male) / মেয়ে (Female)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RecordVoiceOver,
                                contentDescription = null,
                                tint = OnlineCobalt,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "৩. কণ্ঠস্বর নির্বাচন (Choose Voice)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            PersonalAssistantVoiceGender.entries.forEach { gender ->
                                val selected = state.voiceGender == gender
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectVoiceGender(gender) },
                                    label = {
                                        Text(
                                            text = if (selected) "🔊 ${gender.labelBn} ✓" else gender.labelBn,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = OnlineCobalt.copy(alpha = 0.20f),
                                        selectedLabelColor = OnlineCobalt
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("personal_ai_voice_chip_${gender.id}")
                                )
                            }
                        }
                    }

                    // 4. মেমোরি ম্যানেজমেন্ট (Memory Management)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "৪. মেমোরি ম্যানেজমেন্ট",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "সংরক্ষিত কথোপকথন: ${state.messages.size}টি মেসেজ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        OutlinedButton(
                            onClick = onClearChatMemory,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                            modifier = Modifier.testTag("personal_ai_clear_memory_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "চ্যাট মেমোরি মুছুন",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
