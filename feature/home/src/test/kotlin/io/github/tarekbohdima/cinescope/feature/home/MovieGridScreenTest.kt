package io.github.tarekbohdima.cinescope.feature.home

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import io.github.tarekbohdima.cinescope.core.data.completePagingData
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import io.github.tarekbohdima.cinescope.core.ui.PagedMovieGridTestTags
import java.io.IOException
import kotlinx.coroutines.flow.flowOf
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
    private val topRated = MovieGridUiState(MovieCategory.TOP_RATED)
    private var clicked: Movie? = null
    private var navigatedUp = 0

    private fun setScreen(
        uiState: MovieGridUiState,
        data: PagingData<Movie> = completePagingData(movies),
    ) {
        composeRule.setContent {
            CineScopeTheme {
                MovieGridScreen(
                    uiState = uiState,
                    movies = flowOf(data).collectAsLazyPagingItems(),
                    onMovieClick = { clicked = it },
                    onNavigateUp = { navigatedUp++ },
                )
            }
        }
    }

    private fun states(refresh: LoadState, append: LoadState = LoadState.NotLoading(false)) =
        LoadStates(refresh = refresh, prepend = LoadState.NotLoading(true), append = append)

    private fun failedFirstPage() =
        PagingData.empty<Movie>(states(LoadState.Error(IOException("offline"))))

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
    fun firstLoad_showsProgress() {
        setScreen(topRated, data = PagingData.empty(states(LoadState.Loading)))
        composeRule.onNodeWithTag(PagedMovieGridTestTags.LOADING).assertIsDisplayed()
    }

    @Test
    fun failedWhileOffline_showsOfflineMessage() {
        setScreen(topRated.copy(isOnline = false), data = failedFirstPage())
        composeRule.onNodeWithTag(PagedMovieGridTestTags.OFFLINE).assertIsDisplayed()
    }

    @Test
    fun failedWhileOnline_offersRetry() {
        setScreen(topRated.copy(isOnline = true), data = failedFirstPage())
        composeRule.onNodeWithTag(PagedMovieGridTestTags.LOAD_ERROR).assertIsDisplayed()
        composeRule.onNodeWithText("Try again").assertIsDisplayed()
    }

    // A wide window: on the default one, a single card is taller than the screen.
    @Test
    @Config(qualifiers = "w900dp-h1200dp")
    fun loadingTheNextPage_showsAFooter() {
        setScreen(
            topRated,
            data = PagingData.from(
                movies.take(1),
                states(LoadState.NotLoading(false), LoadState.Loading),
            ),
        )
        composeRule.onNodeWithTag(PagedMovieGridTestTags.APPEND_LOADING).assertExists()
    }

    // A wide window: on the default one, a single card is taller than the screen.
    @Test
    @Config(qualifiers = "w900dp-h1200dp")
    fun failedNextPage_offersRetry() {
        val error = LoadState.Error(IOException("offline"))
        setScreen(
            topRated,
            data = PagingData.from(movies, states(LoadState.NotLoading(false), error)),
        )
        composeRule.onNodeWithTag(PagedMovieGridTestTags.APPEND_RETRY).assertExists()
        composeRule.onNodeWithText("Couldn't load more movies").assertExists()
    }
}
