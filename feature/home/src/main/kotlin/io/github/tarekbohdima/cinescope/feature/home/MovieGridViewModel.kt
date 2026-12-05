package io.github.tarekbohdima.cinescope.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tarekbohdima.cinescope.core.data.FavoritesRepository
import io.github.tarekbohdima.cinescope.core.data.MovieRepository
import io.github.tarekbohdima.cinescope.core.data.NetworkMonitor
import io.github.tarekbohdima.cinescope.core.model.Movie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * One grid of movies: a TMDb list or the favorites. The [MovieGridSource] comes from the
 * navigation key through Hilt assisted injection (Factory pattern), like `DetailViewModel`.
 */
@HiltViewModel(assistedFactory = MovieGridViewModel.Factory::class)
class MovieGridViewModel @AssistedInject constructor(
    @Assisted private val source: MovieGridSource,
    private val movieRepository: MovieRepository,
    private val favoritesRepository: FavoritesRepository,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(source: MovieGridSource): MovieGridViewModel
    }

    /** A remote list's last successful result; null until it first loads. */
    private val remote = MutableStateFlow<List<Movie>?>(null)
    private val loadFailed = MutableStateFlow(false)
    private val isRefreshing = MutableStateFlow(false)

    // null = not known yet, so the offline message doesn't flash at startup.
    private val isOnline: StateFlow<Boolean?> = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)

    private val movies: Flow<List<Movie>?> = when (source) {
        is MovieGridSource.Category -> remote
        MovieGridSource.Favorites -> favoritesRepository.favorites()
    }

    val uiState: StateFlow<MovieGridUiState> =
        combine(movies, loadFailed, isOnline, isRefreshing) { movies, failed, online, refreshing ->
            val isRemote = source is MovieGridSource.Category
            val nothingLoaded = movies == null
            MovieGridUiState(
                source = source,
                movies = movies.orEmpty(),
                isLoading = nothingLoaded && !failed && online != false,
                showOfflineError = isRemote && nothingLoaded && online == false,
                showLoadError = isRemote && nothingLoaded && failed && online == true,
                showEmpty = !isRemote && movies.isNullOrEmpty(),
                isRefreshing = refreshing,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT_MS),
            initialValue = MovieGridUiState(source = source, isLoading = true),
        )

    init {
        if (source is MovieGridSource.Category) {
            // Load on the first validated connection, and again whenever it comes back.
            viewModelScope.launch {
                isOnline.filter { it == true }.collect { launch { fetch(source) } }
            }
        }
    }

    /** Pull-to-refresh and "Try again". Favorites are a live Room query: nothing to do. */
    fun refresh() {
        if (source !is MovieGridSource.Category || isOnline.value != true) return
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                fetch(source)
            } finally {
                isRefreshing.value = false
            }
        }
    }

    fun removeAllFavorites() {
        viewModelScope.launch { favoritesRepository.clear() }
    }

    private suspend fun fetch(source: MovieGridSource.Category) {
        runCatching { movieRepository.movies(source.category) }
            .onSuccess {
                remote.value = it
                loadFailed.value = false
            }
            .onFailure {
                Timber.w(it, "Fetching %s movies failed", source.category)
                loadFailed.value = true
            }
    }

    private companion object {
        const val STATE_FLOW_STOP_TIMEOUT_MS = 5_000L
    }
}
