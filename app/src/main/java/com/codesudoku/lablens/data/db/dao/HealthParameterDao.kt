package com.codesudoku.lablens.data.db.dao

import androidx.room.*
import com.codesudoku.lablens.data.db.entity.HealthParameterEntity
import com.codesudoku.lablens.data.db.entity.HealthParameterWithDate
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthParameterDao {

    @Query("SELECT * FROM health_parameters WHERE recordId = :recordId")
    fun getParametersForRecord(recordId: Long): Flow<List<HealthParameterEntity>>

    @Query(
        """
        SELECT hp.* FROM health_parameters hp
        INNER JOIN health_records hr ON hp.recordId = hr.id
        WHERE hr.profileId = :profileId
        ORDER BY hp.parameterName ASC, hr.checkupDate ASC
        """
    )
    fun getAllParametersForProfile(profileId: Long): Flow<List<HealthParameterEntity>>

    @Query(
        """
        SELECT hp.* FROM health_parameters hp
        INNER JOIN health_records hr ON hp.recordId = hr.id
        WHERE hr.profileId = :profileId AND hp.parameterName = :parameterName
        ORDER BY hr.checkupDate ASC
        """
    )
    fun getParameterHistory(profileId: Long, parameterName: String): Flow<List<HealthParameterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParameters(parameters: List<HealthParameterEntity>)

    @Query("DELETE FROM health_parameters WHERE recordId = :recordId")
    suspend fun deleteParametersForRecord(recordId: Long)

    @Query(
        """
        SELECT hp.id, hp.recordId, hp.parameterName, hp.value, hp.unit,
               hp.optimalMin, hp.optimalMax, hr.checkupDate
        FROM health_parameters hp
        INNER JOIN health_records hr ON hp.recordId = hr.id
        WHERE hr.profileId = :profileId
        ORDER BY hp.parameterName ASC, hr.checkupDate ASC
        """
    )
    fun getAllParametersWithDateForProfile(profileId: Long): Flow<List<HealthParameterWithDate>>
}

