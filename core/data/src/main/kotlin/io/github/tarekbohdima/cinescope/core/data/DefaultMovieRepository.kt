package io.github.tarekbohdima.cinescope.core.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.filter
import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import io.github.tarekbohdima.cinescope.core.network.MovieNetworkDataSource
import io.github.tarekbohdima.cinescope.core.network.MoviePage
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * [MovieRepository] backed by the network data source (a facade over `:core:network`, which
 * callers never see). Paged lists go through [MoviePagingSource].
 */
internal class DefaultMovieRepository @Inject constructor(
    private val network: MovieNetworkDataSource,
) : MovieRepository {

    @Volatile private var genres: List<Genre>? = null

    override suspend fun movies(category: MovieCategory): List<Movie> =
        network.moviePage(category, MoviePagingSource.FIRST_PAGE).movies

    override fun pagedMovies(category: MovieCategory): Flow<PagingData<Movie>> =
        pager { page -> network.moviePage(category, page) }

    override fun search(query: String, genreId: Int?): Flow<PagingData<Movie>> = pager { page ->
        if (genreId ==
            null
        ) {
            network.searchPage(query, page)
        } else {
            searchInGenre(query, genreId, page)
        }
    }

    override fun moviesInGenre(genreId: Int): Flow<PagingData<Movie>> =
        pager { page -> network.genrePage(genreId, page) }

    // A race only fetches twice; the list is the same either way.
    override suspend fun genres(): List<Genre> =
        genres ?: network.genres().also { if (it.isNotEmpty()) genres = it }

    override suspend fun reviews(movieId: Int): List<Review> = network.reviews(movieId)

    override suspend fun trailers(movieId: Int): List<Trailer> = network.trailers(movieId)

    /**
     * TMDb's search can't filter by genre, so each page is filtered here. A page with no match is
     * skipped (up to [MAX_SKIPPED_PAGES] in a row): an empty page would end the grid, since
     * Paging loads the next page only as the user scrolls towards it.
     */
    private suspend fun searchInGenre(query: String, genreId: Int, firstPage: Int): MoviePage {
        var result = network.searchPage(query, firstPage)
        repeat(MAX_SKIPPED_PAGES) {
            if (result.movies.any { genreId in it.genreIds } || result.page >= result.totalPages) {
                return result.inGenre(genreId)
            }
            result = network.searchPage(query, result.page + 1)
        }
        return result.inGenre(genreId)
    }

    private fun MoviePage.inGenre(genreId: Int) = copy(
        movies = movies.filter {
            genreId in
                it.genreIds
        },
    )

    private fun pager(fetch: suspend (page: Int) -> MoviePage): Flow<PagingData<Movie>> =
        Pager(PagingConfig(pageSize = TMDB_PAGE_SIZE, enablePlaceholders = false)) {
            MoviePagingSource(fetch)
        }.flow.map { it.distinctMovies() }

    private companion object {
        /** TMDb's fixed page size. */
        const val TMDB_PAGE_SIZE = 20

        /** Bounds the requests one filtered search page can make. */
        const val MAX_SKIPPED_PAGES = 5
    }
}

/**
 * Drops movies already seen in this generation: TMDb's pages shift while you page through a list,
 * so a movie can show up on two pages, and the grids key items by id. Each new [PagingData]
 * (a refresh) starts with an empty set.
 */
internal fun PagingData<Movie>.distinctMovies(): PagingData<Movie> {
    val seen = HashSet<Int>()
    return filter { seen.add(it.movieId) }
}
