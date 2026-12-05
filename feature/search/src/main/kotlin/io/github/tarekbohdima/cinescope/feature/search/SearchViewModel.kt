package io.github.tarekbohdima.cinescope.feature.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tarekbohdima.cinescope.core.data.MovieRepository
import io.github.tarekbohdima.cinescope.core.data.NetworkMonitor
import io.github.tarekbohdima.cinescope.core.data.completePagingData
import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.Movie
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Title search and genre browsing. The query and genre live in [SavedStateHandle], so they
 * survive process death; the results follow them, the query once typing pauses for
 * [DEBOUNCE_MS].
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val movieRepository: MovieRepository,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val query: StateFlow<String> = savedStateHandle.getStateFlow(QUERY_KEY, "")
    private val genreId: StateFlow<Int?> = savedStateHandle.getStateFlow(GENRE_KEY, null)
    private val genres = MutableStateFlow<List<Genre>>(emptyList())

    // null = not known yet, so the offline message doesn't flash at startup.
    private val isOnline: StateFlow<Boolean?> = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)

    /** Clearing the query takes effect at once; typing, once it pauses. */
    private val criteria: StateFlow<SearchCriteria> = combine(
        query.debounce { if (it.isBlank()) 0L else DEBOUNCE_MS }.map(String::trim),
        genreId,
        ::SearchCriteria,
    ).distinctUntilChanged().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        // A restored search shows its results at once.
        initialValue = SearchCriteria(query.value.trim(), genreId.value),
    )

    val results: Flow<PagingData<Movie>> = criteria.flatMapLatest { (query, genreId) ->
        when {
            query.isNotEmpty() -> movieRepository.search(query, genreId)
            genreId != null -> movieRepository.moviesInGenre(genreId)
            else -> flowOf(completePagingData())
        }
    }.cachedIn(viewModelScope)

    val uiState: StateFlow<SearchUiState> =
        combine(query, genreId, genres, criteria, isOnline) {
                query,
                genreId,
                genres,
                criteria,
                online,
            ->
            SearchUiState(
                query = query,
                genres = genres,
                selectedGenreId = genreId,
                showResults = !criteria.isEmpty,
                isOnline = online,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT_MS),
            initialValue = SearchUiState(
                query = query.value,
                selectedGenreId = genreId.value,
                showResults = !criteria.value.isEmpty,
            ),
        )

    init {
        // Load the genres on the first validated connection, or when it comes back after failing.
        viewModelScope.launch {
            isOnline.filter { it == true }.collect {
                if (genres.value.isEmpty()) loadGenres()
            }
        }
    }

    fun onQueryChange(query: String) {
        savedStateHandle[QUERY_KEY] = query
    }

    /** Selects a genre, or clears it when it is already selected. */
    fun onGenreClick(id: Int) {
        savedStateHandle[GENRE_KEY] = if (genreId.value == id) null else id
    }

    private suspend fun loadGenres() {
        runCatching { movieRepository.genres() }
            .onSuccess { genres.value = it }
            .onFailure { Timber.w(it, "Loading genres failed") }
    }

    internal companion object {
        const val DEBOUNCE_MS = 300L
        private const val STATE_FLOW_STOP_TIMEOUT_MS = 5_000L
        private const val QUERY_KEY = "query"
        private const val GENRE_KEY = "genre"
    }
}
