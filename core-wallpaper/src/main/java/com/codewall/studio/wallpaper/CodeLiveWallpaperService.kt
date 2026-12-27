package com.codewall.studio.wallpaper

import android.app.Presentation
import android.content.Context
import android.graphics.Color
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.Display
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.ViewGroup
import android.widget.FrameLayout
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
            surfaceWidth = width
            surfaceHeight = height
            setupVirtualDisplay(holder, width, height)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            releasePresentationAndDisplay()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            super.onVisibilityChanged(visible)
            isVisibleEngine = visible
            mainHandler.post {
                webView?.setPaused(!visible)
                if (visible) {
                    webView?.updateDeviceState()
                }
            }
            if (visible) {
                startDeviceBridgeTicker()
            } else {
                deviceBridgeJob?.cancel()
                deviceBridgeJob = null
            }
        }

        override fun onTouchEvent(event: MotionEvent) {
            val config = currentConfig
            if (config == null || config.touchEnabled) {
                mainHandler.post {
                    webView?.dispatchTouchEvent(MotionEvent.obtain(event))
                }
            }
            super.onTouchEvent(event)
        }

        override fun onDestroy() {
            deviceBridgeJob?.cancel()
            releasePresentationAndDisplay()
            engineScope.cancel()
            super.onDestroy()
        }

        private fun startDeviceBridgeTicker() {
            deviceBridgeJob?.cancel()
            deviceBridgeJob = engineScope.launch {
                while (isActive && isVisibleEngine) {
                    webView?.updateDeviceState()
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

            val wv = SandboxedCodeWebView(applicationContext)
            webView = wv

            val pres = WallpaperPresentation(applicationContext, vd.display, wv, width, height)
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
        private val widthPx: Int,
        private val heightPx: Int
    ) : Presentation(context, display) {

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            val root = FrameLayout(context).apply {
                setBackgroundColor(Color.BLACK)
                layoutParams = ViewGroup.LayoutParams(widthPx, heightPx)
            }
            webView.layoutParams = FrameLayout.LayoutParams(widthPx, heightPx)
            root.addView(webView)
            setContentView(root)
        }
    }
}
