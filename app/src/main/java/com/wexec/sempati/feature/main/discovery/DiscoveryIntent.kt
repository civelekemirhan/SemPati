package com.wexec.sempati.feature.main.discovery

import com.wexec.sempati.feature.main.discovery.component.data.Post

sealed class DiscoveryIntent {

    data class SetPostFilterType(val postType: Post.PostType? = null) : DiscoveryIntent()

    data class SetLike(val postId: Long) : DiscoveryIntent()

    data class MakeComment(val postId: Long, val comment: String) : DiscoveryIntent()

    data class DeleteComment(val postId: Int, val commentId: Int) : DiscoveryIntent()

    object LoadNextPage : DiscoveryIntent()

    object Refresh : DiscoveryIntent()

}