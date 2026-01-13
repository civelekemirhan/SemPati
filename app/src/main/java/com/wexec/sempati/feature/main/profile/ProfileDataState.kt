package com.wexec.sempati.feature.main.profile

import com.wexec.sempati.core.common.model.PetDto
import com.wexec.sempati.core.common.model.PostItem


data class ProfileDataState(
    val userId: Int = 0,
    val userName: String = "",
    val userGender: String = "",
    val userMail: String = "",
    val userBio: String = "",
    val userAvatar: String = "",
    val userPets: List<PetDto>? = emptyList(),
    val userPosts: List<PostItem>? = emptyList(),
    val selectedPet: PetDto? = null,
    val selectedPost: PostItem? = null,
    val isRefreshAfterSuccessProcess: Boolean = false
)