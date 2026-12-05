package com.example.android.popularmovies2.feature.detail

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
import com.example.android.popularmovies2.core.designsystem.theme.PopularMoviesTheme
import com.example.android.popularmovies2.core.model.Review
import com.example.android.popularmovies2.core.model.Trailer
import com.example.android.popularmovies2.core.testing.sampleMovie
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

    private fun setScreen(uiState: DetailUiState) {
        composeRule.setContent {
            PopularMoviesTheme {
                DetailScreen(
                    uiState = uiState,
                    onNavigateUp = { navigatedUp++ },
                    onToggleFavorite = { toggled++ },
                    onTrailerClick = { trailerClicked = it },
                )
            }
        }
    }

    @Test
    fun showsMovieDetails() {
        setScreen(DetailUiState(movie = movie))
        composeRule.onNodeWithText(movie.releaseDate).assertIsDisplayed()
        composeRule.onNodeWithText(movie.voteAverage.toString()).assertIsDisplayed()
        composeRule.onNodeWithText(movie.overview).assertIsDisplayed()
        composeRule.onNodeWithText("Reviews").assertDoesNotExist()
        composeRule.onNodeWithText("Trailers").assertDoesNotExist()
    }

    @Test
    fun upButton_navigatesUp() {
        setScreen(DetailUiState(movie = movie))
        composeRule.onNodeWithContentDescription("Navigate up").performClick()
        assertEquals(1, navigatedUp)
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
