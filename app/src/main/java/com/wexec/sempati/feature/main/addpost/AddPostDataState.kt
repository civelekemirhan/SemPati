package com.wexec.sempati.feature.main.addpost

import android.net.Uri
import com.wexec.sempati.core.common.model.PetDto
import com.wexec.sempati.feature.main.discovery.component.data.Post
import okhttp3.MultipartBody

data class AddPostDataState(
    val selectedPostType: Post.PostType = Post.PostType.STANDART_POST,
    val selectedMediaUris: List<Uri> = emptyList(),
    val selectedMediaParts: List<MultipartBody.Part> = emptyList(),
    val pets: List<PetDto> = emptyList(),
    val selectedAnimals: List<PetDto> = emptyList(),
    val description: String = "",
    val latitude: String? = null,
    val longitude: String? = null,
    val isLocationPermissionAsked: Boolean = false,
    val isLocationPermissionGranted: Boolean = false,
    val isMediaPermissionAsked: Boolean = false,
    val isMediaPermissionGranted: Boolean = false
)