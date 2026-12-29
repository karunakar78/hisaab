package com.hisaab.app

import android.app.Application
import com.hisaab.app.data.local.HisaabDatabase
import com.hisaab.app.data.local.seedDefaults
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class HisaabApplication : Application() {
    @Inject lateinit var database: HisaabDatabase

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        scope.launch { database.seedDefaults() }
    }
}
