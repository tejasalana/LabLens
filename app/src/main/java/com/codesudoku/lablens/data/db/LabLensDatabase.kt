package com.codesudoku.lablens.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.codesudoku.lablens.data.db.dao.HealthParameterDao
import com.codesudoku.lablens.data.db.dao.HealthRecordDao
import com.codesudoku.lablens.data.db.dao.ProfileDao
import com.codesudoku.lablens.data.db.entity.HealthParameterEntity
import com.codesudoku.lablens.data.db.entity.HealthRecordEntity
import com.codesudoku.lablens.data.db.entity.ProfileEntity

@Database(
    entities = [
        ProfileEntity::class,
        HealthRecordEntity::class,
        HealthParameterEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LabLensDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun healthRecordDao(): HealthRecordDao
    abstract fun healthParameterDao(): HealthParameterDao
}

