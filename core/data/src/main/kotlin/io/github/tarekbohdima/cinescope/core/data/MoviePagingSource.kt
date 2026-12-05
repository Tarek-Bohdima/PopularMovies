package io.github.tarekbohdima.cinescope.core.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.network.MoviePage
import kotlin.coroutines.cancellation.CancellationException
import timber.log.Timber

/**
 * Pages of a TMDb list, search or genre, keyed by TMDb's page number (from 1). [fetch] loads the
 * page it is given, or a later one if it skips pages (see [MoviePage.page]); the source stops at the last page or TMDb's 500-page cap, whichever comes first.
 */
internal class MoviePagingSource(
    private val refreshFromStart: Boolean = false,
    private val fetch: suspend (page: Int) -> MoviePage,
) : PagingSource<Int, Movie>() {

    // Network, HTTP and parse errors all end the same way: an error the UI offers to retry.
    @Suppress("TooGenericExceptionCaught")
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        val page = params.key ?: FIRST_PAGE
        return try {
            val result = fetch(page)
            LoadResult.Page(
                data = result.movies,
                prevKey = if (page > FIRST_PAGE) page - 1 else null,
                // From the page actually loaded: a filtered fetch may skip ahead.
                nextKey = result.page.takeIf { it < minOf(result.totalPages, MAX_PAGE) }?.plus(1),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.w(e, "Loading page %d failed", page)
            LoadResult.Error(e)
        }
    }

    /** Reload around the page the user was looking at, unless [refreshFromStart]. */
    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? = if (refreshFromStart) {
        null
    } else {
        state.anchorPosition?.let { anchor ->
            val page = state.closestPageToPosition(anchor)
            page?.prevKey?.plus(1) ?: page?.nextKey?.minus(1)
        }
    }

    internal companion object {
        const val FIRST_PAGE = 1

        /** TMDb serves at most 500 pages of any list. */
        const val MAX_PAGE = 500
    }
}
