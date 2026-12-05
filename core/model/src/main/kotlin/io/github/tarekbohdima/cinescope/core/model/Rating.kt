package io.github.tarekbohdima.cinescope.core.model

import java.util.Locale
import kotlin.math.roundToInt

/** Where a [Rating] comes from. Declaration order is display order. */
enum class RatingSource {
    IMDB,
    ROTTEN_TOMATOES,
    METACRITIC,
    TMDB,
}

/**
 * One source's rating of a movie.
 *
 * @property value the score as the source shows it ("8.8/10", "93%", "74/100").
 * @property score the same score on a 0–100 scale, for colouring and comparing.
 */
data class Rating(val source: RatingSource, val value: String, val score: Int)

/**
 * A movie's ratings from every source that has one, in [RatingSource] order.
 *
 * @property rottenTomatoesUrl the movie's Rotten Tomatoes page, when known. OMDb stopped returning
 * Tomatometer scores in 2026 but still links the page, so the UI can send people there.
 */
data class MovieRatings(
    val ratings: List<Rating> = emptyList(),
    val rottenTomatoesUrl: String? = null,
)

private const val TMDB_SCALE = 10
private const val MAX_SCORE = 100

/** TMDb's own score for this movie as a [Rating], or null when it has no votes yet. */
fun Movie.tmdbRating(): Rating? = voteAverage.takeIf { it > 0.0 }?.let { average ->
    Rating(
        source = RatingSource.TMDB,
        value = String.format(Locale.ROOT, "%.1f/%d", average, TMDB_SCALE),
        score = (average * TMDB_SCALE).roundToInt().coerceIn(0, MAX_SCORE),
    )
}

/**
 * These ratings with [movie]'s TMDb score added (replacing any TMDb entry), kept in display
 * order. `MovieRatings().withTmdbRating(movie)` is what a screen can show before any lookup.
 */
fun MovieRatings.withTmdbRating(movie: Movie): MovieRatings {
    val tmdb = movie.tmdbRating() ?: return this
    return copy(ratings = ratings.filter { it.source != RatingSource.TMDB } + tmdb)
}
