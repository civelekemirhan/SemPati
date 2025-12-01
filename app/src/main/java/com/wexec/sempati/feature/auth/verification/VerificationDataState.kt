package com.wexec.sempati.feature.auth.verification

data class VerificationDataState(
    val verificationCode: String = "",
    val timerText: String = "02:00",
    val isTimerExpired: Boolean = false
)