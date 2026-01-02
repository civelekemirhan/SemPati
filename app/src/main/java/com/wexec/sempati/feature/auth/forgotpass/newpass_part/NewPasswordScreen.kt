package com.wexec.sempati.feature.auth.forgotpass.newpass_part

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wexec.sempati.R
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.feature.auth.component.CustomButton
import com.wexec.sempati.feature.auth.component.CustomTextField
import com.wexec.sempati.ui.theme.robotoFontFamily

@Composable
fun NewPasswordScreen(
    onNavigateToLogin: () -> Unit,
    resetToken: String? = null,
    newPasswordViewModel: NewPasswordViewModel = hiltViewModel()
) {
    val uiState = newPasswordViewModel.uiState.collectAsStateWithLifecycle()
    val uiDataState = newPasswordViewModel.uiDataState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val bgSoftLavender = Color(0xFFFFFFFF)
    val deepElegantPurple = Color(0xFF4B2C5E)
    val customActionColor = Color(0xFF964880)

    UiStateHandler(
        viewModel = newPasswordViewModel,
        uiState = uiState.value,
        onSuccess = { success ->
            val successState = success as UiState.Success<*>
            successState.message?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            }
            onNavigateToLogin()
        },
        onError = { error ->
            val errorState = error as UiState.Error<*>
            errorState.message?.let {
                Toast.makeText(context, it.toString(), Toast.LENGTH_SHORT).show()
            }
            Log.d("NewPasswordScreen", "Error: ${errorState.message}")
        }
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = bgSoftLavender
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .imePadding()
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {


            Spacer(modifier = Modifier.height(24.dp))
            Image(
                modifier = Modifier
                    .width(160.dp)
                    .height(50.dp),
                painter = painterResource(id = R.drawable.group__2_),
                contentDescription = "App Logo",
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Yeni Şifre",
                fontFamily = robotoFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                color = deepElegantPurple,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Lütfen hesabınız için yeni bir şifre belirleyin.",
                fontFamily = robotoFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                color = deepElegantPurple.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(16.dp),
                            ambientColor = customActionColor.copy(alpha = 0.25f),
                            spotColor = customActionColor.copy(alpha = 0.4f)
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                ) {
                    CustomTextField(
                        value = uiDataState.value.password,
                        placeHolderText = "Yeni Şifre",
                        isPasswordField = true,
                        onValueChange = {
                            newPasswordViewModel.onIntent(NewPasswordIntent.PasswordChanged(it))
                        }
                    )
                }


                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(16.dp),
                            ambientColor = customActionColor.copy(alpha = 0.25f),
                            spotColor = customActionColor.copy(alpha = 0.4f)
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                ) {
                    CustomTextField(
                        value = uiDataState.value.confirmPassword,
                        placeHolderText = "Şifre Tekrar",
                        isPasswordField = true,
                        onValueChange = {
                            newPasswordViewModel.onIntent(
                                NewPasswordIntent.ConfirmPasswordChanged(it)
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .shadow(
                        elevation = 12.dp,
                        shape = RoundedCornerShape(25.dp),
                        ambientColor = customActionColor,
                        spotColor = customActionColor.copy(alpha = 0.8f)
                    )
            ) {
                CustomButton(
                    text = "Şifreyi Güncelle",
                    backgroundColor = customActionColor,
                    enabled = uiDataState.value.password.isNotEmpty() &&
                            uiDataState.value.confirmPassword.isNotEmpty()
                ) {
                    newPasswordViewModel.onIntent(NewPasswordIntent.Submit(resetToken))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
