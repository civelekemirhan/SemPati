package com.wexec.sempati.core.common.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PostPayload(
    @SerialName("content")
    val content: List<PostItem>?,

    @SerialName("page")
    val page: Int?,

    @SerialName("size")
    val size: Int?,

    @SerialName("totalElements")
    val totalElements: Long?,

    @SerialName("totalPages")
    val totalPages: Int?,

    @SerialName("last")
    val last: Boolean?
)

@Serializable
data class PostItem(
    @SerialName("id")
    val id: Long?,
    @SerialName("description")
    val description: String?,

    @SerialName("type")
    val type: String?,

    @SerialName("createdAt")
    val createdAt: String?,

    @SerialName("latitude")
    val latitude: Double?,

    @SerialName("longitude")
    val longitude: Double?,

    @SerialName("address")
    val address: String?,

    @SerialName("mediaUrls")
    val mediaUrls: List<String>?,

    @SerialName("user")
    val user: SummaryUser?,

    @SerialName("comments")
    val comments: List<CommentDto>?,

    @SerialName("likes")
    val likes: List<LikeDto>?,

    @SerialName("likeCount")
    val likeCount: Int?,

    @SerialName("taggedPetIds")
    val taggedPetIds: List<Long>?,

    val isLiked: Boolean = false,

    val taggedPets: List<PetDto>? = null
    )

@Serializable
data class SummaryUser(
    @SerialName("id")
    val id: Long?,
    @SerialName("profileIcon")
    val profileIcon: String?,
    @SerialName("nickname")
    val nickname: String?,
)