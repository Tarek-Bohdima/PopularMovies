/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.feature.movies

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.popularmovies2.core.data.FavoritesRepository
import com.example.android.popularmovies2.core.data.MovieRepository
import com.example.android.popularmovies2.core.data.NetworkMonitor
import com.example.android.popularmovies2.core.model.Movie
import com.example.android.popularmovies2.core.model.MovieCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

@HiltViewModel
class MovieListViewModel @Inject constructor(
    private val movieRepository: MovieRepository,
    private val favoritesRepository: FavoritesRepository,
    networkMonitor: NetworkMonitor,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // Survives configuration change and process death (replaces onSaveInstanceState).
    private val sortOrder: StateFlow<SortOrder> =
        savedStateHandle.getStateFlow(KEY_SORT_ORDER, SortOrder.POPULAR)

    /** The last successful result for every remote list. */
    private val catalog: Map<MovieCategory, MutableStateFlow<List<Movie>>> =
        MovieCategory.entries.associateWith { MutableStateFlow(emptyList()) }

    private val isRefreshing = MutableStateFlow(false)

    // null = not known yet (before the first NetworkMonitor emission), so the offline
    // placeholder doesn't flash at startup.
    private val isOnline: StateFlow<Boolean?> = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val movies: Flow<List<Movie>> = sortOrder.flatMapLatest { order ->
        order.category?.let(catalog::getValue) ?: favoritesRepository.favorites()
    }

    val uiState: StateFlow<MovieListUiState> =
        combine(sortOrder, movies, isOnline, isRefreshing) { order, movies, online, refreshing ->
            MovieListUiState(
                sortOrder = order,
                movies = movies,
                // Favorites are local (Room), so they stay available offline.
                showOfflineError = online == false && order.category != null,
                isRefreshing = refreshing,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT_MS),
            initialValue = MovieListUiState(sortOrder = sortOrder.value),
        )

    init {
        // Load every list on the first validated connection, and again whenever it comes back.
        viewModelScope.launch {
            isOnline.filter { it == true }.collect {
                MovieCategory.entries.forEach { category -> launch { fetch(category) } }
            }
        }
    }

    fun selectSortOrder(order: SortOrder) {
        savedStateHandle[KEY_SORT_ORDER] = order
        val category = order.category ?: return
        if (isOnline.value == true) viewModelScope.launch { fetch(category) }
    }

    /** Pull-to-refresh / overflow "Refresh". Favorites are a live Room query: nothing to do. */
    fun refresh() {
        val category = sortOrder.value.category ?: return
        if (isOnline.value != true) return
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                fetch(category)
            } finally {
                isRefreshing.value = false
            }
        }
    }

    fun deleteAllFavoriteMovies() {
        viewModelScope.launch { favoritesRepository.clear() }
    }

    private suspend fun fetch(category: MovieCategory) {
        runCatching { movieRepository.movies(category) }
            .onSuccess { catalog.getValue(category).value = it }
            .onFailure { Timber.w(it, "Fetching %s movies failed", category) }
    }

    private companion object {
        const val STATE_FLOW_STOP_TIMEOUT_MS = 5_000L
        const val KEY_SORT_ORDER = "sortOrder"
    }
}
