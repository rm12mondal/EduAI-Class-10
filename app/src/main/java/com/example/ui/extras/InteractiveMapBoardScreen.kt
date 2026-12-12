package com.example.ui.extras

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HighlightOff
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.exam.ExamVaultManager
import com.example.data.map.MapPointingBank
import com.example.model.ExamVaultQuestionItem
import com.example.model.MapBoardDomain
import com.example.model.MapPointingLocation
import com.example.model.MapSymbolType
import com.example.ui.common.PixelArtToolIcon
import com.example.ui.common.PixelToolIcon
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.SageOffline
import com.example.ui.theme.TerracottaAccent
import kotlin.math.hypot
import kotlin.math.roundToInt

private enum class MapBoardPhase {
    SETUP,
    QUIZ,
    ATLAS,
    REPORT
}

private data class MapPinAttemptRecord(
    val location: MapPointingLocation,
    val userTapNorm: Offset,
    val isCorrect: Boolean
)

/**
 * Interactive Zoomable Vector/Canvas Map Pointing Practice Board for WBBSE Class 10:
 * - Complete 100 Authentic Board Pins: Geography (65 pins — 10 Marks) + History (35 pins — 4 Marks)
 * - Clean Setup Screen first (never auto-starts 1/66):
 *     Step 1: Choose Geography (65), History (35), or Mixed (100)
 *     Step 2: Tap "▶ ম্যাপ পয়েন্টিং শুরু করো (Start)" -> pick 10 / 20 / 30 pins
 * - Red/Green Mistake Review Report + Auto-save to Exam Vault
 * - Study Atlas Mode to explore all 100 pins offline
 */
