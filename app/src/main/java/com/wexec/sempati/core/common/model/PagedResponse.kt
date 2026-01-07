package com.wexec.sempati.core.common.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class PagedResponse<T>(
    @SerializedName("content")
    val content: List<T>, // <-- ASIL MESAJLAR BURADA!

    @SerializedName("page") val page: Int,
    @SerializedName("size") val size: Int,
    @SerializedName("totalElements") val totalElements: Long,
    @SerializedName("totalPages") val totalPages: Int,
    @SerializedName("last") val last: Boolean
)