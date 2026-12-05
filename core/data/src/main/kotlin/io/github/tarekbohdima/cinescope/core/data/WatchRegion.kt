package io.github.tarekbohdima.cinescope.core.data

import java.util.Locale
import javax.inject.Inject

/** The region whose streaming and store offers the detail screen lists. */
internal fun interface WatchRegion {
    /** An ISO 3166-1 alpha-2 code, e.g. "US". */
    fun region(): String
}

/**
 * The device locale's country (read on every call, so a locale change applies to the next movie),
 * or the US when the locale names none. A settings choice replaces it later (#64).
 */
internal class LocaleWatchRegion @Inject constructor() : WatchRegion {
    override fun region(): String = regionOf(Locale.getDefault())

    companion object {
        private const val FALLBACK = "US"
        private val ALPHA_2 = Regex("[A-Z]{2}")

        fun regionOf(locale: Locale): String =
            locale.country.takeIf { ALPHA_2.matches(it) } ?: FALLBACK
    }
}
