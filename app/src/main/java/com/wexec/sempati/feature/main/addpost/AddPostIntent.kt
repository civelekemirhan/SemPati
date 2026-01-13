package com.wexec.sempati.feature.main.addpost

import android.content.Context
import android.net.Uri
import com.wexec.sempati.core.common.model.PetDto
import com.wexec.sempati.feature.main.discovery.component.data.Post
import okhttp3.MultipartBody

sealed class AddPostIntent {

    data class SetPostType(val type: Post.PostType) : AddPostIntent()
    data class SetDescription(val description: String) : AddPostIntent()

    data class ProcessMedia(
        val context: Context,
        val uris: List<Uri>
    ) : AddPostIntent()

    data class AddMedia(
        val uri: Uri,
        val part: MultipartBody.Part
    ) : AddPostIntent()

    data class RemoveMedia(val uri: Uri) : AddPostIntent()

    data class ToggleAnimal(val pet: PetDto) : AddPostIntent()

    data class SetLocationPermission(val granted: Boolean) : AddPostIntent()
    data class SetMediaPermission(val granted: Boolean) : AddPostIntent()

    data class SetLocation(
        val latitude: String,
        val longitude: String
    ) : AddPostIntent()

    data object Refresh : AddPostIntent()
    data object CreatePost : AddPostIntent()

    object ConfirmCreatePost : AddPostIntent()
    object ClearLocationAndCreatePost : AddPostIntent()

    object ClearLocation : AddPostIntent()
}