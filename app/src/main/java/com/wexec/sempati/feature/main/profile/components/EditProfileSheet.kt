package com.wexec.sempati.feature.main.profile.components

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wexec.sempati.core.common.model.UserIcon
import com.wexec.sempati.ui.theme.robotoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileBottomSheet(
    currentIconName: String,
    currentBio: String,
    currentEmail: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedIconName by remember { mutableStateOf(currentIconName) }
    var bioText by remember { mutableStateOf(currentBio) }
    var emailText by remember { mutableStateOf(currentEmail) }
    var passwordText by remember { mutableStateOf("") }

    var isSecuritySectionExpanded by remember { mutableStateOf(false) }
    var isPasswordVisible by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Profili Düzenle",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = robotoFontFamily,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // 1. Profil İkonu
            Text(
                "Profil İkonu",
                fontSize = 14.sp,
                color = Color.Gray,
                fontFamily = robotoFontFamily,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(UserIcon.entries) { icon ->
                    val isSelected = icon.displayName == selectedIconName
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) Color(0xFFFFA726) else Color.LightGray,
                                shape = CircleShape
                            )
                            .clickable { selectedIconName = icon.displayName }
                            .padding(4.dp)
                    ) {
                        Image(
                            painter = painterResource(id = icon.iconResId),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Biyografi
            Text(
                "Biyografi",
                fontSize = 14.sp,
                color = Color.Gray,
                fontFamily = robotoFontFamily,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = bioText,
                onValueChange = { if (it.length <= 150) bioText = it },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFFFA726),
                    unfocusedBorderColor = Color.LightGray,
                    cursorColor = Color(0xFFFFA726)
                ),
                shape = RoundedCornerShape(12.dp),
                minLines = 3,
                maxLines = 5,
                placeholder = { Text("Kendinden bahset...", color = Color.LightGray) },
                supportingText = {
                    Text(
                        text = "${bioText.length}/150",
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(thickness = 1.dp, color = Color(0xFFF0F0F0))
            Spacer(modifier = Modifier.height(16.dp))

            // 3. Giriş Bilgileri
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isSecuritySectionExpanded = !isSecuritySectionExpanded }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Giriş Bilgileri",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        fontFamily = robotoFontFamily
                    )
                    Text("Mail ve şifre güncelleme", color = Color.Gray, fontSize = 12.sp)
                }
                Icon(
                    imageVector = if (isSecuritySectionExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.Gray
                )
            }

            AnimatedVisibility(
                visible = isSecuritySectionExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    // E-Posta
                    OutlinedTextField(
                        value = emailText,
                        onValueChange = { emailText = it },
                        label = { Text("E-Posta Adresi") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFFA726),
                            unfocusedBorderColor = Color.LightGray,
                            cursorColor = Color(0xFFFFA726),
                            focusedLabelColor = Color(0xFFFFA726)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Şifre
                    OutlinedTextField(
                        value = passwordText,
                        onValueChange = { passwordText = it },
                        label = { Text("Yeni Şifre (İsteğe Bağlı)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFFA726),
                            unfocusedBorderColor = Color.LightGray,
                            cursorColor = Color(0xFFFFA726),
                            focusedLabelColor = Color(0xFFFFA726)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null
                            )
                        },
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            val image =
                                if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(imageVector = image, contentDescription = null)
                            }
                        },
                        supportingText = {
                            if (passwordText.isNotEmpty()) {
                                Text(
                                    "Şifrenizi değiştirmek istemiyorsanız boş bırakın.",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Kaydet Butonu
            Button(
                onClick = {
                    val finalPassword = if (passwordText.isBlank()) null else passwordText
                    onSave(selectedIconName, bioText, emailText, finalPassword)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA726)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "Değişiklikleri Kaydet",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}