package io.github.tarekbohdima.cinescope.feature.detail

import io.github.tarekbohdima.cinescope.core.data.FavoritesRepository
import io.github.tarekbohdima.cinescope.core.data.MovieRepository
import io.github.tarekbohdima.cinescope.core.data.RatingsRepository
import io.github.tarekbohdima.cinescope.core.data.WatchlistRepository
import io.github.tarekbohdima.cinescope.core.model.MovieDetails
import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.Rating
import io.github.tarekbohdima.cinescope.core.model.RatingSource
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import io.github.tarekbohdima.cinescope.core.model.WatchStatus
import io.github.tarekbohdima.cinescope.core.testing.MainDispatcherRule
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val movieRepository = mock<MovieRepository>()
    private val favoritesRepository = mock<FavoritesRepository>()
    private val ratingsRepository = mock<RatingsRepository>()
    private val watchlistRepository = mock<WatchlistRepository>()
    private val watchStatus = MutableStateFlow<WatchStatus?>(null)
    private val seedMovie = sampleMovie(42)
    private val movieId = seedMovie.movieId
    private val isFavorite = MutableStateFlow(false)
    private val details = MovieDetails(
        movieId = 42,
        imdbId = "tt42",
        reviews = listOf(Review(commentId = "a"), Review(commentId = "b")),
        trailers = listOf(Trailer(trailerId = "t", key = "8hP9D6kZseM", site = "YouTube")),
    )

    @Before
    fun setUp() = runTest {
        whenever(favoritesRepository.isFavorite(movieId)).thenReturn(isFavorite)
        whenever(watchlistRepository.status(movieId)).thenReturn(watchStatus)
        whenever(movieRepository.details(movieId)).thenReturn(details)
        stubRatings(MovieRatings())
    }

    /** The IMDb id the ViewModel supplied to the ratings lookup ("unasked" if not asked). */
    private var suppliedImdbId: String? = "unasked"

    /** Ratings that, like a refresh with nothing cached, ask the ViewModel for the IMDb id. */
    private suspend fun stubRatings(result: MovieRatings) {
        whenever(ratingsRepository.ratings(eq(seedMovie), any())).doSuspendableAnswer {
            @Suppress("UNCHECKED_CAST")
            val imdbId = it.arguments[1] as suspend () -> String?
            suppliedImdbId = imdbId()
            result
        }
    }

    private fun newViewModel() = DetailViewModel(
        seedMovie,
        movieRepository,
        favoritesRepository,
        ratingsRepository,
        watchlistRepository,
    )

    private fun TestScope.collect(vm: DetailViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    @Test
    fun init_fetchesTheDetailsAndHandsTheirImdbIdToRatings() = runTest {
        newViewModel()
        runCurrent()
        verify(movieRepository).details(movieId)
        assertEquals("tt42", suppliedImdbId)
    }

    @Test
    fun uiState_carriesTheDetailsTrailersAndReviews() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel()
        collect(vm)
        assertEquals(seedMovie, vm.uiState.value.movie)
        assertEquals(details, vm.uiState.value.details)
        assertEquals(details.reviews, vm.uiState.value.reviews)
        assertEquals(details.trailers, vm.uiState.value.trailers)
    }

    @Test
    fun uiState_carriesRatings() = runTest(UnconfinedTestDispatcher()) {
        val ratings = MovieRatings(listOf(Rating(RatingSource.IMDB, "8.8/10", 88)), "https://rt")
        stubRatings(ratings)
        val vm = newViewModel()
        collect(vm)
        assertEquals(ratings, vm.uiState.value.ratings)
    }

    @Test
    fun tmdbScore_showsBeforeTheRatingsLookupFinishes() = runTest(UnconfinedTestDispatcher()) {
        // The lookup (TMDb + OMDb) never returns, e.g. on a captive network.
        whenever(movieRepository.details(movieId)).doSuspendableAnswer { awaitCancellation() }
        val vm = newViewModel()
        assertEquals(
            listOf(Rating(RatingSource.TMDB, "7.5/10", 75)),
            vm.uiState.value.ratings.ratings,
        )
        collect(vm)
        assertEquals(
            listOf(Rating(RatingSource.TMDB, "7.5/10", 75)),
            vm.uiState.value.ratings.ratings,
        )
    }

    @Test
    fun detailsFailure_leavesThemOutAndStillLooksUpRatings() = runTest(UnconfinedTestDispatcher()) {
        val ratings = MovieRatings(listOf(Rating(RatingSource.IMDB, "8.8/10", 88)))
        whenever(movieRepository.details(movieId)).thenThrow(RuntimeException("boom"))
        stubRatings(ratings)
        val vm = newViewModel()
        collect(vm)
        assertNull(vm.uiState.value.details)
        assertEquals(emptyList<Review>(), vm.uiState.value.reviews)
        assertEquals(emptyList<Trailer>(), vm.uiState.value.trailers)
        assertEquals(ratings, vm.uiState.value.ratings)
        // No id to give: the repository looks it up itself.
        assertNull(suppliedImdbId)
    }

    @Test
    fun cachedRatings_dontWaitForTheDetails() = runTest(UnconfinedTestDispatcher()) {
        // The details never arrive; a fresh cache answers without asking for the IMDb id.
        whenever(movieRepository.details(movieId)).doSuspendableAnswer { awaitCancellation() }
        val ratings = MovieRatings(listOf(Rating(RatingSource.IMDB, "8.8/10", 88)))
        whenever(ratingsRepository.ratings(eq(seedMovie), any())).thenReturn(ratings)
        val vm = newViewModel()
        collect(vm)
        assertEquals(ratings, vm.uiState.value.ratings)
        assertNull(vm.uiState.value.details)
    }

    @Test
    fun isFavorite_followsRepository() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel()
        collect(vm)
        assertFalse(vm.uiState.value.isFavorite)
        isFavorite.value = true
        assertTrue(vm.uiState.value.isFavorite)
        isFavorite.value = false
        assertFalse(vm.uiState.value.isFavorite)
    }

    @Test
    fun toggleFavorite_insertsWhenNotFavorite() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel()
        collect(vm)
        vm.toggleFavorite()
        verify(favoritesRepository).add(seedMovie)
        verify(favoritesRepository, never()).remove(seedMovie)
    }

    @Test
    fun toggleFavorite_deletesWhenFavorite() = runTest(UnconfinedTestDispatcher()) {
        isFavorite.value = true
        val vm = newViewModel()
        collect(vm)
        vm.toggleFavorite()
        verify(favoritesRepository).remove(seedMovie)
        verify(favoritesRepository, never()).add(seedMovie)
    }

    @Test
    fun watchStatus_followsRepository() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel()
        collect(vm)
        assertNull(vm.uiState.value.watchStatus)

        watchStatus.value = WatchStatus.WATCHED
        assertEquals(WatchStatus.WATCHED, vm.uiState.value.watchStatus)
    }

    @Test
    fun setWatchStatus_storesItForThisMovie() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel()
        vm.setWatchStatus(WatchStatus.WANT_TO_WATCH)
        vm.setWatchStatus(null)
        verify(watchlistRepository).setStatus(seedMovie, WatchStatus.WANT_TO_WATCH)
        verify(watchlistRepository).setStatus(seedMovie, null)
    }

    @Test
    fun shareLink_isTheMoviesTmdbPage() {
        assertEquals("https://www.themoviedb.org/movie/42", tmdbMovieUrl(42))
    }

    @Test
    fun uiStateTrailers_areTheYouTubeVideosWithAKey() {
        val youTube = Trailer(trailerId = "1", key = "YoHD9XEInc0", site = "YouTube")
        val unknownSite = Trailer(trailerId = "2", key = "d-A_8hP9D6k")
        val vimeo = Trailer(trailerId = "3", key = "123456789", site = "Vimeo")
        val noKey = Trailer(trailerId = "4", site = "YouTube")
        val malformed = Trailer(trailerId = "5", key = "a'); x('", site = "YouTube")
        val tooLong = Trailer(trailerId = "6", key = "YoHD9XEInc0x", site = "YouTube")
        val state = DetailUiState(
            movie = seedMovie,
            details = MovieDetails(
                movieId,
                trailers = listOf(youTube, unknownSite, vimeo, noKey, malformed, tooLong),
            ),
        )
        assertEquals(listOf(youTube, unknownSite), state.trailers)
    }
}
