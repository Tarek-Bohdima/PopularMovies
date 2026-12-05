package io.github.tarekbohdima.cinescope.feature.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.tarekbohdima.cinescope.core.designsystem.component.CineScopeIcons
import io.github.tarekbohdima.cinescope.core.model.Trailer
import io.github.tarekbohdima.cinescope.core.model.WatchStatus

/** Play the trailer, favorite, the watchlist, and share: the row under the hero. */
@Composable
internal fun ActionRow(
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    watchStatus: WatchStatus?,
    onSetWatchStatus: (WatchStatus?) -> Unit,
    onShare: () -> Unit,
    firstTrailer: Trailer?,
    onTrailerClick: (Trailer) -> Unit,
) {
    Row(
        modifier = Modifier.padding(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (firstTrailer != null) {
            Button(
                onClick = { onTrailerClick(firstTrailer) },
                modifier = Modifier.testTag(DetailTestTags.PLAY_TRAILER),
            ) {
                Icon(painterResource(R.drawable.ic_play_arrow), contentDescription = null)
                Text(stringResource(R.string.play_trailer), Modifier.padding(start = 8.dp))
            }
        }
        FilledTonalIconToggleButton(
            checked = isFavorite,
            onCheckedChange = { onToggleFavorite() },
            modifier = Modifier.testTag(DetailTestTags.FAVORITE),
        ) {
            Icon(
                painter = painterResource(
                    if (isFavorite) CineScopeIcons.Favorite else CineScopeIcons.FavoriteBorder,
                ),
                contentDescription = stringResource(
                    if (isFavorite) R.string.remove_from_favorites else R.string.add_to_favorites,
                ),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        WatchlistButton(watchStatus, onSetWatchStatus)
        FilledTonalIconButton(
            onClick = onShare,
            modifier = Modifier.testTag(DetailTestTags.SHARE),
        ) {
            Icon(
                painter = painterResource(CineScopeIcons.Share),
                contentDescription = stringResource(R.string.share),
            )
        }
    }
}

/**
 * The bookmark: its icon shows where the movie is on the watchlist, and a menu puts it on "Want to
 * watch" or "Watched", or takes it off.
 */
@Composable
private fun WatchlistButton(status: WatchStatus?, onSetStatus: (WatchStatus?) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val (icon, description) = when (status) {
        null -> CineScopeIcons.BookmarkBorder to R.string.watchlist_add
        WatchStatus.WANT_TO_WATCH -> CineScopeIcons.Bookmark to R.string.watchlist_on_want_to_watch
        WatchStatus.WATCHED -> CineScopeIcons.Watched to R.string.watchlist_on_watched
    }
    Box {
        FilledTonalIconButton(
            onClick = { expanded = true },
            modifier = Modifier.testTag(DetailTestTags.WATCHLIST),
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = stringResource(description),
                tint = if (status == null) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.primary
                },
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            WatchStatus.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(option.labelRes)) },
                    leadingIcon = { RadioButton(selected = option == status, onClick = null) },
                    onClick = {
                        expanded = false
                        if (option != status) onSetStatus(option)
                    },
                )
            }
            if (status != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.watchlist_remove)) },
                    onClick = {
                        expanded = false
                        onSetStatus(null)
                    },
                )
            }
        }
    }
}

private val WatchStatus.labelRes: Int
    get() = when (this) {
        WatchStatus.WANT_TO_WATCH -> R.string.watchlist_want_to_watch
        WatchStatus.WATCHED -> R.string.watchlist_watched
    }
