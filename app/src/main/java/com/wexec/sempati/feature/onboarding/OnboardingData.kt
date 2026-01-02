package com.wexec.sempati.feature.onboarding

import androidx.compose.ui.graphics.Color
import com.wexec.sempati.R

data class OnboardingItem(
    val gradient: List<Color>,
    val title: String,
    val description: String,
    val image: Int
)

val onboardingData = listOf(

    OnboardingItem(
        gradient = listOf(
            Color(0xFF8FC5CC),
            Color(0xFF488D96)
        ),
        title = "SEMPATİ'YE\nHOŞGELDİNİZ...",
        description = "Evcil hayvanınızın tüm anılarını kaydedin ve onları her zaman yanınızda görün.",
        image = R.drawable.onb1
    ),

    OnboardingItem(
        gradient = listOf(
            Color(0xFFF069A4),
            Color(0xFFFBC2DB)
        ),
        title = "Hayvan Dostlarınızı Keşfedin",
        description = "Sempati ile güvenilir bakıcılar bulun, diğer hayvanseverlerle tanışın.",
        image = R.drawable.onb2
    ),

    OnboardingItem(
        gradient = listOf(
            Color(0xFF964880),
            Color(0xFFF6D4EC)
        ),
        title = "Kayıp Hayvanlara\nYardım Edin",
        description = "Fotoğraf ve videolar paylaşarak kayıp hayvanlara destek olun.",
        image = R.drawable.onb3
    )
)
