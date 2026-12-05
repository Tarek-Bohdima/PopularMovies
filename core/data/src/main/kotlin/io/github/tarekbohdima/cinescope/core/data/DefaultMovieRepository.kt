package io.github.tarekbohdima.cinescope.core.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.filter
import io.github.tarekbohdima.cinescope.core.datastore.UserPreferencesDataSource
import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.MovieDetails
import io.github.tarekbohdima.cinescope.core.network.MovieNetworkDataSource
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/**
 * [MovieRepository] backed by the network data source (a facade over `:core:network`, which
 * callers never see). Paged lists go through [MoviePagingSource]. Search and genre lists follow
 * the user's adult-titles setting, and start over when it changes.
 */
internal class DefaultMovieRepository @Inject constructor(
    private val network: MovieNetworkDataSource,
    private val watchRegion: WatchRegion,
    preferences: UserPreferencesDataSource,
) : MovieRepository {

    private val includeAdult: Flow<Boolean> =
        preferences.preferences.map { it.includeAdult }.distinctUntilChanged()

    @Volatile private var genres: List<Genre>? = null

    override suspend fun movies(category: MovieCategory): List<Movie> =
        network.moviePage(category, MoviePagingSource.FIRST_PAGE).movies

    override fun pagedMovies(category: MovieCategory): Flow<PagingData<Movie>> =
        pager { MoviePagingSource { page -> network.moviePage(category, page) } }

    override fun search(query: String, genreId: Int?): Flow<PagingData<Movie>> =
        withAdultSetting { adult ->
            if (genreId == null) {
                pager { MoviePagingSource { page -> network.searchPage(query, page, adult) } }
            } else {
                pager { GenreFilteredSearch(network, query, genreId, adult).pagingSource() }
            }
        }

    override fun moviesInGenre(genreId: Int): Flow<PagingData<Movie>> = withAdultSetting { adult ->
        pager { MoviePagingSource { page -> network.genrePage(genreId, page, adult) } }
    }

    // A race only fetches twice; the list is the same either way.
    override suspend fun genres(): List<Genre> =
        genres ?: network.genres().also { if (it.isNotEmpty()) genres = it }

    override suspend fun details(movieId: Int): MovieDetails =
        network.details(movieId, watchRegion.region())

    /** A new list from the first page whenever the adult-titles setting changes. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun withAdultSetting(
        list: (includeAdult: Boolean) -> Flow<PagingData<Movie>>,
    ): Flow<PagingData<Movie>> = includeAdult.flatMapLatest(list)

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
