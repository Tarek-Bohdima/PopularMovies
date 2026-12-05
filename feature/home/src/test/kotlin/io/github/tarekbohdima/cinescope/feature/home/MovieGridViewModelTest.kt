package io.github.tarekbohdima.cinescope.feature.home

import androidx.paging.testing.asSnapshot
import io.github.tarekbohdima.cinescope.core.data.MovieRepository
import io.github.tarekbohdima.cinescope.core.data.NetworkMonitor
import io.github.tarekbohdima.cinescope.core.data.completePagingData
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory.TOP_RATED
import io.github.tarekbohdima.cinescope.core.testing.MainDispatcherRule
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class MovieGridViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val movieRepository = mock<MovieRepository>()
    private val networkMonitor = mock<NetworkMonitor>()
    private val online = MutableStateFlow(false)
    private val topRated = listOf(sampleMovie(1), sampleMovie(2))

    @Before
    fun setUp() {
        whenever(networkMonitor.isOnline).thenReturn(online)
        whenever(movieRepository.pagedMovies(TOP_RATED))
            .thenReturn(flowOf(completePagingData(topRated)))
    }

    private fun newViewModel() = MovieGridViewModel(TOP_RATED, movieRepository, networkMonitor)

    private fun TestScope.collect(vm: MovieGridViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    @Test
    fun category_pagesThroughItsList() = runTest {
        assertEquals(topRated, newViewModel().movies.asSnapshot())
    }

    @Test
    fun uiState_followsTheConnection() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel()
        collect(vm)
        assertEquals(MovieGridUiState(TOP_RATED, isOnline = false), vm.uiState.value)

        online.value = true
        assertEquals(true, vm.uiState.value.isOnline)
    }

    @Test
    fun uiState_isUnknownOnlineUntilTheMonitorReports() {
        whenever(networkMonitor.isOnline).thenReturn(MutableStateFlow(true))
        assertEquals(null, newViewModel().uiState.value.isOnline)
    }
}
