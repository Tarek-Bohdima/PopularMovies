/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.popularmovies2.Constants
import com.example.android.popularmovies2.data.MovieRepository
import com.example.android.popularmovies2.data.model.Movie
import com.example.android.popularmovies2.data.model.Review
import com.example.android.popularmovies2.data.model.Trailer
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
    private val repository: MovieRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(movie: Movie): DetailViewModel
    }

    private val movieId: String = movie.movieId.toString()

    private val reviews = MutableStateFlow<List<Review>>(emptyList())
    private val trailers = MutableStateFlow<List<Trailer>>(emptyList())

    val uiState: StateFlow<DetailUiState> = combine(
        reviews,
        trailers,
        repository.favoriteMovieById(movieId),
    ) { reviews, trailers, favorite ->
        DetailUiState(
            movie = movie,
            reviews = reviews,
            trailers = trailers,
            // Match on TMDb id only: the Room-mapped Movie has isFavorite = true while the
            // network-mapped one has false, so data-class equality would never match.
            isFavorite = favorite?.movieId == movie.movieId,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT_MS),
        initialValue = DetailUiState(movie = movie),
    )

    init {
        viewModelScope.launch {
            runCatching { repository.fetchReviews(movieId) }
                .onSuccess { reviews.value = it }
                .onFailure {
                    Timber.tag(Constants.TAG).w(it, "DetailViewModel: reviews fetch failed")
                }
        }
        viewModelScope.launch {
            runCatching { repository.fetchTrailers(movieId) }
                .onSuccess { trailers.value = it }
                .onFailure {
                    Timber.tag(Constants.TAG).w(it, "DetailViewModel: trailers fetch failed")
                }
        }
    }

    fun toggleFavorite() {
        val wasFavorite = uiState.value.isFavorite
        Timber.tag(Constants.TAG).d("DetailViewModel: toggleFavorite(), wasFavorite = $wasFavorite")
        viewModelScope.launch {
            if (wasFavorite) {
                repository.deleteFavoriteMovie(movie)
            } else {
                repository.insertFavoriteMovie(movie)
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
