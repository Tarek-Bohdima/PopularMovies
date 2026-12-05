package io.github.tarekbohdima.cinescope.feature.detail

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tarekbohdima.cinescope.core.designsystem.component.MovieImage
import io.github.tarekbohdima.cinescope.core.designsystem.component.TmdbImages
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.Rating
import io.github.tarekbohdima.cinescope.core.model.RatingSource
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import timber.log.Timber

private const val BACKDROP_ASPECT_RATIO = 16f / 9f
private const val POSTER_ASPECT_RATIO = 400f / 576f
private val PosterHeight = 185.dp
private val MaxBackdropHeight = 240.dp
private const val COLLAPSED_REVIEW_LINES = 2
private const val EXPANDED_ICON_ROTATION = 180f
private const val HIGH_SCORE = 70
private const val MIXED_SCORE = 50
private val HighScoreColor = Color(0xFF66BB6A)
private val MixedScoreColor = Color(0xFFFFCA28)
private val LowScoreColor = Color(0xFFEF5350)

/** Stateful entry point: creates this movie's [DetailViewModel] and renders [DetailScreen]. */
@Composable
fun DetailRoute(movie: Movie, onNavigateUp: () -> Unit, modifier: Modifier = Modifier) {
    // One ViewModel per back-stack entry (rememberViewModelStoreNavEntryDecorator); the movie
    // is handed over through Hilt assisted injection.
    val viewModel = hiltViewModel<DetailViewModel, DetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(movie) },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val trailerLauncher = rememberTrailerLauncher()
    val uriHandler = LocalUriHandler.current
    DetailScreen(
        uiState = uiState,
        onNavigateUp = onNavigateUp,
        onToggleFavorite = viewModel::toggleFavorite,
        onTrailerClick = { trailer -> trailer.key?.let(trailerLauncher::launch) },
        onOpenUrl = { url ->
            // No browser installed (or the URL is rejected): log instead of crashing.
            runCatching { uriHandler.openUri(url) }.onFailure { Timber.w(it, "Can't open %s", url) }
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    uiState: DetailUiState,
    onNavigateUp: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTrailerClick: (Trailer) -> Unit,
    modifier: Modifier = Modifier,
    onOpenUrl: (String) -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        topBar = { DetailTopBar(title = uiState.movie.originalTitle, onNavigateUp = onNavigateUp) },
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .testTag(DetailTestTags.LIST),
            contentPadding = PaddingValues(
                start = innerPadding.calculateStartPadding(layoutDirection),
                end = innerPadding.calculateEndPadding(layoutDirection),
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
            ),
        ) {
            item(key = "header") {
                Header(
                    movie = uiState.movie,
                    isFavorite = uiState.isFavorite,
                    onToggleFavorite = onToggleFavorite,
                )
            }
            if (uiState.ratings.ratings.isNotEmpty() || uiState.ratings.rottenTomatoesUrl != null) {
                item(key = "ratings") { RatingsSection(uiState.ratings, onOpenUrl) }
            }
            item(key = "overview") { Overview(uiState.movie.overview) }
            if (uiState.reviews.isNotEmpty()) {
                item(key = "reviews_title") { SectionTitle(stringResource(R.string.reviews_title)) }
                items(uiState.reviews) { review ->
                    ReviewCard(review)
                }
            }
            if (uiState.trailers.isNotEmpty()) {
                item(key = "trailers_divider") {
                    HorizontalDivider(Modifier.padding(horizontal = 8.dp, vertical = 8.dp))
                }
                item(key = "trailers_title") {
                    SectionTitle(stringResource(R.string.trailers_title))
                }
                items(uiState.trailers) { trailer ->
                    TrailerRow(trailer = trailer, onClick = { onTrailerClick(trailer) })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailTopBar(title: String, onNavigateUp: () -> Unit) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            IconButton(onClick = onNavigateUp) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.navigate_up),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
        ),
    )
}

/** Backdrop with the poster straddling its bottom edge; title, date, rating and favorite beside it. */
@Composable
private fun Header(movie: Movie, isFavorite: Boolean, onToggleFavorite: () -> Unit) {
    Box(Modifier.fillMaxWidth()) {
        Column {
            // 16:9 at full width, capped so landscape still shows the poster and title row.
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                MovieImage(
                    url = TmdbImages.backdropUrl(movie.backdropPath),
                    contentDescription = stringResource(R.string.backdrop),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(minOf(maxWidth / BACKDROP_ASPECT_RATIO, MaxBackdropHeight)),
                )
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = PosterHeight / 2),
            ) {
                Spacer(Modifier.width(PosterHeight * POSTER_ASPECT_RATIO + 16.dp))
                TitleBlock(
                    movie = movie,
                    isFavorite = isFavorite,
                    onToggleFavorite = onToggleFavorite,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        MovieImage(
            url = TmdbImages.posterUrl(movie.posterPath),
            contentDescription = stringResource(R.string.description_movie_poster),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 8.dp)
                .height(PosterHeight)
                .aspectRatio(POSTER_ASPECT_RATIO),
        )
    }
}

@Composable
private fun TitleBlock(
    movie: Movie,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .heightIn(min = PosterHeight / 2)
            .padding(end = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = movie.originalTitle,
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = movie.releaseDate,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            FavoriteButton(isFavorite = isFavorite, onToggle = onToggleFavorite)
        }
    }
}

@Composable
private fun FavoriteButton(isFavorite: Boolean, onToggle: () -> Unit) {
    IconToggleButton(
        checked = isFavorite,
        onCheckedChange = { onToggle() },
        modifier = Modifier.testTag(DetailTestTags.FAVORITE),
    ) {
        // Image (not Icon) keeps the drawables' own red tint.
        Image(
            painter = painterResource(
                if (isFavorite) R.drawable.ic_favorite_full else R.drawable.ic_favorite_empty,
            ),
            contentDescription = stringResource(R.string.like_unlike),
        )
    }
}

