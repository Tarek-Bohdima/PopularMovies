package io.github.tarekbohdima.cinescope.feature.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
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
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.ui.PagedMovieGrid
import io.github.tarekbohdima.cinescope.core.ui.ScrollableMessage
import kotlinx.coroutines.flow.flowOf

/** Stateful entry point: wires [LibraryViewModel] to the stateless [LibraryScreen]. */
@Composable
fun LibraryRoute(
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LibraryScreen(
        uiState = uiState,
        movies = viewModel.movies.collectAsLazyPagingItems(),
        onMovieClick = onMovieClick,
        onSelectShelf = viewModel::selectShelf,
        onSelectSort = viewModel::selectSort,
        onClearShelf = viewModel::clearShelf,
        modifier = modifier,
    )
}

/**
 * The Library tab: a segmented row picks the shelf (favorites, want to watch, watched), and its
 * movies fill the adaptive grid. The top bar sorts the shelf and empties it (after asking).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    uiState: LibraryUiState,
    movies: LazyPagingItems<Movie>,
    onMovieClick: (Movie) -> Unit,
    onSelectShelf: (LibraryShelf) -> Unit,
    onSelectSort: (LibrarySort) -> Unit,
    onClearShelf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.library_title)) },
                actions = {
                    if (movies.itemCount > 0) {
                        SortMenu(uiState.sort, onSelectSort)
                        ClearMenu(uiState.shelf, onClearShelf)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        Column(Modifier.padding(top = innerPadding.calculateTopPadding())) {
            ShelfPicker(uiState.shelf, onSelectShelf)
            // Edge-to-edge: the grid scrolls under the navigation bar but its last row clears it.
            PagedMovieGrid(
                movies = movies,
                // Stored on the device: never offline.
                isOnline = true,
                onMovieClick = onMovieClick,
                modifier = Modifier.testTag(LibraryTestTags.GRID),
                contentPadding = PaddingValues(
                    start = innerPadding.calculateStartPadding(layoutDirection) + 16.dp,
                    end = innerPadding.calculateEndPadding(layoutDirection) + 16.dp,
                    top = 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 16.dp,
                ),
                emptyContent = { EmptyShelf(uiState.shelf) },
            )
        }
    }
}

@Composable
private fun ShelfPicker(selected: LibraryShelf, onSelect: (LibraryShelf) -> Unit) {
    val shelves = LibraryShelf.entries
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag(LibraryTestTags.SHELVES),
    ) {
        shelves.forEachIndexed { index, shelf ->
            SegmentedButton(
                selected = shelf == selected,
                onClick = { onSelect(shelf) },
                shape = SegmentedButtonDefaults.itemShape(index, shelves.size),
                // The check mark would squeeze the labels on a phone; the fill shows the choice.
                icon = {},
            ) {
                Text(stringResource(shelf.titleRes), maxLines = 1)
            }
        }
    }
}

@Composable
private fun EmptyShelf(shelf: LibraryShelf) {
    val (icon, title, body) = when (shelf) {
        LibraryShelf.FAVORITES -> Triple(
            CineScopeIcons.FavoriteBorder,
            R.string.favorites_empty_title,
            R.string.favorites_empty_body,
        )

        LibraryShelf.WANT_TO_WATCH -> Triple(
            CineScopeIcons.BookmarkBorder,
            R.string.want_to_watch_empty_title,
            R.string.want_to_watch_empty_body,
        )

        LibraryShelf.WATCHED -> Triple(
            CineScopeIcons.Watched,
            R.string.watched_empty_title,
            R.string.watched_empty_body,
        )
    }
    ScrollableMessage {
        MessageState(
            icon = icon,
            title = stringResource(title),
            body = stringResource(body),
            modifier = Modifier.testTag(LibraryTestTags.EMPTY),
        )
    }
}

@Composable
private fun SortMenu(selected: LibrarySort, onSelect: (LibrarySort) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    IconButton(onClick = { expanded = true }) {
        Icon(
            painter = painterResource(CineScopeIcons.Sort),
            contentDescription = stringResource(R.string.sort),
        )
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        LibrarySort.entries.forEach { sort ->
            DropdownMenuItem(
                text = { Text(stringResource(sort.titleRes)) },
                leadingIcon = { RadioButton(selected = sort == selected, onClick = null) },
                onClick = {
                    expanded = false
                    onSelect(sort)
                },
                modifier = Modifier.semantics { role = Role.RadioButton },
            )
        }
    }
}

/** The overflow menu's "Remove all" for the shelf on show, confirmed in a dialog. */
@Composable
private fun ClearMenu(shelf: LibraryShelf, onClear: () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var confirming by rememberSaveable { mutableStateOf(false) }
    val (action, question) = when (shelf) {
        LibraryShelf.FAVORITES ->
            R.string.remove_all_favorites to R.string.remove_all_favorites_confirm

        LibraryShelf.WANT_TO_WATCH ->
            R.string.clear_want_to_watch to R.string.clear_want_to_watch_confirm

        LibraryShelf.WATCHED -> R.string.clear_watched to R.string.clear_watched_confirm
    }
    IconButton(onClick = { expanded = true }) {
        Icon(
            painter = painterResource(CineScopeIcons.MoreVert),
            contentDescription = stringResource(R.string.more_options),
        )
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        DropdownMenuItem(
            text = { Text(stringResource(action)) },
            onClick = {
                expanded = false
                confirming = true
            },
        )
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(action)) },
            text = { Text(stringResource(question)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirming = false
                        onClear()
                    },
                ) { Text(stringResource(R.string.remove)) }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

private val LibraryShelf.titleRes: Int
    get() = when (this) {
        LibraryShelf.FAVORITES -> R.string.shelf_favorites
        LibraryShelf.WANT_TO_WATCH -> R.string.shelf_want_to_watch
        LibraryShelf.WATCHED -> R.string.shelf_watched
    }

private val LibrarySort.titleRes: Int
    get() = when (this) {
        LibrarySort.RECENT -> R.string.sort_recent
        LibrarySort.TITLE -> R.string.sort_title
        LibrarySort.RATING -> R.string.sort_rating
    }

object LibraryTestTags {
    const val GRID = "library_grid"
    const val SHELVES = "library_shelves"
    const val EMPTY = "library_empty"
}

@Preview
@Composable
private fun LibraryScreenPreview() {
    val movies = List(6) { i -> Movie(i, "Movie $i", "", "", "Overview", 7.5, "2026-01-01") }
    CineScopeTheme {
        LibraryScreen(
            uiState = LibraryUiState(shelf = LibraryShelf.WANT_TO_WATCH),
            movies = flowOf(completePagingData(movies)).collectAsLazyPagingItems(),
            onMovieClick = {},
            onSelectShelf = {},
            onSelectSort = {},
            onClearShelf = {},
        )
    }
}

@Preview
@Composable
private fun LibraryScreenEmptyPreview() {
    CineScopeTheme {
        LibraryScreen(
            uiState = LibraryUiState(),
            movies = flowOf(completePagingData<Movie>()).collectAsLazyPagingItems(),
            onMovieClick = {},
            onSelectShelf = {},
            onSelectSort = {},
            onClearShelf = {},
        )
    }
}
