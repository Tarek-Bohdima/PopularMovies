package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.model.GridDensity
import io.github.tarekbohdima.cinescope.core.model.ThemeMode
import io.github.tarekbohdima.cinescope.core.model.UserPreferences
import java.util.Locale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultUserPreferencesRepositoryTest {
    private val local = FakeUserPreferencesDataSource()
    private val repository = DefaultUserPreferencesRepository(local)

    @Test
    fun everySetter_writesThroughToTheDataSource() = runTest {
        repository.setThemeMode(ThemeMode.LIGHT)
        repository.setDynamicColor(true)
        repository.setGridDensity(GridDensity.COMPACT)
        repository.setWatchRegion("GB")
        repository.setIncludeAdult(true)

        assertEquals(
            UserPreferences(ThemeMode.LIGHT, true, GridDensity.COMPACT, "GB", true),
            repository.preferences.first(),
        )
    }

    @Test
    fun deviceWatchRegion_isTheLocalesCountry() {
        val saved = Locale.getDefault()
        try {
            Locale.setDefault(Locale.CANADA)
            assertEquals("CA", repository.deviceWatchRegion())
        } finally {
            Locale.setDefault(saved)
        }
    }
}
