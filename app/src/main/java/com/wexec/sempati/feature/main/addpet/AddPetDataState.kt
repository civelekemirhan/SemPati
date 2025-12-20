package com.wexec.sempati.feature.main.addpet

import android.net.Uri
import okhttp3.MultipartBody

data class AddPetDataState(
    val petName: String = "",
    val petAge: String = "",
    val petGender: String = "",
    val petGenus: String = "",
    val petBreed: String = "",
    val petProfilePictureUrl: MultipartBody.Part? = null,
    val petImageUri: Uri? = null,
    val isNeutered: Boolean = false,
)