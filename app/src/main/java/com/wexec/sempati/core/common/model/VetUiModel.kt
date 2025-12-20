package com.wexec.sempati.core.common.model

data class VetUiModel(
    val id: String,
    val name: String,
    val lat: Double,
    val lng: Double,
    val address: String?
)
