package com.example.android.popularmovies2.ui.detail

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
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
import com.example.android.popularmovies2.R
import com.example.android.popularmovies2.data.model.Movie
import com.example.android.popularmovies2.data.model.Review
import com.example.android.popularmovies2.data.model.Trailer
import com.example.android.popularmovies2.ui.image.MovieImage
import com.example.android.popularmovies2.ui.image.TmdbImages
import com.example.android.popularmovies2.ui.theme.PopularMoviesTheme
import com.example.android.popularmovies2.ui.theme.TealAccent

private const val BACKDROP_ASPECT_RATIO = 16f / 9f
private const val POSTER_ASPECT_RATIO = 400f / 576f
private val PosterHeight = 185.dp
private val MaxBackdropHeight = 240.dp
private const val COLLAPSED_REVIEW_LINES = 2
private const val EXPANDED_ICON_ROTATION = 180f

/** Stateful entry point: creates this movie's [DetailViewModel] and renders [DetailScreen]. */
@Composable
fun DetailRoute(movie: Movie, onNavigateUp: () -> Unit, modifier: Modifier = Modifier) {
    // One ViewModel per back-stack entry (rememberViewModelStoreNavEntryDecorator); the movie
    // is handed over through Hilt assisted injection.
    val viewModel = hiltViewModel<DetailViewModel, DetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(movie) },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    DetailScreen(
        uiState = uiState,
        onNavigateUp = onNavigateUp,
        onToggleFavorite = viewModel::toggleFavorite,
        onTrailerClick = { trailer -> trailer.key?.let(context::openYouTubeVideo) },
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
            placeholder = R.drawable.film_poster_placeholder,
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
        Text(movie.releaseDate, style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = stringResource(R.string.rating),
            )
            Text(
                text = movie.voteAverage.toString(),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .weight(1f),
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
                                TextLinkStyles(SpanStyle(color = TealAccent)),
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
        color = TealAccent,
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
}

@Preview
@Composable
private fun DetailScreenPreview() {
    PopularMoviesTheme {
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
                isFavorite = true,
            ),
            onNavigateUp = {},
            onToggleFavorite = {},
            onTrailerClick = {},
        )
    }
}
