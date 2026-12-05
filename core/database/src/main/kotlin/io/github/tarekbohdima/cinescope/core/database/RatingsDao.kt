package io.github.tarekbohdima.cinescope.core.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction

@Dao
internal interface RatingsDao {
    @Query("SELECT * FROM ratings_lookup WHERE tmdb_id = :tmdbId")
    suspend fun lookup(tmdbId: Int): RatingsLookupEntity?

    @Query("SELECT * FROM ratings WHERE tmdb_id = :tmdbId")
    suspend fun ratings(tmdbId: Int): List<RatingEntity>

    /** Replaces everything cached for the lookup's movie in one transaction. */
    @Transaction
    suspend fun replace(lookup: RatingsLookupEntity, ratings: List<RatingEntity>) {
        deleteRatings(lookup.tmdbId)
        insertLookup(lookup)
        insertRatings(ratings)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLookup(lookup: RatingsLookupEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRatings(ratings: List<RatingEntity>)

    @Query("DELETE FROM ratings WHERE tmdb_id = :tmdbId")
    suspend fun deleteRatings(tmdbId: Int)

    /** Forgets every cached rating and IMDb id. */
    @Transaction
    suspend fun clear() {
        deleteAllRatings()
        deleteAllLookups()
    }

    @Query("DELETE FROM ratings")
    suspend fun deleteAllRatings()

    @Query("DELETE FROM ratings_lookup")
    suspend fun deleteAllLookups()
}
