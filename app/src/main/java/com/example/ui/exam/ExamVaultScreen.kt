package com.example.ui.exam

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.HighlightOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.exam.ExamVaultManager
import com.example.model.ExamVaultRecord
import com.example.ui.common.PixelArtToolIcon
import com.example.ui.common.PixelToolIcon
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.TerracottaAccent
import com.example.ui.theme.WarmAmberQuiz

@Composable
fun ExamVaultScreen(
    onBack: () -> Unit,
    onRelaunchExam: (ExamVaultRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var records by remember { mutableStateOf(ExamVaultManager.getAllRecords(context)) }
    var selectedFilterTab by remember { mutableIntStateOf(0) } // 0 = সব, 1 = ⭐ পছন্দের, 2 = ভুল সংশোধন
    var viewingRecord by remember { mutableStateOf<ExamVaultRecord?>(null) }

    val totalTests = records.size
    val avgAccuracy = if (totalTests > 0) records.sumOf { it.accuracyPercent } / totalTests else 0
    val totalMistakesResolved = records.sumOf { it.wrongCount }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // Top Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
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
                            .testTag("exam_vault_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    PixelArtToolIcon(
                        tool = PixelToolIcon.EXAMS_QUIZ,
                        contentDescription = "Exam Vault",
                        size = 26.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "📊 আমার পরীক্ষার ইতিহাস ও ভল্ট",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "সকল মক টেস্ট, কাস্টম পরীক্ষা ও ভুলের বিশ্লেষণ • অফলাইন হিস্ট্রি",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Summary Stats Card
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, OnlineCobalt.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VaultStatItem(title = "মোট পরীক্ষা", value = "$totalTests টি", color = OnlineCobalt)
                            VaultStatItem(title = "গড় সঠিকতা", value = "$avgAccuracy%", color = EmeraldGreenProgress)
                            VaultStatItem(title = "মোট ভুল প্রশ্ন", value = "$totalMistakesResolved টি", color = TerracottaAccent)
                        }
                    }
                }

                // Filter Tabs
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilterTab == 0,
                            onClick = { selectedFilterTab = 0 },
                            label = { Text("সব পরীক্ষা (${records.size})") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = selectedFilterTab == 1,
                            onClick = { selectedFilterTab = 1 },
                            label = { Text("⭐ পছন্দের (${records.count { it.isFavorite }})") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = selectedFilterTab == 2,
                            onClick = { selectedFilterTab = 2 },
                            label = { Text("ভুল সংশোধন (${records.sumOf { it.wrongCount }})") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                val filteredRecords = when (selectedFilterTab) {
                    1 -> records.filter { it.isFavorite }
                    2 -> records.filter { it.wrongCount > 0 }
                    else -> records
                }

                if (filteredRecords.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "কোনো পরীক্ষার রেকর্ড পাওয়া যায়নি!\nযেকোনো মক টেস্ট বা জেনারেটর পরীক্ষা সম্পন্ন করলেই এখানে সেভ হয়ে যাবে।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(filteredRecords, key = { it.id }) { rec ->
                        Card(
                            onClick = { viewingRecord = rec },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = OnlineCobalt.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = rec.sourceChannel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnlineCobalt,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = rec.dateTimeStr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(
                                    text = rec.examTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "${rec.subjectNameBn} • ${rec.chapterName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text(
                                            text = "স্কোর: ${rec.totalScore.toInt()}/${rec.maxMarks.toInt()} (${rec.accuracyPercent}%)",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (rec.accuracyPercent >= 75) EmeraldGreenProgress else TerracottaAccent
                                        )
                                        Text(
                                            text = "✅ ${rec.correctCount}  ❌ ${rec.wrongCount}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        IconButton(
                                            onClick = {
                                                ExamVaultManager.toggleFavorite(context, rec.id)
                                                records = ExamVaultManager.getAllRecords(context)
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = if (rec.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                                contentDescription = "Favorite",
                                                tint = WarmAmberQuiz
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                ExamVaultManager.deleteRecord(context, rec.id)
                                                records = ExamVaultManager.getAllRecords(context)
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = "Delete",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "বিস্তারিত দেখতে ট্যাপ করো",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Button(
                                        onClick = { onRelaunchExam(rec) },
                                        colors = ButtonDefaults.buttonColors(containerColor = OnlineCobalt),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("আবার শুরু করো", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Review Dialog / View
        viewingRecord?.let { rec ->
            ExamVaultReviewDialog(
                record = rec,
                onDismiss = { viewingRecord = null },
                onRelaunch = {
                    viewingRecord = null
                    onRelaunchExam(rec)
                }
            )
        }
    }
}

@Composable
private fun VaultStatItem(title: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
    }
}
