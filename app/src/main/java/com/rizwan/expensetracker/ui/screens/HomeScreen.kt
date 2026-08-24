package com.rizwan.expensetracker.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rizwan.expensetracker.model.Category
import com.rizwan.expensetracker.model.Expense
import com.rizwan.expensetracker.ui.HeroGradient
import com.rizwan.expensetracker.ui.HeroPillScrim
import com.rizwan.expensetracker.ui.Money
import com.rizwan.expensetracker.ui.components.AnimatedMoney
import com.rizwan.expensetracker.ui.components.GlassCard
import com.rizwan.expensetracker.ui.inkOn
import com.rizwan.expensetracker.ui.tint
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val dayFmt = DateTimeFormatter.ofPattern("EEE, dd MMM")

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    expenses: List<Expense>,
    monthlyBudget: Double,
    onDelete: (Long) -> Unit,
    onEdit: (Expense) -> Unit,
    modifier: Modifier = Modifier
) {
    val thisMonth = YearMonth.now()
    val monthTotal = expenses
        .filter { YearMonth.from(it.date) == thisMonth }
        .sumOf { it.amount }
    val todayTotal = expenses
        .filter { it.date == LocalDate.now() }
        .sumOf { it.amount }

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf<Category?>(null) }

    val visible = expenses.filter { e ->
        (filter == null || e.category == filter) &&
            (query.isBlank() ||
                e.note.contains(query, ignoreCase = true) ||
                e.category.label.contains(query, ignoreCase = true))
    }
    val filtering = query.isNotBlank() || filter != null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        // Extra bottom room so the last row clears the floating action button.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            HeroCard(
                monthTotal = monthTotal,
                todayTotal = todayTotal,
                budget = monthlyBudget,
                month = thisMonth
            )
        }

        if (expenses.isNotEmpty()) {
            item {
                Spacer(Modifier.height(2.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search notes or categories") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        AnimatedVisibility(
                            visible = query.isNotEmpty(),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                val used = Category.values().filter { c -> expenses.any { it.category == c } }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            label = "All",
                            selected = filter == null,
                            tint = MaterialTheme.colorScheme.primary,
                            onClick = { filter = null }
                        )
                    }
                    items(used) { c ->
                        FilterChip(
                            label = "${c.emoji} ${c.label}",
                            selected = filter == c,
                            tint = c.tint(),
                            onClick = { filter = if (filter == c) null else c }
                        )
                    }
                }
            }

            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (filtering) "Results" else "Recent expenses",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    AnimatedVisibility(
                        visible = filtering,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Text(
                            "${visible.size} · ${Money.format(visible.sumOf { it.amount })}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (expenses.isEmpty()) {
            item { EmptyState("No expenses yet.\nTap + to add your first one. ✨") }
        } else if (visible.isEmpty()) {
            item { EmptyState("Nothing matches that filter. 🔍") }
        } else {
            items(visible, key = { it.id }) { e ->
                Box(Modifier.animateItemPlacement(spring(stiffness = Spring.StiffnessMediumLow))) {
                    ExpenseRow(
                        e = e,
                        onDelete = { onDelete(e.id) },
                        onClick = { onEdit(e) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    tint: Color,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "filter"
    )
    Box(
        Modifier
            .scale(scale)
            .clip(RoundedCornerShape(50))
            .background(if (selected) tint else Color.Transparent)
            .border(
                1.dp,
                if (selected) tint else MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            // Ink is derived from the chip's own fill, so it stays legible
            // whatever the category color and theme.
            color = if (selected) inkOn(tint) else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun HeroCard(
    monthTotal: Double,
    todayTotal: Double,
    budget: Double,
    month: YearMonth
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(HeroGradient)
            .padding(22.dp)
    ) {
        // Solid white throughout: translucent white on this gradient measured
        // ~2:1 contrast, which is why these lines were hard to read.
        Text(
            "Spent in ${month.month.name.lowercase().replaceFirstChar { it.uppercase() }}",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White
        )
        Spacer(Modifier.height(4.dp))
        AnimatedMoney(
            amount = monthTotal,
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    // Darkening scrim, not a lightening one — a white overlay
                    // raised the background toward the text color.
                    .background(HeroPillScrim)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    "Today: ${Money.format(todayTotal)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }

        if (budget > 0) {
            Spacer(Modifier.height(16.dp))
            BudgetBar(spent = monthTotal, budget = budget)
        }
    }
}

@Composable
private fun BudgetBar(spent: Double, budget: Double) {
    val target = (spent / budget).toFloat().coerceIn(0f, 1f)
    val fraction by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "budget"
    )
    val over = spent > budget
    val barColor = when {
        over -> Color(0xFFFF5252)
        target > 0.85f -> Color(0xFFFFC400)
        else -> Color(0xFF69F0AE)
    }
    val remaining = budget - spent

    Column {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                if (over) "Over budget! 😬"
                else "${Money.formatWhole(remaining)} left",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = if (over) FontWeight.Bold else FontWeight.Normal
            )
            Text(
                "${Money.formatWhole(spent)} / ${Money.formatWhole(budget)}",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.25f))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(barColor)
            )
        }
    }
}

@Composable
private fun ExpenseRow(e: Expense, onDelete: () -> Unit, onClick: () -> Unit) {
    val tint = e.category.tint()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "row"
    )

    Box(
        Modifier
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
    ) {
        GlassCard(corner = 18.dp, contentPadding = 12.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(tint.copy(alpha = 0.35f), tint.copy(alpha = 0.12f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(e.category.emoji, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        e.note.ifBlank { e.category.label },
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                    Text(
                        "${e.category.label} · ${e.date.format(dayFmt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    Money.format(e.amount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
