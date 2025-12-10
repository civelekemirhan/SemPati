package com.wexec.sempati.feature.main.addpost

import com.wexec.sempati.core.common.api.AddPostApiService
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

data class AnimalDetails(
    val name: String,
    val age: String,
    val breed: String,
    val vaccineStatus: String,
    val spayedStatus: String,
    val notes: String
)

class AddPostRepositoryImpl @Inject constructor(
    private val apiService: AddPostApiService
) : AddPostRepository {

    override suspend fun getAnimalDetails(animalId: Int): Result<AnimalDetails> {
        return try {

            kotlinx.coroutines.delay(500)

            val mockDetails = AnimalDetails(
                name = "Maxi (ID: $animalId)",
                age = "2 Yaş",
                breed = "Golden Retriever",
                vaccineStatus = "Tam Aşılı",
                spayedStatus = "Evet",
                notes = "Oyun oynamayı çok sever. Detaylar ID $animalId"
            )
            Result.success(mockDetails)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    override suspend fun createPost(state: AddPostDataState): Result<Unit> {


        kotlinx.coroutines.delay(1000)


        return Result.success(Unit)


    }


    private fun String.toRequestBody(): RequestBody {
        return this.toRequestBody("text/plain".toMediaType())
    }

    private fun createDummyImageParts(urls: List<String>): List<MultipartBody.Part> {
        return urls.mapIndexed { index, url ->
            val dummyContent = "Image data for $url".toRequestBody("image/jpeg".toMediaType())
            MultipartBody.Part.createFormData("images", "image_$index.jpg", dummyContent)
        }
    }
}