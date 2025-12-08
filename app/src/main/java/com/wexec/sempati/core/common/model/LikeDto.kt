package com.wexec.sempati.core.common.model

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class LikeDto(
    @SerializedName("id")
    val id: Long?,

    @SerializedName("user")
    val user: UserDto?
)