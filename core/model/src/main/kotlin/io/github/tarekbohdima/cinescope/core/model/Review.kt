package io.github.tarekbohdima.cinescope.core.model

/** A TMDb user review (domain type; the wire shape is `ReviewDto` in `:core:network`). */
data class Review(
    val commentId: String? = null,
    val author: String? = null,
    val content: String? = null,
    val reviewUrl: String? = null,
)
