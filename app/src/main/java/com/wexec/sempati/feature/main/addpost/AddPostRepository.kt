package com.wexec.sempati.feature.main.addpost

interface AddPostRepository {
    suspend fun createPost(state: AddPostDataState): Result<Unit>
    suspend fun getAnimalDetails(animalId: Int): Result<AnimalDetails>
}