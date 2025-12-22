package com.wexec.sempati.feature.main.postdetail

sealed class PostDetailIntent {
    data class LoadPostDetail(val postId: Int) : PostDetailIntent()
}