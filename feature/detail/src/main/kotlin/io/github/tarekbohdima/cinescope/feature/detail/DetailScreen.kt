package io.github.tarekbohdima.cinescope.feature.detail

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tarekbohdima.cinescope.core.designsystem.component.CineScopeIcons
import io.github.tarekbohdima.cinescope.core.designsystem.component.MovieImage
import io.github.tarekbohdima.cinescope.core.designsystem.component.NavigateUpButton
import io.github.tarekbohdima.cinescope.core.designsystem.component.RatingBadge
import io.github.tarekbohdima.cinescope.core.designsystem.component.TmdbImages
import io.github.tarekbohdima.cinescope.core.designsystem.component.YouTubeImages
import io.github.tarekbohdima.cinescope.core.designsystem.theme.CineScopeTheme
import io.github.tarekbohdima.cinescope.core.designsystem.theme.ScoreColors
import io.github.tarekbohdima.cinescope.core.model.CastMember
import io.github.tarekbohdima.cinescope.core.model.CrewMember
import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieDetails
import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.Rating
import io.github.tarekbohdima.cinescope.core.model.RatingSource
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import io.github.tarekbohdima.cinescope.core.model.WatchProvider
import io.github.tarekbohdima.cinescope.core.model.WatchProviders
import io.github.tarekbohdima.cinescope.core.model.tmdbRating
import timber.log.Timber

private const val POSTER_ASPECT_RATIO = 2f / 3f
private const val VIDEO_ASPECT_RATIO = 16f / 9f
private const val PARALLAX_FACTOR = 0.5f
private const val COLLAPSED_REVIEW_LINES = 3
private const val EXPANDED_ICON_ROTATION = 180f
private const val SCRIM_ALPHA = 0.45f

/** The backdrop darkens behind the status bar and top bar, down to this fraction. */
private const val TOP_SCRIM_END = 0.3f
private val BackdropHeight = 280.dp
private val PosterWidth = 112.dp
private val PosterOverlap = 72.dp
private val TrailerCardWidth = 240.dp
internal val ScreenPadding = 16.dp

/** The player's item, right after the hero. */
private const val PLAYER_INDEX = 1

/**
 * Stateful entry point: creates this movie's [DetailViewModel] and renders [DetailScreen].
 * [showNavigateUp] is false when the screen sits beside its list in a two-pane layout.
 */
@Composable
fun DetailRoute(
    movie: Movie,
    onNavigateUp: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    showNavigateUp: Boolean = true,
) {
    // One ViewModel per back-stack entry (rememberViewModelStoreNavEntryDecorator); the movie
    // is handed over through Hilt assisted injection.
    val viewModel = hiltViewModel<DetailViewModel, DetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(movie) },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val trailerLauncher = rememberTrailerLauncher()
    val uriHandler = LocalUriHandler.current
    // Which trailer plays in the app: UI state, kept across process death.
    var playingKey by rememberSaveable { mutableStateOf<String?>(null) }
    val openInYouTube = { key: String ->
        playingKey = null
        trailerLauncher.launch(key)
    }
    DetailScreen(
        uiState = uiState,
        onNavigateUp = onNavigateUp,
        onToggleFavorite = viewModel::toggleFavorite,
        onTrailerClick = { trailer -> playingKey = trailer.key },
        playingTrailer = uiState.trailers.firstOrNull { it.key == playingKey },
        onClosePlayer = { playingKey = null },
        onOpenInYouTube = { trailer -> trailer.key?.let(openInYouTube) },
        trailerPlayer = { trailer, playerModifier ->
            trailer.key?.let { key ->
                // YouTube won't play it here (e.g. embedding disabled): its app or the browser.
                YouTubeTrailerPlayer(key, onCantPlay = { openInYouTube(key) }, playerModifier)
            }
        },
        onOpenUrl = { url ->
            // No browser installed (or the URL is rejected): log instead of crashing.
            runCatching { uriHandler.openUri(url) }.onFailure { Timber.w(it, "Can't open %s", url) }
        },
        onMovieClick = onMovieClick,
        showNavigateUp = showNavigateUp,
        modifier = modifier,
    )
}

