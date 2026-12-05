package io.github.tarekbohdima.cinescope.ui.navigation

import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import org.junit.Assert.assertEquals
import org.junit.Test

class AppNavigationStateTest {
    private val state = AppNavigationState.initial()

    @Test
    fun startsOnHome() {
        assertEquals(TopLevelDestination.HOME, state.current)
        assertEquals(listOf(HomeRoute), state.backStack)
    }

    @Test
    fun otherTabsStackOnTopOfHome() {
        state.navigate(CategoryRoute(MovieCategory.POPULAR))
        state.select(TopLevelDestination.LIBRARY)
        assertEquals(
            listOf(HomeRoute, CategoryRoute(MovieCategory.POPULAR), LibraryRoute),
            state.backStack,
        )
    }

    @Test
    fun movieFromAGrid_isStampedWithItsTab() {
        state.navigate(CategoryRoute(MovieCategory.POPULAR))
        state.openMovieFromList(sampleMovie(1))
        state.select(TopLevelDestination.LIBRARY)
        state.openMovieFromList(sampleMovie(2))

        val details = state.backStack.filterIsInstance<MovieDetailRoute>()
        assertEquals(
            listOf(TopLevelDestination.HOME, TopLevelDestination.LIBRARY),
            details.map {
                it.listTab
            },
        )
    }

    @Test
    fun switchingTabs_leavesTheOtherTabsMovieUnderneath() {
        // The scene strategy pairs panes by sceneKey (the tab), so Library's grid gets the
        // placeholder rather than the movie still open on Home.
        state.navigate(CategoryRoute(MovieCategory.POPULAR))
        state.openMovieFromList(sampleMovie(1))
        state.select(TopLevelDestination.LIBRARY)

        assertEquals(LibraryRoute, state.backStack.last())
        val homeMovie = state.backStack.filterIsInstance<MovieDetailRoute>().single()
        assertEquals(TopLevelDestination.HOME, homeMovie.listTab)
    }

    @Test
    fun pickingAnotherMovieFromTheGrid_replacesTheOpenOne() {
        state.select(TopLevelDestination.LIBRARY)
        state.openMovieFromList(sampleMovie(1))
        state.openMovieFromList(sampleMovie(2))
        assertEquals(
            listOf(2),
            state.backStack.filterIsInstance<MovieDetailRoute>().map { it.movie.movieId },
        )
    }

    @Test
    fun relatedMovie_stacksInTheSamePaneAndBackReturnsToTheFirst() {
        state.select(TopLevelDestination.SEARCH)
        state.openMovieFromList(sampleMovie(1))
        state.openRelatedMovie(sampleMovie(2))
        assertEquals(
            listOf(
                MovieDetailRoute(sampleMovie(1), TopLevelDestination.SEARCH),
                MovieDetailRoute(sampleMovie(2), TopLevelDestination.SEARCH),
            ),
            state.backStack.filterIsInstance<MovieDetailRoute>().withoutInstances(),
        )
        state.back()
        assertEquals(
            MovieDetailRoute(sampleMovie(1), TopLevelDestination.SEARCH),
            state.backStack.withoutInstances().last(),
        )
    }

    @Test
    fun relatedMovieFromTheFeed_isFullScreenToo() {
        state.openMovie(sampleMovie(1))
        state.openRelatedMovie(sampleMovie(2))
        assertEquals(
            MovieDetailRoute(sampleMovie(2), listTab = null),
            state.backStack.withoutInstances().last(),
        )
    }

    @Test
    fun pickingFromTheGrid_replacesTheWholeTrailOfRelatedMovies() {
        state.select(TopLevelDestination.LIBRARY)
        state.openMovieFromList(sampleMovie(1))
        state.openRelatedMovie(sampleMovie(2))
        state.openRelatedMovie(sampleMovie(3))
        state.openMovieFromList(sampleMovie(4))
        assertEquals(
            listOf(
                HomeRoute,
                LibraryRoute,
                MovieDetailRoute(sampleMovie(4), TopLevelDestination.LIBRARY),
            ),
            state.backStack.withoutInstances(),
        )
    }

    @Test
    fun movieFromTheFeed_isFullScreen() {
        state.openMovie(sampleMovie(1))
        assertEquals(
            MovieDetailRoute(sampleMovie(1), listTab = null),
            state.backStack.withoutInstances().last(),
        )
    }