/**
 * One card per source, then a link to Rotten Tomatoes when OMDb only gave its page (it no longer
 * returns Tomatometer scores), then the OMDb attribution its terms ask for.
 */
@Composable
private fun RatingsSection(ratings: MovieRatings, onOpenUrl: (String) -> Unit) {
    Column(Modifier.padding(start = 8.dp, end = 8.dp, top = 32.dp)) {
        Text(
            text = stringResource(R.string.ratings_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ratings.ratings.forEach { RatingCard(it) }
            val rottenTomatoesUrl = ratings.rottenTomatoesUrl
            if (rottenTomatoesUrl != null &&
                ratings.ratings.none { it.source == RatingSource.ROTTEN_TOMATOES }
            ) {
                AssistChip(
                    onClick = { onOpenUrl(rottenTomatoesUrl) },
                    label = { Text(stringResource(R.string.rotten_tomatoes_link)) },
                    trailingIcon = {
                        Icon(painterResource(R.drawable.ic_open_in_new), contentDescription = null)
                    },
                    modifier = Modifier.testTag(DetailTestTags.ROTTEN_TOMATOES_LINK),
                )
            }
        }
        if (ratings.ratings.any { it.source != RatingSource.TMDB } ||
            ratings.rottenTomatoesUrl != null
        ) {
            Text(
                text = stringResource(R.string.ratings_attribution),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun RatingCard(rating: Rating) {
    OutlinedCard(Modifier.testTag(DetailTestTags.ratingCard(rating.source))) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(rating.source.label),
                style = MaterialTheme.typography.labelMedium,
            )
            Text(
                text = rating.value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = scoreColor(rating.score),
            )
        }
    }
}

private val RatingSource.label: Int
    get() = when (this) {
        RatingSource.IMDB -> R.string.rating_source_imdb
        RatingSource.ROTTEN_TOMATOES -> R.string.rating_source_rotten_tomatoes
        RatingSource.METACRITIC -> R.string.rating_source_metacritic
        RatingSource.TMDB -> R.string.rating_source_tmdb
    }

private fun scoreColor(score: Int): Color = when {
    score >= HIGH_SCORE -> HighScoreColor
    score >= MIXED_SCORE -> MixedScoreColor
    else -> LowScoreColor
}

@Composable
private fun Overview(overview: String) {
    Column(Modifier.padding(start = 8.dp, end = 8.dp, top = 32.dp, bottom = 8.dp)) {
        Text(
            text = stringResource(R.string.overview),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = overview,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 16.dp),
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(start = 8.dp, top = 16.dp, bottom = 4.dp),
    )
}

/** Review text collapsed to two lines; tap the card to expand (replaces expandableTextView). */
@Composable
private fun ReviewCard(review: Review) {
    var expanded by rememberSaveable(review.commentId) { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            Modifier
                .padding(8.dp)
                .animateContentSize(),
        ) {
            review.author?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
            }
            Text(
                text = review.content.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = if (expanded) Int.MAX_VALUE else COLLAPSED_REVIEW_LINES,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .testTag(DetailTestTags.REVIEW_TEXT),
            )
            Icon(
                painter = painterResource(R.drawable.ic_expand_more),
                contentDescription = stringResource(
                    if (expanded) R.string.collapse_review else R.string.expand_review,
                ),
                modifier = Modifier
                    .align(Alignment.End)
                    .size(24.dp)
                    .rotate(if (expanded) EXPANDED_ICON_ROTATION else 0f),
            )
            review.reviewUrl?.let { url ->
                Text(
                    text = buildAnnotatedString {
                        withLink(
                            LinkAnnotation.Url(
                                url,
                                TextLinkStyles(
                                    SpanStyle(color = MaterialTheme.colorScheme.primary),
                                ),
                            ),
                        ) { append(url) }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun TrailerRow(trailer: Trailer, onClick: () -> Unit) {
    Text(
        text = trailer.name.orEmpty(),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    )
}

object DetailTestTags {
    const val LIST = "detail_list"
    const val FAVORITE = "favorite_toggle"
    const val REVIEW_TEXT = "review_text"
    const val ROTTEN_TOMATOES_LINK = "rotten_tomatoes_link"

    fun ratingCard(source: RatingSource) = "rating_${source.name}"
}

@Preview
@Composable
private fun DetailScreenPreview() {
    CineScopeTheme {
        DetailScreen(
            uiState = DetailUiState(
                movie = Movie(
                    movieId = 1,
                    originalTitle = "Avengers: Doomsday",
                    posterPath = "",
                    backdropPath = "",
                    overview = "Beloved heroes from three distinct universes collide.",
                    voteAverage = 7.6,
                    releaseDate = "2026-12-16",
                ),
                reviews = listOf(
                    Review(
                        author = "Critic",
                        content = "A long review. ".repeat(20),
                        commentId = "r1",
                    ),
                ),
                trailers = listOf(Trailer(trailerId = "t1", key = "k", name = "Final Trailer")),
                ratings = MovieRatings(
                    ratings = listOf(
                        Rating(RatingSource.IMDB, "8.1/10", 81),
                        Rating(RatingSource.METACRITIC, "58/100", 58),
                        Rating(RatingSource.TMDB, "7.6/10", 76),
                    ),
                    rottenTomatoesUrl = "https://www.rottentomatoes.com/m/example",
                ),
                isFavorite = true,
            ),
            onNavigateUp = {},
            onToggleFavorite = {},
            onTrailerClick = {},
        )
    }
}
