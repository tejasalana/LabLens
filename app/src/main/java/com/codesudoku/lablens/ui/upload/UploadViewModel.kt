package com.codesudoku.lablens.ui.upload

import android.net.Uri
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codesudoku.lablens.domain.model.HealthParameter
import com.codesudoku.lablens.domain.usecase.ImportHealthReportUseCase
import com.codesudoku.lablens.domain.usecase.PreviewExtractUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class UploadUiState {
    object Idle : UploadUiState()
    object Processing : UploadUiState()
    data class Preview(
        val uri: Uri,
        val checkupDate: Long,
        val rawText: String,
        val parameters: List<HealthParameter>
    ) : UploadUiState()
    data class Error(val message: String) : UploadUiState()
    object Success : UploadUiState()
}

@HiltViewModel
class UploadViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val previewExtract: PreviewExtractUseCase,
    private val importReport: ImportHealthReportUseCase
) : ViewModel() {

    val profileId: Long = checkNotNull(savedStateHandle["profileId"])

    private val _uiState = MutableStateFlow<UploadUiState>(UploadUiState.Idle)
    val uiState: StateFlow<UploadUiState> = _uiState.asStateFlow()

    fun processFile(uri: Uri, checkupDate: Long) {
        viewModelScope.launch {
            _uiState.value = UploadUiState.Processing
            try {
                val result = previewExtract(uri)
                _uiState.value = UploadUiState.Preview(
                    uri = uri,
                    checkupDate = checkupDate,
                    rawText = result.rawText,
                    parameters = result.parameters
                )
            } catch (e: Exception) {
                Log.e("LabLens", "processFile error", e)
                _uiState.value = UploadUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun confirmUpload() {
        val preview = _uiState.value as? UploadUiState.Preview ?: return
        viewModelScope.launch {
            _uiState.value = UploadUiState.Processing
            try {
                importReport(
                    profileId = profileId,
                    uri = preview.uri,
                    checkupDate = preview.checkupDate,
                    previewRawText = preview.rawText
                )
                _uiState.value = UploadUiState.Success
            } catch (e: Exception) {
                Log.e("LabLens", "confirmUpload error", e)
                _uiState.value = UploadUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun reset() {
        _uiState.value = UploadUiState.Idle
    }
}
