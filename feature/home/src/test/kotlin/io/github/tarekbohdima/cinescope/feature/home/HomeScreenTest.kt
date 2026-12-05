package io.github.tarekbohdima.cinescope.feature.home

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import io.github.tarekbohdima.cinescope.core.designsystem.component.DesignSystemTestTags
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
class HomeScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private val popular = listOf(sampleMovie(1), sampleMovie(2))
    private val topRated = listOf(sampleMovie(3))
    private val loaded = HomeUiState(
        featured = popular,
        sections = listOf(
            HomeSection(MovieCategory.POPULAR, popular),
            HomeSection(MovieCategory.TOP_RATED, topRated),
        ),
    )
    private var clicked: Movie? = null
    private var seeAll: MovieCategory? = null
    private var refreshed = 0

    private fun setScreen(uiState: HomeUiState) {
        composeRule.setContent {
            CineScopeTheme {
                HomeScreen(
                    uiState = uiState,
                    onMovieClick = { clicked = it },
                    onSeeAll = { seeAll = it },
                    onRefresh = { refreshed++ },
                )
            }
        }
    }

    @Test
    fun loaded_showsCarouselAndOneRowPerList() {
        setScreen(loaded)
        composeRule.onNodeWithTag(DesignSystemTestTags.HERO_CAROUSEL).assertIsDisplayed()
        composeRule.onNodeWithText("Popular").assertIsDisplayed()
        composeRule.onNodeWithTag(HomeTestTags.FEED).performScrollToNode(hasText("Top rated"))
        composeRule.onNodeWithText("Top rated").assertIsDisplayed()
    }

    @Test
    fun seeAll_reportsTheCategory() {
        setScreen(loaded)
        composeRule.onAllNodesWithText("See all").onFirst().performClick()
        assertEquals(MovieCategory.POPULAR, seeAll)
    }

    @Test
    fun movieCard_reportsTheMovie() {
        setScreen(loaded.copy(featured = emptyList()))
        composeRule.onAllNodesWithContentDescription(
            popular[1].originalTitle,
        ).onFirst().performClick()
        assertEquals(popular[1].movieId, clicked?.movieId)
    }

    @Test
    fun loading_showsProgress() {
        setScreen(HomeUiState(isLoading = true))
        composeRule.onNodeWithTag(HomeTestTags.LOADING).assertIsDisplayed()
    }

    @Test
    fun offline_showsMessage() {
        setScreen(HomeUiState(showOfflineError = true))
        composeRule.onNodeWithTag(HomeTestTags.OFFLINE).assertIsDisplayed()
        composeRule.onNodeWithText("You're offline").assertIsDisplayed()
    }

    @Test
    fun loadError_retryRefreshes() {
        setScreen(HomeUiState(showLoadError = true))
        composeRule.onNodeWithTag(HomeTestTags.LOAD_ERROR).assertIsDisplayed()
        composeRule.onNodeWithText("Try again").performClick()
        assertEquals(1, refreshed)
    }
}
