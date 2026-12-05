package io.github.tarekbohdima.cinescope.feature.settings

import io.github.tarekbohdima.cinescope.core.data.RatingsRepository
import io.github.tarekbohdima.cinescope.core.data.UserPreferencesRepository
import io.github.tarekbohdima.cinescope.core.model.GridDensity
import io.github.tarekbohdima.cinescope.core.model.ThemeMode
import io.github.tarekbohdima.cinescope.core.model.UserPreferences
import io.github.tarekbohdima.cinescope.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val preferences = MutableStateFlow(UserPreferences())
    private val userPreferencesRepository = mock<UserPreferencesRepository>()
    private val ratingsRepository = mock<RatingsRepository>()

    @Before
    fun setUp() {
        whenever(userPreferencesRepository.preferences).thenReturn(preferences)
        whenever(userPreferencesRepository.deviceWatchRegion()).thenReturn("DE")
    }

    private fun newViewModel() = SettingsViewModel(userPreferencesRepository, ratingsRepository)

    @Test
    fun uiState_isEmptyUntilTheSettingsAreRead() {
        assertEquals(SettingsUiState(), newViewModel().uiState.value)
    }

    @Test
    fun uiState_followsTheSettings() = runTest {
        val vm = newViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(SettingsUiState(UserPreferences(), deviceRegion = "DE"), vm.uiState.value)

        preferences.value = UserPreferences(themeMode = ThemeMode.LIGHT)

        assertEquals(ThemeMode.LIGHT, vm.uiState.value.preferences?.themeMode)
    }

    @Test
    fun everyChange_isWrittenToTheRepository() = runTest {
        val vm = newViewModel()
        vm.setThemeMode(ThemeMode.SYSTEM)
        vm.setDynamicColor(true)
        vm.setGridDensity(GridDensity.COMPACT)
        vm.setWatchRegion("JP")
        vm.setWatchRegion(null)
        vm.setIncludeAdult(true)

        verify(userPreferencesRepository).setThemeMode(ThemeMode.SYSTEM)
        verify(userPreferencesRepository).setDynamicColor(true)
        verify(userPreferencesRepository).setGridDensity(GridDensity.COMPACT)
        verify(userPreferencesRepository).setWatchRegion("JP")
        verify(userPreferencesRepository).setWatchRegion(null)
        verify(userPreferencesRepository).setIncludeAdult(true)
    }

    @Test
    fun clearRatingsCache_emptiesTheCache() = runTest {
        newViewModel().clearRatingsCache()
        verify(ratingsRepository).clearCache()
    }
}
