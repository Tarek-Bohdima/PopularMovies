package io.github.tarekbohdima.cinescope.ui.navigation

import android.os.Parcelable
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import io.github.tarekbohdima.cinescope.R
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import kotlinx.parcelize.Parcelize

/**
 * Navigation 3 back-stack keys. They are Parcelable (not @Serializable NavKeys) so the back
 * stack can be saved with a plain listSaver while [Movie] stays a Parcelable domain type with
 * no serialization annotations.
 */
sealed interface Route : Parcelable

/** The Home tab's root: the feed. */
@Parcelize
data object HomeRoute : Route

/** The Search tab's root: title search and genres. */
@Parcelize
data object SearchRoute : Route

/** The Library tab's root: favorites and the watchlist. */
@Parcelize
data object LibraryRoute : Route

/** The Settings tab's root. */
@Parcelize
data object SettingsRoute : Route

/** "See all" for one TMDb list. */
@Parcelize
data class CategoryRoute(val category: MovieCategory) : Route

/**
 * One movie. [listTab] is the tab whose grid it was opened from (a category, search or the
 * library): on
 * wide windows it then shows in a detail pane beside that grid. It is null when the movie was
 * opened from the home feed, where it is a full screen. The tab also keys the list-detail scene,
 * so a movie open on one tab never shows beside another tab's grid.
 */
@Parcelize
data class MovieDetailRoute(
    val movie: Movie,
    val listTab: TopLevelDestination?,
    /**
     * Unique per opening (assigned by [AppNavigationState]). The same movie can be on the stack
     * twice (A → B → A through related movies), and each entry needs its own key: entries with
     * equal keys share their saved state and ViewModel store.
     */
    val instance: Int = 0,
) : Route

/** The navigation bar / rail destinations, each with its own back stack. */
enum class TopLevelDestination(
    val root: Route,
    @DrawableRes val icon: Int,
    @StringRes val label: Int,
) {
    HOME(HomeRoute, R.drawable.ic_nav_home, R.string.nav_home),
    SEARCH(SearchRoute, R.drawable.ic_nav_search, R.string.nav_search),
    LIBRARY(LibraryRoute, R.drawable.ic_nav_library, R.string.nav_library),
    SETTINGS(SettingsRoute, R.drawable.ic_nav_settings, R.string.nav_settings),
}
