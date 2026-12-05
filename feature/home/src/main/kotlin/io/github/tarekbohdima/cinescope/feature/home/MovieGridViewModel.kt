package io.github.tarekbohdima.cinescope.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tarekbohdima.cinescope.core.data.MovieRepository
import io.github.tarekbohdima.cinescope.core.data.NetworkMonitor
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * One TMDb list, paged ("See all"). The [MovieCategory] comes from the navigation key through
 * Hilt assisted injection (Factory pattern), like `DetailViewModel`.
 */
@HiltViewModel(assistedFactory = MovieGridViewModel.Factory::class)
class MovieGridViewModel @AssistedInject constructor(
    @Assisted private val category: MovieCategory,
    movieRepository: MovieRepository,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(category: MovieCategory): MovieGridViewModel
    }

    val movies: Flow<PagingData<Movie>> =
        movieRepository.pagedMovies(category).cachedIn(viewModelScope)

    val uiState: StateFlow<MovieGridUiState> = networkMonitor.isOnline
        .map { MovieGridUiState(category, isOnline = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT_MS),
            initialValue = MovieGridUiState(category),
        )

    private companion object {
        const val STATE_FLOW_STOP_TIMEOUT_MS = 5_000L
    }
}
