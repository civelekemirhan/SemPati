package com.wexec.sempati.feature.main.addpost

import com.wexec.sempati.feature.main.component.data.Post

sealed class AddPostIntent {

    data class SetPostType(val type: Post.PostType) : AddPostIntent()

    data class SetDescription(val description: String) : AddPostIntent()

    data class SetAnimal(val animalId: Int) : AddPostIntent()

    data object UnselectAnimal : AddPostIntent()


    data class SetMedia(val media: List<String>) : AddPostIntent()

    data class SetLocation(val location: String) : AddPostIntent()


    data class SetLocationPermission(val isGranted: Boolean) : AddPostIntent()
    data class RemoveMedia(val mediaUrl: String) : AddPostIntent()
    data class SetAnimalName(val name: String) : AddPostIntent()
    data class SetAnimalAge(val age: String) : AddPostIntent()
    data class SetAnimalBreed(val breed: String) : AddPostIntent()
    data class SetVaccineStatus(val status: String) : AddPostIntent()
    data class SetSpayedStatus(val status: String) : AddPostIntent()
    data class SetAnimalNotes(val notes: String) : AddPostIntent()

    data object CreatePost : AddPostIntent()
}
