/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.feature.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.popularmovies2.core.data.FavoritesRepository
import com.example.android.popularmovies2.core.data.MovieRepository
import com.example.android.popularmovies2.core.model.Movie
import com.example.android.popularmovies2.core.model.Review
import com.example.android.popularmovies2.core.model.Trailer
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * The [Movie] arrives from the Navigation 3 back-stack key through Hilt assisted injection
 * (see `DetailRoute`), so the ViewModel never reads navigation or Intent state itself.
 */
@HiltViewModel(assistedFactory = DetailViewModel.Factory::class)
class DetailViewModel @AssistedInject constructor(
    @Assisted private val movie: Movie,
    private val movieRepository: MovieRepository,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(movie: Movie): DetailViewModel
    }

    private val reviews = MutableStateFlow<List<Review>>(emptyList())
    private val trailers = MutableStateFlow<List<Trailer>>(emptyList())

    val uiState: StateFlow<DetailUiState> = combine(
        reviews,
        trailers,
        favoritesRepository.isFavorite(movie.movieId),
    ) { reviews, trailers, isFavorite ->
        DetailUiState(
            movie = movie,
            reviews = reviews,
            trailers = trailers,
            isFavorite = isFavorite,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT_MS),
        initialValue = DetailUiState(movie = movie),
    )

    init {
        viewModelScope.launch {
            runCatching { movieRepository.reviews(movie.movieId) }
                .onSuccess { reviews.value = it }
                .onFailure { Timber.w(it, "Fetching reviews failed") }
        }
        viewModelScope.launch {
            runCatching { movieRepository.trailers(movie.movieId) }
                .onSuccess { trailers.value = it }
                .onFailure { Timber.w(it, "Fetching trailers failed") }
        }
    }

    fun toggleFavorite() {
        val wasFavorite = uiState.value.isFavorite
        viewModelScope.launch {
            if (wasFavorite) {
                favoritesRepository.remove(movie)
            } else {
                favoritesRepository.add(movie)
            }
        }
    }

    private companion object {
        const val STATE_FLOW_STOP_TIMEOUT_MS = 5_000L
    }
}

/** Everything the detail screen renders, as one immutable value. */
data class DetailUiState(
    val movie: Movie,
    val reviews: List<Review> = emptyList(),
    val trailers: List<Trailer> = emptyList(),
    val isFavorite: Boolean = false,
)
