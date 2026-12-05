package io.github.tarekbohdima.cinescope.feature.movies

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class MovieListScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private var selected: SortOrder? = null
    private var clicked: Movie? = null
    private var refreshed = 0
    private var deletedAll = 0

    private fun setScreen(uiState: MovieListUiState) {
        composeRule.setContent {
            CineScopeTheme {
                MovieListScreen(
                    uiState = uiState,
                    onSortOrderSelect = { selected = it },
                    onRefresh = { refreshed++ },
                    onDeleteAllFavorites = { deletedAll++ },
                    onMovieClick = { clicked = it },
                )
            }
        }
    }

    @Test
    fun showsTitleForSortOrder() {
        setScreen(MovieListUiState(sortOrder = SortOrder.TOP_RATED))
        composeRule.onNodeWithText("Top Rated Movies").assertIsDisplayed()
    }

    @Test
    fun posterClick_reportsMovie() {
        val movie = sampleMovie(1)
        setScreen(MovieListUiState(movies = listOf(movie, sampleMovie(2))))
        composeRule.onNodeWithContentDescription(movie.originalTitle).performClick()
        assertEquals(movie, clicked)
    }

    @Test
    fun offline_showsPlaceholderInsteadOfGrid() {
        setScreen(MovieListUiState(showOfflineError = true))
        composeRule.onNodeWithTag(MovieListTestTags.OFFLINE).assertIsDisplayed()
        composeRule.onNodeWithTag(MovieListTestTags.GRID).assertDoesNotExist()
    }

    @Test
    fun overflowMenu_dispatchesEachAction() {
        setScreen(MovieListUiState())
        fun choose(label: String) {
            composeRule.onNodeWithContentDescription("More options").performClick()
            composeRule.onNodeWithText(label).performClick()
        }
        choose("Favorites")
        assertEquals(SortOrder.FAVORITES, selected)
        choose("Top Rated")
        assertEquals(SortOrder.TOP_RATED, selected)
        choose("Delete All Favorites")
        assertEquals(1, deletedAll)
        choose("Refresh")
        assertEquals(1, refreshed)
    }
}
