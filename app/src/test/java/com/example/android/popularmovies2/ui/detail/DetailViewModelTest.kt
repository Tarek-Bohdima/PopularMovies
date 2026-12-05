package com.example.android.popularmovies2.ui.detail

import com.example.android.popularmovies2.data.MovieRepository
import com.example.android.popularmovies2.data.local.sampleMovie
import com.example.android.popularmovies2.data.model.Movie
import com.example.android.popularmovies2.data.model.Review
import com.example.android.popularmovies2.data.model.Trailer
import com.example.android.popularmovies2.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repository = mock<MovieRepository>()
    private val seedMovie = sampleMovie(42)
    private val movieId = seedMovie.movieId.toString()
    private val favorite = MutableStateFlow<Movie?>(null)

    @Before
    fun setUp() = runTest {
        whenever(repository.favoriteMovieById(movieId)).thenReturn(favorite)
        whenever(repository.fetchReviews(movieId)).thenReturn(emptyList())
        whenever(repository.fetchTrailers(movieId)).thenReturn(emptyList())
    }

    private fun newViewModel() = DetailViewModel(seedMovie, repository)

    private fun TestScope.collect(vm: DetailViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    @Test
    fun init_fetchesReviewsAndTrailersForMovieId() = runTest {
        newViewModel()
        runCurrent()
        verify(repository).fetchReviews(movieId)
        verify(repository).fetchTrailers(movieId)
    }

    @Test
    fun uiState_carriesMovieReviewsAndTrailers() = runTest(UnconfinedTestDispatcher()) {
        val reviews = listOf(Review(commentId = "a"), Review(commentId = "b"))
        val trailers = listOf(Trailer(trailerId = "t"))
        whenever(repository.fetchReviews(movieId)).thenReturn(reviews)
        whenever(repository.fetchTrailers(movieId)).thenReturn(trailers)
        val vm = newViewModel()
        collect(vm)
        assertEquals(seedMovie, vm.uiState.value.movie)
        assertEquals(reviews, vm.uiState.value.reviews)
        assertEquals(trailers, vm.uiState.value.trailers)
    }

    @Test
    fun fetchFailure_keepsEmptyLists() = runTest(UnconfinedTestDispatcher()) {
        whenever(repository.fetchReviews(movieId)).thenThrow(RuntimeException("boom"))
        whenever(repository.fetchTrailers(movieId)).thenThrow(RuntimeException("boom"))
        val vm = newViewModel()
        collect(vm)
        assertEquals(emptyList<Review>(), vm.uiState.value.reviews)
        assertEquals(emptyList<Trailer>(), vm.uiState.value.trailers)
    }

    @Test
    fun isFavorite_matchesByMovieIdNotEquality() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel()
        collect(vm)
        assertFalse(vm.uiState.value.isFavorite)
        // Room copy differs from the network copy (isFavorite = true) but has the same id.
        favorite.value = seedMovie.copy(isFavorite = true)
        assertTrue(vm.uiState.value.isFavorite)
        favorite.value = sampleMovie(7)
        assertFalse(vm.uiState.value.isFavorite)
    }

    @Test
    fun toggleFavorite_insertsWhenNotFavorite() = runTest(UnconfinedTestDispatcher()) {
        val vm = newViewModel()
        collect(vm)
        vm.toggleFavorite()
        verify(repository).insertFavoriteMovie(seedMovie)
        verify(repository, never()).deleteFavoriteMovie(seedMovie)
    }

    @Test
    fun toggleFavorite_deletesWhenFavorite() = runTest(UnconfinedTestDispatcher()) {
        favorite.value = seedMovie.copy(isFavorite = true)
        val vm = newViewModel()
        collect(vm)
        vm.toggleFavorite()
        verify(repository).deleteFavoriteMovie(seedMovie)
        verify(repository, never()).insertFavoriteMovie(seedMovie)
    }
}
