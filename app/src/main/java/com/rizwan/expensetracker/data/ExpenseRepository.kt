package com.rizwan.expensetracker.data

import android.content.Context
import com.rizwan.expensetracker.model.Expense
import org.json.JSONArray

/**
 * Persists expenses locally as a JSON array inside SharedPreferences.
 * Simple and dependency-free — no database engine required.
 */
class ExpenseRepository(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences("expense_data", Context.MODE_PRIVATE)

    fun load(): List<Expense> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    add(Expense.fromJson(arr.getJSONObject(i)))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(expenses: List<Expense>) {
        val arr = JSONArray()
        expenses.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    companion object {
        private const val KEY = "expenses_json"
    }
}
