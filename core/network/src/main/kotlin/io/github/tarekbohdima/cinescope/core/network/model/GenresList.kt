package io.github.tarekbohdima.cinescope.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class GenresList(@SerialName("genres") val genres: List<GenreDto> = emptyList())

@Serializable
internal data class GenreDto(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String = "",
)
