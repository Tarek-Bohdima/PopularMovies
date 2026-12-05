package io.github.tarekbohdima.cinescope.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.github.tarekbohdima.cinescope.core.designsystem.R

/**
 * The only place the app touches Coil: every network image goes through this composable, so
 * swapping the image library means changing this file alone. Shows the film-poster placeholder
 * while loading, on error and for missing images unless [placeholder] says otherwise.
 */
@Composable
fun MovieImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    @DrawableRes placeholder: Int? = R.drawable.film_poster_placeholder,
) {
    val placeholderPainter = placeholder?.let { painterResource(it) }
    AsyncImage(
        model = ImageRequest.Builder(LocalPlatformContext.current)
            .data(url)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        modifier = modifier,
        placeholder = placeholderPainter,
        error = placeholderPainter,
        fallback = placeholderPainter,
        contentScale = contentScale,
    )
}

/** TMDb image CDN URLs. Paths from the API start with "/"; empty paths mean "no image". */
object TmdbImages {
    private const val BASE_URL = "https://image.tmdb.org/t/p"

    fun posterUrl(path: String): String? = url("w185", path)

    /** A larger poster for cards in grids and rows. */
    fun cardPosterUrl(path: String): String? = url("w342", path)

    fun backdropUrl(path: String): String? = url("w500", path)

    /** A wide backdrop for the home hero carousel and the detail header. */
    fun heroBackdropUrl(path: String): String? = url("w780", path)

    /** A cast member's headshot. */
    fun profileUrl(path: String): String? = url("w185", path)

    /** A streaming service's or store's logo. */
    fun logoUrl(path: String): String? = url("w92", path)

    private fun url(size: String, path: String): String? =
        path.takeIf { it.isNotBlank() }?.let { "$BASE_URL/$size/${it.removePrefix("/")}" }
}

/** YouTube thumbnails for trailer cards (public, keyless image host). */
object YouTubeImages {
    fun thumbnailUrl(videoKey: String): String =
        "https://img.youtube.com/vi/$videoKey/hqdefault.jpg"
}
