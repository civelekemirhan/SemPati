package com.wexec.sempati.feature.main.addpet

sealed class AddPetIntent {
    data class SetPetName(val petName: String) : AddPetIntent()
    data class SetPetAge(val petAge: String) : AddPetIntent()
    data class SetPetGender(val petGender: String) : AddPetIntent()
    data class SetPetGenus(val petGenus: String) : AddPetIntent()
    data class SetPetBreed(val petBreed: String) : AddPetIntent()
    data class SetPetProfilePictureUrl(val petProfilePictureUrl: String) : AddPetIntent()
    data class SetIsNeutered(val isNeutered: Boolean) : AddPetIntent()
    data object CreatePet : AddPetIntent()
}