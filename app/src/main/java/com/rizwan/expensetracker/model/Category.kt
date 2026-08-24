package com.rizwan.expensetracker.model

import androidx.compose.ui.graphics.Color

/**
 * Expense categories.
 *
 * Each carries two tints: [color] for light backgrounds and [darkColor] —
 * lighter and less saturated — for dark/OLED, where the mid-tone version
 * would sit too close to the background to read cleanly.
 * Use `Category.tint()` from the UI layer to pick the right one.
 */
enum class Category(
    val label: String,
    val emoji: String,
    val color: Color,
    val darkColor: Color
) {
    FOOD("Food", "🍔", Color(0xFFEF5350), Color(0xFFFF8A80)),
    GROCERIES("Groceries", "🛒", Color(0xFF66BB6A), Color(0xFFA5D6A7)),
    TRAVEL("Travel", "🚗", Color(0xFF42A5F5), Color(0xFF90CAF9)),
    SHOPPING("Shopping", "🛍️", Color(0xFFAB47BC), Color(0xFFCE93D8)),
    BILLS("Bills", "🧾", Color(0xFFFFA726), Color(0xFFFFCC80)),
    HEALTH("Health", "💊", Color(0xFF26C6DA), Color(0xFF80DEEA)),
    ENTERTAINMENT("Fun", "🎬", Color(0xFFEC407A), Color(0xFFF48FB1)),
    EDUCATION("Education", "📚", Color(0xFF7E57C2), Color(0xFFB39DDB)),
    OTHER("Other", "📦", Color(0xFF8D6E63), Color(0xFFBCAAA4));

    companion object {
        fun fromName(name: String): Category =
            values().firstOrNull { it.name == name } ?: OTHER
    }
}
