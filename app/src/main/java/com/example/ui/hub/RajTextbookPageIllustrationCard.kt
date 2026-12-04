package com.example.ui.hub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.textbook.WbbseOfficialTextbook
import com.example.data.textbook.WbbseTextbookChapter
import com.example.data.textbook.WbbseTextbookPage
import com.example.model.ReadingDiagramType
import com.example.model.WbbseSubject
import com.example.ui.reading.diagramLegendSpec
import com.example.ui.reading.drawDiagramArtwork

/**
 * Interactive, responsive 2D Vector/Canvas Illustration Card rendered right above the textbook
 * summary card on every page inside the "Raj" WBBSE Class 10 Official Textbook Reader.
 *
 * Dynamically matches the active subject, chapter, and page topic:
 * - ভৌতবিজ্ঞান ও জীবনবিজ্ঞান: Scientific 2D diagrams (Boyle's law P-V graph, light refraction/lenses,
 *   atmosphere layers, electric circuit, neuron/cell structure, chromosome & mitosis, DNA helix).
 * - গণিত ও ভূগোল: Geometric figures/trigonometry triangles, parabola/mensuration 2D figures, and
 *   geographical cross-sections (river erosion/deposition, atmosphere layers, India map outline).
 * - বাংলা, ইংরেজি, ইতিহাস ও সাহিত্য/ব্যাকরণ: Clean thematic 2D story scenes, historical timelines,
 *   and interactive 2D grammar/concept flowcharts.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RajTextbookPage2dIllustrationCard(
    book: WbbseOfficialTextbook,
    chapter: WbbseTextbookChapter,
    page: WbbseTextbookPage,
    pageIndex: Int,
    onSelectConceptForHighlight: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val resolvedDiagramType = remember(chapter.id, page.pageNumber, pageIndex) {
        resolvePageMatchedDiagramType(
            subject = book.subject,
            chapterDiagramType = chapter.diagramType,
            page = page,
            pageIndex = pageIndex
        )
    }
    var showFlowchartOrAltView by rememberSaveable(chapter.id, page.pageNumber) {
        mutableStateOf(false)
    }
    val activeDiagramType = remember(resolvedDiagramType, showFlowchartOrAltView, book.subject) {
        if (!showFlowchartOrAltView) {
            resolvedDiagramType
        } else {
            resolveAlternateSubjectDiagramType(book.subject, resolvedDiagramType)
        }
    }

    val useGrammarFlowchartCanvas = showFlowchartOrAltView &&
        (book.subject == WbbseSubject.BENGALI || book.subject == WbbseSubject.ENGLISH)

    val spec = remember(activeDiagramType, useGrammarFlowchartCanvas, book.subject) {
        if (useGrammarFlowchartCanvas) {
            grammarFlowchartSpec(book.subject)
        } else {
            diagramLegendSpec(activeDiagramType)
        }
    }

    var focusedTagIndex by rememberSaveable(chapter.id, page.pageNumber, showFlowchartOrAltView) {
        mutableIntStateOf(0)
    }
    val safeFocusIdx = focusedTagIndex.coerceIn(0, (spec.tags.size - 1).coerceAtLeast(0))
    val focusedPair = spec.tags.getOrNull(safeFocusIdx)

    val coverAccent = Color(book.coverAccentHex)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF141E33),
        border = BorderStroke(1.2.dp, coverAccent.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("raj_page_2d_illustration_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top bar: Subject + 2D Diagram Title + Interactive View Switcher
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
                        imageVector = Icons.Rounded.AutoGraph,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${book.subject.bengaliName} ২ডি চিত্র • ${spec.badgeTitleBn}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFDE68A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Interactive 2D view mode switcher chip (e.g., Story Scene <-> Grammar Flowchart / Alt Diagram)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(0.8.dp, coverAccent.copy(alpha = 0.40f)),
                    modifier = Modifier
                        .clickable {
                            showFlowchartOrAltView = !showFlowchartOrAltView
                            focusedTagIndex = 0
                        }
                        .testTag("raj_page_2d_switch_view_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "২ডি ভিউ পরিবর্তন করুন",
                            tint = coverAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (showFlowchartOrAltView) {
                                "মূল ২ডি চিত্র"
                            } else if (book.subject == WbbseSubject.BENGALI || book.subject == WbbseSubject.ENGLISH) {
                                "ব্যাকরণ প্রবাহচিত্র"
                            } else {
                                "বিকল্প ২ডি ভিউ"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = coverAccent
                        )
                    }
                }
            }

            // Responsive 2D Vector/Canvas Box (136.dp height fits compact mobile screens cleanly without overflow)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(listOf(spec.bgTop, spec.bgBottom)))
                    .clickable {
                        val nextIdx = (safeFocusIdx + 1) % spec.tags.size.coerceAtLeast(1)
                        focusedTagIndex = nextIdx
                        spec.tags.getOrNull(nextIdx)?.first?.let { tagLabel ->
                            onSelectConceptForHighlight(
                                "${spec.badgeTitleBn} ($tagLabel) — ${chapter.diagramCaptionBn.ifBlank { chapter.summaryBn }}"
                            )
                        }
                    }
                    .testTag("raj_page_2d_canvas_box")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (useGrammarFlowchartCanvas) {
                        draw2dGrammarAndStructureFlowchart(
                            subject = book.subject,
                            focusedNodeIndex = safeFocusIdx
                        )
                    } else {
                        drawDiagramArtwork(activeDiagramType)
                        drawInteractiveFocusOverlay(
                            focusedIndex = safeFocusIdx,
                            totalTags = spec.tags.size,
                            accentColor = focusedPair?.second ?: Color(0xFFFBBF24)
                        )
                    }
                }

                // Top-right interactive badge overlay
                Surface(
                    color = Color.Black.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(bottomStart = 10.dp),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = Color(0xFFFDE68A),
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "পৃষ্ঠা ${page.pageNumberBn} • ট্যাপে ফোকাস",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White
                        )
                    }
                }
            }

            // Interactive 2D Legend / Concept Chips (tapping any chip highlights that concept on canvas & in reader)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                spec.tags.forEachIndexed { idx, (label, dotColor) ->
                    val isSelected = idx == safeFocusIdx
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) dotColor.copy(alpha = 0.22f) else Color(0xFF0F172A),
                        border = BorderStroke(
                            width = if (isSelected) 1.2.dp else 0.8.dp,
                            color = if (isSelected) dotColor else dotColor.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .clickable {
                                focusedTagIndex = idx
                                onSelectConceptForHighlight(
                                    "${spec.badgeTitleBn}: $label — ${chapter.diagramCaptionBn.ifBlank { chapter.summaryBn }}"
                                )
                            }
                            .testTag("raj_page_2d_legend_chip_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.85f),
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Mandatory Small Caption under the 2D Illustration
            val captionDetail = remember(chapter.diagramCaptionBn, spec.badgeTitleBn, focusedPair) {
                val baseCaption = chapter.diagramCaptionBn.ifBlank { spec.badgeTitleBn }
                val focusHint = focusedPair?.first?.let { " [$it]" }.orEmpty()
                "চিত্র: অধ্যায়ভিত্তিক ২ডি দৃশ্যকল্প — $baseCaption$focusHint"
            }
            Text(
                text = captionDetail,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1),
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("raj_page_2d_caption")
            )
        }
    }
}

/**
 * Dynamically matches the 2D diagram type to the active subject, chapter, and page keywords
 * so pages discussing specific sub-topics (e.g., Boyle's law, lenses, neuron, chromosome,
 * trigonometry, river landforms, atmosphere layers, India map, timelines) render the exact 2D diagram.
 */
