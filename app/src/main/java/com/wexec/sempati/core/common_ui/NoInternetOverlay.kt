package com.wexec.sempati.core.common_ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NoInternetOverlay(isVisible: Boolean) {
    if (isVisible) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .clickable(enabled = false) {},
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Buraya bir ikon ekleyebilirsiniz
                // Icon(painter = painterResource(id = R.drawable.ic_no_wifi), contentDescription = null)

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "İnternet Bağlantısı Yok",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Lütfen bağlantınızı kontrol edin.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}