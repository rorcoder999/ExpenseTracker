package com.rizwan.expensetracker.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rizwan.expensetracker.ui.LocalIsDark
import com.rizwan.expensetracker.ui.LocalIsOled
import com.rizwan.expensetracker.ui.Money

/**
 * A frosted-glass card: translucent gradient fill + a light-catching
 * gradient border, tuned separately for light, dark, and OLED themes.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = 24.dp,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(corner)

    // Fully OPAQUE. The frosted-glass version (translucent white over a gradient)
    // gave text an unstable, low-contrast ground and was the main readability
    // problem. A solid surface with a defined edge reads cleanly in every theme.
    val fill = SolidColor(MaterialTheme.colorScheme.surface)
    val borderBrush = SolidColor(MaterialTheme.colorScheme.outlineVariant)

    // background() does not set a content color, so provide it explicitly.
    CompositionLocalProvider(
        LocalContentColor provides MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape)
                .background(fill)
                .border(1.dp, borderBrush, shape)
                .padding(contentPadding),
            content = content
        )
    }
}

/** A money amount that animates (counts) toward its target value. */
@Composable
fun AnimatedMoney(
    amount: Double,
    style: TextStyle = MaterialTheme.typography.headlineLarge,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight = FontWeight.Bold
) {
    val animated by animateFloatAsState(
        targetValue = amount.toFloat(),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "money"
    )
    Text(
        text = Money.format(animated.toDouble()),
        style = style,
        color = color,
        fontWeight = fontWeight,
        maxLines = 1
    )
}
