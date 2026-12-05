package io.github.tarekbohdima.cinescope.core.data

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class LocaleWatchRegionTest {
    @Test
    fun usesTheLocalesCountry() {
        assertEquals("DE", LocaleWatchRegion.regionOf(Locale.GERMANY))
        assertEquals("BR", LocaleWatchRegion.regionOf(Locale.forLanguageTag("pt-BR")))
    }

    @Test
    fun fallsBackToTheUsWithoutACountry() {
        assertEquals("US", LocaleWatchRegion.regionOf(Locale.ENGLISH))
        // A UN M.49 area such as Latin America (419) isn't a JustWatch region.
        assertEquals("US", LocaleWatchRegion.regionOf(Locale.forLanguageTag("es-419")))
    }

    @Test
    fun readsTheDefaultLocale() {
        val saved = Locale.getDefault()
        try {
            Locale.setDefault(Locale.JAPAN)
            assertEquals("JP", LocaleWatchRegion().region())
        } finally {
            Locale.setDefault(saved)
        }
    }
}
