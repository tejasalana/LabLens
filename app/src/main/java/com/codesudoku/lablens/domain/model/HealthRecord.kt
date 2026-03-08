package com.codesudoku.lablens.domain.model

data class HealthRecord(
    val id: Long = 0,
    val profileId: Long,
    val fileName: String,
    val checkupDate: Long,
    val uploadedAt: Long = System.currentTimeMillis()
)

