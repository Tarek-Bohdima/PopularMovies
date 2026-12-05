package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.datastore.UserPreferencesDataSource
import io.github.tarekbohdima.cinescope.core.model.GridDensity
import io.github.tarekbohdima.cinescope.core.model.ThemeMode
import io.github.tarekbohdima.cinescope.core.model.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Settings held in memory, so tests can change them and watch what follows. */
internal class FakeUserPreferencesDataSource(initial: UserPreferences = UserPreferences()) :
    UserPreferencesDataSource {
    override val preferences = MutableStateFlow(initial)

    override suspend fun setThemeMode(themeMode: ThemeMode) =
        preferences.update { it.copy(themeMode = themeMode) }

    override suspend fun setDynamicColor(enabled: Boolean) =
        preferences.update { it.copy(dynamicColor = enabled) }

    override suspend fun setGridDensity(gridDensity: GridDensity) =
        preferences.update { it.copy(gridDensity = gridDensity) }

    override suspend fun setWatchRegion(region: String?) =
        preferences.update { it.copy(watchRegion = region) }

    override suspend fun setIncludeAdult(include: Boolean) =
        preferences.update { it.copy(includeAdult = include) }
}
