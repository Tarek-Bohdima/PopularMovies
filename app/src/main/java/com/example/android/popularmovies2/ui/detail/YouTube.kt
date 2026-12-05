package com.example.android.popularmovies2.ui.detail

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.example.android.popularmovies2.Constants
import timber.log.Timber

/** Opens a trailer in the YouTube app, falling back to the browser when it isn't installed. */
internal fun Context.openYouTubeVideo(key: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, "vnd.youtube:$key".toUri()))
    } catch (e: ActivityNotFoundException) {
        Timber.tag(Constants.TAG).d(e, "No YouTube app; opening trailer in the browser")
        startActivity(Intent(Intent.ACTION_VIEW, "https://www.youtube.com/watch?v=$key".toUri()))
    }
}
