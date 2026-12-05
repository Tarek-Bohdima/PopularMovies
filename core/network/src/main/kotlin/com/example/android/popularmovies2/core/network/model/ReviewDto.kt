package com.example.android.popularmovies2.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Wire representation of a TMDb review. */
@Serializable
internal data class ReviewDto(
    val author: String? = null,
    val content: String? = null,
    @SerialName("id") val commentId: String? = null,
    @SerialName("url") val reviewUrl: String? = null,
)
