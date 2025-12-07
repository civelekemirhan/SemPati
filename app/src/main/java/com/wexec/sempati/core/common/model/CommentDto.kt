package com.wexec.sempati.core.common.model

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class CommentDto(
    @SerializedName("id")
    val id: Long?,

    @SerializedName("text")
    val text: String?,

    @SerializedName("createdAt")
    val createdAt: String?,

    @SerializedName("user")
    val user: UserDto?
)