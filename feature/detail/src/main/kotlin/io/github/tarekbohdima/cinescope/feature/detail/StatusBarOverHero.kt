package io.github.tarekbohdima.cinescope.feature.detail

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.View
import android.view.Window
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import java.util.WeakHashMap

/**
 * Keeps the status-bar icons light while [overDarkImage] (the backdrop hero under the status bar):
 * in the light theme they would otherwise be dark on the image. When no screen asks any more, they
 * follow the theme again.
 *
 * Screens count their requests per window rather than each restoring what it found: during a
 * transition two movies are composed at once, and the one leaving would undo the one arriving.
 */
@Composable
internal fun LightStatusBarIcons(overDarkImage: Boolean) {
    val view = LocalView.current
    val lightTheme = MaterialTheme.colorScheme.background.luminance() > HALF
    val window = view.context.findActivity()?.window
    if (window == null || view.isInEditMode) return
    DisposableEffect(window, overDarkImage, lightTheme) {
        val requests = requestsByWindow.getOrPut(window) { LightIconRequests() }
        if (overDarkImage) requests.add()
        window.applyStatusBarIcons(view, lightTheme, requests)
        onDispose {
            if (overDarkImage) requests.remove()
            window.applyStatusBarIcons(view, lightTheme, requests)
        }
    }
}

/** How many screens in one window want light status-bar icons right now. */
internal class LightIconRequests {
    private var count = 0

    val any: Boolean get() = count > 0

    fun add() {
        count++
    }

    fun remove() {
        count = (count - 1).coerceAtLeast(0)
    }
}

/** Dark icons only for the light theme with no request; light icons otherwise. */
internal fun darkStatusBarIcons(lightTheme: Boolean, requests: LightIconRequests) =
    lightTheme && !requests.any

private fun Window.applyStatusBarIcons(
    view: View,
    lightTheme: Boolean,
    requests: LightIconRequests,
) {
    WindowCompat.getInsetsController(this, view).isAppearanceLightStatusBars =
        darkStatusBarIcons(lightTheme, requests)
}

// Main thread only (composition); weak, so a destroyed activity's window can go.
private val requestsByWindow = WeakHashMap<Window, LightIconRequests>()

private const val HALF = 0.5f

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
