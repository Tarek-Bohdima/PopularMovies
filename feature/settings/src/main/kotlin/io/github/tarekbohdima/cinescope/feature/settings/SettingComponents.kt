package io.github.tarekbohdima.cinescope.feature.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import java.text.Collator
import java.util.Locale

@Composable
internal fun SectionHeader(@StringRes title: Int) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp),
    )
}

private val settingColors
    @Composable get() = ListItemDefaults.colors(
        containerColor = MaterialTheme.colorScheme.background,
    )

/** A setting picked from a few [choices], shown side by side. */
@Composable
internal fun <T> ChoiceSetting(
    @StringRes title: Int,
    choices: List<T>,
    selected: T,
    label: (T) -> Int,
    onSelect: (T) -> Unit,
) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            choices.forEachIndexed { index, choice ->
                SegmentedButton(
                    selected = choice == selected,
                    onClick = { onSelect(choice) },
                    shape = SegmentedButtonDefaults.itemShape(index, choices.size),
                ) {
                    Text(stringResource(label(choice)), maxLines = 1)
                }
            }
        }
    }
}

/** An on/off setting; the whole row toggles it. */
@Composable
internal fun SwitchSetting(
    @StringRes title: Int,
    summary: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    ListItem(
        headlineContent = { Text(stringResource(title)) },
        supportingContent = { Text(summary) },
        trailingContent = { Switch(checked = checked, onCheckedChange = null) },
        colors = settingColors,
        modifier = Modifier.toggleable(
            value = checked,
            role = Role.Switch,
            onValueChange = onCheckedChange,
        ),
    )
}

/** A row that does something when tapped. */
@Composable
internal fun ActionSetting(@StringRes title: Int, summary: String, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(stringResource(title)) },
        supportingContent = { Text(summary) },
        colors = settingColors,
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Composable
internal fun InfoSetting(@StringRes title: Int, value: String) {
    ListItem(
        headlineContent = { Text(stringResource(title)) },
        supportingContent = { Text(value) },
        colors = settingColors,
    )
}

/**
 * The where-to-watch region: the device's (the default) or a country picked from a list. [selected]
 * and [deviceRegion] are ISO 3166-1 alpha-2 codes.
 */
@Composable
internal fun WatchRegionSetting(
    selected: String?,
    deviceRegion: String,
    onSelect: (String?) -> Unit,
) {
    var picking by rememberSaveable { mutableStateOf(false) }
    val locale = LocalConfiguration.current.locales[0]
    ActionSetting(
        title = R.string.watch_region,
        summary = stringResource(
            R.string.watch_region_summary,
            regionName(selected ?: deviceRegion, locale),
        ),
        onClick = { picking = true },
    )
    if (picking) {
        RegionDialog(
            selected = selected,
            deviceRegion = deviceRegion,
            locale = locale,
            onSelect = {
                picking = false
                onSelect(it)
            },
            onDismiss = { picking = false },
        )
    }
}

@Composable
private fun RegionDialog(
    selected: String?,
    deviceRegion: String,
    locale: Locale,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val regions = remember(locale) { regionChoices(locale) }
    // The device's choice first, then every country; opens on the current one.
    val selectedIndex = selected?.let { code -> regions.indexOfFirst { it.code == code } + 1 } ?: 0
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.watch_region)) },
        text = {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .heightIn(max = 480.dp)
                    .testTag(SettingsTestTags.REGIONS),
            ) {
                item(key = "device") {
                    RegionRow(
                        name = stringResource(
                            R.string.watch_region_device,
                            regionName(deviceRegion, locale),
                        ),
                        selected = selected == null,
                        onClick = { onSelect(null) },
                    )
                }
                items(regions, key = { it.code }) { region ->
                    RegionRow(
                        name = region.name,
                        selected = region.code == selected,
                        onClick = { onSelect(region.code) },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
private fun RegionRow(name: String, selected: Boolean, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(name) },
        leadingContent = { RadioButton(selected = selected, onClick = null) },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        modifier = Modifier.selectable(
            selected = selected,
            role = Role.RadioButton,
            onClick = onClick,
        ),
    )
}

/** A country to pick: its ISO 3166-1 alpha-2 [code] and its [name] in the user's language. */
internal data class Region(val code: String, val name: String)

/**
 * Every ISO 3166-1 country, named in [locale] and sorted the way that language sorts. Android's
 * list also holds codes ISO only reserves (the Canary Islands, Ceuta and Melilla, …), which no
 * streaming catalog uses: those are left out.
 */
internal fun regionChoices(locale: Locale): List<Region> {
    val collator = Collator.getInstance(locale)
    return Locale.getISOCountries()
        .filterNot { it in RESERVED_CODES }
        .map { Region(it, regionName(it, locale)) }
        .sortedWith(compareBy(collator) { it.name })
}

/** Exceptionally reserved ISO 3166-1 codes that Android lists as countries. */
private val RESERVED_CODES = setOf("AC", "CP", "DG", "EA", "IC", "TA")

internal fun regionName(code: String, locale: Locale): String =
    Locale.Builder().setRegion(code).build().getDisplayCountry(locale).ifEmpty { code }
