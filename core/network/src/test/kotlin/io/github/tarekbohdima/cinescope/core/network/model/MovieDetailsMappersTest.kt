package io.github.tarekbohdima.cinescope.core.network.model

import io.github.tarekbohdima.cinescope.core.model.CastMember
import io.github.tarekbohdima.cinescope.core.model.CrewMember
import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.WatchProvider
import io.github.tarekbohdima.cinescope.core.network.di.NetworkModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MovieDetailsMappersTest {

    /** Trimmed from a real `movie/27205?append_to_response=…` answer. */
    private val json = """
        {
          "id": 27205, "imdb_id": "tt1375666", "runtime": 148, "budget": 160000000,
          "revenue": 839030630, "tagline": "Your mind is the scene of the crime.",
          "genres": [{"id": 28, "name": "Action"}, {"id": 878, "name": "Science Fiction"}],
          "softcore": false,
          "credits": {
            "cast": [
              {"id": 6193, "name": "Leonardo DiCaprio", "character": "Dom Cobb",
               "profile_path": "/leo.jpg", "order": 0},
              {"id": 24045, "name": "Joseph Gordon-Levitt", "character": "Arthur",
               "profile_path": null, "order": 1}
            ],
            "crew": [
              {"id": 525, "name": "Christopher Nolan", "job": "Producer",
               "department": "Production"},
              {"id": 525, "name": "Christopher Nolan", "job": "Director",
               "department": "Directing"},
              {"id": 525, "name": "Christopher Nolan", "job": "Writer", "department": "Writing"},
              {"id": 947, "name": "Hans Zimmer", "job": "Original Music Composer",
               "department": "Sound"}
            ]
          },
          "videos": {"results": [{"id": "v1", "key": "YoHD9XEInc0", "site": "YouTube",
                                  "type": "Trailer", "name": "Official Trailer"}]},
          "reviews": {"page": 1, "results": [{"id": "r1", "author": "Ann", "content": "Great",
                                              "url": "https://example.com/r1"}]},
          "recommendations": {"page": 1, "total_pages": 16, "results": [
            {"id": 9620, "original_title": "Paycheck", "genre_ids": [28]},
            {"id": 9620, "original_title": "Paycheck"},
            {"id": 27205, "original_title": "Inception"}
          ]},
          "similar": {"page": 1, "results": [{"id": 155, "original_title": "The Dark Knight"}]},
          "watch/providers": {"results": {
            "US": {
              "link": "https://www.themoviedb.org/movie/27205-inception/watch?locale=US",
              "flatrate": [{"provider_id": 1899, "provider_name": "HBO Max",
                            "logo_path": "/max.jpg", "display_priority": 5}],
              "ads": [{"provider_id": 457, "provider_name": "VIX ", "display_priority": 81}],
              "rent": [
                {"provider_id": 3, "provider_name": "Google Play Movies", "display_priority": 26},
                {"provider_id": 10, "provider_name": "Amazon Video", "display_priority": 12}
              ],
              "buy": [{"provider_id": 10, "provider_name": "Amazon Video",
                       "display_priority": 12}]
            }
          }}
        }
    """.trimIndent()

    private val dto = NetworkModule.json().decodeFromString<MovieDetailsDto>(json)

    @Test
    fun decodesAndMapsTheWholeAnswer() {
        val details = dto.toDomain(region = "US")

        assertEquals(27205, details.movieId)
        assertEquals("Your mind is the scene of the crime.", details.tagline)
        assertEquals(148, details.runtimeMinutes)
        assertEquals(listOf(Genre(28, "Action"), Genre(878, "Science Fiction")), details.genres)
        assertEquals(160_000_000L, details.budget)
        assertEquals(839_030_630L, details.revenue)
        assertEquals("tt1375666", details.imdbId)
        assertEquals(
            listOf(
                CastMember(6193, "Leonardo DiCaprio", "Dom Cobb", "/leo.jpg"),
                CastMember(24045, "Joseph Gordon-Levitt", "Arthur", null),
            ),
            details.cast,
        )
        assertEquals("YoHD9XEInc0", details.trailers.single().key)
        assertEquals("https://example.com/r1", details.reviews.single().reviewUrl)
        assertEquals(listOf(155), details.similar.map { it.movieId })
    }

    @Test
    fun keyCrew_isTheDirectorThenWritersEachPersonOncePerRole() {
        // Nolan produced, directed and wrote: credited as director and as writer, not producer.
        assertEquals(
            listOf(
                CrewMember(525, "Christopher Nolan", "Director"),
                CrewMember(525, "Christopher Nolan", "Writer"),
            ),
            dto.toDomain("US").crew,
        )
    }

    @Test
    fun relatedMovies_dropRepeatsAndTheMovieItself() {
        assertEquals(listOf(9620), dto.toDomain("US").recommendations.map { it.movieId })
    }

    @Test
    fun watchProviders_areSortedByPriorityAndAdsCountAsFree() {
        val providers = dto.toDomain("US").watchProviders!!
        assertEquals(
            "https://www.themoviedb.org/movie/27205-inception/watch?locale=US",
            providers.link,
        )
        assertEquals(listOf(WatchProvider(1899, "HBO Max", "/max.jpg")), providers.stream)
        assertEquals(listOf(WatchProvider(457, "VIX")), providers.free)
        assertEquals(listOf("Amazon Video", "Google Play Movies"), providers.rent.map { it.name })
        assertEquals(listOf(10), providers.buy.map { it.id })
    }

    @Test
    fun watchProviders_areNullForARegionWithoutAny() {
        assertNull(dto.toDomain(region = "FR").watchProviders)
        val emptyRegion = dto.copy(
            watchProviders = WatchProvidersDto(mapOf("FR" to RegionProvidersDto(link = "x"))),
        )
        assertNull(emptyRegion.toDomain(region = "FR").watchProviders)
    }

    @Test
    fun unknownValuesBecomeNull() {
        val sparse = MovieDetailsDto(
            tmdbId = 1,
            tagline = "",
            runtime = 0,
            budget = 0,
            revenue = 0,
            imdbId = "",
        ).toDomain("US")
        assertNull(sparse.tagline)
        assertNull(sparse.runtimeMinutes)
        assertNull(sparse.budget)
        assertNull(sparse.revenue)
        assertNull(sparse.imdbId)
        assertEquals(emptyList<CastMember>(), sparse.cast)
    }

    @Test
    fun writers_areCappedAtThreePeople() {
        // W0 also has a story credit: still one writer.
        val writers =
            listOf(CrewDto(id = 0, name = "W0", job = "Story", department = "Writing")) +
                List(5) { CrewDto(id = it, name = "W$it", job = "Writer", department = "Writing") }
        val details = MovieDetailsDto(
            tmdbId = 1,
            credits = CreditsDto(crew = writers),
        ).toDomain("US")
        assertEquals(listOf(0, 1, 2), details.crew.map { it.id })
    }
}