private fun resolvePageMatchedDiagramType(
    subject: WbbseSubject,
    chapterDiagramType: ReadingDiagramType,
    page: WbbseTextbookPage,
    pageIndex: Int
): ReadingDiagramType {
    val pageText = (page.pageHeadingBn + " " + page.paragraphs.joinToString(" ")).lowercase()
    return when (subject) {
        WbbseSubject.PHYSICAL_SCIENCE -> when {
            pageText.contains("বয়েল") || pageText.contains("চার্লস") || pageText.contains("pv") ->
                ReadingDiagramType.PS_GAS_HEAT_GRAPHS
            pageText.contains("লেন্স") || pageText.contains("প্রতিসরণ") || pageText.contains("প্রিজম") || pageText.contains("আলো") ->
                ReadingDiagramType.PS_OPTICS_LENS_PRISM
            pageText.contains("ট্রপোস্ফিয়ার") || pageText.contains("ওজোন") || pageText.contains("বায়ুমণ্ডল") ->
                ReadingDiagramType.PS_ATMOSPHERE_LAYERS
            pageText.contains("তড়িৎ") || pageText.contains("ওহম") || pageText.contains("রোধ") ->
                ReadingDiagramType.PS_ELECTRIC_CIRCUIT
            pageText.contains("জৈব") || pageText.contains("হাইড্রোকার্বন") || pageText.contains("অ্যালকেন") ->
                ReadingDiagramType.PS_ORGANIC_CARBON
            pageText.contains("পরমাণু") || pageText.contains("নিউক্লিয়াস") || pageText.contains("বন্ধন") ->
                ReadingDiagramType.PS_ATOM_BONDING
            else -> chapterDiagramType
        }

        WbbseSubject.LIFE_SCIENCE -> when {
            pageText.contains("নিউরোন") || pageText.contains("স্নায়ু") || pageText.contains("অ্যাক্সন") || pageText.contains("হরমোন") ->
                ReadingDiagramType.LS_NEURON_REFLEX
            pageText.contains("ক্রোমোজোম") || pageText.contains("মাইটোসিস") || pageText.contains("মিয়োসিস") || pageText.contains("কোশ বিভাজন") ->
                ReadingDiagramType.LS_CELL_DIVISION_CHROMOSOME
            pageText.contains("বংশগতি") || pageText.contains("মেন্ডেল") || pageText.contains("dna") || pageText.contains("জিন") ->
                ReadingDiagramType.LS_DNA_HEREDITY
            pageText.contains("অভিব্যক্তি") || pageText.contains("অভিযোজন") || pageText.contains("ডারউইন") ->
                ReadingDiagramType.LS_EVOLUTION_ADAPTATION
            pageText.contains("নাইট্রোজেন") || pageText.contains("দূষণ") || pageText.contains("জীববৈচিত্র্য") ->
                ReadingDiagramType.LS_ECOSYSTEM_NITROGEN
            else -> chapterDiagramType
        }

        WbbseSubject.MATHEMATICS -> when {
            pageText.contains("ত্রিকোণমিতি") || pageText.contains("উন্নতি") || pageText.contains("অবনতি") || pageText.contains("sin") || pageText.contains("tan") ->
                ReadingDiagramType.MATH_TRIG_HEIGHT_DISTANCE
            pageText.contains("স্পর্শক") || pageText.contains("সদৃশ") || pageText.contains("পিথাগোরাস") ->
                ReadingDiagramType.MATH_TANGENT_SIMILARITY
            pageText.contains("বৃত্ত") || pageText.contains("কেন্দ্রস্থ") || pageText.contains("জ্যা") ->
                ReadingDiagramType.MATH_CIRCLE_THEOREM
            pageText.contains("শঙ্কু") || pageText.contains("গোলক") ->
                ReadingDiagramType.MATH_CONE_SPHERE
            pageText.contains("আয়তঘন") || pageText.contains("চোঙ") ->
                ReadingDiagramType.MATH_CUBOID_CYLINDER
            pageText.contains("ওজাইভ") || pageText.contains("মধ্যমা") || pageText.contains("গড়") || pageText.contains("রাশিবিজ্ঞান") ->
                ReadingDiagramType.MATH_STATISTICS_OGIVE
            pageText.contains("সুদ") || pageText.contains("চক্রবৃদ্ধি") || pageText.contains("অংশীদারি") ->
                ReadingDiagramType.MATH_INTEREST_GROWTH
            else -> chapterDiagramType
        }

        WbbseSubject.GEOGRAPHY -> when {
            pageText.contains("নদী") || pageText.contains("হিমবাহ") || pageText.contains("বদ্বীপ") || pageText.contains("ক্ষয়") ->
                ReadingDiagramType.GEO_RIVER_LANDFORMS
            pageText.contains("বায়ুমণ্ডল") || pageText.contains("ওজোন") || pageText.contains("ট্রপোস্ফিয়ার") ->
                ReadingDiagramType.PS_ATMOSPHERE_LAYERS
            pageText.contains("স্রোত") || pageText.contains("জোয়ার") || pageText.contains("ভাটা") || pageText.contains("বায়ুচাপ") ->
                ReadingDiagramType.GEO_MONSOON_OCEAN
            pageText.contains("উপগ্রহ") || pageText.contains("টোপোগ্রাফিক্যাল") || pageText.contains("সমোন্নতি") ->
                ReadingDiagramType.GEO_SATELLITE_TOPO
            pageText.contains("ভারত") || pageText.contains("হিমালয়") || pageText.contains("মৃত্তিকা") || pageText.contains("কৃষি") ->
                ReadingDiagramType.GEO_INDIA_MAP
            else -> chapterDiagramType
        }

        WbbseSubject.HISTORY -> when {
            pageText.contains("গান্ধী") || pageText.contains("স্বাধীনতা") || pageText.contains("বিশ শতক") || pageText.contains("সত্যাগ্রহ") ->
                ReadingDiagramType.HIST_TIMELINE_FREEDOM
            pageText.contains("বিদ্রোহ") || pageText.contains("মহাবিদ্রোহ") || pageText.contains("সিপাহি") ->
                ReadingDiagramType.LIT_HEROIC_FREEDOM
            else -> if (pageIndex % 2 == 0) chapterDiagramType else ReadingDiagramType.HIST_TIMELINE_REFORM
        }

        WbbseSubject.BENGALI, WbbseSubject.ENGLISH -> chapterDiagramType
    }
}

