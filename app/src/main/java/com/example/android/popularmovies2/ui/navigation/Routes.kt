package com.example.android.popularmovies2.ui.navigation

import android.os.Parcelable
import com.example.android.popularmovies2.core.model.Movie
import kotlinx.parcelize.Parcelize

/**
 * Navigation 3 back-stack keys. They are Parcelable (not @Serializable NavKeys) so the back
 * stack can be saved with a plain listSaver while [Movie] stays a Parcelable domain type with
 * no serialization annotations.
 */
sealed interface Route : Parcelable

@Parcelize
data object MovieListRoute : Route

@Parcelize
data class MovieDetailRoute(val movie: Movie) : Route
