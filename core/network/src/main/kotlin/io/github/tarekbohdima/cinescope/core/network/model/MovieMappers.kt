package io.github.tarekbohdima.cinescope.core.network.model

import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import io.github.tarekbohdima.cinescope.core.network.MoviePage

// Wire → domain mappers. Only this module sees the DTOs; everything above it gets domain types.

internal fun MovieDto.toDomain(): Movie = Movie(
    movieId = tmdbId,
    originalTitle = originalTitle.orEmpty(),
    posterPath = posterPath.orEmpty(),
    backdropPath = backdropPath.orEmpty(),
    overview = overview.orEmpty(),
    voteAverage = voteAverage ?: 0.0,
    releaseDate = releaseDate.orEmpty(),
    isFavorite = false,
    genreIds = genreIds,
)

// TMDb can repeat an entry within a list. Movie ids must be unique downstream (the Compose grids
// key items by movieId and throw on a duplicate key), so drop repeats here, keeping the first.
// Repeats across pages are dropped by the paging layer in :core:data. Adult titles are dropped
// too: they're never requested, and Play doesn't allow pornographic content.
internal fun MoviesList.toDomain(): MoviePage = MoviePage(
    movies = results.filterNot(MovieDto::adult).map { it.toDomain() }.distinctBy(Movie::movieId),
    page = page,
    totalPages = totalPages,
)

internal fun GenreDto.toDomain(): Genre = Genre(id = id, name = name)

internal fun ReviewDto.toDomain(): Review = Review(
    commentId = commentId,
    author = author,
    content = content,
    reviewUrl = reviewUrl,
)

internal fun TrailerDto.toDomain(): Trailer = Trailer(
    trailerId = trailerId,
    key = key,
    site = site,
    type = type,
    name = name,
)
