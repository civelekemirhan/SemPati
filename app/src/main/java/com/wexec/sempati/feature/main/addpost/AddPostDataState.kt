package com.wexec.sempati.feature.main.addpost

import com.wexec.sempati.feature.main.component.data.Post

data class AddPostDataState(
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val selectedPostType: Post.PostType = Post.PostType.STANDART_POST,

    val selectedMediaUrls: List<String> = emptyList<String>(),

    val selectedAnimal: Int? = null,
    val description: String = "",
    val animalName: String = "",
    val animalAge: String = "",
    val animalBreed: String = "",
    val animalVaccineStatus: String = "",
    val animalSpayed: String = "",
    val animalNotes: String = "",

    val locationString: String? = null,
    val isLocationPermissionGranted: Boolean = false
)