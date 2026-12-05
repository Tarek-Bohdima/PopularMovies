package io.github.tarekbohdima.cinescope.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tarekbohdima.cinescope.core.data.RatingsRepository
import io.github.tarekbohdima.cinescope.core.data.UserPreferencesRepository
import io.github.tarekbohdima.cinescope.core.model.GridDensity
import io.github.tarekbohdima.cinescope.core.model.ThemeMode
import io.github.tarekbohdima.cinescope.core.model.UserPreferences
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The Settings screen's state.
 *
 * @property preferences null until the settings have been read.
 * @property deviceRegion the region where-to-watch uses when the user leaves it to the device.
 */
data class SettingsUiState(val preferences: UserPreferences? = null, val deviceRegion: String = "")

/** Reads and changes the user's settings, and empties the ratings cache. */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val ratingsRepository: RatingsRepository,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = userPreferencesRepository.preferences
        .map { SettingsUiState(it, userPreferencesRepository.deviceWatchRegion()) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            SettingsUiState(),
        )

    fun setThemeMode(themeMode: ThemeMode) = update { setThemeMode(themeMode) }

    fun setDynamicColor(enabled: Boolean) = update { setDynamicColor(enabled) }

    fun setGridDensity(gridDensity: GridDensity) = update { setGridDensity(gridDensity) }

    /** [region] is an ISO 3166-1 alpha-2 code, or null to follow the device. */
    fun setWatchRegion(region: String?) = update { setWatchRegion(region) }

    fun setIncludeAdult(include: Boolean) = update { setIncludeAdult(include) }

    fun clearRatingsCache() {
        viewModelScope.launch { ratingsRepository.clearCache() }
    }

    private fun update(change: suspend UserPreferencesRepository.() -> Unit) {
        viewModelScope.launch { userPreferencesRepository.change() }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
