package com.wexec.sempati.feature.main.addpet

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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

    val listState = rememberLazyListState()

    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    var isAnyFieldFocused by remember { mutableStateOf(false) }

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

    LaunchedEffect(isImeVisible, isAnyFieldFocused) {
        if (isImeVisible && isAnyFieldFocused) {
            val lastIndex = listState.layoutInfo.totalItemsCount - 1
            if (lastIndex >= 0) {
                listState.animateScrollToItem(lastIndex)
            }
        } else if (!isImeVisible && !isAnyFieldFocused) {
            listState.animateScrollToItem(0)
        }
    }

    Scaffold(
        topBar = { AddPetTopBar(onBackClick, state, onIntent) },
        containerColor = Color.White
    ) { paddingValues ->
        LazyColumn(
            state = listState,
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
                PetFormFields(
                    state = state,
                    onIntent = onIntent,
                    onFocusChanged = { focused ->
                        isAnyFieldFocused = focused
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(300.dp))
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
fun PetFormFields(
    state: AddPetDataState,
    onIntent: (AddPetIntent) -> Unit,
    onFocusChanged: (Boolean) -> Unit = {}
) {
    var isNameFocused by remember { mutableStateOf(false) }
    var isAgeFocused by remember { mutableStateOf(false) }
    var isBreedFocused by remember { mutableStateOf(false) }

    LaunchedEffect(isNameFocused, isAgeFocused, isBreedFocused) {
        onFocusChanged(isNameFocused || isAgeFocused || isBreedFocused)
    }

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
                modifier = Modifier
                    .weight(1.5f)
                    .onFocusChanged { focusState ->
                        isNameFocused = focusState.isFocused
                    }
            )
            ModernTextField(
                value = state.petAge,
                onValueChange = { onIntent(AddPetIntent.SetPetAge(it)) },
                label = "Yaş",
                placeholder = "2",
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { focusState ->
                        isAgeFocused = focusState.isFocused
                    }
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
            placeholder = "Örn: Golden, Tekir...",
            modifier = Modifier.onFocusChanged { focusState ->
                isBreedFocused = focusState.isFocused
            }
        )

        ModernSelectionGroup(
            title = "Kısırlaştırılmış mı?",
            options = neuteredOptions,
            selectedValue = if (state.isNeutered) "Evet" else "Hayır",
            onOptionSelected = { onIntent(AddPetIntent.SetIsNeutered(it == "Evet")) }
        )
    }
}