package com.codesudoku.lablens.ui.records

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codesudoku.lablens.domain.model.HealthRecord
import com.codesudoku.lablens.domain.usecase.DeleteRecordUseCase
import com.codesudoku.lablens.domain.usecase.GetRecordsForProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecordsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getRecordsForProfile: GetRecordsForProfileUseCase,
    private val deleteRecord: DeleteRecordUseCase
) : ViewModel() {

    val profileId: Long = checkNotNull(savedStateHandle["profileId"])

    val records: StateFlow<List<HealthRecord>> =
        getRecordsForProfile(profileId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun deleteRecord(record: HealthRecord) {
        viewModelScope.launch { deleteRecord.invoke(record) }
    }
}

