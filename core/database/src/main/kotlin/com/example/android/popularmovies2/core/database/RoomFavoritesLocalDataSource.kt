package com.example.android.popularmovies2.core.database

import com.example.android.popularmovies2.core.model.Movie
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** [FavoritesLocalDataSource] over Room; maps entities to domain types at this edge. */
internal class RoomFavoritesLocalDataSource @Inject constructor(private val movieDao: MovieDao) :
    FavoritesLocalDataSource {
    override fun favorites(): Flow<List<Movie>> =
        movieDao.getAllMovies().map { list -> list.map(MovieEntity::toDomain) }

    override fun isFavorite(movieId: Int): Flow<Boolean> = movieDao.isFavorite(movieId)

    override suspend fun add(movie: Movie) = movieDao.insertMovie(movie.toEntity())

    override suspend fun remove(movieId: Int) = movieDao.deleteByTmdbId(movieId)

    override suspend fun clear() = movieDao.deleteAllMovies()
}
