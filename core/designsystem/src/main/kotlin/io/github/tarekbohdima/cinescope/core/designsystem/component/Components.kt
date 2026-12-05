package io.github.tarekbohdima.cinescope.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.tarekbohdima.cinescope.core.designsystem.R
import io.github.tarekbohdima.cinescope.core.designsystem.theme.ScoreColors
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.tmdbRating

private const val POSTER_ASPECT_RATIO = 2f / 3f
private val HeroHeight = 220.dp

/** The hero's title scrim starts this far down the image and ends this dark. */
private const val HERO_SCRIM_START = 0.45f
private const val HERO_SCRIM_ALPHA = 0.85f
private val HeroPreferredWidth = 320.dp

/** Test tags shared by screens that use these components (also read by the baseline profile). */
object DesignSystemTestTags {
    const val MOVIE_CARD = "movie_card"
    const val HERO_CAROUSEL = "hero_carousel"
}

/** A small pill with a star and a score, colored by how good the score is. */
@Composable
fun RatingBadge(value: String, score: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.tmdb_score, value)
    Surface(
        modifier = modifier.semantics { contentDescription = description },
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.9f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = null,
                tint = ScoreColors.forScore(score),
                modifier = Modifier.size(14.dp),
            )
            Text(text = value, style = MaterialTheme.typography.labelMedium)
        }
    }
}

/**
 * A movie poster card with its TMDb score and title, for rows and grids. Give it a [width] in a
 * row; in a grid let the cell size it.
 */
@Composable
fun MovieCard(
    movie: Movie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = Dp.Unspecified,
) {
    Column(
        modifier = modifier
            .then(if (width != Dp.Unspecified) Modifier.width(width) else Modifier)
            .testTag(DesignSystemTestTags.MOVIE_CARD),
    ) {
        Card(
            onClick = onClick,
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
        ) {
            Box {
                MovieImage(
                    url = TmdbImages.cardPosterUrl(movie.posterPath),
                    contentDescription = movie.originalTitle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(POSTER_ASPECT_RATIO),
                )
                movie.tmdbRating()?.let { rating ->
                    RatingBadge(
                        value = rating.value.substringBefore("/"),
                        score = rating.score,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                    )
                }
            }
        }
        Text(
            text = movie.originalTitle,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp, start = 2.dp, end = 2.dp),
        )
    }
}

/** A section title with an optional "See all" action. */
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, onSeeAll: (() -> Unit)? = null) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
        )
        if (onSeeAll != null) {
            TextButton(onClick = onSeeAll) { Text(stringResource(R.string.see_all)) }
        }
    }
}

/**
 * The home screen's featured movies: a Material 3 multi-browse carousel of backdrops with the
 * title and score on a scrim.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeroCarousel(
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
) {
    HorizontalMultiBrowseCarousel(
        state = rememberCarouselState { movies.size },
        preferredItemWidth = HeroPreferredWidth,
        itemSpacing = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(HeroHeight)
            .testTag(DesignSystemTestTags.HERO_CAROUSEL),
    ) { index ->
        val movie = movies[index]
        Card(
            onClick = { onMovieClick(movie) },
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier
                .fillMaxSize()
                .maskClip(MaterialTheme.shapes.extraLarge),
        ) {
            Box(Modifier.fillMaxSize()) {
                MovieImage(
                    url = TmdbImages.heroBackdropUrl(movie.backdropPath),
                    contentDescription = movie.originalTitle,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                HERO_SCRIM_START to Color.Transparent,
                                1f to Color.Black.copy(alpha = HERO_SCRIM_ALPHA),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    movie.tmdbRating()?.let { rating ->
                        RatingBadge(rating.value.substringBefore("/"), rating.score)
                    }
                    Text(
                        text = movie.originalTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** A centered icon, message and optional action: offline, empty and error states. */
@Composable
fun MessageState(
    @DrawableRes icon: Int,
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        if (body != null) {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        if (actionLabel != null && onAction != null) {
            Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}

/** Icons other modules may use in [MessageState]. */
object CineScopeIcons {
    @DrawableRes val Offline: Int = R.drawable.ic_cloud_off

    @DrawableRes val Movie: Int = R.drawable.ic_movie

    @DrawableRes val Star: Int = R.drawable.ic_star

    @DrawableRes val ArrowBack: Int = R.drawable.ic_arrow_back

    @DrawableRes val Favorite: Int = R.drawable.ic_favorite_full

    @DrawableRes val FavoriteBorder: Int = R.drawable.ic_favorite_empty

    @DrawableRes val Search: Int = R.drawable.ic_search

    @DrawableRes val Close: Int = R.drawable.ic_close

    @DrawableRes val MoreVert: Int = R.drawable.ic_more_vert

    /** Not on the watchlist. */
    @DrawableRes val BookmarkBorder: Int = R.drawable.ic_bookmark_border

    /** On the watchlist, to watch. */
    @DrawableRes val Bookmark: Int = R.drawable.ic_bookmark

    /** On the watchlist, watched. */
    @DrawableRes val Watched: Int = R.drawable.ic_check_circle

    @DrawableRes val Sort: Int = R.drawable.ic_sort

    @DrawableRes val Share: Int = R.drawable.ic_share
}

/** The top bar's "up" arrow. */
@Composable
fun NavigateUpButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_back),
            contentDescription = stringResource(R.string.navigate_up),
        )
    }
}

/** The "Try again" label for [MessageState] actions. */
@Composable
fun retryLabel(): String = stringResource(R.string.retry)
