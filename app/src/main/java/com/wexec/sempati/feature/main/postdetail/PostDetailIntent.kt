package com.wexec.sempati.feature.main.postdetail

sealed class PostDetailIntent {
    data class LoadPostDetail(val postId: Int) : PostDetailIntent()
    data class SetLike(val postId: Int) : PostDetailIntent()
    data class MakeComment(val postId: Int, val comment: String) : PostDetailIntent()
    data class DeleteComment(val commentId: Int) : PostDetailIntent()

    data class DeletePost(val postId: Int) : PostDetailIntent()
}