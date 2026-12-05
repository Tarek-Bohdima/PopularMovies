package io.github.tarekbohdima.cinescope.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.tarekbohdima.cinescope.R
import io.github.tarekbohdima.cinescope.core.designsystem.component.CineScopeIcons
import io.github.tarekbohdima.cinescope.core.designsystem.component.MessageState
import io.github.tarekbohdima.cinescope.feature.detail.DetailRoute
import io.github.tarekbohdima.cinescope.feature.home.HomeRoute as HomeScreenRoute
import io.github.tarekbohdima.cinescope.feature.home.MovieGridRoute
import io.github.tarekbohdima.cinescope.feature.home.MovieGridSource
import io.github.tarekbohdima.cinescope.ui.navigation.AppNavigationState
import io.github.tarekbohdima.cinescope.ui.navigation.CategoryRoute
import io.github.tarekbohdima.cinescope.ui.navigation.HomeRoute
import io.github.tarekbohdima.cinescope.ui.navigation.LibraryRoute
import io.github.tarekbohdima.cinescope.ui.navigation.MovieDetailRoute
import io.github.tarekbohdima.cinescope.ui.navigation.Route
import io.github.tarekbohdima.cinescope.ui.navigation.TopLevelDestination
import io.github.tarekbohdima.cinescope.ui.navigation.rememberAppNavigationState

/**
 * App root: an adaptive navigation suite (bottom bar on phones, rail on wider windows) around a
 * Navigation 3 NavDisplay. Grids are list panes and movies opened from them detail panes, so on
 * wide windows they sit side by side. The ViewModelStore decorator scopes each entry's ViewModel
 * to that entry, cleared when the entry is popped.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun CineScopeApp(modifier: Modifier = Modifier) {
    val navigation = rememberAppNavigationState()
    val backStack = navigation.backStack

    // No gap between panes (b/418201867), as in the Nav3 material list-detail recipe.
    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val directive = remember(windowAdaptiveInfo) {
        calculatePaneScaffoldDirective(
            windowAdaptiveInfo,
        ).copy(horizontalPartitionSpacerSize = 0.dp)
    }
    val twoPane = directive.maxHorizontalPartitions > 1
    val listDetailStrategy = rememberListDetailSceneStrategy<Route>(
        // One entry per back press: closing a movie leaves its grid (and the placeholder) on
        // screen. The default pops until the pane layout changes, and with a placeholder both
        // panes stay expanded, so it would pop the grid as well.
        backNavigationBehavior = BackNavigationBehavior.PopLatest,
        directive = directive,
    )

    // A movie fills a phone screen: hide the bar there. Wide windows keep the rail.
    val isNavBarVisible = twoPane || backStack.lastOrNull() !is MovieDetailRoute
    val navSuiteState = rememberNavigationSuiteScaffoldState()
    LaunchedEffect(isNavBarVisible) {
        if (isNavBarVisible) navSuiteState.show() else navSuiteState.hide()
    }

    NavigationSuiteScaffold(
        // Expose Compose test tags to UiAutomator (baseline profile generator, benchmarks).
        modifier = modifier.semantics { testTagsAsResourceId = true },
        state = navSuiteState,
        navigationItems = {
            TopLevelDestination.entries.forEach { destination ->
                NavigationSuiteItem(
                    selected = destination == navigation.current,
                    onClick = { navigation.select(destination) },
                    icon = { Icon(painterResource(destination.icon), contentDescription = null) },
                    label = { Text(stringResource(destination.label)) },
                )
            }
        },
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = navigation::back,
            sceneStrategies = listOf(listDetailStrategy),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = appEntries(navigation, twoPane),
        )
    }
}

/** Which screen each route shows, and which routes are list or detail panes. */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private fun appEntries(navigation: AppNavigationState, twoPane: Boolean) = entryProvider<Route> {
    entry<HomeRoute> {
        HomeScreenRoute(
            onMovieClick = { movie ->
                navigation.openMovie(movie)
            },
            onSeeAll = { category -> navigation.navigate(CategoryRoute(category)) },
        )
    }
    entry<CategoryRoute>(
        // Panes are keyed by tab, so a scene never pairs one tab's grid with another tab's movie
        // (NavDisplay shows Home's stack under the current tab's). "See all" lives on Home.
        metadata = ListDetailSceneStrategy.listPane(
            sceneKey = TopLevelDestination.HOME,
            detailPlaceholder = { DetailPlaceholder() },
        ),
    ) { key ->
        MovieGridRoute(
            source = MovieGridSource.Category(key.category),
            onMovieClick = navigation::openMovieFromList,
            onNavigateUp = navigation::back,
        )
    }
    entry<LibraryRoute>(
        metadata = ListDetailSceneStrategy.listPane(
            sceneKey = TopLevelDestination.LIBRARY,
            detailPlaceholder = { DetailPlaceholder() },
        ),
    ) {
        MovieGridRoute(
            source = MovieGridSource.Favorites,
            onMovieClick = navigation::openMovieFromList,
        )
    }
    entry<MovieDetailRoute>(
        metadata = { key ->
            key.listTab?.let { ListDetailSceneStrategy.detailPane(sceneKey = it) }.orEmpty()
        },
    ) { key ->
        DetailRoute(
            movie = key.movie,
            onNavigateUp = navigation::back,
            // Beside its list there is nothing to go "up" to.
            showNavigateUp = !(twoPane && key.listTab != null),
        )
    }
}

@Composable
private fun DetailPlaceholder() {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            MessageState(
                icon = CineScopeIcons.Movie,
                title = stringResource(R.string.detail_placeholder),
            )
        }
    }
}
