package com.codesudoku.lablens.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "health_parameters",
    foreignKeys = [
        ForeignKey(
            entity = HealthRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["recordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("recordId")]
)
data class HealthParameterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recordId: Long,
    val parameterName: String,   // normalised name, e.g. "Hemoglobin"
    val value: Float,
    val unit: String,
    val optimalMin: Float?,
    val optimalMax: Float?
)

