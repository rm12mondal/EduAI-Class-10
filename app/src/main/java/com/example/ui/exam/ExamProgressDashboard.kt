package com.example.ui.exam

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ExamAttemptEntity
import com.example.data.reading.ReadingScienceMathSstBank
import com.example.model.DateStudyDateUtils
import com.example.model.DateStudyHubUiState
import com.example.model.ExamFormat
import com.example.model.GamificationUiState
import com.example.model.OverallProgressStats
import com.example.model.SubjectProgressSummary
import com.example.model.WbbseSubject
import com.example.ui.common.PixelArtSubjectIcon
import com.example.ui.theme.DarkSlateCard
import com.example.ui.theme.DarkSlateElevated
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.SageOffline
import com.example.ui.theme.TerracottaAccent
import com.example.ui.theme.WarmAmberQuiz
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class SubjectReportRowMetrics(
    val subject: WbbseSubject,
    val chaptersRead: Int,
    val totalChapters: Int,
    val quickTestsCount: Int,
    val quickTestAvgPercent: Int?,
    val tenYearsCount: Int,
    val tenYearsAvgPercent: Int?,
    val totalAttemptsCount: Int,
    val combinedProgressPercent: Int
)

private data class OverallReportSummary(
    val totalChaptersRead: Int,
    val totalChaptersAvailable: Int,
    val totalQuickTests: Int,
    val totalTenYearsTests: Int,
    val overallReadinessPercent: Int,
    val subjectMetrics: List<SubjectReportRowMetrics>
)

