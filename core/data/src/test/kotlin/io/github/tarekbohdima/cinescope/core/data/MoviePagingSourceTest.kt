package io.github.tarekbohdima.cinescope.core.data

import androidx.paging.PagingConfig
import androidx.paging.PagingSource.LoadResult
import androidx.paging.testing.TestPager
import io.github.tarekbohdima.cinescope.core.network.MoviePage
import io.github.tarekbohdima.cinescope.core.testing.sampleMovie
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MoviePagingSourceTest {
    private val config = PagingConfig(pageSize = 20, enablePlaceholders = false)

    private fun source(totalPages: Int, failOn: Int? = null) = MoviePagingSource { page ->
        if (page == failOn) throw IOException("offline")
        MoviePage(listOf(sampleMovie(page)), page, totalPages)
    }

    @Test
    fun firstPage_hasNoPreviousAndPointsToTheNext() = runTest {
        val result = TestPager(config, source(totalPages = 3)).refresh() as LoadResult.Page
        assertEquals(listOf(1), result.data.map { it.movieId })
        assertNull(result.prevKey)
        assertEquals(2, result.nextKey)
    }

    @Test
    fun lastPage_endsTheList() = runTest {
        val pager = TestPager(config, source(totalPages = 2))
        pager.refresh()
        val last = pager.append() as LoadResult.Page
        assertEquals(1, last.prevKey)
        assertNull(last.nextKey)
    }

    @Test
    fun tmdbsPageCap_endsTheList() = runTest {
        val result = TestPager(config, source(totalPages = 9_999))
            .refresh(initialKey = MoviePagingSource.MAX_PAGE) as LoadResult.Page
        assertNull(result.nextKey)
    }

    @Test
    fun aFailedFetch_isAnError() = runTest {
        val result = TestPager(config, source(totalPages = 3, failOn = 1)).refresh()
        assertTrue((result as LoadResult.Error).throwable is IOException)
    }

    @Test(expected = CancellationException::class)
    fun cancellation_isNotSwallowed() = runTest {
        TestPager(config, MoviePagingSource { throw CancellationException("gone") }).refresh()
    }

    @Test
    fun refreshFromStart_refreshesFromTheFirstPage() = runTest {
        val skipping = MoviePagingSource(refreshFromStart = true) { page ->
            MoviePage(listOf(sampleMovie(page)), page, totalPages = 5)
        }
        val pager = TestPager(config, skipping)
        pager.refresh(initialKey = 3)
        assertNull(skipping.getRefreshKey(pager.getPagingState(anchorPosition = 0)))
    }

    @Test
    fun aPageThatSkippedAhead_continuesAfterThePageItHolds() = runTest {
        val skipping =
            MoviePagingSource { MoviePage(listOf(sampleMovie(4)), page = 4, totalPages = 9) }
        val result = TestPager(config, skipping).refresh() as LoadResult.Page
        assertNull(result.prevKey)
        assertEquals(5, result.nextKey)
    }

    @Test
    fun refreshKey_isThePageAroundTheAnchor() = runTest {
        val pager = TestPager(config, source(totalPages = 5))
        pager.refresh(initialKey = 3)
        val state = pager.getPagingState(anchorPosition = 0)
        assertEquals(3, source(totalPages = 5).getRefreshKey(state))
    }
}
