package io.github.tarekbohdima.cinescope.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.tarekbohdima.cinescope.core.model.GridDensity
import io.github.tarekbohdima.cinescope.core.model.ThemeMode
import io.github.tarekbohdima.cinescope.core.model.UserPreferences
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import timber.log.Timber

/**
 * [UserPreferencesDataSource] over Preferences DataStore; maps the stored keys to the domain
 * [UserPreferences] at this edge (Mapper). Enums are stored by name, and a name this version
 * doesn't know (written by a newer one) reads as the default.
 */
internal class DataStoreUserPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : UserPreferencesDataSource {

    override val preferences: Flow<UserPreferences> = dataStore.data
        .catch { error ->
            if (error !is IOException) throw error
            Timber.w(error, "Can't read the settings; using the defaults")
            emit(emptyPreferences())
        }
        .map { it.toUserPreferences() }
        .distinctUntilChanged()

    override suspend fun setThemeMode(themeMode: ThemeMode) = set(THEME_MODE, themeMode.name)

    override suspend fun setDynamicColor(enabled: Boolean) = set(DYNAMIC_COLOR, enabled)

    override suspend fun setGridDensity(gridDensity: GridDensity) =
        set(GRID_DENSITY, gridDensity.name)

    override suspend fun setWatchRegion(region: String?) {
        require(region == null || ALPHA_2.matches(region)) { "Not a region code: $region" }
        dataStore.edit {
            if (region == null) it.remove(WATCH_REGION) else it[WATCH_REGION] = region
        }
    }

    override suspend fun setIncludeAdult(include: Boolean) = set(INCLUDE_ADULT, include)

    private suspend fun <T> set(key: Preferences.Key<T>, value: T) {
        dataStore.edit { it[key] = value }
    }

    private fun Preferences.toUserPreferences(): UserPreferences {
        val defaults = UserPreferences()
        return UserPreferences(
            themeMode = enumOrNull<ThemeMode>(this[THEME_MODE]) ?: defaults.themeMode,
            dynamicColor = this[DYNAMIC_COLOR] ?: defaults.dynamicColor,
            gridDensity = enumOrNull<GridDensity>(this[GRID_DENSITY]) ?: defaults.gridDensity,
            watchRegion = this[WATCH_REGION]?.takeIf { ALPHA_2.matches(it) },
            includeAdult = this[INCLUDE_ADULT] ?: defaults.includeAdult,
        )
    }

    private inline fun <reified E : Enum<E>> enumOrNull(name: String?): E? =
        enumValues<E>().find { it.name == name }

    private companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val GRID_DENSITY = stringPreferencesKey("grid_density")
        val WATCH_REGION = stringPreferencesKey("watch_region")
        val INCLUDE_ADULT = booleanPreferencesKey("include_adult")
        val ALPHA_2 = Regex("[A-Z]{2}")
    }
}
