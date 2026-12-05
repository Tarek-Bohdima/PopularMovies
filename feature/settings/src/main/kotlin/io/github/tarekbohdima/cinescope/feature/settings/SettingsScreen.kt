package io.github.tarekbohdima.cinescope.feature.settings

import android.content.ActivityNotFoundException
import android.os.Build
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.GridDensity
import io.github.tarekbohdima.cinescope.core.model.ThemeMode
import io.github.tarekbohdima.cinescope.core.model.UserPreferences
import kotlinx.coroutines.launch
import timber.log.Timber

/** Stateful entry point: wires [SettingsViewModel] to the stateless [SettingsScreen]. */
@Composable
fun SettingsRoute(
    appVersion: String,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    SettingsScreen(
        uiState = uiState,
        appVersion = appVersion,
        supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
        actions = SettingsActions(
            onThemeMode = viewModel::setThemeMode,
            onDynamicColor = viewModel::setDynamicColor,
            onGridDensity = viewModel::setGridDensity,
            onWatchRegion = viewModel::setWatchRegion,
            onIncludeAdult = viewModel::setIncludeAdult,
            onClearRatingsCache = viewModel::clearRatingsCache,
            onOpenLink = { url ->
                try {
                    uriHandler.openUri(url)
                } catch (e: ActivityNotFoundException) {
                    Timber.w(e, "Nothing can open %s", url)
                } catch (e: IllegalArgumentException) {
                    Timber.w(e, "Nothing can open %s", url)
                }
            },
        ),
        modifier = modifier,
    )
}

/** What the Settings screen can do, one callback per setting. */
data class SettingsActions(
    val onThemeMode: (ThemeMode) -> Unit = {},
    val onDynamicColor: (Boolean) -> Unit = {},
    val onGridDensity: (GridDensity) -> Unit = {},
    /** An ISO 3166-1 alpha-2 code, or null to follow the device. */
    val onWatchRegion: (String?) -> Unit = {},
    val onIncludeAdult: (Boolean) -> Unit = {},
    val onClearRatingsCache: () -> Unit = {},
    val onOpenLink: (String) -> Unit = {},
)

/**
 * The Settings tab: appearance (theme, dynamic color where Android offers it, grid density),
 * content (where-to-watch region, adult titles), storage (the ratings cache) and About, with the
 * data sources' credits. Draws nothing until the settings have been read.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    appVersion: String,
    supportsDynamicColor: Boolean,
    actions: SettingsActions,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val ratingsCleared = stringResource(R.string.ratings_cleared)
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val preferences = uiState.preferences ?: return@Scaffold
        val layoutDirection = LocalLayoutDirection.current
        // Edge-to-edge: the list scrolls under the navigation bar but its last item clears it.
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .testTag(SettingsTestTags.LIST),
            contentPadding = PaddingValues(
                start = innerPadding.calculateStartPadding(layoutDirection),
                end = innerPadding.calculateEndPadding(layoutDirection),
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
            ),
        ) {
            appearanceSection(preferences, supportsDynamicColor, actions)
            contentSection(preferences, uiState.deviceRegion, actions)
            storageSection(
                onClear = {
                    actions.onClearRatingsCache()
                    scope.launch { snackbarHostState.showSnackbar(ratingsCleared) }
                },
            )
            aboutSection(appVersion, actions.onOpenLink)
        }
    }
}

private fun LazyListScope.appearanceSection(
    preferences: UserPreferences,
    supportsDynamicColor: Boolean,
    actions: SettingsActions,
) {
    item(key = "appearance") { SectionHeader(R.string.section_appearance) }
    item(key = "theme") {
        ChoiceSetting(
            title = R.string.theme,
            choices = ThemeMode.entries,
            selected = preferences.themeMode,
            label = { it.labelRes },
            onSelect = actions.onThemeMode,
        )
    }
    if (supportsDynamicColor) {
        item(key = "dynamic_color") {
            SwitchSetting(
                title = R.string.dynamic_color,
                summary = stringResource(R.string.dynamic_color_summary),
                checked = preferences.dynamicColor,
                onCheckedChange = actions.onDynamicColor,
            )
        }
    }
    item(key = "grid_density") {
        ChoiceSetting(
            title = R.string.grid_density,
            choices = GridDensity.entries,
            selected = preferences.gridDensity,
            label = { it.labelRes },
            onSelect = actions.onGridDensity,
        )
    }
}

private fun LazyListScope.contentSection(
    preferences: UserPreferences,
    deviceRegion: String,
    actions: SettingsActions,
) {
    item(key = "content") { SectionHeader(R.string.section_content) }
    item(key = "watch_region") {
        WatchRegionSetting(
            selected = preferences.watchRegion,
            deviceRegion = deviceRegion,
            onSelect = actions.onWatchRegion,
        )
    }
    item(key = "adult") {
        SwitchSetting(
            title = R.string.adult_titles,
            summary = stringResource(R.string.adult_titles_summary),
            checked = preferences.includeAdult,
            onCheckedChange = actions.onIncludeAdult,
        )
    }
}

private fun LazyListScope.storageSection(onClear: () -> Unit) {
    item(key = "storage") { SectionHeader(R.string.section_storage) }
    item(key = "clear_ratings") { ClearRatingsSetting(onClear) }
}

/** The ratings cache, emptied after a confirmation. */
@Composable
private fun ClearRatingsSetting(onClear: () -> Unit) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    ActionSetting(
        title = R.string.clear_ratings,
        summary = stringResource(R.string.clear_ratings_summary),
        onClick = { confirming = true },
    )
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.clear_ratings)) },
            text = { Text(stringResource(R.string.clear_ratings_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirming = false
                        onClear()
                    },
                ) { Text(stringResource(R.string.clear)) }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

private fun LazyListScope.aboutSection(appVersion: String, onOpenLink: (String) -> Unit) {
    item(key = "about") { SectionHeader(R.string.section_about) }
    item(key = "version") { InfoSetting(R.string.version, appVersion) }
    Credit.entries.forEach { credit ->
        item(key = credit.name) {
            ActionSetting(
                title = credit.title,
                summary = stringResource(credit.notice),
                onClick = { onOpenLink(credit.url) },
            )
        }
    }
    item(key = "copyright") {
        Text(
            text = stringResource(R.string.copyright),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
        )
    }
}

/** The services whose data the app shows, each credited as its terms ask. */
private enum class Credit(val title: Int, val notice: Int, val url: String) {
    TMDB(R.string.tmdb_credit, R.string.tmdb_notice, "https://www.themoviedb.org"),
    OMDB(R.string.omdb_credit, R.string.omdb_notice, "https://www.omdbapi.com"),
    JUSTWATCH(R.string.justwatch_credit, R.string.justwatch_notice, "https://www.justwatch.com"),
    YOUTUBE(R.string.youtube_credit, R.string.youtube_notice, "https://www.youtube.com"),
}

private val ThemeMode.labelRes: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.theme_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    }

private val GridDensity.labelRes: Int
    get() = when (this) {
        GridDensity.COMFORTABLE -> R.string.grid_comfortable
        GridDensity.COMPACT -> R.string.grid_compact
    }

object SettingsTestTags {
    const val LIST = "settings_list"
    const val REGIONS = "settings_regions"
}

@Preview
@Composable
private fun SettingsScreenPreview() {
    CineScopeTheme {
        SettingsScreen(
            uiState = SettingsUiState(UserPreferences(), deviceRegion = "US"),
            appVersion = "1.0",
            supportsDynamicColor = true,
            actions = SettingsActions(),
        )
    }
}
