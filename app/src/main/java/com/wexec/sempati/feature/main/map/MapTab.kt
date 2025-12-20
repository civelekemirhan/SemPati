package com.wexec.sempati.feature.main.map

enum class MapTab(
    val label: String,
    val googleType: String? = null,
    val postType: String? = null
) {
    VETERINARY("Veteriner", googleType = "veterinary_care"),
    PET_SITTER("Ivırzıvırcı", googleType = "pet_store"),
    CARETAKER("İlgilenen", postType = "CARETAKER"),
    ADOPTION("Sahiplendirme", postType = "ADOPTION"),
    LOST("Kayıp", postType = "LOST");
}