package com.wexec.sempati.feature.main.petstory

import okhttp3.MultipartBody

sealed class PetStoryIntent {
    data class LoadPetStories(val petId: Int) : PetStoryIntent()
    data class DeletePet(val petId: Int) : PetStoryIntent()

    data class SubmitUpdate(
        val name: String,
        val genus: String,
        val breed: String,
        val age: String,
        val isNeutered: Boolean,
        val image: MultipartBody.Part? = null
    ) : PetStoryIntent()
}