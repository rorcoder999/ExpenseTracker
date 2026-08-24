package com.rizwan.expensetracker.model

import org.json.JSONObject
import java.time.LocalDate

/**
 * A single expense entry.
 *
 * @param dateEpochDay the day the expense occurred, as [LocalDate.toEpochDay].
 * @param createdAt insertion timestamp (millis) used for recency ordering.
 */
data class Expense(
    val id: Long,
    val amount: Double,
    val category: Category,
    val note: String,
    val dateEpochDay: Long,
    val createdAt: Long
) {
    val date: LocalDate get() = LocalDate.ofEpochDay(dateEpochDay)

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("amount", amount)
        put("category", category.name)
        put("note", note)
        put("dateEpochDay", dateEpochDay)
        put("createdAt", createdAt)
    }

    companion object {
        fun fromJson(o: JSONObject): Expense = Expense(
            id = o.getLong("id"),
            amount = o.getDouble("amount"),
            category = Category.fromName(o.optString("category", "OTHER")),
            note = o.optString("note", ""),
            dateEpochDay = o.getLong("dateEpochDay"),
            createdAt = o.optLong("createdAt", 0L)
        )
    }
}
