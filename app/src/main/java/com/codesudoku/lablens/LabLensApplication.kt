package com.codesudoku.lablens

import android.app.Application
import com.codesudoku.lablens.domain.usecase.SeedDataUseCase
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class LabLensApplication : Application() {

    @Inject lateinit var seedData: SeedDataUseCase

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            seedData()
        }
    }
}
