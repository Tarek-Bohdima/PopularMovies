package io.github.tarekbohdima.cinescope.feature.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.tarekbohdima.cinescope.core.designsystem.component.MovieCard
import io.github.tarekbohdima.cinescope.core.designsystem.component.MovieImage
import io.github.tarekbohdima.cinescope.core.designsystem.component.TmdbImages
import io.github.tarekbohdima.cinescope.core.model.CastMember
import io.github.tarekbohdima.cinescope.core.model.CrewMember
import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieDetails
import io.github.tarekbohdima.cinescope.core.model.WatchProvider
import io.github.tarekbohdima.cinescope.core.model.WatchProviders

// The sections that come from the details call (#61): about, where to watch, cast, related.

private const val DIRECTOR = "Director"
private val CastCardWidth = 96.dp
private val CastPhotoSize = 80.dp
private val ProviderLogoSize = 48.dp
private val RelatedCardWidth = 128.dp

/** Tagline, overview, genres, the people behind it, and the money. */
@Composable
internal fun About(overview: String, details: MovieDetails?) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(R.string.overview))
        details?.tagline?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.titleMedium,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(horizontal = ScreenPadding)
                    .testTag(DetailTestTags.TAGLINE),
            )
        }
        Text(
            text = overview,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = ScreenPadding),
        )
        if (details != null) {
            if (details.genres.isNotEmpty()) GenreChips(details.genres)
            CrewLines(details.crew)
            MoneyFacts(budget = details.budget, revenue = details.revenue)
        }
    }
}

@Composable
private fun GenreChips(genres: List<Genre>) {
    FlowRow(
        modifier = Modifier
            .padding(horizontal = ScreenPadding)
            .testTag(DetailTestTags.GENRES),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Labels, not buttons: a genre isn't something to tap here.
        genres.forEach { genre ->
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.padding(vertical = 4.dp),
            ) {
                Text(
                    text = genre.name,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

/** "Directed by …" and "Written by …", each only when TMDb names someone. */
@Composable
private fun CrewLines(crew: List<CrewMember>) {
    val (directors, writers) = crew.partition { it.job == DIRECTOR }
    val lines = listOfNotNull(
        directors.names()?.let { stringResource(R.string.directed_by, it) },
        writers.names()?.let { stringResource(R.string.written_by, it) },
    )
    lines.forEach {
        Text(
            text = it,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(horizontal = ScreenPadding)
                .testTag(DetailTestTags.CREW),
        )
    }
}

private fun List<CrewMember>.names(): String? = takeIf { it.isNotEmpty() }?.joinToString { it.name }

@Composable
private fun MoneyFacts(budget: Long?, revenue: Long?) {
    if (budget == null && revenue == null) return
    Row(
        modifier = Modifier.padding(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        budget?.let { Fact(stringResource(R.string.budget), formatUsd(it)) }
        revenue?.let { Fact(stringResource(R.string.revenue), formatUsd(it)) }
    }
}

@Composable
private fun Fact(label: String, value: String) {
    Column(Modifier.testTag(DetailTestTags.FACT)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.titleMedium)
    }
}

/**
 * Logos of the services that stream, rent or sell the movie in the user's region, a link to all
 * the options on TMDb, and the JustWatch credit that TMDb's terms require with this data.
 */
@Composable
internal fun WhereToWatch(providers: WatchProviders, onOpenUrl: (String) -> Unit) {
    Column(
        modifier = Modifier.testTag(DetailTestTags.WHERE_TO_WATCH),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionTitle(stringResource(R.string.where_to_watch_title))
        ProviderRow(R.string.watch_stream, providers.stream)
        ProviderRow(R.string.watch_free, providers.free)
        ProviderRow(R.string.watch_rent, providers.rent)
        ProviderRow(R.string.watch_buy, providers.buy)
        Row(
            modifier = Modifier.padding(start = ScreenPadding, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.watch_attribution),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            providers.link?.let { link ->
                TextButton(
                    onClick = { onOpenUrl(link) },
                    modifier = Modifier.testTag(DetailTestTags.WATCH_LINK),
                ) {
                    Text(stringResource(R.string.watch_all_options))
                    Icon(
                        painter = painterResource(R.drawable.ic_open_in_new),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProviderRow(label: Int, providers: List<WatchProvider>) {
    if (providers.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = ScreenPadding),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = ScreenPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(providers, key = { it.id }) { provider ->
                MovieImage(
                    url = provider.logoPath?.let(TmdbImages::logoUrl),
                    contentDescription = provider.name,
                    placeholder = null,
                    modifier = Modifier
                        .size(ProviderLogoSize)
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                )
            }
        }
    }
}

/** Headshots of the cast in billing order, with their parts. */
@Composable
internal fun Cast(cast: List<CastMember>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(R.string.cast_title))
        LazyRow(
            modifier = Modifier.testTag(DetailTestTags.CAST),
            contentPadding = PaddingValues(horizontal = ScreenPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(cast, key = { it.id }) { CastCard(it) }
        }
    }
}

@Composable
private fun CastCard(member: CastMember) {
    Column(
        modifier = Modifier.width(CastCardWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(CastPhotoSize)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            // A silhouette shows until the photo loads, and stays when there is none.
            Icon(
                painter = painterResource(R.drawable.ic_person),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp),
            )
            MovieImage(
                url = member.profilePath?.let(TmdbImages::profileUrl),
                contentDescription = null,
                placeholder = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Text(
            text = member.name,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
        member.character?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** "More like this" or "Similar movies": a row of cards that open the movie. */
@Composable
internal fun RelatedMovies(
    title: String,
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(title)
        LazyRow(
            contentPadding = PaddingValues(horizontal = ScreenPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(movies, key = { it.movieId }) { movie ->
                MovieCard(movie = movie, onClick = {
                    onMovieClick(movie)
                }, width = RelatedCardWidth)
            }
        }
    }
}
