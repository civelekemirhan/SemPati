package com.wexec.sempati.feature.auth.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wexec.sempati.ui.theme.colorTextField
import com.wexec.sempati.ui.theme.dimensions

@Composable
fun CustomTextField(
    value: String = "",
    placeHolderText: String = "Enter Text",
    onValueChange: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val dimensions = MaterialTheme.dimensions // 👈 Kullan

    OutlinedTextField(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensions.textFieldHeight), // 👈 Responsive
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        placeholder = {
            Text(text = placeHolderText)
        },
        shape = RoundedCornerShape(dimensions.cornerRadius), // 👈 Responsive
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            disabledBorderColor = Color.Transparent,
            focusedContainerColor = MaterialTheme.colorScheme.colorTextField,
            unfocusedContainerColor = MaterialTheme.colorScheme.colorTextField,
            cursorColor = Color.Black,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black
        )
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CustomTextFieldPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        CustomTextField()
    }

}