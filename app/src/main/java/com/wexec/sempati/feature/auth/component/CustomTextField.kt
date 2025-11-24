package com.wexec.sempati.feature.auth.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wexec.sempati.R
import com.wexec.sempati.ui.theme.colorBackgroundWelcome
import com.wexec.sempati.ui.theme.colorGrayTone
import com.wexec.sempati.ui.theme.colorTextField
import com.wexec.sempati.ui.theme.dimensions

@Composable
fun CustomTextField(
    value: String = "",
    placeHolderText: String = "Enter Text",
    onValueChange: (String) -> Unit = {},
    @DrawableRes trailingIcon: Int? = null,
    onTrailingIconClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    isPasswordField: Boolean = false
) {
    val dimensions = MaterialTheme.dimensions
    var passwordVisibility by remember { mutableStateOf(false) }

    OutlinedTextField(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensions.textFieldHeight),
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        placeholder = {
            Text(
                text = placeHolderText,
                color = MaterialTheme.colorScheme.colorGrayTone
            )
        },
        shape = RoundedCornerShape(dimensions.cornerRadius),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            disabledBorderColor = Color.Transparent,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = Color.Black,
            focusedTextColor = Color.Black,
            unfocusedTextColor = MaterialTheme.colorScheme.colorGrayTone
        ),
        visualTransformation = if (isPasswordField && !passwordVisibility)
            PasswordVisualTransformation()
        else
            VisualTransformation.None,
        trailingIcon = {
            when {
                isPasswordField -> {
                    val iconRes = if (passwordVisibility)
                        R.drawable.visibility_icon
                    else
                        R.drawable.visibility_off_icon

                    IconButton(onClick = { passwordVisibility = !passwordVisibility }) {
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = "Toggle password visibility",
                            tint = MaterialTheme.colorScheme.colorGrayTone
                        )
                    }
                }

                trailingIcon != null -> {
                    IconButton(onClick = { onTrailingIconClick?.invoke() }) {
                        Icon(
                            painter = painterResource(trailingIcon),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.colorGrayTone
                        )
                    }
                }
            }
        }
    )
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CustomTextFieldPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.colorBackgroundWelcome)
            .padding(10.dp)
    ) {
        CustomTextField()
    }

}