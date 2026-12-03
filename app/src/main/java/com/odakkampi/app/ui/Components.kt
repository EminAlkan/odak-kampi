package com.odakkampi.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val TR: Locale = Locale.forLanguageTag("tr-TR")

fun formatDate(time: Long): String = SimpleDateFormat("d MMM yyyy", TR).format(Date(time))
fun formatShortDate(time: Long): String = SimpleDateFormat("d MMM", TR).format(Date(time))

fun formatMinutes(min: Int): String {
    val h = min / 60
    val m = min % 60
    return when {
        h == 0 -> "$m dk"
        m == 0 -> "$h sa"
        else -> "$h sa $m dk"
    }
}

fun formatNet(n: Double): String = String.format(TR, "%.2f", n)

@Composable
fun AppCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

/**
 * İlerleme halkası ve ortasında büyüyen fidan.
 * progress 0..1 ; withered = oturum yarıda kaldıysa solmuş fidan.
 */
@Composable
fun PlantRing(
    progress: Float,
    withered: Boolean,
    modifier: Modifier = Modifier
) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val ring = MaterialTheme.colorScheme.primary
    val leaf = if (withered) Withered else Leaf
    val soil = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(modifier) {
        val stroke = 14.dp.toPx()
        val inset = stroke / 2
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
        drawArc(
            ring, -90f, 360f * progress.coerceIn(0f, 1f), false, Offset(inset, inset), arcSize,
            style = Stroke(stroke, cap = StrokeCap.Round)
        )

        // Fidan: büyüklük ilerlemeye göre artar (en az %25)
        val grow = 0.25f + 0.75f * progress.coerceIn(0f, 1f)
        val cx = size.width / 2
        val base = size.height * 0.68f
        val stemH = size.height * 0.30f * grow
        val leafW = size.width * 0.16f * grow
        val sw = 4.dp.toPx()

        drawLine(soil, Offset(cx - size.width * 0.12f, base), Offset(cx + size.width * 0.12f, base), sw, StrokeCap.Round)
        val topY = base - stemH
        drawLine(leaf, Offset(cx, base), Offset(cx, topY), sw, StrokeCap.Round)

        val droop = if (withered) leafW * 0.9f else 0f
        val left = Path().apply {
            moveTo(cx, topY + stemH * 0.35f)
            cubicTo(cx - leafW * 0.3f, topY - leafW * 0.2f + droop, cx - leafW * 1.2f, topY - leafW * 0.1f + droop, cx - leafW * 1.3f, topY + droop)
            cubicTo(cx - leafW * 1.0f, topY + leafW * 0.6f + droop, cx - leafW * 0.3f, topY + stemH * 0.45f, cx, topY + stemH * 0.35f)
            close()
        }
        val right = Path().apply {
            moveTo(cx, topY + stemH * 0.1f)
            cubicTo(cx + leafW * 0.3f, topY - leafW * 0.5f + droop, cx + leafW * 1.2f, topY - leafW * 0.4f + droop, cx + leafW * 1.3f, topY - leafW * 0.3f + droop)
            cubicTo(cx + leafW * 1.0f, topY + leafW * 0.4f + droop, cx + leafW * 0.3f, topY + stemH * 0.2f, cx, topY + stemH * 0.1f)
            close()
        }
        drawPath(left, leaf)
        drawPath(right, if (withered) leaf else leaf.copy(alpha = 0.75f))
    }
}

/** Basit çubuk grafik: 7 günlük çalışma */
@Composable
fun WeekBars(values: List<Int>, highlightIndex: Int, modifier: Modifier = Modifier) {
    val bar = MaterialTheme.colorScheme.primary
    val soft = MaterialTheme.colorScheme.primaryContainer
    val empty = MaterialTheme.colorScheme.surfaceVariant
    Canvas(modifier) {
        val n = values.size
        val gap = 10.dp.toPx()
        val w = (size.width - gap * (n - 1)) / n
        val max = (values.maxOrNull() ?: 0).coerceAtLeast(60)
        values.forEachIndexed { i, v ->
            val h = if (v == 0) 6.dp.toPx() else (size.height * v / max).coerceAtLeast(6.dp.toPx())
            val color: Color = when {
                v == 0 -> empty
                i == highlightIndex -> bar
                else -> soft
            }
            drawRoundRect(
                color,
                topLeft = Offset(i * (w + gap), size.height - h),
                size = Size(w, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
            )
        }
    }
}
