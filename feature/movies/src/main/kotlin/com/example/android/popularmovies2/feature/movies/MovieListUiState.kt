package com.example.android.popularmovies2.feature.movies

import androidx.annotation.StringRes
import com.example.android.popularmovies2.core.model.Movie
import com.example.android.popularmovies2.core.model.MovieCategory

/** Everything the movie-list screen renders, as one immutable value. */
data class MovieListUiState(
    val sortOrder: SortOrder = SortOrder.POPULAR,
    val movies: List<Movie> = emptyList(),
    val showOfflineError: Boolean = false,
    val isRefreshing: Boolean = false,
)

/**
 * What the list shows. A remote list carries its [MovieCategory]; [FAVORITES] has none (local,
 * live). Adding a list means adding an entry here: the ViewModel has no per-list branches.
 */
enum class SortOrder(
    @StringRes val titleRes: Int,
    @StringRes val menuLabelRes: Int,
    val category: MovieCategory?,
) {
    POPULAR(R.string.popular_movies_title, R.string.popular, MovieCategory.POPULAR),
    TOP_RATED(R.string.top_rated_movies_title, R.string.top_rated, MovieCategory.TOP_RATED),
    FAVORITES(R.string.favorites, R.string.favorites, category = null),
}
