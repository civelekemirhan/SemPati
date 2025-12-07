package com.wexec.sempati.feature.main.addpet

import com.wexec.sempati.core.common.CoreViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AddPetViewModel @Inject constructor(
) : CoreViewModel<AddPetDataState, AddPetIntent>(AddPetDataState()) {
    override suspend fun handleIntent(intent: AddPetIntent) {
        TODO("Not yet implemented")
    }

}