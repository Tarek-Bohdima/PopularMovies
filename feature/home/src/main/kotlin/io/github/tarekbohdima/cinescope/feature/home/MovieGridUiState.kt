package io.github.tarekbohdima.cinescope.feature.home

import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory

/** What a grid screen lists: one TMDb list ("See all") or the user's favorites. */
sealed interface MovieGridSource {
    data class Category(val category: MovieCategory) : MovieGridSource

    data object Favorites : MovieGridSource
}

/** Everything the grid screen renders, as one immutable value. */
data class MovieGridUiState(
    val source: MovieGridSource,
    val movies: List<Movie> = emptyList(),
    val isLoading: Boolean = false,
    /** A remote list, offline, with nothing loaded. Favorites are local and work offline. */
    val showOfflineError: Boolean = false,
    /** A remote list that failed to load while online. */
    val showLoadError: Boolean = false,
    /** Favorites with no movies in them. */
    val showEmpty: Boolean = false,
    val isRefreshing: Boolean = false,
)
