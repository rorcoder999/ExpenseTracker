package com.rizwan.expensetracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.rizwan.expensetracker.data.ExpenseRepository
import com.rizwan.expensetracker.data.SettingsRepository
import com.rizwan.expensetracker.model.Category
import com.rizwan.expensetracker.model.Expense
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.YearMonth

class ExpenseViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ExpenseRepository(app)
    private val settings = SettingsRepository(app)

    private val _expenses = MutableStateFlow(
        repo.load().sortedByDescending { it.createdAt }
    )
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    // ---- Settings --------------------------------------------------------

    private val _themeMode = MutableStateFlow(ThemeMode.fromName(settings.themeMode))
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _monthlyBudget = MutableStateFlow(settings.monthlyBudget)
    val monthlyBudget: StateFlow<Double> = _monthlyBudget.asStateFlow()

    private val _textSize = MutableStateFlow(TextSize.fromName(settings.textSize))
    val textSize: StateFlow<TextSize> = _textSize.asStateFlow()

    fun setTextSize(size: TextSize) {
        _textSize.value = size
        settings.textSize = size.name
    }

    init {
        Money.currencyCode = settings.currencyCode
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        settings.themeMode = mode.name
    }

    fun setCurrency(code: String?) {
        Money.currencyCode = code
        settings.currencyCode = code
    }

    fun setMonthlyBudget(amount: Double) {
        _monthlyBudget.value = amount
        settings.monthlyBudget = amount
    }

    fun addExpense(amount: Double, category: Category, note: String, date: LocalDate) {
        val now = System.currentTimeMillis()
        val e = Expense(
            id = now,
            amount = amount,
            category = category,
            note = note.trim(),
            dateEpochDay = date.toEpochDay(),
            createdAt = now
        )
        update(_expenses.value + e)
    }

    /** Edit in place, preserving the entry's identity and list position. */
    fun updateExpense(
        id: Long,
        amount: Double,
        category: Category,
        note: String,
        date: LocalDate
    ) {
        update(
            _expenses.value.map { e ->
                if (e.id != id) e else e.copy(
                    amount = amount,
                    category = category,
                    note = note.trim(),
                    dateEpochDay = date.toEpochDay()
                )
            }
        )
    }

    /** Removes an entry and returns it, so the caller can offer an undo. */
    fun deleteExpense(id: Long): Expense? {
        val removed = _expenses.value.firstOrNull { it.id == id } ?: return null
        update(_expenses.value.filterNot { it.id == id })
        return removed
    }

    /** Puts a deleted entry back (undo). */
    fun restoreExpense(e: Expense) {
        if (_expenses.value.none { it.id == e.id }) update(_expenses.value + e)
    }

    /** All expenses as CSV, newest first. */
    fun exportCsv(): String {
        val sb = StringBuilder("Date,Category,Note,Amount,Currency\n")
        val currency = Money.currencyCode ?: ""
        _expenses.value.forEach { e ->
            sb.append(e.date)
                .append(',').append(e.category.label)
                .append(',').append(csvEscape(e.note))
                .append(',').append(e.amount)
                .append(',').append(currency)
                .append('\n')
        }
        return sb.toString()
    }

    private fun csvEscape(s: String): String =
        if (s.contains(',') || s.contains('"') || s.contains('\n')) {
            '"' + s.replace("\"", "\"\"") + '"'
        } else s

    private fun update(list: List<Expense>) {
        val sorted = list.sortedByDescending { it.createdAt }
        _expenses.value = sorted
        repo.save(sorted)
    }

    // ---- Derived helpers -------------------------------------------------

    fun totalForMonth(month: YearMonth): Double =
        _expenses.value.filter { YearMonth.from(it.date) == month }.sumOf { it.amount }

    fun totalsByCategory(month: YearMonth): Map<Category, Double> =
        _expenses.value
            .filter { YearMonth.from(it.date) == month }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

    /** Total spent per day for the given month, keyed by day-of-month. */
    fun dailyTotals(month: YearMonth): Map<Int, Double> =
        _expenses.value
            .filter { YearMonth.from(it.date) == month }
            .groupBy { it.date.dayOfMonth }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

    /** Totals for the last [count] months (oldest first) as label -> total. */
    fun lastMonthsTotals(count: Int): List<Pair<YearMonth, Double>> {
        val start = YearMonth.now().minusMonths((count - 1).toLong())
        return (0 until count).map { i ->
            val ym = start.plusMonths(i.toLong())
            ym to _expenses.value.filter { YearMonth.from(it.date) == ym }.sumOf { it.amount }
        }
    }
}
