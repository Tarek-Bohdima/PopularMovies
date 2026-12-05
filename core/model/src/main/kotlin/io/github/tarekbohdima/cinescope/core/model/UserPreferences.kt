package io.github.tarekbohdima.cinescope.core.model

/**
 * The user's settings. The defaults are what a fresh install shows: the dark cinema theme, no
 * dynamic color, comfortable grids, the device's region and no adult titles.
 *
 * @property watchRegion an ISO 3166-1 alpha-2 code for where-to-watch offers, or null to follow
 *   the device's locale.
 */
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val dynamicColor: Boolean = false,
    val gridDensity: GridDensity = GridDensity.COMFORTABLE,
    val watchRegion: String? = null,
    val includeAdult: Boolean = false,
)

/** Light or dark colors: fixed, or following the system's dark theme. */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

/** How large the posters in the movie grids are. */
enum class GridDensity {
    COMFORTABLE,
    COMPACT,
}
