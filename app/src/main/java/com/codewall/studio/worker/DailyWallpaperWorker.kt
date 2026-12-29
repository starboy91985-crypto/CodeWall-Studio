package com.codewall.studio.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.codewall.studio.CodeWallApplication
import com.codewall.studio.util.NotificationHelper
import com.codewall.studio.wallpaper.ActiveWallpaperStore
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class DailyWallpaperWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? CodeWallApplication ?: return Result.failure()
        val prefs = app.preferences.settingsFlow.first()
        app.repository.ensureStartersSeeded()

        val allProjects = app.repository.projectsFlow.first()
        if (allProjects.isEmpty()) return Result.success()

        val currentActive = ActiveWallpaperStore.observeActiveWallpaper(applicationContext).first()
        val now = System.currentTimeMillis()
        val unlocked = prefs.premiumUnlockUntilMs > now

        val categoryFiltered = when (prefs.dailyChangeCategory) {
            "All" -> allProjects
            "8K Only" -> allProjects.filter { it.title.contains("8K", ignoreCase = true) }
            "Daily" -> allProjects.filter { it.isRemoteDaily || it.category.equals("Daily", ignoreCase = true) }
            else -> allProjects.filter { it.category.equals(prefs.dailyChangeCategory, ignoreCase = true) }
        }

        val pool = (categoryFiltered.ifEmpty { allProjects })
            .filter { !it.isPremium || unlocked }
            .ifEmpty { allProjects }

        val candidates = pool.filter { it.id != currentActive.projectId }.ifEmpty { pool }
        val chosen = candidates.random()

        ActiveWallpaperStore.setActiveWallpaper(
            applicationContext,
            chosen.copy(allowNetwork = prefs.allowExternalNetwork).toRenderConfig()
        )
        app.preferences.recordDailyChangeTimestamp(now)

        if (prefs.notificationsEnabled) {
            NotificationHelper.notifyDailyWallpaperChanged(applicationContext, chosen.title)
        }
        return Result.success()
    }
}

object DailyWallpaperScheduler {

    private const val PERIODIC_WORK_NAME = "codewall_daily_wallpaper_rotation"

    fun scheduleDaily(context: Context) {
        val request = PeriodicWorkRequestBuilder<DailyWallpaperWorker>(24, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelDaily(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(PERIODIC_WORK_NAME)
    }

    fun rotateNow(context: Context) {
        val request = OneTimeWorkRequestBuilder<DailyWallpaperWorker>().build()
        WorkManager.getInstance(context).enqueue(request)
    }
}
