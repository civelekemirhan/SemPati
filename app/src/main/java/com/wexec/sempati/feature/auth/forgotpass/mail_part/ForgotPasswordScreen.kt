package com.wexec.sempati.feature.auth.forgotpass.mail_part

import android.util.Log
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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

@OptIn(ExperimentalMaterial3Api::class)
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


    val bgSoftLavender = Color(0xFFFFFFFF)
    val deepElegantPurple = Color(0xFF4B2C5E)
    val customActionColor = Color(0xFF964880)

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
            Toast.makeText(
                context,
                errorState.message.toString(),
                Toast.LENGTH_SHORT
            ).show()
            Log.d("ForgotPasswordScreen", errorState.message.toString())
            forgotPasswordViewModel.resetUiState()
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
                text = "Şifreni sıfırla",
                fontFamily = robotoFontFamily,
                fontWeight = FontWeight.Light,
                fontSize = 15.sp,
                letterSpacing = 1.sp,
                color = deepElegantPurple.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))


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
                    value = uiDataState.value.email,
                    placeHolderText = "E-posta",
                    onValueChange = {
                        forgotPasswordViewModel.onIntent(
                            ForgotPasswordIntent.MailChanged(it)
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))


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
                    text = "Kod Gönder",
                    backgroundColor = customActionColor,
                    enabled = uiDataState.value.email.isNotEmpty()
                ) {
                    forgotPasswordViewModel.onIntent(
                        ForgotPasswordIntent.Submit
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))


            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hatırladın mı? ",
                    fontSize = 14.sp,
                    color = deepElegantPurple.copy(alpha = 0.5f)
                )
                TextButton(
                    onClick = onBack,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Giriş Yap",
                        fontWeight = FontWeight.Bold,
                        color = customActionColor,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
