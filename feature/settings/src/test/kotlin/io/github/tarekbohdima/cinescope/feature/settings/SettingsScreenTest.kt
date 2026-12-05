package io.github.tarekbohdima.cinescope.feature.settings

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.GridDensity
import io.github.tarekbohdima.cinescope.core.model.ThemeMode
import io.github.tarekbohdima.cinescope.core.model.UserPreferences
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, qualifiers = "en-rUS")
class SettingsScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private var themeMode: ThemeMode? = null
    private var dynamicColor: Boolean? = null
    private var gridDensity: GridDensity? = null
    private var region: String? = "unset"
    private var includeAdult: Boolean? = null
    private var cleared = 0
    private var opened: String? = null

    private fun setScreen(
        preferences: UserPreferences? = UserPreferences(),
        supportsDynamicColor: Boolean = true,
    ) {
        composeRule.setContent {
            CineScopeTheme {
                SettingsScreen(
                    uiState = SettingsUiState(preferences, deviceRegion = "US"),
                    appVersion = "9.9",
                    supportsDynamicColor = supportsDynamicColor,
                    actions = SettingsActions(
                        onThemeMode = { themeMode = it },
                        onDynamicColor = { dynamicColor = it },
                        onGridDensity = { gridDensity = it },
                        onWatchRegion = { region = it },
                        onIncludeAdult = { includeAdult = it },
                        onClearRatingsCache = { cleared++ },
                        onOpenLink = { opened = it },
                    ),
                )
            }
        }
    }

    private fun scrollTo(text: String) {
        composeRule.onNodeWithTag(SettingsTestTags.LIST).performScrollToNode(hasText(text))
    }

    @Test
    fun beforeTheSettingsAreRead_showsNoSettings() {
        setScreen(preferences = null)
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithText("Theme").assertDoesNotExist()
    }

    @Test
    fun theme_showsTheChoiceAndReportsANewOne() {
        setScreen(UserPreferences(themeMode = ThemeMode.DARK))
        composeRule.onNodeWithText("Dark").assertIsSelected()
        composeRule.onNodeWithText("Light").performClick()
        assertEquals(ThemeMode.LIGHT, themeMode)
    }

    @Test
    fun dynamicColor_togglesFromTheWholeRow() {
        setScreen()
        composeRule.onNodeWithText("Dynamic color").performClick()
        assertEquals(true, dynamicColor)
    }

    @Test
    fun dynamicColor_isHiddenWhereAndroidHasNone() {
        setScreen(supportsDynamicColor = false)
        composeRule.onNodeWithText("Dynamic color").assertDoesNotExist()
    }

    @Test
    fun gridDensity_reportsANewChoice() {
        setScreen()
        composeRule.onNodeWithText("Compact").performClick()
        assertEquals(GridDensity.COMPACT, gridDensity)
    }

    @Test
    fun adultTitles_showsTheSettingAndToggles() {
        setScreen(UserPreferences(includeAdult = true))
        scrollTo("Adult titles")
        composeRule.onNodeWithText("Adult titles").performClick()
        assertEquals(false, includeAdult)
    }

    @Test
    fun watchRegion_followsTheDeviceUntilOneIsPicked() {
        setScreen()
        scrollTo("Where to watch")
        composeRule.onNodeWithText("Streaming and store offers for United States")
            .assertIsDisplayed()
            .performClick()
        composeRule.onNodeWithTag(SettingsTestTags.REGIONS)
            .performScrollToNode(hasText("Japan"))
        composeRule.onNodeWithText("Japan").performClick()
        assertEquals("JP", region)
    }

    @Test
    fun watchRegion_canGoBackToTheDevice() {
        setScreen(UserPreferences(watchRegion = "FR"))
        scrollTo("Where to watch")
        composeRule.onNodeWithText("Streaming and store offers for France").performClick()
        composeRule.onNodeWithTag(SettingsTestTags.REGIONS)
            .performScrollToNode(hasText("Device region (United States)"))
        composeRule.onNodeWithText("Device region (United States)").performClick()
        assertEquals(null, region)
    }

    @Test
    fun clearRatings_asksFirstThenClearsAndSaysSo() {
        setScreen()
        scrollTo("Clear cached ratings")
        composeRule.onNodeWithText("Clear cached ratings").performClick()
        assertEquals(0, cleared)
        composeRule.onNodeWithText("Clear").performClick()
        assertEquals(1, cleared)
        composeRule.onNodeWithText("Cached ratings cleared").assertIsDisplayed()
    }

    @Test
    fun about_showsTheVersionAndCreditsEverySource() {
        setScreen()
        scrollTo("9.9")
        listOf(
            "Movie data and images from TMDb",
            "This product uses the TMDB API but is not endorsed or certified by TMDB.",
            "External ratings from OMDb",
            "Streaming data from JustWatch",
            "Trailers from YouTube",
        ).forEach { text ->
            scrollTo(text)
            composeRule.onNodeWithText(text).assertIsDisplayed()
        }
        composeRule.onNodeWithText("Streaming data from JustWatch").performClick()
        assertEquals("https://www.justwatch.com", opened)
    }

    @Test
    fun regionChoices_areEveryCountrySortedTheWayTheLanguageSorts() {
        val regions = regionChoices(Locale.US)
        assertTrue(regions.size > 200)
        // A collator, not code points: "Åland Islands" sits with the A's, not after "Zimbabwe".
        assertEquals(listOf("AF", "AX", "AL"), regions.take(3).map { it.code })
        assertTrue(regions.none { it.code in setOf("EA", "IC") })
        assertEquals("Germany", regionName("DE", Locale.US))
        assertEquals("Deutschland", regionName("DE", Locale.GERMANY))
    }
}
