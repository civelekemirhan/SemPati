package com.wexec.sempati.core.common.model


import com.google.gson.annotations.SerializedName

data class PostResponseDto(
    @SerializedName("id")
    val id: Long?,

    @SerializedName("description")
    val description: String?,

    @SerializedName("type")
    val type: String?,

    @SerializedName("createdAt")
    val createdAt: String?,

    @SerializedName("latitude")
    val latitude: Double?,

    @SerializedName("longitude")
    val longitude: Double?,

    @SerializedName("address")
    val address: String?,

    @SerializedName("mediaUrls")
    val mediaUrls: List<String>?,

    @SerializedName("user")
    val user: UserDto?,

    @SerializedName("comments")
    val comments: List<CommentDto>?,

    @SerializedName("likes")
    val likes: List<LikeDto>?,

    @SerializedName("taggedPets")
    val taggedPets: List<PetDto>?,

    @SerializedName("likeCount")
    val likeCount: Int?
)

