package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import android.graphics.Paint

/**
 * Verbeterde 10-band EQ curve visualizer.
 * Gains in dB (-12..+12). Gebruikt cubic Bezier voor soepelere curve.
 * Optionele frequentie-labels.
 */
@Composable
fun EqCurveVisualizer(
    gains: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFF00E5FF),
    fillColor: Color = Color(0x3300E5FF),
    showLabels: Boolean = true
) {
    if (gains.size < 2) return

    val freqs = listOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")

    Canvas(modifier = modifier.fillMaxWidth().height(140.dp)) {
        val width = size.width
        val height = size.height
        val centerY = height * 0.55f
        val maxGain = 12f
        val stepX = width / (gains.size - 1).coerceAtLeast(1)

        val path = Path()
        val fillPath = Path()

        val points = gains.mapIndexed { i, gain ->
            Offset(i * stepX, centerY - (gain / maxGain) * (height * 0.35f))
        }

        path.moveTo(points[0].x, points[0].y)
        fillPath.moveTo(points[0].x, centerY)
        fillPath.lineTo(points[0].x, points[0].y)

        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val control1 = Offset(prev.x + stepX * 0.5f, prev.y)
            val control2 = Offset(curr.x - stepX * 0.5f, curr.y)
            path.cubicTo(control1.x, control1.y, control2.x, control2.y, curr.x, curr.y)
            fillPath.cubicTo(control1.x, control1.y, control2.x, control2.y, curr.x, curr.y)
        }

        fillPath.lineTo(width, centerY)
        fillPath.close()

        drawPath(fillPath, fillColor)
        drawPath(path, lineColor, style = Stroke(width = 5f))

        // Zero line
        drawLine(
            color = Color.Gray.copy(alpha = 0.6f),
            start = Offset(0f, centerY),
            end = Offset(width, centerY),
            strokeWidth = 2f
        )

        // Points
        points.forEach { p ->
            drawCircle(color = lineColor, radius = 4f, center = p)
        }

        if (showLabels && gains.size <= freqs.size) {
            val paint = Paint().apply {
                color = android.graphics.Color.GRAY
                textSize = 22f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            drawContext.canvas.nativeCanvas.apply {
                gains.forEachIndexed { i, _ ->
                    drawText(freqs.getOrElse(i) { "" }, i * stepX, height - 8f, paint)
                }
            }
        }
    }
}
