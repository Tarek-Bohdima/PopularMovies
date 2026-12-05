package io.github.tarekbohdima.cinescope.core.data

import androidx.paging.PagingData
import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import kotlinx.coroutines.flow.Flow

/**
 * The TMDb catalog (remote, read-only). ViewModels depend on this interface; the implementation is
 * internal to `:core:data` and bound by Hilt. Favorites are a separate concern:
 * [FavoritesRepository].
 *
 * The paged flows never repeat a movie id (TMDb's pages can overlap); collect each in
 * `cachedIn(viewModelScope)`.
 */
interface MovieRepository {
    /** The first page of [category]: the home feed's rows. */
    suspend fun movies(category: MovieCategory): List<Movie>

    /** All of [category], page by page: "See all". */
    fun pagedMovies(category: MovieCategory): Flow<PagingData<Movie>>

    /** TMDb's title search for [query], only movies in [genreId] when it isn't null. */
    fun search(query: String, genreId: Int?): Flow<PagingData<Movie>>

    /** The movies in a genre, most popular first. */
    fun moviesInGenre(genreId: Int): Flow<PagingData<Movie>>

    /** TMDb's movie genres (fetched once, then kept in memory). */
    suspend fun genres(): List<Genre>

    suspend fun reviews(movieId: Int): List<Review>

    suspend fun trailers(movieId: Int): List<Trailer>
}
