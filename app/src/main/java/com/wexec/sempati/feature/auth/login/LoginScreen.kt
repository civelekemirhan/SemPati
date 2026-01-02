package com.wexec.sempati.feature.auth.login

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onNavigateToMain: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    loginViewModel: LoginViewModel = hiltViewModel()
) {
    val uiState = loginViewModel.uiState.collectAsStateWithLifecycle()
    val uiDataState = loginViewModel.uiDataState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scrollState = rememberScrollState()


    val bgSoftLavender = Color(0xFFFFFFFF)
    val deepElegantPurple = Color(0xFF4B2C5E)
    val customActionColor = Color(0xFF964880)

    UiStateHandler(
        viewModel = loginViewModel,
        uiState = uiState.value,
        onSuccess = {
            onNavigateToMain()
        },
        onError = { error ->
            val errorData = error as UiState.Error<*>
            Toast.makeText(
                context,
                errorData.message.toString(),
                Toast.LENGTH_SHORT
            ).show()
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


            Image(
                modifier = Modifier
                    .width(180.dp)
                    .height(80.dp),
                painter = painterResource(id = R.drawable.group__2_),
                contentDescription = "App Logo",
                contentScale = ContentScale.Fit
            )

            Text(
                text = "GİRİŞ YAP",
                fontFamily = robotoFontFamily,
                fontWeight = FontWeight.Light,
                fontSize = 15.sp,
                letterSpacing = 1.sp,
                color = deepElegantPurple.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(50.dp))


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
                        .border(
                            width = 1.2.dp,
                            color = deepElegantPurple.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    CustomTextField(
                        value = uiDataState.value.userMail,
                        placeHolderText = "E-posta",
                        onValueChange = {
                            loginViewModel.onIntent(
                                LoginIntent.UsernameChanged(it)
                            )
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
                        .border(
                            width = 1.2.dp,
                            color = deepElegantPurple.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    CustomTextField(
                        value = uiDataState.value.password,
                        placeHolderText = "Şifre",
                        isPasswordField = true,
                        onValueChange = {
                            loginViewModel.onIntent(
                                LoginIntent.PasswordChanged(it)
                            )
                        }
                    )
                }
            }


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onNavigateToForgotPassword) {
                    Text(
                        text = "Şifremi Unuttum",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = deepElegantPurple.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))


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
                    text = "Giriş Yap",
                    backgroundColor = customActionColor
                ) {
                    loginViewModel.onIntent(LoginIntent.Login)
                }
            }


            Row(
                modifier = Modifier.padding(top = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(
                    modifier = Modifier.scale(0.7f),
                    checked = uiDataState.value.rememberMe,
                    onCheckedChange = {
                        loginViewModel.onIntent(
                            LoginIntent.RememberMeChanged(it)
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = customActionColor,
                        uncheckedBorderColor = deepElegantPurple.copy(alpha = 0.3f)
                    )
                )
                Text(
                    text = "Beni hatırla",
                    fontSize = 13.sp,
                    fontFamily = robotoFontFamily,
                    color = deepElegantPurple.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(48.dp))


            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Henüz üye değil misin? ",
                    color = deepElegantPurple.copy(alpha = 0.5f),
                    fontSize = 14.sp
                )
                TextButton(
                    onClick = onNavigateToRegister,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Hesap Aç",
                        fontWeight = FontWeight.Bold,
                        color = customActionColor,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
