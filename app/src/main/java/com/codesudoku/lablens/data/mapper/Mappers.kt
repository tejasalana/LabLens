package com.codesudoku.lablens.data.mapper

import com.codesudoku.lablens.data.db.entity.HealthParameterEntity
import com.codesudoku.lablens.data.db.entity.HealthParameterWithDate as HealthParameterWithDateEntity
import com.codesudoku.lablens.data.db.entity.HealthRecordEntity
import com.codesudoku.lablens.data.db.entity.ProfileEntity
import com.codesudoku.lablens.domain.model.HealthParameter
import com.codesudoku.lablens.domain.model.HealthParameterWithDate
import com.codesudoku.lablens.domain.model.HealthRecord
import com.codesudoku.lablens.domain.model.Profile

// ── Profile ──────────────────────────────────────────────────────────────────

fun ProfileEntity.toDomain() = Profile(id = id, name = name, avatarColorHex = avatarColorHex)

fun Profile.toEntity() = ProfileEntity(id = id, name = name, avatarColorHex = avatarColorHex)

// ── HealthRecord ─────────────────────────────────────────────────────────────

fun HealthRecordEntity.toDomain() = HealthRecord(
    id = id,
    profileId = profileId,
    fileName = fileName,
    checkupDate = checkupDate,
    uploadedAt = uploadedAt
)

fun HealthRecord.toEntity() = HealthRecordEntity(
    id = id,
    profileId = profileId,
    fileName = fileName,
    checkupDate = checkupDate,
    uploadedAt = uploadedAt
)

// ── HealthParameter ──────────────────────────────────────────────────────────

fun HealthParameterEntity.toDomain() = HealthParameter(
    id = id,
    recordId = recordId,
    parameterName = parameterName,
    value = value,
    unit = unit,
    optimalMin = optimalMin,
    optimalMax = optimalMax
)

fun HealthParameter.toEntity() = HealthParameterEntity(
    id = id,
    recordId = recordId,
    parameterName = parameterName,
    value = value,
    unit = unit,
    optimalMin = optimalMin,
    optimalMax = optimalMax
)

fun HealthParameterWithDateEntity.toDomain() = HealthParameterWithDate(
    id = id,
    recordId = recordId,
    parameterName = parameterName,
    value = value,
    unit = unit,
    optimalMin = optimalMin,
    optimalMax = optimalMax,
    checkupDate = checkupDate
)

