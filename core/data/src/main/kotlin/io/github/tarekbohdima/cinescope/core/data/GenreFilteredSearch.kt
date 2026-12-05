package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.network.MovieNetworkDataSource
import io.github.tarekbohdima.cinescope.core.network.MoviePage

/**
 * A title search narrowed to one genre. TMDb's search can't filter by genre, so pages are filtered
 * here, and that needs a hard bound: Paging keeps appending until it has enough items past the end
 * of the list, so pages with few or no matches would otherwise pull in page after page, up to
 * TMDb's 500, without the user scrolling.
 *
 * One instance per paging source, so a refresh starts a new budget: it scans at most
 * [MAX_SCANNED_PAGES] TMDb pages, skipping pages without a match, and then ends the list. Matches
 * beyond that are not shown; the grid shows its end (or "No movies found").
 */
internal class GenreFilteredSearch(
    private val network: MovieNetworkDataSource,
    private val query: String,
    private val genreId: Int,
    private val includeAdult: Boolean,
) {
    private var scanned = 0

    /** The first page from [firstPage] on with a match, or the page where the scan stopped. */
    suspend fun page(firstPage: Int): MoviePage {
        var page = firstPage
        while (true) {
            val result = network.searchPage(query, page, includeAdult)
            scanned++
            val matches = result.movies.filter { genreId in it.genreIds }
            val outOfBudget = scanned >= MAX_SCANNED_PAGES
            if (matches.isNotEmpty() || result.page >= result.totalPages || outOfBudget) {
                // totalPages = this page ends the list once the budget is spent.
                return result.copy(
                    movies = matches,
                    totalPages = if (outOfBudget) result.page else result.totalPages,
                )
            }
            page = result.page + 1
        }
    }

    /**
     * Pages skip ahead, so a page's key isn't the TMDb page it holds: refresh from the start rather
     * than around the user's position, which would fetch the skipped pages again on prepend.
     */
    fun pagingSource(): MoviePagingSource =
        MoviePagingSource(refreshFromStart = true, fetch = ::page)

    companion object {
        /** TMDb pages (20 results each) one genre-filtered search may request in total. */
        const val MAX_SCANNED_PAGES = 10
    }
}
