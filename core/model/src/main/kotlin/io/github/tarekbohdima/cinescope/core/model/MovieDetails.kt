package io.github.tarekbohdima.cinescope.core.model

/**
 * Everything TMDb knows about one movie beyond the list entry ([Movie]), fetched in a single
 * call. Numbers TMDb reports as 0 (unknown) are null here.
 */
data class MovieDetails(
    val movieId: Int,
    val tagline: String? = null,
    val runtimeMinutes: Int? = null,
    val genres: List<Genre> = emptyList(),
    val budget: Long? = null,
    val revenue: Long? = null,
    val imdbId: String? = null,
    /** Billing order, as TMDb lists it. */
    val cast: List<CastMember> = emptyList(),
    /** Directors first, then writers; each person once per role. */
    val crew: List<CrewMember> = emptyList(),
    val trailers: List<Trailer> = emptyList(),
    val reviews: List<Review> = emptyList(),
    val recommendations: List<Movie> = emptyList(),
    val similar: List<Movie> = emptyList(),
    /** Where to watch in the user's region; null when TMDb lists no provider there. */
    val watchProviders: WatchProviders? = null,
)

/** An actor and the part they play. */
data class CastMember(
    val id: Int,
    val name: String,
    val character: String? = null,
    val profilePath: String? = null,
)

/** A key person behind the camera: [job] is TMDb's, e.g. "Director" or "Screenplay". */
data class CrewMember(val id: Int, val name: String, val job: String)

/**
 * Streaming, rental and purchase options in one region, from JustWatch through TMDb. [link] is
 * TMDb's page listing them all; JustWatch must be credited wherever they are shown.
 */
data class WatchProviders(
    val link: String? = null,
    val stream: List<WatchProvider> = emptyList(),
    val free: List<WatchProvider> = emptyList(),
    val rent: List<WatchProvider> = emptyList(),
    val buy: List<WatchProvider> = emptyList(),
) {
    val isEmpty: Boolean get() = stream.isEmpty() && free.isEmpty() && rent.isEmpty() &&
        buy.isEmpty()
}

/** A streaming service or store, e.g. "Netflix". */
data class WatchProvider(val id: Int, val name: String, val logoPath: String? = null)
