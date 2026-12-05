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
 * Pads a scrolling container for the navigation bar and side insets (landscape / cutouts) so
 * the last item clears the system bars. AppCompat's decor already offsets content below the
 * action bar, so the top inset is left alone. Pair with `android:clipToPadding="false"` so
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
