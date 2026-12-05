package io.github.tarekbohdima.cinescope.feature.detail

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import io.github.tarekbohdima.cinescope.core.model.Movie
import timber.log.Timber

/** Shares a movie. The screen depends on this, not on Intents (Strategy: swap it in tests). */
fun interface MovieSharer {
    fun share(movie: Movie)
}

/** The movie's public page on TMDb, which is what a share links to. */
internal fun tmdbMovieUrl(movieId: Int): String = "https://www.themoviedb.org/movie/$movieId"

/** The system share sheet, with the title and the movie's TMDb page as plain text. */
internal class IntentMovieSharer(private val context: Context) : MovieSharer {
    override fun share(movie: Movie) {
        val text = context.getString(
            R.string.share_text,
            movie.originalTitle,
            tmdbMovieUrl(movie.movieId),
        )
        val send = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, text)
            .putExtra(Intent.EXTRA_TITLE, movie.originalTitle)
        try {
            context.startActivity(Intent.createChooser(send, null))
        } catch (e: ActivityNotFoundException) {
            Timber.w(e, "Nothing can share movie %d", movie.movieId)
        }
    }
}

@Composable
internal fun rememberMovieSharer(): MovieSharer {
    val context = LocalContext.current
    return remember(context) { IntentMovieSharer(context) }
}
