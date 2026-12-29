package com.codewall.studio

import android.app.Application
import com.codewall.studio.data.preferences.AppPreferences
import com.codewall.studio.data.repository.WallpaperRepository
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CodeWallApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var repository: WallpaperRepository
        private set

    lateinit var preferences: AppPreferences
        private set

    override fun onCreate() {
        super.onCreate()
        repository = WallpaperRepository(this)
        preferences = AppPreferences(this)
        appScope.launch {
            repository.ensureStartersSeeded()
            runCatching { MobileAds.initialize(this@CodeWallApplication) {} }
        }
    }
}
