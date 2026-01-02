package com.wexec.sempati.feature.auth.register

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.semantics.Role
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
fun RegisterScreen(
    onBack: () -> Unit,
    onRegister: (
        email: String,
        username: String,
        password: String,
        confirmPassword: String,
        gender: GenderType
    ) -> Unit,
    registerViewModel: RegisterViewModel = hiltViewModel()
) {

    val uiState = registerViewModel.uiState.collectAsStateWithLifecycle()
    val uiDataState = registerViewModel.uiDataState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val bgSoftLavender = Color(0xFFFFFFFF)
    val deepElegantPurple = Color(0xFF4B2C5E)
    val customActionColor = Color(0xFF964880)

    UiStateHandler(
        viewModel = registerViewModel,
        uiState = uiState.value,
        onSuccess = { success ->
            val successState = success as UiState.Success<*>
            successState.message?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            }
            onRegister(
                uiDataState.value.email,
                uiDataState.value.username,
                uiDataState.value.password,
                uiDataState.value.confirmPassword,
                uiDataState.value.gender
            )
        },
        onError = { error ->
            val errorState = error as UiState.Error<*>
            Log.d("RegisterScreen", errorState.message.toString())
            Toast.makeText(
                context,
                errorState.message.toString(),
                Toast.LENGTH_SHORT
            ).show()
        }
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = bgSoftLavender
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {


            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, top = 16.dp)
                    .clickable { onBack() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Geri",
                    tint = deepElegantPurple,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Geri",
                    fontSize = 14.sp,
                    color = deepElegantPurple,
                    fontWeight = FontWeight.Medium
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .imePadding()
                    .padding(horizontal = 32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(modifier = Modifier.height(48.dp))

                Image(
                    modifier = Modifier
                        .width(180.dp)
                        .height(80.dp),
                    painter = painterResource(id = R.drawable.group__2_),
                    contentDescription = "App Logo",
                    contentScale = ContentScale.Fit
                )

                Text(
                    text = "Hesap oluştur",
                    fontFamily = robotoFontFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = 15.sp,
                    letterSpacing = 1.sp,
                    color = deepElegantPurple.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(40.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    RegisterInputBox(deepElegantPurple, customActionColor) {
                        CustomTextField(
                            value = uiDataState.value.username,
                            placeHolderText = "Ad Soyad",
                            onValueChange = {
                                registerViewModel.onIntent(
                                    RegisterIntent.SetUsername(it)
                                )
                            }
                        )
                    }

                    RegisterInputBox(deepElegantPurple, customActionColor) {
                        CustomTextField(
                            value = uiDataState.value.email,
                            placeHolderText = "E-posta",
                            onValueChange = {
                                registerViewModel.onIntent(
                                    RegisterIntent.SetEmail(it)
                                )
                            }
                        )
                    }

                    RegisterInputBox(deepElegantPurple, customActionColor) {
                        CustomTextField(
                            value = uiDataState.value.password,
                            placeHolderText = "Şifre",
                            isPasswordField = true,
                            onValueChange = {
                                registerViewModel.onIntent(
                                    RegisterIntent.SetPassword(it)
                                )
                            }
                        )
                    }

                    RegisterInputBox(deepElegantPurple, customActionColor) {
                        CustomTextField(
                            value = uiDataState.value.confirmPassword,
                            placeHolderText = "Şifre Tekrar",
                            isPasswordField = true,
                            onValueChange = {
                                registerViewModel.onIntent(
                                    RegisterIntent.SetConfirmPassword(it)
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Cinsiyet",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = deepElegantPurple.copy(alpha = 0.7f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        GenderType.values().forEach { gender ->
                            Row(
                                modifier = Modifier.selectable(
                                    selected = gender == uiDataState.value.gender,
                                    onClick = {
                                        registerViewModel.onIntent(
                                            RegisterIntent.SetGender(gender)
                                        )
                                    },
                                    role = Role.RadioButton
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = gender == uiDataState.value.gender,
                                    onClick = null,
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = customActionColor,
                                        unselectedColor = deepElegantPurple.copy(alpha = 0.4f)
                                    )
                                )
                                Text(
                                    text = gender.label,
                                    fontSize = 13.sp,
                                    color = deepElegantPurple
                                )
                            }
                        }
                    }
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
                        text = "Kayıt Ol",
                        backgroundColor = customActionColor
                    ) {
                        registerViewModel.onIntent(RegisterIntent.Register)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun RegisterInputBox(
    borderColor: Color,
    shadowColor: Color,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = shadowColor.copy(alpha = 0.25f),
                spotColor = shadowColor.copy(alpha = 0.4f)
            )
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.2.dp,
                color = borderColor.copy(alpha = 0.35f),
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        content()
    }
}
