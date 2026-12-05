package com.example.android.popularmovies2.feature.detail

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import timber.log.Timber

/** Plays a trailer. The screen depends on this, not on Intents (swap it in tests or previews). */
fun interface TrailerLauncher {
    fun launch(youTubeKey: String)
}

/**
 * Tries each handler in order — the YouTube app, then the browser — and stops at the first that
 * works (chain of responsibility). If none can open it (e.g. no browser), logs instead of crashing.
 */
internal class IntentTrailerLauncher(private val context: Context) : TrailerLauncher {
    override fun launch(youTubeKey: String) {
        val handlers = listOf(
            "vnd.youtube:$youTubeKey",
            "https://www.youtube.com/watch?v=$youTubeKey",
        ).map { Intent(Intent.ACTION_VIEW, it.toUri()) }
        if (handlers.none(::tryStart)) Timber.w("No app can open trailer %s", youTubeKey)
    }

    private fun tryStart(intent: Intent): Boolean = try {
        context.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        Timber.d(e, "No activity for %s", intent.data)
        false
    }
}

@Composable
internal fun rememberTrailerLauncher(): TrailerLauncher {
    val context = LocalContext.current
    return remember(context) { IntentTrailerLauncher(context) }
}
