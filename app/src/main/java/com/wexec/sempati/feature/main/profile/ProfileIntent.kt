package com.wexec.sempati.feature.main.profile

import com.wexec.sempati.core.common.model.Pet
import com.wexec.sempati.core.common.model.PostItem

sealed class ProfileIntent {
    data class SetUserName(val userName: String) : ProfileIntent()
    data class SetUserBio(val userBio: String) : ProfileIntent()
    data class SetUserAvatar(val userAvatar: String) : ProfileIntent()
    data class SetSelectedPet(val selectedPet: Pet) : ProfileIntent()
    data class SetSelectedPost(val selectedPost: PostItem) : ProfileIntent()
    data object Refresh : ProfileIntent()
    data object LogOut : ProfileIntent()
}