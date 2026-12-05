package io.github.tarekbohdima.cinescope.core.database

import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.Rating
import io.github.tarekbohdima.cinescope.core.model.RatingSource
import javax.inject.Inject

/** [RatingsLocalDataSource] over Room; maps entities to domain types at this edge (Mapper). */
internal class RoomRatingsLocalDataSource @Inject constructor(private val dao: RatingsDao) :
    RatingsLocalDataSource {
    override suspend fun cached(movieId: Int): CachedRatings? {
        val lookup = dao.lookup(movieId) ?: return null
        val ratings = dao.ratings(movieId)
            .mapNotNull { it.toDomain() }
            .sortedBy { it.source.ordinal }
        return CachedRatings(
            imdbId = lookup.imdbId,
            ratings = MovieRatings(ratings, lookup.rottenTomatoesUrl),
            fetchedAtMillis = lookup.fetchedAtMillis,
        )
    }

    override suspend fun save(movieId: Int, cached: CachedRatings) = dao.replace(
        lookup = RatingsLookupEntity(
            tmdbId = movieId,
            imdbId = cached.imdbId,
            rottenTomatoesUrl = cached.ratings.rottenTomatoesUrl,
            fetchedAtMillis = cached.fetchedAtMillis,
        ),
        ratings = cached.ratings.ratings.map { it.toEntity(movieId) },
    )

    override suspend fun clear() = dao.clear()
}

/** Null for a source name this version doesn't know (e.g. written by a newer app version). */
internal fun RatingEntity.toDomain(): Rating? =
    RatingSource.entries.find { it.name == source }?.let { Rating(it, value, score) }

internal fun Rating.toEntity(movieId: Int): RatingEntity =
    RatingEntity(tmdbId = movieId, source = source.name, value = value, score = score)
