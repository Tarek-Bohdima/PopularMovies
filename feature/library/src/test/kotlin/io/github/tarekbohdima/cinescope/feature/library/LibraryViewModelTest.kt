package io.github.tarekbohdima.cinescope.feature.library

import androidx.lifecycle.SavedStateHandle
import androidx.paging.testing.asSnapshot
import io.github.tarekbohdima.cinescope.core.data.FavoritesRepository
import io.github.tarekbohdima.cinescope.core.data.WatchlistRepository
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.WatchStatus
import io.github.tarekbohdima.cinescope.core.testing.MainDispatcherRule
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val favoritesRepository = mock<FavoritesRepository>()
    private val watchlistRepository = mock<WatchlistRepository>()
    private val favorites = MutableStateFlow(listOf(sampleMovie(1)))
    private val wantToWatch = MutableStateFlow<List<Movie>>(emptyList())
    private val watched = MutableStateFlow(listOf(sampleMovie(3)))

    @Before
    fun setUp() {
        whenever(favoritesRepository.favorites()).thenReturn(favorites)
        whenever(watchlistRepository.movies(WatchStatus.WANT_TO_WATCH)).thenReturn(wantToWatch)
        whenever(watchlistRepository.movies(WatchStatus.WATCHED)).thenReturn(watched)
    }

    private fun newViewModel(saved: Map<String, Any> = emptyMap()) =
        LibraryViewModel(SavedStateHandle(saved), favoritesRepository, watchlistRepository)

    private fun TestScope.collect(vm: LibraryViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    private suspend fun LibraryViewModel.ids() = movies.asSnapshot().map { it.movieId }

    @Test
    fun startsOnTheFavorites() = runTest {
        val vm = newViewModel()
        assertEquals(LibraryUiState(LibraryShelf.FAVORITES, LibrarySort.RECENT), vm.uiState.value)
        assertEquals(listOf(1), vm.ids())
    }

    @Test
    fun aShelf_followsItsRepository() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel()
        collect(vm)
        vm.selectShelf(LibraryShelf.WANT_TO_WATCH)
        assertEquals(LibraryShelf.WANT_TO_WATCH, vm.uiState.value.shelf)
        assertEquals(emptyList<Int>(), vm.ids())

        wantToWatch.value = listOf(sampleMovie(2))
        assertEquals(listOf(2), vm.ids())

        vm.selectShelf(LibraryShelf.WATCHED)
        assertEquals(listOf(3), vm.ids())
    }

    @Test
    fun shelfAndSort_surviveProcessDeath() {
        val vm = newViewModel(mapOf("shelf" to LibraryShelf.WATCHED, "sort" to LibrarySort.TITLE))
        assertEquals(LibraryUiState(LibraryShelf.WATCHED, LibrarySort.TITLE), vm.uiState.value)
    }

    @Test
    fun sort_ordersTheShelf() = runTest(UnconfinedTestDispatcher()) {
        // Stored newest first.
        favorites.value = listOf(
            sampleMovie(1).copy(originalTitle = "beta", voteAverage = 6.0),
            sampleMovie(2).copy(originalTitle = "Alpha", voteAverage = 8.0),
            sampleMovie(3).copy(originalTitle = "gamma", voteAverage = 7.0),
        )
        val vm = newViewModel()
        collect(vm)
        assertEquals(listOf(1, 2, 3), vm.ids())

        vm.selectSort(LibrarySort.TITLE)
        assertEquals(listOf(2, 1, 3), vm.ids())

        vm.selectSort(LibrarySort.RATING)
        assertEquals(listOf(2, 3, 1), vm.ids())
    }

    @Test
    fun clearShelf_emptiesTheFavorites() = runTest {
        newViewModel().clearShelf()
        runCurrent()
        verify(favoritesRepository).clear()
        verify(watchlistRepository, never()).clear(WatchStatus.WATCHED)
    }

    @Test
    fun clearShelf_emptiesTheWatchlistShelfOnShow() = runTest {
        val vm = newViewModel(mapOf("shelf" to LibraryShelf.WATCHED))
        vm.clearShelf()
        runCurrent()
        verify(watchlistRepository).clear(WatchStatus.WATCHED)
        verify(favoritesRepository, never()).clear()
    }
}
