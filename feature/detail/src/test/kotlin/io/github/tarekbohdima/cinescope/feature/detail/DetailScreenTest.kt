package io.github.tarekbohdima.cinescope.feature.detail

import android.app.Application
import androidx.compose.material3.Text
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.CastMember
import io.github.tarekbohdima.cinescope.core.model.CrewMember
import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieDetails
import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.Rating
import io.github.tarekbohdima.cinescope.core.model.RatingSource
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import io.github.tarekbohdima.cinescope.core.model.WatchProvider
import io.github.tarekbohdima.cinescope.core.model.WatchProviders
import io.github.tarekbohdima.cinescope.core.model.WatchStatus
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class DetailScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private val movie = sampleMovie(3)
    private val trailer = Trailer(trailerId = "t1", key = "YoHD9XEInc0", name = "Final Trailer")
    private var navigatedUp = 0
    private var toggled = 0
    private var trailerClicked: Trailer? = null
    private var openedUrl: String? = null
    private var movieClicked: Movie? = null

    private fun details(
        trailers: List<Trailer> = emptyList(),
        reviews: List<Review> = emptyList(),
    ) = MovieDetails(movieId = movie.movieId, trailers = trailers, reviews = reviews)

    private var closedPlayer = 0
    private val watchStatusSet = mutableListOf<WatchStatus?>()
    private var shared = 0
    private var openedInYouTube: Trailer? = null

    private fun setScreen(
        uiState: DetailUiState,
        showNavigateUp: Boolean = true,
        playingTrailer: Trailer? = null,
    ) {
        composeRule.setContent {
            CineScopeTheme {
                DetailScreen(
                    uiState = uiState,
                    onNavigateUp = { navigatedUp++ },
                    onToggleFavorite = { toggled++ },
                    onTrailerClick = { trailerClicked = it },
                    onOpenUrl = { openedUrl = it },
                    onMovieClick = { movieClicked = it },
                    showNavigateUp = showNavigateUp,
                    playingTrailer = playingTrailer,
                    onClosePlayer = { closedPlayer++ },
                    onOpenInYouTube = { openedInYouTube = it },
                    // A stand-in for YouTube's WebView player.
                    trailerPlayer = { trailer, modifier ->
                        Text("playing ${trailer.key}", modifier)
                    },
                    onSetWatchStatus = { watchStatusSet.add(it) },
                    onShare = { shared++ },
                )
            }
        }
    }

    /** The hero fills the first screen; the ratings are below it. */
    private fun scrollToRatings() {
        composeRule.onNodeWithTag(DetailTestTags.LIST).performScrollToNode(hasText("Ratings"))
    }

    @Test
    fun showsMovieDetails() {
        setScreen(DetailUiState(movie = movie))
        composeRule.onNodeWithText(movie.originalTitle).assertIsDisplayed()
        composeRule.onNodeWithText(movie.releaseDate).assertIsDisplayed()
        composeRule.onNodeWithTag(DetailTestTags.LIST).performScrollToNode(hasText(movie.overview))
        composeRule.onNodeWithText(movie.overview).assertIsDisplayed()
        composeRule.onNodeWithTag(DetailTestTags.PLAY_TRAILER).assertDoesNotExist()
        composeRule.onNodeWithText("Reviews").assertDoesNotExist()
        composeRule.onNodeWithText("Trailers").assertDoesNotExist()
        composeRule.onNodeWithText("Ratings").assertDoesNotExist()
    }

    @Test
    fun ratings_showOneCardPerSourceWithTheAttribution() {
        val ratings = MovieRatings(
            listOf(
                Rating(RatingSource.IMDB, "8.8/10", 88),
                Rating(RatingSource.METACRITIC, "74/100", 74),
                Rating(RatingSource.TMDB, "7.5/10", 75),
            ),
        )
        setScreen(DetailUiState(movie = movie, ratings = ratings))
        scrollToRatings()
        composeRule.onNodeWithTag(DetailTestTags.ratingCard(RatingSource.IMDB)).assertIsDisplayed()
        composeRule.onNodeWithText("8.8/10").assertIsDisplayed()
        composeRule.onNodeWithText("74/100").assertIsDisplayed()
        composeRule.onNodeWithTag(DetailTestTags.LIST)
            .performScrollToNode(hasText("External ratings from OMDb"))
        composeRule.onNodeWithText("External ratings from OMDb").assertIsDisplayed()
        composeRule.onNodeWithTag(DetailTestTags.ROTTEN_TOMATOES_LINK).assertDoesNotExist()
    }

    @Test
    fun ratings_tmdbOnlyHasNoOmdbAttribution() {
        val ratings = MovieRatings(listOf(Rating(RatingSource.TMDB, "7.5/10", 75)))
        setScreen(DetailUiState(movie = movie, ratings = ratings))
        scrollToRatings()
        composeRule.onNodeWithText("7.5/10").assertIsDisplayed()
        composeRule.onNodeWithText("External ratings from OMDb").assertDoesNotExist()
    }

    @Test
    fun rottenTomatoesLink_opensThePage() {
        val url = "https://www.rottentomatoes.com/m/inception/"
        setScreen(DetailUiState(movie = movie, ratings = MovieRatings(rottenTomatoesUrl = url)))
        scrollToRatings()
        composeRule.onNodeWithTag(DetailTestTags.ROTTEN_TOMATOES_LINK).performClick()
        assertEquals(url, openedUrl)
    }

    @Test
    fun rottenTomatoesScore_replacesTheLink() {
        val ratings = MovieRatings(
            listOf(Rating(RatingSource.ROTTEN_TOMATOES, "87%", 87)),
            rottenTomatoesUrl = "https://rt",
        )
        setScreen(DetailUiState(movie = movie, ratings = ratings))
        scrollToRatings()
        composeRule.onNodeWithText("87%").assertIsDisplayed()
        composeRule.onNodeWithTag(DetailTestTags.ROTTEN_TOMATOES_LINK).assertDoesNotExist()
    }

    @Test
    fun upButton_navigatesUp() {
        setScreen(DetailUiState(movie = movie))
        composeRule.onNodeWithContentDescription("Navigate up").performClick()
        assertEquals(1, navigatedUp)
    }

    @Test
    fun besideItsList_hasNoUpArrow() {
        setScreen(DetailUiState(movie = movie), showNavigateUp = false)
        composeRule.onNodeWithContentDescription("Navigate up").assertDoesNotExist()
    }

    @Test
    fun playTrailer_playsTheFirstPlayableTrailer() {
        val noKey = Trailer(trailerId = "t0", key = null, name = "Broken")
        setScreen(
            DetailUiState(movie = movie, details = details(trailers = listOf(noKey, trailer))),
        )
        composeRule.onNodeWithTag(DetailTestTags.PLAY_TRAILER).performClick()
        assertEquals(trailer, trailerClicked)
    }

    @Test
    fun trailersRow_listsOnlyPlayableTrailers() {
        val vimeo = Trailer(trailerId = "v", key = "123456789", site = "Vimeo", name = "On Vimeo")
        setScreen(DetailUiState(movie = movie, details = details(trailers = listOf(vimeo))))
        composeRule.onNodeWithText("Trailers").assertDoesNotExist()
        composeRule.onNodeWithText("On Vimeo").assertDoesNotExist()
        composeRule.onNodeWithTag(DetailTestTags.PLAY_TRAILER).assertDoesNotExist()
    }

    @Test
    fun watchlist_addsAMovieToWantToWatch() {
        setScreen(DetailUiState(movie = movie))
        composeRule.onNodeWithContentDescription("Add to watchlist").performClick()
        composeRule.onNodeWithText("Remove from watchlist").assertDoesNotExist()
        composeRule.onNodeWithText("Want to watch").performClick()
        assertEquals(listOf(WatchStatus.WANT_TO_WATCH), watchStatusSet)
    }

    @Test
    fun watchlist_movesAndRemovesAMovieOnIt() {
        setScreen(DetailUiState(movie = movie, watchStatus = WatchStatus.WANT_TO_WATCH))
        val button = composeRule.onNodeWithTag(DetailTestTags.WATCHLIST)
        button.assertContentDescriptionEquals("On your watchlist: want to watch")
        button.performClick()
        composeRule.onNodeWithText("Watched").performClick()
        button.performClick()
        composeRule.onNodeWithText("Remove from watchlist").performClick()
        assertEquals(listOf(WatchStatus.WATCHED, null), watchStatusSet)
    }

    @Test
    fun watchlist_choosingTheCurrentStatusChangesNothing() {
        setScreen(DetailUiState(movie = movie, watchStatus = WatchStatus.WATCHED))
        composeRule.onNodeWithTag(DetailTestTags.WATCHLIST).performClick()
        composeRule.onNodeWithText("Watched").performClick()
        assertEquals(emptyList<WatchStatus?>(), watchStatusSet)
    }

    @Test
    fun share_reportsTheClick() {
        setScreen(DetailUiState(movie = movie))
        composeRule.onNodeWithContentDescription("Share").performClick()
        assertEquals(1, shared)
    }

    @Test
    fun favoriteToggle_reflectsStateAndReportsClicks() {
        setScreen(DetailUiState(movie = movie, isFavorite = true))
        composeRule.onNodeWithTag(DetailTestTags.FAVORITE).assertIsOn().performClick()
        assertEquals(1, toggled)
    }

    @Test
    fun favoriteToggle_offWhenNotFavorite() {
        setScreen(DetailUiState(movie = movie, isFavorite = false))
        composeRule.onNodeWithTag(DetailTestTags.FAVORITE).assertIsOff()
    }

    @Test
    fun review_expandsOnTap() {
        val review = Review(author = "Critic", content = "word ".repeat(200), commentId = "r1")
        setScreen(DetailUiState(movie = movie, details = details(reviews = listOf(review))))
        composeRule.onNodeWithTag(DetailTestTags.LIST).performScrollToNode(hasText("Critic"))
        composeRule.onNodeWithText("Critic").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Show full review").performClick()
        composeRule.onNodeWithContentDescription("Show less").assertExists()
    }

    @Test
    fun trailerClick_reportsTrailer() {
        setScreen(DetailUiState(movie = movie, details = details(trailers = listOf(trailer))))
        composeRule.onNodeWithTag(DetailTestTags.LIST)
            .performScrollToNode(hasText(trailer.name!!))
        composeRule.onNodeWithText(trailer.name!!).performClick()
        assertEquals(trailer, trailerClicked)
    }

    @Test
    fun withoutDetails_showsNoDetailSections() {
        setScreen(DetailUiState(movie = movie))
        listOf(
            DetailTestTags.TAGLINE,
            DetailTestTags.GENRES,
            DetailTestTags.CREW,
            DetailTestTags.FACT,
            DetailTestTags.WHERE_TO_WATCH,
            DetailTestTags.CAST,
            DetailTestTags.RECOMMENDATIONS,
            DetailTestTags.SIMILAR,
        ).forEach { composeRule.onNodeWithTag(it).assertDoesNotExist() }
    }

    @Test
    fun about_showsRuntimeTaglineGenresCrewAndMoney() {
        val details = MovieDetails(
            movieId = movie.movieId,
            tagline = "Your mind is the scene of the crime.",
            runtimeMinutes = 148,
            genres = listOf(Genre(28, "Action"), Genre(878, "Science Fiction")),
            crew = listOf(
                CrewMember(1, "Christopher Nolan", "Director"),
                CrewMember(2, "Jonathan Nolan", "Story"),
                CrewMember(3, "Emma Thomas", "Screenplay"),
            ),
            budget = 160_000_000,
            revenue = 839_030_630,
        )
        setScreen(DetailUiState(movie = movie, details = details))
        composeRule.onNodeWithText("${movie.releaseDate} · 2h 28m").assertIsDisplayed()
        val list = composeRule.onNodeWithTag(DetailTestTags.LIST)
        list.performScrollToNode(hasText(details.tagline!!))
        list.performScrollToNode(hasText("Science Fiction"))
        list.performScrollToNode(hasText("Directed by Christopher Nolan"))
        list.performScrollToNode(hasText("Written by Jonathan Nolan, Emma Thomas"))
        list.performScrollToNode(hasText("$160M"))
        composeRule.onNodeWithText("$839M").assertExists()
        composeRule.onNodeWithText("Box office").assertExists()
    }

    @Test
    fun runtimeUnderAnHour_isMinutesOnly() {
        val details = MovieDetails(movie.movieId, runtimeMinutes = 45)
        setScreen(DetailUiState(movie = movie, details = details))
        composeRule.onNodeWithText("${movie.releaseDate} · 45m").assertIsDisplayed()
    }

    @Test
    fun whereToWatch_showsProvidersTheLinkAndTheJustWatchCredit() {
        val link = "https://www.themoviedb.org/movie/3/watch?locale=US"
        val providers = WatchProviders(
            link = link,
            stream = listOf(WatchProvider(8, "Netflix")),
            buy = listOf(WatchProvider(10, "Amazon Video")),
        )
        setScreen(
            DetailUiState(
                movie = movie,
                details = MovieDetails(movie.movieId, watchProviders = providers),
            ),
        )
        composeRule.onNodeWithTag(DetailTestTags.LIST)
            .performScrollToNode(hasTestTag(DetailTestTags.WATCH_LINK))
        composeRule.onNodeWithText("Stream").assertExists()
        composeRule.onNodeWithContentDescription("Netflix").assertExists()
        composeRule.onNodeWithText("Buy").assertExists()
        composeRule.onNodeWithText("Rent").assertDoesNotExist()
        composeRule.onNodeWithText("Streaming data from JustWatch").assertIsDisplayed()
        composeRule.onNodeWithTag(DetailTestTags.WATCH_LINK).performClick()
        assertEquals(link, openedUrl)
    }

    @Test
    fun cast_showsNamesAndParts() {
        val cast =
            listOf(CastMember(1, "Leonardo DiCaprio", "Dom Cobb"), CastMember(2, "Elliot Page"))
        setScreen(DetailUiState(movie = movie, details = MovieDetails(movie.movieId, cast = cast)))
        composeRule.onNodeWithTag(DetailTestTags.LIST).performScrollToNode(hasText("Dom Cobb"))
        composeRule.onNodeWithText("Leonardo DiCaprio").assertIsDisplayed()
        composeRule.onNodeWithText("Elliot Page").assertExists()
    }

    @Test
    fun relatedMovie_opensOnClick() {
        val related = sampleMovie(7)
        val details = MovieDetails(
            movieId = movie.movieId,
            recommendations = listOf(related),
            similar = listOf(sampleMovie(8)),
        )
        setScreen(DetailUiState(movie = movie, details = details))
        val list = composeRule.onNodeWithTag(DetailTestTags.LIST)
        list.performScrollToNode(hasText("Similar movies"))
        list.performScrollToNode(hasText("More like this"))
        composeRule.onAllNodesWithTag(DetailTestTags.RECOMMENDATIONS).assertCountEquals(1)
        composeRule.onNodeWithContentDescription(related.originalTitle).performClick()
        assertEquals(related.movieId, movieClicked?.movieId)
    }

    @Test
    fun noTrailerPlaying_showsNoPlayer() {
        setScreen(DetailUiState(movie = movie, details = details(trailers = listOf(trailer))))
        composeRule.onNodeWithTag(DetailTestTags.PLAYER).assertDoesNotExist()
    }

    @Test
    fun playingTrailer_showsThePlayerUnderTheHero() {
        setScreen(
            DetailUiState(movie = movie, details = details(trailers = listOf(trailer))),
            playingTrailer = trailer,
        )
        composeRule.onNodeWithText("playing YoHD9XEInc0").assertIsDisplayed()
        composeRule.onNodeWithTag(DetailTestTags.PLAYER).assertIsDisplayed()
        composeRule.onNodeWithTag(DetailTestTags.PLAYER)
            .assert(hasAnyDescendant(hasText(trailer.name!!)))
    }

    @Test
    fun player_opensInYouTubeAndCloses() {
        setScreen(
            DetailUiState(movie = movie, details = details(trailers = listOf(trailer))),
            playingTrailer = trailer,
        )
        composeRule.onNodeWithTag(DetailTestTags.OPEN_IN_YOUTUBE).performClick()
        assertEquals(trailer, openedInYouTube)
        composeRule.onNodeWithContentDescription("Close player").performClick()
        assertEquals(1, closedPlayer)
    }
}
