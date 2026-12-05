package io.github.tarekbohdima.cinescope.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// CineScope palette: marquee gold on deep indigo (the launcher icon's colors), with a lavender
// secondary and a teal tertiary. Screens read colors from MaterialTheme.colorScheme only.

internal val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB300),
    onPrimary = Color(0xFF2A1B00),
    primaryContainer = Color(0xFF5C4300),
    onPrimaryContainer = Color(0xFFFFDEA6),
    secondary = Color(0xFFCBBEFF),
    onSecondary = Color(0xFF2A1B4D),
    secondaryContainer = Color(0xFF3D2F66),
    onSecondaryContainer = Color(0xFFE7DEFF),
    tertiary = Color(0xFF5FD4C8),
    onTertiary = Color(0xFF003733),
    tertiaryContainer = Color(0xFF00504A),
    onTertiaryContainer = Color(0xFF7DF1E4),
    background = Color(0xFF0F0C1C),
    onBackground = Color(0xFFE8E3F3),
    surface = Color(0xFF0F0C1C),
    onSurface = Color(0xFFE8E3F3),
    surfaceVariant = Color(0xFF2B2540),
    onSurfaceVariant = Color(0xFFCAC3DA),
    surfaceContainerLowest = Color(0xFF0A0815),
    surfaceContainerLow = Color(0xFF15112A),
    surfaceContainer = Color(0xFF1A1630),
    surfaceContainerHigh = Color(0xFF241E3F),
    surfaceContainerHighest = Color(0xFF2E2849),
    outline = Color(0xFF938DA3),
    outlineVariant = Color(0xFF48425A),
)

internal val LightColors = lightColorScheme(
    primary = Color(0xFF7A5900),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDEA6),
    onPrimaryContainer = Color(0xFF261900),
    secondary = Color(0xFF5A4A8C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE7DEFF),
    onSecondaryContainer = Color(0xFF160447),
    tertiary = Color(0xFF006A63),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF7DF1E4),
    onTertiaryContainer = Color(0xFF00201D),
    background = Color(0xFFFDF8FF),
    onBackground = Color(0xFF1C1A23),
    surface = Color(0xFFFDF8FF),
    onSurface = Color(0xFF1C1A23),
    surfaceVariant = Color(0xFFE6E0F0),
    onSurfaceVariant = Color(0xFF48454F),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F2FC),
    surfaceContainer = Color(0xFFF1ECF6),
    surfaceContainerHigh = Color(0xFFEBE6F0),
    surfaceContainerHighest = Color(0xFFE6E1EA),
    outline = Color(0xFF79757F),
    outlineVariant = Color(0xFFCAC4D0),
)

/** Score colors shared by every rating badge and card (fixed, so they read the same in any theme). */
object ScoreColors {
    private const val HIGH = 70
    private const val MIXED = 50
    val High = Color(0xFF4CAF50)
    val Mixed = Color(0xFFFFB300)
    val Low = Color(0xFFE5534B)

    /** [High] from 70, [Mixed] from 50, [Low] below, for a 0–100 score. */
    fun forScore(score: Int): Color = when {
        score >= HIGH -> High
        score >= MIXED -> Mixed
        else -> Low
    }
}
