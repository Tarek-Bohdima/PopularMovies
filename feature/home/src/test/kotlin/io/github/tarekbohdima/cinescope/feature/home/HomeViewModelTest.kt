package io.github.tarekbohdima.cinescope.feature.home

import io.github.tarekbohdima.cinescope.core.data.MovieRepository
import io.github.tarekbohdima.cinescope.core.data.NetworkMonitor
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.MovieCategory.TOP_RATED
import io.github.tarekbohdima.cinescope.core.model.MovieCategory.TRENDING
import io.github.tarekbohdima.cinescope.core.testing.MainDispatcherRule
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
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
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val movieRepository = mock<MovieRepository>()
    private val networkMonitor = mock<NetworkMonitor>()
    private val online = MutableStateFlow(false)
    private val popular = (1..12).map(::sampleMovie)
    private val topRated = listOf(sampleMovie(100))

    @Before
    fun setUp() = runTest {
        whenever(networkMonitor.isOnline).thenReturn(online)
        // Lists other tests don't care about load empty, so they show no row.
        MovieCategory.entries.forEach {
            whenever(movieRepository.movies(it)).thenReturn(emptyList())
        }
        whenever(movieRepository.movies(TRENDING)).thenReturn(popular)
        whenever(movieRepository.movies(TOP_RATED)).thenReturn(topRated)
    }

    private fun newViewModel() = HomeViewModel(movieRepository, networkMonitor)

    /** Keeps uiState subscribed (it is WhileSubscribed) for the rest of the test. */
    private fun TestScope.collect(vm: HomeViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    @Test
    fun goingOnline_fetchesEveryList() = runTest {
        newViewModel()
        runCurrent()
        verify(movieRepository, never()).movies(TRENDING)

        online.value = true
        runCurrent()
        verify(movieRepository).movies(TRENDING)
        verify(movieRepository).movies(TOP_RATED)
    }

    @Test
    fun loaded_showsOneSectionPerListAndTenFeatured() = runTest(UnconfinedTestDispatcher()) {
        online.value = true
        val vm = newViewModel()
        collect(vm)
        val state = vm.uiState.value
        assertEquals(listOf(TRENDING, TOP_RATED), state.sections.map { it.category })
        assertEquals(topRated, state.sections.last().movies)
        assertEquals(popular.take(10), state.featured)
        assertFalse(state.isLoading)
        assertFalse(state.showLoadError)
    }

    @Test
    fun whileAListIsPending_staysLoading() = runTest(UnconfinedTestDispatcher()) {
        val gate = CompletableDeferred<Unit>()
        whenever(movieRepository.movies(TOP_RATED)).doSuspendableAnswer {
            gate.await()
            topRated
        }
        online.value = true
        val vm = newViewModel()
        collect(vm)
        // Popular has loaded, but the feed waits for every list so rows don't shift in.
        assertTrue(vm.uiState.value.isLoading)
        assertTrue(vm.uiState.value.sections.isEmpty())

        gate.complete(Unit)
        assertEquals(2, vm.uiState.value.sections.size)
    }

    @Test
    fun oneListFailing_showsTheOthers() = runTest(UnconfinedTestDispatcher()) {
        whenever(movieRepository.movies(TOP_RATED)).doSuspendableAnswer {
            throw IOException("boom")
        }
        online.value = true
        val vm = newViewModel()
        collect(vm)
        assertEquals(listOf(TRENDING), vm.uiState.value.sections.map { it.category })
        assertFalse(vm.uiState.value.showLoadError)
    }

    @Test
    fun everyListFailing_showsLoadErrorAndRetryRecovers() = runTest(UnconfinedTestDispatcher()) {
        var failing = true
        whenever(movieRepository.movies(TRENDING)).doSuspendableAnswer {
            if (failing) throw IOException("boom") else popular
        }
        whenever(movieRepository.movies(TOP_RATED)).doSuspendableAnswer {
            if (failing) throw IOException("boom") else topRated
        }
        online.value = true
        val vm = newViewModel()
        collect(vm)
        assertTrue(vm.uiState.value.showLoadError)
        assertFalse(vm.uiState.value.isLoading)

        failing = false
        vm.refresh()
        assertFalse(vm.uiState.value.showLoadError)
        assertEquals(2, vm.uiState.value.sections.size)
        assertFalse(vm.uiState.value.isRefreshing)
    }

    @Test
    fun offlineWithNothingLoaded_showsOfflineError() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel()
        collect(vm)
        assertTrue(vm.uiState.value.showOfflineError)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun goingOfflineAfterLoading_keepsTheFeed() = runTest(UnconfinedTestDispatcher()) {
        online.value = true
        val vm = newViewModel()
        collect(vm)
        online.value = false
        assertFalse(vm.uiState.value.showOfflineError)
        assertEquals(2, vm.uiState.value.sections.size)
    }

    @Test
    fun refresh_offline_doesNothing() = runTest {
        val vm = newViewModel()
        runCurrent()
        vm.refresh()
        runCurrent()
        verify(movieRepository, never()).movies(TRENDING)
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
        verify(movieRepository, times(2)).movies(TRENDING)
    }
}
