package com.wexec.sempati.feature.auth.register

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
fun RegisterScreen(
    onBack: () -> Unit,
    onRegister: () -> Unit,
    registerViewModel: RegisterViewModel = hiltViewModel()
) {
    val uiState = registerViewModel.uiState.collectAsStateWithLifecycle()
    val uiDataState = registerViewModel.uiDataState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(uiState.value) {
        when (uiState.value) {
            is UiState.Error<*> -> {
                val error = uiState.value as UiState.Error<*>
                error.message?.let {
                    Toast.makeText(context, it.toString(), Toast.LENGTH_SHORT).show()
                }
                Log.d("RegisterScreen", "Error")
            }

            UiState.Idle -> {
                Log.d("RegisterScreen", "Idle")
            }

            UiState.Loading -> {
                Toast.makeText(context, "Loading", Toast.LENGTH_SHORT).show()
                Log.d("RegisterScreen", "Loading")
            }

            is UiState.Success<*> -> {
                Toast.makeText(context, "Kayıt Başarılı", Toast.LENGTH_SHORT).show()
                Log.d("RegisterScreen", "Success")
                onRegister()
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
                .background(MaterialTheme.colorScheme.colorBackgroundWelcome)
                .verticalScroll(scrollState)
                .imePadding()
                .padding(horizontal = MaterialTheme.dimensions.paddingLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = MaterialTheme.dimensions.paddingLarge),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .wrapContentHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Kayıt Ol",
                        fontFamily = robotoFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = MaterialTheme.dimensions.fontSizeExtraExtraLarge,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.dimensions.paddingSmall))
                    Text(
                        "Bilgilerinizi doldurarak hesap oluşturun",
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
                        value = uiDataState.value.username,
                        placeHolderText = "Ad Soyad Giriniz",
                        onValueChange = {
                            registerViewModel.onIntent(RegisterIntent.SetUsername(it))
                        },
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.dimensions.paddingMedium))

                    CustomTextField(
                        value = uiDataState.value.phoneNumber,
                        placeHolderText = "Telefon Numarası Giriniz",
                        onValueChange = {
                            registerViewModel.onIntent(RegisterIntent.SetPhoneNumber(it))
                        },
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.dimensions.paddingMedium))

                    CustomTextField(
                        value = uiDataState.value.email,
                        placeHolderText = "Mail Giriniz",
                        onValueChange = {
                            registerViewModel.onIntent(RegisterIntent.SetEmail(it))
                        },
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.dimensions.paddingMedium))

                    CustomTextField(
                        value = uiDataState.value.password,
                        onValueChange = {
                            registerViewModel.onIntent(RegisterIntent.SetPassword(it))
                        },
                        placeHolderText = "Şifre Giriniz",
                        isPasswordField = true,
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.dimensions.paddingMedium))

                    CustomTextField(
                        value = uiDataState.value.confirmPassword,
                        onValueChange = {
                            registerViewModel.onIntent(RegisterIntent.SetConfirmPassword(it))
                        },
                        placeHolderText = "Şifreyi Tekrar Giriniz",
                        isPasswordField = true,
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
                        text = "Kayıt Ol",
                        backgroundColor = MaterialTheme.colorScheme.colorBackgroundAuthBtn,
                    ) {
                        registerViewModel.onIntent(RegisterIntent.Register)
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