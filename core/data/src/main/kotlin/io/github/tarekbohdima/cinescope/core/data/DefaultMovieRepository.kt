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
        pager { MoviePagingSource { page -> network.moviePage(category, page) } }

    override fun search(query: String, genreId: Int?): Flow<PagingData<Movie>> = if (genreId ==
        null
    ) {
        pager { MoviePagingSource { page -> network.searchPage(query, page) } }
    } else {
        pager { GenreFilteredSearch(network, query, genreId).pagingSource() }
    }

    override fun moviesInGenre(genreId: Int): Flow<PagingData<Movie>> =
        pager { MoviePagingSource { page -> network.genrePage(genreId, page) } }

    // A race only fetches twice; the list is the same either way.
    override suspend fun genres(): List<Genre> =
        genres ?: network.genres().also { if (it.isNotEmpty()) genres = it }

    override suspend fun reviews(movieId: Int): List<Review> = network.reviews(movieId)

    override suspend fun trailers(movieId: Int): List<Trailer> = network.trailers(movieId)

    /** [newSource] is called again on every refresh (a fresh source, and a fresh scan budget). */
    private fun pager(newSource: () -> MoviePagingSource): Flow<PagingData<Movie>> =
        Pager(PagingConfig(pageSize = TMDB_PAGE_SIZE, enablePlaceholders = false), null, newSource)
            .flow
            .map { it.distinctMovies() }

    private companion object {
        /** TMDb's fixed page size. */
        const val TMDB_PAGE_SIZE = 20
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
