package com.wexec.sempati.core.common.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PatchUserRequest(
    @SerialName("nickname")
    val nickname: String,
    @SerialName("bio")
    val bio: String,
    @SerialName("gender")
    val gender: String,
    @SerialName("profileIcon")
    val profileIcon: String
)