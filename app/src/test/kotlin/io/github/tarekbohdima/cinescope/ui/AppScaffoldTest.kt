package io.github.tarekbohdima.cinescope.ui

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import io.github.tarekbohdima.cinescope.ui.navigation.AppNavigationState
import io.github.tarekbohdima.cinescope.ui.navigation.CategoryRoute
import io.github.tarekbohdima.cinescope.ui.navigation.HomeRoute
import io.github.tarekbohdima.cinescope.ui.navigation.LibraryRoute
import io.github.tarekbohdima.cinescope.ui.navigation.MovieDetailRoute
import io.github.tarekbohdima.cinescope.ui.navigation.Route
import io.github.tarekbohdima.cinescope.ui.navigation.SearchRoute
import io.github.tarekbohdima.cinescope.ui.navigation.SettingsRoute
import io.github.tarekbohdima.cinescope.ui.navigation.TopLevelDestination
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The real shell and list-detail scene strategy, with a text stand-in for each screen (no Hilt,
 * no network): which routes share the window at a given size.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class AppScaffoldTest {
    @get:Rule val composeRule = createComposeRule()

    private val navigation = AppNavigationState.initial()
    private val placeholder = "Pick a movie to see its details"

    private fun setApp() {
        composeRule.setContent {
            CineScopeTheme {
                AppScaffold(navigation) { route, _ ->
                    // Saved per entry: shows whether an entry kept its state.
                    var taps by rememberSaveable { mutableIntStateOf(0) }
                    Text("${route.label()} tapped $taps", Modifier.clickable { taps++ })
                }
            }
        }
    }

    private fun act(block: AppNavigationState.() -> Unit) {
        composeRule.runOnIdle { navigation.block() }
        composeRule.waitForIdle()
    }

    private fun shown(text: String) =
        composeRule.onNodeWithText(text, substring = true).assertIsDisplayed()

    private fun absent(text: String) =
        composeRule.onNodeWithText(text, substring = true).assertDoesNotExist()

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun tablet_aGridAndItsMovieShareTheWindow() {
        setApp()
        act {
            navigate(CategoryRoute(MovieCategory.POPULAR))
            openMovieFromList(sampleMovie(1))
        }
        shown("grid POPULAR")
        shown("movie 1")
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun tablet_aGridWithNoMovieShowsThePlaceholder() {
        setApp()
        act { navigate(CategoryRoute(MovieCategory.POPULAR)) }
        shown("grid POPULAR")
        shown(placeholder)
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun tablet_anotherTabNeverShowsHomesMovie() {
        setApp()
        act {
            navigate(CategoryRoute(MovieCategory.POPULAR))
            openMovieFromList(sampleMovie(1))
            select(TopLevelDestination.LIBRARY)
        }
        shown("library")
        shown(placeholder)
        absent("movie 1")

        act { select(TopLevelDestination.HOME) }
        shown("grid POPULAR")
        shown("movie 1")
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun tablet_settingsFillsTheWindow() {
        setApp()
        act {
            navigate(CategoryRoute(MovieCategory.POPULAR))
            openMovieFromList(sampleMovie(1))
            select(TopLevelDestination.SETTINGS)
        }
        shown("settings")
        absent("movie 1")
        absent(placeholder)
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun tablet_searchResultsAndAMovieShareTheWindow() {
        setApp()
        act {
            select(TopLevelDestination.SEARCH)
            openMovieFromList(sampleMovie(2))
        }
        shown("search")
        shown("movie 2")
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun tablet_backClosesOnlyTheMovie() {
        setApp()
        act {
            navigate(CategoryRoute(MovieCategory.POPULAR))
            openMovieFromList(sampleMovie(1))
            back()
        }
        shown("grid POPULAR")
        shown(placeholder)
        absent("movie 1")
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun tablet_aRelatedMovieReplacesTheOneBesideTheGridUntilBack() {
        setApp()
        act {
            select(TopLevelDestination.SEARCH)
            openMovieFromList(sampleMovie(1))
            openRelatedMovie(sampleMovie(2))
        }
        shown("search")
        shown("movie 2")
        absent("movie 1")

        act { back() }
        shown("search")
        shown("movie 1")
        absent("movie 2")
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun tablet_aMovieFromTheFeedIsFullScreen() {
        setApp()
        act { openMovie(sampleMovie(3)) }
        shown("movie 3")
        absent("home")
        absent(placeholder)
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun phone_aMovieCoversItsGrid() {
        setApp()
        act {
            navigate(CategoryRoute(MovieCategory.POPULAR))
            openMovieFromList(sampleMovie(1))
        }
        shown("movie 1")
        absent("grid POPULAR")
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun phone_aGridHasNoPlaceholder() {
        setApp()
        act { navigate(CategoryRoute(MovieCategory.POPULAR)) }
        shown("grid POPULAR")
        absent(placeholder)
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun anotherTab_keepsItsStateWhileHidden() {
        setApp()
        act { select(TopLevelDestination.SEARCH) }
        composeRule.onNodeWithText("search tapped 0").performClick()
        shown("search tapped 1")

        act { select(TopLevelDestination.HOME) }
        absent("search")
        act { select(TopLevelDestination.SEARCH) }
        shown("search tapped 1")
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun aPoppedEntry_losesItsState() {
        setApp()
        act { navigate(CategoryRoute(MovieCategory.POPULAR)) }
        composeRule.onNodeWithText("grid POPULAR tapped 0").performClick()
        act { back() }
        act { navigate(CategoryRoute(MovieCategory.POPULAR)) }
        shown("grid POPULAR tapped 0")
    }

    @Test
    fun theSameMovieOpenedTwice_getsItsOwnState() {
        // A → B → A: the second A is a new entry, not the first one's state.
        setApp()
        act { openMovie(sampleMovie(1)) }
        composeRule.onNodeWithText("movie 1 tapped 0").performClick()
        act {
            openRelatedMovie(sampleMovie(2))
            openRelatedMovie(sampleMovie(1))
        }
        shown("movie 1 tapped 0")

        // Popping the second A leaves the first one's state (and ViewModel store) alone.
        act {
            back()
            back()
        }
        shown("movie 1 tapped 1")
    }

    private fun Route.label(): String = when (this) {
        HomeRoute -> "home"
        is CategoryRoute -> "grid ${category.name}"
        SearchRoute -> "search"
        LibraryRoute -> "library"
        SettingsRoute -> "settings"
        is MovieDetailRoute -> "movie ${movie.movieId}"
    }
}
