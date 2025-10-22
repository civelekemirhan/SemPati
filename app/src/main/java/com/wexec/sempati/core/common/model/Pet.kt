package com.wexec.sempati.core.common.model

data class Pet(
    val id: Int,
    val name: String,
    val breed: String,
    val age: Int,
    val gender: String,
    val description: String,
    val images: List<String>
)