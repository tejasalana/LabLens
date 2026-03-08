package com.codesudoku.lablens.domain.model

data class HealthParameterWithDate(
    val id: Long = 0,
    val recordId: Long,
    val parameterName: String,
    val value: Float,
    val unit: String,
    val optimalMin: Float?,
    val optimalMax: Float?,
    val checkupDate: Long
) {
    val isInRange: Boolean
        get() = when {
            optimalMin != null && optimalMax != null -> value in optimalMin..optimalMax
            optimalMin != null -> value >= optimalMin
            optimalMax != null -> value <= optimalMax
            else -> true
        }
}

