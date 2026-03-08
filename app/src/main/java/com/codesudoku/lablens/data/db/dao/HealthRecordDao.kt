package com.codesudoku.lablens.data.db.dao

import androidx.room.*
import com.codesudoku.lablens.data.db.entity.HealthRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthRecordDao {

    @Query("SELECT * FROM health_records WHERE profileId = :profileId ORDER BY checkupDate DESC")
    fun getRecordsForProfile(profileId: Long): Flow<List<HealthRecordEntity>>

    @Query("SELECT * FROM health_records WHERE id = :id")
    suspend fun getRecordById(id: Long): HealthRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: HealthRecordEntity): Long

    @Delete
    suspend fun deleteRecord(record: HealthRecordEntity)
}

