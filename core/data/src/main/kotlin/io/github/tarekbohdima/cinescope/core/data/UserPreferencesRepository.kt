package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.model.GridDensity
import io.github.tarekbohdima.cinescope.core.model.ThemeMode
import io.github.tarekbohdima.cinescope.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/** The user's settings, kept on the device. */
interface UserPreferencesRepository {
    /** The current settings, then every change. */
    val preferences: Flow<UserPreferences>

    suspend fun setThemeMode(themeMode: ThemeMode)

    suspend fun setDynamicColor(enabled: Boolean)

    suspend fun setGridDensity(gridDensity: GridDensity)

    /** An ISO 3166-1 alpha-2 code, or null to follow the device. */
    suspend fun setWatchRegion(region: String?)

    suspend fun setIncludeAdult(include: Boolean)

    /** The region where-to-watch uses while [UserPreferences.watchRegion] is null. */
    fun deviceWatchRegion(): String
}
