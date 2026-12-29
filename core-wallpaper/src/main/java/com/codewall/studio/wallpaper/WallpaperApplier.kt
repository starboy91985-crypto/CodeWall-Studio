package com.codewall.studio.wallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class StaticWallpaperTarget {
    HOME_SCREEN,
    LOCK_SCREEN,
    BOTH
}

object WallpaperApplier {

    fun launchLiveWallpaperPicker(context: Context): Boolean {
        val component = ComponentName(context, CodeLiveWallpaperService::class.java)
        val directIntent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(directIntent)
            true
        }.getOrElse {
            val chooserIntent = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching {
                context.startActivity(chooserIntent)
                true
            }.getOrDefault(false)
        }
    }

    suspend fun applyStaticBitmap(
        context: Context,
        bitmap: Bitmap,
        target: StaticWallpaperTarget
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val manager = WallpaperManager.getInstance(context)
            val flags = when (target) {
                StaticWallpaperTarget.HOME_SCREEN -> WallpaperManager.FLAG_SYSTEM
                StaticWallpaperTarget.LOCK_SCREEN -> WallpaperManager.FLAG_LOCK
                StaticWallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
            }
            try {
                manager.setBitmap(bitmap, null, true, flags)
            } catch (_: Throwable) {
                manager.setBitmap(bitmap)
            }
            Unit
        }
    }
}
