package com.example.android.popularmovies2.feature.movies

import androidx.lifecycle.SavedStateHandle
import com.example.android.popularmovies2.core.data.FavoritesRepository
import com.example.android.popularmovies2.core.data.MovieRepository
import com.example.android.popularmovies2.core.data.NetworkMonitor
import com.example.android.popularmovies2.core.model.Movie
import com.example.android.popularmovies2.core.model.MovieCategory.POPULAR
import com.example.android.popularmovies2.core.model.MovieCategory.TOP_RATED
import com.example.android.popularmovies2.core.testing.MainDispatcherRule
import com.example.android.popularmovies2.core.testing.sampleMovie
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class MovieListViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val movieRepository = mock<MovieRepository>()
    private val favoritesRepository = mock<FavoritesRepository>()
    private val networkMonitor = mock<NetworkMonitor>()
    private val online = MutableStateFlow(false)
    private val favorites = MutableSharedFlow<List<Movie>>(replay = 1)
    private val popularMovies = listOf(sampleMovie(1), sampleMovie(2))
    private val topRatedMovies = listOf(sampleMovie(3))

    @Before
    fun setUp() = runTest {
        whenever(networkMonitor.isOnline).thenReturn(online)
        whenever(favoritesRepository.favorites()).thenReturn(favorites)
        whenever(movieRepository.movies(POPULAR)).thenReturn(popularMovies)
        whenever(movieRepository.movies(TOP_RATED)).thenReturn(topRatedMovies)
    }

    private fun newViewModel(handle: SavedStateHandle = SavedStateHandle()) =
        MovieListViewModel(movieRepository, favoritesRepository, networkMonitor, handle)

    /** Keeps uiState subscribed (it is WhileSubscribed) for the rest of the test. */
    private fun TestScope.collect(vm: MovieListViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    @Test
    fun goingOnline_fetchesPopularAndTopRated() = runTest {
        newViewModel()
        runCurrent()
        verify(movieRepository, never()).movies(POPULAR)

        online.value = true
        runCurrent()
        verify(movieRepository).movies(POPULAR)
        verify(movieRepository).movies(TOP_RATED)
    }

    @Test
    fun regainingConnectivity_refetches() = runTest {
        online.value = true
        newViewModel()
        runCurrent()
        online.value = false
        runCurrent()
        online.value = true
        runCurrent()
        verify(movieRepository, times(2)).movies(POPULAR)
    }

    @Test
    fun uiState_showsPopularByDefault() = runTest(UnconfinedTestDispatcher()) {
        online.value = true
        val vm = newViewModel()
        collect(vm)
        assertEquals(SortOrder.POPULAR, vm.uiState.value.sortOrder)
        assertEquals(popularMovies, vm.uiState.value.movies)
        assertFalse(vm.uiState.value.showOfflineError)
    }

    @Test
    fun selectSortOrder_switchesMoviesAndPersistsInSavedState() =
        runTest(UnconfinedTestDispatcher()) {
            online.value = true
            val handle = SavedStateHandle()
            val vm = newViewModel(handle)
            collect(vm)

            vm.selectSortOrder(SortOrder.TOP_RATED)
            assertEquals(topRatedMovies, vm.uiState.value.movies)
            assertEquals(SortOrder.TOP_RATED, handle.get<SortOrder>("sortOrder"))

            favorites.emit(listOf(sampleMovie(9)))
            vm.selectSortOrder(SortOrder.FAVORITES)
            assertEquals(listOf(9), vm.uiState.value.movies.map { it.movieId })
        }

    @Test
    fun sortOrder_isRestoredFromSavedState() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel(SavedStateHandle(mapOf("sortOrder" to SortOrder.FAVORITES)))
        collect(vm)
        assertEquals(SortOrder.FAVORITES, vm.uiState.value.sortOrder)
    }

    @Test
    fun offline_showsErrorExceptForFavorites() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel()
        collect(vm)
        assertTrue(vm.uiState.value.showOfflineError)

        vm.selectSortOrder(SortOrder.FAVORITES)
        assertFalse(vm.uiState.value.showOfflineError)
    }

    @Test
    fun fetchFailure_keepsEmptyList() = runTest(UnconfinedTestDispatcher()) {
        whenever(movieRepository.movies(POPULAR)).thenThrow(RuntimeException("boom"))
        online.value = true
        val vm = newViewModel()
        collect(vm)
        assertEquals(emptyList<Movie>(), vm.uiState.value.movies)
    }

    @Test
    fun refresh_refetchesCurrentSortOrderAndClearsIndicator() =
        runTest(UnconfinedTestDispatcher()) {
            online.value = true
            val vm = newViewModel()
            collect(vm)
            vm.refresh()
            verify(movieRepository, times(2)).movies(POPULAR)
            assertFalse(vm.uiState.value.isRefreshing)
        }

    @Test
    fun refresh_isNoOpForFavoritesAndWhenOffline() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel(SavedStateHandle(mapOf("sortOrder" to SortOrder.FAVORITES)))
        collect(vm)
        vm.refresh()
        vm.selectSortOrder(SortOrder.POPULAR)
        vm.refresh()
        verify(movieRepository, never()).movies(POPULAR)
    }

    @Test
    fun deleteAllFavoriteMovies_propagatesToRepository() = runTest {
        whenever(favoritesRepository.favorites()).thenReturn(flowOf(emptyList()))
        val vm = newViewModel()
        vm.deleteAllFavoriteMovies()
        runCurrent()
        verify(favoritesRepository).clear()
    }
}
