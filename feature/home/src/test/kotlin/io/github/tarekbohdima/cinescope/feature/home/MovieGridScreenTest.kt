package io.github.tarekbohdima.cinescope.feature.home

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class MovieGridScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private val movies = listOf(sampleMovie(1), sampleMovie(2))
    private val topRated =
        MovieGridUiState(MovieGridSource.Category(MovieCategory.TOP_RATED), movies)
    private var clicked: Movie? = null
    private var refreshed = 0
    private var removedAll = 0
    private var navigatedUp = 0

    private fun setScreen(uiState: MovieGridUiState, withUp: Boolean = true) {
        composeRule.setContent {
            CineScopeTheme {
                MovieGridScreen(
                    uiState = uiState,
                    onMovieClick = { clicked = it },
                    onRefresh = { refreshed++ },
                    onRemoveAllFavorites = { removedAll++ },
                    onNavigateUp = if (withUp) ({ navigatedUp++ }) else null,
                )
            }
        }
    }

    @Test
    fun category_showsTitleAndGrid() {
        setScreen(topRated)
        composeRule.onNodeWithText("Top rated").assertIsDisplayed()
        composeRule.onNodeWithTag(MovieGridTestTags.GRID).assertIsDisplayed()
    }

    @Test
    fun cardClick_reportsTheMovie() {
        setScreen(topRated)
        composeRule.onNodeWithContentDescription(movies[0].originalTitle).performClick()
        assertEquals(movies[0].movieId, clicked?.movieId)
    }

    @Test
    fun upArrow_navigatesUp() {
        setScreen(topRated)
        composeRule.onNodeWithContentDescription("Navigate up").performClick()
        assertEquals(1, navigatedUp)
    }

    @Test
    fun topLevel_hasNoUpArrow() {
        setScreen(MovieGridUiState(MovieGridSource.Favorites, movies), withUp = false)
        composeRule.onNodeWithContentDescription("Navigate up").assertDoesNotExist()
    }

    @Test
    fun removeAllFavorites_asksFirst() {
        setScreen(MovieGridUiState(MovieGridSource.Favorites, movies), withUp = false)
        composeRule.onNodeWithContentDescription("More options").performClick()
        composeRule.onNodeWithText("Remove all favorites").performClick()
        assertEquals(0, removedAll)
        composeRule.onNodeWithText("Remove").performClick()
        assertEquals(1, removedAll)
    }

    @Test
    fun removeAllFavorites_cancelKeepsThem() {
        setScreen(MovieGridUiState(MovieGridSource.Favorites, movies), withUp = false)
        composeRule.onNodeWithContentDescription("More options").performClick()
        composeRule.onNodeWithText("Remove all favorites").performClick()
        composeRule.onNodeWithText("Cancel").performClick()
        assertEquals(0, removedAll)
    }

    @Test
    fun categoryHasNoFavoritesMenu() {
        setScreen(topRated)
        composeRule.onNodeWithContentDescription("More options").assertDoesNotExist()
    }

    @Test
    fun emptyFavorites_showsMessage() {
        setScreen(MovieGridUiState(MovieGridSource.Favorites, showEmpty = true), withUp = false)
        composeRule.onNodeWithTag(MovieGridTestTags.EMPTY).assertIsDisplayed()
        composeRule.onNodeWithText("No favorites yet").assertIsDisplayed()
    }

    @Test
    fun offline_showsMessage() {
        setScreen(topRated.copy(movies = emptyList(), showOfflineError = true))
        composeRule.onNodeWithTag(MovieGridTestTags.OFFLINE).assertIsDisplayed()
    }

    @Test
    fun loadError_retryRefreshes() {
        setScreen(topRated.copy(movies = emptyList(), showLoadError = true))
        composeRule.onNodeWithText("Try again").performClick()
        assertEquals(1, refreshed)
    }
}
