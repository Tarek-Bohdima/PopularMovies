package io.github.tarekbohdima.cinescope.core.model

/** A trailer/video for a movie (domain type; the wire shape is `TrailerDto` in `:core:network`). */
data class Trailer(
    val trailerId: String? = null,
    val key: String? = null,
    val site: String? = null,
    val type: String? = null,
    val name: String? = null,
)
