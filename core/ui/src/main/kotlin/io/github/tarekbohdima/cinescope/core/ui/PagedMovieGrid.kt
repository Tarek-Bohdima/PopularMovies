package io.github.tarekbohdima.cinescope.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import io.github.tarekbohdima.cinescope.core.designsystem.component.MovieCard
import io.github.tarekbohdima.cinescope.core.designsystem.component.retryLabel
import io.github.tarekbohdima.cinescope.core.model.Movie

/**
 * A paged, adaptive grid of movie cards (as many columns as fit, as wide as [LocalGridDensity]
 * allows), or what stands in for it: a
 * progress indicator on the first load, the offline or error message when it fails, and
 * [emptyContent] when there is nothing to show. A failed next page shows a retry row at the end.
 * [modifier] (e.g. a test tag) applies to all of these.
 *
 * [isOnline] (null = not known yet) picks the offline message over the error one, and a failed
 * load is retried when the connection comes back.
 */
@Composable
fun PagedMovieGrid(
    movies: LazyPagingItems<Movie>,
    isOnline: Boolean?,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    state: LazyGridState = rememberLazyGridState(),
    emptyContent: @Composable () -> Unit = {},
) {
    RetryWhenBackOnline(movies, isOnline)
    val refresh = movies.loadState.refresh
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            movies.itemCount > 0 -> MovieGrid(movies, onMovieClick, contentPadding, state)

            refresh is LoadState.Loading ->
                CircularProgressIndicator(Modifier.testTag(PagedMovieGridTestTags.LOADING))

            refresh is LoadState.Error -> ScrollableMessage {
                if (isOnline == false) {
                    OfflineMessage(Modifier.testTag(PagedMovieGridTestTags.OFFLINE))
                } else {
                    LoadErrorMessage(
                        onRetry = movies::retry,
                        modifier = Modifier.testTag(PagedMovieGridTestTags.LOAD_ERROR),
                    )
                }
            }

            else -> emptyContent()
        }
    }
}

@Composable
private fun MovieGrid(
    movies: LazyPagingItems<Movie>,
    onMovieClick: (Movie) -> Unit,
    contentPadding: PaddingValues,
    state: LazyGridState,
) {
    val density = LocalGridDensity.current
    LazyVerticalGrid(
        columns = GridCells.Adaptive(density.minCellWidth),
        modifier = Modifier.fillMaxSize(),
        state = state,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(density.spacing),
        verticalArrangement = Arrangement.spacedBy(density.spacing),
    ) {
        items(
            count = movies.itemCount,
            key = movies.itemKey { it.movieId },
            contentType = movies.itemContentType { "movie" },
        ) { index ->
            movies[index]?.let { movie ->
                MovieCard(movie = movie, onClick = { onMovieClick(movie) })
            }
        }
        val append = movies.loadState.append
        if (append is LoadState.Loading || append is LoadState.Error) {
            item(key = "footer", span = { GridItemSpan(maxLineSpan) }, contentType = "footer") {
                AppendFooter(append, onRetry = movies::retry)
            }
        }
    }
}

@Composable
private fun AppendFooter(append: LoadState, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (append is LoadState.Error) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.load_more_error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(
                    onClick = onRetry,
                    modifier = Modifier.testTag(PagedMovieGridTestTags.APPEND_RETRY),
                ) { Text(retryLabel()) }
            }
        } else {
            CircularProgressIndicator(Modifier.testTag(PagedMovieGridTestTags.APPEND_LOADING))
        }
    }
}

/** A load that failed (first page or a later one) is retried when the connection comes back. */
@Composable
private fun RetryWhenBackOnline(movies: LazyPagingItems<Movie>, isOnline: Boolean?) {
    LaunchedEffect(isOnline) {
        val states = movies.loadState
        if (isOnline == true &&
            (states.refresh is LoadState.Error || states.append is LoadState.Error)
        ) {
            movies.retry()
        }
    }
}

/** Pull-to-refresh state for a paged list: refreshing what's already on screen. */
val LazyPagingItems<Movie>.isRefreshing: Boolean
    get() = loadState.refresh is LoadState.Loading && itemCount > 0

object PagedMovieGridTestTags {
    const val LOADING = "grid_loading"
    const val OFFLINE = "grid_offline"
    const val LOAD_ERROR = "grid_load_error"
    const val APPEND_LOADING = "grid_append_loading"
    const val APPEND_RETRY = "grid_append_retry"
}
