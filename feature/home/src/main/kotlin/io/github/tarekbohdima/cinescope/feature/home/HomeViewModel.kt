package io.github.tarekbohdima.cinescope.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tarekbohdima.cinescope.core.data.MovieRepository
import io.github.tarekbohdima.cinescope.core.data.NetworkMonitor
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import javax.inject.Inject
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Loads every TMDb list for the home feed. Adding a [MovieCategory] adds a row here with no new
 * code: the catalog is keyed by category.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val movieRepository: MovieRepository,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    /** The last successful result per list; null until it first loads. */
    private val catalog: Map<MovieCategory, MutableStateFlow<List<Movie>?>> =
        MovieCategory.entries.associateWith { MutableStateFlow(null) }

    /** Lists whose last fetch failed, so loading can end in an error instead of spinning. */
    private val failed = MutableStateFlow(emptySet<MovieCategory>())

    private val isRefreshing = MutableStateFlow(false)

    // null = not known yet (before the first NetworkMonitor emission), so the offline message
    // doesn't flash at startup.
    private val isOnline: StateFlow<Boolean?> = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)

    private val lists = combine(catalog.values) { results ->
        catalog.keys.zip(results.toList()).toMap()
    }

    val uiState: StateFlow<HomeUiState> =
        combine(lists, failed, isOnline, isRefreshing) { lists, failed, online, refreshing ->
            val anyPending = lists.any { (category, movies) ->
                movies == null && category !in failed
            }
            // Show the feed once every list has settled: rows arriving one by one would shift
            // the feed under the user (and the lazy list keeps its scroll anchor on the first
            // row that arrived, leaving the carousel scrolled off the top).
            val sections = if (anyPending) {
                emptyList()
            } else {
                lists.mapNotNull { (category, movies) ->
                    movies?.takeIf { it.isNotEmpty() }?.let { HomeSection(category, it) }
                }
            }
            val nothingToShow = sections.isEmpty()
            HomeUiState(
                featured = if (anyPending) {
                    emptyList()
                } else {
                    lists[FEATURED_CATEGORY].orEmpty().take(
                        FEATURED_COUNT,
                    )
                },
                sections = sections,
                isLoading = nothingToShow && anyPending && online != false,
                showOfflineError = nothingToShow && online == false,
                showLoadError = nothingToShow && !anyPending && online == true,
                isRefreshing = refreshing,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT_MS),
            initialValue = HomeUiState(isLoading = true),
        )

    init {
        // Load every list on the first validated connection, and again whenever it comes back.
        viewModelScope.launch {
            isOnline.filter { it == true }.collect { launch { fetchAll() } }
        }
    }

    /** Pull-to-refresh and the error state's "Try again". */
    fun refresh() {
        if (isOnline.value != true) return
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                fetchAll()
            } finally {
                isRefreshing.value = false
            }
        }
    }

    private suspend fun fetchAll() = coroutineScope {
        MovieCategory.entries.forEach { category -> launch { fetch(category) } }
    }

    private suspend fun fetch(category: MovieCategory) {
        runCatching { movieRepository.movies(category) }
            .onSuccess {
                catalog.getValue(category).value = it
                failed.value -= category
            }
            .onFailure {
                Timber.w(it, "Fetching %s movies failed", category)
                failed.value += category
            }
    }

    private companion object {
        const val STATE_FLOW_STOP_TIMEOUT_MS = 5_000L
        const val FEATURED_COUNT = 10
        val FEATURED_CATEGORY = MovieCategory.TRENDING
    }
}
