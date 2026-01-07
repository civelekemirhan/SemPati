package com.wexec.sempati.feature.main.map

import com.wexec.sempati.core.common.model.PlaceResult
import com.wexec.sempati.core.common.model.PostItem
import com.wexec.sempati.core.common.model.PostResponseDto
import com.wexec.sempati.core.common.model.VetUiModel
import com.wexec.sempati.feature.main.addpost.AddPostIntent

data class MapDataState(
    val selectedTab: Int = 0,
    val selectedVet: PlaceResult? = null,
    val selectedPost: PostItem? = null,
    val vets: List<PlaceResult> = emptyList(),
    val posts: List<PostItem>? = emptyList()
)