package com.wexec.sempati.feature.main.profile.profiledetail

import com.wexec.sempati.core.common.model.PostItem

sealed class ProfileDetailIntent {

    data class Refresh(val id: Int) : ProfileDetailIntent()
    data class SetSelectedPet(val selectedPet: Int) : ProfileDetailIntent()
    data class SetSelectedPost(val selectedPost: PostItem) : ProfileDetailIntent()

}