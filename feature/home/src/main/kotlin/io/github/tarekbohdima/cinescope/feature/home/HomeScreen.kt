package io.github.tarekbohdima.cinescope.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tarekbohdima.cinescope.core.designsystem.component.CineScopeIcons
import io.github.tarekbohdima.cinescope.core.designsystem.component.HeroCarousel
import io.github.tarekbohdima.cinescope.core.designsystem.component.MessageState
import io.github.tarekbohdima.cinescope.core.designsystem.component.MovieCard
import io.github.tarekbohdima.cinescope.core.designsystem.component.SectionHeader
import io.github.tarekbohdima.cinescope.core.designsystem.component.retryLabel
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory

private val RowCardWidth = 140.dp
private val ScreenPadding = 16.dp

/** Stateful entry point: wires [HomeViewModel] to the stateless [HomeScreen]. */
@Composable
fun HomeRoute(
    onMovieClick: (Movie) -> Unit,
    onSeeAll: (MovieCategory) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onMovieClick = onMovieClick,
        onSeeAll = onSeeAll,
        onRefresh = viewModel::refresh,
        modifier = modifier,
    )
}

/** The home feed: a featured carousel, then one horizontal row per TMDb list. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onMovieClick: (Movie) -> Unit,
    onSeeAll: (MovieCategory) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.home_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        // Edge-to-edge: content scrolls under the navigation bar but its end clears it.
        val contentPadding = PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection),
            end = innerPadding.calculateEndPadding(layoutDirection),
            bottom = innerPadding.calculateBottomPadding() + ScreenPadding,
        )
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            HomeContent(uiState, onMovieClick, onSeeAll, onRefresh, contentPadding)
        }
    }
}

/** The feed, or the message or progress that stands in for it. */
@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onMovieClick: (Movie) -> Unit,
    onSeeAll: (MovieCategory) -> Unit,
    onRefresh: () -> Unit,
    contentPadding: PaddingValues,
) {
    when {
        uiState.sections.isNotEmpty() -> HomeFeed(
            uiState = uiState,
            onMovieClick = onMovieClick,
            onSeeAll = onSeeAll,
            contentPadding = contentPadding,
        )

        uiState.showOfflineError -> ScrollableMessage {
            MessageState(
                icon = CineScopeIcons.Offline,
                title = stringResource(R.string.offline_title),
                body = stringResource(R.string.offline_body),
                modifier = Modifier.testTag(HomeTestTags.OFFLINE),
            )
        }

        uiState.showLoadError -> ScrollableMessage {
            MessageState(
                icon = CineScopeIcons.Movie,
                title = stringResource(R.string.load_error_title),
                actionLabel = retryLabel(),
                onAction = onRefresh,
                modifier = Modifier.testTag(HomeTestTags.LOAD_ERROR),
            )
        }

        uiState.isLoading -> Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(Modifier.testTag(HomeTestTags.LOADING))
        }
    }
}

@Composable
private fun HomeFeed(
    uiState: HomeUiState,
    onMovieClick: (Movie) -> Unit,
    onSeeAll: (MovieCategory) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag(HomeTestTags.FEED),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (uiState.featured.isNotEmpty()) {
            item(key = "featured", contentType = "featured") {
                HeroCarousel(
                    movies = uiState.featured,
                    onMovieClick = onMovieClick,
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp),
                )
            }
        }
        uiState.sections.forEach { section ->
            item(key = "header_${section.category}", contentType = "header") {
                SectionHeader(
                    title = stringResource(section.category.titleRes),
                    onSeeAll = { onSeeAll(section.category) },
                    modifier = Modifier.padding(start = ScreenPadding, end = 4.dp),
                )
            }
            item(key = "row_${section.category}", contentType = "row") {
                MovieRow(
                    movies = section.movies,
                    onMovieClick = onMovieClick,
                    modifier = Modifier.testTag(HomeTestTags.row(section.category)),
                )
            }
        }
    }
}

@Composable
private fun MovieRow(
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(movies, key = { it.movieId }) { movie ->
            MovieCard(movie = movie, onClick = { onMovieClick(movie) }, width = RowCardWidth)
        }
    }
}

/** Scrollable so pull-to-refresh still works on an error or offline message. */
@Composable
internal fun ScrollableMessage(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 96.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        content()
    }
}

object HomeTestTags {
    const val FEED = "home_feed"
    const val LOADING = "home_loading"
    const val OFFLINE = "home_offline"
    const val LOAD_ERROR = "home_load_error"

    fun row(category: MovieCategory): String = "home_row_${category.name}"
}

private val previewMovies = List(6) { i ->
    Movie(i, "Movie $i", "", "", "Overview", 7.5 - i * 0.6, "2026-01-01")
}

@Preview
@Composable
private fun HomeScreenPreview() {
    CineScopeTheme {
        HomeScreen(
            uiState = HomeUiState(
                featured = previewMovies,
                sections = MovieCategory.entries.map { HomeSection(it, previewMovies) },
            ),
            onMovieClick = {},
            onSeeAll = {},
            onRefresh = {},
        )
    }
}

@Preview
@Composable
private fun HomeScreenOfflinePreview() {
    CineScopeTheme {
        HomeScreen(
            uiState = HomeUiState(showOfflineError = true),
            onMovieClick = {},
            onSeeAll = {},
            onRefresh = {},
        )
    }
}
