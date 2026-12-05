package io.github.tarekbohdima.cinescope.core.network

import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.Rating
import io.github.tarekbohdima.cinescope.core.model.RatingSource
import io.github.tarekbohdima.cinescope.core.network.model.OmdbMovieDto
import io.github.tarekbohdima.cinescope.core.network.model.OmdbRatingDto
import io.github.tarekbohdima.cinescope.core.network.model.scoreOutOf100
import java.io.IOException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class OmdbRatingsNetworkDataSourceTest {
    private val api = mock<OmdbApi>()
    private val dataSource = OmdbRatingsNetworkDataSource(api)

    @Test
    fun ratings_mapsKnownSourcesInDisplayOrderAndKeepsTheRottenTomatoesPage() = runTest {
        whenever(api.movie("tt1", tomatoes = true)).thenReturn(
            OmdbMovieDto(
                response = "True",
                ratings = listOf(
                    OmdbRatingDto("Metacritic", "74/100"),
                    OmdbRatingDto("Rotten Tomatoes", "87%"),
                    OmdbRatingDto("Internet Movie Database", "8.8/10"),
                    OmdbRatingDto("Some New Site", "4/5"),
                    OmdbRatingDto("Rotten Tomatoes", "N/A"),
                ),
                tomatoUrl = "https://www.rottentomatoes.com/m/inception/",
            ),
        )
        assertEquals(
            MovieRatings(
                ratings = listOf(
                    Rating(RatingSource.IMDB, "8.8/10", 88),
                    Rating(RatingSource.ROTTEN_TOMATOES, "87%", 87),
                    Rating(RatingSource.METACRITIC, "74/100", 74),
                ),
                rottenTomatoesUrl = "https://www.rottentomatoes.com/m/inception/",
            ),
            dataSource.ratings("tt1"),
        )
    }

    @Test
    fun ratings_dropsAPlaceholderRottenTomatoesUrl() = runTest {
        whenever(api.movie("tt1", tomatoes = true))
            .thenReturn(OmdbMovieDto(response = "True", tomatoUrl = "N/A"))
        assertNull(dataSource.ratings("tt1").rottenTomatoesUrl)
    }

    @Test
    fun ratings_isEmptyWhenOmdbDoesNotKnowTheMovie() = runTest {
        whenever(api.movie("tt0", tomatoes = true))
            .thenReturn(OmdbMovieDto(response = "False", error = "Movie not found!"))
        assertEquals(MovieRatings(), dataSource.ratings("tt0"))
    }

    @Test(expected = IOException::class)
    fun ratings_treatsTheAmbiguousErrorGettingDataAsAFailure() = runTest {
        whenever(api.movie("tt0", tomatoes = true))
            .thenReturn(OmdbMovieDto(response = "False", error = "Error getting data."))
        dataSource.ratings("tt0")
    }

    @Test(expected = IOException::class)
    fun ratings_throwsForOtherOmdbErrorsSoTheyAreNotCached() = runTest {
        whenever(api.movie("tt1", tomatoes = true))
            .thenReturn(OmdbMovieDto(response = "False", error = "Request limit reached!"))
        dataSource.ratings("tt1")
    }

    @Test
    fun dto_parsesALiveOmdbResponse() {
        // Trimmed real response (2026-12): OMDb no longer sends Rotten Tomatoes scores.
        val body = """
            {"Title":"Inception","Ratings":[{"Source":"Internet Movie Database","Value":"8.8/10"},
            {"Source":"Metacritic","Value":"74/100"}],"Metascore":"74","tomatoMeter":"N/A",
            "tomatoURL":"https://www.rottentomatoes.com/m/inception/","Response":"True"}
        """.trimIndent()
        val dto = Json { ignoreUnknownKeys = true }.decodeFromString<OmdbMovieDto>(body)
        assertEquals(2, dto.ratings.size)
        assertEquals("True", dto.response)
        assertEquals("https://www.rottentomatoes.com/m/inception/", dto.tomatoUrl)
    }

    @Test
    fun scoreOutOf100_handlesEveryOmdbFormat() {
        assertEquals(88, scoreOutOf100("8.8/10"))
        assertEquals(93, scoreOutOf100("93%"))
        assertEquals(74, scoreOutOf100("74/100"))
        assertEquals(100, scoreOutOf100("12/10"))
        assertNull(scoreOutOf100("N/A"))
        assertNull(scoreOutOf100("7/0"))
        assertNull(scoreOutOf100("1/2/3"))
    }
}
