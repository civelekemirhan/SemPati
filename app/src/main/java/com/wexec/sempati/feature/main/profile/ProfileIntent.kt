package com.wexec.sempati.feature.main.profile

import com.wexec.sempati.core.common.model.PatchUserRequest
import com.wexec.sempati.core.common.model.PostItem

sealed class ProfileIntent {
    data class SetUserName(val userName: String) : ProfileIntent()
    data class SetUserBio(val userBio: String) : ProfileIntent()
    data class SetUserAvatar(val userAvatar: String) : ProfileIntent()
    data class SetSelectedPet(val selectedPet: Int) : ProfileIntent()
    data class SetSelectedPost(val selectedPost: PostItem) : ProfileIntent()

    data class PatchUser(val patchUserRequest: PatchUserRequest) : ProfileIntent()
    data object Refresh : ProfileIntent()
    data object LogOut : ProfileIntent()
}