/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.ui.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.popularmovies2.Constants
import com.example.android.popularmovies2.data.MovieRepository
import com.example.android.popularmovies2.data.model.Movie
import com.example.android.popularmovies2.data.network.NetworkMonitor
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
class MainViewModel @Inject constructor(
    private val repository: MovieRepository,
    networkMonitor: NetworkMonitor,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // Survives configuration change and process death (replaces onSaveInstanceState).
    private val sortOrder: StateFlow<SortOrder> =
        savedStateHandle.getStateFlow(KEY_SORT_ORDER, SortOrder.POPULAR)

    private val popular = MutableStateFlow<List<Movie>>(emptyList())
    private val topRated = MutableStateFlow<List<Movie>>(emptyList())
    private val isRefreshing = MutableStateFlow(false)

    // null = not known yet (before the first NetworkMonitor emission), so the offline
    // placeholder doesn't flash at startup.
    private val isOnline: StateFlow<Boolean?> = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val movies: Flow<List<Movie>> = sortOrder.flatMapLatest { order ->
        when (order) {
            SortOrder.POPULAR -> popular
            SortOrder.TOP_RATED -> topRated
            SortOrder.FAVORITES -> repository.favoriteMovies()
        }
    }

    val uiState: StateFlow<MainUiState> =
        combine(sortOrder, movies, isOnline, isRefreshing) { order, movies, online, refreshing ->
            MainUiState(
                sortOrder = order,
                movies = movies,
                // Favorites are local (Room), so they stay available offline.
                showOfflineError = online == false && order != SortOrder.FAVORITES,
                isRefreshing = refreshing,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT_MS),
            initialValue = MainUiState(sortOrder = sortOrder.value),
        )

    init {
        // Load on the first validated connection and reload whenever connectivity comes back.
        viewModelScope.launch {
            isOnline.filter { it == true }.collect {
                launch { fetch(SortOrder.POPULAR) }
                launch { fetch(SortOrder.TOP_RATED) }
            }
        }
    }

    fun selectSortOrder(order: SortOrder) {
        savedStateHandle[KEY_SORT_ORDER] = order
        if (isOnline.value == true && order != SortOrder.FAVORITES) {
            viewModelScope.launch { fetch(order) }
        }
    }

    /** Pull-to-refresh / overflow "Refresh". Favorites are a live Room query: nothing to do. */
    fun refresh() {
        val order = sortOrder.value
        if (order == SortOrder.FAVORITES || isOnline.value != true) return
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                fetch(order)
            } finally {
                isRefreshing.value = false
            }
        }
    }

    fun deleteAllFavoriteMovies() {
        Timber.tag(Constants.TAG).d("MainViewModel: deleteAllFavoriteMovies() called")
        viewModelScope.launch { repository.deleteAllFavoriteMovies() }
    }

    private suspend fun fetch(order: SortOrder) {
        when (order) {
            SortOrder.POPULAR -> runCatching { repository.fetchPopularMovies() }
                .onSuccess { popular.value = it }
                .onFailure {
                    Timber.tag(Constants.TAG).w(it, "MainViewModel: popular fetch failed")
                }

            SortOrder.TOP_RATED -> runCatching { repository.fetchTopRatedMovies() }
                .onSuccess { topRated.value = it }
                .onFailure {
                    Timber.tag(Constants.TAG).w(it, "MainViewModel: topRated fetch failed")
                }

            SortOrder.FAVORITES -> Unit
        }
    }

    private companion object {
        const val STATE_FLOW_STOP_TIMEOUT_MS = 5_000L
        const val KEY_SORT_ORDER = "sortOrder"
    }
}