private fun resolveAlternateSubjectDiagramType(
    subject: WbbseSubject,
    current: ReadingDiagramType
): ReadingDiagramType = when (subject) {
    WbbseSubject.PHYSICAL_SCIENCE -> when (current) {
        ReadingDiagramType.PS_GAS_HEAT_GRAPHS -> ReadingDiagramType.PS_OPTICS_LENS_PRISM
        ReadingDiagramType.PS_OPTICS_LENS_PRISM -> ReadingDiagramType.PS_ELECTRIC_CIRCUIT
        ReadingDiagramType.PS_ATMOSPHERE_LAYERS -> ReadingDiagramType.PS_GAS_HEAT_GRAPHS
        else -> ReadingDiagramType.PS_GAS_HEAT_GRAPHS
    }
    WbbseSubject.LIFE_SCIENCE -> when (current) {
        ReadingDiagramType.LS_NEURON_REFLEX -> ReadingDiagramType.LS_CELL_DIVISION_CHROMOSOME
        ReadingDiagramType.LS_CELL_DIVISION_CHROMOSOME -> ReadingDiagramType.LS_DNA_HEREDITY
        else -> ReadingDiagramType.LS_NEURON_REFLEX
    }
    WbbseSubject.MATHEMATICS -> when (current) {
        ReadingDiagramType.MATH_TRIG_HEIGHT_DISTANCE -> ReadingDiagramType.MATH_CIRCLE_THEOREM
        else -> ReadingDiagramType.MATH_TRIG_HEIGHT_DISTANCE
    }
    WbbseSubject.GEOGRAPHY -> when (current) {
        ReadingDiagramType.GEO_RIVER_LANDFORMS -> ReadingDiagramType.GEO_INDIA_MAP
        ReadingDiagramType.GEO_INDIA_MAP -> ReadingDiagramType.PS_ATMOSPHERE_LAYERS
        else -> ReadingDiagramType.GEO_RIVER_LANDFORMS
    }
    WbbseSubject.HISTORY -> when (current) {
        ReadingDiagramType.HIST_TIMELINE_REFORM -> ReadingDiagramType.HIST_TIMELINE_FREEDOM
        else -> ReadingDiagramType.HIST_TIMELINE_REFORM
    }
    WbbseSubject.BENGALI, WbbseSubject.ENGLISH -> current
}

