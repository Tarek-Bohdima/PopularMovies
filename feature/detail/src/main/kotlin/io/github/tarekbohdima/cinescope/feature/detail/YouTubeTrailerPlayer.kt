package io.github.tarekbohdima.cinescope.feature.detail

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.FullscreenListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import timber.log.Timber

/**
 * Plays the YouTube video [youTubeKey] in YouTube's own IFrame player (android-youtube-player, in
 * a WebView), starting at once. [onCantPlay] is called when YouTube refuses to play it here
 * (embedding disabled by the owner, video removed, …), so the caller can hand it to the YouTube
 * app.
 *
 * The player's fullscreen button switches to a landscape dialog without system bars, with a new
 * player in it (moving one WebView between windows left it blank); in there the button, or back,
 * switches back. Fullscreen and the playback position are saved, so the video carries on where it
 * was in every new player: going fullscreen and back, scrolling it off screen, and a rotation or
 * resize, which recreates the activity (a WebView's renderer crashed when it was kept through one
 * with `configChanges`, leaving the player black).
 */
@Composable
internal fun YouTubeTrailerPlayer(
    youTubeKey: String,
    onCantPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val position = rememberSaveable(youTubeKey) { mutableFloatStateOf(0f) }
    var fullscreen by rememberSaveable(youTubeKey) { mutableStateOf(false) }

    if (fullscreen) {
        // The inline slot stays, empty, while the video plays full screen.
        Box(modifier.background(Color.Black))
        FullscreenDialog(onExit = { fullscreen = false }) {
            PlayerView(
                youTubeKey = youTubeKey,
                startAt = { position.floatValue },
                onSecond = { position.floatValue = it },
                onFullscreenButton = { fullscreen = false },
                onCantPlay = onCantPlay,
                modifier = Modifier.fillMaxSize(),
            )
        }
    } else {
        PlayerView(
            youTubeKey = youTubeKey,
            startAt = { position.floatValue },
            onSecond = { position.floatValue = it },
            onFullscreenButton = { fullscreen = true },
            onCantPlay = onCantPlay,
            modifier = modifier,
        )
    }
}

/**
 * One YouTube player, set up once (the library refuses a second initialize() on a view) and
 * released when it leaves the composition. Starts at [startAt] (read when the player is ready,
 * not in composition) and reports each second played to [onSecond].
 */
@Composable
private fun PlayerView(
    youTubeKey: String,
    startAt: () -> Float,
    onSecond: (Float) -> Unit,
    onFullscreenButton: () -> Unit,
    onCantPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnFullscreenButton by rememberUpdatedState(onFullscreenButton)
    val currentOnCantPlay by rememberUpdatedState(onCantPlay)
    val currentOnSecond by rememberUpdatedState(onSecond)

    val playerView = remember {
        YouTubePlayerView(context).apply {
            enableAutomaticInitialization = false
            // YouTube's fullscreen button switches our fullscreen, not the library's (which
            // would move this WebView into another view).
            addFullscreenListener(
                object : FullscreenListener {
                    override fun onEnterFullscreen(
                        fullscreenView: View,
                        exitFullscreen: () -> Unit,
                    ) {
                        exitFullscreen()
                        currentOnFullscreenButton()
                    }

                    override fun onExitFullscreen() = Unit
                },
            )
            initialize(
                object : AbstractYouTubePlayerListener() {
                    override fun onReady(youTubePlayer: YouTubePlayer) =
                        youTubePlayer.loadVideo(youTubeKey, startAt())

                    // Written in a callback, never read in composition: no recomposition per
                    // second.
                    override fun onCurrentSecond(youTubePlayer: YouTubePlayer, second: Float) {
                        currentOnSecond(second)
                    }

                    override fun onError(
                        youTubePlayer: YouTubePlayer,
                        error: PlayerConstants.PlayerError,
                    ) {
                        Timber.w("Can't play trailer %s in the app: %s", youTubeKey, error)
                        currentOnCantPlay()
                    }
                },
                // Reloads the video when the connection comes back.
                true,
                IFramePlayerOptions.Builder(context).controls(1).fullscreen(1).build(),
            )
        }
    }
    DisposableEffect(playerView) {
        onDispose { playerView.release() }
    }
    // Pauses with the screen and resumes with it.
    DisposableEffect(playerView, lifecycle) {
        lifecycle.addObserver(playerView)
        onDispose { lifecycle.removeObserver(playerView) }
    }
    AndroidView(factory = { playerView }, modifier = modifier)
}

/** A black, landscape dialog over everything, without system bars; back calls [onExit]. */
@Composable
private fun FullscreenDialog(onExit: () -> Unit, content: @Composable () -> Unit) {
    val activity = LocalContext.current.findActivity() ?: return
    // Saved: turning to landscape recreates the activity, whose orientation is landscape by then.
    val previousOrientation = rememberSaveable { activity.requestedOrientation }
    DisposableEffect(activity) {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            // Not when the activity is only being recreated: the new one keeps fullscreen.
            if (!activity.isChangingConfigurations) {
                activity.requestedOrientation =
                    previousOrientation
            }
        }
    }
    Dialog(
        onDismissRequest = onExit,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        HideSystemBars()
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            content()
        }
    }
}

@Composable
private fun HideSystemBars() {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window ?: return
    DisposableEffect(window) {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {}
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
