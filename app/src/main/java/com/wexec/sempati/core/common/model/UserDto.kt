package com.wexec.sempati.core.common.model

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    @SerialName("id")
    val id: Long?,

    @SerialName("email")
    val email: String?,

    @SerialName("nickname")
    val nickname: String?,

    @SerialName("gender")
    val gender: String?,

    @SerialName("profileIcon")
    val profileIcon: String?,

    @SerialName("bio")
    val bio: String?,

    @SerialName("pets")
    val pets: List<PetDto>?,

    @SerialName("posts")
    val posts: List<PostItem>?

)