private fun grammarFlowchartSpec(subject: WbbseSubject) = com.example.ui.reading.DiagramLegendSpec(
    badgeTitleBn = if (subject == WbbseSubject.BENGALI) {
        "বাংলা ব্যাকরণ ও সাহিত্য বিশ্লেষণ প্রবাহচিত্র"
    } else {
        "English Grammar & Text Structure Flowchart"
    },
    tags = if (subject == WbbseSubject.BENGALI) {
        listOf(
            "কারক-বিভক্তি ও সমাস" to Color(0xFFF59E0B),
            "বাক্য ও বাচ্য রূপান্তর" to Color(0xFF38BDF8),
            "সাহিত্য প্রেক্ষাপট ও মূলভাব" to Color(0xFF34D399)
        )
    } else {
        listOf(
            "Voice & Narration Change" to Color(0xFFF59E0B),
            "Clause & Joining Flow" to Color(0xFF38BDF8),
            "Theme & Character Arc" to Color(0xFF34D399)
        )
    },
    bgTop = Color(0xFF171631),
    bgBottom = Color(0xFF24204A)
)

/**
 * Custom 2D Vector/Canvas Flowchart renderer for Bengali/English Grammar & Literary Structure.
 */
private fun DrawScope.draw2dGrammarAndStructureFlowchart(
    subject: WbbseSubject,
    focusedNodeIndex: Int
) {
    val w = size.width
    val h = size.height
    if (w <= 2f || h <= 2f) return

    val nodeColors = listOf(
        Color(0xFFF59E0B),
        Color(0xFF38BDF8),
        Color(0xFF34D399)
    )

    // Subtle background grid lines
    val gridColor = Color.White.copy(alpha = 0.06f)
    for (i in 1..6) {
        drawLine(gridColor, Offset(w * i / 7f, 10f), Offset(w * i / 7f, h - 10f), 1f)
    }

    val topCenter = Offset(w * 0.50f, h * 0.25f)
    val leftBranch = Offset(w * 0.22f, h * 0.72f)
    val midBranch = Offset(w * 0.50f, h * 0.72f)
    val rightBranch = Offset(w * 0.78f, h * 0.72f)
    val branches = listOf(leftBranch, midBranch, rightBranch)

    // Connector paths from root node to 3 grammar/literary branches
    branches.forEachIndexed { idx, target ->
        val c = nodeColors[idx % nodeColors.size]
        val isFocused = idx == focusedNodeIndex
        val path = Path().apply {
            moveTo(topCenter.x, topCenter.y + 16f)
            cubicTo(
                topCenter.x,
                (topCenter.y + target.y) * 0.5f,
                target.x,
                (topCenter.y + target.y) * 0.5f,
                target.x,
                target.y - 18f
            )
        }
        drawPath(
            path = path,
            color = if (isFocused) c else c.copy(alpha = 0.55f),
            style = Stroke(
                width = if (isFocused) 4.5f else 2.5f,
                cap = StrokeCap.Round,
                pathEffect = if (isFocused) null else PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
            )
        )
    }

    // Root Node (Chapter / Grammar Root)
    val rootW = (w * 0.34f).coerceIn(90f, 170f)
    val rootH = 30f
    drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(topCenter.x - rootW / 2f, topCenter.y - rootH / 2f),
        size = Size(rootW, rootH),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = if (subject == WbbseSubject.BENGALI) Color(0xFFF59E0B) else Color(0xFF60A5FA),
        topLeft = Offset(topCenter.x - rootW / 2f, topCenter.y - rootH / 2f),
        size = Size(rootW, rootH),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 2.8f)
    )
    drawCircle(
        color = Color(0xFFFDE68A),
        radius = 5.5f,
        center = Offset(topCenter.x - rootW * 0.32f, topCenter.y)
    )
    drawLine(
        color = Color.White.copy(alpha = 0.85f),
        start = Offset(topCenter.x - rootW * 0.20f, topCenter.y),
        end = Offset(topCenter.x + rootW * 0.34f, topCenter.y),
        strokeWidth = 3.5f,
        cap = StrokeCap.Round
    )

    // 3 Child Flowchart Nodes
    val childW = (w * 0.23f).coerceIn(64f, 120f)
    val childH = 34f
    branches.forEachIndexed { idx, center ->
        val c = nodeColors[idx % nodeColors.size]
        val isFocused = idx == focusedNodeIndex
        if (isFocused) {
            drawRoundRect(
                color = c.copy(alpha = 0.22f),
                topLeft = Offset(center.x - childW / 2f - 5f, center.y - childH / 2f - 5f),
                size = Size(childW + 10f, childH + 10f),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(center.x - childW / 2f, center.y - childH / 2f),
            size = Size(childW, childH),
            cornerRadius = CornerRadius(9f, 9f)
        )
        drawRoundRect(
            color = c,
            topLeft = Offset(center.x - childW / 2f, center.y - childH / 2f),
            size = Size(childW, childH),
            cornerRadius = CornerRadius(9f, 9f),
            style = Stroke(width = if (isFocused) 3.2f else 1.8f)
        )
        // Stylized node content bars inside each flowchart box
        drawCircle(c, 5f, Offset(center.x - childW * 0.32f, center.y))
        drawLine(
            color = Color.White.copy(alpha = if (isFocused) 0.95f else 0.70f),
            start = Offset(center.x - childW * 0.16f, center.y - 4f),
            end = Offset(center.x + childW * 0.34f, center.y - 4f),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = c.copy(alpha = 0.80f),
            start = Offset(center.x - childW * 0.16f, center.y + 5f),
            end = Offset(center.x + childW * 0.22f, center.y + 5f),
            strokeWidth = 2.4f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Draws a subtle interactive focus indicator ring on the active 2D canvas zone corresponding to the selected legend chip.
 */
private fun DrawScope.drawInteractiveFocusOverlay(
    focusedIndex: Int,
    totalTags: Int,
    accentColor: Color
) {
    val w = size.width
    val h = size.height
    if (w <= 2f || h <= 2f || totalTags <= 0) return

    val normX = when (focusedIndex % 3) {
        0 -> 0.26f
        1 -> 0.52f
        else -> 0.76f
    }
    val normY = if (focusedIndex % 2 == 0) 0.44f else 0.58f
    val target = Offset(w * normX, h * normY)

    drawCircle(
        color = accentColor.copy(alpha = 0.18f),
        radius = 22f,
        center = target
    )
    drawCircle(
        color = accentColor.copy(alpha = 0.75f),
        radius = 14f,
        center = target,
        style = Stroke(
            width = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))
        )
    )
}
