package io.github.tarekbohdima.cinescope.core.network.model

import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.Rating
import io.github.tarekbohdima.cinescope.core.model.RatingSource
import kotlin.math.roundToInt

// OMDb wire → domain. Sources OMDb may add later are skipped until RatingSource knows them.

private const val PERCENT = 100

private val OMDB_SOURCES = mapOf(
    "Internet Movie Database" to RatingSource.IMDB,
    "Rotten Tomatoes" to RatingSource.ROTTEN_TOMATOES,
    "Metacritic" to RatingSource.METACRITIC,
)

internal fun OmdbMovieDto.toDomain(): MovieRatings = MovieRatings(
    ratings = ratings.mapNotNull(OmdbRatingDto::toDomain).sortedBy { it.source.ordinal },
    rottenTomatoesUrl = tomatoUrl?.takeIf { it.startsWith("https://") },
)

internal fun OmdbRatingDto.toDomain(): Rating? {
    val source = OMDB_SOURCES[source]
    val score = scoreOutOf100(value)
    return if (source != null && score != null) Rating(source, value, score) else null
}

/** "93%" → 93, "8.8/10" → 88, "74/100" → 74; null for anything else, such as "N/A". */
internal fun scoreOutOf100(value: String): Int? {
    val trimmed = value.trim()
    val score = if (trimmed.endsWith("%")) {
        trimmed.removeSuffix("%").toDoubleOrNull()
    } else {
        fraction(trimmed)
    }
    return score?.roundToInt()?.coerceIn(0, PERCENT)
}

/** "8.8/10" → 88.0; null unless it's exactly "number/positive number". */
private fun fraction(text: String): Double? {
    val parts = text.split("/").map(String::toDoubleOrNull)
    val number = parts.firstOrNull()
    val scale = parts.lastOrNull()?.takeIf { parts.size == 2 && it > 0 }
    return if (number != null && scale != null) number / scale * PERCENT else null
}
