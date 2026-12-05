package io.github.tarekbohdima.cinescope.feature.home

import io.github.tarekbohdima.cinescope.core.model.MovieCategory

/**
 * What the "See all" grid renders besides the movies themselves, which come as a separate paged
 * flow (`MovieGridViewModel.movies`): their load state lives with them.
 */
data class MovieGridUiState(
    val category: MovieCategory,
    /** null until the network monitor first reports. */
    val isOnline: Boolean? = null,
)
