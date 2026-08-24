package com.rizwan.expensetracker.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rizwan.expensetracker.model.Expense
import com.rizwan.expensetracker.ui.ExpenseViewModel
import com.rizwan.expensetracker.ui.Money
import com.rizwan.expensetracker.ui.inkOn
import com.rizwan.expensetracker.ui.tint
import com.rizwan.expensetracker.ui.components.AnimatedMoney
import com.rizwan.expensetracker.ui.components.GlassCard
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val monthFmt = DateTimeFormatter.ofPattern("MMMM yyyy")
private val weekDays = listOf("M", "T", "W", "T", "F", "S", "S")

@Composable
fun CalendarScreen(vm: ExpenseViewModel, modifier: Modifier = Modifier) {
    val expenses by vm.expenses.collectAsState()
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selectedDay by remember { mutableStateOf(LocalDate.now()) }

    // Keep selection valid when navigating months.
    if (YearMonth.from(selectedDay) != month) {
        selectedDay = month.atDay(1)
    }

    val dailyTotals: Map<Int, Double> = expenses
        .filter { YearMonth.from(it.date) == month }
        .groupBy { it.date.dayOfMonth }
        .mapValues { entry -> entry.value.sumOf { it.amount } }

    val maxDaily = dailyTotals.values.maxOrNull() ?: 0.0
    val monthTotal = dailyTotals.values.sum()
    val activeDays = dailyTotals.size

    val firstDow = month.atDay(1).dayOfWeek.value // Mon=1..Sun=7
    val leading = firstDow - 1
    val daysInMonth = month.lengthOfMonth()

    val dayExpenses = expenses
        .filter { it.date == selectedDay }
        .sortedByDescending { it.createdAt }
    val dayTotal = dayExpenses.sumOf { it.amount }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlassCard {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { month = month.minusMonths(1) }) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous month")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        month.format(monthFmt),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${Money.format(monthTotal)} · $activeDays active ${if (activeDays == 1) "day" else "days"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { month = month.plusMonths(1) }) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Next month")
                }
            }

            Spacer(Modifier.height(12.dp))

            // Weekday labels
            Row(Modifier.fillMaxWidth()) {
                weekDays.forEach { d ->
                    Text(
                        d,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(4.dp))

            // Grid: build week rows
            val cells = buildList {
                repeat(leading) { add(0) }
                for (d in 1..daysInMonth) add(d)
            }
            cells.chunked(7).forEach { week ->
                val row = if (week.size < 7) week + List(7 - week.size) { 0 } else week
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { day ->
                        Box(
                            Modifier
                                .weight(1f)
                                .padding(2.dp)
                        ) {
                            if (day == 0) {
                                Spacer(
                                    Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                )
                            } else {
                                val date = month.atDay(day)
                                DayCell(
                                    day = day,
                                    total = dailyTotals[day] ?: 0.0,
                                    maxDaily = maxDaily,
                                    isToday = date == LocalDate.now(),
                                    isSelected = date == selectedDay,
                                    onClick = { selectedDay = date }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Selected day detail
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                selectedDay.format(DateTimeFormatter.ofPattern("EEEE, dd MMM")),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (dayTotal > 0) {
                AnimatedMoney(
                    amount = dayTotal,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        if (dayExpenses.isEmpty()) {
            Text(
                "No expenses on this day.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            dayExpenses.forEach { e ->
                DayExpenseRow(e)
                Spacer(Modifier.height(8.dp))
            }
        }

        // Clearance for the floating action button.
        Spacer(Modifier.height(88.dp))
    }
}

@Composable
private fun DayCell(
    day: Int,
    total: Double,
    maxDaily: Double,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cell"
    )
    // Capped at 0.70: past that the mix lands in a mid-luminance dead zone
    // where neither black nor white text reaches 4.5:1.
    val intensity = if (maxDaily > 0 && total > 0) {
        (0.18f + 0.52f * (total / maxDaily).toFloat()).coerceIn(0.18f, 0.70f)
    } else 0f

    // Heat is mixed as an OPAQUE color rather than a translucent overlay, so its
    // luminance is knowable and the ink can be chosen to stay readable. A fixed
    // onSurface here went dark-on-dark (light theme) and light-on-light (dark).
    val heat = lerp(surface, primary, intensity)
    val heatSoft = lerp(surface, primary, intensity * 0.72f)

    val bg: Brush = when {
        isSelected -> Brush.linearGradient(listOf(primary, lerp(primary, surface, 0.22f)))
        total > 0 -> Brush.linearGradient(listOf(heat, heatSoft))
        else -> Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
    }
    val contentColor = when {
        isSelected -> inkOn(primary)
        total > 0 -> inkOn(heat)
        else -> MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .then(
                if (isToday && !isSelected)
                    Modifier.border(1.5.dp, primary, RoundedCornerShape(12.dp))
                else Modifier
            )
            .clickable(onClick = onClick)
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            day.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
            color = contentColor
        )
        if (total > 0) {
            Text(
                compact(total),
                // labelSmall (not a hardcoded 9sp) so it follows the Text size
                // setting instead of staying tiny.
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                color = contentColor
            )
        }
    }
}

@Composable
private fun DayExpenseRow(e: Expense) {
    val tint = e.category.tint()
    GlassCard(corner = 18.dp, contentPadding = 12.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(tint.copy(alpha = 0.35f), tint.copy(alpha = 0.12f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(e.category.emoji)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    e.note.ifBlank { e.category.label },
                    fontWeight = FontWeight.Medium
                )
                Text(
                    e.category.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                Money.format(e.amount),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

private fun compact(v: Double): String = when {
    v >= 1_000_000 -> "${(v / 1_000_000).toInt()}M"
    v >= 1_000 -> {
        val r = (v / 100).toInt() / 10.0
        if (r % 1.0 == 0.0) "${r.toInt()}k" else "${r}k"
    }
    else -> v.toInt().toString()
}
