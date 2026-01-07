package com.wexec.sempati.feature.main.discovery

import com.wexec.sempati.core.common.model.PostItem
import com.wexec.sempati.feature.main.discovery.component.data.Post

data class DiscoveryDataState(
    val postList: List<PostItem> = emptyList(),
    val postType: Post.PostType? = null,
    val page: Int = 0,
    val isLastPage: Boolean = false,
    val isLoadingMore: Boolean = false,
    val seed: String? = null,
    val currentUserId: Int? = null
)