@Composable
fun ExamProgressDashboard(
    stats: OverallProgressStats,
    attempts: List<ExamAttemptEntity>,
    dateStudyState: DateStudyHubUiState = DateStudyHubUiState(),
    gamificationState: GamificationUiState = GamificationUiState(),
    readChapterKeys: Set<String> = emptySet(),
    onChangeExamDate: (() -> Unit)? = null,
    onOpenReadingForSubject: ((WbbseSubject) -> Unit)? = null,
    onPracticeSubject: (WbbseSubject) -> Unit,
    onClearHistory: () -> Unit,
    onOpenVault: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val reportSummary = remember(stats, attempts, readChapterKeys, gamificationState.boardReadinessPercent) {
        computeOverallReportSummary(
            stats = stats,
            attempts = attempts,
            readChapterKeys = readChapterKeys,
            gamificationReadiness = gamificationState.boardReadinessPercent
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("exam_progress_dashboard"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 0. Vault Entry Card Button
        item(key = "exam_vault_entry_dashboard_card") {
            Card(
                onClick = onOpenVault,
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = OnlineCobalt.copy(alpha = 0.12f)),
                border = BorderStroke(1.2.dp, OnlineCobalt.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "📊 আমার পরীক্ষার ইতিহাস ও ভল্ট",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnlineCobalt
                        )
                        Text(
                            text = "সকল মক টেস্ট, কাস্টম প্রশ্ন জেনারেটর, ম্যাপ পয়েন্টিং ও ভুল সংশোধনের পূর্ণাঙ্গ আর্কাইভ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = onOpenVault,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("খুলুন →")
                    }
                }
            }
        }

        // 1. মাধ্যমিক পরীক্ষার কাউন্টডাউন ও সামগ্রিক প্রস্তুতি কার্ড
        item(key = "madhyamik_countdown_report_card") {
            MadhyamikCountdownAndReadinessCard(
                dateStudyState = dateStudyState,
                reportSummary = reportSummary,
                stats = stats,
                gamificationState = gamificationState,
                onChangeExamDate = onChangeExamDate
            )
        }

        // 2. ৭টি বিষয়ের প্রোগ্রেস বার (রিডিং অধ্যায় + কুইক টেস্ট + Ten Years Exam)
        item(key = "seven_subjects_progress_bars_card") {
            SevenSubjectsReportCard(
                metrics = reportSummary.subjectMetrics,
                onOpenReadingForSubject = onOpenReadingForSubject,
                onPracticeSubject = onPracticeSubject
            )
        }

        // 3. Compact KPI Row (মোট পরীক্ষা + গড় নির্ভুলতা)
        item(key = "kpi_summary_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricStatCard(
                    title = "মোট পরীক্ষা",
                    value = "${stats.totalTestsTaken}",
                    subtitle = "Room-এ সংরক্ষিত",
                    accent = MaterialTheme.colorScheme.primary,
                    icon = Icons.Rounded.Assessment,
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    title = "গড় নির্ভুলতা",
                    value = "${stats.overallAccuracyPercent}%",
                    subtitle = "${formatMarks(stats.totalMarksObtained)}/${formatMarks(stats.totalMarksPossible)} নম্বর",
                    accent = if (stats.overallAccuracyPercent >= 65) EmeraldGreenProgress else WarmAmberQuiz,
                    icon = Icons.Rounded.TrendingUp,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Weak Areas Needing Practice
        if (stats.weakSubjects.isNotEmpty()) {
            item(key = "weak_areas_section") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = TerracottaAccent.copy(alpha = 0.09f)
                    ),
                    border = BorderStroke(1.dp, TerracottaAccent.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weak_areas_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = TerracottaAccent
                            )
                            Text(
                                text = if (stats.totalTestsTaken == 0) {
                                    "অনুশীলন শুরু করো (প্রস্তাবিত বিষয়)"
                                } else {
                                    "দুর্বল বিষয় — আরও অনুশীলন প্রয়োজন"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = TerracottaAccent
                            )
                        }

                        stats.weakSubjects.forEach { summary ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${summary.subject.bengaliName} (${summary.subject.englishName})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (summary.attemptsCount == 0) {
                                            "এখনো কোনো পরীক্ষা দেওয়া হয়নি"
                                        } else {
                                            "নির্ভুলতা: ${summary.accuracyPercent}% • ${summary.attemptsCount}টি পরীক্ষা"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FilledTonalButton(
                                    onClick = { onPracticeSubject(summary.subject) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("অনুশীলন", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Test History List Header
        item(key = "exam_history_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "সাম্প্রতিক পরীক্ষার ইতিহাস (${attempts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (attempts.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onClearHistory,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("clear_exam_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("মুছুন", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        if (attempts.isEmpty()) {
            item(key = "exam_history_empty") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Assessment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "এখনো কোনো পরীক্ষার রেকর্ড নেই",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "‘স্মার্ট রিডিং’, ‘Ten Years Exam’ বা ‘ব্যাংক’ থেকে পরীক্ষা দাও—তোমার স্কোর ও রিপোর্ট কার্ড এখানে সেভ হবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(attempts, key = { it.id }) { attempt ->
                ExamHistoryItemCard(attempt = attempt)
            }
        }
    }
}

@Composable
private fun MadhyamikCountdownAndReadinessCard(
    dateStudyState: DateStudyHubUiState,
    reportSummary: OverallReportSummary,
    stats: OverallProgressStats,
    gamificationState: GamificationUiState,
    onChangeExamDate: (() -> Unit)?
) {
    val daysRemaining = dateStudyState.daysRemaining
    val examDateLabel = DateStudyDateUtils.formatCompactDate(dateStudyState.examDateIso)
    val readiness = reportSummary.overallReadinessPercent.coerceIn(0, 100)
    val ringAccent = when {
        readiness >= 75 -> EmeraldGreenProgress
        readiness >= 40 -> WarmAmberQuiz
        else -> Color(0xFF38BDF8)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, Color(0xFF38BDF8).copy(alpha = 0.48f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("madhyamik_countdown_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF172554),
                            Color(0xFF1E1B4B)
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row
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
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = WarmAmberQuiz,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "মাধ্যমিক পরীক্ষার কাউন্টডাউন",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "প্রোগ্রেস রিপোর্ট কার্ড • WBBSE ক্লাস ১০",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }

                if (onChangeExamDate != null) {
                    Surface(
                        onClick = onChangeExamDate,
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("countdown_change_exam_date_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditCalendar,
                                contentDescription = "পরীক্ষার তারিখ পরিবর্তন",
                                tint = WarmAmberQuiz,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "তারিখ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Main Countdown + Readiness Ring Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left: Days Remaining Countdown
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = toBengaliDigits(daysRemaining),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 36.sp
                            ),
                            color = WarmAmberQuiz
                        )
                        Text(
                            text = "দিন বাকি",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }

                    Text(
                        text = "লক্ষ্য: $examDateLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFE2E8F0)
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = dateStudyState.autoPlan.accentColor.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, dateStudyState.autoPlan.accentColor.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = dateStudyState.autoPlan.shortBadgeBn + " • " + gamificationState.rank.titleBn,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Right: Overall Readiness Circular Ring Gauge
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .testTag("overall_readiness_gauge"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            if (size.width <= 2f || size.height <= 2f) return@Canvas
                            val strokeWidthPx = 8.dp.toPx()
                            drawArc(
                                color = Color.White.copy(alpha = 0.14f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                            )
                            val sweep = (readiness / 100f).coerceIn(0f, 1f) * 360f
                            drawArc(
                                color = ringAccent,
                                startAngle = -90f,
                                sweepAngle = sweep.coerceAtLeast(if (readiness > 0) 8f else 0f),
                                useCenter = false,
                                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$readiness%",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = ringAccent
                            )
                            Text(
                                text = "প্রস্তুতি",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

            // 3-Pill Live Activity Counters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportMiniPill(
                    icon = Icons.Rounded.MenuBook,
                    label = "অধ্যায় পড়া",
                    value = "${reportSummary.totalChaptersRead}/${reportSummary.totalChaptersAvailable}",
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.weight(1f)
                )
                ReportMiniPill(
                    icon = Icons.Rounded.Quiz,
                    label = "কুইক টেস্ট",
                    value = "${reportSummary.totalQuickTests}টি",
                    tint = EmeraldGreenProgress,
                    modifier = Modifier.weight(1f)
                )
                ReportMiniPill(
                    icon = Icons.Rounded.EmojiEvents,
                    label = "Ten Years",
                    value = "${reportSummary.totalTenYearsTests}টি",
                    tint = WarmAmberQuiz,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ReportMiniPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color(0xFFCBD5E1),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SevenSubjectsReportCard(
    metrics: List<SubjectReportRowMetrics>,
    onOpenReadingForSubject: ((WbbseSubject) -> Unit)?,
    onPracticeSubject: (WbbseSubject) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("seven_subjects_report_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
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
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = WarmAmberQuiz
                    )
                    Column {
                        Text(
                            text = "৭টি বিষয়ের প্রোগ্রেস বার",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "স্মার্ট রিডিং অধ্যায় • কুইক টেস্ট • Ten Years স্কোর",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            metrics.forEachIndexed { index, row ->
                SubjectCombinedProgressRow(
                    metrics = row,
                    onOpenReading = onOpenReadingForSubject?.let { cb -> { cb(row.subject) } },
                    onPractice = { onPracticeSubject(row.subject) }
                )
                if (index < metrics.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectCombinedProgressRow(
    metrics: SubjectReportRowMetrics,
    onOpenReading: (() -> Unit)?,
    onPractice: () -> Unit
) {
    val progress = (metrics.combinedProgressPercent / 100f).coerceIn(0f, 1f)
    val barColor = when {
        metrics.combinedProgressPercent >= 70 -> EmeraldGreenProgress
        metrics.combinedProgressPercent >= 35 -> RoyalBlueStudy
        metrics.combinedProgressPercent > 0 -> WarmAmberQuiz
        else -> MaterialTheme.colorScheme.outline
    }

    val quickLabel = if (metrics.quickTestsCount > 0) {
        "কুইক: ${metrics.quickTestsCount}টি (${metrics.quickTestAvgPercent ?: 0}%)"
    } else {
        "কুইক: ০"
    }
    val tenYearsLabel = if (metrics.tenYearsCount > 0) {
        "Ten Years: ${metrics.tenYearsCount}টি (${metrics.tenYearsAvgPercent ?: 0}%)"
    } else {
        "Ten Years: ০"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_progress_row_${metrics.subject.id}"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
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
                PixelArtSubjectIcon(
                    subject = metrics.subject,
                    contentDescription = metrics.subject.bengaliName,
                    size = 22.dp
                )
                Text(
                    text = metrics.subject.bengaliName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${metrics.combinedProgressPercent}%",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = if (metrics.combinedProgressPercent > 0) barColor else MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    onClick = onOpenReading ?: onPractice,
                    shape = RoundedCornerShape(8.dp),
                    color = metrics.subject.accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, metrics.subject.accentColor.copy(alpha = 0.42f))
                ) {
                    Text(
                        text = if (onOpenReading != null) "পড়ো" else "টেস্ট",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = metrics.subject.accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            color = barColor,
            trackColor = DarkSlateElevated,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "রিডিং: ${metrics.chaptersRead}/${metrics.totalChapters} অধ্যায়",
                style = MaterialTheme.typography.labelSmall,
                color = if (metrics.chaptersRead > 0) Color(0xFF38BDF8) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = "$quickLabel • $tenYearsLabel",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun computeOverallReportSummary(
    stats: OverallProgressStats,
    attempts: List<ExamAttemptEntity>,
    readChapterKeys: Set<String>,
    gamificationReadiness: Int
): OverallReportSummary {
    val summaryBySubject = stats.subjectSummaries.associateBy { it.subject }

    val subjectMetrics = WbbseSubject.entries.map { subject ->
        val totalChapters = ReadingScienceMathSstBank.chapterCount(subject).coerceAtLeast(1)
        val prefix = "${subject.id}::"
        val readCount = readChapterKeys.count { it.startsWith(prefix) }.coerceIn(0, totalChapters)

        val subjectAttempts = attempts.filter { it.subjectId == subject.id }
        val quickAttempts = subjectAttempts.filter { isQuickTestAttempt(it) }
        val tenYearsAttempts = subjectAttempts.filter { isTenYearsAttempt(it) }

        val quickAvg = if (quickAttempts.isNotEmpty()) {
            quickAttempts.map { it.accuracyPercent }.average().toInt().coerceIn(0, 100)
        } else {
            null
        }
        val tenYearsAvg = if (tenYearsAttempts.isNotEmpty()) {
            tenYearsAttempts.map { it.accuracyPercent }.average().toInt().coerceIn(0, 100)
        } else {
            null
        }

        // Combined subject mastery %:
        // - Reading chapters progress contributes up to 40%
        // - Quick Tests & other subject exam accuracy/completion contributes up to 35%
        // - Ten Years Exam accuracy/completion contributes up to 25%
        val readingScore = (readCount.toFloat() / totalChapters) * 40f
        val subjectOverallAcc = summaryBySubject[subject]?.accuracyPercent ?: 0
        val quickAndExamScore = when {
            quickAvg != null -> (quickAvg / 100f) * 35f
            subjectAttempts.isNotEmpty() -> (subjectOverallAcc / 100f) * 35f
            else -> 0f
        }
        val tenYearsScore = when {
            tenYearsAvg != null -> (tenYearsAvg / 100f) * 25f
            subjectAttempts.size >= 3 -> (subjectOverallAcc / 100f) * 15f
            else -> 0f
        }

        val combined = (readingScore + quickAndExamScore + tenYearsScore).toInt().coerceIn(0, 100)

        SubjectReportRowMetrics(
            subject = subject,
            chaptersRead = readCount,
            totalChapters = totalChapters,
            quickTestsCount = quickAttempts.size,
            quickTestAvgPercent = quickAvg,
            tenYearsCount = tenYearsAttempts.size,
            tenYearsAvgPercent = tenYearsAvg,
            totalAttemptsCount = subjectAttempts.size,
            combinedProgressPercent = combined
        )
    }

    val totalRead = subjectMetrics.sumOf { it.chaptersRead }
    val totalAvailable = ReadingScienceMathSstBank.TOTAL_CHAPTER_COUNT
    val totalQuick = attempts.count { isQuickTestAttempt(it) }
    val totalTenYears = attempts.count { isTenYearsAttempt(it) }

    val subjectAveragePct = if (subjectMetrics.isNotEmpty()) {
        subjectMetrics.map { it.combinedProgressPercent }.average().toInt()
    } else {
        0
    }
    val overallReadiness = maxOf(
        subjectAveragePct,
        ((subjectAveragePct * 0.65f) + (gamificationReadiness * 0.35f)).toInt()
    ).coerceIn(0, 100)

    return OverallReportSummary(
        totalChaptersRead = totalRead,
        totalChaptersAvailable = totalAvailable,
        totalQuickTests = totalQuick,
        totalTenYearsTests = totalTenYears,
        overallReadinessPercent = overallReadiness,
        subjectMetrics = subjectMetrics
    )
}

private fun isQuickTestAttempt(attempt: ExamAttemptEntity): Boolean {
    val type = attempt.examType.uppercase(Locale.US)
    return type.startsWith("READING_") || type.contains("QUICK") || type.contains("SHORT_MASTER")
}

private fun isTenYearsAttempt(attempt: ExamAttemptEntity): Boolean {
    return attempt.examType.uppercase(Locale.US).startsWith("TEN_YEARS_")
}

private fun toBengaliDigits(number: Int): String {
    val bn = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return number.toString().map { ch ->
        if (ch in '0'..'9') bn[ch - '0'] else ch
    }.joinToString("")
}

@Composable
private fun MetricStatCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExamHistoryItemCard(attempt: ExamAttemptEntity) {
    val subject = WbbseSubject.fromId(attempt.subjectId) ?: WbbseSubject.BENGALI
    val badgeLabel = when {
        isTenYearsAttempt(attempt) -> "Ten Years"
        isQuickTestAttempt(attempt) -> "কুইক টেস্ট"
        attempt.examType.uppercase(Locale.US).startsWith("ONLINE_") -> "অনলাইন"
        else -> ExamFormat.fromId(attempt.examType).shortLabel
    }
    val dateLabel = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(attempt.timestamp))
    val scoreColor = when {
        attempt.accuracyPercent >= 75 -> SageOffline
        attempt.accuracyPercent >= 50 -> OnlineCobalt
        else -> TerracottaAccent
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = subject.accentColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = subject.bengaliName,
                            style = MaterialTheme.typography.labelSmall,
                            color = subject.accentColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = if (isTenYearsAttempt(attempt)) {
                            WarmAmberQuiz.copy(alpha = 0.18f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isTenYearsAttempt(attempt)) {
                                WarmAmberQuiz
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontWeight = if (isTenYearsAttempt(attempt)) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Surface(
                    color = scoreColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "${formatMarks(attempt.scoreObtained)}/${formatMarks(attempt.maxMarks)} • ${attempt.accuracyPercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = scoreColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = attempt.questionSummary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = attempt.feedbackSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatMarks(marks: Float): String {
    return if (marks % 1f == 0f) marks.toInt().toString() else String.format(Locale.US, "%.1f", marks)
}
