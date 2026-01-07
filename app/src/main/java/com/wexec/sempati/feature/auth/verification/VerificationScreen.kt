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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wexec.sempati.R
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.feature.auth.component.CustomButton
import com.wexec.sempati.feature.auth.register.GenderType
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

    val bgSoftLavender = Color(0xFFFFFFFF)
    val deepElegantPurple = Color(0xFF4B2C5E)
    val customActionColor = Color(0xFF964880)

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
        containerColor = bgSoftLavender,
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
                        tint = deepElegantPurple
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
                .padding(horizontal = 32.dp)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {


            Spacer(modifier = Modifier.height(24.dp))
            androidx.compose.foundation.Image(
                painter = painterResource(id = R.drawable.group__2_),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(width = 160.dp, height = 50.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Doğrulama Kodu",
                fontFamily = robotoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 22.sp,
                color = deepElegantPurple
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Lütfen $email adresine gönderilen 6 haneli kodu giriniz.",
                fontFamily = robotoFontFamily,
                fontSize = 14.sp,
                color = deepElegantPurple.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            OtpTextField(
                otpText = uiDataState.value.verificationCode,
                onOtpTextChange = { value, _ ->
                    verificationViewModel.onIntent(
                        VerificationIntent.VerificationCodeChange(value)
                    )
                },
                deepElegantPurple = deepElegantPurple,
                customActionColor = customActionColor
            )

            Spacer(modifier = Modifier.height(36.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 12.dp,
                        shape = RoundedCornerShape(25.dp),
                        ambientColor = customActionColor,
                        spotColor = customActionColor.copy(alpha = 0.8f)
                    )
            ) {
                CustomButton(
                    text = "Doğrula",
                    backgroundColor = if (uiDataState.value.isTimerExpired)
                        Color.Gray else customActionColor,
                    enabled = !uiDataState.value.isTimerExpired &&
                            uiDataState.value.verificationCode.length == 6
                ) {
                    verificationViewModel.onIntent(
                        VerificationIntent.Verify(email, isPasswordReset)
                    )
                }
            }

            if (uiDataState.value.isTimerExpired) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Doğrulama süresi doldu.",
                    fontSize = 12.sp,
                    color = Color.Red.copy(alpha = 0.7f),
                    fontFamily = robotoFontFamily
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (uiDataState.value.isTimerExpired)
                        "Kod gelmedi mi? "
                    else "Kalan Süre: ",
                    fontSize = 13.sp,
                    fontFamily = robotoFontFamily,
                    color = deepElegantPurple.copy(alpha = 0.6f)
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
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(customActionColor.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Tekrar Gönder",
                            fontFamily = robotoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = customActionColor
                        )
                    }
                } else {
                    Text(
                        text = uiDataState.value.timerText,
                        fontWeight = FontWeight.Bold,
                        color = customActionColor
                    )
                }
            }
        }
    }
}

@Composable
fun OtpTextField(
    otpText: String,
    onOtpTextChange: (String, Boolean) -> Unit,
    deepElegantPurple: Color,
    customActionColor: Color
) {
    BasicTextField(
        value = otpText,
        onValueChange = {
            if (it.length <= 6) {
                onOtpTextChange(it, it.length == 6)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        cursorBrush = SolidColor(customActionColor),
        decorationBox = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                // Boşluğu biraz azalttık ki küçük ekranlarda kutular çok küçülmesin
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(6) { index ->
                    val char = otpText.getOrNull(index)?.toString() ?: ""
                    val isFocused = otpText.length == index

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.83f)
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(16.dp),
                                ambientColor = customActionColor.copy(alpha = 0.2f),
                                spotColor = customActionColor.copy(alpha = 0.35f)
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = if (isFocused) 2.dp else 1.dp,
                                color = if (isFocused)
                                    customActionColor
                                else deepElegantPurple.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = deepElegantPurple,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    )
}