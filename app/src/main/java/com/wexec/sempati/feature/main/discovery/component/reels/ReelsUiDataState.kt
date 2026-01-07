package com.wexec.sempati.feature.main.discovery.component.reels

import com.wexec.sempati.core.common.model.PostItem

data class ReelsUiDataState(
    val reelsList: List<PostItem> = emptyList(),
    val page: Int = 0,
    val isLastPage: Boolean = false,
    val isLoading: Boolean = false,
    val currentUserId: String? = null,
    val seed: String? = null
)
