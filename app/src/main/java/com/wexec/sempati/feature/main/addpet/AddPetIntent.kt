package com.wexec.sempati.feature.main.addpet

import android.net.Uri
import okhttp3.MultipartBody

sealed class AddPetIntent {
    data class SetPetName(val petName: String) : AddPetIntent()
    data class SetPetAge(val petAge: String) : AddPetIntent()
    data class SetPetGender(val petGender: String) : AddPetIntent()
    data class SetPetGenus(val petGenus: String) : AddPetIntent()
    data class SetPetBreed(val petBreed: String) : AddPetIntent()

    data class SetPetImage(
        val uri: Uri,
        val part: MultipartBody.Part
    ) : AddPetIntent()

    data class SetIsNeutered(val isNeutered: Boolean) : AddPetIntent()
    object CreatePet : AddPetIntent()
}
