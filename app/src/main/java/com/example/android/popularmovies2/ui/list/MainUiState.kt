package com.example.android.popularmovies2.ui.list

import androidx.annotation.StringRes
import com.example.android.popularmovies2.R
import com.example.android.popularmovies2.data.model.Movie

/** Everything the movie-list screen renders, as one immutable value. */
data class MainUiState(
    val sortOrder: SortOrder = SortOrder.POPULAR,
    val movies: List<Movie> = emptyList(),
    val showOfflineError: Boolean = false,
    val isRefreshing: Boolean = false,
)

enum class SortOrder(@StringRes val titleRes: Int, @StringRes val menuLabelRes: Int) {
    POPULAR(R.string.popular_movies_title, R.string.popular),
    TOP_RATED(R.string.top_rated_movies_title, R.string.top_rated),
    FAVORITES(R.string.favorites, R.string.favorites),
}
