package io.github.tarekbohdima.cinescope.core.network

import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import io.github.tarekbohdima.cinescope.core.network.model.ExternalIdsDto
import io.github.tarekbohdima.cinescope.core.network.model.GenreDto
import io.github.tarekbohdima.cinescope.core.network.model.GenresList
import io.github.tarekbohdima.cinescope.core.network.model.MovieDetailsDto
import io.github.tarekbohdima.cinescope.core.network.model.MovieDto
import io.github.tarekbohdima.cinescope.core.network.model.MoviesList
import io.github.tarekbohdima.cinescope.core.network.model.ProviderDto
import io.github.tarekbohdima.cinescope.core.network.model.RegionProvidersDto
import io.github.tarekbohdima.cinescope.core.network.model.ReviewDto
import io.github.tarekbohdima.cinescope.core.network.model.ReviewsList
import io.github.tarekbohdima.cinescope.core.network.model.TrailerDto
import io.github.tarekbohdima.cinescope.core.network.model.TrailerList
import io.github.tarekbohdima.cinescope.core.network.model.WatchProvidersDto
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import retrofit2.http.GET

class RetrofitMovieNetworkDataSourceTest {
    private val api = mock<MovieApi>()
    private val dataSource = RetrofitMovieNetworkDataSource(api)

    @Test
    fun moviePage_requestsTheCategoryPathAndMapsToDomain() = runTest {
        whenever(api.getMovies("movie/popular", 2))
            .thenReturn(MoviesList(listOf(sampleDto(1)), page = 2, totalPages = 9))
        whenever(api.getMovies("movie/top_rated", 1)).thenReturn(MoviesList(listOf(sampleDto(3))))

        val popular = dataSource.moviePage(MovieCategory.POPULAR, page = 2)
        assertEquals(listOf(1), popular.movies.map { it.movieId })
        assertEquals("title-1", popular.movies[0].originalTitle)
        assertEquals(false, popular.movies[0].isFavorite)
        assertEquals(listOf(28, 12), popular.movies[0].genreIds)
        assertEquals(2, popular.page)
        assertEquals(9, popular.totalPages)
        assertEquals(
            listOf(3),
            dataSource.moviePage(MovieCategory.TOP_RATED, 1).movies.map { it.movieId },
        )
    }

    @Test
    fun everyCategory_hasATmdbPath() {
        assertEquals(
            listOf(
                "trending/movie/week",
                "movie/now_playing",
                "movie/popular",
                "movie/top_rated",
                "movie/upcoming",
            ),
            MovieCategory.entries.map { it.path },
        )
    }

    @Test
    fun moviePage_fillsMissingFieldsWithDefaults() = runTest {
        whenever(api.getMovies("movie/popular", 1)).thenReturn(MoviesList(listOf(MovieDto(5))))
        val movie = dataSource.moviePage(MovieCategory.POPULAR, 1).movies.single()
        assertEquals("", movie.originalTitle)
        assertEquals(0.0, movie.voteAverage, 0.0)
        assertEquals(emptyList<Int>(), movie.genreIds)
    }

    @Test
    fun moviePage_dropsDuplicateIdsKeepingFirst() = runTest {
        val dtos = listOf(sampleDto(1), sampleDto(2), sampleDto(1).copy(originalTitle = "dup"))
        whenever(api.getMovies("movie/popular", 1)).thenReturn(MoviesList(dtos))
        val movies = dataSource.moviePage(MovieCategory.POPULAR, 1).movies
        assertEquals(listOf(1, 2), movies.map { it.movieId })
        assertEquals("title-1", movies[0].originalTitle)
    }

    @Test
    fun searchPage_mapsThePage() = runTest {
        whenever(api.searchMovies("dune", 1))
            .thenReturn(MoviesList(listOf(sampleDto(4)), totalPages = 3))
        val page = dataSource.searchPage("dune", 1)
        assertEquals(listOf(4), page.movies.map { it.movieId })
        assertEquals(3, page.totalPages)
    }

    @Test
    fun searchAndDiscover_neverAskForAdultTitles() {
        val paths = MovieApi::class.java.declaredMethods
            .filter { it.name == "searchMovies" || it.name == "discoverMovies" }
            .map { it.getAnnotation(GET::class.java).value }
        assertEquals(2, paths.size)
        paths.forEach { assertTrue(it, it.endsWith("?include_adult=false")) }
    }

    @Test
    fun pages_dropAdultTitles() = runTest {
        whenever(api.searchMovies("dune", 1))
            .thenReturn(MoviesList(listOf(sampleDto(4), sampleDto(5).copy(adult = true))))
        assertEquals(listOf(4), dataSource.searchPage("dune", 1).movies.map { it.movieId })
    }

    @Test
    fun genrePage_discoversByPopularity() = runTest {
        whenever(api.discoverMovies(28, 2, "popularity.desc"))
            .thenReturn(MoviesList(listOf(sampleDto(6)), page = 2))
        assertEquals(listOf(6), dataSource.genrePage(28, 2).movies.map { it.movieId })
    }

    @Test
    fun genres_mapToDomain() = runTest {
        whenever(api.getGenres()).thenReturn(GenresList(listOf(GenreDto(28, "Action"))))
        assertEquals(listOf(Genre(28, "Action")), dataSource.genres())
    }

    @Test
    fun details_asksForEveryAppendedPartAndMapsTheRegion() = runTest {
        whenever(api.getDetails(42, DETAILS_APPENDS)).thenReturn(
            MovieDetailsDto(
                tmdbId = 42,
                videos = TrailerList(listOf(TrailerDto(trailerId = "t1", key = "k1"))),
                reviews = ReviewsList(listOf(ReviewDto(author = "alice", commentId = "r1"))),
                watchProviders = WatchProvidersDto(
                    mapOf(
                        "US" to RegionProvidersDto(flatrate = listOf(ProviderDto(8, "Netflix"))),
                        "DE" to RegionProvidersDto(flatrate = listOf(ProviderDto(30, "WOW"))),
                    ),
                ),
            ),
        )
        val details = dataSource.details(42, region = "DE")
        assertEquals(listOf(Trailer(trailerId = "t1", key = "k1")), details.trailers)
        assertEquals(listOf(Review(commentId = "r1", author = "alice")), details.reviews)
        assertEquals(listOf("WOW"), details.watchProviders?.stream?.map { it.name })
    }

    @Test
    fun details_appendsWatchProvidersButNotExternalIds() {
        // imdb_id is a top-level field of movie/{id}; external_ids would only repeat it.
        assertEquals(
            listOf("credits", "videos", "reviews", "recommendations", "similar", "watch/providers"),
            DETAILS_APPENDS.split(","),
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
        genreIds = listOf(28, 12),
    )
}
