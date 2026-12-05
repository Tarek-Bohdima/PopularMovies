package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.datastore.UserPreferencesDataSource
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** The region whose streaming and store offers the detail screen lists. */
internal fun interface WatchRegion {
    /** An ISO 3166-1 alpha-2 code, e.g. "US". */
    suspend fun region(): String
}

/**
 * The region chosen in Settings or, when the user left it to the device, the device locale's
 * country (read on every call, so a change applies to the next movie), or the US when the locale
 * names none.
 */
internal class PreferredWatchRegion @Inject constructor(
    private val preferences: UserPreferencesDataSource,
) : WatchRegion {
    override suspend fun region(): String =
        preferences.preferences.first().watchRegion ?: deviceRegion()

    companion object {
        private const val FALLBACK = "US"
        private val ALPHA_2 = Regex("[A-Z]{2}")

        /** The default locale's country, or the US. */
        fun deviceRegion(): String = regionOf(Locale.getDefault())

        fun regionOf(locale: Locale): String =
            locale.country.takeIf { ALPHA_2.matches(it) } ?: FALLBACK
    }
}
