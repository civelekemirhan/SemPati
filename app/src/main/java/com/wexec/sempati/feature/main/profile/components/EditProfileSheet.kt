package com.wexec.sempati.feature.main.profile.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
    onSave: (String, String, String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var nickname by remember { mutableStateOf(currentNickname) }
    var selectedIconName by remember { mutableStateOf(currentIconName) }
    var bioText by remember { mutableStateOf(currentBio) }
    var selectedGender by remember { mutableStateOf(currentGender) }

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
                modifier = Modifier.padding(bottom = 20.dp)
            )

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
                    onSave(
                        nickname,
                        selectedIconName,
                        bioText,
                        selectedGender
                    )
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
    }
}
