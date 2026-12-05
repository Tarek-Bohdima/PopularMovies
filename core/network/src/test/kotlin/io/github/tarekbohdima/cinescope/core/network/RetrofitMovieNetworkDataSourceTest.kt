package io.github.tarekbohdima.cinescope.core.network

import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import io.github.tarekbohdima.cinescope.core.network.model.ExternalIdsDto
import io.github.tarekbohdima.cinescope.core.network.model.MovieDto
import io.github.tarekbohdima.cinescope.core.network.model.MoviesList
import io.github.tarekbohdima.cinescope.core.network.model.ReviewDto
import io.github.tarekbohdima.cinescope.core.network.model.ReviewsList
import io.github.tarekbohdima.cinescope.core.network.model.TrailerDto
import io.github.tarekbohdima.cinescope.core.network.model.TrailerList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class RetrofitMovieNetworkDataSourceTest {
    private val api = mock<MovieApi>()
    private val dataSource = RetrofitMovieNetworkDataSource(api)

    @Test
    fun movies_requestsTheCategoryPathAndMapsToDomain() = runTest {
        whenever(api.getMoviesByPath("popular")).thenReturn(MoviesList(listOf(sampleDto(1))))
        whenever(api.getMoviesByPath("top_rated")).thenReturn(MoviesList(listOf(sampleDto(3))))

        val popular = dataSource.movies(MovieCategory.POPULAR)
        assertEquals(listOf(1), popular.map { it.movieId })
        assertEquals("title-1", popular[0].originalTitle)
        assertEquals(false, popular[0].isFavorite)
        assertEquals(listOf(3), dataSource.movies(MovieCategory.TOP_RATED).map { it.movieId })
    }

    @Test
    fun movies_fillsMissingFieldsWithDefaults() = runTest {
        whenever(
            api.getMoviesByPath("popular"),
        ).thenReturn(MoviesList(listOf(MovieDto(tmdbId = 5))))
        val movie = dataSource.movies(MovieCategory.POPULAR).single()
        assertEquals("", movie.originalTitle)
        assertEquals(0.0, movie.voteAverage, 0.0)
    }

    @Test
    fun movies_dropsDuplicateIdsKeepingFirst() = runTest {
        val dtos = listOf(sampleDto(1), sampleDto(2), sampleDto(1).copy(originalTitle = "dup"))
        whenever(api.getMoviesByPath("popular")).thenReturn(MoviesList(dtos))
        val movies = dataSource.movies(MovieCategory.POPULAR)
        assertEquals(listOf(1, 2), movies.map { it.movieId })
        assertEquals("title-1", movies[0].originalTitle)
    }

    @Test
    fun reviews_mapsToDomain() = runTest {
        whenever(api.getReviews(42)).thenReturn(
            ReviewsList(listOf(ReviewDto(author = "alice", content = "c", commentId = "r1"))),
        )
        assertEquals(
            listOf(Review(commentId = "r1", author = "alice", content = "c")),
            dataSource.reviews(42),
        )
    }

    @Test
    fun trailers_mapsToDomain() = runTest {
        whenever(api.getTrailers(42)).thenReturn(
            TrailerList(listOf(TrailerDto(trailerId = "t1", key = "k1", name = "Trailer"))),
        )
        assertEquals(
            listOf(Trailer(trailerId = "t1", key = "k1", name = "Trailer")),
            dataSource.trailers(42),
        )
    }

    @Test
    fun imdbId_returnsTmdbsExternalId() = runTest {
        whenever(api.getExternalIds(42)).thenReturn(ExternalIdsDto(imdbId = "tt1375666"))
        assertEquals("tt1375666", dataSource.imdbId(42))
    }

    @Test
    fun imdbId_isNullWhenMissingOrBlank() = runTest {
        whenever(api.getExternalIds(1)).thenReturn(ExternalIdsDto(imdbId = null))
        whenever(api.getExternalIds(2)).thenReturn(ExternalIdsDto(imdbId = ""))
        assertEquals(null, dataSource.imdbId(1))
        assertEquals(null, dataSource.imdbId(2))
    }

    private fun sampleDto(id: Int) = MovieDto(
        tmdbId = id,
        originalTitle = "title-$id",
        posterPath = "/p$id.jpg",
        backdropPath = "/b$id.jpg",
        overview = "overview $id",
        voteAverage = 7.5,
        releaseDate = "2024-01-0$id",
    )
}
