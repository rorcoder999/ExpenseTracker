package com.rizwan.expensetracker.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.times
import androidx.core.view.WindowCompat

/** User-selectable theme modes. */
enum class ThemeMode(val label: String, val emoji: String) {
    SYSTEM("System", "⚙️"),
    LIGHT("Light", "☀️"),
    DARK("Dark", "🌙"),
    OLED("Pure Black", "🖤");

    companion object {
        fun fromName(n: String): ThemeMode = values().firstOrNull { it.name == n } ?: SYSTEM
    }
}

// ---- Palette -------------------------------------------------------------

val Violet = Color(0xFF7C4DFF)
val VioletDeep = Color(0xFF5E35B1)
val Cyan = Color(0xFF00E5FF)
val Teal = Color(0xFF1DE9B6)
val Pink = Color(0xFFFF4D8D)
val Amber = Color(0xFFFFC400)

// Readability-first palette: near-black on near-white in light, and a genuinely
// light foreground on a genuinely dark ground in dark. Secondary text is much
// closer to the body color than a typical Material scheme, because "muted grey
// on a tinted panel" was the main thing making this app hard to read.
private val LightColors = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF312E81),
    secondary = Color(0xFF00695C),
    tertiary = Pink,
    background = Color(0xFFF4F5F9),
    onBackground = Color(0xFF11131A),
    surface = Color.White,
    onSurface = Color(0xFF11131A),
    surfaceVariant = Color(0xFFEBEDF3),
    onSurfaceVariant = Color(0xFF454A57),
    outline = Color(0xFF8E94A3),
    outlineVariant = Color(0xFFD3D7E0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA5B4FC),
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF3730A3),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Teal,
    tertiary = Pink,
    background = Color(0xFF0F1116),
    onBackground = Color(0xFFF3F5F9),
    surface = Color(0xFF191C23),
    onSurface = Color(0xFFF3F5F9),
    surfaceVariant = Color(0xFF242832),
    onSurfaceVariant = Color(0xFFC5CAD6),
    outline = Color(0xFF767D8C),
    outlineVariant = Color(0xFF333845)
)

private val OledColors = DarkColors.copy(
    background = Color.Black,
    surface = Color(0xFF101216),
    surfaceVariant = Color(0xFF181B21),
    outlineVariant = Color(0xFF2A2E37)
)

/** True when the resolved theme is a dark one (dark or OLED). */
val LocalIsDark = staticCompositionLocalOf { false }

/** True only in pure-black OLED mode. */
val LocalIsOled = staticCompositionLocalOf { false }

/**
 * Flat page background.
 *
 * This used to be a multi-stop gradient with translucent cards floating on it.
 * That reads as washed-out: text sat on a surface whose color shifted down the
 * page, so nothing had a stable, high-contrast ground. One solid color instead.
 */
@Composable
fun appBackgroundBrush(): Brush {
    val color = MaterialTheme.colorScheme.background
    return Brush.verticalGradient(listOf(color, color))
}

/**
 * Signature hero gradient used on the summary card and accents.
 *
 * These stops are deliberately deep: white body text needs 4.5:1 contrast, and
 * the previous bright cyan-blue end measured 2.4:1 — the big amount and its
 * labels were effectively unreadable. Every stop here clears 5:1 against white.
 */
val HeroGradient = Brush.linearGradient(
    listOf(Color(0xFF5B21B6), Color(0xFF4338CA), Color(0xFF3730A3))
)

/** Darkening overlay for pills sitting on [HeroGradient] — keeps white text legible. */
val HeroPillScrim = Color(0x2E000000)

/** User-selectable text size, multiplying every type style. */
enum class TextSize(val label: String, val scale: Float) {
    // "Small" is the old default; the new default is a real step up in size.
    COMPACT("Small", 1.0f),
    NORMAL("Default", 1.15f),
    LARGE("Large", 1.32f),
    HUGE("Huge", 1.5f);

    companion object {
        fun fromName(n: String): TextSize = values().firstOrNull { it.name == n } ?: NORMAL
    }
}

/** Material's default type scale, with every size multiplied by [scale]. */
private fun scaledTypography(scale: Float): Typography {
    val d = Typography()
    // Weight is bumped alongside size: Material's default Normal weight at small
    // sizes is what makes secondary lines look faint on a phone.
    fun TextStyle.s(weight: FontWeight? = null): TextStyle = copy(
        fontSize = if (fontSize.isSpecified) fontSize * scale else fontSize,
        lineHeight = if (lineHeight.isSpecified) lineHeight * scale else lineHeight,
        fontWeight = weight ?: fontWeight
    )
    return Typography(
        displayLarge = d.displayLarge.s(),
        displayMedium = d.displayMedium.s(),
        displaySmall = d.displaySmall.s(),
        headlineLarge = d.headlineLarge.s(),
        headlineMedium = d.headlineMedium.s(),
        headlineSmall = d.headlineSmall.s(),
        titleLarge = d.titleLarge.s(),
        titleMedium = d.titleMedium.s(),
        titleSmall = d.titleSmall.s(),
        bodyLarge = d.bodyLarge.s(FontWeight.Medium),
        bodyMedium = d.bodyMedium.s(FontWeight.Medium),
        bodySmall = d.bodySmall.s(FontWeight.Medium),
        labelLarge = d.labelLarge.s(FontWeight.Medium),
        labelMedium = d.labelMedium.s(FontWeight.Medium),
        labelSmall = d.labelSmall.s(FontWeight.Medium)
    )
}

@Composable
fun ExpenseTheme(
    mode: ThemeMode = ThemeMode.SYSTEM,
    textSize: TextSize = TextSize.NORMAL,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (mode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.OLED -> true
    }
    val oled = mode == ThemeMode.OLED
    val colors = when {
        oled -> OledColors
        dark -> DarkColors
        else -> LightColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colors.background.toArgb()
            window.navigationBarColor =
                if (oled) Color.Black.toArgb() else colors.surface.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }

    CompositionLocalProvider(
        LocalIsDark provides dark,
        LocalIsOled provides oled
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = scaledTypography(textSize.scale),
            content = content
        )
    }
}
