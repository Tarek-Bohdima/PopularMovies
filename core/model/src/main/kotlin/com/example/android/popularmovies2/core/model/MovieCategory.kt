package com.example.android.popularmovies2.core.model

/**
 * A remote movie list. Open for extension: a new TMDb list (e.g. upcoming) is a new entry here plus
 * its path in `:core:network`, with no change to the repository or ViewModel code that iterates
 * over [entries].
 */
enum class MovieCategory {
    POPULAR,
    TOP_RATED,
}
