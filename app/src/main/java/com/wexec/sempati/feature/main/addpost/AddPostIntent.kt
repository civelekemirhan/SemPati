package com.wexec.sempati.feature.main.addpost

import com.wexec.sempati.core.common.util.ApiConstants
import com.wexec.sempati.feature.main.component.discovery.PostType

sealed class AddPostIntent {
    data class SetPostType(val postType: PostType) : AddPostIntent()
    data class SetAnimal(val animalId: Int) : AddPostIntent()
    data class SetDescription(val description: String) : AddPostIntent()
    data class SetMediaUrls(val mediaUrls: List<String>) : AddPostIntent()
    object CreatePost : AddPostIntent()
}