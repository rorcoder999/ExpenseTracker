package com.rizwan.expensetracker.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** A selectable currency option shown in Settings. */
data class CurrencyOption(val code: String, val symbol: String, val name: String)

/**
 * Currency formatting backed by Compose state — changing [currencyCode]
 * recomposes every screen that formats money.
 */
object Money {

    /** ISO 4217 code, or null to follow the device locale. */
    var currencyCode: String? by mutableStateOf(null)

    val options: List<CurrencyOption> = listOf(
        CurrencyOption("INR", "₹", "Indian Rupee"),
        CurrencyOption("USD", "$", "US Dollar"),
        CurrencyOption("EUR", "€", "Euro"),
        CurrencyOption("GBP", "£", "British Pound"),
        CurrencyOption("JPY", "¥", "Japanese Yen"),
        CurrencyOption("AED", "د.إ", "UAE Dirham"),
        CurrencyOption("SAR", "﷼", "Saudi Riyal"),
        CurrencyOption("AUD", "A$", "Australian Dollar"),
        CurrencyOption("CAD", "C$", "Canadian Dollar"),
        CurrencyOption("SGD", "S$", "Singapore Dollar"),
        CurrencyOption("CNY", "¥", "Chinese Yuan"),
        CurrencyOption("PKR", "₨", "Pakistani Rupee"),
        CurrencyOption("BDT", "৳", "Bangladeshi Taka"),
        CurrencyOption("LKR", "රු", "Sri Lankan Rupee")
    )

    private fun formatter(): NumberFormat {
        val nf = NumberFormat.getCurrencyInstance(Locale.getDefault())
        val code = currencyCode
        if (code != null) {
            runCatching { nf.currency = Currency.getInstance(code) }
        }
        nf.maximumFractionDigits = 2
        return nf
    }

    fun format(amount: Double): String = formatter().format(amount)

    /** Format without decimals — for compact chart/calendar labels. */
    fun formatWhole(amount: Double): String {
        val nf = formatter()
        nf.maximumFractionDigits = 0
        return nf.format(amount)
    }

    val symbol: String
        get() {
            val code = currencyCode
            if (code != null) {
                options.firstOrNull { it.code == code }?.let { return it.symbol }
                runCatching { return Currency.getInstance(code).symbol }
            }
            return runCatching {
                NumberFormat.getCurrencyInstance(Locale.getDefault()).currency?.symbol
            }.getOrNull() ?: "$"
        }
}
