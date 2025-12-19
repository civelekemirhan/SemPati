package com.wexec.sempati.feature.main.petstory

data class PetStoryDataState(
    val imageUrls: List<String> = emptyList(),
    val petName: String = "",
)