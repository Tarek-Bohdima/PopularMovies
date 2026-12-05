package com.example.android.popularmovies2.ui

import android.graphics.Color
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

/**
 * View-system edge-to-edge for the legacy XML screens (targetSdk 35+ enforces it). Mirrors the
 * android/skills `edge-to-edge` guidance: the Compose migration replaces this with Scaffold
 * insets + `StatusBarProtection`. Relies on `android:windowBackground = colorPrimaryDark` in
 * `AppTheme` to fill system-bar / cutout areas.
 *
 * Call before `super.onCreate()`.
 */
internal fun ComponentActivity.enableEdgeToEdgeWithDarkStatusBar() {
    // The status bar is always transparent on API 35+, so the dark theme windowBackground
    // (colorPrimaryDark) shows through it, as it does through display-cutout and
    // navigation-bar areas. Force light icons so they stay legible on it.
    enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
}

/**
 * AppCompat 1.7+ lays `android.R.id.content` out full-window under the window action bar and
 * dispatches the status-bar + action-bar height as the top inset instead of offsetting content
 * itself (1.6 did). Pad the content frame by that top inset so screens start below the action
 * bar; the frame clips, so nothing scrolls under the bars. Call after `setContentView()`.
 */
internal fun ComponentActivity.offsetContentBelowActionBar() {
    val content = findViewById<View>(android.R.id.content)
    ViewCompat.setOnApplyWindowInsetsListener(content) { view, insets ->
        val top = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
        ).top
        view.updatePadding(top = top)
        insets
    }
}

/**
 * Pads a scrolling container for the navigation bar and side insets (landscape / cutouts) so
 * the last item clears the system bars. The top inset is handled once for the whole screen by
 * [offsetContentBelowActionBar]. Pair with `android:clipToPadding="false"` so
 * content still scrolls underneath the navigation bar.
 */
internal fun View.applySystemBarInsetsAsPadding() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
        )
        view.updatePadding(left = bars.left, right = bars.right, bottom = bars.bottom)
        insets
    }
}