/**
 * A full-bleed backdrop hero that scrolls with parallax, then actions, ratings, the overview
 * with genres, crew and money, where to watch, cast, trailers, reviews and related movies
 * ([onMovieClick] opens one). Sections from the details call appear once it answers. The top
 * bar is transparent over the backdrop and fills in, with the title, once the hero has scrolled
 * away.
 *
 * [playingTrailer] plays under the hero in [trailerPlayer], a slot so previews and tests don't
 * need YouTube's WebView player; [onTrailerClick] asks to play one.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    uiState: DetailUiState,
    onNavigateUp: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTrailerClick: (Trailer) -> Unit,
    modifier: Modifier = Modifier,
    onOpenUrl: (String) -> Unit = {},
    onMovieClick: (Movie) -> Unit = {},
    showNavigateUp: Boolean = true,
    playingTrailer: Trailer? = null,
    onClosePlayer: () -> Unit = {},
    onOpenInYouTube: (Trailer) -> Unit = {},
    trailerPlayer: @Composable (Trailer, Modifier) -> Unit = { _, _ -> },
) {
    val listState = rememberLazyListState()
    val heroScrolledAway by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }
    Scaffold(
        modifier = modifier,
        topBar = {
            DetailTopBar(
                title = uiState.movie.originalTitle,
                showTitle = heroScrolledAway,
                onNavigateUp = onNavigateUp.takeIf { showNavigateUp },
            )
        },
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        ScrollToPlayer(listState, playingTrailer?.key, innerPadding.calculateTopPadding())
        // The hero draws behind the status bar and the transparent top bar, so no top padding.
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag(DetailTestTags.LIST),
            contentPadding = PaddingValues(
                start = innerPadding.calculateStartPadding(layoutDirection),
                end = innerPadding.calculateEndPadding(layoutDirection),
                bottom = innerPadding.calculateBottomPadding() + ScreenPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item(key = "hero", contentType = "hero") {
                Hero(uiState.movie, uiState.details?.runtimeMinutes, listState)
            }
            playingTrailer?.let { playerItem(it, onClosePlayer, onOpenInYouTube, trailerPlayer) }
            item(key = "actions", contentType = "actions") {
                ActionRow(
                    isFavorite = uiState.isFavorite,
                    onToggleFavorite = onToggleFavorite,
                    firstTrailer = uiState.trailers.firstOrNull { it.key != null },
                    onTrailerClick = onTrailerClick,
                )
            }
            if (uiState.ratings.ratings.isNotEmpty() || uiState.ratings.rottenTomatoesUrl != null) {
                item(key = "ratings", contentType = "ratings") {
                    RatingsSection(uiState.ratings, onOpenUrl)
                }
            }
            item(key = "about", contentType = "about") {
                About(uiState.movie.overview, uiState.details)
            }
            detailSections(uiState, onTrailerClick, onOpenUrl, onMovieClick)
        }
    }
}

/** The trailer playing, right under the hero (at [PLAYER_INDEX]). */
private fun LazyListScope.playerItem(
    trailer: Trailer,
    onClose: () -> Unit,
    onOpenInYouTube: (Trailer) -> Unit,
    player: @Composable (Trailer, Modifier) -> Unit,
) = item(key = "player", contentType = "player") {
    TrailerPlayerCard(
        trailer = trailer,
        onClose = onClose,
        onOpenInYouTube = { onOpenInYouTube(trailer) },
        player = player,
    )
}

/**
 * Brings the player into view when trailer [playingKey] starts: it sits right under the hero, and
 * stops just below the top bar ([topBarHeight]), which the list scrolls under. Once per start: a
 * screen rebuilt while it plays (rotation, process restore, back to the tab) keeps its scroll.
 */
@Composable
private fun ScrollToPlayer(listState: LazyListState, playingKey: String?, topBarHeight: Dp) {
    val playerTop = with(LocalDensity.current) { (topBarHeight + ScreenPadding).roundToPx() }
    var scrolledTo by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(playingKey) {
        if (playingKey != null && playingKey != scrolledTo) {
            listState.animateScrollToItem(PLAYER_INDEX, -playerTop)
        }
        scrolledTo = playingKey
    }
}

