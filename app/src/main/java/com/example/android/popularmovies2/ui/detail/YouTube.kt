package com.example.android.popularmovies2.ui.detail

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.example.android.popularmovies2.Constants
import timber.log.Timber

/**
 * Opens a trailer in the YouTube app, falling back to the browser when it isn't installed. If
 * neither can handle it (e.g. no browser on the device), logs and does nothing rather than crash.
 */
internal fun Context.openYouTubeVideo(key: String) {
    val appIntent = Intent(Intent.ACTION_VIEW, "vnd.youtube:$key".toUri())
    val webIntent = Intent(Intent.ACTION_VIEW, "https://www.youtube.com/watch?v=$key".toUri())
    if (!tryStartActivity(appIntent) && !tryStartActivity(webIntent)) {
        Timber.tag(Constants.TAG).w("No app can open trailer %s", key)
    }
}

private fun Context.tryStartActivity(intent: Intent): Boolean = try {
    startActivity(intent)
    true
} catch (e: ActivityNotFoundException) {
    Timber.tag(Constants.TAG).d(e, "No activity for %s", intent.data)
    false
}
