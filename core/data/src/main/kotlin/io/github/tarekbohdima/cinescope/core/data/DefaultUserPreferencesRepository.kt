package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.datastore.UserPreferencesDataSource
import io.github.tarekbohdima.cinescope.core.model.GridDensity
import io.github.tarekbohdima.cinescope.core.model.ThemeMode
import io.github.tarekbohdima.cinescope.core.model.UserPreferences
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** [UserPreferencesRepository] over `:core:datastore` (a facade callers see instead of it). */
internal class DefaultUserPreferencesRepository @Inject constructor(
    private val local: UserPreferencesDataSource,
) : UserPreferencesRepository {
    override val preferences: Flow<UserPreferences> = local.preferences

    override suspend fun setThemeMode(themeMode: ThemeMode) = local.setThemeMode(themeMode)

    override suspend fun setDynamicColor(enabled: Boolean) = local.setDynamicColor(enabled)

    override suspend fun setGridDensity(gridDensity: GridDensity) =
        local.setGridDensity(gridDensity)

    override suspend fun setWatchRegion(region: String?) = local.setWatchRegion(region)

    override suspend fun setIncludeAdult(include: Boolean) = local.setIncludeAdult(include)

    override fun deviceWatchRegion(): String = PreferredWatchRegion.deviceRegion()
}
