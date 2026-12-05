package io.github.tarekbohdima.cinescope.feature.home

import io.github.tarekbohdima.cinescope.core.model.MovieCategory

/** What a grid screen lists: one TMDb list ("See all") or the user's favorites. */
sealed interface MovieGridSource {
    data class Category(val category: MovieCategory) : MovieGridSource

    data object Favorites : MovieGridSource
}

/**
 * What the grid screen renders besides the movies themselves, which come as a separate paged
 * flow (`MovieGridViewModel.movies`): their load state lives with them.
 */
data class MovieGridUiState(
    val source: MovieGridSource,
    /** null until the network monitor first reports. */
    val isOnline: Boolean? = null,
)
