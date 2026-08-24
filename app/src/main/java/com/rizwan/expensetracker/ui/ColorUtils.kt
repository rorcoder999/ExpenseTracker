package com.rizwan.expensetracker.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.rizwan.expensetracker.model.Category

/**
 * Contrast helpers.
 *
 * Anything drawn on a *computed* background (heat-map cells, category chips)
 * can't safely use a fixed `onSurface` color: as the background darkens or
 * lightens the text silently becomes unreadable. These pick the ink from the
 * background's actual luminance instead.
 */

/** Perceived brightness, 0 (black) to 1 (white). */
fun Color.perceivedLuminance(): Float = 0.299f * red + 0.587f * green + 0.114f * blue

/** Text/icon color guaranteed to be legible on [background]. */
fun inkOn(background: Color): Color =
    if (background.perceivedLuminance() > 0.55f) Color(0xFF11131C) else Color.White

/**
 * Flatten a translucent color onto an opaque [base], yielding the opaque color
 * the eye actually sees — so its luminance can be measured.
 */
fun Color.flattenOver(base: Color): Color = lerp(base, copy(alpha = 1f), alpha)

/** The category tint appropriate to the active theme. */
@Composable
fun Category.tint(): Color = if (LocalIsDark.current) darkColor else color
