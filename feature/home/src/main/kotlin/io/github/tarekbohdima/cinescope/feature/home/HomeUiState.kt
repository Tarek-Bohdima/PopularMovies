package io.github.tarekbohdima.cinescope.feature.home

import androidx.annotation.StringRes
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory

/** Everything the home screen renders, as one immutable value. */
data class HomeUiState(
    /** The hero carousel. */
    val featured: List<Movie> = emptyList(),
    /** One row per list that has loaded, in [MovieCategory] order. */
    val sections: List<HomeSection> = emptyList(),
    val isLoading: Boolean = false,
    /** Offline with nothing loaded yet; once lists have loaded they stay on screen. */
    val showOfflineError: Boolean = false,
    /** Online, but every list failed to load. */
    val showLoadError: Boolean = false,
    val isRefreshing: Boolean = false,
)

data class HomeSection(val category: MovieCategory, val movies: List<Movie>)

/** The title of a TMDb list on screen. */
@get:StringRes
val MovieCategory.titleRes: Int
    get() = when (this) {
        MovieCategory.TRENDING -> R.string.category_trending
        MovieCategory.NOW_PLAYING -> R.string.category_now_playing
        MovieCategory.POPULAR -> R.string.category_popular
        MovieCategory.TOP_RATED -> R.string.category_top_rated
        MovieCategory.UPCOMING -> R.string.category_upcoming
    }
