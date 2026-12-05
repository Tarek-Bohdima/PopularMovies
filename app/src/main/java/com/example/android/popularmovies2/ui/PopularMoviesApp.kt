package com.example.android.popularmovies2.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.android.popularmovies2.feature.detail.DetailRoute
import com.example.android.popularmovies2.feature.movies.MovieListRoute
import com.example.android.popularmovies2.ui.navigation.MovieDetailRoute
import com.example.android.popularmovies2.ui.navigation.MovieListRoute as MovieListKey
import com.example.android.popularmovies2.ui.navigation.Route

private val backStackSaver = listSaver<SnapshotStateList<Route>, Route>(
    save = { it.toList() },
    restore = { it.toMutableStateList() },
)

/**
 * App root: a Navigation 3 back stack (survives configuration change and process death) and a
 * NavDisplay. The ViewModelStore decorator scopes each entry's ViewModel to that entry, so every
 * opened movie gets its own DetailViewModel, cleared when the entry is popped.
 */
@Composable
fun PopularMoviesApp(modifier: Modifier = Modifier) {
    val backStack = rememberSaveable(saver = backStackSaver) {
        mutableStateListOf<Route>(MovieListKey)
    }
    NavDisplay(
        backStack = backStack,
        // Expose Compose test tags to UiAutomator (baseline profile generator, benchmarks).
        modifier = modifier.semantics { testTagsAsResourceId = true },
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<MovieListKey> {
                MovieListRoute(onMovieClick = { movie -> backStack.add(MovieDetailRoute(movie)) })
            }
            entry<MovieDetailRoute> { key ->
                DetailRoute(movie = key.movie, onNavigateUp = { backStack.removeLastOrNull() })
            }
        },
    )
}
