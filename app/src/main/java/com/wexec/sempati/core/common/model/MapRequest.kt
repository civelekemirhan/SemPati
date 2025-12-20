package com.wexec.sempati.core.common.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MapRequest(
    @SerialName("latitude")
    val latitude: Double,
    @SerialName("longitude")
    val longitude: Double,
    @SerialName("distance")
    val distance: Int,
    @SerialName("type")
    val type: String,
    @SerialName("page")
    val page: Int,
    @SerialName("size")
    val size: Int
)