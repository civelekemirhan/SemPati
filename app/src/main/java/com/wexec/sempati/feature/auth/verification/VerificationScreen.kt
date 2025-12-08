package com.wexec.sempati.feature.auth.verification

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.feature.auth.component.CustomButton
import com.wexec.sempati.feature.auth.register.GenderType
import com.wexec.sempati.ui.theme.colorBackgroundAuthBtn
import com.wexec.sempati.ui.theme.colorBackgroundWelcome
import com.wexec.sempati.ui.theme.colorGrayTone
import com.wexec.sempati.ui.theme.colorOrange
import com.wexec.sempati.ui.theme.dimensions
import com.wexec.sempati.ui.theme.robotoFontFamily

@Composable
fun VerificationScreen(
    email: String?,
    gender: GenderType?,
    username: String?,
    password: String?,
    confirmPassword: String?,
    isPasswordReset: Boolean? = false,
    onBack: () -> Unit,
    onNavigateToMain: () -> Unit,
    onNavigateToNewPassword: (resetToken: String) -> Unit,
    verificationViewModel: VerificationViewModel = hiltViewModel()
) {
    val uiState = verificationViewModel.uiState.collectAsStateWithLifecycle()
    val uiDataState = verificationViewModel.uiDataState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    UiStateHandler(
        viewModel = verificationViewModel,
        uiState = uiState.value,
        onSuccess = { success ->
            val successState = success as UiState.Success<*>
            successState.message?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            }
            Log.d("VerificationScreen", "Success: ${successState.data}")
            when (isPasswordReset) {
                true -> onNavigateToNewPassword(successState.data.toString())
                else -> onNavigateToMain()
            }
        },
        onError = { error ->
            val errorState = error as UiState.Error<*>
            errorState.message?.let {
                Toast.makeText(context, it.toString(), Toast.LENGTH_SHORT).show()
            }
        }
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.colorBackgroundWelcome,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color.Black
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(innerPadding)
                .padding(horizontal = MaterialTheme.dimensions.paddingLarge)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Doğrulama Kodu",
                fontFamily = robotoFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = MaterialTheme.dimensions.fontSizeExtraExtraLarge,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(MaterialTheme.dimensions.paddingSmall))

            Text(
                text = "Lütfen $email adresine gönderilen 6 haneli kodu giriniz.",
                fontFamily = robotoFontFamily,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.colorGrayTone
            )

            Spacer(modifier = Modifier.height(40.dp))

            OtpTextField(
                otpText = uiDataState.value.verificationCode,
                onOtpTextChange = { value, _ ->
                    verificationViewModel.onIntent(VerificationIntent.VerificationCodeChange(value))
                }
            )

            Spacer(modifier = Modifier.height(40.dp))

            CustomButton(
                text = "Doğrula",
                backgroundColor = if (uiDataState.value.isTimerExpired) Color.Gray else MaterialTheme.colorScheme.colorBackgroundAuthBtn,
                enabled = !uiDataState.value.isTimerExpired && uiDataState.value.verificationCode.length == 6
            ) {
                verificationViewModel.onIntent(VerificationIntent.Verify(email, isPasswordReset))
            }

            if (uiDataState.value.isTimerExpired) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Doğrulama süresi doldu.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    fontFamily = robotoFontFamily
                )
            }

            Spacer(modifier = Modifier.height(MaterialTheme.dimensions.paddingMedium))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (uiDataState.value.isTimerExpired) "Kod gelmedi mi? " else "Kalan Süre: ",
                    fontFamily = robotoFontFamily,
                    fontSize = MaterialTheme.dimensions.fontSizeMedium,
                    color = MaterialTheme.colorScheme.colorGrayTone
                )

                if (uiDataState.value.isTimerExpired) {
                    TextButton(
                        onClick = {
                            verificationViewModel.onIntent(
                                VerificationIntent.Resend(
                                    email = email,
                                    gender = gender,
                                    username = username,
                                    password = password,
                                    confirmPassword = confirmPassword,
                                    isPasswordReset = isPasswordReset
                                )
                            )
                        }
                    ) {
                        Text(
                            text = "Tekrar Gönder",
                            fontFamily = robotoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = MaterialTheme.dimensions.fontSizeMedium,
                            color = MaterialTheme.colorScheme.colorOrange
                        )
                    }
                } else {
                    Text(
                        text = uiDataState.value.timerText,
                        fontFamily = robotoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = MaterialTheme.dimensions.fontSizeMedium,
                        color = MaterialTheme.colorScheme.colorOrange
                    )
                }
            }
        }
    }
}

@Composable
fun OtpTextField(
    otpText: String,
    onOtpTextChange: (String, Boolean) -> Unit
) {
    BasicTextField(
        value = otpText,
        onValueChange = {
            if (it.length <= 6) {
                onOtpTextChange(it, it.length == 6)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.colorOrange),
        decorationBox = {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(6) { index ->
                    val char = when {
                        index >= otpText.length -> ""
                        else -> otpText[index].toString()
                    }

                    val isFocused = otpText.length == index

                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .height(60.dp)
                            .padding(horizontal = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(
                                width = if (isFocused) 2.dp else 1.dp,
                                color = if (isFocused) MaterialTheme.colorScheme.colorOrange else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    )
}