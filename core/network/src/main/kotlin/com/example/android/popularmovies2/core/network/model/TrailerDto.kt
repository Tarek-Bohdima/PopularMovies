package com.example.android.popularmovies2.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Wire representation of a TMDb video. */
@Serializable
internal data class TrailerDto(
    @SerialName("id") val trailerId: String? = null,
    val key: String? = null,
    val site: String? = null,
    val type: String? = null,
    val name: String? = null,
)
