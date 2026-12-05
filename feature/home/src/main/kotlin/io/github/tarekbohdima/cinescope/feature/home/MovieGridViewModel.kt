package io.github.tarekbohdima.cinescope.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tarekbohdima.cinescope.core.data.FavoritesRepository
import io.github.tarekbohdima.cinescope.core.data.MovieRepository
import io.github.tarekbohdima.cinescope.core.data.NetworkMonitor
import io.github.tarekbohdima.cinescope.core.data.completePagingData
import io.github.tarekbohdima.cinescope.core.model.Movie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * One grid of movies: a TMDb list, paged, or the favorites. The [MovieGridSource] comes from the
 * navigation key through Hilt assisted injection (Factory pattern), like `DetailViewModel`.
 */
@HiltViewModel(assistedFactory = MovieGridViewModel.Factory::class)
class MovieGridViewModel @AssistedInject constructor(
    @Assisted private val source: MovieGridSource,
    movieRepository: MovieRepository,
    private val favoritesRepository: FavoritesRepository,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(source: MovieGridSource): MovieGridViewModel
    }

    /**
     * The movies, page by page. Favorites are a live Room query of a few movies: each change is
     * one complete page, so both sources share the paged grid.
     */
    val movies: Flow<PagingData<Movie>> = when (source) {
        is MovieGridSource.Category -> movieRepository.pagedMovies(source.category)
        MovieGridSource.Favorites -> favoritesRepository.favorites().map { completePagingData(it) }
    }.cachedIn(viewModelScope)

    val uiState: StateFlow<MovieGridUiState> = networkMonitor.isOnline
        .map { MovieGridUiState(source, isOnline = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT_MS),
            initialValue = MovieGridUiState(source),
        )

    fun removeAllFavorites() {
        viewModelScope.launch { favoritesRepository.clear() }
    }

    private companion object {
        const val STATE_FLOW_STOP_TIMEOUT_MS = 5_000L
    }
}
