package io.github.tarekbohdima.cinescope.feature.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import io.github.tarekbohdima.cinescope.core.data.completePagingData
import io.github.tarekbohdima.cinescope.core.designsystem.component.CineScopeIcons
import io.github.tarekbohdima.cinescope.core.designsystem.component.MessageState
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.ui.PagedMovieGrid
import io.github.tarekbohdima.cinescope.core.ui.ScrollableMessage
import kotlinx.coroutines.flow.flowOf

private val ScreenPadding = 16.dp

/** Stateful entry point: wires [SearchViewModel] to the stateless [SearchScreen]. */
@Composable
fun SearchRoute(
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SearchScreen(
        uiState = uiState,
        results = viewModel.results.collectAsLazyPagingItems(),
        onQueryChange = viewModel::onQueryChange,
        onGenreClick = viewModel::onGenreClick,
        onMovieClick = onMovieClick,
        modifier = modifier,
    )
}

/** A search field, genre chips, and the matching movies in a paged grid. */
@Composable
fun SearchScreen(
    uiState: SearchUiState,
    results: LazyPagingItems<Movie>,
    onQueryChange: (String) -> Unit,
    onGenreClick: (Int) -> Unit,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            Column(Modifier.statusBarsPadding()) {
                SearchField(query = uiState.query, onQueryChange = onQueryChange)
                if (uiState.genres.isNotEmpty()) {
                    GenreChips(uiState.genres, uiState.selectedGenreId, onGenreClick)
                }
            }
        },
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        // Edge-to-edge: the grid scrolls under the navigation bar but its last row clears it.
        val contentPadding = PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection) + ScreenPadding,
            end = innerPadding.calculateEndPadding(layoutDirection) + ScreenPadding,
            top = 8.dp,
            bottom = innerPadding.calculateBottomPadding() + ScreenPadding,
        )
        val content = Modifier
            .fillMaxSize()
            .padding(top = innerPadding.calculateTopPadding())
        if (uiState.showResults) {
            PagedMovieGrid(
                movies = results,
                isOnline = uiState.isOnline,
                onMovieClick = onMovieClick,
                modifier = content.testTag(SearchTestTags.RESULTS),
                contentPadding = contentPadding,
                emptyContent = {
                    ScrollableMessage {
                        MessageState(
                            icon = CineScopeIcons.Movie,
                            title = stringResource(R.string.search_empty_title),
                            body = stringResource(R.string.search_empty_body),
                            modifier = Modifier.testTag(SearchTestTags.EMPTY),
                        )
                    }
                },
            )
        } else {
            ScrollableMessage(content) {
                MessageState(
                    icon = CineScopeIcons.Search,
                    title = stringResource(R.string.search_idle_title),
                    body = stringResource(R.string.search_idle_body),
                    modifier = Modifier.testTag(SearchTestTags.IDLE),
                )
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val keyboard = LocalSoftwareKeyboardController.current
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 8.dp)
            .testTag(SearchTestTags.FIELD),
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { Icon(painterResource(CineScopeIcons.Search), contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        painter = painterResource(CineScopeIcons.Close),
                        contentDescription = stringResource(R.string.clear_search),
                    )
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        // Results already follow the text; the action key just puts the keyboard away.
        keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
    )
}

@Composable
private fun GenreChips(genres: List<Genre>, selectedGenreId: Int?, onGenreClick: (Int) -> Unit) {
    val description = stringResource(R.string.genres)
    LazyRow(
        modifier = Modifier.semantics { contentDescription = description },
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(genres, key = { it.id }) { genre ->
            FilterChip(
                selected = genre.id == selectedGenreId,
                onClick = { onGenreClick(genre.id) },
                label = { Text(genre.name) },
            )
        }
    }
}

object SearchTestTags {
    const val FIELD = "search_field"
    const val RESULTS = "search_results"
    const val IDLE = "search_idle"
    const val EMPTY = "search_empty"
}

@Preview
@Composable
private fun SearchScreenPreview() {
    val movies = List(6) { i -> Movie(i, "Movie $i", "", "", "Overview", 7.5, "2026-01-01") }
    CineScopeTheme {
        SearchScreen(
            uiState = SearchUiState(
                query = "star",
                genres = listOf(Genre(28, "Action"), Genre(35, "Comedy"), Genre(18, "Drama")),
                selectedGenreId = 28,
                showResults = true,
            ),
            results = flowOf(completePagingData(movies)).collectAsLazyPagingItems(),
            onQueryChange = {},
            onGenreClick = {},
            onMovieClick = {},
        )
    }
}

@Preview
@Composable
private fun SearchScreenIdlePreview() {
    CineScopeTheme {
        SearchScreen(
            uiState = SearchUiState(),
            results = flowOf(completePagingData<Movie>()).collectAsLazyPagingItems(),
            onQueryChange = {},
            onGenreClick = {},
            onMovieClick = {},
        )
    }
}
