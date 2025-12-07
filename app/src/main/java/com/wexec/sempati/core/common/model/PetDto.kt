package com.wexec.sempati.core.common.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PetDto(
    @SerialName("id")
    val id: Long?,

    @SerialName("name")
    val name: String?,

    @SerialName("genus")
    val genus: String?,

    @SerialName("breed")
    val breed: String?,

    @SerialName("age")
    val age: Int?,

    @SerialName("profilePictureUrl")
    val profilePictureUrl: String?,

    @SerialName("neutered")
    val neutered: Boolean?
)