package io.github.tarekbohdima.cinescope.feature.library

import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.WatchStatus

/** One shelf of the Library tab: the favorites, or the movies with a watchlist [status]. */
enum class LibraryShelf(val status: WatchStatus?) {
    FAVORITES(null),
    WANT_TO_WATCH(WatchStatus.WANT_TO_WATCH),
    WATCHED(WatchStatus.WATCHED),
}

/** The order of a shelf's movies. */
enum class LibrarySort {
    /** As stored: the most recently added first. */
    RECENT,
    TITLE,

    /** TMDb's score, highest first. */
    RATING,
}

/** The movies in [sort] order (a stable sort, so ties keep the most recent first). */
internal fun List<Movie>.sortedFor(sort: LibrarySort): List<Movie> = when (sort) {
    LibrarySort.RECENT -> this
    LibrarySort.TITLE -> sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.originalTitle })
    LibrarySort.RATING -> sortedByDescending { it.voteAverage }
}

/** What the Library tab renders besides the movies, which come as a separate flow. */
data class LibraryUiState(
    val shelf: LibraryShelf = LibraryShelf.FAVORITES,
    val sort: LibrarySort = LibrarySort.RECENT,
)
