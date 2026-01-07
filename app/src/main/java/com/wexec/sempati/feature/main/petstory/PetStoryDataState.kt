package com.wexec.sempati.feature.main.petstory


import com.wexec.sempati.core.common.model.PostItem

data class PetStoryDataState(
    val petId: Int = -1,
    val petName: String = "",
    val petBreed: String = "",
    val petGenus: String = "",
    val petAge: String = "",
    val isNeutered: Boolean = false,
    val currentUserId: Int? = null,
    val profileImageUrl: String? = null,
    val imageUrls: List<String> = emptyList(),
    val posts: List<PostItem> = emptyList(),
    val isOwner: Boolean = false
)