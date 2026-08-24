package com.rizwan.expensetracker.data

import android.content.Context

/** Persists user preferences: currency, theme mode, monthly budget. */
class SettingsRepository(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var currencyCode: String?
        get() = prefs.getString("currency", null)
        set(value) {
            prefs.edit().putString("currency", value).apply()
        }

    var themeMode: String
        get() = prefs.getString("theme", "SYSTEM") ?: "SYSTEM"
        set(value) {
            prefs.edit().putString("theme", value).apply()
        }

    var monthlyBudget: Double
        get() = Double.fromBits(prefs.getLong("budget", 0.0.toRawBits()))
        set(value) {
            prefs.edit().putLong("budget", value.toRawBits()).apply()
        }

    var textSize: String
        get() = prefs.getString("textSize", "NORMAL") ?: "NORMAL"
        set(value) {
            prefs.edit().putString("textSize", value).apply()
        }
}
