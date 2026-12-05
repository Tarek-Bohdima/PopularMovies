package io.github.tarekbohdima.cinescope.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class TrailerList(@SerialName("results") val results: List<TrailerDto> = emptyList())
