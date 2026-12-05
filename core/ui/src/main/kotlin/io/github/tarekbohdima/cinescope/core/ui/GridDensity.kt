package io.github.tarekbohdima.cinescope.core.ui

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.tarekbohdima.cinescope.core.model.GridDensity

/**
 * The user's grid density (a setting), provided once at the app's root so every movie grid
 * follows it without each screen passing it down. Static: it changes only from Settings, and then
 * every grid should redraw anyway.
 */
val LocalGridDensity = staticCompositionLocalOf { GridDensity.COMFORTABLE }

/** The narrowest a poster column may get: the grid fits as many columns as it can. */
internal val GridDensity.minCellWidth: Dp
    get() = when (this) {
        GridDensity.COMFORTABLE -> 140.dp
        GridDensity.COMPACT -> 104.dp
    }

internal val GridDensity.spacing: Dp
    get() = when (this) {
        GridDensity.COMFORTABLE -> 12.dp
        GridDensity.COMPACT -> 8.dp
    }
