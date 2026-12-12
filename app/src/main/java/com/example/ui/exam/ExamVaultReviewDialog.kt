package com.example.ui.exam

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HighlightOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ExamVaultRecord
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.TerracottaAccent

@Composable
fun ExamVaultReviewDialog(
    record: ExamVaultRecord,
    onDismiss: () -> Unit,
    onRelaunch: () -> Unit
) {
    val wrongQuestions = record.questions.filter { !it.isCorrect }
    val correctQuestions = record.questions.filter { it.isCorrect }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = record.examTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${record.subjectNameBn} • স্কোর: ${record.totalScore.toInt()}/${record.maxMarks.toInt()} (${record.accuracyPercent}%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Wrong Answers Section First
                if (wrongQuestions.isNotEmpty()) {
                    item {
                        Text(
                            text = "❌ ভুল উত্তরসমূহ (${wrongQuestions.size}টি সংশোধন প্রয়োজন)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TerracottaAccent
                        )
                    }
                    itemsIndexed(wrongQuestions) { idx, q ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.2.dp, TerracottaAccent.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "প্রশ্ন #${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TerracottaAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(Icons.Rounded.HighlightOff, contentDescription = null, tint = TerracottaAccent, modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    text = q.questionText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "তোমার উত্তর: ${q.userSelectedAnswer.ifBlank { "উত্তর দেওয়া হয়নি" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TerracottaAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "সঠিক উত্তর: ${q.correctAnswer}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldGreenProgress,
                                    fontWeight = FontWeight.Bold
                                )
                                if (q.explanation.isNotBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "💡 ব্যাখ্যা / পূর্ণ নম্বর পাওয়ার টিপস: ${q.explanation}",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Correct Answers Section Below
                if (correctQuestions.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "✅ সঠিক উত্তরসমূহ (${correctQuestions.size}টি নিখুঁত)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreenProgress
                        )
                    }
                    itemsIndexed(correctQuestions) { idx, q ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "প্রশ্ন #${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldGreenProgress,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldGreenProgress, modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    text = q.questionText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "তোমার সঠিক উত্তর: ${q.correctAnswer}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldGreenProgress,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Actions
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("বন্ধ করো")
                    }
                    Button(
                        onClick = onRelaunch,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = OnlineCobalt),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("আবার শুরু করো")
                    }
                }
            }
        }
    }
}
