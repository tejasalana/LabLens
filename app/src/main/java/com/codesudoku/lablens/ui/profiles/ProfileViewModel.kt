package com.codesudoku.lablens.ui.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codesudoku.lablens.domain.model.Profile
import com.codesudoku.lablens.domain.usecase.DeleteProfileUseCase
import com.codesudoku.lablens.domain.usecase.GetAllProfilesUseCase
import com.codesudoku.lablens.domain.usecase.InsertProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    getAllProfiles: GetAllProfilesUseCase,
    private val insertProfile: InsertProfileUseCase,
    private val deleteProfile: DeleteProfileUseCase
) : ViewModel() {

    val profiles: StateFlow<List<Profile>> = getAllProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addProfile(name: String, colorHex: String = "#6650A4") {
        viewModelScope.launch {
            insertProfile(Profile(name = name.trim(), avatarColorHex = colorHex))
        }
    }

    fun removeProfile(profile: Profile) {
        viewModelScope.launch { deleteProfile(profile) }
    }
}