/** The sections that need the details call, each only when it has something to show. */
private fun LazyListScope.detailSections(
    uiState: DetailUiState,
    onTrailerClick: (Trailer) -> Unit,
    onOpenUrl: (String) -> Unit,
    onMovieClick: (Movie) -> Unit,
) {
    val details = uiState.details ?: return
    details.watchProviders?.let { providers ->
        item(key = "watch", contentType = "watch") { WhereToWatch(providers, onOpenUrl) }
    }
    if (details.cast.isNotEmpty()) {
        item(key = "cast", contentType = "cast") { Cast(details.cast) }
    }
    // The playable ones only, like "Play trailer" and the player.
    if (uiState.trailers.isNotEmpty()) {
        item(key = "trailers", contentType = "trailers") {
            Trailers(uiState.trailers, onTrailerClick)
        }
    }
    if (details.reviews.isNotEmpty()) {
        item(key = "reviews", contentType = "reviews") { Reviews(details.reviews) }
    }
    if (details.recommendations.isNotEmpty()) {
        item(key = "recommendations", contentType = "related") {
            RelatedMovies(
                title = stringResource(R.string.recommendations_title),
                movies = details.recommendations,
                onMovieClick = onMovieClick,
                modifier = Modifier.testTag(DetailTestTags.RECOMMENDATIONS),
            )
        }
    }
    if (details.similar.isNotEmpty()) {
        item(key = "similar", contentType = "related") {
            RelatedMovies(
                title = stringResource(R.string.similar_title),
                movies = details.similar,
                onMovieClick = onMovieClick,
                modifier = Modifier.testTag(DetailTestTags.SIMILAR),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailTopBar(title: String, showTitle: Boolean, onNavigateUp: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    TopAppBar(
        title = {
            if (showTitle) Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        navigationIcon = {
            if (onNavigateUp != null) {
                // A scrim behind the arrow keeps it readable over a bright backdrop.
                Surface(
                    shape = CircleShape,
                    color = if (showTitle) {
                        Color.Transparent
                    } else {
                        Color.Black.copy(
                            alpha = SCRIM_ALPHA,
                        )
                    },
                    contentColor = if (showTitle) colors.onSurface else Color.White,
                    modifier = Modifier.padding(start = 4.dp),
                ) {
                    NavigateUpButton(onNavigateUp)
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = if (showTitle) colors.surfaceContainer else Color.Transparent,
        ),
    )
}

/** The backdrop (with parallax), fading into the background, with the poster and title on it. */
@Composable
private fun Hero(movie: Movie, runtimeMinutes: Int?, listState: LazyListState) {
    val background = MaterialTheme.colorScheme.background
    Box(Modifier.fillMaxWidth()) {
        MovieImage(
            url = TmdbImages.heroBackdropUrl(movie.backdropPath),
            contentDescription = stringResource(R.string.backdrop),
            modifier = Modifier
                .fillMaxWidth()
                .height(BackdropHeight)
                .graphicsLayer {
                    // Parallax: the backdrop scrolls at half speed while the hero is on screen.
                    // Read in the draw phase, so scrolling doesn't recompose.
                    if (listState.firstVisibleItemIndex == 0) {
                        translationY = listState.firstVisibleItemScrollOffset * PARALLAX_FACTOR
                    }
                },
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(BackdropHeight)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = SCRIM_ALPHA),
                        TOP_SCRIM_END to Color.Transparent,
                        1f to background,
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .padding(top = BackdropHeight - PosterOverlap)
                .padding(horizontal = ScreenPadding),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Card(
                shape = MaterialTheme.shapes.medium,
                elevation = CardDefaults.cardElevation(8.dp),
            ) {
                MovieImage(
                    url = TmdbImages.cardPosterUrl(movie.posterPath),
                    contentDescription = stringResource(R.string.description_movie_poster),
                    modifier = Modifier
                        .width(PosterWidth)
                        .aspectRatio(POSTER_ASPECT_RATIO),
                )
            }
            TitleBlock(movie, runtimeMinutes, Modifier.weight(1f))
        }
    }
}

@Composable
private fun TitleBlock(movie: Movie, runtimeMinutes: Int?, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = movie.originalTitle,
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val facts = listOfNotNull(
                movie.releaseDate.takeIf { it.isNotBlank() },
                runtimeMinutes?.let { runtimeText(it) },
            )
            if (facts.isNotEmpty()) {
                Text(
                    text = facts.joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag(DetailTestTags.RELEASE_AND_RUNTIME),
                )
            }
            movie.tmdbRating()?.let { RatingBadge(it.value.substringBefore("/"), it.score) }
        }
    }
}

@Composable
private fun runtimeText(totalMinutes: Int): String {
    val runtime = runtimeOf(totalMinutes)
    return if (runtime.hours > 0) {
        stringResource(R.string.runtime_hours_minutes, runtime.hours, runtime.minutes)
    } else {
        stringResource(R.string.runtime_minutes, runtime.minutes)
    }
}

@Composable
private fun ActionRow(
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    firstTrailer: Trailer?,
    onTrailerClick: (Trailer) -> Unit,
) {
    Row(
        modifier = Modifier.padding(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (firstTrailer != null) {
            Button(
                onClick = { onTrailerClick(firstTrailer) },
                modifier = Modifier.testTag(DetailTestTags.PLAY_TRAILER),
            ) {
                Icon(painterResource(R.drawable.ic_play_arrow), contentDescription = null)
                Text(stringResource(R.string.play_trailer), Modifier.padding(start = 8.dp))
            }
        }
        FilledTonalIconToggleButton(
            checked = isFavorite,
            onCheckedChange = { onToggleFavorite() },
            modifier = Modifier.testTag(DetailTestTags.FAVORITE),
        ) {
            Icon(
                painter = painterResource(
                    if (isFavorite) CineScopeIcons.Favorite else CineScopeIcons.FavoriteBorder,
                ),
                contentDescription = stringResource(
                    if (isFavorite) R.string.remove_from_favorites else R.string.add_to_favorites,
                ),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/**
 * One card per source, then a link to Rotten Tomatoes when OMDb only gave its page (it no longer
 * returns Tomatometer scores), then the OMDb attribution its terms ask for.
 */
@Composable
private fun RatingsSection(ratings: MovieRatings, onOpenUrl: (String) -> Unit) {
    Column {
        SectionTitle(stringResource(R.string.ratings_title))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding, vertical = 8.dp),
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
                modifier = Modifier.padding(horizontal = ScreenPadding),
            )
        }
    }
}

@Composable
private fun RatingCard(rating: Rating) {
    OutlinedCard(Modifier.testTag(DetailTestTags.ratingCard(rating.source))) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = rating.value,
                style = MaterialTheme.typography.titleLarge,
                color = ScoreColors.forScore(rating.score),
            )
            Text(
                text = stringResource(rating.source.label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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

/** The trailer playing in the app, with a way out to YouTube and a close button. */
@Composable
private fun TrailerPlayerCard(
    trailer: Trailer,
    onClose: () -> Unit,
    onOpenInYouTube: () -> Unit,
    player: @Composable (Trailer, Modifier) -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = ScreenPadding)
            .testTag(DetailTestTags.PLAYER),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(VIDEO_ASPECT_RATIO)
                .clip(MaterialTheme.shapes.medium)
                .background(Color.Black),
        ) {
            // Keyed by video: another trailer gets a fresh player.
            key(trailer.key) { player(trailer, Modifier.fillMaxSize()) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = trailer.name.orEmpty(),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = onOpenInYouTube,
                modifier = Modifier.testTag(DetailTestTags.OPEN_IN_YOUTUBE),
            ) {
                Text(stringResource(R.string.open_in_youtube))
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag(DetailTestTags.CLOSE_PLAYER),
            ) {
                Icon(
                    painter = painterResource(CineScopeIcons.Close),
                    contentDescription = stringResource(R.string.close_player),
                )
            }
        }
    }
}

/** Trailer thumbnails in a row; tapping one plays it. */
@Composable
private fun Trailers(trailers: List<Trailer>, onTrailerClick: (Trailer) -> Unit) {
    Column {
        SectionTitle(stringResource(R.string.trailers_title))
        LazyRow(
            contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(trailers) { trailer ->
                TrailerCard(trailer = trailer, onClick = { onTrailerClick(trailer) })
            }
        }
    }
}

@Composable
private fun TrailerCard(trailer: Trailer, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(TrailerCardWidth)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            MovieImage(
                url = trailer.key?.let(YouTubeImages::thumbnailUrl),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(VIDEO_ASPECT_RATIO)
                    .clip(MaterialTheme.shapes.medium),
            )
            Surface(shape = CircleShape, color = Color.Black.copy(alpha = SCRIM_ALPHA)) {
                Icon(
                    painter = painterResource(R.drawable.ic_play_arrow),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(32.dp),
                )
            }
        }
        Text(
            text = trailer.name.orEmpty(),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun Reviews(reviews: List<Review>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(stringResource(R.string.reviews_title))
        reviews.forEach { ReviewCard(it) }
    }
}

@Composable
internal fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(horizontal = ScreenPadding),
    )
}

/** Review text collapsed to a few lines; tap the card to expand. */
@Composable
private fun ReviewCard(review: Review) {
    var expanded by rememberSaveable(review.commentId) { mutableStateOf(false) }
    Card(
        onClick = { expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(
            Modifier
                .padding(16.dp)
                .animateContentSize(),
        ) {
            review.author?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    fontStyle = FontStyle.Italic,
                )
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
            review.reviewUrl?.let { ReviewLink(it) }
        }
    }
}

@Composable
private fun ReviewLink(url: String) {
    Text(
        text = buildAnnotatedString {
            withLink(
                LinkAnnotation.Url(
                    url,
                    TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary)),
                ),
            ) { append(url) }
        },
        style = MaterialTheme.typography.bodySmall,
    )
}

object DetailTestTags {
    const val LIST = "detail_list"
    const val FAVORITE = "favorite_toggle"
    const val PLAY_TRAILER = "play_trailer"
    const val REVIEW_TEXT = "review_text"
    const val ROTTEN_TOMATOES_LINK = "rotten_tomatoes_link"
    const val RELEASE_AND_RUNTIME = "release_and_runtime"
    const val PLAYER = "trailer_player"
    const val OPEN_IN_YOUTUBE = "open_in_youtube"
    const val CLOSE_PLAYER = "close_player"
    const val TAGLINE = "tagline"
    const val GENRES = "genres"
    const val CREW = "crew"
    const val FACT = "fact"
    const val WHERE_TO_WATCH = "where_to_watch"
    const val WATCH_LINK = "watch_link"
    const val CAST = "cast"
    const val RECOMMENDATIONS = "recommendations"
    const val SIMILAR = "similar"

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
                details = MovieDetails(
                    movieId = 1,
                    tagline = "Everything ends here.",
                    runtimeMinutes = 158,
                    genres = listOf(Genre(28, "Action"), Genre(878, "Science Fiction")),
                    budget = 300_000_000,
                    crew = listOf(
                        CrewMember(1, "Anthony Russo", "Director"),
                        CrewMember(2, "Stephen McFeely", "Screenplay"),
                    ),
                    cast = List(4) { CastMember(it, "Actor $it", "Hero $it") },
                    watchProviders = WatchProviders(
                        link = "https://www.themoviedb.org/movie/1/watch",
                        stream = listOf(WatchProvider(8, "Netflix")),
                        rent = listOf(WatchProvider(10, "Amazon Video")),
                    ),
                    reviews = listOf(
                        Review(
                            author = "Critic",
                            content = "A long review. ".repeat(20),
                            commentId = "r1",
                        ),
                    ),
                    trailers = listOf(
                        Trailer(trailerId = "t1", key = "8hP9D6kZseM", name = "Final Trailer"),
                    ),
                ),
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
