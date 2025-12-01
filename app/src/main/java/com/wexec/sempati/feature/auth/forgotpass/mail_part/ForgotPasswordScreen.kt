package com.wexec.sempati.feature.auth.forgotpass.mail_part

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.wexec.sempati.core.common.UiStateHandler
import com.wexec.sempati.feature.auth.component.CustomButton
import com.wexec.sempati.feature.auth.component.CustomTextField
import com.wexec.sempati.feature.auth.forgotpass.mail_part.ForgotPasswordViewModel
import com.wexec.sempati.ui.theme.colorBackgroundAuthBtn
import com.wexec.sempati.ui.theme.colorBackgroundWelcome
import com.wexec.sempati.ui.theme.colorGrayTone
import com.wexec.sempati.ui.theme.colorOrange
import com.wexec.sempati.ui.theme.dimensions
import com.wexec.sempati.ui.theme.robotoFontFamily

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    onNavigateToVerification: (String) -> Unit,
    forgotPasswordViewModel: ForgotPasswordViewModel = hiltViewModel()
) {
    val uiState = forgotPasswordViewModel.uiState.collectAsStateWithLifecycle()
    val uiDataState = forgotPasswordViewModel.uiDataState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    UiStateHandler(
        viewModel = forgotPasswordViewModel,
        uiState = uiState.value,
        onSuccess = { success ->
            val successState = success as UiState.Success<*>
            successState.message?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            }
            forgotPasswordViewModel.resetUiState()
            onNavigateToVerification(uiDataState.value.email)
        },
        onError = { error ->
            val errorState = error as UiState.Error<*>
            errorState.message?.let {
                Toast.makeText(context, it.toString(), Toast.LENGTH_SHORT).show()
            }
            Log.d("ForgotPasswordScreen", "Error: ${errorState.message}")
            forgotPasswordViewModel.resetUiState()
        }
    )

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
                        text = "Şifremi Unuttum",
                        fontFamily = robotoFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = MaterialTheme.dimensions.fontSizeExtraExtraLarge,
                        color = Color.Black,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.dimensions.paddingSmall))
                    Text(
                        text = "Hesabınıza kayıtlı e-posta adresinizi girerek şifrenizi sıfırlayabilirsiniz.",
                        fontFamily = robotoFontFamily,
                        fontWeight = FontWeight.Normal,
                        maxLines = 3,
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
                        value = uiDataState.value.email,
                        placeHolderText = "Mail Adresiniz",
                        onValueChange = {
                            forgotPasswordViewModel.onIntent(ForgotPasswordIntent.MailChanged(it))
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(MaterialTheme.dimensions.paddingLarge))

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
                        text = "Kod Gönder",
                        backgroundColor = MaterialTheme.colorScheme.colorBackgroundAuthBtn,
                        enabled = uiDataState.value.email.isNotEmpty()
                    ) {
                        forgotPasswordViewModel.onIntent(ForgotPasswordIntent.Submit)
                    }

                    Spacer(modifier = Modifier.height(MaterialTheme.dimensions.paddingMedium))

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hatırladınız mı? ",
                            fontFamily = robotoFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = MaterialTheme.dimensions.fontSizeMedium,
                            color = MaterialTheme.colorScheme.colorGrayTone
                        )
                        TextButton(
                            onClick = onBack,
                            contentPadding = PaddingValues()
                        ) {
                            Text(
                                text = "Giriş Yap",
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