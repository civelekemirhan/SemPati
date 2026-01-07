package com.wexec.sempati.feature.main.discovery.component.reels


// Intent
sealed interface ReelsIntent {
    data object LoadNextPage : ReelsIntent
    data class LikePost(val postId: Long) : ReelsIntent
    data class MakeComment(val postId: Long, val comment: String) : ReelsIntent
    data class DeleteComment(val postId: Int, val commentId: Int) : ReelsIntent
}