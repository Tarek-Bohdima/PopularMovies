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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.tarekbohdima.cinescope.R
import io.github.tarekbohdima.cinescope.core.designsystem.component.CineScopeIcons
import io.github.tarekbohdima.cinescope.core.designsystem.component.MessageState
import io.github.tarekbohdima.cinescope.feature.detail.DetailRoute
import io.github.tarekbohdima.cinescope.feature.home.HomeRoute as HomeScreenRoute
import io.github.tarekbohdima.cinescope.feature.home.MovieGridRoute
import io.github.tarekbohdima.cinescope.feature.library.LibraryRoute as LibraryScreenRoute
import io.github.tarekbohdima.cinescope.feature.search.SearchRoute as SearchScreenRoute
import io.github.tarekbohdima.cinescope.feature.settings.SettingsRoute as SettingsScreenRoute
import io.github.tarekbohdima.cinescope.ui.navigation.AppNavigationState
import io.github.tarekbohdima.cinescope.ui.navigation.CategoryRoute
import io.github.tarekbohdima.cinescope.ui.navigation.HomeRoute
import io.github.tarekbohdima.cinescope.ui.navigation.LibraryRoute
import io.github.tarekbohdima.cinescope.ui.navigation.MovieDetailRoute
import io.github.tarekbohdima.cinescope.ui.navigation.Route
import io.github.tarekbohdima.cinescope.ui.navigation.SearchRoute
import io.github.tarekbohdima.cinescope.ui.navigation.SettingsRoute
import io.github.tarekbohdima.cinescope.ui.navigation.TopLevelDestination
import io.github.tarekbohdima.cinescope.ui.navigation.rememberAppNavigationState

/** App root: the adaptive shell around the feature screens. Settings shows [appVersion]. */
@Composable
fun CineScopeApp(appVersion: String, modifier: Modifier = Modifier) {
    val navigation = rememberAppNavigationState()
    AppScaffold(navigation = navigation, modifier = modifier) { route, twoPane ->
        AppScreen(route, navigation, twoPane, appVersion)
    }
}

/**
 * An adaptive navigation suite (bottom bar on phones, rail on wider windows) around a
 * Navigation 3 NavDisplay. Grids are list panes and movies opened from them detail panes, so on
 * wide windows they sit side by side. [screen] draws one route; `twoPane` says whether the window
 * shows two panes. The ViewModelStore decorator scopes each entry's ViewModel to that entry,
 * cleared when the entry is popped from its tab.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun AppScaffold(
    navigation: AppNavigationState,
    modifier: Modifier = Modifier,
    screen: @Composable (route: Route, twoPane: Boolean) -> Unit,
) {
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
        // Read through state: decorated entries are remembered, so a plain capture would keep
        // the value from when each entry was created (a rotated phone kept its up arrow
        // beside the list).
        val currentTwoPane by rememberUpdatedState(twoPane)
        val entryProvider = { route: Route ->
            NavEntry(route, metadata = paneMetadata(route)) { screen(route, currentTwoPane) }
        }
        // Each tab's stack is decorated on its own, so a tab that isn't on screen keeps its
        // entries' saved state and ViewModels (a search, a scroll position) until they are
        // popped from that tab. NavDisplay then shows Home's entries with the current tab's.
        val entriesByTab = TopLevelDestination.entries.associateWith { tab ->
            key(tab) {
                rememberDecoratedNavEntries(
                    backStack = navigation.stack(tab),
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                    entryProvider = entryProvider,
                )
            }
        }
        NavDisplay(
            entries = navigation.visibleTabs.flatMap { entriesByTab.getValue(it) },
            onBack = navigation::back,
            sceneStrategies = listOf(listDetailStrategy),
        )
    }
}

/**
 * Which routes are list or detail panes. Panes are keyed by tab, so a scene never pairs one tab's
 * grid with another tab's movie: NavDisplay shows Home's stack under the current tab's.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
internal fun paneMetadata(route: Route): Map<String, Any> = when (route) {
    // "See all" lives on Home.
    is CategoryRoute -> listPane(TopLevelDestination.HOME)

    SearchRoute -> listPane(TopLevelDestination.SEARCH)

    LibraryRoute -> listPane(TopLevelDestination.LIBRARY)

    // A movie from the home feed (no listTab) is a full screen.
    is MovieDetailRoute ->
        route.listTab?.let { ListDetailSceneStrategy.detailPane(sceneKey = it) }.orEmpty()

    HomeRoute, SettingsRoute -> emptyMap()
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private fun listPane(tab: TopLevelDestination) =
    ListDetailSceneStrategy.listPane(sceneKey = tab, detailPlaceholder = { DetailPlaceholder() })

/** The feature screen for each route, wired to navigation. */
@Composable
private fun AppScreen(
    route: Route,
    navigation: AppNavigationState,
    twoPane: Boolean,
    appVersion: String,
) {
    when (route) {
        HomeRoute -> HomeScreenRoute(
            onMovieClick = navigation::openMovie,
            onSeeAll = { category -> navigation.navigate(CategoryRoute(category)) },
        )

        is CategoryRoute -> MovieGridRoute(
            category = route.category,
            onMovieClick = navigation::openMovieFromList,
            onNavigateUp = navigation::back,
        )

        SearchRoute -> SearchScreenRoute(onMovieClick = navigation::openMovieFromList)

        LibraryRoute -> LibraryScreenRoute(onMovieClick = navigation::openMovieFromList)

        SettingsRoute -> SettingsScreenRoute(appVersion = appVersion)

        is MovieDetailRoute -> DetailRoute(
            movie = route.movie,
            onNavigateUp = navigation::back,
            onMovieClick = navigation::openRelatedMovie,
            // Beside its list there is nothing to go "up" to.
            showNavigateUp = !(twoPane && route.listTab != null),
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
