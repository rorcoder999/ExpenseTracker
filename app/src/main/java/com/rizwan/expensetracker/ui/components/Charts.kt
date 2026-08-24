package com.rizwan.expensetracker.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rizwan.expensetracker.model.Category
import com.rizwan.expensetracker.ui.Money

data class Slice(val label: String, val value: Double, val color: Color)

/** A donut chart that sweeps into view, with a legend of shares. */
@Composable
fun DonutChart(
    slices: List<Slice>,
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.value }
    if (total <= 0.0) {
        EmptyChart("No data yet for this period", modifier)
        return
    }

    val progress = remember(slices) { Animatable(0f) }
    LaunchedEffect(slices) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Fixed height + a canvas sized off that height. Previously the box was
        // aspectRatio(1.6f) while the canvas inside was aspectRatio(1f), making the
        // canvas 1.6x taller than its parent — it overflowed onto the card title
        // above and the legend below.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(1f)
                    .padding(8.dp)
            ) {
                val stroke = size.minDimension * 0.20f
                val diameter = size.minDimension - stroke
                val topLeft = Offset(
                    (size.width - diameter) / 2f,
                    (size.height - diameter) / 2f
                )
                val arcSize = Size(diameter, diameter)
                var startAngle = -90f
                slices.forEach { slice ->
                    val sweep = (slice.value / total * 360f).toFloat() * progress.value
                    if (sweep > 0f) {
                        drawArc(
                            color = slice.color,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Butt)
                        )
                    }
                    startAngle += (slice.value / total * 360f).toFloat() * progress.value
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AnimatedMoney(
                    amount = total,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        slices.sortedByDescending { it.value }.forEach { slice ->
            val pct = (slice.value / total * 100).toInt()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(slice.color, slice.color.copy(alpha = 0.6f))
                            )
                        )
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = slice.label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "${Money.format(slice.value)}  ·  $pct%",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

data class Bar(val label: String, val value: Double)

/** A vertical bar chart whose bars rise into view with a stagger. */
@Composable
fun BarChart(
    bars: List<Bar>,
    barBrush: Brush,
    modifier: Modifier = Modifier
) {
    val max = bars.maxOfOrNull { it.value } ?: 0.0
    if (bars.isEmpty() || max <= 0.0) {
        EmptyChart("No data yet", modifier)
        return
    }

    val progress = remember(bars) { Animatable(0f) }
    LaunchedEffect(bars) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 800, easing = FastOutSlowInEasing))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEachIndexed { i, bar ->
            // Stagger: later bars finish slightly later.
            val stagger = ((progress.value * (bars.size + 2) - i) / 3f).coerceIn(0f, 1f)
            val fraction = (bar.value / max).toFloat().coerceIn(0f, 1f) * stagger
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                if (bar.value > 0 && stagger > 0.9f) {
                    Text(
                        text = compact(bar.value),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(2.dp))
                }
                // Track behind each bar so months with no spending read as empty
                // slots rather than stray hairlines.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    if (bar.value > 0) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height((150.dp.value * fraction).dp.coerceAtLeast(3.dp))
                                .clip(RoundedCornerShape(6.dp))
                                .background(barBrush)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = bar.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun compact(v: Double): String = when {
    v >= 1_000_000 -> "${(v / 1_000_000).format1()}M"
    v >= 1_000 -> "${(v / 1_000).format1()}k"
    else -> v.toInt().toString()
}

private fun Double.format1(): String {
    val r = (this * 10).toInt() / 10.0
    return if (r % 1.0 == 0.0) r.toInt().toString() else r.toString()
}

@Composable
private fun EmptyChart(message: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Convenience: build donut slices from category totals, picking each
 * category's tint for the active theme.
 */
fun categorySlices(totals: Map<Category, Double>, dark: Boolean): List<Slice> =
    totals.entries
        .filter { it.value > 0 }
        .map {
            Slice(
                label = "${it.key.emoji} ${it.key.label}",
                value = it.value,
                color = if (dark) it.key.darkColor else it.key.color
            )
        }
