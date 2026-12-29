package com.codewall.studio.wallpaper

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Direct HTML-to-Wallpaper Engine Service (Plugin) that bypasses OEM Theme Store restrictions.
 * Renders the active HTML/CSS/JS/Python/GLSL wallpaper directly on-device and updates
 * Home & Lock screen via WallpaperManager on unlock and periodic intervals.
 */
class DirectWallpaperEngineService : Service() {

    companion object {
        private const val CHANNEL_ID = "codewall_direct_engine"
        private const val NOTIF_ID = 2001
        private const val ACTION_STOP = "com.codewall.studio.ACTION_STOP_DIRECT_ENGINE"
        private const val REFRESH_INTERVAL_MS = 60_000L

        fun start(context: Context) {
            runCatching {
                val intent = Intent(context, DirectWallpaperEngineService::class.java)
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, DirectWallpaperEngineService::class.java))
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var loopJob: Job? = null
    private var unlockReceiver: BroadcastReceiver? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundNotification()
        registerUnlockReceiver()
        startRefreshLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        scope.launch {
            renderAndApplyCurrent()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        loopJob?.cancel()
        unlockReceiver?.let { runCatching { unregisterReceiver(it) } }
        unlockReceiver = null
        scope.cancel()
        super.onDestroy()
    }

    private fun startRefreshLoop() {
        loopJob?.cancel()
        loopJob = scope.launch {
            while (isActive) {
                delay(REFRESH_INTERVAL_MS)
                val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
                val screenOn = pm?.isInteractive ?: true
                if (screenOn) {
                    renderAndApplyCurrent()
                }
            }
        }
    }

    private fun registerUnlockReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                scope.launch {
                    renderAndApplyCurrent()
                }
            }
        }
        unlockReceiver = receiver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(receiver, filter)
        }
    }

    private suspend fun renderAndApplyCurrent() {
        val config = ActiveWallpaperStore.observeActiveWallpaper(applicationContext).first()
        val bitmap = HtmlWallpaperRenderer.renderToBitmap(applicationContext, config) ?: return
        try {
            WallpaperApplier.applyStaticBitmap(
                applicationContext,
                bitmap,
                StaticWallpaperTarget.BOTH
            )
        } finally {
            runCatching { bitmap.recycle() }
        }
    }

    private fun startForegroundNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Direct Wallpaper Engine",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps HTML wallpapers active on phones without Theme Store Live support"
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }

        val stopIntent = Intent(this, DirectWallpaperEngineService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPi = PendingIntent.getService(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_gallery)
            .setContentTitle("CodeWall Direct Engine Active")
            .setContentText("Running HTML wallpaper directly (Theme Store bypassed)")
            .setOngoing(true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopPi)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIF_ID,
                notif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIF_ID, notif)
        }
    }
}
