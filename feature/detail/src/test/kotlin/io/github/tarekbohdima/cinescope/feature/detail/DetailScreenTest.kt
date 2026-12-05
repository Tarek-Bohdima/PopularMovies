package io.github.tarekbohdima.cinescope.feature.detail

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.Rating
import io.github.tarekbohdima.cinescope.core.model.RatingSource
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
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
    private val trailer = Trailer(trailerId = "t1", key = "abc", name = "Final Trailer")
    private var navigatedUp = 0
    private var toggled = 0
    private var trailerClicked: Trailer? = null
    private var openedUrl: String? = null

    private fun setScreen(uiState: DetailUiState, showNavigateUp: Boolean = true) {
        composeRule.setContent {
            CineScopeTheme {
                DetailScreen(
                    uiState = uiState,
                    onNavigateUp = { navigatedUp++ },
                    onToggleFavorite = { toggled++ },
                    onTrailerClick = { trailerClicked = it },
                    onOpenUrl = { openedUrl = it },
                    showNavigateUp = showNavigateUp,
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
        setScreen(DetailUiState(movie = movie, trailers = listOf(noKey, trailer)))
        composeRule.onNodeWithTag(DetailTestTags.PLAY_TRAILER).performClick()
        assertEquals(trailer, trailerClicked)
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
        setScreen(DetailUiState(movie = movie, reviews = listOf(review)))
        composeRule.onNodeWithTag(DetailTestTags.LIST).performScrollToNode(hasText("Critic"))
        composeRule.onNodeWithText("Critic").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Show full review").performClick()
        composeRule.onNodeWithContentDescription("Show less").assertExists()
    }

    @Test
    fun trailerClick_reportsTrailer() {
        setScreen(DetailUiState(movie = movie, trailers = listOf(trailer)))
        composeRule.onNodeWithTag(DetailTestTags.LIST)
            .performScrollToNode(hasText(trailer.name!!))
        composeRule.onNodeWithText(trailer.name!!).performClick()
        assertEquals(trailer, trailerClicked)
    }
}
