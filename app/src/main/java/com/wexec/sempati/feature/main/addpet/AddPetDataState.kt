package com.wexec.sempati.feature.main.addpet

data class AddPetDataState(
    val petName: String = "",
    val petAge: String = "",
    val petGender: String = "",
    val petGenus: String = "",
    val petBreed: String = "",
    val petProfilePictureUrl: String = "",
    val isNeutered: Boolean = false,
    val isSaving: Boolean = false,
    val saveSuccessful: Boolean = false
)