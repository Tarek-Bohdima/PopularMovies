package io.github.tarekbohdima.cinescope

import io.github.tarekbohdima.cinescope.core.data.UserPreferencesRepository
import io.github.tarekbohdima.cinescope.core.model.GridDensity
import io.github.tarekbohdima.cinescope.core.model.ThemeMode
import io.github.tarekbohdima.cinescope.core.model.UserPreferences
import io.github.tarekbohdima.cinescope.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class MainActivityViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private class FakeRepository(override val preferences: Flow<UserPreferences>) :
        UserPreferencesRepository {
        override suspend fun setThemeMode(themeMode: ThemeMode) = Unit
        override suspend fun setDynamicColor(enabled: Boolean) = Unit
        override suspend fun setGridDensity(gridDensity: GridDensity) = Unit
        override suspend fun setWatchRegion(region: String?) = Unit
        override suspend fun setIncludeAdult(include: Boolean) = Unit
        override fun deviceWatchRegion() = "US"
    }

    @Test
    fun preferences_areNullUntilRead() {
        val vm = MainActivityViewModel(FakeRepository(MutableSharedFlow()))
        assertNull(vm.preferences.value)
    }

    @Test
    fun preferences_followTheSettingsWithoutACollector() {
        val settings = MutableStateFlow(UserPreferences())
        val vm = MainActivityViewModel(FakeRepository(settings))
        assertEquals(UserPreferences(), vm.preferences.value)

        settings.value = UserPreferences(themeMode = ThemeMode.LIGHT)

        assertEquals(ThemeMode.LIGHT, vm.preferences.value?.themeMode)
    }
}