    @Test
    fun back_popsTheTabThenReturnsHome() {
        state.select(TopLevelDestination.LIBRARY)
        state.openMovieFromList(sampleMovie(1))
        state.back()
        assertEquals(LibraryRoute, state.backStack.last())
        state.back()
        assertEquals(TopLevelDestination.HOME, state.current)
        assertEquals(listOf(HomeRoute), state.backStack)
    }

    @Test
    fun reselectingATab_popsItToItsRoot() {
        state.navigate(CategoryRoute(MovieCategory.TOP_RATED))
        state.openMovie(sampleMovie(1))
        state.select(TopLevelDestination.HOME)
        assertEquals(listOf(HomeRoute), state.backStack)
    }

    @Test
    fun saveAndRestore_keepTabsAndStacks() {
        state.navigate(CategoryRoute(MovieCategory.POPULAR))
        state.select(TopLevelDestination.LIBRARY)
        state.openMovieFromList(sampleMovie(3))
        val restored = AppNavigationState.restore(state.save())
        assertEquals(state.current, restored.current)
        assertEquals(state.backStack, restored.backStack)
    }

    @Test
    fun eachOpening_getsItsOwnInstanceEvenAfterRestore() {
        state.openMovie(sampleMovie(1))
        state.openRelatedMovie(sampleMovie(2))
        state.openRelatedMovie(sampleMovie(1))
        val restored = AppNavigationState.restore(state.save())
        restored.openRelatedMovie(sampleMovie(2))

        val details = restored.backStack.filterIsInstance<MovieDetailRoute>()
        assertEquals(listOf(1, 2, 1, 2), details.map { it.movie.movieId })
        assertEquals(details.size, details.distinct().size)
    }

    /** The stack with instance ids zeroed, to compare against hand-built routes. */
    private fun List<Route>.withoutInstances(): List<Route> =
        map { (it as? MovieDetailRoute)?.copy(instance = 0) ?: it }

    @Test
    fun restore_readsStateSavedBeforeTheSettingsTab() {
        // Builds before #64 saved the current tab, then Home, Search and Library by position.
        val saved = listOf(
            TopLevelDestination.LIBRARY.name,
            arrayListOf<Route>(HomeRoute, CategoryRoute(MovieCategory.POPULAR)),
            arrayListOf<Route>(SearchRoute),
            arrayListOf<Route>(
                LibraryRoute,
                MovieDetailRoute(sampleMovie(4), TopLevelDestination.LIBRARY, 7),
            ),
        )

        val restored = AppNavigationState.restore(saved)

        assertEquals(TopLevelDestination.LIBRARY, restored.current)
        assertEquals(
            listOf(HomeRoute, CategoryRoute(MovieCategory.POPULAR)),
            restored.stack(TopLevelDestination.HOME),
        )
        assertEquals(2, restored.stack(TopLevelDestination.LIBRARY).size)
        assertEquals(listOf(SettingsRoute), restored.stack(TopLevelDestination.SETTINGS).toList())
    }

    @Test
    fun restore_startsTabsItCantReadAtTheirRoot() {
        val saved = listOf(
            "SOME_REMOVED_TAB",
            TopLevelDestination.SEARCH.name,
            "not a stack",
            TopLevelDestination.LIBRARY.name,
            arrayListOf<Route>(HomeRoute),
            "SOME_REMOVED_TAB",
            arrayListOf<Route>(HomeRoute),
        )

        val restored = AppNavigationState.restore(saved)

        assertEquals(TopLevelDestination.HOME, restored.current)
        TopLevelDestination.entries.forEach { tab ->
            assertEquals(listOf(tab.root), restored.stack(tab).toList())
        }
    }

    @Test
    fun saveAndRestore_keepEveryTabsStackByName() {
        state.select(TopLevelDestination.SETTINGS)
        state.select(TopLevelDestination.SEARCH)
        state.openMovieFromList(sampleMovie(3))

        val restored = AppNavigationState.restore(state.save())

        TopLevelDestination.entries.forEach { tab ->
            assertEquals(state.stack(tab).toList(), restored.stack(tab).toList())
        }
        assertEquals(TopLevelDestination.SEARCH, restored.current)
    }
}
