package io.github.tarekbohdima.cinescope.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.tarekbohdima.cinescope.core.designsystem.component.CineScopeIcons
import io.github.tarekbohdima.cinescope.core.designsystem.component.MessageState
import io.github.tarekbohdima.cinescope.core.designsystem.component.retryLabel

/** Scrollable so pull-to-refresh still works on a message that stands in for a list. */
@Composable
fun ScrollableMessage(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 96.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        content()
    }
}

/** Offline with nothing to show. Content loads by itself once the connection is back. */
@Composable
fun OfflineMessage(modifier: Modifier = Modifier) {
    MessageState(
        icon = CineScopeIcons.Offline,
        title = stringResource(R.string.offline_title),
        body = stringResource(R.string.offline_body),
        modifier = modifier,
    )
}

/** Online, but loading failed. */
@Composable
fun LoadErrorMessage(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    MessageState(
        icon = CineScopeIcons.Movie,
        title = stringResource(R.string.load_error_title),
        actionLabel = retryLabel(),
        onAction = onRetry,
        modifier = modifier,
    )
}
