package com.example.zhrebiy.ui.result

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SectorColors = listOf(
    Color(0xFFD32F2F), Color(0xFF1976D2), Color(0xFF388E3C), Color(0xFFF57C00), Color(0xFF7B1FA2),
    Color(0xFF00838F), Color(0xFFC2185B), Color(0xFF5D4037), Color(0xFF455A64), Color(0xFF827717),
)

/** Сектор колеса: одинаковые варианты объединены, размер зависит от числа повторов. */
data class Sector(val text: String, val start: Float, val sweep: Float)

fun sectors(options: List<String>): List<Sector> {
    var start = 0f
    return options.groupingBy { it }.eachCount().map { (text, count) ->
        val sweep = 360f * count / options.size
        Sector(text, start, sweep).also { start += sweep }
    }
}

/** Поворот, при котором середина сектора (плюс сдвиг) окажется под стрелкой наверху (270°). */
fun angleFor(sector: Sector, shift: Float = 0f): Float =
    (270f - sector.start - sector.sweep * (0.5f + shift)).mod(360f)

@Composable
fun Wheel(sectors: List<Sector>, rotation: () -> Float) {
    val measurer = rememberTextMeasurer()
    Canvas(Modifier.fillMaxWidth().aspectRatio(1f)) {
        val radius = size.minDimension / 2
        rotate(rotation()) {
            sectors.forEachIndexed { i, sector ->
                drawArc(SectorColors[i % SectorColors.size], sector.start, sector.sweep, useCenter = true)
                // Подпись идёт вдоль радиуса по середине сектора.
                rotate(sector.start + sector.sweep / 2) {
                    val label = measurer.measure(
                        sector.text,
                        TextStyle(color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        constraints = Constraints(maxWidth = (radius * 0.68f).toInt()),
                    )
                    drawText(label, topLeft = Offset(center.x + radius * 0.25f, center.y - label.size.height / 2f))
                }
            }
        }
        drawCircle(Color.White, radius * 0.1f)
        // Стрелка-указатель.
        val half = 14.dp.toPx()
        val pointer = Path().apply {
            moveTo(center.x - half, center.y - radius)
            lineTo(center.x + half, center.y - radius)
            lineTo(center.x, center.y - radius + half * 2.2f)
            close()
        }
        drawPath(pointer, Color.Black)
    }
}
