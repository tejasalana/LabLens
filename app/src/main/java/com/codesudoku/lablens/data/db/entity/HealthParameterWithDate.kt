package com.codesudoku.lablens.data.db.entity

import androidx.room.ColumnInfo

/**
 * Room query result that pairs a [HealthParameterEntity] with the
 * [checkupDate] from its parent [HealthRecordEntity].
 */
data class HealthParameterWithDate(
    val id: Long,
    val recordId: Long,
    @ColumnInfo(name = "parameterName") val parameterName: String,
    val value: Float,
    val unit: String,
    val optimalMin: Float?,
    val optimalMax: Float?,
    val checkupDate: Long
)

