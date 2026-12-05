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
    fun movieFromTheFeed_isFullScreen() {
        state.openMovie(sampleMovie(1))
        assertEquals(MovieDetailRoute(sampleMovie(1), listTab = null), state.backStack.last())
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
}
