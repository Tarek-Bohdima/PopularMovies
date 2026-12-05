package io.github.tarekbohdima.cinescope.feature.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tarekbohdima.cinescope.core.data.FavoritesRepository
import io.github.tarekbohdima.cinescope.core.data.MovieRepository
import io.github.tarekbohdima.cinescope.core.data.RatingsRepository
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import io.github.tarekbohdima.cinescope.core.model.withTmdbRating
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
    private val ratingsRepository: RatingsRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(movie: Movie): DetailViewModel
    }

    private val reviews = MutableStateFlow<List<Review>>(emptyList())
    private val trailers = MutableStateFlow<List<Trailer>>(emptyList())

    // TMDb's score is already in memory: show it at once, and let the repository result (which
    // may wait on OMDb) replace it.
    private val ratings = MutableStateFlow(MovieRatings().withTmdbRating(movie))

    val uiState: StateFlow<DetailUiState> = combine(
        reviews,
        trailers,
        ratings,
        favoritesRepository.isFavorite(movie.movieId),
    ) { reviews, trailers, ratings, isFavorite ->
        DetailUiState(
            movie = movie,
            reviews = reviews,
            trailers = trailers,
            ratings = ratings,
            isFavorite = isFavorite,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT_MS),
        initialValue = DetailUiState(movie = movie, ratings = ratings.value),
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
        viewModelScope.launch {
            // The repository already degrades to cached or TMDb-only ratings on network errors.
            ratings.value = ratingsRepository.ratings(movie)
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
    val ratings: MovieRatings = MovieRatings(),
    val isFavorite: Boolean = false,
)
