package com.codesudoku.lablens.ui.dashboard

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codesudoku.lablens.domain.model.HealthParameterWithDate
import com.codesudoku.lablens.domain.usecase.GetAllParametersWithDateForProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Groups parameters by name, carries real checkupDate from the DB join. */
data class ParameterGroup(
    val name: String,
    val unit: String,
    val optimalMin: Float?,
    val optimalMax: Float?,
    /** Entries sorted by checkupDate ascending. */
    val entries: List<HealthParameterWithDate>,
    /** True when optimalMin/Max differ across entries (corner case). */
    val hasRangeMismatch: Boolean
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getAllParametersWithDate: GetAllParametersWithDateForProfileUseCase
) : ViewModel() {

    val profileId: Long = checkNotNull(savedStateHandle["profileId"])

    val parameterGroups: StateFlow<List<ParameterGroup>> =
        getAllParametersWithDate(profileId)
            .map { params -> groupParameters(params) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private fun groupParameters(params: List<HealthParameterWithDate>): List<ParameterGroup> =
        params
            .groupBy { it.parameterName }
            .map { (name, entries) ->
                val sorted = entries.sortedBy { it.checkupDate }
                val unit = sorted.map { it.unit }.firstOrNull() ?: ""
                val mins = sorted.mapNotNull { it.optimalMin }.distinct()
                val maxes = sorted.mapNotNull { it.optimalMax }.distinct()
                ParameterGroup(
                    name = name,
                    unit = unit,
                    optimalMin = mins.firstOrNull(),
                    optimalMax = maxes.firstOrNull(),
                    entries = sorted,
                    hasRangeMismatch = mins.size > 1 || maxes.size > 1
                )
            }
            .sortedBy { it.name }
}
