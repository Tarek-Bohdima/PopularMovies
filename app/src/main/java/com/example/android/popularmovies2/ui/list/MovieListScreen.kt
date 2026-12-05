package com.example.android.popularmovies2.ui.list

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.popularmovies2.R
import com.example.android.popularmovies2.data.model.Movie
import com.example.android.popularmovies2.ui.image.MovieImage
import com.example.android.popularmovies2.ui.image.TmdbImages
import com.example.android.popularmovies2.ui.theme.PopularMoviesTheme

private const val PORTRAIT_COLUMNS = 2
private const val LANDSCAPE_COLUMNS = 4
private const val POSTER_ASPECT_RATIO = 2f / 3f

/** Stateful entry point: wires [MainViewModel] to the stateless [MovieListScreen]. */
@Composable
fun MovieListRoute(
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MovieListScreen(
        uiState = uiState,
        onSortOrderSelect = viewModel::selectSortOrder,
        onRefresh = viewModel::refresh,
        onDeleteAllFavorites = viewModel::deleteAllFavoriteMovies,
        onMovieClick = onMovieClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieListScreen(
    uiState: MainUiState,
    onSortOrderSelect: (SortOrder) -> Unit,
    onRefresh: () -> Unit,
    onDeleteAllFavorites: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(uiState.sortOrder.titleRes)) },
                actions = {
                    OverflowMenu(
                        onSortOrderSelect = onSortOrderSelect,
                        onDeleteAllFavorites = onDeleteAllFavorites,
                        onRefresh = onRefresh,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White,
                ),
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            if (uiState.showOfflineError) {
                OfflinePlaceholder()
            } else {
                val layoutDirection = LocalLayoutDirection.current
                MovieGrid(
                    movies = uiState.movies,
                    onMovieClick = onMovieClick,
                    // Edge-to-edge: the grid scrolls under the navigation bar but its last row
                    // clears it.
                    contentPadding = PaddingValues(
                        start = innerPadding.calculateStartPadding(layoutDirection),
                        end = innerPadding.calculateEndPadding(layoutDirection),
                        bottom = innerPadding.calculateBottomPadding(),
                    ),
                )
            }
        }
    }
}

@Composable
private fun OverflowMenu(
    onSortOrderSelect: (SortOrder) -> Unit,
    onDeleteAllFavorites: () -> Unit,
    onRefresh: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    IconButton(onClick = { expanded = true }) {
        Icon(
            painter = painterResource(R.drawable.ic_more_vert),
            contentDescription = stringResource(R.string.more_options),
        )
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        SortOrder.entries.forEach { order ->
            MenuItem(stringResource(order.menuLabelRes)) {
                expanded = false
                onSortOrderSelect(order)
            }
        }
        MenuItem(stringResource(R.string.delete_all_favorites)) {
            expanded = false
            onDeleteAllFavorites()
        }
        MenuItem(stringResource(R.string.menu_refresh)) {
            expanded = false
            onRefresh()
        }
    }
}

@Composable
private fun MenuItem(label: String, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(label, style = MaterialTheme.typography.labelLarge, color = Color.White) },
        onClick = onClick,
    )
}

@Composable
private fun MovieGrid(
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val columns =
        if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            LANDSCAPE_COLUMNS
        } else {
            PORTRAIT_COLUMNS
        }
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier
            .fillMaxSize()
            .testTag(MovieListTestTags.GRID),
        contentPadding = contentPadding,
    ) {
        items(movies, key = { it.movieId }) { movie ->
            MoviePoster(movie = movie, onClick = { onMovieClick(movie) })
        }
    }
}

@Composable
private fun MoviePoster(movie: Movie, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(1.dp),
        shape = RoundedCornerShape(2.dp),
    ) {
        MovieImage(
            url = TmdbImages.posterUrl(movie.posterPath),
            contentDescription = movie.originalTitle,
            placeholder = R.drawable.film_poster_placeholder,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(POSTER_ASPECT_RATIO),
        )
    }
}

@Composable
private fun OfflinePlaceholder(modifier: Modifier = Modifier) {
    // Scrollable so pull-to-refresh still works while offline. (A vertically scrollable Box has
    // unbounded height, so the image is anchored at the top rather than centered.)
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        Image(
            painter = painterResource(R.drawable.error_network),
            contentDescription = stringResource(R.string.connection_error_placeholder),
            modifier = Modifier
                .padding(116.dp)
                .testTag(MovieListTestTags.OFFLINE),
        )
    }
}

object MovieListTestTags {
    const val GRID = "movie_grid"
    const val OFFLINE = "offline_placeholder"
}

@Preview
@Composable
private fun MovieListScreenPreview() {
    PopularMoviesTheme {
        MovieListScreen(
            uiState = MainUiState(
                movies = List(6) { i ->
                    Movie(i, "Movie $i", "", "", "Overview", 7.5, "2026-01-01")
                },
            ),
            onSortOrderSelect = {},
            onRefresh = {},
            onDeleteAllFavorites = {},
            onMovieClick = {},
        )
    }
}

@Preview
@Composable
private fun MovieListScreenOfflinePreview() {
    PopularMoviesTheme {
        MovieListScreen(
            uiState = MainUiState(showOfflineError = true),
            onSortOrderSelect = {},
            onRefresh = {},
            onDeleteAllFavorites = {},
            onMovieClick = {},
        )
    }
}
