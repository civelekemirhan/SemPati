package com.wexec.sempati.feature.main.petstory

sealed class PetStoryIntent {
    data class LoadPetStories(val petId: Int) : PetStoryIntent()
}