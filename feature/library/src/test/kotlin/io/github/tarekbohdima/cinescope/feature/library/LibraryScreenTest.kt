package io.github.tarekbohdima.cinescope.feature.library

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import io.github.tarekbohdima.cinescope.core.data.completePagingData
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class LibraryScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private val movies = listOf(sampleMovie(1), sampleMovie(2))
    private var clicked: Movie? = null
    private var shelf: LibraryShelf? = null
    private var sort: LibrarySort? = null
    private var cleared = 0

    private fun setScreen(
        uiState: LibraryUiState = LibraryUiState(),
        data: PagingData<Movie> = completePagingData(movies),
    ) {
        composeRule.setContent {
            CineScopeTheme {
                LibraryScreen(
                    uiState = uiState,
                    movies = flowOf(data).collectAsLazyPagingItems(),
                    onMovieClick = { clicked = it },
                    onSelectShelf = { shelf = it },
                    onSelectSort = { sort = it },
                    onClearShelf = { cleared++ },
                )
            }
        }
    }

    @Test
    fun showsTheShelfAndItsMovies() {
        setScreen(LibraryUiState(shelf = LibraryShelf.WANT_TO_WATCH))
        composeRule.onNodeWithText("Want to watch").assertIsSelected()
        composeRule.onNodeWithTag(LibraryTestTags.GRID).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(movies[0].originalTitle).performClick()
        assertEquals(movies[0].movieId, clicked?.movieId)
    }

    @Test
    fun shelfPicker_reportsTheShelf() {
        setScreen()
        composeRule.onNodeWithText("Watched").performClick()
        assertEquals(LibraryShelf.WATCHED, shelf)
    }

    @Test
    fun sortMenu_reportsTheOrder() {
        setScreen()
        composeRule.onNodeWithContentDescription("Sort").performClick()
        composeRule.onNodeWithText("Rating").performClick()
        assertEquals(LibrarySort.RATING, sort)
    }

    @Test
    fun clear_asksFirstAndNamesTheShelf() {
        setScreen(LibraryUiState(shelf = LibraryShelf.WATCHED))
        composeRule.onNodeWithContentDescription("More options").performClick()
        composeRule.onNodeWithText("Clear Watched").performClick()
        assertEquals(0, cleared)
        composeRule.onNodeWithText("Remove").performClick()
        assertEquals(1, cleared)
    }

    @Test
    fun clear_cancelKeepsTheShelf() {
        setScreen()
        composeRule.onNodeWithContentDescription("More options").performClick()
        composeRule.onNodeWithText("Remove all favorites").performClick()
        composeRule.onNodeWithText("Cancel").performClick()
        assertEquals(0, cleared)
    }

    @Test
    fun emptyShelf_explainsHowToFillItAndHidesTheMenus() {
        setScreen(LibraryUiState(shelf = LibraryShelf.WANT_TO_WATCH), data = completePagingData())
        composeRule.onNodeWithTag(LibraryTestTags.EMPTY).assertIsDisplayed()
        composeRule.onNodeWithText("Nothing to watch yet").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Sort").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("More options").assertDoesNotExist()
    }

    @Test
    fun emptyFavorites_pointsAtTheHeart() {
        setScreen(data = completePagingData())
        composeRule.onNodeWithText("No favorites yet").assertIsDisplayed()
    }
}