@Composable
fun InteractiveMapBoardScreen(
    domain: MapBoardDomain,
    onSwitchDomain: (MapBoardDomain) -> Unit,
    onBack: () -> Unit,
    onWrongMapTap: (MapBoardDomain, MapPointingLocation) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var phase by remember { mutableStateOf(MapBoardPhase.SETUP) }
    var selectedDomain by remember(domain) { mutableStateOf(domain) }
    var selectedPinCount by remember { mutableIntStateOf(10) }
    var showPinCountModal by remember { mutableStateOf(false) }

    val domainLocations = remember(selectedDomain) { MapPointingBank.getByDomain(selectedDomain) }
    var activeQuizPins by remember { mutableStateOf<List<MapPointingLocation>>(emptyList()) }
    var quizIndex by remember { mutableIntStateOf(0) }
    var userTapNorm by remember { mutableStateOf<Offset?>(null) }
    var showHint by remember { mutableStateOf(false) }
    var attemptRecords by remember { mutableStateOf<List<MapPinAttemptRecord>>(emptyList()) }
    var focusedReportLocationId by remember { mutableStateOf<String?>(null) }
    var selectedAtlasLoc by remember(selectedDomain) { mutableStateOf<MapPointingLocation?>(domainLocations.firstOrNull()) }

    // Zoom & Pan state
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    fun resetZoom() {
        zoomScale = 1f
        panOffset = Offset.Zero
    }

    fun startMapQuiz(targetDomain: MapBoardDomain, pinCount: Int) {
        val pool = MapPointingBank.getByDomain(targetDomain).shuffled()
        val chosenPins = pool.take(pinCount.coerceAtMost(pool.size))
        selectedDomain = targetDomain
        selectedPinCount = pinCount
        activeQuizPins = chosenPins
        quizIndex = 0
        userTapNorm = null
        showHint = false
        attemptRecords = emptyList()
        focusedReportLocationId = null
        resetZoom()
        phase = MapBoardPhase.QUIZ
    }

    fun finishAndSaveToVault() {
        if (attemptRecords.isNotEmpty()) {
            val correctCount = attemptRecords.count { it.isCorrect }
            val wrongCount = attemptRecords.count { !it.isCorrect }
            val subjectLabel = when (selectedDomain) {
                MapBoardDomain.GEOGRAPHY -> "ভূগোল (১০ নম্বর)"
                MapBoardDomain.HISTORY -> "ইতিহাস (৪ নম্বর)"
                MapBoardDomain.MIXED -> "ভূগোল ও ইতিহাস (মিক্সড)"
            }
            val vaultItems = attemptRecords.map { rec ->
                ExamVaultQuestionItem(
                    questionText = "${rec.location.nameBn} (${rec.location.symbolType.labelBn})",
                    options = emptyList(),
                    userSelectedAnswer = if (rec.isCorrect) {
                        "সঠিক পয়েন্ট (${rec.location.regionHintBn})"
                    } else {
                        "ভুল স্থানে ট্যাপ (অবস্থান: ${rec.location.regionHintBn})"
                    },
                    correctAnswer = "${rec.location.nameBn} — ${rec.location.regionHintBn}",
                    isCorrect = rec.isCorrect,
                    explanation = rec.location.boardTipBn,
                    mapPinId = rec.location.id,
                    userTapNormX = rec.userTapNorm.x,
                    userTapNormY = rec.userTapNorm.y,
                    targetNormX = rec.location.normX,
                    targetNormY = rec.location.normY
                )
            }
            ExamVaultManager.saveExamRecord(
                context = context,
                examTitle = "${selectedDomain.titleBn} (${attemptRecords.size} পিন)",
                sourceChannel = "ম্যাপ পয়েন্টিং",
                subjectNameBn = subjectLabel,
                chapterName = "WBBSE ম্যাপ পয়েন্টিং (${attemptRecords.size}টি পিন)",
                score = correctCount.toFloat(),
                maxMarks = attemptRecords.size.toFloat(),
                correctCount = correctCount,
                wrongCount = wrongCount,
                questions = vaultItems
            )
        }
        focusedReportLocationId = attemptRecords.firstOrNull { !it.isCorrect }?.location?.id
            ?: attemptRecords.firstOrNull()?.location?.id
        resetZoom()
        phase = MapBoardPhase.REPORT
    }

    BackHandler {
        if (phase != MapBoardPhase.SETUP) {
            resetZoom()
            phase = MapBoardPhase.SETUP
        } else {
            onBack()
        }
    }

    val currentTarget = activeQuizPins.getOrNull(quizIndex)
    val tapEvaluation = remember(userTapNorm, currentTarget) {
        val tap = userTapNorm
        val target = currentTarget
        if (tap == null || target == null) null
        else hypot(tap.x - target.normX, tap.y - target.normY) <= target.toleranceRadius
    }
    val scoreCorrect = attemptRecords.count { it.isCorrect }
    val scoreAttempted = attemptRecords.size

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
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (phase != MapBoardPhase.SETUP) {
                                resetZoom()
                                phase = MapBoardPhase.SETUP
                            } else {
                                onBack()
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("map_board_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    PixelArtToolIcon(
                        tool = PixelToolIcon.MAP_POINTING,
                        contentDescription = "Map Pointing",
                        size = 26.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ম্যাপ পয়েন্টিং প্র্যাকটিস বোর্ড",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ভূগোল (৬৫ পিন • ১০ নম্বর) + ইতিহাস (৩৫ পিন • ৪ নম্বর) = ১০০ পিন",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (phase == MapBoardPhase.QUIZ) {
                        Surface(
                            color = EmeraldGreenProgress.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "স্কোর $scoreCorrect/$scoreAttempted",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreenProgress,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            when (phase) {
                MapBoardPhase.SETUP -> {
                    MapBoardSetupView(
                        selectedDomain = selectedDomain,
                        totalGeographyPins = MapPointingBank.getByDomain(MapBoardDomain.GEOGRAPHY).size,
                        totalHistoryPins = MapPointingBank.getByDomain(MapBoardDomain.HISTORY).size,
                        totalAllPins = MapPointingBank.allLocations.size,
                        onSelectDomain = { dom ->
                            selectedDomain = dom
                            onSwitchDomain(dom)
                        },
                        onStartClicked = { showPinCountModal = true },
                        onOpenAtlas = {
                            selectedAtlasLoc = MapPointingBank.getByDomain(selectedDomain).firstOrNull()
                            resetZoom()
                            phase = MapBoardPhase.ATLAS
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                MapBoardPhase.QUIZ -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = OnlineCobalt.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = "${selectedDomain.titleBn} • ${activeQuizPins.size} পিন সেট",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = OnlineCobalt,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        if (attemptRecords.isNotEmpty()) {
                                            finishAndSaveToVault()
                                        } else {
                                            phase = MapBoardPhase.SETUP
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("শেষ ও রিভিউ", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (currentTarget != null) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.2.dp, OnlineCobalt.copy(alpha = 0.45f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "প্রশ্ন ${quizIndex + 1} / ${activeQuizPins.size} • মানচিত্রে ট্যাপ করো:",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = OnlineCobalt,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Surface(
                                                color = TerracottaAccent.copy(alpha = 0.12f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = "${currentTarget.symbolType.symbolChar} ${currentTarget.symbolType.labelBn}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TerracottaAccent,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = currentTarget.nameBn,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        if (showHint) {
                                            Text(
                                                text = "💡 ইঙ্গিত: ${currentTarget.regionHintBn}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        } else if (userTapNorm == null) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "ভারতের মানচিত্রে সঠিক স্থানে আঙুল দিয়ে ট্যাপ করো।",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                FilledTonalButton(
                                                    onClick = { showHint = true },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("ইঙ্গিত", style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Zoomable Interactive India Map Canvas
                        item {
                            ZoomableIndiaMapCanvas(
                                zoomScale = zoomScale,
                                panOffset = panOffset,
                                onZoomPanChange = { nextScale, nextPan ->
                                    zoomScale = nextScale
                                    panOffset = nextPan
                                },
                                onResetZoom = ::resetZoom,
                                onTapNormalized = { normX, normY ->
                                    if (currentTarget != null && userTapNorm == null) {
                                        val tapOffset = Offset(normX, normY)
                                        userTapNorm = tapOffset
                                        val isHit = hypot(normX - currentTarget.normX, normY - currentTarget.normY) <=
                                            currentTarget.toleranceRadius
                                        attemptRecords = attemptRecords + MapPinAttemptRecord(
                                            location = currentTarget,
                                            userTapNorm = tapOffset,
                                            isCorrect = isHit
                                        )
                                        if (!isHit) {
                                            onWrongMapTap(currentTarget.domain, currentTarget)
                                        }
                                    }
                                },
                                drawOverlay = {
                                    if (currentTarget != null) {
                                        userTapNorm?.let { tap ->
                                            drawTapCorrectionOverlay(
                                                tap = tap,
                                                target = currentTarget,
                                                isCorrect = tapEvaluation == true
                                            )
                                        }
                                    }
                                }
                            )
                        }

                        // Instant Feedback Card
                        if (currentTarget != null && tapEvaluation != null) {
                            item {
                                val isCorrect = tapEvaluation
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isCorrect) Color(0xFF16A34A).copy(alpha = 0.12f)
                                        else Color(0xFFDC2626).copy(alpha = 0.10f)
                                    ),
                                    border = BorderStroke(
                                        1.2.dp,
                                        if (isCorrect) Color(0xFF16A34A) else Color(0xFFDC2626)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.HighlightOff,
                                                contentDescription = null,
                                                tint = if (isCorrect) Color(0xFF15803D) else Color(0xFFC62828)
                                            )
                                            Text(
                                                text = if (isCorrect) {
                                                    "সঠিক পয়েন্ট! (+১ নম্বর নিশ্চিত)"
                                                } else {
                                                    "ভুল পয়েন্ট — লাল ও সবুজ চিহ্নে সঠিক অবস্থান দেখে নাও"
                                                },
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCorrect) Color(0xFF15803D) else Color(0xFFC62828)
                                            )
                                        }
                                        Text(
                                            text = "📍 ${currentTarget.nameBn} (${currentTarget.nameEn}) — ${currentTarget.regionHintBn}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "📌 বোর্ড চিহ্ন (${currentTarget.symbolType.symbolChar}): ${currentTarget.boardTipBn}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        val isLastPin = quizIndex >= activeQuizPins.lastIndex
                                        Button(
                                            onClick = {
                                                if (!isLastPin) {
                                                    quizIndex++
                                                    userTapNorm = null
                                                    showHint = false
                                                } else {
                                                    finishAndSaveToVault()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isLastPin) EmeraldGreenProgress else OnlineCobalt
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .testTag(if (isLastPin) "map_finish_quiz_btn" else "map_next_location_btn")
                                        ) {
                                            Text(
                                                if (!isLastPin) "পরবর্তী স্থান (${quizIndex + 2}/${activeQuizPins.size})"
                                                else "ফলাফল ও লাল/সবুজ রিভিউ দেখো"
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                MapBoardPhase.ATLAS -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MapBoardDomain.entries.forEach { dom ->
                                    val count = MapPointingBank.getByDomain(dom).size
                                    FilterChip(
                                        selected = selectedDomain == dom,
                                        onClick = {
                                            selectedDomain = dom
                                            onSwitchDomain(dom)
                                            resetZoom()
                                        },
                                        label = {
                                            Text(
                                                text = "${dom.titleBn.substringBefore(" ")} ($count)",
                                                maxLines = 1
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("atlas_domain_${dom.id}")
                                    )
                                }
                            }
                        }

                        item {
                            ZoomableIndiaMapCanvas(
                                zoomScale = zoomScale,
                                panOffset = panOffset,
                                onZoomPanChange = { nextScale, nextPan ->
                                    zoomScale = nextScale
                                    panOffset = nextPan
                                },
                                onResetZoom = ::resetZoom,
                                onTapNormalized = { normX, normY ->
                                    val nearest = domainLocations.minByOrNull { loc ->
                                        hypot(normX - loc.normX, normY - loc.normY)
                                    }
                                    if (nearest != null) {
                                        selectedAtlasLoc = nearest
                                    }
                                },
                                drawOverlay = {
                                    domainLocations.forEach { loc ->
                                        val isSelected = loc.id == selectedAtlasLoc?.id
                                        drawBoardSymbolMarker(
                                            center = Offset(loc.normX * size.width, loc.normY * size.height),
                                            symbolType = loc.symbolType,
                                            highlight = isSelected
                                        )
                                    }
                                }
                            )
                        }

                        selectedAtlasLoc?.let { loc ->
                            item {
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.2.dp, SageOffline.copy(alpha = 0.45f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Rounded.Map, contentDescription = null, tint = SageOffline)
                                            Text(
                                                text = "${loc.symbolType.symbolChar} ${loc.nameBn}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = "অবস্থান: ${loc.regionHintBn}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "বোর্ড টিপস: ${loc.boardTipBn}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = { showPinCountModal = true },
                                colors = ButtonDefaults.buttonColors(containerColor = OnlineCobalt),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("▶ ম্যাপ পয়েন্টিং শুরু করো (${selectedDomain.titleBn.substringBefore(" ")})")
                            }
                        }
                    }
                }

                MapBoardPhase.REPORT -> {
                    MapBoardMistakeReviewReport(
                        selectedDomain = selectedDomain,
                        records = attemptRecords,
                        focusedLocationId = focusedReportLocationId,
                        zoomScale = zoomScale,
                        panOffset = panOffset,
                        onZoomPanChange = { nextScale, nextPan ->
                            zoomScale = nextScale
                            panOffset = nextPan
                        },
                        onResetZoom = ::resetZoom,
                        onSelectFocusLocation = { focusedReportLocationId = it },
                        onPlayAgainSameCount = { startMapQuiz(selectedDomain, selectedPinCount) },
                        onBackToSetup = {
                            resetZoom()
                            phase = MapBoardPhase.SETUP
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showPinCountModal) {
        MapPinCountSelectionDialog(
            domain = selectedDomain,
            initialCount = selectedPinCount,
            maxAvailable = domainLocations.size,
            onDismiss = { showPinCountModal = false },
            onConfirm = { chosenCount ->
                showPinCountModal = false
                startMapQuiz(selectedDomain, chosenCount)
            }
        )
    }
}

@Composable
private fun MapBoardSetupView(
    selectedDomain: MapBoardDomain,
    totalGeographyPins: Int,
    totalHistoryPins: Int,
    totalAllPins: Int,
    onSelectDomain: (MapBoardDomain) -> Unit,
    onStartClicked: () -> Unit,
    onOpenAtlas: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Setup Banner
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.2.dp, EmeraldGreenProgress.copy(alpha = 0.45f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF064E3B), Color(0xFF0F766E), Color(0xFF1E3A5F))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PixelArtToolIcon(tool = PixelToolIcon.MAP_POINTING, contentDescription = null, size = 32.dp)
                            Column {
                                Text(
                                    text = "মাধ্যমিক ম্যাপ পয়েন্টিং স্টুডিও",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "১০০টি WBBSE যাচাইকৃত পিন • লাল/সবুজ ভুল সংশোধন ও ভল্ট সেভ",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }
                        Text(
                            text = "ভূগোল (১০ নম্বর) ও ইতিহাস (৪ নম্বর) আলাদা বিষয়ে বা মিক্সড মোডে ১০, ২০ বা ৩০ পিনের ট্যাপ প্র্যাকটিস করো।",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        // Step 1 — Subject Selection (Geography 65 vs History 35 + Mixed 100 pill)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "ধাপ ১ — বিষয় নির্বাচন করো:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val isGeo = selectedDomain == MapBoardDomain.GEOGRAPHY
                    Card(
                        onClick = { onSelectDomain(MapBoardDomain.GEOGRAPHY) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isGeo) EmeraldGreenProgress.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = if (isGeo) 2.dp else 1.dp,
                            color = if (isGeo) EmeraldGreenProgress else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("map_setup_domain_geography")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = EmeraldGreenProgress,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = "🌍 ভূগোল",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isGeo) EmeraldGreenProgress else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Geography — ${totalGeographyPins}টি পিন",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                color = EmeraldGreenProgress.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "বোর্ড: ১০ নম্বর",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldGreenProgress,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    val isHist = selectedDomain == MapBoardDomain.HISTORY
                    Card(
                        onClick = { onSelectDomain(MapBoardDomain.HISTORY) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isHist) TerracottaAccent.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = if (isHist) 2.dp else 1.dp,
                            color = if (isHist) TerracottaAccent else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("map_setup_domain_history")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HistoryEdu,
                                contentDescription = null,
                                tint = TerracottaAccent,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = "🏛️ ইতিহাস",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isHist) TerracottaAccent else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "History — ${totalHistoryPins}টি পিন",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                color = TerracottaAccent.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "বোর্ড: ৪ নম্বর",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TerracottaAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                // Optional Mixed 100-Pin Pill
                val isMixed = selectedDomain == MapBoardDomain.MIXED
                FilterChip(
                    selected = isMixed,
                    onClick = { onSelectDomain(MapBoardDomain.MIXED) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    label = {
                        Text(
                            text = "🌐 মিক্সড — ${totalAllPins}টি পিন (ভূগোল $totalGeographyPins + ইতিহাস $totalHistoryPins)",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = OnlineCobalt.copy(alpha = 0.18f),
                        selectedLabelColor = OnlineCobalt
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("map_setup_domain_mixed")
                )
            }
        }

        // Step 2 — Start Button & Study Atlas Button
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "ধাপ ২ — প্র্যাকটিস শুরু করো:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                val accent = when (selectedDomain) {
                    MapBoardDomain.GEOGRAPHY -> EmeraldGreenProgress
                    MapBoardDomain.HISTORY -> TerracottaAccent
                    MapBoardDomain.MIXED -> OnlineCobalt
                }

                Button(
                    onClick = onStartClicked,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("map_start_setup_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "▶ ম্যাপ পয়েন্টিং শুরু করো (Start)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                val currentPoolSize = when (selectedDomain) {
                    MapBoardDomain.GEOGRAPHY -> totalGeographyPins
                    MapBoardDomain.HISTORY -> totalHistoryPins
                    MapBoardDomain.MIXED -> totalAllPins
                }
                OutlinedButton(
                    onClick = onOpenAtlas,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("map_mode_atlas")
                ) {
                    Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("🗺️ সব পিন অ্যাটলাস দেখো (${currentPoolSize}টি পিন)")
                }
            }
        }
    }
}

@Composable
private fun MapPinCountSelectionDialog(
    domain: MapBoardDomain,
    initialCount: Int,
    maxAvailable: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var chosenCount by remember { mutableIntStateOf(initialCount) }
    val options = listOf(
        10 to "১০টি পিন • দ্রুত ৫ মিনিটের প্র্যাকটিস",
        20 to "২০টি পিন • স্ট্যান্ডার্ড মাধ্যমিক সেট",
        30 to "৩০টি পিন • ফুল চ্যালেঞ্জ (${domain.titleBn.substringBefore(" ")})"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "কয়টি ম্যাপ পয়েন্টিং করবে?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${domain.titleBn} (মোট ${maxAvailable}টি পিন উপলব্ধ)",
                    style = MaterialTheme.typography.labelMedium,
                    color = OnlineCobalt
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { (count, desc) ->
                    val selected = chosenCount == count
                    Surface(
                        onClick = { chosenCount = count },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) OnlineCobalt.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) OnlineCobalt else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("map_pin_count_$count")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { chosenCount = count }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (count) {
                                        10 -> "১০টি"
                                        20 -> "২০টি"
                                        else -> "৩০টি"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) OnlineCobalt else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(chosenCount) },
                colors = ButtonDefaults.buttonColors(containerColor = OnlineCobalt),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("map_pin_count_confirm_btn")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("শুরু করো ($chosenCount পিন)")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
private fun MapBoardMistakeReviewReport(
    selectedDomain: MapBoardDomain,
    records: List<MapPinAttemptRecord>,
    focusedLocationId: String?,
    zoomScale: Float,
    panOffset: Offset,
    onZoomPanChange: (Float, Offset) -> Unit,
    onResetZoom: () -> Unit,
    onSelectFocusLocation: (String) -> Unit,
    onPlayAgainSameCount: () -> Unit,
    onBackToSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val total = records.size.coerceAtLeast(1)
    val correctCount = records.count { it.isCorrect }
    val wrongRecords = records.filter { !it.isCorrect }
    val correctRecords = records.filter { it.isCorrect }
    val accuracyPct = ((correctCount * 100f) / total).roundToInt()

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.4.dp, EmeraldGreenProgress.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${selectedDomain.titleBn} — ফলাফল ও ভুল সংশোধন",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$correctCount/${records.size}",
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                fontWeight = FontWeight.Bold,
                                color = OnlineCobalt
                            )
                            Text("মোট স্কোর", style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$accuracyPct%",
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreenProgress
                            )
                            Text("নির্ভুলতা", style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "✅ $correctCount  ❌ ${wrongRecords.size}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text("সঠিক / ভুল", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Surface(
                        color = EmeraldGreenProgress.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "📊 এই ম্যাপ পয়েন্টিং ফলাফল ‘আমার পরীক্ষার ইতিহাস ও ভল্ট’-এ সেভ করা হয়েছে।",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldGreenProgress,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onPlayAgainSameCount,
                            colors = ButtonDefaults.buttonColors(containerColor = OnlineCobalt),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আবার খেলো (${records.size})")
                        }
                        OutlinedButton(
                            onClick = onBackToSetup,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Text("বিষয় ও পিন বদলাও")
                        }
                    }
                }
            }
        }

        // Visual Red/Green Review India Map Canvas
        if (records.isNotEmpty()) {
            item {
                ZoomableIndiaMapCanvas(
                    zoomScale = zoomScale,
                    panOffset = panOffset,
                    onZoomPanChange = onZoomPanChange,
                    onResetZoom = onResetZoom,
                    onTapNormalized = { normX, normY ->
                        val nearest = records.minByOrNull { rec ->
                            hypot(normX - rec.location.normX, normY - rec.location.normY)
                        }
                        if (nearest != null) {
                            onSelectFocusLocation(nearest.location.id)
                        }
                    },
                    drawOverlay = {
                        records.forEach { rec ->
                            val isFocused = rec.location.id == focusedLocationId
                            if (isFocused) {
                                drawTapCorrectionOverlay(
                                    tap = rec.userTapNorm,
                                    target = rec.location,
                                    isCorrect = rec.isCorrect
                                )
                            } else {
                                val targetPx = Offset(rec.location.normX * size.width, rec.location.normY * size.height)
                                drawCircle(
                                    color = if (rec.isCorrect) Color(0xFF16A34A) else Color(0xFFDC2626),
                                    radius = 8f,
                                    center = targetPx
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 3.5f,
                                    center = targetPx
                                )
                            }
                        }
                    }
                )
            }
        }

        if (wrongRecords.isNotEmpty()) {
            item {
                Text(
                    text = "❌ ভুল পিনসমূহ (${wrongRecords.size}টি) — ট্যাপ করে মানচিত্রে দেখো",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC62828)
                )
            }
            itemsIndexed(wrongRecords, key = { idx, rec -> "w_${idx}_${rec.location.id}" }) { _, rec ->
                val isFocused = rec.location.id == focusedLocationId
                Card(
                    onClick = { onSelectFocusLocation(rec.location.id) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFDC2626).copy(alpha = if (isFocused) 0.14f else 0.08f)
                    ),
                    border = BorderStroke(
                        if (isFocused) 1.8.dp else 1.dp,
                        Color(0xFFDC2626).copy(alpha = if (isFocused) 0.9f else 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.HighlightOff, contentDescription = null, tint = Color(0xFFC62828), modifier = Modifier.size(18.dp))
                            Text(
                                text = "${rec.location.symbolType.symbolChar} ${rec.location.nameBn}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC62828)
                            )
                        }
                        Text(
                            text = "সঠিক অবস্থান: ${rec.location.regionHintBn}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "📌 বোর্ড টিপস: ${rec.location.boardTipBn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (correctRecords.isNotEmpty()) {
            item {
                Text(
                    text = "✅ সঠিক পিনসমূহ (${correctRecords.size}টি)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF15803D)
                )
            }
            itemsIndexed(correctRecords, key = { idx, rec -> "c_${idx}_${rec.location.id}" }) { _, rec ->
                val isFocused = rec.location.id == focusedLocationId
                Card(
                    onClick = { onSelectFocusLocation(rec.location.id) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF16A34A).copy(alpha = if (isFocused) 0.15f else 0.08f)
                    ),
                    border = BorderStroke(
                        if (isFocused) 1.8.dp else 1.dp,
                        Color(0xFF16A34A).copy(alpha = if (isFocused) 0.9f else 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF15803D), modifier = Modifier.size(18.dp))
                            Text(
                                text = "${rec.location.symbolType.symbolChar} ${rec.location.nameBn}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D)
                            )
                        }
                        Text(
                            text = "অবস্থান: ${rec.location.regionHintBn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoomableIndiaMapCanvas(
    zoomScale: Float,
    panOffset: Offset,
    onZoomPanChange: (Float, Offset) -> Unit,
    onResetZoom: () -> Unit,
    onTapNormalized: (Float, Float) -> Unit,
    drawOverlay: DrawScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF4FB)),
        border = BorderStroke(1.5.dp, EmeraldGreenProgress.copy(alpha = 0.70f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.92f)
                .clip(RoundedCornerShape(20.dp))
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (zoomScale * zoom).coerceIn(1f, 2.5f)
                        val maxPan = (nextScale - 1f) * size.width * 0.45f
                        val nextPan = Offset(
                            x = (panOffset.x + pan.x).coerceIn(-maxPan, maxPan),
                            y = (panOffset.y + pan.y).coerceIn(-maxPan, maxPan)
                        )
                        onZoomPanChange(nextScale, nextPan)
                    }
                }
                .pointerInput(zoomScale, panOffset, onTapNormalized) {
                    detectTapGestures { tapPos ->
                        if (size.width <= 0 || size.height <= 0) return@detectTapGestures
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val unscaledX = ((tapPos.x - cx - panOffset.x) / zoomScale) + cx
                        val unscaledY = ((tapPos.y - cy - panOffset.y) / zoomScale) + cy
                        val normX = (unscaledX / size.width.toFloat()).coerceIn(0f, 1f)
                        val normY = (unscaledY / size.height.toFloat()).coerceIn(0f, 1f)
                        onTapNormalized(normX, normY)
                    }
                }
                .testTag("interactive_india_map_canvas")
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = zoomScale,
                        scaleY = zoomScale,
                        translationX = panOffset.x,
                        translationY = panOffset.y
                    )
            ) {
                if (size.width <= 2f || size.height <= 2f) return@Canvas
                drawIndiaBaseMap()
                drawOverlay()
            }

            // Zoom Controls Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    tonalElevation = 2.dp
                ) {
                    Column {
                        IconButton(
                            onClick = {
                                val nextScale = (zoomScale + 0.35f).coerceAtMost(2.5f)
                                onZoomPanChange(nextScale, panOffset)
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Zoom in", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = {
                                val nextScale = (zoomScale - 0.35f).coerceAtLeast(1f)
                                val nextPan = if (nextScale <= 1.05f) Offset.Zero else panOffset
                                onZoomPanChange(nextScale, nextPan)
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Zoom out", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = onResetZoom,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(Icons.Rounded.CenterFocusStrong, contentDescription = "Reset zoom", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Legend badge
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = "▲ পর্বত  〰 নদী  ▓ অঞ্চল  ● কেন্দ্র  ★ বিদ্রোহ",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawTapCorrectionOverlay(
    tap: Offset,
    target: MapPointingLocation,
    isCorrect: Boolean
) {
    val tapPx = Offset(tap.x * size.width, tap.y * size.height)
    val targetPx = Offset(target.normX * size.width, target.normY * size.height)

    // Tolerance target zone ring
    drawCircle(
        color = Color(0xFF15803D).copy(alpha = 0.16f),
        radius = target.toleranceRadius * size.width,
        center = targetPx
    )
    drawCircle(
        color = Color(0xFF15803D),
        radius = target.toleranceRadius * size.width,
        center = targetPx,
        style = Stroke(
            width = 2.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
        )
    )

    // Dashed correction line if wrong
    if (!isCorrect) {
        drawLine(
            color = Color(0xFFC62828),
            start = tapPx,
            end = targetPx,
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
        )
    }

    // User pin
    drawCircle(
        color = if (isCorrect) Color(0xFF16A34A) else Color(0xFFDC2626),
        radius = 12f,
        center = tapPx
    )
    drawCircle(
        color = Color.White,
        radius = 5f,
        center = tapPx
    )

    // Exact Board Pin
    drawBoardSymbolMarker(
        center = targetPx,
        symbolType = target.symbolType,
        highlight = true
    )
}

/**
 * Draws a crisp, authentic vector outline of India with key river arcs, Himalayan & Western Ghats
 * physical contours, and subtle state/regional divider lines calibrated to MapPointingBank coords.
 */
private fun DrawScope.drawIndiaBaseMap() {
    val w = size.width
    val h = size.height

    val gridColor = Color(0xFF90CAF9).copy(alpha = 0.25f)
    for (i in 1..4) {
        val gx = w * (i / 5f)
        val gy = h * (i / 5f)
        drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
        drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
    }

    val indiaPoints = listOf(
        0.31f to 0.06f, 0.38f to 0.08f, 0.43f to 0.14f, 0.40f to 0.19f,
        0.46f to 0.24f, 0.49f to 0.28f, 0.56f to 0.34f, 0.67f to 0.36f,
        0.72f to 0.34f, 0.77f to 0.36f, 0.85f to 0.31f, 0.93f to 0.33f,
        0.91f to 0.41f, 0.89f to 0.48f, 0.85f to 0.51f, 0.83f to 0.46f,
        0.78f to 0.44f, 0.76f to 0.49f, 0.74f to 0.54f, 0.66f to 0.58f,
        0.62f to 0.64f, 0.53f to 0.70f, 0.49f to 0.77f, 0.47f to 0.86f,
        0.40f to 0.94f, 0.36f to 0.90f, 0.32f to 0.81f, 0.28f to 0.70f,
        0.24f to 0.58f, 0.21f to 0.53f, 0.18f to 0.57f, 0.12f to 0.54f,
        0.10f to 0.48f, 0.15f to 0.46f, 0.14f to 0.41f, 0.22f to 0.34f,
        0.28f to 0.27f, 0.27f to 0.18f, 0.25f to 0.11f
    )

    val outlinePath = Path().apply {
        indiaPoints.forEachIndexed { idx, (nx, ny) ->
            if (idx == 0) moveTo(nx * w, ny * h) else lineTo(nx * w, ny * h)
        }
        close()
    }

    drawPath(path = outlinePath, color = Color(0xFFFFFBF0))
    drawPath(
        path = outlinePath,
        color = Color(0xFF1E3A5F),
        style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    val guideStroke = Stroke(width = 1.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
    drawLine(Color(0xFFB0BEC5), Offset(0.24f * w, 0.53f * h), Offset(0.68f * w, 0.53f * h), strokeWidth = 1.2f, pathEffect = guideStroke.pathEffect)
    drawLine(Color(0xFFB0BEC5), Offset(0.68f * w, 0.38f * h), Offset(0.68f * w, 0.55f * h), strokeWidth = 1.2f, pathEffect = guideStroke.pathEffect)

    val mountainColor = Color(0xFF8D6E63).copy(alpha = 0.55f)
    val himalayaPath = Path().apply {
        moveTo(0.32f * w, 0.14f * h)
        quadraticTo(0.47f * w, 0.27f * h, 0.72f * w, 0.35f * h)
    }
    drawPath(himalayaPath, mountainColor, style = Stroke(width = 4f, cap = StrokeCap.Round))

    val westernGhats = Path().apply {
        moveTo(0.28f * w, 0.60f * h)
        quadraticTo(0.33f * w, 0.75f * h, 0.38f * w, 0.89f * h)
    }
    drawPath(westernGhats, mountainColor, style = Stroke(width = 3.2f, cap = StrokeCap.Round))

    val riverColor = Color(0xFF0288D1).copy(alpha = 0.65f)
    val riverStroke = Stroke(width = 2.6f, cap = StrokeCap.Round)

    drawPath(
        Path().apply {
            moveTo(0.41f * w, 0.26f * h)
            quadraticTo(0.55f * w, 0.40f * h, 0.72f * w, 0.52f * h)
        },
        riverColor,
        style = riverStroke
    )
    drawPath(
        Path().apply {
            moveTo(0.90f * w, 0.33f * h)
            quadraticTo(0.82f * w, 0.38f * h, 0.75f * w, 0.48f * h)
        },
        riverColor,
        style = riverStroke
    )
    drawPath(
        Path().apply {
            moveTo(0.50f * w, 0.52f * h)
            lineTo(0.24f * w, 0.54f * h)
        },
        riverColor,
        style = riverStroke
    )
    drawPath(
        Path().apply {
            moveTo(0.30f * w, 0.62f * h)
            quadraticTo(0.44f * w, 0.65f * h, 0.57f * w, 0.67f * h)
        },
        riverColor,
        style = riverStroke
    )
    drawPath(
        Path().apply {
            moveTo(0.35f * w, 0.81f * h)
            lineTo(0.48f * w, 0.83f * h)
        },
        riverColor,
        style = riverStroke
    )

    val sriLanka = Path().apply {
        moveTo(0.47f * w, 0.92f * h)
        lineTo(0.50f * w, 0.94f * h)
        lineTo(0.49f * w, 0.98f * h)
        lineTo(0.46f * w, 0.96f * h)
        close()
    }
    drawPath(sriLanka, Color(0xFFE0E0E0))
    drawPath(sriLanka, Color(0xFF90A4AE), style = Stroke(width = 1.4f))

    listOf(0.84f to 0.76f, 0.84f to 0.80f, 0.85f to 0.85f).forEach { (ax, ay) ->
        drawCircle(Color(0xFF1E3A5F).copy(alpha = 0.55f), radius = 3f, center = Offset(ax * w, ay * h))
    }
}

private fun DrawScope.drawBoardSymbolMarker(
    center: Offset,
    symbolType: MapSymbolType,
    highlight: Boolean
) {
    val baseRadius = if (highlight) 12f else 7.5f
    val color = when (symbolType) {
        MapSymbolType.MOUNTAIN -> Color(0xFF6D4C41)
        MapSymbolType.RIVER -> Color(0xFF0277BD)
        MapSymbolType.REGION -> Color(0xFF2E7D32)
        MapSymbolType.CITY_CENTER -> Color(0xFF1565C0)
        MapSymbolType.REVOLT_STAR -> Color(0xFFC62828)
    }

    if (highlight) {
        drawCircle(color = color.copy(alpha = 0.25f), radius = baseRadius * 1.9f, center = center)
    }

    when (symbolType) {
        MapSymbolType.MOUNTAIN -> {
            val tri = Path().apply {
                moveTo(center.x, center.y - baseRadius)
                lineTo(center.x - baseRadius, center.y + baseRadius * 0.8f)
                lineTo(center.x + baseRadius, center.y + baseRadius * 0.8f)
                close()
            }
            drawPath(tri, color)
            drawPath(tri, Color.White, style = Stroke(width = 2f))
        }
        MapSymbolType.REGION -> {
            drawCircle(color = color.copy(alpha = 0.45f), radius = baseRadius * 1.25f, center = center)
            drawCircle(color = color, radius = baseRadius * 1.25f, center = center, style = Stroke(width = 2.4f))
        }
        else -> {
            drawCircle(color = color, radius = baseRadius, center = center)
            drawCircle(color = Color.White, radius = baseRadius * 0.42f, center = center)
        }
    }
}
