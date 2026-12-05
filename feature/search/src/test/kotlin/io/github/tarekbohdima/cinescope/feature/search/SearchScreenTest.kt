package io.github.tarekbohdima.cinescope.feature.search

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import io.github.tarekbohdima.cinescope.core.data.completePagingData
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.Genre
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
class SearchScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private val genres = listOf(Genre(28, "Action"), Genre(35, "Comedy"))
    private val movies = listOf(sampleMovie(1), sampleMovie(2))
    private val queries = mutableListOf<String>()
    private var genreClicked: Int? = null
    private var clicked: Movie? = null

    private fun setScreen(
        uiState: SearchUiState,
        results: PagingData<Movie> = completePagingData(movies),
    ) {
        composeRule.setContent {
            CineScopeTheme {
                SearchScreen(
                    uiState = uiState,
                    results = flowOf(results).collectAsLazyPagingItems(),
                    onQueryChange = { queries += it },
                    onGenreClick = { genreClicked = it },
                    onMovieClick = { clicked = it },
                )
            }
        }
    }

    @Test
    fun idle_showsAPromptNotResults() {
        setScreen(SearchUiState())
        composeRule.onNodeWithTag(SearchTestTags.IDLE).assertIsDisplayed()
        composeRule.onNodeWithTag(SearchTestTags.RESULTS).assertDoesNotExist()
    }

    @Test
    fun typing_reportsTheQuery() {
        setScreen(SearchUiState())
        composeRule.onNodeWithTag(SearchTestTags.FIELD).performTextInput("dune")
        assertEquals("dune", queries.last())
    }

    @Test
    fun clearButton_emptiesTheQuery() {
        setScreen(SearchUiState(query = "dune"))
        composeRule.onNodeWithContentDescription("Clear search").performClick()
        assertEquals("", queries.last())
    }

    @Test
    fun emptyQuery_hasNoClearButton() {
        setScreen(SearchUiState())
        composeRule.onNodeWithContentDescription("Clear search").assertDoesNotExist()
    }

    @Test
    fun genres_showAsChipsWithTheSelectedOneMarked() {
        setScreen(SearchUiState(genres = genres, selectedGenreId = 35))
        composeRule.onNodeWithText("Comedy").assertIsSelected()
        composeRule.onNodeWithText("Action").performClick()
        assertEquals(28, genreClicked)
    }

    @Test
    fun results_showInAGridAndReportClicks() {
        setScreen(SearchUiState(query = "x", showResults = true))
        composeRule.onNodeWithTag(SearchTestTags.RESULTS).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(movies[0].originalTitle).performClick()
        assertEquals(movies[0].movieId, clicked?.movieId)
    }

    @Test
    fun noResults_saysSo() {
        setScreen(SearchUiState(query = "zzz", showResults = true), completePagingData())
        composeRule.onNodeWithTag(SearchTestTags.EMPTY).assertIsDisplayed()
        composeRule.onNodeWithText("No movies found").assertIsDisplayed()
    }
}
