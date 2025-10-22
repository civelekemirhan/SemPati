package com.wexec.sempati.core.common.model

import org.w3c.dom.Comment

data class Post(
    val id: Int,
    val title: String,
    val content: String,
    val author: String,
    val badges: List<String>, //BadgeType
    val date: String,
    val likes: Int,
    val comments: List<Comment>
)