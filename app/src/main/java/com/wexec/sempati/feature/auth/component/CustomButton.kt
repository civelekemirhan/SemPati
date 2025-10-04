package com.wexec.sempati.feature.auth.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wexec.sempati.ui.theme.dimensions // 👈 Import ekle

@Composable
fun CustomButton(
    modifier: Modifier = Modifier,
    text: String = "Button",
    backgroundColor: Color = Color.Red,
    textColor: Color = Color.White,
    enabled: Boolean = true,
    onClick: () -> Unit = {}
) {
    val dimensions = MaterialTheme.dimensions

    Button(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensions.buttonHeight),
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(),
        shape = RoundedCornerShape(dimensions.cornerRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp
        )
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = if (enabled) backgroundColor
                    else backgroundColor.copy(alpha = 0.5f)
                )
                .fillMaxWidth()
                .heightIn(min = dimensions.buttonHeight)
                .padding(
                    horizontal = dimensions.paddingMedium,
                    vertical = dimensions.paddingSmall
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontWeight = FontWeight.Bold,
                fontSize = dimensions.fontSizeMedium,
                color = if (enabled) textColor
                else textColor.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
@Preview(showBackground = true, showSystemUi = true)
fun CustomButtonPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        CustomButton(text = "Login") {
        }
    }
}