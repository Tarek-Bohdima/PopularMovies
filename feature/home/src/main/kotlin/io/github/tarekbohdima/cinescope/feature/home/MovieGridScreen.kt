package io.github.tarekbohdima.cinescope.feature.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import io.github.tarekbohdima.cinescope.core.data.completePagingData
import io.github.tarekbohdima.cinescope.core.designsystem.component.CineScopeIcons
import io.github.tarekbohdima.cinescope.core.designsystem.component.MessageState
import io.github.tarekbohdima.cinescope.core.designsystem.component.NavigateUpButton
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.ui.PagedMovieGrid
import io.github.tarekbohdima.cinescope.core.ui.ScrollableMessage
import io.github.tarekbohdima.cinescope.core.ui.isRefreshing
import kotlinx.coroutines.flow.flowOf

/** Stateful entry point for one TMDb list's "See all" grid. */
@Composable
fun MovieGridRoute(
    category: MovieCategory,
    onMovieClick: (Movie) -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = hiltViewModel<MovieGridViewModel, MovieGridViewModel.Factory>(
        creationCallback = { factory -> factory.create(category) },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MovieGridScreen(
        uiState = uiState,
        movies = viewModel.movies.collectAsLazyPagingItems(),
        onMovieClick = onMovieClick,
        onNavigateUp = onNavigateUp,
        modifier = modifier,
    )
}

/** A titled, paged, adaptive grid of one TMDb list's movie cards (as many columns as fit). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieGridScreen(
    uiState: MovieGridUiState,
    movies: LazyPagingItems<Movie>,
    onMovieClick: (Movie) -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(uiState.category.titleRes)) },
                navigationIcon = { NavigateUpButton(onNavigateUp) },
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
            isRefreshing = movies.isRefreshing,
            onRefresh = movies::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            PagedMovieGrid(
                movies = movies,
                isOnline = uiState.isOnline,
                onMovieClick = onMovieClick,
                modifier = Modifier.testTag(MovieGridTestTags.GRID),
                contentPadding = contentPadding,
            )
        }
    }
}

object MovieGridTestTags {
    const val GRID = "movie_grid"
}

@Preview
@Composable
private fun MovieGridScreenPreview() {
    val movies = List(6) { i -> Movie(i, "Movie $i", "", "", "Overview", 7.5, "2026-01-01") }
    CineScopeTheme {
        MovieGridScreen(
            uiState = MovieGridUiState(MovieCategory.POPULAR),
            movies = flowOf(completePagingData(movies)).collectAsLazyPagingItems(),
            onMovieClick = {},
            onNavigateUp = {},
        )
    }
}
