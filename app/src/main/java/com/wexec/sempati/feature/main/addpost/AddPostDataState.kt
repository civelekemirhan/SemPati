package com.wexec.sempati.feature.main.addpost

import com.wexec.sempati.feature.main.component.discovery.PostType

data class AddPostDataState(
    val selectedPostType: PostType = PostType.NORMAL,
    val selectedAnimal: Int? = null,
    val description: String = "",
    val selectedMediaUrls: List<String> = emptyList()
)