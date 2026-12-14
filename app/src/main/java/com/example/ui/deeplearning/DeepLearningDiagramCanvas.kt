package com.example.ui.deeplearning

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DeepDiagramKind
import com.example.model.DeepDiagramSpec
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive vector diagram & labeled educational illustration rendered natively inside
 * Deep Learning chat bubbles and textbook sections — 100% crisp both online and offline.
 */
@Composable
fun DeepLearningDiagramCanvas(
    spec: DeepDiagramSpec,
    modifier: Modifier = Modifier
) {
    val accentColor = when (spec.kind) {
        DeepDiagramKind.FLOWCHART -> Color(0xFF38BDF8)
        DeepDiagramKind.MIND_MAP -> Color(0xFFA78BFA)
        DeepDiagramKind.CYCLE -> Color(0xFF34D399)
        DeepDiagramKind.TIMELINE -> Color(0xFFFBBF24)
        DeepDiagramKind.LABELED_SCIENCE -> Color(0xFF2DD4BF)
        DeepDiagramKind.GEOMETRY -> Color(0xFFF472B6)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0B1324),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spec.titleBn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = spec.subtitleBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
                    )
                }
            }

            // Native Vector Canvas Visual
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .background(Color(0xFF111C33), RoundedCornerShape(12.dp))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(128.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f
                    val cy = h / 2f

                    when (spec.kind) {
                        DeepDiagramKind.GEOMETRY -> {
                            // Draw labeled triangle + circumcircle / altitude visual
                            val p1 = Offset(cx, h * 0.14f)
                            val p2 = Offset(w * 0.25f, h * 0.84f)
                            val p3 = Offset(w * 0.78f, h * 0.84f)
                            drawCircle(
                                color = accentColor.copy(alpha = 0.25f),
                                radius = h * 0.42f,
                                center = Offset(cx, cy + 4f),
                                style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
                            )
                            val tri = Path().apply {
                                moveTo(p1.x, p1.y)
                                lineTo(p2.x, p2.y)
                                lineTo(p3.x, p3.y)
                                close()
                            }
                            drawPath(tri, color = accentColor, style = Stroke(width = 4f))
                            // Altitude
                            drawLine(
                                color = Color(0xFFFBBF24),
                                start = p1,
                                end = Offset(cx, h * 0.84f),
                                strokeWidth = 2.5f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))
                            )
                            listOf(p1, p2, p3).forEach { pt ->
                                drawCircle(color = Color(0xFFFBBF24), radius = 6f, center = pt)
                            }
                        }

                        DeepDiagramKind.CYCLE -> {
                            val r = minOf(w, h) * 0.34f
                            drawCircle(
                                color = accentColor.copy(alpha = 0.35f),
                                radius = r,
                                center = Offset(cx, cy),
                                style = Stroke(width = 4f)
                            )
                            val count = spec.nodes.size.coerceIn(3, 6)
                            for (i in 0 until count) {
                                val angle = (2.0 * Math.PI * i / count) - Math.PI / 2.0
                                val px = cx + (r * cos(angle)).toFloat()
                                val py = cy + (r * sin(angle)).toFloat()
                                drawCircle(color = Color(0xFF0F172A), radius = 14f, center = Offset(px, py))
                                drawCircle(color = accentColor, radius = 10f, center = Offset(px, py))
                            }
                        }

                        DeepDiagramKind.TIMELINE -> {
                            val yLine = cy
                            drawLine(
                                color = accentColor,
                                start = Offset(w * 0.08f, yLine),
                                end = Offset(w * 0.92f, yLine),
                                strokeWidth = 5f,
                                cap = StrokeCap.Round
                            )
                            val count = spec.nodes.size.coerceIn(2, 6)
                            for (i in 0 until count) {
                                val x = w * 0.12f + (w * 0.76f) * (i.toFloat() / (count - 1).coerceAtLeast(1))
                                val branchY = if (i % 2 == 0) yLine - h * 0.28f else yLine + h * 0.28f
                                drawLine(
                                    color = accentColor.copy(alpha = 0.75f),
                                    start = Offset(x, yLine),
                                    end = Offset(x, branchY),
                                    strokeWidth = 3f
                                )
                                drawCircle(color = Color(0xFFFBBF24), radius = 9f, center = Offset(x, yLine))
                                drawCircle(color = accentColor, radius = 7f, center = Offset(x, branchY))
                            }
                        }

                        DeepDiagramKind.LABELED_SCIENCE -> {
                            // Stylized cross-section oval + callout pointer lines
                            drawOval(
                                color = accentColor.copy(alpha = 0.18f),
                                topLeft = Offset(cx - w * 0.20f, cy - h * 0.34f),
                                size = androidx.compose.ui.geometry.Size(w * 0.40f, h * 0.68f)
                            )
                            drawOval(
                                color = accentColor,
                                topLeft = Offset(cx - w * 0.20f, cy - h * 0.34f),
                                size = androidx.compose.ui.geometry.Size(w * 0.40f, h * 0.68f),
                                style = Stroke(width = 3.5f)
                            )
                            drawCircle(
                                color = Color(0xFFFBBF24).copy(alpha = 0.75f),
                                radius = h * 0.13f,
                                center = Offset(cx, cy)
                            )
                            val pointers = listOf(
                                Offset(cx - w * 0.12f, cy - h * 0.18f) to Offset(w * 0.10f, h * 0.22f),
                                Offset(cx + w * 0.12f, cy - h * 0.18f) to Offset(w * 0.90f, h * 0.22f),
                                Offset(cx - w * 0.14f, cy + h * 0.18f) to Offset(w * 0.10f, h * 0.78f),
                                Offset(cx + w * 0.14f, cy + h * 0.18f) to Offset(w * 0.90f, h * 0.78f)
                            )
                            pointers.forEach { (from, to) ->
                                drawLine(color = Color(0xFFFDE68A), start = from, end = to, strokeWidth = 2.5f)
                                drawCircle(color = Color(0xFFFDE68A), radius = 5f, center = to)
                            }
                        }

                        DeepDiagramKind.MIND_MAP, DeepDiagramKind.FLOWCHART -> {
                            // Hub-and-spoke vector lines connecting center to 4-6 branches
                            val count = spec.nodes.size.coerceIn(2, 6)
                            for (i in 0 until count) {
                                val angle = (2.0 * Math.PI * i / count) - Math.PI / 2.0
                                val tx = cx + (w * 0.36f * cos(angle)).toFloat()
                                val ty = cy + (h * 0.36f * sin(angle)).toFloat()
                                drawLine(
                                    color = accentColor.copy(alpha = 0.75f),
                                    start = Offset(cx, cy),
                                    end = Offset(tx, ty),
                                    strokeWidth = 3f
                                )
                                drawCircle(color = accentColor, radius = 8f, center = Offset(tx, ty))
                            }
                            drawCircle(color = accentColor.copy(alpha = 0.28f), radius = 26f, center = Offset(cx, cy))
                            drawCircle(color = accentColor, radius = 26f, center = Offset(cx, cy), style = Stroke(width = 2.5f))
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0F172A).copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.75f))
                ) {
                    Text(
                        text = spec.centerLabelBn,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Numbered Labeled Callout Nodes
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                spec.nodes.forEachIndexed { idx, node ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.05f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .background(accentColor.copy(alpha = 0.22f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    color = accentColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = node.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                if (node.detail.isNotBlank()) {
                                    Text(
                                        text = node.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFCBD5E1)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (spec.captionBn.isNotBlank()) {
                Text(
                    text = "💡 ${spec.captionBn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFDE68A)
                )
            }
        }
    }
}
