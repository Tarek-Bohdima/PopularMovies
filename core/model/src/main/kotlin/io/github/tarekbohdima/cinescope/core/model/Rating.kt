package io.github.tarekbohdima.cinescope.core.model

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
