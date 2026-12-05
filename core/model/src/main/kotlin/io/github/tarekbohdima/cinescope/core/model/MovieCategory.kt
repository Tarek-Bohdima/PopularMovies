package io.github.tarekbohdima.cinescope.core.model

/**
 * A remote movie list, in the order the home feed shows them. Open for extension: a new TMDb list
 * is a new entry here plus its path in `:core:network` and its title in `:feature:home`, with no
 * change to the repository or ViewModel code that iterates over [entries].
 */
enum class MovieCategory {
    TRENDING,
    NOW_PLAYING,
    POPULAR,
    TOP_RATED,
    UPCOMING,
}
