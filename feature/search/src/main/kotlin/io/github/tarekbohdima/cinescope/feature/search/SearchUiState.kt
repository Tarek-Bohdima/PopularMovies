package io.github.tarekbohdima.cinescope.feature.search

import io.github.tarekbohdima.cinescope.core.model.Genre

/** What the results are for: a title query (trimmed), a genre, both or neither. */
data class SearchCriteria(val query: String = "", val genreId: Int? = null) {
    val isEmpty: Boolean get() = query.isEmpty() && genreId == null
}

/**
 * Everything the search screen renders besides the results, which come as a separate paged flow
 * (`SearchViewModel.results`).
 */
data class SearchUiState(
    /** The text field, as typed. */
    val query: String = "",
    /** The genre chips; empty until TMDb's list loads. */
    val genres: List<Genre> = emptyList(),
    val selectedGenreId: Int? = null,
    /** False while nothing is asked for: the screen shows a prompt instead of results. */
    val showResults: Boolean = false,
    /** null until the network monitor first reports. */
    val isOnline: Boolean? = null,
)
