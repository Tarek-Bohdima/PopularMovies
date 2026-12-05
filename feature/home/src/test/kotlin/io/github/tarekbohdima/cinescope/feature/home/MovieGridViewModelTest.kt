package io.github.tarekbohdima.cinescope.feature.home

import io.github.tarekbohdima.cinescope.core.data.FavoritesRepository
import io.github.tarekbohdima.cinescope.core.data.MovieRepository
import io.github.tarekbohdima.cinescope.core.data.NetworkMonitor
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory.TOP_RATED
import io.github.tarekbohdima.cinescope.core.testing.MainDispatcherRule
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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
import org.mockito.kotlin.any
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class MovieGridViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val movieRepository = mock<MovieRepository>()
    private val favoritesRepository = mock<FavoritesRepository>()
    private val networkMonitor = mock<NetworkMonitor>()
    private val online = MutableStateFlow(false)
    private val favorites = MutableStateFlow<List<Movie>>(emptyList())
    private val topRated = listOf(sampleMovie(1), sampleMovie(2))
    private val category = MovieGridSource.Category(TOP_RATED)

    @Before
    fun setUp() = runTest {
        whenever(networkMonitor.isOnline).thenReturn(online)
        whenever(favoritesRepository.favorites()).thenReturn(favorites)
        whenever(movieRepository.movies(TOP_RATED)).thenReturn(topRated)
    }

    private fun newViewModel(source: MovieGridSource) =
        MovieGridViewModel(source, movieRepository, favoritesRepository, networkMonitor)

    private fun TestScope.collect(vm: MovieGridViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    @Test
    fun category_loadsItsListWhenOnline() = runTest(UnconfinedTestDispatcher()) {
        online.value = true
        val vm = newViewModel(category)
        collect(vm)
        assertEquals(topRated, vm.uiState.value.movies)
        assertEquals(category, vm.uiState.value.source)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun category_offline_showsOfflineError() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel(category)
        collect(vm)
        assertTrue(vm.uiState.value.showOfflineError)
        verify(movieRepository, never()).movies(any())
    }

    @Test
    fun category_failure_showsLoadErrorAndRefreshRecovers() = runTest(UnconfinedTestDispatcher()) {
        var failing = true
        whenever(movieRepository.movies(TOP_RATED)).doSuspendableAnswer {
            if (failing) throw IOException("boom") else topRated
        }
        online.value = true
        val vm = newViewModel(category)
        collect(vm)
        assertTrue(vm.uiState.value.showLoadError)
        assertFalse(vm.uiState.value.isLoading)

        failing = false
        vm.refresh()
        assertFalse(vm.uiState.value.showLoadError)
        assertEquals(topRated, vm.uiState.value.movies)
    }

    @Test
    fun favorites_followTheRepositoryAndWorkOffline() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel(MovieGridSource.Favorites)
        collect(vm)
        assertTrue(vm.uiState.value.showEmpty)
        assertFalse(vm.uiState.value.showOfflineError)

        favorites.value = listOf(sampleMovie(7))
        assertEquals(listOf(7), vm.uiState.value.movies.map { it.movieId })
        assertFalse(vm.uiState.value.showEmpty)
    }

    @Test
    fun favorites_refreshDoesNotFetch() = runTest {
        online.value = true
        val vm = newViewModel(MovieGridSource.Favorites)
        runCurrent()
        vm.refresh()
        runCurrent()
        verify(movieRepository, never()).movies(any())
    }

    @Test
    fun removeAllFavorites_clearsTheRepository() = runTest {
        val vm = newViewModel(MovieGridSource.Favorites)
        vm.removeAllFavorites()
        runCurrent()
        verify(favoritesRepository).clear()
    }
}
