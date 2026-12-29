package com.codewall.studio.wallpaper

import android.app.Presentation
import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.Display
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.RequiresApi
import com.codewall.studio.runtime.SandboxedCodeWebView
import com.codewall.studio.runtime.WallpaperRenderConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class CodeLiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine {
        return CodeWallpaperEngine()
    }

    private inner class CodeWallpaperEngine : Engine() {

        private val mainHandler = Handler(Looper.getMainLooper())
        private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

        private var virtualDisplay: VirtualDisplay? = null
        private var presentation: WallpaperPresentation? = null
        private var webView: SandboxedCodeWebView? = null

        private var currentConfig: WallpaperRenderConfig? = null
        private var surfaceWidth: Int = 0
        private var surfaceHeight: Int = 0
        private var isVisibleEngine: Boolean = false
        private var deviceBridgeJob: Job? = null
        private var colorRefreshJob: Job? = null

        @Volatile
        private var latestWallpaperColors: WallpaperColors? = null

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)

            engineScope.launch {
                ActiveWallpaperStore.observeActiveWallpaper(applicationContext).collectLatest { config ->
                    currentConfig = config
                    setTouchEventsEnabled(config.touchEnabled)
                    mainHandler.post {
                        webView?.render(config)
                    }
                    scheduleColorComputation(delayMs = 900L)
                }
            }
        }

        override fun onSurfaceChanged(
            holder: SurfaceHolder,
            format: Int,
            width: Int,
            height: Int
        ) {
            super.onSurfaceChanged(holder, format, width, height)
            if (width <= 0 || height <= 0) return

            val existingVd = virtualDisplay
            val existingPres = presentation
            val existingWv = webView

            if (existingVd != null && existingPres != null && existingWv != null) {
                // Reuse existing WebView & VirtualDisplay so folder opens / transitions NEVER flash the static wallpaper
                existingVd.setSurface(holder.surface)
                if (surfaceWidth != width || surfaceHeight != height) {
                    surfaceWidth = width
                    surfaceHeight = height
                    existingVd.resize(width, height, resources.displayMetrics.densityDpi)
                    existingPres.resize(width, height)
                }
                if (!existingPres.isShowing) {
                    existingPres.show()
                }
            } else {
                surfaceWidth = width
                surfaceHeight = height
                setupVirtualDisplay(holder, width, height)
            }
        }

        override fun onSurfaceRedrawNeeded(holder: SurfaceHolder) {
            super.onSurfaceRedrawNeeded(holder)
            virtualDisplay?.setSurface(holder.surface)
            mainHandler.post {
                presentation?.let { if (!it.isShowing) it.show() }
                webView?.setPaused(!isVisibleEngine)
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            releasePresentationAndDisplay()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            super.onVisibilityChanged(visible)
            isVisibleEngine = visible
            val touchOn = currentConfig?.touchEnabled ?: true
            setTouchEventsEnabled(touchOn)

            mainHandler.post {
                webView?.setPaused(!visible)
                if (visible) {
                    presentation?.let { if (!it.isShowing) it.show() }
                    webView?.requestFocus()
                    webView?.updateDeviceState()
                }
            }
            if (visible) {
                startDeviceBridgeTicker()
                scheduleColorComputation(delayMs = 1200L)
            } else {
                deviceBridgeJob?.cancel()
                deviceBridgeJob = null
            }
        }

        override fun onTouchEvent(event: MotionEvent) {
            val config = currentConfig
            if (config == null || config.touchEnabled) {
                if (Looper.myLooper() == Looper.getMainLooper()) {
                    webView?.dispatchTouchEvent(event)
                } else {
                    val copy = MotionEvent.obtain(event)
                    mainHandler.post {
                        webView?.dispatchTouchEvent(copy)
                        copy.recycle()
                    }
                }
            }
            super.onTouchEvent(event)
        }

        override fun onCommand(
            action: String?,
            x: Int,
            y: Int,
            z: Int,
            extras: Bundle?,
            resultRequested: Boolean
        ): Bundle? {
            when (action) {
                WallpaperManager.COMMAND_TAP,
                WallpaperManager.COMMAND_SECONDARY_TAP -> {
                    val config = currentConfig
                    if (config == null || config.touchEnabled) {
                        mainHandler.post {
                            webView?.dispatchWallpaperTap(x, y)
                        }
                    }
                }
                "android.wallpaper.wakingUp" -> {
                    setTouchEventsEnabled(currentConfig?.touchEnabled ?: true)
                    mainHandler.post {
                        webView?.setPaused(false)
                        webView?.updateDeviceState()
                    }
                }
                "android.wallpaper.goingToSleep" -> {
                    mainHandler.post {
                        webView?.setPaused(true)
                    }
                }
            }
            return super.onCommand(action, x, y, z, extras, resultRequested)
        }

        @RequiresApi(Build.VERSION_CODES.O_MR1)
        override fun onComputeColors(): WallpaperColors? {
            return latestWallpaperColors ?: super.onComputeColors()
        }

        override fun onDestroy() {
            colorRefreshJob?.cancel()
            deviceBridgeJob?.cancel()
            releasePresentationAndDisplay()
            engineScope.cancel()
            super.onDestroy()
        }

        private fun scheduleColorComputation(delayMs: Long) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) return
            colorRefreshJob?.cancel()
            colorRefreshJob = engineScope.launch {
                delay(delayMs)
                computeAndNotifyDynamicColors()
            }
        }

        private fun computeAndNotifyDynamicColors() {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) return
            val wv = webView ?: return
            val raw = wv.captureBitmap() ?: return
            try {
                val scaled = Bitmap.createScaledBitmap(raw, 128, 128, true)
                val colors = WallpaperColors.fromBitmap(scaled)
                if (scaled !== raw) scaled.recycle()
                latestWallpaperColors = colors
                notifyColorsChanged()
            } catch (_: Throwable) {
            } finally {
                runCatching { raw.recycle() }
            }
        }

        private fun startDeviceBridgeTicker() {
            deviceBridgeJob?.cancel()
            deviceBridgeJob = engineScope.launch {
                var ticks = 0
                while (isActive && isVisibleEngine) {
                    webView?.updateDeviceState()
                    ticks++
                    if (ticks % 3 == 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                        computeAndNotifyDynamicColors()
                    }
                    delay(5000L)
                }
            }
        }

        private fun setupVirtualDisplay(holder: SurfaceHolder, width: Int, height: Int) {
            releasePresentationAndDisplay()

            val displayManager = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
            val densityDpi = resources.displayMetrics.densityDpi

            val vd = displayManager.createVirtualDisplay(
                "CodeWallLiveDisplay",
                width,
                height,
                densityDpi,
                holder.surface,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY
            )
            virtualDisplay = vd

            val displayContext = applicationContext.createDisplayContext(vd.display)
            val wv = SandboxedCodeWebView(
                context = applicationContext,
                onPageFinishedCallback = {
                    scheduleColorComputation(delayMs = 700L)
                }
            )
            webView = wv

            val pres = WallpaperPresentation(displayContext, vd.display, wv, width, height)
            pres.show()
            presentation = pres

            currentConfig?.let { config ->
                wv.render(config)
                wv.setPaused(!isVisibleEngine)
            }
        }

        private fun releasePresentationAndDisplay() {
            presentation?.dismiss()
            presentation = null
            webView?.destroySafely()
            webView = null
            virtualDisplay?.release()
            virtualDisplay = null
        }
    }

    private class WallpaperPresentation(
        context: Context,
        display: Display,
        private val webView: SandboxedCodeWebView,
        private var widthPx: Int,
        private var heightPx: Int
    ) : Presentation(context, display) {

        private var rootContainer: FrameLayout? = null

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            val root = FrameLayout(context).apply {
                setBackgroundColor(Color.BLACK)
                layoutParams = ViewGroup.LayoutParams(widthPx, heightPx)
            }
            webView.layoutParams = FrameLayout.LayoutParams(widthPx, heightPx)
            root.addView(webView)
            rootContainer = root
            setContentView(root)
        }

        fun resize(newWidth: Int, newHeight: Int) {
            widthPx = newWidth
            heightPx = newHeight
            rootContainer?.layoutParams = ViewGroup.LayoutParams(newWidth, newHeight)
            webView.layoutParams = FrameLayout.LayoutParams(newWidth, newHeight)
        }
    }
}
