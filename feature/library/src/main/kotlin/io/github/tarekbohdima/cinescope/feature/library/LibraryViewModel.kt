package io.github.tarekbohdima.cinescope.feature.library

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tarekbohdima.cinescope.core.data.FavoritesRepository
import io.github.tarekbohdima.cinescope.core.data.WatchlistRepository
import io.github.tarekbohdima.cinescope.core.data.completePagingData
import io.github.tarekbohdima.cinescope.core.model.Movie
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The Library tab: one shelf at a time (favorites, want to watch, watched), sorted. The shelf and
 * sort live in [SavedStateHandle], so they survive process death.
 */
@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val favoritesRepository: FavoritesRepository,
    private val watchlistRepository: WatchlistRepository,
) : ViewModel() {

    private val shelf = savedStateHandle.getStateFlow(SHELF_KEY, LibraryShelf.FAVORITES)
    private val sort = savedStateHandle.getStateFlow(SORT_KEY, LibrarySort.RECENT)

    val uiState: StateFlow<LibraryUiState> = combine(shelf, sort, ::LibraryUiState).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT_MS),
        initialValue = LibraryUiState(shelf.value, sort.value),
    )

    /**
     * The shelf's movies, a live Room query: each change is one complete page, so the Library
     * shares the paged grid (and its empty state) with the other tabs.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val movies: Flow<PagingData<Movie>> = uiState
        .flatMapLatest { state ->
            moviesOn(state.shelf).map { completePagingData(it.sortedFor(state.sort)) }
        }
        .cachedIn(viewModelScope)

    fun selectShelf(shelf: LibraryShelf) {
        savedStateHandle[SHELF_KEY] = shelf
    }

    fun selectSort(sort: LibrarySort) {
        savedStateHandle[SORT_KEY] = sort
    }

    /** Empties the shelf on show. */
    fun clearShelf() {
        val status = shelf.value.status
        viewModelScope.launch {
            if (status == null) favoritesRepository.clear() else watchlistRepository.clear(status)
        }
    }

    private fun moviesOn(shelf: LibraryShelf): Flow<List<Movie>> =
        shelf.status?.let(watchlistRepository::movies) ?: favoritesRepository.favorites()

    private companion object {
        const val SHELF_KEY = "shelf"
        const val SORT_KEY = "sort"
        const val STATE_FLOW_STOP_TIMEOUT_MS = 5_000L
    }
}
