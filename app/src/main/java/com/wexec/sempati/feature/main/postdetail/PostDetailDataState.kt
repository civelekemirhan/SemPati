package com.wexec.sempati.feature.main.postdetail

import com.wexec.sempati.core.common.model.PostItem

data class PostDetailDataState(
    val postItem: PostItem? = null,
    val currentUserId: Int? = null
)