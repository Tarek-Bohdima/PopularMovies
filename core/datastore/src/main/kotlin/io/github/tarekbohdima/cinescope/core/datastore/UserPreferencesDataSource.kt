package io.github.tarekbohdima.cinescope.core.datastore

import io.github.tarekbohdima.cinescope.core.model.GridDensity
import io.github.tarekbohdima.cinescope.core.model.ThemeMode
import io.github.tarekbohdima.cinescope.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/**
 * The user's settings, stored on the device. The only public type of `:core:datastore`: the
 * DataStore and its implementation are internal.
 */
interface UserPreferencesDataSource {
    /** The current settings, then every change. Never fails: unreadable storage gives defaults. */
    val preferences: Flow<UserPreferences>

    suspend fun setThemeMode(themeMode: ThemeMode)

    suspend fun setDynamicColor(enabled: Boolean)

    suspend fun setGridDensity(gridDensity: GridDensity)

    /** An ISO 3166-1 alpha-2 code, or null to follow the device's locale. */
    suspend fun setWatchRegion(region: String?)

    suspend fun setIncludeAdult(include: Boolean)
}
