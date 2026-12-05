package io.github.tarekbohdima.cinescope.feature.search

import androidx.lifecycle.SavedStateHandle
import androidx.paging.testing.asSnapshot
import io.github.tarekbohdima.cinescope.core.data.MovieRepository
import io.github.tarekbohdima.cinescope.core.data.NetworkMonitor
import io.github.tarekbohdima.cinescope.core.data.completePagingData
import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.testing.MainDispatcherRule
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import io.github.tarekbohdima.cinescope.feature.search.SearchViewModel.Companion.DEBOUNCE_MS
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val movieRepository = mock<MovieRepository>()
    private val networkMonitor = mock<NetworkMonitor>()
    private val online = MutableStateFlow(true)
    private val genres = listOf(Genre(28, "Action"), Genre(35, "Comedy"))

    @Before
    fun setUp() = runTest {
        whenever(networkMonitor.isOnline).thenReturn(online)
        whenever(movieRepository.genres()).thenReturn(genres)
        whenever(movieRepository.search(any(), anyOrNull()))
            .thenReturn(flowOf(completePagingData(listOf(sampleMovie(1)))))
        whenever(movieRepository.moviesInGenre(any()))
            .thenReturn(flowOf(completePagingData(listOf(sampleMovie(2)))))
    }

    private fun newViewModel(saved: Map<String, Any?> = emptyMap()) =
        SearchViewModel(SavedStateHandle(saved), movieRepository, networkMonitor)

    private fun TestScope.collect(vm: SearchViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    private fun TestScope.pastDebounce() = advanceTimeBy(DEBOUNCE_MS + 1)

    @Test
    fun startsIdle() = runTest {
        val vm = newViewModel()
        collect(vm)
        assertFalse(vm.uiState.value.showResults)
        assertEquals(emptyList<Int>(), vm.results.asSnapshot().map { it.movieId })
        verify(movieRepository, never()).search(any(), anyOrNull())
    }

    @Test
    fun typing_searchesOnceItPauses() = runTest {
        val vm = newViewModel()
        collect(vm)
        vm.onQueryChange("d")
        vm.onQueryChange("du")
        vm.onQueryChange(" dune ")
        assertEquals(" dune ", vm.uiState.value.query)
        assertFalse(vm.uiState.value.showResults)

        pastDebounce()
        assertTrue(vm.uiState.value.showResults)
        assertEquals(listOf(1), vm.results.asSnapshot().map { it.movieId })
        verify(movieRepository).search("dune", null)
        verify(movieRepository, times(1)).search(any(), anyOrNull())
    }

    @Test
    fun clearingTheQuery_isIdleAtOnce() = runTest {
        val vm = newViewModel()
        collect(vm)
        vm.onQueryChange("dune")
        pastDebounce()
        vm.onQueryChange("")
        runCurrent()
        assertFalse(vm.uiState.value.showResults)
    }

    @Test
    fun aGenreAlone_browsesIt() = runTest {
        val vm = newViewModel()
        collect(vm)
        vm.onGenreClick(28)
        assertEquals(28, vm.uiState.value.selectedGenreId)
        assertTrue(vm.uiState.value.showResults)
        assertEquals(listOf(2), vm.results.asSnapshot().map { it.movieId })
        verify(movieRepository).moviesInGenre(28)
    }

    @Test
    fun theSelectedGenre_againClearsIt() = runTest {
        val vm = newViewModel()
        collect(vm)
        vm.onGenreClick(28)
        vm.onGenreClick(28)
        assertNull(vm.uiState.value.selectedGenreId)
        assertFalse(vm.uiState.value.showResults)
    }

    @Test
    fun aQueryAndAGenre_searchWithinTheGenre() = runTest {
        val vm = newViewModel()
        collect(vm)
        vm.onGenreClick(35)
        vm.onQueryChange("dune")
        pastDebounce()
        vm.results.asSnapshot()
        verify(movieRepository).search("dune", 35)
    }

    @Test
    fun aRestoredSearch_showsResultsAtOnce() = runTest {
        val vm = newViewModel(mapOf("query" to "dune", "genre" to 28))
        assertEquals("dune", vm.uiState.value.query)
        assertEquals(28, vm.uiState.value.selectedGenreId)
        assertTrue(vm.uiState.value.showResults)
        vm.results.asSnapshot()
        verify(movieRepository).search("dune", 28)
    }

    @Test
    fun genres_loadWhenOnline() = runTest {
        online.value = false
        val vm = newViewModel()
        collect(vm)
        assertEquals(emptyList<Genre>(), vm.uiState.value.genres)
        verify(movieRepository, never()).genres()

        online.value = true
        runCurrent()
        assertEquals(genres, vm.uiState.value.genres)
    }

    @Test
    fun genres_failedLoadIsRetriedWhenTheConnectionReturns() = runTest {
        var failing = true
        whenever(movieRepository.genres()).doSuspendableAnswer {
            if (failing) throw IOException("boom") else genres
        }
        val vm = newViewModel()
        collect(vm)
        assertEquals(emptyList<Genre>(), vm.uiState.value.genres)

        failing = false
        online.value = false
        online.value = true
        runCurrent()
        assertEquals(genres, vm.uiState.value.genres)
    }

    @Test
    fun onlineState_isPassedOn() = runTest {
        online.value = false
        val vm = newViewModel()
        collect(vm)
        assertEquals(false, vm.uiState.value.isOnline)
    }
}
