package com.wexec.sempati.feature.main.addpet

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wexec.sempati.core.common.LocalGlobalUiViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiStateHandler

@Composable
fun AddPetScreen(
    onBackClick: () -> Unit,
    viewModel: AddPetViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state = viewModel.uiDataState.collectAsState().value
    val uiState = viewModel.uiState.collectAsState()
    val onIntent: (AddPetIntent) -> Unit = remember { viewModel::onIntent }
    val globalUiViewModel = LocalGlobalUiViewModel.current

    UiStateHandler(
        viewModel = viewModel,
        uiState = uiState.value,
        onSuccess = { success ->
            success as UiState.Success<*>
            Toast.makeText(context, success.message, Toast.LENGTH_SHORT).show()
            globalUiViewModel.setAddPostLoading(true)
            globalUiViewModel.setProfileLoading(true)
            onBackClick()
        },
        onError = { error ->
            val errorState = error as UiState.Error<*>
            errorState.message?.let {
                Toast.makeText(context, it.toString(), Toast.LENGTH_SHORT).show()
            }
        }
    )

    Scaffold(
        topBar = { AddPetTopBar(onBackClick, state, onIntent) },
        containerColor = Color.White
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            item {
                ProfilePictureSelector(
                    imageUri = state.petImageUri,
                    onIntent = onIntent
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                PetFormFields(state, onIntent)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPetTopBar(
    onBackClick: () -> Unit,
    state: AddPetDataState,
    onIntent: (AddPetIntent) -> Unit
) {
    val isFormValid = state.petName.isNotEmpty() &&
            state.petAge.isNotEmpty() &&
            state.petGender.isNotEmpty() &&
            state.petGenus.isNotEmpty() &&
            state.petBreed.isNotEmpty()

    CenterAlignedTopAppBar(
        title = {
            Text(
                "Yeni Dost Ekle",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextPrimary
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = TextPrimary
                )
            }
        },
        actions = {
            TextButton(
                onClick = {
                    onIntent(AddPetIntent.CreatePet)
                },
                enabled = isFormValid && state.petProfilePictureUrl != null
            ) {
                Text(
                    "Kaydet",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (isFormValid) PrimaryColor else Color.LightGray
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
    )
}

@Composable
fun PetFormFields(state: AddPetDataState, onIntent: (AddPetIntent) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ComponentVerticalSpacing)
    ) {


        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ModernTextField(
                value = state.petName,
                onValueChange = { onIntent(AddPetIntent.SetPetName(it)) },
                label = "Hayvan Adı",
                placeholder = "Örn: Pamuk",
                modifier = Modifier.weight(1.5f)
            )
            ModernTextField(
                value = state.petAge,
                onValueChange = { onIntent(AddPetIntent.SetPetAge(it)) },
                label = "Yaş",
                placeholder = "2",
                modifier = Modifier.weight(1f)
            )
        }


        ModernSelectionGroup(
            title = "Türü",
            options = petGenusOptions,
            selectedValue = state.petGenus,
            onOptionSelected = { onIntent(AddPetIntent.SetPetGenus(it)) }
        )


        ModernSelectionGroup(
            title = "Cinsiyeti",
            options = petGenderOptions,
            selectedValue = state.petGender,
            onOptionSelected = { onIntent(AddPetIntent.SetPetGender(it)) }
        )


        ModernTextField(
            value = state.petBreed,
            onValueChange = { onIntent(AddPetIntent.SetPetBreed(it)) },
            label = "Cinsi",
            placeholder = "Örn: Golden, Tekir..."
        )


        ModernSelectionGroup(
            title = "Kısırlaştırılmış mı?",
            options = neuteredOptions,
            selectedValue = if (state.isNeutered) "Evet" else "Hayır",
            onOptionSelected = { onIntent(AddPetIntent.SetIsNeutered(it == "Evet")) }
        )
    }
}