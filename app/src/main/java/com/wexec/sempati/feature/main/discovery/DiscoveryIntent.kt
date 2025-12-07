package com.wexec.sempati.feature.main.discovery

import com.wexec.sempati.feature.main.component.data.Post

sealed class DiscoveryIntent {

    data class SetPostFilterType(val postType: Post.PostType? = null) : DiscoveryIntent()

    object LoadNextPage : DiscoveryIntent()

    object Refresh : DiscoveryIntent()

}