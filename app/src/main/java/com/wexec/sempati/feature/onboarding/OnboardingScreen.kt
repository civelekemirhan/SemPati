package com.wexec.sempati.feature.onboarding



import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(onNavigate: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = " Hoş Geldin! Bu Onboarding Ekranı")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                onNavigate()
            }) {
                Text("Devam Et")
            }
        }
    }
}
