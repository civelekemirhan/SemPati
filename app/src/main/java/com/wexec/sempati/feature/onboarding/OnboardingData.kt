package com.wexec.sempati.feature.onboarding

import androidx.compose.ui.graphics.Color
import com.wexec.sempati.R


val Page1Color = Color(0xFFB7ABFD)
val Page2Color = Color(0xFFF069A4)
val Page3Color = Color(0xFFEFB491)
val NavAreaColor = Color(0xFFEAEAEA)


data class OnboardingItem(
    val backgroundColor: Color,
    val title: String,
    val description: String,
    val image: Int
)


val onboardingData = listOf(
    OnboardingItem(
        backgroundColor = Page1Color,
        title = "SEMPATİ'YE\nHOŞGELDİNİZ...",
        description = "Evcil hayvanınızın tüm anılarını kaydedin ve onları her zaman yanınızda görün.",
        image = R.drawable.onboarding1
    ),
    OnboardingItem(
        backgroundColor = Page2Color,
        title = "Hayvan Dostlarınızı Keşfedin",
        description = "Sempati ile güvenilir bakıcılar bulun, diğer hayvanseverlerle tanışın ve paylaşımda bulunun",
        image = R.drawable.onboarding2
    ),
    OnboardingItem(
        backgroundColor = Page3Color,
        title = "Kayıp Hayvanlara\nYardım Edin",
        description = "Evcil hayvanınızın fotoğraf ve videolarını kaydedin, diğer kullanıcılarla paylaşın",
        image = R.drawable.onboarding3
    )
)
