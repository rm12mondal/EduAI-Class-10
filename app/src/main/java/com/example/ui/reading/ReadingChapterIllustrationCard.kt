package com.example.ui.reading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ReadingChapterContent
import com.example.model.ReadingDiagramType
import com.example.ui.theme.DarkSlateCard
import com.example.ui.theme.DarkSlateContainerLow
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.OffWhiteText
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.WarmAmberQuiz
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal data class DiagramLegendSpec(
    val badgeTitleBn: String,
    val tags: List<Pair<String, Color>>,
    val bgTop: Color,
    val bgBottom: Color
)

/**
 * Lightweight, zero-bloat 2D Jetpack Compose Canvas Illustration & Diagram Card.
 * Renders clean, colorful educational diagrams for ALL 30 WBBSE Class 10 ReadingDiagramTypes
 * using DrawScope size coordinates and crisp Bengali legend chips (zero raster image bloat).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadingChapterIllustrationCard(
    chapter: ReadingChapterContent,
    modifier: Modifier = Modifier
) {
    val spec = remember(chapter.diagramType) { diagramLegendSpec(chapter.diagramType) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DarkSlateCard,
        border = BorderStroke(1.dp, RoyalBlueStudy.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("reading_diagram_card_${chapter.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoGraph,
                    contentDescription = null,
                    tint = WarmAmberQuiz,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "২ডি চিত্র ও ধারণা • ${spec.badgeTitleBn}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = WarmAmberQuiz
                )
            }

            // 2D Vector Canvas Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(spec.bgTop, spec.bgBottom)))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawDiagramArtwork(chapter.diagramType)
                }
            }

            // Crisp Bengali Legend Tags (guaranteed clean Bengali shaping on every device)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                spec.tags.forEach { (label, dotColor) ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DarkSlateContainerLow,
                        border = BorderStroke(0.8.dp, dotColor.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(dotColor)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = OffWhiteText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (chapter.diagramCaptionBn.isNotBlank()) {
                Text(
                    text = chapter.diagramCaptionBn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlateText,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

internal fun diagramLegendSpec(type: ReadingDiagramType): DiagramLegendSpec = when (type) {
    ReadingDiagramType.MATH_QUADRATIC_PARABOLA -> DiagramLegendSpec(
        "দ্বিঘাত বক্ররেখা ও বীজ",
        listOf("পরাবৃত্ত y=ax²+bx+c" to Color(0xFF38BDF8), "বীজদ্বয় α, β" to Color(0xFFF59E0B), "শীর্ষবিন্দু (−b/2a)" to Color(0xFF34D399)),
        Color(0xFF0C1930), Color(0xFF132645)
    )
    ReadingDiagramType.MATH_INTEREST_GROWTH -> DiagramLegendSpec(
        "সরল বনাম চক্রবৃদ্ধি সুদ",
        listOf("চক্রবৃদ্ধি A=P(1+r/100)ⁿ" to Color(0xFF34D399), "সরল সুদ I=PRT/100" to Color(0xFFF59E0B), "সময় n (বছর)" to Color(0xFF94A3B8)),
        Color(0xFF0B2228), Color(0xFF112A3A)
    )
    ReadingDiagramType.MATH_CIRCLE_THEOREM -> DiagramLegendSpec(
        "বৃত্তস্থ ও কেন্দ্রস্থ কোণ উপপাদ্য",
        listOf("কেন্দ্র O" to Color(0xFFF59E0B), "কেন্দ্রস্থ কোণ 2θ" to Color(0xFF38BDF8), "বৃত্তস্থ কোণ θ" to Color(0xFF34D399), "ব্যাস/জ্যা AB" to Color(0xFFF472B6)),
        Color(0xFF101935), Color(0xFF1A254B)
    )
    ReadingDiagramType.MATH_TANGENT_SIMILARITY -> DiagramLegendSpec(
        "বৃত্তের স্পর্শক ও সদৃশ ত্রিভুজ",
        listOf("ব্যাসার্ধ OP ⊥ স্পর্শক" to Color(0xFFF59E0B), "বহিঃস্থ বিন্দু PA = PB" to Color(0xFF34D399), "সমকোণ ৯০°" to Color(0xFFFB7185)),
        Color(0xFF151736), Color(0xFF231F4E)
    )
    ReadingDiagramType.MATH_CUBOID_CYLINDER -> DiagramLegendSpec(
        "আয়তঘন ও লম্ব বৃত্তাকার চোঙ",
        listOf("আয়তঘন (l×b×h)" to Color(0xFF38BDF8), "চোঙের আয়তন πr²h" to Color(0xFF34D399), "বক্রতল 2πrh" to Color(0xFFF59E0B)),
        Color(0xFF0E1D33), Color(0xFF172E4C)
    )
    ReadingDiagramType.MATH_CONE_SPHERE -> DiagramLegendSpec(
        "লম্ব বৃত্তাকার শঙ্কু ও গোলক",
        listOf("শঙ্কু: l²=r²+h², V=⅓πr²h" to Color(0xFFF59E0B), "গোলক: V=⁴⁄₃πr³" to Color(0xFF38BDF8), "বক্রতল 4πr²" to Color(0xFFA78BFA)),
        Color(0xFF161838), Color(0xFF232550)
    )
    ReadingDiagramType.MATH_TRIG_HEIGHT_DISTANCE -> DiagramLegendSpec(
        "উন্নতি-অবনতি কোণ ও ত্রিকোণমিতি",
        listOf("লম্ব (উচ্চতা h)" to Color(0xFF34D399), "ভূমি (দূরত্ব d)" to Color(0xFF38BDF8), "উন্নতি কোণ θ (tan θ=h/d)" to Color(0xFFF59E0B)),
        Color(0xFF0C202E), Color(0xFF153447)
    )
    ReadingDiagramType.MATH_STATISTICS_OGIVE -> DiagramLegendSpec(
        "রাশিবিজ্ঞান — ক্রমযৌগিক ওজাইভ ও স্তম্ভচিত্র",
        listOf("ক্রমযৌগিক পরিসংখ্যা (ওজাইভ)" to Color(0xFFF59E0B), "পরিসংখ্যা স্তম্ভ" to Color(0xFF38BDF8), "মধ্যমা (N/2)" to Color(0xFF34D399)),
        Color(0xFF111C33), Color(0xFF1A2A48)
    )
    ReadingDiagramType.PS_ATMOSPHERE_LAYERS -> DiagramLegendSpec(
        "বায়ুমণ্ডলের স্তর ও ওজোন বলয়",
        listOf("ট্রপোস্ফিয়ার (০–১৮ কিমি)" to Color(0xFF38BDF8), "ওজোন স্তর O₃ (স্ট্র্যাটোস্ফিয়ার)" to Color(0xFF34D399), "UV রশ্মি শোষণ" to Color(0xFFF59E0B)),
        Color(0xFF09142B), Color(0xFF16325C)
    )
    ReadingDiagramType.PS_GAS_HEAT_GRAPHS -> DiagramLegendSpec(
        "বয়েল ও চার্লসের সূত্র লেখচিত্র",
        listOf("বয়েল: P-V সমপরাবৃত্ত" to Color(0xFF38BDF8), "চার্লস: V-t সরলরেখা" to Color(0xFF34D399), "পরম শূন্য −273°C" to Color(0xFFFB7185)),
        Color(0xFF111930), Color(0xFF1C2745)
    )
    ReadingDiagramType.PS_OPTICS_LENS_PRISM -> DiagramLegendSpec(
        "উত্তল লেন্স ও প্রিজমে আলোর বিচ্ছুরণ",
        listOf("সমান্তরাল রশ্মি → ফোকাস F" to Color(0xFFF59E0B), "প্রিজম" to Color(0xFF94A3B8), "৭ বর্ণ (বেনীআসহকলা)" to Color(0xFF38BDF8)),
        Color(0xFF0F1329), Color(0xFF1C1F42)
    )
    ReadingDiagramType.PS_ELECTRIC_CIRCUIT -> DiagramLegendSpec(
        "তড়িৎ বর্তনী (V = IR) ও তড়িৎবিশ্লেষণ",
        listOf("ব্যাটারি (+ / −)" to Color(0xFFFB7185), "রোধ R₁, R₂" to Color(0xFFF59E0B), "তড়িৎপ্রবাহ I" to Color(0xFF34D399)),
        Color(0xFF111A2E), Color(0xFF1B2B44)
    )
    ReadingDiagramType.PS_ATOM_BONDING -> DiagramLegendSpec(
        "পরমাণুর নিউক্লিয়াস ও রাসায়নিক বন্ধন",
        listOf("নিউক্লিয়াস (p⁺, n⁰)" to Color(0xFFFB7185), "ইলেকট্রন কক্ষপথ" to Color(0xFF38BDF8), "আয়নীয়/সমযোজী বন্ধন" to Color(0xFF34D399)),
        Color(0xFF141533), Color(0xFF21204E)
    )
    ReadingDiagramType.PS_ORGANIC_CARBON -> DiagramLegendSpec(
        "কার্বনের শৃঙ্খল ও হাইড্রোকার্বন বন্ধন",
        listOf("কার্বন (C) চতুঃযোজ্যতা" to Color(0xFFF59E0B), "হাইড্রোজেন (H)" to Color(0xFF38BDF8), "C–C / C=C / C≡C" to Color(0xFF34D399)),
        Color(0xFF121C2D), Color(0xFF1E2D45)
    )
    ReadingDiagramType.LS_NEURON_REFLEX -> DiagramLegendSpec(
        "আদর্শ নিউরোন ও স্নায়ুস্পন্দন প্রবাহ",
        listOf("ডেনড্রন ও কোশদেহ" to Color(0xFFF472B6), "অ্যাক্সন ও মায়েলিন আবরণী" to Color(0xFF38BDF8), "প্রান্তবুরুশ (সাইন্যাপ্স)" to Color(0xFFF59E0B)),
        Color(0xFF17132E), Color(0xFF281D4A)
    )
    ReadingDiagramType.LS_CELL_DIVISION_CHROMOSOME -> DiagramLegendSpec(
        "ক্রোমোজোম ও মাইটোসিস বিভাজন",
        listOf("ক্রোমাটিড ও সেন্ট্রোমিয়ার" to Color(0xFF34D399), "বেমতন্তু (Spindle)" to Color(0xFF38BDF8), "মেরুমুখী চলন" to Color(0xFFF59E0B)),
        Color(0xFF0E2326), Color(0xFF16383E)
    )
    ReadingDiagramType.LS_DNA_HEREDITY -> DiagramLegendSpec(
        "DNA দ্বি-তন্ত্রী ও মেন্ডেল চেকার বোর্ড",
        listOf("DNA হেলিক্স (A=T, G≡C)" to Color(0xFF38BDF8), "চেকার বোর্ড (TT, Tt, tt)" to Color(0xFF34D399), "ফিনোটাইপ ৩:১" to Color(0xFFF59E0B)),
        Color(0xFF0E1D34), Color(0xFF183152)
    )
    ReadingDiagramType.LS_EVOLUTION_ADAPTATION -> DiagramLegendSpec(
        "অভিব্যক্তি ও জীবের অভিযোজন",
        listOf("২→৩→৪ প্রকোষ্ঠ হৃদপিণ্ড" to Color(0xFFFB7185), "ক্যাকটাস পর্ণকাণ্ড" to Color(0xFF34D399), "সুন্দরীর শ্বাসমূল" to Color(0xFFF59E0B)),
        Color(0xFF11241E), Color(0xFF19382F)
    )
    ReadingDiagramType.LS_ECOSYSTEM_NITROGEN -> DiagramLegendSpec(
        "নাইট্রোজেন চক্র ও পরিবেশ সংরক্ষণ",
        listOf("বায়ুমণ্ডলীয় N₂" to Color(0xFF38BDF8), "স্থিতিকরণ (রাইজোবিয়াম)" to Color(0xFF34D399), "নাইট্রিফিকেশন ↔ ডিনাইট্রিফিকেশন" to Color(0xFFF59E0B)),
        Color(0xFF0C2422), Color(0xFF143A37)
    )
    ReadingDiagramType.GEO_RIVER_LANDFORMS -> DiagramLegendSpec(
        "নদীর তিন গতি ও সৃষ্ট ভূমিরূপ",
        listOf("উচ্চগতি (V-উপত্যকা)" to Color(0xFF94A3B8), "মধ্যগতি (অশ্বক্ষুরাকৃতি হ্রদ)" to Color(0xFF38BDF8), "নিম্নগতি (বদ্বীপ)" to Color(0xFF34D399)),
        Color(0xFF0C202E), Color(0xFF18384A)
    )
    ReadingDiagramType.GEO_MONSOON_OCEAN -> DiagramLegendSpec(
        "বায়ুচাপ বলয়, সমুদ্রস্রোত ও জোয়ার-ভাটা",
        listOf("উষ্ণ স্রোত / আয়ন বায়ু" to Color(0xFFFB7185), "শীতল স্রোত" to Color(0xFF38BDF8), "চাঁদ-সূর্য সিজিগি" to Color(0xFFF59E0B)),
        Color(0xFF091B33), Color(0xFF123057)
    )
    ReadingDiagramType.GEO_INDIA_MAP -> DiagramLegendSpec(
        "ভারতের ভূপ্রকৃতি ও প্রধান অঞ্চল",
        listOf("উত্তরের হিমালয়" to Color(0xFFE2E8F0), "গাঙ্গেয় সমভূমি" to Color(0xFF34D399), "দাক্ষিণাত্য মালভূমি" to Color(0xFFF59E0B), "আরব সাগর ও বঙ্গোপসাগর" to Color(0xFF38BDF8)),
        Color(0xFF0C1F33), Color(0xFF13334F)
    )
    ReadingDiagramType.GEO_SATELLITE_TOPO -> DiagramLegendSpec(
        "কৃত্রিম উপগ্রহ রিমোট সেন্সিং ও সমোন্নতি রেখা",
        listOf("কৃত্রিম উপগ্রহ (IRS/INSAT)" to Color(0xFFF59E0B), "সেন্সর রশ্মি" to Color(0xFF38BDF8), "সমোন্নতি রেখা (Contour)" to Color(0xFF34D399)),
        Color(0xFF0B142B), Color(0xFF162547)
    )
    ReadingDiagramType.HIST_TIMELINE_REFORM -> DiagramLegendSpec(
        "উনিশ শতকের ঐতিহাসিক কালপঞ্জি",
        listOf("নবজাগরণ ও শিক্ষা" to Color(0xFFF59E0B), "কৃষক-আদিবাসী প্রতিরোধ" to Color(0xFFFB7185), "জাতীয়তাবাদ ও বিজ্ঞান" to Color(0xFF34D399)),
        Color(0xFF231814), Color(0xFF38261E)
    )
    ReadingDiagramType.HIST_TIMELINE_FREEDOM -> DiagramLegendSpec(
        "বিশ শতকের স্বাধীনতা সংগ্রাম কালপঞ্জি",
        listOf("গণ-আন্দোলন ও সত্যাগ্রহ" to Color(0xFFF59E0B), "বিপ্লবী ও নারী-ছাত্রশক্তি" to Color(0xFFFB7185), "১৯৪৭ স্বাধীনতা ও সংহতি" to Color(0xFF34D399)),
        Color(0xFF1F1624), Color(0xFF33203A)
    )
    ReadingDiagramType.LIT_VILLAGE_WRITER -> DiagramLegendSpec(
        "সাহিত্য দৃশ্য — গ্রামীণ জীবন, খাতা ও কলম",
        listOf("বাংলা/ইংরেজি গদ্য দৃশ্য" to Color(0xFFF59E0B), "গ্রামীণ পটভূমি" to Color(0xFF34D399), "খাতা ও কলম" to Color(0xFF38BDF8)),
        Color(0xFF1D1B30), Color(0xFF2F2849)
    )
    ReadingDiagramType.LIT_RIVER_SEA_NATURE -> DiagramLegendSpec(
        "সাহিত্য দৃশ্য — নদী, সমুদ্র, পাহাড় ও প্রকৃতি",
        listOf("সমুদ্র ও ঢেউ" to Color(0xFF38BDF8), "অরণ্য ও পাহাড়" to Color(0xFF34D399), "সূর্যাস্ত ও আকাশ" to Color(0xFFF59E0B)),
        Color(0xFF121C38), Color(0xFF1E3A5F)
    )
    ReadingDiagramType.LIT_SWIMMING_POOL_KONI -> DiagramLegendSpec(
        "কোনি — সুইমিং পুল ও 'ফাইট কোনি ফাইট'",
        listOf("জুপিটার সুইমিং লেন" to Color(0xFF38BDF8), "ক্ষিদদা-র স্টপওয়াচ" to Color(0xFFF59E0B), "অদম্য লড়াই" to Color(0xFF34D399)),
        Color(0xFF0A243B), Color(0xFF0E4466)
    )
    ReadingDiagramType.LIT_HEROIC_FREEDOM -> DiagramLegendSpec(
        "ঐতিহাসিক ও বীরত্বের দৃশ্য — দুর্গ, মশাল ও সংগ্রাম",
        listOf("দুর্গ ও বিপ্লব" to Color(0xFFF59E0B), "শিকল ভাঙার মশাল" to Color(0xFFFB7185), "অখণ্ড বাংলা ও মুক্তি" to Color(0xFF34D399)),
        Color(0xFF29141C), Color(0xFF421E28)
    )
    ReadingDiagramType.LIT_FRIENDSHIP_FESTIVAL -> DiagramLegendSpec(
        "সাহিত্য দৃশ্য — বন্ধুত্ব, ঘুড়ি, শৈশব ও উৎসব",
        listOf("বন্ধুত্ব ও আনন্দ" to Color(0xFFF59E0B), "আকাশে ঘুড়ি/মেঘ" to Color(0xFF38BDF8), "সবুজ মাঠ" to Color(0xFF34D399)),
        Color(0xFF13223D), Color(0xFF1F3B63)
    )
}

internal fun DrawScope.drawDiagramArtwork(type: ReadingDiagramType) {
    if (size.width <= 2f || size.height <= 2f) return
    when (type) {
        ReadingDiagramType.MATH_QUADRATIC_PARABOLA -> drawQuadraticParabola()
        ReadingDiagramType.MATH_INTEREST_GROWTH -> drawInterestGrowth()
        ReadingDiagramType.MATH_CIRCLE_THEOREM -> drawCircleTheorem()
        ReadingDiagramType.MATH_TANGENT_SIMILARITY -> drawTangentSimilarity()
        ReadingDiagramType.MATH_CUBOID_CYLINDER -> drawCuboidCylinder()
        ReadingDiagramType.MATH_CONE_SPHERE -> drawConeSphere()
        ReadingDiagramType.MATH_TRIG_HEIGHT_DISTANCE -> drawTrigHeightDistance()
        ReadingDiagramType.MATH_STATISTICS_OGIVE -> drawStatisticsOgive()

        ReadingDiagramType.PS_ATMOSPHERE_LAYERS -> drawAtmosphereLayers()
        ReadingDiagramType.PS_GAS_HEAT_GRAPHS -> drawGasHeatGraphs()
        ReadingDiagramType.PS_OPTICS_LENS_PRISM -> drawOpticsLensPrism()
        ReadingDiagramType.PS_ELECTRIC_CIRCUIT -> drawElectricCircuit()
        ReadingDiagramType.PS_ATOM_BONDING -> drawAtomBonding()
        ReadingDiagramType.PS_ORGANIC_CARBON -> drawOrganicCarbon()

        ReadingDiagramType.LS_NEURON_REFLEX -> drawNeuronReflex()
        ReadingDiagramType.LS_CELL_DIVISION_CHROMOSOME -> drawCellDivisionChromosome()
        ReadingDiagramType.LS_DNA_HEREDITY -> drawDnaHeredity()
        ReadingDiagramType.LS_EVOLUTION_ADAPTATION -> drawEvolutionAdaptation()
        ReadingDiagramType.LS_ECOSYSTEM_NITROGEN -> drawEcosystemNitrogen()

        ReadingDiagramType.GEO_RIVER_LANDFORMS -> drawRiverLandforms()
        ReadingDiagramType.GEO_MONSOON_OCEAN -> drawMonsoonOcean()
        ReadingDiagramType.GEO_INDIA_MAP -> drawStylizedIndiaMap()
        ReadingDiagramType.GEO_SATELLITE_TOPO -> drawSatelliteTopo()

        ReadingDiagramType.HIST_TIMELINE_REFORM -> drawHistoryTimeline(isFreedom = false)
        ReadingDiagramType.HIST_TIMELINE_FREEDOM -> drawHistoryTimeline(isFreedom = true)

        ReadingDiagramType.LIT_VILLAGE_WRITER -> drawLitVillageWriter()
        ReadingDiagramType.LIT_RIVER_SEA_NATURE -> drawLitRiverSeaNature()
        ReadingDiagramType.LIT_SWIMMING_POOL_KONI -> drawLitSwimmingPoolKoni()
        ReadingDiagramType.LIT_HEROIC_FREEDOM -> drawLitHeroicFreedom()
        ReadingDiagramType.LIT_FRIENDSHIP_FESTIVAL -> drawLitFriendshipFestival()
    }
}

// ==================== MATH DIAGRAMS ====================

private fun DrawScope.drawQuadraticParabola() {
    val w = size.width
    val h = size.height
    val gridColor = Color.White.copy(alpha = 0.08f)
    for (i in 1..7) {
        drawLine(gridColor, Offset(w * i / 8f, 12f), Offset(w * i / 8f, h - 12f), 1f)
    }
    for (j in 1..4) {
        drawLine(gridColor, Offset(18f, h * j / 5f), Offset(w - 18f, h * j / 5f), 1f)
    }
    val axisY = h * 0.62f
    val axisX = w * 0.50f
    drawLine(Color(0xFF94A3B8), Offset(24f, axisY), Offset(w - 24f, axisY), 2.5f)
    drawLine(Color(0xFF94A3B8), Offset(axisX, 16f), Offset(axisX, h - 14f), 2.5f)

    // Parabola curve y = a(x - h)^2 + k
    val path = Path()
    val vertexX = w * 0.52f
    val vertexY = h * 0.84f
    val steps = 40
    for (i in 0..steps) {
        val t = -1f + 2f * (i.toFloat() / steps)
        val x = vertexX + t * (w * 0.32f)
        val y = vertexY - t * t * (h * 0.68f)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path, Color(0xFF38BDF8), style = Stroke(width = 5f, cap = StrokeCap.Round))

    // Roots alpha, beta where curve crosses axisY
    val denom = (h * 0.68f).coerceAtLeast(1f)
    val rootDx = w * 0.32f * kotlin.math.sqrt(((vertexY - axisY) / denom).coerceAtLeast(0.01f))
    drawCircle(Color(0xFFF59E0B), 8f, Offset(vertexX - rootDx, axisY))
    drawCircle(Color(0xFFF59E0B), 8f, Offset(vertexX + rootDx, axisY))
    // Vertex highlight
    drawCircle(Color(0xFF34D399), 8f, Offset(vertexX, vertexY))
}

private fun DrawScope.drawInterestGrowth() {
    val w = size.width
    val h = size.height
    val baseY = h * 0.84f
    val leftX = w * 0.12f
    val rightX = w * 0.90f
    drawLine(Color(0xFF94A3B8), Offset(leftX, baseY), Offset(rightX, baseY), 2.5f)
    drawLine(Color(0xFF94A3B8), Offset(leftX, 18f), Offset(leftX, baseY), 2.5f)

    // Simple Interest straight line
    drawLine(Color(0xFFF59E0B), Offset(leftX, baseY - h * 0.16f), Offset(rightX - 16f, baseY - h * 0.44f), 4f)

    // Compound Interest exponential curve + shaded area
    val curve = Path()
    val fill = Path()
    fill.moveTo(leftX, baseY)
    val n = 24
    for (i in 0..n) {
        val t = i.toFloat() / n
        val x = leftX + t * (rightX - leftX - 16f)
        val y = baseY - h * (0.16f + 0.56f * t * t)
        if (i == 0) curve.moveTo(x, y) else curve.lineTo(x, y)
        fill.lineTo(x, y)
    }
    fill.lineTo(rightX - 16f, baseY)
    fill.close()
    drawPath(fill, Color(0xFF34D399).copy(alpha = 0.18f))
    drawPath(curve, Color(0xFF34D399), style = Stroke(width = 5f, cap = StrokeCap.Round))

    // Yearly milestone dots
    for (k in 1..4) {
        val t = k / 4f
        val x = leftX + t * (rightX - leftX - 16f)
        val y = baseY - h * (0.16f + 0.56f * t * t)
        drawCircle(Color(0xFF34D399), 6f, Offset(x, y))
    }
}

private fun DrawScope.drawCircleTheorem() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = minOf(size.width, size.height) * 0.39f

    drawCircle(Color(0xFF38BDF8).copy(alpha = 0.10f), r, Offset(cx, cy))
    drawCircle(Color(0xFF38BDF8), r, Offset(cx, cy), style = Stroke(width = 4f))

    val a = Offset(cx + r * cos(2.45).toFloat(), cy + r * sin(2.45).toFloat())
    val b = Offset(cx + r * cos(0.70).toFloat(), cy + r * sin(0.70).toFloat())
    val p = Offset(cx + r * cos(-1.35).toFloat(), cy + r * sin(-1.35).toFloat())
    val o = Offset(cx, cy)

    // Chord AB
    drawLine(Color(0xFFF472B6), a, b, 3.5f)
    // Central angle AOB (2θ)
    drawLine(Color(0xFFF59E0B), o, a, 3.5f)
    drawLine(Color(0xFFF59E0B), o, b, 3.5f)
    drawArc(
        color = Color(0xFFF59E0B).copy(alpha = 0.45f),
        startAngle = 40f,
        sweepAngle = 100f,
        useCenter = true,
        topLeft = Offset(cx - 26f, cy - 26f),
        size = Size(52f, 52f)
    )
    // Inscribed angle APB (θ)
    drawLine(Color(0xFF34D399), p, a, 3.5f)
    drawLine(Color(0xFF34D399), p, b, 3.5f)

    listOf(o to Color(0xFFF59E0B), a to Color(0xFFF472B6), b to Color(0xFFF472B6), p to Color(0xFF34D399)).forEach { (pt, col) ->
        drawCircle(col, 6.5f, pt)
    }
}

private fun DrawScope.drawTangentSimilarity() {
    val w = size.width
    val h = size.height
    val cx = w * 0.34f
    val cy = h * 0.50f
    val r = h * 0.34f

    drawCircle(Color(0xFF38BDF8).copy(alpha = 0.12f), r, Offset(cx, cy))
    drawCircle(Color(0xFF38BDF8), r, Offset(cx, cy), style = Stroke(width = 4f))

    val extP = Offset(w * 0.80f, cy)
    val dx = (extP.x - cx).coerceAtLeast(1f)
    val angle = kotlin.math.acos((r / dx).coerceIn(-1f, 1f))
    val t1 = Offset(cx + r * cos(angle), cy - r * sin(angle))
    val t2 = Offset(cx + r * cos(angle), cy + r * sin(angle))

    // Radii OT1, OT2 and Center-to-External line OP
    drawLine(Color(0xFFF59E0B), Offset(cx, cy), t1, 3.5f)
    drawLine(Color(0xFFF59E0B), Offset(cx, cy), t2, 3.5f)
    drawLine(
        Color(0xFF94A3B8),
        Offset(cx, cy),
        extP,
        2.5f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
    )
    // Tangents PT1 and PT2 (equal length)
    drawLine(Color(0xFF34D399), extP, t1, 4.5f)
    drawLine(Color(0xFF34D399), extP, t2, 4.5f)

    // Right angle markers near T1 and T2
    drawCircle(Color(0xFFFB7185), 6f, t1)
    drawCircle(Color(0xFFFB7185), 6f, t2)
    drawCircle(Color(0xFFF59E0B), 6f, Offset(cx, cy))
    drawCircle(Color(0xFF34D399), 7f, extP)
}

private fun DrawScope.drawCuboidCylinder() {
    val w = size.width
    val h = size.height
    // Left: 3D wireframe Cuboid
    val x1 = w * 0.10f
    val y1 = h * 0.32f
    val cw = w * 0.25f
    val ch = h * 0.44f
    val dx = w * 0.08f
    val dy = -h * 0.14f

    drawRect(Color(0xFF38BDF8).copy(alpha = 0.12f), Offset(x1, y1), Size(cw, ch))
    drawRect(Color(0xFF38BDF8), Offset(x1, y1), Size(cw, ch), style = Stroke(3.2f))
    drawRect(Color(0xFF38BDF8).copy(alpha = 0.7f), Offset(x1 + dx, y1 + dy), Size(cw, ch), style = Stroke(2.4f))
    drawLine(Color(0xFF38BDF8), Offset(x1, y1), Offset(x1 + dx, y1 + dy), 2.5f)
    drawLine(Color(0xFF38BDF8), Offset(x1 + cw, y1), Offset(x1 + cw + dx, y1 + dy), 2.5f)
    drawLine(Color(0xFF38BDF8), Offset(x1, y1 + ch), Offset(x1 + dx, y1 + ch + dy), 2.5f)
    drawLine(Color(0xFF38BDF8), Offset(x1 + cw, y1 + ch), Offset(x1 + cw + dx, y1 + ch + dy), 2.5f)
    // Space diagonal in amber
    drawLine(Color(0xFFF59E0B), Offset(x1, y1 + ch), Offset(x1 + cw + dx, y1 + dy), 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))

    // Right: Right Circular Cylinder
    val cylL = w * 0.60f
    val cylW = w * 0.26f
    val topY = h * 0.22f
    val botY = h * 0.72f
    val ellH = h * 0.16f
    drawRect(Color(0xFF34D399).copy(alpha = 0.12f), Offset(cylL, topY + ellH / 2f), Size(cylW, botY - topY))
    drawOval(Color(0xFF34D399).copy(alpha = 0.22f), Offset(cylL, topY), Size(cylW, ellH))
    drawOval(Color(0xFF34D399), Offset(cylL, topY), Size(cylW, ellH), style = Stroke(3.2f))
    drawOval(Color(0xFF34D399), Offset(cylL, botY), Size(cylW, ellH), style = Stroke(3.2f))
    drawLine(Color(0xFF34D399), Offset(cylL, topY + ellH / 2f), Offset(cylL, botY + ellH / 2f), 3.2f)
    drawLine(Color(0xFF34D399), Offset(cylL + cylW, topY + ellH / 2f), Offset(cylL + cylW, botY + ellH / 2f), 3.2f)
    // Axis h and radius r
    drawLine(Color(0xFFF59E0B), Offset(cylL + cylW / 2f, topY + ellH / 2f), Offset(cylL + cylW / 2f, botY + ellH / 2f), 2.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 5f)))
    drawLine(Color(0xFFFB7185), Offset(cylL + cylW / 2f, topY + ellH / 2f), Offset(cylL + cylW, topY + ellH / 2f), 3f)
}

private fun DrawScope.drawConeSphere() {
    val w = size.width
    val h = size.height
    // Left: Right Circular Cone
    val apex = Offset(w * 0.27f, h * 0.16f)
    val baseL = w * 0.13f
    val baseW = w * 0.28f
    val baseY = h * 0.70f
    val ellH = h * 0.15f
    val coneFill = Path().apply {
        moveTo(apex.x, apex.y)
        lineTo(baseL, baseY + ellH / 2f)
        lineTo(baseL + baseW, baseY + ellH / 2f)
        close()
    }
    drawPath(coneFill, Color(0xFFF59E0B).copy(alpha = 0.14f))
    drawLine(Color(0xFFF59E0B), apex, Offset(baseL, baseY + ellH / 2f), 3.5f)
    drawLine(Color(0xFFF59E0B), apex, Offset(baseL + baseW, baseY + ellH / 2f), 3.5f)
    drawOval(Color(0xFFF59E0B), Offset(baseL, baseY), Size(baseW, ellH), style = Stroke(3.2f))
    drawLine(Color(0xFF34D399), apex, Offset(apex.x, baseY + ellH / 2f), 2.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 5f)))
    drawLine(Color(0xFF38BDF8), Offset(apex.x, baseY + ellH / 2f), Offset(baseL + baseW, baseY + ellH / 2f), 3f)

    // Right: 3D Sphere with equatorial ellipse
    val sx = w * 0.72f
    val sy = h * 0.50f
    val sr = (h * 0.34f).coerceAtLeast(1f)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFF7DD3FC).copy(alpha = 0.45f), Color(0xFF38BDF8).copy(alpha = 0.14f), Color(0xFF1E3A8A).copy(alpha = 0.2f)),
            center = Offset(sx - sr * 0.3f, sy - sr * 0.3f),
            radius = (sr * 1.4f).coerceAtLeast(1f)
        ),
        radius = sr,
        center = Offset(sx, sy)
    )
    drawCircle(Color(0xFF38BDF8), sr, Offset(sx, sy), style = Stroke(3.5f))
    drawOval(Color(0xFFA78BFA), Offset(sx - sr, sy - sr * 0.32f), Size(sr * 2f, sr * 0.64f), style = Stroke(2.4f))
    drawLine(Color(0xFFF59E0B), Offset(sx, sy), Offset(sx + sr, sy), 3f)
    drawCircle(Color(0xFFF59E0B), 5f, Offset(sx, sy))
}

private fun DrawScope.drawTrigHeightDistance() {
    val w = size.width
    val h = size.height
    val groundY = h * 0.82f
    val towerX = w * 0.72f
    val towerTopY = h * 0.16f
    val obsX = w * 0.18f

    // Ground
    drawLine(Color(0xFF38BDF8), Offset(20f, groundY), Offset(w - 20f, groundY), 4f)
    // Tower / Lighthouse
    drawRect(Color(0xFF34D399).copy(alpha = 0.24f), Offset(towerX - 10f, towerTopY), Size(20f, groundY - towerTopY))
    drawRect(Color(0xFF34D399), Offset(towerX - 10f, towerTopY), Size(20f, groundY - towerTopY), style = Stroke(3f))
    // Right-angle square
    drawRect(Color(0xFFFB7185), Offset(towerX - 24f, groundY - 14f), Size(14f, 14f), style = Stroke(2.5f))
    // Line of sight (Hypotenuse)
    drawLine(Color(0xFFF59E0B), Offset(obsX, groundY), Offset(towerX - 10f, towerTopY), 4f)
    // Angle of elevation arc
    drawArc(
        color = Color(0xFFF59E0B).copy(alpha = 0.45f),
        startAngle = -40f,
        sweepAngle = 40f,
        useCenter = true,
        topLeft = Offset(obsX - 36f, groundY - 36f),
        size = Size(72f, 72f)
    )
    drawCircle(Color(0xFFF59E0B), 6.5f, Offset(obsX, groundY))
    drawCircle(Color(0xFF34D399), 6.5f, Offset(towerX - 10f, towerTopY))
}

private fun DrawScope.drawStatisticsOgive() {
    val w = size.width
    val h = size.height
    val baseY = h * 0.84f
    val leftX = w * 0.12f
    val rightX = w * 0.90f
    drawLine(Color(0xFF94A3B8), Offset(leftX, baseY), Offset(rightX, baseY), 2.5f)
    drawLine(Color(0xFF94A3B8), Offset(leftX, 16f), Offset(leftX, baseY), 2.5f)

    // Histogram bars
    val heights = listOf(0.22f, 0.40f, 0.65f, 0.50f, 0.30f)
    val barW = (rightX - leftX - 20f) / heights.size
    heights.forEachIndexed { idx, frac ->
        val bx = leftX + 10f + idx * barW
        val bh = ((baseY - 22f) * frac).coerceAtLeast(1f)
        drawRoundRect(
            color = Color(0xFF38BDF8).copy(alpha = 0.35f),
            topLeft = Offset(bx + 4f, baseY - bh),
            size = Size((barW - 8f).coerceAtLeast(2f), bh),
            cornerRadius = CornerRadius(6f, 6f)
        )
    }

    // S-shaped Ogive curve
    val ogive = Path()
    val pts = listOf(0.05f, 0.18f, 0.46f, 0.78f, 0.93f, 0.98f)
    pts.forEachIndexed { idx, frac ->
        val x = leftX + (idx.toFloat() / (pts.size - 1)) * (rightX - leftX - 14f)
        val y = baseY - (baseY - 22f) * frac
        if (idx == 0) ogive.moveTo(x, y) else ogive.lineTo(x, y)
    }
    drawPath(ogive, Color(0xFFF59E0B), style = Stroke(4.5f, cap = StrokeCap.Round))

    // Median dashed line at N/2
    val midY = baseY - (baseY - 22f) * 0.50f
    val midX = leftX + 0.44f * (rightX - leftX - 14f)
    drawLine(Color(0xFF34D399), Offset(leftX, midY), Offset(midX, midY), 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
    drawLine(Color(0xFF34D399), Offset(midX, midY), Offset(midX, baseY), 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
    drawCircle(Color(0xFF34D399), 7f, Offset(midX, midY))
}

// ==================== PHYSICAL SCIENCE DIAGRAMS ====================

private fun DrawScope.drawAtmosphereLayers() {
    val w = size.width
    val h = size.height
    val earthCenter = Offset(w * 0.5f, h * 1.48f)
    // Concentric atmosphere arcs
    drawCircle(Color(0xFF1E3A8A).copy(alpha = 0.45f), h * 1.38f, earthCenter)
    drawCircle(Color(0xFF0EA5E9).copy(alpha = 0.30f), h * 1.15f, earthCenter)
    // Ozone layer O3 glowing emerald band
    drawCircle(Color(0xFF34D399), h * 0.98f, earthCenter, style = Stroke(width = 12f))
    drawCircle(Color(0xFF38BDF8).copy(alpha = 0.45f), h * 0.85f, earthCenter)
    // Earth surface
    drawCircle(Color(0xFF15803D), h * 0.70f, earthCenter)

    // Sun & UV rays deflected at Ozone band
    val sun = Offset(w * 0.16f, h * 0.22f)
    drawCircle(Color(0xFFF59E0B), 16f, sun)
    val hit1 = Offset(w * 0.38f, h * 0.51f)
    val hit2 = Offset(w * 0.50f, h * 0.49f)
    drawLine(Color(0xFFF59E0B), Offset(sun.x + 14f, sun.y + 10f), hit1, 3.5f)
    drawLine(Color(0xFFFB7185), hit1, Offset(w * 0.52f, h * 0.18f), 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
    drawLine(Color(0xFFF59E0B), Offset(sun.x + 16f, sun.y + 4f), hit2, 3.5f)
    drawLine(Color(0xFFFB7185), hit2, Offset(w * 0.70f, h * 0.16f), 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
}

private fun DrawScope.drawGasHeatGraphs() {
    val w = size.width
    val h = size.height
    // Left half: Boyle's Law P-V hyperbola
    val lX = w * 0.08f
    val lR = w * 0.44f
    val bY = h * 0.82f
    drawLine(Color(0xFF94A3B8), Offset(lX, bY), Offset(lR, bY), 2.5f)
    drawLine(Color(0xFF94A3B8), Offset(lX, 18f), Offset(lX, bY), 2.5f)
    val hyp = Path()
    for (i in 1..20) {
        val t = i / 20f
        val x = lX + 10f + t * (lR - lX - 16f)
        val y = bY - (h * 0.62f) / (0.28f + t * 2.8f)
        if (i == 1) hyp.moveTo(x, y) else hyp.lineTo(x, y)
    }
    drawPath(hyp, Color(0xFF38BDF8), style = Stroke(4.5f, cap = StrokeCap.Round))

    // Right half: Charles's Law V-t straight line meeting -273°C
    val rL = w * 0.54f
    val rR = w * 0.92f
    val zeroX = w * 0.72f
    drawLine(Color(0xFF94A3B8), Offset(rL, bY), Offset(rR, bY), 2.5f)
    drawLine(Color(0xFF94A3B8), Offset(zeroX, 18f), Offset(zeroX, bY), 2.5f)
    val absZero = Offset(rL + 8f, bY)
    val zeroDegPt = Offset(zeroX, h * 0.50f)
    val highPt = Offset(rR - 8f, h * 0.22f)
    drawLine(Color(0xFF34D399), absZero, zeroDegPt, 3.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
    drawLine(Color(0xFF34D399), zeroDegPt, highPt, 4.5f)
    drawCircle(Color(0xFFFB7185), 7f, absZero)
}

private fun DrawScope.drawOpticsLensPrism() {
    val w = size.width
    val h = size.height
    val midY = h * 0.52f

    // Left: Convex lens converging rays to Focus F
    val lensX = w * 0.24f
    drawLine(Color(0xFF94A3B8).copy(alpha = 0.6f), Offset(14f, midY), Offset(w * 0.48f, midY), 2f)
    drawOval(Color(0xFF38BDF8).copy(alpha = 0.28f), Offset(lensX - 10f, h * 0.16f), Size(20f, h * 0.72f))
    drawOval(Color(0xFF38BDF8), Offset(lensX - 10f, h * 0.16f), Size(20f, h * 0.72f), style = Stroke(2.8f))
    val focus = Offset(w * 0.44f, midY)
    listOf(h * 0.28f, h * 0.76f).forEach { ry ->
        drawLine(Color(0xFFF59E0B), Offset(18f, ry), Offset(lensX, ry), 3f)
        drawLine(Color(0xFFF59E0B), Offset(lensX, ry), focus, 3f)
    }
    drawCircle(Color(0xFFF59E0B), 6f, focus)

    // Right: Glass Prism dispersing white light into VIBGYOR
    val pTop = Offset(w * 0.69f, h * 0.16f)
    val pLeft = Offset(w * 0.56f, h * 0.80f)
    val pRight = Offset(w * 0.82f, h * 0.80f)
    val prism = Path().apply {
        moveTo(pTop.x, pTop.y)
        lineTo(pLeft.x, pLeft.y)
        lineTo(pRight.x, pRight.y)
        close()
    }
    drawPath(prism, Color(0xFFE2E8F0).copy(alpha = 0.16f))
    drawPath(prism, Color(0xFFE2E8F0), style = Stroke(3f))
    // White incident beam
    drawLine(Color.White, Offset(w * 0.49f, h * 0.62f), Offset(w * 0.63f, h * 0.48f), 4f)
    // Dispersed 7 spectrum rays
    val rainbow = listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFEAB308), Color(0xFF22C55E), Color(0xFF38BDF8), Color(0xFF6366F1), Color(0xFFA855F7))
    rainbow.forEachIndexed { idx, col ->
        val endY = h * (0.28f + idx * 0.085f)
        drawLine(col, Offset(w * 0.75f, h * 0.48f), Offset(w * 0.95f, endY), 3.2f)
    }
}

private fun DrawScope.drawElectricCircuit() {
    val w = size.width
    val h = size.height
    val left = w * 0.16f
    val right = w * 0.84f
    val top = h * 0.24f
    val bot = h * 0.78f

    // Outer loop wires
    drawLine(Color(0xFF34D399), Offset(left, top), Offset(w * 0.34f, top), 3.5f)
    drawLine(Color(0xFF34D399), Offset(w * 0.66f, top), Offset(right, top), 3.5f)
    drawLine(Color(0xFF34D399), Offset(left, top), Offset(left, bot), 3.5f)
    drawLine(Color(0xFF34D399), Offset(right, top), Offset(right, bot), 3.5f)
    drawLine(Color(0xFF34D399), Offset(left, bot), Offset(w * 0.46f, bot), 3.5f)
    drawLine(Color(0xFF34D399), Offset(w * 0.54f, bot), Offset(right, bot), 3.5f)

    // Zig-zag Resistor at top
    val zig = Path().apply {
        moveTo(w * 0.34f, top)
        val segs = 6
        val step = (w * 0.32f) / segs
        for (i in 0 until segs) {
            val midX = w * 0.34f + i * step + step * 0.5f
            val peakY = if (i % 2 == 0) top - 14f else top + 14f
            lineTo(midX, peakY)
        }
        lineTo(w * 0.66f, top)
    }
    drawPath(zig, Color(0xFFF59E0B), style = Stroke(4f, cap = StrokeCap.Round))

    // Battery plates at bottom
    drawLine(Color(0xFFFB7185), Offset(w * 0.46f, bot - 18f), Offset(w * 0.46f, bot + 18f), 4.5f)
    drawLine(Color(0xFF38BDF8), Offset(w * 0.54f, bot - 10f), Offset(w * 0.54f, bot + 10f), 6f)

    // Ammeter circle on left branch
    drawCircle(Color(0xFF0F172A), 16f, Offset(left, (top + bot) / 2f))
    drawCircle(Color(0xFF38BDF8), 16f, Offset(left, (top + bot) / 2f), style = Stroke(3f))
    // Bulb / Voltmeter circle on right branch
    drawCircle(Color(0xFFF59E0B).copy(alpha = 0.25f), 16f, Offset(right, (top + bot) / 2f))
    drawCircle(Color(0xFFF59E0B), 16f, Offset(right, (top + bot) / 2f), style = Stroke(3f))
}

private fun DrawScope.drawAtomBonding() {
    val w = size.width
    val h = size.height
    val c1 = Offset(w * 0.36f, h * 0.50f)
    val c2 = Offset(w * 0.64f, h * 0.50f)
    val r1 = h * 0.32f
    val r2 = h * 0.22f

    // Two overlapping covalent/ionic atomic shells
    drawCircle(Color(0xFF38BDF8), r1, c1, style = Stroke(2.8f))
    drawCircle(Color(0xFF38BDF8).copy(alpha = 0.5f), r2, c1, style = Stroke(2f))
    drawCircle(Color(0xFF34D399), r1, c2, style = Stroke(2.8f))
    drawCircle(Color(0xFF34D399).copy(alpha = 0.5f), r2, c2, style = Stroke(2f))

    // Nuclei
    drawCircle(Color(0xFFFB7185), 14f, c1)
    drawCircle(Color(0xFFF59E0B), 14f, c2)

    // Shared bonding electron pair in overlap center
    drawCircle(Color(0xFF34D399), 6.5f, Offset(w * 0.50f, h * 0.40f))
    drawCircle(Color(0xFF38BDF8), 6.5f, Offset(w * 0.50f, h * 0.60f))
    // Outer valence electrons
    drawCircle(Color(0xFF38BDF8), 5.5f, Offset(c1.x - r1, c1.y))
    drawCircle(Color(0xFF34D399), 5.5f, Offset(c2.x + r1, c2.y))
    drawCircle(Color(0xFF38BDF8), 5.5f, Offset(c1.x, c1.y - r1))
    drawCircle(Color(0xFF34D399), 5.5f, Offset(c2.x, c2.y + r1))
}

private fun DrawScope.drawOrganicCarbon() {
    val w = size.width
    val h = size.height
    val midY = h * 0.52f
    val carbons = listOf(w * 0.24f, w * 0.42f, w * 0.60f, w * 0.78f)

    // Single bond, double bond, triple bond progression
    drawLine(Color(0xFF34D399), Offset(carbons[0], midY), Offset(carbons[1], midY), 4f)
    drawLine(Color(0xFF34D399), Offset(carbons[1], midY - 6f), Offset(carbons[2], midY - 6f), 3.5f)
    drawLine(Color(0xFF34D399), Offset(carbons[1], midY + 6f), Offset(carbons[2], midY + 6f), 3.5f)
    drawLine(Color(0xFF34D399), Offset(carbons[2], midY - 8f), Offset(carbons[3], midY - 8f), 3f)
    drawLine(Color(0xFF34D399), Offset(carbons[2], midY), Offset(carbons[3], midY), 3f)
    drawLine(Color(0xFF34D399), Offset(carbons[2], midY + 8f), Offset(carbons[3], midY + 8f), 3f)

    // Hydrogen branches
    carbons.forEachIndexed { idx, cx ->
        if (idx <= 1) {
            drawLine(Color(0xFF38BDF8), Offset(cx, midY), Offset(cx, h * 0.22f), 3f)
            drawCircle(Color(0xFF38BDF8), 7f, Offset(cx, h * 0.20f))
            drawLine(Color(0xFF38BDF8), Offset(cx, midY), Offset(cx, h * 0.82f), 3f)
            drawCircle(Color(0xFF38BDF8), 7f, Offset(cx, h * 0.84f))
        }
        drawCircle(Color(0xFFF59E0B), 13f, Offset(cx, midY))
    }
}

// ==================== LIFE SCIENCE DIAGRAMS ====================

private fun DrawScope.drawNeuronReflex() {
    val w = size.width
    val h = size.height
    val cy = h * 0.50f
    val soma = Offset(w * 0.24f, cy)

    // Dendrites branching out from cell body
    val dendriteAngles = listOf(-2.5, -1.9, -1.2, 1.3, 2.0, 2.6)
    dendriteAngles.forEach { ang ->
        val end = Offset(soma.x + 42f * cos(ang).toFloat(), soma.y + 42f * sin(ang).toFloat())
        drawLine(Color(0xFFF472B6), soma, end, 3f, cap = StrokeCap.Round)
        drawLine(Color(0xFFF472B6), end, Offset(end.x + 12f * cos(ang + 0.4).toFloat(), end.y + 12f * sin(ang + 0.4).toFloat()), 2f)
    }

    // Cell body (Soma) + Nucleus
    drawCircle(Color(0xFFF472B6).copy(alpha = 0.35f), 26f, soma)
    drawCircle(Color(0xFFF472B6), 26f, soma, style = Stroke(3.5f))
    drawCircle(Color(0xFFA855F7), 10f, soma)

    // Long Axon + Myelin Sheath capsules
    val axonStart = Offset(soma.x + 26f, cy)
    val axonEnd = Offset(w * 0.80f, cy)
    drawLine(Color(0xFF38BDF8), axonStart, axonEnd, 4f)
    val sheaths = 4
    val segLen = (axonEnd.x - axonStart.x - 18f) / sheaths
    for (i in 0 until sheaths) {
        val sx = axonStart.x + 8f + i * segLen
        val capsuleW = (segLen - 10f).coerceAtLeast(4f)
        drawRoundRect(
            color = Color(0xFF38BDF8).copy(alpha = 0.35f),
            topLeft = Offset(sx, cy - 12f),
            size = Size(capsuleW, 24f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = Color(0xFF38BDF8),
            topLeft = Offset(sx, cy - 12f),
            size = Size(capsuleW, 24f),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(2.2f)
        )
    }

    // Axon terminals (Synaptic knobs)
    listOf(-0.6, 0.0, 0.6).forEach { ang ->
        val term = Offset(axonEnd.x + 34f * cos(ang).toFloat(), cy + 34f * sin(ang).toFloat())
        drawLine(Color(0xFFF59E0B), axonEnd, term, 3f)
        drawCircle(Color(0xFFF59E0B), 6f, term)
    }
}

private fun DrawScope.drawCellDivisionChromosome() {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    val cy = h * 0.50f

    // Mitotic Cell Membrane
    drawOval(Color(0xFF38BDF8).copy(alpha = 0.12f), Offset(w * 0.14f, h * 0.10f), Size(w * 0.72f, h * 0.80f))
    drawOval(Color(0xFF38BDF8), Offset(w * 0.14f, h * 0.10f), Size(w * 0.72f, h * 0.80f), style = Stroke(3f))

    // Poles (Centrosomes) & Spindle fibers
    val leftPole = Offset(w * 0.22f, cy)
    val rightPole = Offset(w * 0.78f, cy)
    drawCircle(Color(0xFFF59E0B), 7f, leftPole)
    drawCircle(Color(0xFFF59E0B), 7f, rightPole)

    val ys = listOf(h * 0.28f, h * 0.43f, h * 0.58f, h * 0.73f)
    ys.forEach { y ->
        drawLine(Color(0xFF94A3B8).copy(alpha = 0.55f), leftPole, Offset(cx, y), 1.8f)
        drawLine(Color(0xFF94A3B8).copy(alpha = 0.55f), rightPole, Offset(cx, y), 1.8f)
        // X-shaped Chromosome at metaphase plate
        drawLine(Color(0xFF34D399), Offset(cx - 10f, y - 9f), Offset(cx + 10f, y + 9f), 5f, cap = StrokeCap.Round)
        drawLine(Color(0xFF34D399), Offset(cx - 10f, y + 9f), Offset(cx + 10f, y - 9f), 5f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFF59E0B), 4.5f, Offset(cx, y))
    }
}

private fun DrawScope.drawDnaHeredity() {
    val w = size.width
    val h = size.height
    // Left half: DNA Double Helix
    val strand1 = Path()
    val strand2 = Path()
    val leftStart = w * 0.08f
    val helixW = w * 0.36f
    val cy = h * 0.50f
    val amp = h * 0.26f
    val steps = 32
    for (i in 0..steps) {
        val t = i.toFloat() / steps
        val x = leftStart + t * helixW
        val phase = t * 2.0 * PI * 1.5
        val y1 = cy + amp * sin(phase).toFloat()
        val y2 = cy - amp * sin(phase).toFloat()
        if (i == 0) {
            strand1.moveTo(x, y1)
            strand2.moveTo(x, y2)
        } else {
            strand1.lineTo(x, y1)
            strand2.lineTo(x, y2)
        }
        if (i % 4 == 0 && i in 2..(steps - 2)) {
            drawLine(Color(0xFFF59E0B).copy(alpha = 0.75f), Offset(x, y1), Offset(x, y2), 2.8f)
        }
    }
    drawPath(strand1, Color(0xFF38BDF8), style = Stroke(4.5f, cap = StrokeCap.Round))
    drawPath(strand2, Color(0xFF34D399), style = Stroke(4.5f, cap = StrokeCap.Round))

    // Right half: Mendel Punnett Square (2x2 grid showing 3:1 phenotype)
    val gx = w * 0.58f
    val gy = h * 0.20f
    val cell = minOf(w * 0.16f, h * 0.30f)
    val fills = listOf(
        Color(0xFF34D399).copy(alpha = 0.35f),
        Color(0xFF34D399).copy(alpha = 0.22f),
        Color(0xFF34D399).copy(alpha = 0.22f),
        Color(0xFFF59E0B).copy(alpha = 0.35f)
    )
    for (r in 0..1) {
        for (c in 0..1) {
            val topL = Offset(gx + c * cell, gy + r * cell)
            drawRect(fills[r * 2 + c], topL, Size(cell, cell))
            drawRect(Color(0xFFE2E8F0), topL, Size(cell, cell), style = Stroke(2.5f))
            drawCircle(
                color = if (r == 1 && c == 1) Color(0xFFF59E0B) else Color(0xFF34D399),
                radius = if (r == 1 && c == 1) 7f else 10f,
                center = Offset(topL.x + cell / 2f, topL.y + cell / 2f)
            )
        }
    }
}

private fun DrawScope.drawEvolutionAdaptation() {
    val w = size.width
    val h = size.height
    // Left: Heart chamber evolution (2 -> 3 -> 4)
    val centers = listOf(w * 0.18f, w * 0.42f, w * 0.66f)
    val cy = h * 0.50f
    val r = h * 0.24f
    centers.forEachIndexed { idx, cx ->
        drawCircle(Color(0xFFFB7185).copy(alpha = 0.24f), r, Offset(cx, cy))
        drawCircle(Color(0xFFFB7185), r, Offset(cx, cy), style = Stroke(3.2f))
        // Horizontal septum (atria / ventricles)
        drawLine(Color(0xFFF59E0B), Offset(cx - r, cy), Offset(cx + r, cy), 2.5f)
        if (idx >= 1) {
            drawLine(Color(0xFFF59E0B), Offset(cx, cy - r), Offset(cx, cy), 2.5f)
        }
        if (idx == 2) {
            drawLine(Color(0xFFF59E0B), Offset(cx, cy), Offset(cx, cy + r), 2.5f)
        }
        if (idx < 2) {
            drawLine(Color(0xFF34D399), Offset(cx + r + 8f, cy), Offset(centers[idx + 1] - r - 8f, cy), 3f)
        }
    }

    // Right: Cactus xerophyte adaptation
    val kx = w * 0.87f
    drawRoundRect(Color(0xFF34D399), Offset(kx - 10f, h * 0.24f), Size(20f, h * 0.60f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFF34D399), Offset(kx - 28f, h * 0.40f), Size(20f, 12f), CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFF34D399), Offset(kx - 28f, h * 0.28f), Size(10f, 22f), CornerRadius(5f, 5f))
    drawRoundRect(Color(0xFF34D399), Offset(kx + 8f, h * 0.48f), Size(20f, 12f), CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFF34D399), Offset(kx + 18f, h * 0.34f), Size(10f, 24f), CornerRadius(5f, 5f))
}

private fun DrawScope.drawEcosystemNitrogen() {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    val cy = h * 0.50f
    val rx = w * 0.28f
    val ry = h * 0.32f

    // Cyclic dashed ring
    drawOval(
        color = Color(0xFF34D399).copy(alpha = 0.7f),
        topLeft = Offset(cx - rx, cy - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
    )

    // 4 Cycle Nodes (Top: Atmosphere N2, Right: Fixation/Soil, Bottom: Nitrification/Plants, Left: Denitrification)
    val nodes = listOf(
        Offset(cx, cy - ry) to Color(0xFF38BDF8),
        Offset(cx + rx, cy) to Color(0xFF34D399),
        Offset(cx, cy + ry) to Color(0xFFF59E0B),
        Offset(cx - rx, cy) to Color(0xFFA78BFA)
    )
    nodes.forEach { (pos, col) ->
        drawCircle(col.copy(alpha = 0.28f), 22f, pos)
        drawCircle(col, 13f, pos)
    }
    // Center green leaf/earth core
    drawCircle(Color(0xFF34D399).copy(alpha = 0.22f), 26f, Offset(cx, cy))
    drawCircle(Color(0xFF34D399), 12f, Offset(cx, cy))
}

// ==================== GEOGRAPHY & HISTORY DIAGRAMS ====================

private fun DrawScope.drawRiverLandforms() {
    val w = size.width
    val h = size.height
    // Mountain peaks on left (Upper course)
    val mountain = Path().apply {
        moveTo(0f, h * 0.78f)
        lineTo(w * 0.14f, h * 0.16f)
        lineTo(w * 0.26f, h * 0.48f)
        lineTo(w * 0.36f, h * 0.26f)
        lineTo(w * 0.50f, h * 0.74f)
        lineTo(w, h * 0.84f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(mountain, Color(0xFF334155))

    // Winding River from mountain to delta
    val river = Path().apply {
        moveTo(w * 0.16f, h * 0.24f)
        cubicTo(w * 0.26f, h * 0.60f, w * 0.40f, h * 0.44f, w * 0.54f, h * 0.68f)
        cubicTo(w * 0.66f, h * 0.86f, w * 0.72f, h * 0.52f, w * 0.84f, h * 0.76f)
    }
    drawPath(river, Color(0xFF38BDF8), style = Stroke(width = 7f, cap = StrokeCap.Round))

    // Ox-bow lake in middle course
    drawArc(
        color = Color(0xFF38BDF8),
        startAngle = 190f,
        sweepAngle = 170f,
        useCenter = false,
        topLeft = Offset(w * 0.55f, h * 0.34f),
        size = Size(w * 0.13f, h * 0.22f),
        style = Stroke(width = 5f, cap = StrokeCap.Round)
    )

    // Delta fan on right
    val delta = Path().apply {
        moveTo(w * 0.80f, h * 0.76f)
        lineTo(w * 0.96f, h * 0.66f)
        lineTo(w * 0.96f, h * 0.90f)
        close()
    }
    drawPath(delta, Color(0xFF34D399).copy(alpha = 0.65f))
}

private fun DrawScope.drawMonsoonOcean() {
    val w = size.width
    val h = size.height
    // Earth globe on left with pressure belts & Coriolis curved winds
    val gx = w * 0.32f
    val gy = h * 0.50f
    val gr = h * 0.37f
    drawCircle(Color(0xFF0369A1).copy(alpha = 0.35f), gr, Offset(gx, gy))
    drawCircle(Color(0xFF38BDF8), gr, Offset(gx, gy), style = Stroke(3f))
    // Equator + Tropics
    drawLine(Color(0xFFF59E0B), Offset(gx - gr, gy), Offset(gx + gr, gy), 2.5f)
    drawLine(Color(0xFF94A3B8).copy(alpha = 0.6f), Offset(gx - gr * 0.88f, gy - gr * 0.45f), Offset(gx + gr * 0.88f, gy - gr * 0.45f), 1.8f)
    drawLine(Color(0xFF94A3B8).copy(alpha = 0.6f), Offset(gx - gr * 0.88f, gy + gr * 0.45f), Offset(gx + gr * 0.88f, gy + gr * 0.45f), 1.8f)
    // Warm & cold current arrows
    drawLine(Color(0xFFFB7185), Offset(gx - 22f, gy - 8f), Offset(gx + 16f, gy - 28f), 3.5f)
    drawLine(Color(0xFF38BDF8), Offset(gx + 22f, gy + 28f), Offset(gx - 16f, gy + 8f), 3.5f)

    // Right side: Syzygy (Sun - Earth - Moon tidal bulge)
    val sunPos = Offset(w * 0.86f, gy)
    val moonPos = Offset(w * 0.68f, gy)
    drawCircle(Color(0xFFF59E0B), 18f, sunPos)
    drawCircle(Color(0xFFE2E8F0), 9f, moonPos)
    drawLine(Color(0xFFF59E0B).copy(alpha = 0.45f), Offset(gx + gr + 6f, gy), Offset(sunPos.x - 20f, gy), 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
}

private fun DrawScope.drawStylizedIndiaMap() {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    // Stylized clean geometric India outline
    val india = Path().apply {
        moveTo(cx - w * 0.04f, h * 0.08f) // Kashmir north
        lineTo(cx + w * 0.05f, h * 0.14f) // Ladakh
        lineTo(cx + w * 0.08f, h * 0.26f) // Uttarakhand/Nepal border
        lineTo(cx + w * 0.20f, h * 0.30f) // Sikkim/NE
        lineTo(cx + w * 0.28f, h * 0.28f) // Arunachal
        lineTo(cx + w * 0.24f, h * 0.44f) // Mizoram
        lineTo(cx + w * 0.16f, h * 0.44f) // West Bengal / Sundarbans
        lineTo(cx + w * 0.10f, h * 0.64f) // Odisha/Andhra east coast
        lineTo(cx + w * 0.01f, h * 0.92f) // Kanyakumari
        lineTo(cx - w * 0.09f, h * 0.68f) // Kerala/Konkan west coast
        lineTo(cx - w * 0.18f, h * 0.50f) // Gujarat
        lineTo(cx - w * 0.17f, h * 0.34f) // Rajasthan Thar
        lineTo(cx - w * 0.08f, h * 0.20f) // Punjab/J&K
        close()
    }
    drawPath(india, Color(0xFF34D399).copy(alpha = 0.22f))
    drawPath(india, Color(0xFF34D399), style = Stroke(3.2f))

    // Himalaya snow arc
    drawLine(Color(0xFFE2E8F0), Offset(cx - w * 0.03f, h * 0.14f), Offset(cx + w * 0.22f, h * 0.30f), 4.5f, cap = StrokeCap.Round)
    // Deccan Plateau triangle
    val deccan = Path().apply {
        moveTo(cx - w * 0.08f, h * 0.52f)
        lineTo(cx + w * 0.08f, h * 0.52f)
        lineTo(cx, h * 0.78f)
        close()
    }
    drawPath(deccan, Color(0xFFF59E0B).copy(alpha = 0.32f))
    // Ganga River curve
    val ganga = Path().apply {
        moveTo(cx + w * 0.01f, h * 0.24f)
        quadraticTo(cx + w * 0.08f, h * 0.38f, cx + w * 0.16f, h * 0.43f)
    }
    drawPath(ganga, Color(0xFF38BDF8), style = Stroke(3.5f))
}

private fun DrawScope.drawSatelliteTopo() {
    val w = size.width
    val h = size.height
    // Satellite at top-left
    val sat = Offset(w * 0.22f, h * 0.24f)
    drawRect(Color(0xFF38BDF8), Offset(sat.x - 32f, sat.y - 7f), Size(20f, 14f))
    drawRect(Color(0xFF38BDF8), Offset(sat.x + 12f, sat.y - 7f), Size(20f, 14f))
    drawRect(Color(0xFFF59E0B), Offset(sat.x - 10f, sat.y - 11f), Size(20f, 22f))

    // Scanning cone rays down to terrain
    val scan = Path().apply {
        moveTo(sat.x, sat.y + 12f)
        lineTo(w * 0.08f, h * 0.84f)
        lineTo(w * 0.42f, h * 0.84f)
        close()
    }
    drawPath(scan, Color(0xFF38BDF8).copy(alpha = 0.16f))

    // Right side: Topographical Concentric Contour Lines (Hill)
    val hc = Offset(w * 0.73f, h * 0.54f)
    listOf(1.0f, 0.74f, 0.48f, 0.24f).forEach { scale ->
        drawOval(
            color = Color(0xFF34D399),
            topLeft = Offset(hc.x - w * 0.18f * scale, hc.y - h * 0.32f * scale),
            size = Size(w * 0.36f * scale, h * 0.64f * scale),
            style = Stroke(2.4f)
        )
    }
    drawCircle(Color(0xFFF59E0B), 5f, hc)
}

private fun DrawScope.drawHistoryTimeline(isFreedom: Boolean) {
    val w = size.width
    val h = size.height
    val midY = h * 0.52f
    drawLine(Color(0xFFF59E0B), Offset(w * 0.08f, midY), Offset(w * 0.92f, midY), 4.5f, cap = StrokeCap.Round)

    val colors = if (isFreedom) {
        listOf(Color(0xFFF59E0B), Color(0xFFFB7185), Color(0xFF38BDF8), Color(0xFFA78BFA), Color(0xFF34D399))
    } else {
        listOf(Color(0xFF38BDF8), Color(0xFFF59E0B), Color(0xFFFB7185), Color(0xFF34D399), Color(0xFFF472B6))
    }

    colors.forEachIndexed { idx, col ->
        val x = w * (0.14f + idx * 0.18f)
        val up = idx % 2 == 0
        val stemY = if (up) midY - h * 0.26f else midY + h * 0.26f
        drawLine(col, Offset(x, midY), Offset(x, stemY), 3f)
        drawCircle(col.copy(alpha = 0.28f), 16f, Offset(x, stemY))
        drawCircle(col, 9f, Offset(x, stemY))
        drawCircle(Color.White, 5f, Offset(x, midY))
    }
}

// ==================== BENGALI & ENGLISH LITERARY SCENES ====================

private fun DrawScope.drawLitVillageWriter() {
    val w = size.width
    val h = size.height
    // Warm Moon & Rolling Village Hills
    drawCircle(Color(0xFFF59E0B).copy(alpha = 0.85f), 18f, Offset(w * 0.82f, h * 0.24f))
    drawOval(Color(0xFF14532D), Offset(-w * 0.1f, h * 0.66f), Size(w * 0.7f, h * 0.5f))
    drawOval(Color(0xFF166534), Offset(w * 0.35f, h * 0.62f), Size(w * 0.8f, h * 0.55f))

    // Open Notebook & Fountain Pen in foreground
    val bx = w * 0.26f
    val by = h * 0.30f
    val bw = w * 0.42f
    val bh = h * 0.44f
    drawRoundRect(Color(0xFFF8FAFC).copy(alpha = 0.92f), Offset(bx, by), Size(bw, bh), CornerRadius(10f, 10f))
    drawLine(Color(0xFF94A3B8), Offset(bx + bw / 2f, by), Offset(bx + bw / 2f, by + bh), 2.5f)
    for (line in 1..4) {
        val ly = by + bh * (line / 5.5f)
        drawLine(Color(0xFF38BDF8).copy(alpha = 0.5f), Offset(bx + 12f, ly), Offset(bx + bw / 2f - 10f, ly), 2.2f)
        drawLine(Color(0xFF38BDF8).copy(alpha = 0.5f), Offset(bx + bw / 2f + 10f, ly), Offset(bx + bw - 12f, ly), 2.2f)
    }
    // Fountain Pen diagonally across
    drawLine(Color(0xFFF59E0B), Offset(bx + bw * 0.72f, by - 12f), Offset(bx + bw * 0.44f, by + bh * 0.65f), 6f, cap = StrokeCap.Round)
}

private fun DrawScope.drawLitRiverSeaNature() {
    val w = size.width
    val h = size.height
    // Setting sun
    drawCircle(Color(0xFFF59E0B), 24f, Offset(w * 0.50f, h * 0.40f))
    drawCircle(Color(0xFFF59E0B).copy(alpha = 0.25f), 38f, Offset(w * 0.50f, h * 0.40f))

    // Distant Mountains
    val mtn = Path().apply {
        moveTo(0f, h * 0.60f)
        lineTo(w * 0.22f, h * 0.28f)
        lineTo(w * 0.44f, h * 0.56f)
        lineTo(w * 0.72f, h * 0.26f)
        lineTo(w, h * 0.58f)
        lineTo(w, h * 0.62f)
        lineTo(0f, h * 0.62f)
        close()
    }
    drawPath(mtn, Color(0xFF1E293B))

    // Sea / River waves
    drawRect(Color(0xFF0369A1).copy(alpha = 0.55f), Offset(0f, h * 0.60f), Size(w, h * 0.40f))
    for (row in 0..2) {
        val wy = h * (0.68f + row * 0.11f)
        val wave = Path().apply {
            moveTo(0f, wy)
            for (xStep in 0..8) {
                val x1 = w * (xStep / 8f)
                val x2 = w * ((xStep + 0.5f) / 8f)
                val x3 = w * ((xStep + 1f) / 8f)
                quadraticTo(x2, wy - 7f, x3, wy)
            }
        }
        drawPath(wave, Color(0xFF7DD3FC).copy(alpha = 0.75f), style = Stroke(3f))
    }
    // Sailboat silhouette
    val sail = Path().apply {
        moveTo(w * 0.26f, h * 0.58f)
        lineTo(w * 0.30f, h * 0.38f)
        lineTo(w * 0.36f, h * 0.58f)
        close()
    }
    drawPath(sail, Color(0xFFF8FAFC))
}

private fun DrawScope.drawLitSwimmingPoolKoni() {
    val w = size.width
    val h = size.height
    // Pool lane lines
    for (i in 1..4) {
        val ly = h * (i / 5f)
        drawLine(Color(0xFF7DD3FC).copy(alpha = 0.55f), Offset(16f, ly), Offset(w - 16f, ly), 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
    }
    // Swimmer splash arc & Koni moving forward
    val sx = w * 0.64f
    val sy = h * 0.50f
    drawCircle(Color(0xFFF59E0B), 10f, Offset(sx, sy))
    drawLine(Color(0xFFF59E0B), Offset(sx - 12f, sy + 2f), Offset(sx - 44f, sy + 6f), 5f, cap = StrokeCap.Round)
    drawArc(Color.White.copy(alpha = 0.7f), 140f, 90f, false, Offset(sx - 34f, sy - 20f), Size(38f, 38f), style = Stroke(3f))
    // Stopwatch on left (Khitish Sinha)
    val sw = Offset(w * 0.22f, h * 0.50f)
    drawCircle(Color(0xFF0F172A).copy(alpha = 0.8f), 26f, sw)
    drawCircle(Color(0xFF34D399), 26f, sw, style = Stroke(3.5f))
    drawLine(Color(0xFFF59E0B), sw, Offset(sw.x + 14f, sw.y - 10f), 3f)
}

private fun DrawScope.drawLitHeroicFreedom() {
    val w = size.width
    val h = size.height
    // Fortress battlements silhouette
    val fortY = h * 0.68f
    drawRect(Color(0xFF475569), Offset(w * 0.10f, fortY), Size(w * 0.80f, h - fortY))
    for (i in 0..7) {
        drawRect(Color(0xFF475569), Offset(w * (0.10f + i * 0.105f), fortY - 14f), Size(w * 0.06f, 14f))
    }
    // Rising Dawn Sun / Flame of Freedom
    val cx = w * 0.50f
    drawCircle(Color(0xFFFB7185).copy(alpha = 0.30f), 46f, Offset(cx, fortY - 12f))
    drawCircle(Color(0xFFF59E0B), 24f, Offset(cx, fortY - 12f))
    // Rays
    for (a in -150..-30 step 24) {
        val rad = a * PI / 180.0
        drawLine(
            Color(0xFFF59E0B),
            Offset(cx + 30f * cos(rad).toFloat(), fortY - 12f + 30f * sin(rad).toFloat()),
            Offset(cx + 54f * cos(rad).toFloat(), fortY - 12f + 54f * sin(rad).toFloat()),
            3.5f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawLitFriendshipFestival() {
    val w = size.width
    val h = size.height
    // Green meadow at bottom
    drawOval(Color(0xFF15803D), Offset(-w * 0.1f, h * 0.72f), Size(w * 1.2f, h * 0.48f))
    // Colorful flying kite (Runaway Kite / Childhood)
    val kx = w * 0.58f
    val ky = h * 0.32f
    val kite = Path().apply {
        moveTo(kx, ky - 26f)
        lineTo(kx + 22f, ky)
        lineTo(kx, ky + 32f)
        lineTo(kx - 22f, ky)
        close()
    }
    drawPath(kite, Color(0xFFF59E0B))
    drawPath(kite, Color.White, style = Stroke(2.5f))
    drawLine(Color.White, Offset(kx, ky - 26f), Offset(kx, ky + 32f), 2f)
    drawLine(Color.White, Offset(kx - 22f, ky), Offset(kx + 22f, ky), 2f)
    // Flowing kite string
    val stringPath = Path().apply {
        moveTo(kx, ky + 32f)
        cubicTo(kx - 40f, ky + 60f, w * 0.35f, h * 0.65f, w * 0.24f, h * 0.84f)
    }
    drawPath(stringPath, Color(0xFFE2E8F0), style = Stroke(2.4f))
    // Soft clouds
    drawCircle(Color.White.copy(alpha = 0.25f), 16f, Offset(w * 0.24f, h * 0.26f))
    drawCircle(Color.White.copy(alpha = 0.25f), 20f, Offset(w * 0.29f, h * 0.24f))
    drawCircle(Color.White.copy(alpha = 0.25f), 14f, Offset(w * 0.34f, h * 0.26f))
}
