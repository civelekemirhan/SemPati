package com.wexec.sempati.feature.main.profile.components

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wexec.sempati.core.common.model.UserIcon
import com.wexec.sempati.feature.auth.register.GenderType
import com.wexec.sempati.ui.theme.robotoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileBottomSheet(
    currentNickname: String,
    currentIconName: String,
    currentBio: String,
    currentGender: String,
    onDismiss: () -> Unit,
    onSaveProfile: (String, String, String, String) -> Unit, // Profil güncelleme
    onChangePassword: (String, String) -> Unit, // Şifre değiştirme (Mevcut, Yeni)
    onDeleteAccount: () -> Unit // Hesabı sil
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    // Tab State
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Profil Bilgileri", "Hesap Ayarları")

    // Profile States
    var nickname by remember { mutableStateOf(currentNickname) }
    var selectedIconName by remember { mutableStateOf(currentIconName) }
    var bioText by remember { mutableStateOf(currentBio) }
    var selectedGender by remember { mutableStateOf(currentGender) }

    // Password States
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }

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
        ) {

            // Başlık ve Tab Row
            Text(
                text = "Profili Düzenle",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = robotoFontFamily,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = Color.White,
                contentColor = Color(0xFFFFA726),
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = Color(0xFFFFA726)
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                title,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTabIndex == index) Color(0xFFFFA726) else Color.Gray
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // İçerik Alanı (Scrollable)
            Column(
                modifier = Modifier
                    .weight(1f, fill = false) // BottomSheet içinde scroll için önemli
                    .verticalScroll(rememberScrollState())
            ) {
                when (selectedTabIndex) {
                    0 -> {
                        // --- TAB 1: PROFIL BILGILERI ---

                        /* Nickname */
                        Text("Kullanıcı Adı", fontSize = 14.sp, color = Color.Gray)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = nickname,
                            onValueChange = { nickname = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            placeholder = { Text("Nickname") }
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        /* Avatar */
                        Text("Profil İkonu", fontSize = 14.sp, color = Color.Gray)
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                        painter = painterResource(icon.iconResId),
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

                        /* Bio */
                        Text("Biyografi", fontSize = 14.sp, color = Color.Gray)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = bioText,
                            onValueChange = { if (it.length <= 150) bioText = it },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(12.dp),
                            placeholder = { Text("Kendinden bahset...") },
                            supportingText = {
                                Text(
                                    "${bioText.length}/150",
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.End,
                                    fontSize = 12.sp
                                )
                            }
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        /* Gender */
                        Text("Cinsiyet", fontSize = 14.sp, color = Color.Gray)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            GenderType.values().forEach { gender ->
                                FilterChip(
                                    selected = selectedGender == gender.name,
                                    onClick = { selectedGender = gender.name },
                                    label = {
                                        Text(
                                            when (gender) {
                                                GenderType.MALE -> "Erkek"
                                                GenderType.FEMALE -> "Kadın"
                                                GenderType.PREFER_NOT_SAY -> "Belirtmeyi Tercih Etmiyorum"
                                            }
                                        )
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = {
                                onSaveProfile(nickname, selectedIconName, bioText, selectedGender)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA726))
                        ) {
                            Text(
                                "Değişiklikleri Kaydet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    1 -> {
                        // --- TAB 2: HESAP AYARLARI ---

                        Text(
                            "Şifre Değiştir",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Spacer(Modifier.height(12.dp))

                        /* Mevcut Şifre */
                        OutlinedTextField(
                            value = currentPassword,
                            onValueChange = { currentPassword = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Mevcut Şifre") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(Modifier.height(8.dp))

                        /* Yeni Şifre */
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Yeni Şifre") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(Modifier.height(8.dp))

                        /* Yeni Şifre Tekrar */
                        OutlinedTextField(
                            value = confirmNewPassword,
                            onValueChange = { confirmNewPassword = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Yeni Şifreyi Onayla") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(12.dp),
                            isError = confirmNewPassword.isNotEmpty() && confirmNewPassword != newPassword,
                            supportingText = {
                                if (confirmNewPassword.isNotEmpty() && confirmNewPassword != newPassword) {
                                    Text(
                                        "Şifreler eşleşmiyor",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (currentPassword.isNotEmpty() && newPassword.isNotEmpty() && newPassword == confirmNewPassword) {
                                    onChangePassword(currentPassword, newPassword)
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Lütfen bilgileri doğru giriniz.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B894)) // Farklı renk (Yeşil)
                        ) {
                            Text(
                                "Şifreyi Güncelle",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Divider(modifier = Modifier.padding(vertical = 24.dp))

                        Text(
                            "Tehlikeli Bölge",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            "Hesabınızı sildiğinizde tüm verileriniz kalıcı olarak silinecektir. Bu işlem geri alınamaz.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        Button(
                            onClick = onDeleteAccount,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                brush = androidx.compose.ui.graphics.SolidColor(
                                    MaterialTheme.colorScheme.error
                                )
                            )
                        ) {
                            Text(
                                "Hesabımı Sil",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}