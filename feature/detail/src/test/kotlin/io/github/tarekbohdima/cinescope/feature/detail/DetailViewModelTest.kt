package io.github.tarekbohdima.cinescope.feature.detail

import io.github.tarekbohdima.cinescope.core.data.FavoritesRepository
import io.github.tarekbohdima.cinescope.core.data.MovieRepository
import io.github.tarekbohdima.cinescope.core.data.RatingsRepository
import io.github.tarekbohdima.cinescope.core.model.MovieRatings
import io.github.tarekbohdima.cinescope.core.model.Rating
import io.github.tarekbohdima.cinescope.core.model.RatingSource
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.doSuspendableAnswer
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
    private val seedMovie = sampleMovie(42)
    private val movieId = seedMovie.movieId
    private val isFavorite = MutableStateFlow(false)

    @Before
    fun setUp() = runTest {
        whenever(favoritesRepository.isFavorite(movieId)).thenReturn(isFavorite)
        whenever(movieRepository.reviews(movieId)).thenReturn(emptyList())
        whenever(movieRepository.trailers(movieId)).thenReturn(emptyList())
        whenever(ratingsRepository.ratings(seedMovie)).thenReturn(MovieRatings())
    }

    private fun newViewModel() =
        DetailViewModel(seedMovie, movieRepository, favoritesRepository, ratingsRepository)

    private fun TestScope.collect(vm: DetailViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    @Test
    fun init_fetchesReviewsAndTrailersForMovieId() = runTest {
        newViewModel()
        runCurrent()
        verify(movieRepository).reviews(movieId)
        verify(movieRepository).trailers(movieId)
    }

    @Test
    fun uiState_carriesMovieReviewsAndTrailers() = runTest(UnconfinedTestDispatcher()) {
        val reviews = listOf(Review(commentId = "a"), Review(commentId = "b"))
        val trailers = listOf(Trailer(trailerId = "t"))
        whenever(movieRepository.reviews(movieId)).thenReturn(reviews)
        whenever(movieRepository.trailers(movieId)).thenReturn(trailers)
        val vm = newViewModel()
        collect(vm)
        assertEquals(seedMovie, vm.uiState.value.movie)
        assertEquals(reviews, vm.uiState.value.reviews)
        assertEquals(trailers, vm.uiState.value.trailers)
    }

    @Test
    fun uiState_carriesRatings() = runTest(UnconfinedTestDispatcher()) {
        val ratings = MovieRatings(listOf(Rating(RatingSource.IMDB, "8.8/10", 88)), "https://rt")
        whenever(ratingsRepository.ratings(seedMovie)).thenReturn(ratings)
        val vm = newViewModel()
        collect(vm)
        assertEquals(ratings, vm.uiState.value.ratings)
    }

    @Test
    fun tmdbScore_showsBeforeTheRatingsLookupFinishes() = runTest(UnconfinedTestDispatcher()) {
        // The lookup (TMDb external_ids + OMDb) never returns, e.g. on a captive network.
        whenever(ratingsRepository.ratings(seedMovie)).doSuspendableAnswer { awaitCancellation() }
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
    fun fetchFailure_keepsEmptyLists() = runTest(UnconfinedTestDispatcher()) {
        whenever(movieRepository.reviews(movieId)).thenThrow(RuntimeException("boom"))
        whenever(movieRepository.trailers(movieId)).thenThrow(RuntimeException("boom"))
        val vm = newViewModel()
        collect(vm)
        assertEquals(emptyList<Review>(), vm.uiState.value.reviews)
        assertEquals(emptyList<Trailer>(), vm.uiState.value.trailers)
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
}
