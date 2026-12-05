package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.model.UserPreferences
import java.util.Locale
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PreferredWatchRegionTest {
    @Test
    fun usesTheLocalesCountry() {
        assertEquals("DE", PreferredWatchRegion.regionOf(Locale.GERMANY))
        assertEquals("BR", PreferredWatchRegion.regionOf(Locale.forLanguageTag("pt-BR")))
    }

    @Test
    fun fallsBackToTheUsWithoutACountry() {
        assertEquals("US", PreferredWatchRegion.regionOf(Locale.ENGLISH))
        // A UN M.49 area such as Latin America (419) isn't a JustWatch region.
        assertEquals("US", PreferredWatchRegion.regionOf(Locale.forLanguageTag("es-419")))
    }

    @Test
    fun withoutAChoice_readsTheDefaultLocale() = runTest {
        val saved = Locale.getDefault()
        try {
            Locale.setDefault(Locale.JAPAN)
            assertEquals("JP", PreferredWatchRegion(FakeUserPreferencesDataSource()).region())
        } finally {
            Locale.setDefault(saved)
        }
    }

    @Test
    fun theRegionChosenInSettings_winsOverTheLocale() = runTest {
        val preferences = FakeUserPreferencesDataSource(UserPreferences(watchRegion = "FR"))
        assertEquals("FR", PreferredWatchRegion(preferences).region())
    }
}
