package com.rizwan.expensetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rizwan.expensetracker.model.Category
import com.rizwan.expensetracker.ui.ExpenseViewModel
import com.rizwan.expensetracker.ui.LocalIsDark
import com.rizwan.expensetracker.ui.Money
import com.rizwan.expensetracker.ui.tint
import com.rizwan.expensetracker.ui.components.Bar
import com.rizwan.expensetracker.ui.components.BarChart
import com.rizwan.expensetracker.ui.components.DonutChart
import com.rizwan.expensetracker.ui.components.GlassCard
import com.rizwan.expensetracker.ui.components.categorySlices
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val monthFmt = DateTimeFormatter.ofPattern("MMMM yyyy")
private val shortMonthFmt = DateTimeFormatter.ofPattern("MMM")

@Composable
fun ChartsScreen(vm: ExpenseViewModel, modifier: Modifier = Modifier) {
    val expenses by vm.expenses.collectAsState()
    var month by remember { mutableStateOf(YearMonth.now()) }

    val monthExpenses = expenses.filter { YearMonth.from(it.date) == month }
    val totalsByCategory: Map<Category, Double> = monthExpenses
        .groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.amount } }

    val monthsBack = 6
    val start = YearMonth.now().minusMonths((monthsBack - 1).toLong())
    val monthlyBars = (0 until monthsBack).map { i ->
        val ym = start.plusMonths(i.toLong())
        Bar(
            label = ym.format(shortMonthFmt),
            value = expenses.filter { YearMonth.from(it.date) == ym }.sumOf { it.amount }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Month selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { month = month.minusMonths(1) }) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous month")
            }
            Text(
                month.format(monthFmt),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = { month = month.plusMonths(1) },
                enabled = month < YearMonth.now()
            ) {
                Icon(Icons.Filled.ChevronRight, contentDescription = "Next month")
            }
        }

        // Quick stats
        val total = monthExpenses.sumOf { it.amount }
        val count = monthExpenses.size
        val avgPerEntry = if (count > 0) total / count else 0.0
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("Entries", count.toString(), Modifier.weight(1f))
            StatTile("Avg / entry", Money.formatWhole(avgPerEntry), Modifier.weight(1f))
        }

        // Top category insight
        val top = totalsByCategory.maxByOrNull { it.value }
        if (top != null && total > 0) {
            val topTint = top.key.tint()
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        topTint.copy(alpha = 0.4f),
                                        topTint.copy(alpha = 0.12f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) { Text(top.key.emoji) }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Top category: ${top.key.label}",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            "${Money.format(top.value)} · ${(top.value / total * 100).toInt()}% of this month",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        GlassCard {
            Text(
                "Spending by category",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            DonutChart(slices = categorySlices(totalsByCategory, LocalIsDark.current))
        }

        GlassCard {
            Text(
                "Last $monthsBack months",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))
            BarChart(
                bars = monthlyBars,
                barBrush = Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                    )
                )
            )
            Spacer(Modifier.height(8.dp))
            val avg = monthlyBars.map { it.value }.filter { it > 0 }.average()
            if (!avg.isNaN()) {
                Text(
                    "Average: ${Money.format(avg)} / month",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Clearance for the floating action button.
        Spacer(Modifier.height(88.dp))
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier, corner = 18.dp, contentPadding = 14.dp) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}
