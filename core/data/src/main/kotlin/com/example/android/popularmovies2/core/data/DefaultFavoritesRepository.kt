package com.example.android.popularmovies2.core.data

import com.example.android.popularmovies2.core.database.FavoritesLocalDataSource
import com.example.android.popularmovies2.core.model.Movie
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** [FavoritesRepository] backed by the local data source (`:core:database`, unseen by callers). */
internal class DefaultFavoritesRepository @Inject constructor(
    private val local: FavoritesLocalDataSource,
) : FavoritesRepository {
    override fun favorites(): Flow<List<Movie>> = local.favorites()

    override fun isFavorite(movieId: Int): Flow<Boolean> = local.isFavorite(movieId)

    override suspend fun add(movie: Movie) = local.add(movie)

    override suspend fun remove(movie: Movie) = local.remove(movie.movieId)

    override suspend fun clear() = local.clear()
}
