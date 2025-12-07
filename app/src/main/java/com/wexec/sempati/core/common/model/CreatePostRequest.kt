package com.wexec.sempati.core.common.model

import com.google.gson.annotations.SerializedName

data class CreatePostRequest(
    @SerializedName("description")
    val description: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("latitude")
    val latitude: Double?,
    @SerializedName("longitude")
    val longitude: Double?
)
