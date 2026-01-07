package com.wexec.sempati.feature.main.profile

import com.wexec.sempati.core.common.model.PatchUserRequest
import com.wexec.sempati.core.common.model.PostItem

sealed class ProfileIntent {
    data class SetUserName(val userName: String) : ProfileIntent()
    data class SetUserBio(val userBio: String) : ProfileIntent()
    data class SetUserAvatar(val userAvatar: String) : ProfileIntent()

    data object DeleteUser : ProfileIntent()

    data class SetPassword(val currentPassword: String, val newPassword: String) : ProfileIntent()
    data class PatchUser(val patchUserRequest: PatchUserRequest) : ProfileIntent()
    data object Refresh : ProfileIntent()
    data object LogOut : ProfileIntent()
}