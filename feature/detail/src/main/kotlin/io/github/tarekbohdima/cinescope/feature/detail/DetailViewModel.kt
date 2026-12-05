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
import io.github.tarekbohdima.cinescope.core.model.MovieDetails
import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import io.github.tarekbohdima.cinescope.core.model.withTmdbRating
import kotlinx.coroutines.async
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

    private val details = MutableStateFlow<MovieDetails?>(null)

    // TMDb's score is already in memory: show it at once, and let the repository result (which
    // may wait on OMDb) replace it.
    private val ratings = MutableStateFlow(MovieRatings().withTmdbRating(movie))

    val uiState: StateFlow<DetailUiState> = combine(
        details,
        ratings,
        favoritesRepository.isFavorite(movie.movieId),
    ) { details, ratings, isFavorite ->
        DetailUiState(movie = movie, details = details, ratings = ratings, isFavorite = isFavorite)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT_MS),
        initialValue = DetailUiState(movie = movie, ratings = ratings.value),
    )

    init {
        val loadedDetails = viewModelScope.async {
            runCatching { movieRepository.details(movie.movieId) }
                .onSuccess { details.value = it }
                .onFailure { Timber.w(it, "Fetching movie details failed") }
                .getOrNull()
        }
        viewModelScope.launch {
            // Runs alongside the details call: fresh cached ratings show at once. Only a refresh
            // without a cached IMDb id waits for the details, which carry it and save the ratings
            // lookup a request. The repository already degrades to cached or TMDb-only ratings on
            // network errors.
            ratings.value = ratingsRepository.ratings(movie) { loadedDetails.await()?.imdbId }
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
    /** Null until TMDb answers, and when it can't. */
    val details: MovieDetails? = null,
    val ratings: MovieRatings = MovieRatings(),
    val isFavorite: Boolean = false,
) {
    /**
     * The trailers the app can play: YouTube videos (TMDb also lists a few on Vimeo) whose key is a
     * well-formed YouTube video id.
     */
    val trailers: List<Trailer> get() = details?.trailers.orEmpty().filter { it.isYouTube }
    val reviews: List<Review> get() = details?.reviews.orEmpty()
}

private const val YOUTUBE = "YouTube"

/**
 * A YouTube video id. TMDb's videos are community-edited, and the player passes the key into
 * JavaScript unescaped, so anything else (a quote, above all) never reaches it.
 */
private val YouTubeVideoId = Regex("[A-Za-z0-9_-]{11}")

internal val Trailer.isYouTube: Boolean
    get() = key?.matches(YouTubeVideoId) == true &&
        (site == null || site.equals(YOUTUBE, ignoreCase = true))
