package com.codesudoku.lablens.di

import android.content.Context
import androidx.room.Room
import com.codesudoku.lablens.data.db.LabLensDatabase
import com.codesudoku.lablens.data.db.dao.HealthParameterDao
import com.codesudoku.lablens.data.db.dao.HealthRecordDao
import com.codesudoku.lablens.data.db.dao.ProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LabLensDatabase =
        Room.databaseBuilder(
            context,
            LabLensDatabase::class.java,
            "lablens.db"
        ).build()

    @Provides
    fun provideProfileDao(db: LabLensDatabase): ProfileDao = db.profileDao()

    @Provides
    fun provideHealthRecordDao(db: LabLensDatabase): HealthRecordDao = db.healthRecordDao()

    @Provides
    fun provideHealthParameterDao(db: LabLensDatabase): HealthParameterDao = db.healthParameterDao()
}

