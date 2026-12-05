package io.github.tarekbohdima.cinescope.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tarekbohdima.cinescope.core.designsystem.component.CineScopeIcons
import io.github.tarekbohdima.cinescope.core.designsystem.component.MessageState
import io.github.tarekbohdima.cinescope.core.designsystem.component.MovieCard
import io.github.tarekbohdima.cinescope.core.designsystem.component.NavigateUpButton
import io.github.tarekbohdima.cinescope.core.designsystem.component.retryLabel
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory

private val GridCellMinWidth = 140.dp
private val GridSpacing = 12.dp

/**
 * Stateful entry point for a grid of movies. [onNavigateUp] is null where the screen is a
 * top-level destination (the Library tab), so no up arrow shows.
 */
@Composable
fun MovieGridRoute(
    source: MovieGridSource,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    onNavigateUp: (() -> Unit)? = null,
) {
    val viewModel = hiltViewModel<MovieGridViewModel, MovieGridViewModel.Factory>(
        creationCallback = { factory -> factory.create(source) },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MovieGridScreen(
        uiState = uiState,
        onMovieClick = onMovieClick,
        onRefresh = viewModel::refresh,
        onRemoveAllFavorites = viewModel::removeAllFavorites,
        onNavigateUp = onNavigateUp,
        modifier = modifier,
    )
}

/** A titled, adaptive grid of movie cards (as many columns as fit). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieGridScreen(
    uiState: MovieGridUiState,
    onMovieClick: (Movie) -> Unit,
    onRefresh: () -> Unit,
    onRemoveAllFavorites: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateUp: (() -> Unit)? = null,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(uiState.source.titleRes)) },
                navigationIcon = { if (onNavigateUp != null) NavigateUpButton(onNavigateUp) },
                actions = {
                    if (uiState.source == MovieGridSource.Favorites &&
                        uiState.movies.isNotEmpty()
                    ) {
                        FavoritesMenu(onRemoveAllFavorites = onRemoveAllFavorites)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        // Edge-to-edge: the grid scrolls under the navigation bar but its last row clears it.
        val contentPadding = PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection) + 16.dp,
            end = innerPadding.calculateEndPadding(layoutDirection) + 16.dp,
            top = 8.dp,
            bottom = innerPadding.calculateBottomPadding() + 16.dp,
        )
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            enabled = uiState.source is MovieGridSource.Category,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            GridContent(uiState, onMovieClick, onRefresh, contentPadding)
        }
    }
}

/** The grid, or the message or progress that stands in for it. */
@Composable
private fun GridContent(
    uiState: MovieGridUiState,
    onMovieClick: (Movie) -> Unit,
    onRefresh: () -> Unit,
    contentPadding: PaddingValues,
) {
    when {
        uiState.movies.isNotEmpty() -> MovieGrid(
            movies = uiState.movies,
            onMovieClick = onMovieClick,
            contentPadding = contentPadding,
        )

        uiState.showEmpty -> ScrollableMessage {
            MessageState(
                icon = CineScopeIcons.FavoriteBorder,
                title = stringResource(R.string.favorites_empty_title),
                body = stringResource(R.string.favorites_empty_body),
                modifier = Modifier.testTag(MovieGridTestTags.EMPTY),
            )
        }

        uiState.showOfflineError -> ScrollableMessage {
            MessageState(
                icon = CineScopeIcons.Offline,
                title = stringResource(R.string.offline_title),
                body = stringResource(R.string.offline_body),
                modifier = Modifier.testTag(MovieGridTestTags.OFFLINE),
            )
        }

        uiState.showLoadError -> ScrollableMessage {
            MessageState(
                icon = CineScopeIcons.Movie,
                title = stringResource(R.string.load_error_title),
                actionLabel = retryLabel(),
                onAction = onRefresh,
                modifier = Modifier.testTag(MovieGridTestTags.LOAD_ERROR),
            )
        }

        uiState.isLoading -> Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun MovieGrid(
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(GridCellMinWidth),
        modifier = Modifier
            .fillMaxSize()
            .testTag(MovieGridTestTags.GRID),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(GridSpacing),
        verticalArrangement = Arrangement.spacedBy(GridSpacing),
    ) {
        items(movies, key = { it.movieId }) { movie ->
            MovieCard(movie = movie, onClick = { onMovieClick(movie) })
        }
    }
}

@Composable
private fun FavoritesMenu(onRemoveAllFavorites: () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var confirming by rememberSaveable { mutableStateOf(false) }
    IconButton(onClick = { expanded = true }) {
        Icon(
            painter = painterResource(R.drawable.ic_more_vert),
            contentDescription = stringResource(R.string.more_options),
        )
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        DropdownMenuItem(
            text = { Text(stringResource(R.string.remove_all_favorites)) },
            onClick = {
                expanded = false
                confirming = true
            },
        )
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.remove_all_favorites)) },
            text = { Text(stringResource(R.string.remove_all_favorites_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirming = false
                        onRemoveAllFavorites()
                    },
                ) { Text(stringResource(R.string.remove)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    confirming = false
                }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

private val MovieGridSource.titleRes: Int
    get() = when (this) {
        is MovieGridSource.Category -> category.titleRes
        MovieGridSource.Favorites -> R.string.favorites
    }

object MovieGridTestTags {
    const val GRID = "movie_grid"
    const val EMPTY = "grid_empty"
    const val OFFLINE = "grid_offline"
    const val LOAD_ERROR = "grid_load_error"
}

@Preview
@Composable
private fun MovieGridScreenPreview() {
    CineScopeTheme {
        MovieGridScreen(
            uiState = MovieGridUiState(
                source = MovieGridSource.Category(MovieCategory.POPULAR),
                movies = List(6) { i ->
                    Movie(i, "Movie $i", "", "", "Overview", 7.5, "2026-01-01")
                },
            ),
            onMovieClick = {},
            onRefresh = {},
            onRemoveAllFavorites = {},
            onNavigateUp = {},
        )
    }
}

@Preview
@Composable
private fun MovieGridScreenEmptyFavoritesPreview() {
    CineScopeTheme {
        MovieGridScreen(
            uiState = MovieGridUiState(source = MovieGridSource.Favorites, showEmpty = true),
            onMovieClick = {},
            onRefresh = {},
            onRemoveAllFavorites = {},
        )
    }
}
