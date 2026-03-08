package com.codesudoku.lablens.data.repository

import com.codesudoku.lablens.data.db.dao.HealthParameterDao
import com.codesudoku.lablens.data.db.dao.HealthRecordDao
import com.codesudoku.lablens.data.db.dao.ProfileDao
import com.codesudoku.lablens.data.mapper.toDomain
import com.codesudoku.lablens.data.mapper.toEntity
import com.codesudoku.lablens.domain.model.HealthParameter
import com.codesudoku.lablens.domain.model.HealthParameterWithDate
import com.codesudoku.lablens.domain.model.HealthRecord
import com.codesudoku.lablens.domain.model.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LabLensRepository @Inject constructor(
    private val profileDao: ProfileDao,
    private val recordDao: HealthRecordDao,
    private val parameterDao: HealthParameterDao
) {

    // ── Profiles ──────────────────────────────────────────────────────────────

    fun getAllProfiles(): Flow<List<Profile>> =
        profileDao.getAllProfiles().map { list -> list.map { it.toDomain() } }

    suspend fun getProfileById(id: Long): Profile? =
        profileDao.getProfileById(id)?.toDomain()

    suspend fun insertProfile(profile: Profile): Long =
        profileDao.insertProfile(profile.toEntity())

    suspend fun updateProfile(profile: Profile) =
        profileDao.updateProfile(profile.toEntity())

    suspend fun deleteProfile(profile: Profile) =
        profileDao.deleteProfile(profile.toEntity())

    // ── Records ───────────────────────────────────────────────────────────────

    fun getRecordsForProfile(profileId: Long): Flow<List<HealthRecord>> =
        recordDao.getRecordsForProfile(profileId).map { list -> list.map { it.toDomain() } }

    suspend fun insertRecord(record: HealthRecord): Long =
        recordDao.insertRecord(record.toEntity())

    suspend fun deleteRecord(record: HealthRecord) =
        recordDao.deleteRecord(record.toEntity())

    // ── Parameters ────────────────────────────────────────────────────────────

    fun getAllParametersForProfile(profileId: Long): Flow<List<HealthParameter>> =
        parameterDao.getAllParametersForProfile(profileId).map { list -> list.map { it.toDomain() } }

    fun getParameterHistory(profileId: Long, parameterName: String): Flow<List<HealthParameter>> =
        parameterDao.getParameterHistory(profileId, parameterName).map { list -> list.map { it.toDomain() } }

    fun getParametersForRecord(recordId: Long): Flow<List<HealthParameter>> =
        parameterDao.getParametersForRecord(recordId).map { list -> list.map { it.toDomain() } }

    suspend fun insertParameters(parameters: List<HealthParameter>) =
        parameterDao.insertParameters(parameters.map { it.toEntity() })

    fun getAllParametersWithDateForProfile(profileId: Long): Flow<List<HealthParameterWithDate>> =
        parameterDao.getAllParametersWithDateForProfile(profileId)
            .map { list -> list.map { it.toDomain() } }
}

