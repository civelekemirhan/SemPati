package com.wexec.sempati.feature.auth.login

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wexec.sempati.R
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.feature.auth.component.CustomButton
import com.wexec.sempati.feature.auth.component.CustomTextField
import com.wexec.sempati.ui.theme.colorBackgroundAuthBtn
import com.wexec.sempati.ui.theme.colorBackgroundWelcome
import com.wexec.sempati.ui.theme.colorGrayTone
import com.wexec.sempati.ui.theme.colorOrange
import com.wexec.sempati.ui.theme.dimensions
import com.wexec.sempati.ui.theme.robotoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginClick: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    loginViewModel: LoginViewModel = hiltViewModel()
) {

    val uiState = loginViewModel.uiState.collectAsStateWithLifecycle()
    val uiDataState = loginViewModel.uiDataState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scrollState = rememberScrollState()


    LaunchedEffect(uiState.value) {
        when (uiState.value) {
            is UiState.Error<*> -> {
                val error = uiState.value as UiState.Error<*>
                error.message?.let {
                    Toast.makeText(context, it.toString(), Toast.LENGTH_SHORT).show()
                }
                Log.d("LoginScreen", "Error")
            }

            UiState.Idle -> {
                Log.d("LoginScreen", "Idle")
            }

            UiState.Loading -> {
                Toast.makeText(context, "Loading", Toast.LENGTH_SHORT).show()
                Log.d("LoginScreen", "Loading")
            }

            is UiState.Success<*> -> {
                Toast.makeText(context, "Success", Toast.LENGTH_SHORT).show()
                Log.d("LoginScreen", "Success")
                onLoginClick
            }
        }
    }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.colorBackgroundWelcome,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .imePadding()
                .background(MaterialTheme.colorScheme.colorBackgroundWelcome)
                .padding(horizontal = MaterialTheme.dimensions.paddingLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = MaterialTheme.dimensions.paddingLarge),
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(horizontal = MaterialTheme.dimensions.paddingLarge),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Giriş Yap",
                        fontFamily = robotoFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = MaterialTheme.dimensions.fontSizeExtraExtraLarge,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.dimensions.paddingSmall))
                    Text(
                        "Bilgilerinizi doldurarak uygulamaya giriş yapın",
                        fontFamily = robotoFontFamily,
                        fontWeight = FontWeight.Normal,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.colorGrayTone
                    )
                }

            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(
                        vertical = MaterialTheme.dimensions.paddingMedium,
                        horizontal = MaterialTheme.dimensions.paddingSmall
                    ),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CustomTextField(
                        value = uiDataState.value.userMail, placeHolderText = "Mail Giriniz",
                        onValueChange = {
                            loginViewModel.onIntent(LoginIntent.UsernameChanged(it))
                        },
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.dimensions.paddingMedium))
                    CustomTextField(
                        value = uiDataState.value.password,
                        onValueChange = {
                            loginViewModel.onIntent(LoginIntent.PasswordChanged(it))
                        },
                        placeHolderText = "Şifre Giriniz",
                        isPasswordField = true,
                    )

                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.dimensions.paddingSmall),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Switch(
                        checked = uiDataState.value.rememberMe,
                        onCheckedChange = {
                            loginViewModel.onIntent(
                                LoginIntent.RememberMeChanged(
                                    it
                                )
                            )
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            uncheckedThumbColor = MaterialTheme.colorScheme.colorGrayTone,
                            checkedTrackColor = MaterialTheme.colorScheme.colorBackgroundAuthBtn,
                            uncheckedTrackColor = Color.White
                        )
                    )
                    Text(
                        text = "Beni hatırla",
                        fontFamily = robotoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = MaterialTheme.dimensions.fontSizeMedium,
                        color = MaterialTheme.colorScheme.colorGrayTone
                    )
                }

                TextButton(
                    onClick = {
                        onNavigateToForgotPassword
                    }
                ) {
                    Text(
                        "Şifremi Unuttum",
                        fontFamily = robotoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = MaterialTheme.dimensions.fontSizeMedium,
                        color = MaterialTheme.colorScheme.colorOrange
                    )
                }

            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = MaterialTheme.dimensions.paddingLarge,
                        horizontal = MaterialTheme.dimensions.paddingSmall
                    ),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CustomButton(
                        text = "Giriş Yap",
                        backgroundColor = MaterialTheme.colorScheme.colorBackgroundAuthBtn,
                    ) {
                        loginViewModel.onIntent(LoginIntent.Login)
                    }
                    Spacer(modifier = Modifier.height(MaterialTheme.dimensions.paddingMedium))
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hesabınız yok mu? ",
                            fontFamily = robotoFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = MaterialTheme.dimensions.fontSizeMedium,
                            color = MaterialTheme.colorScheme.colorGrayTone
                        )
                        TextButton(
                            onClick = onNavigateToRegister,
                            contentPadding = PaddingValues()
                        ) {
                            Text(
                                text = "Kayıt olun",
                                fontFamily = robotoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = MaterialTheme.dimensions.fontSizeMedium,
                                color = MaterialTheme.colorScheme.colorOrange
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = MaterialTheme.dimensions.paddingLarge),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Image(
                    modifier = Modifier
                        .width(160.dp)
                        .height(50.dp),
                    painter = painterResource(id = R.drawable.sempatilogo),
                    contentDescription = null,
                    contentScale = ContentScale.Fit
                )

            }


        }


    }

}