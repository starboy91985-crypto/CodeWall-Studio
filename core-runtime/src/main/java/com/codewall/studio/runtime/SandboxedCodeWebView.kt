package com.codewall.studio.runtime

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject
import java.io.ByteArrayInputStream

/**
 * Security-hardened WebView wrapper for running user HTML/CSS/JS/Python/GLSL wallpapers.
 */
@SuppressLint("SetJavaScriptEnabled")
class SandboxedCodeWebView(
    context: Context,
    private val onConsoleMessage: (RuntimeConsoleMessage) -> Unit = {},
    private val onPageFinishedCallback: (() -> Unit)? = null
) : WebView(context) {

    @Volatile
    private var allowExternalNetwork: Boolean = false

    init {
        setBackgroundColor(Color.BLACK)
        setLayerType(View.LAYER_TYPE_HARDWARE, null)
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false
        overScrollMode = OVER_SCROLL_NEVER

        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = false
            allowFileAccess = false
            allowContentAccess = false
            @Suppress("DEPRECATION")
            allowFileAccessFromFileURLs = false
            @Suppress("DEPRECATION")
            allowUniversalAccessFromFileURLs = false
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            cacheMode = WebSettings.LOAD_NO_CACHE
            useWideViewPort = true
            loadWithOverviewMode = true
        }

        addJavascriptInterface(Bridge(), "CodeWallBridge")

        webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val url = request?.url?.toString().orEmpty()
                val isLocal = url.startsWith("https://codewall.local") ||
                    url.startsWith("data:") ||
                    url.startsWith("about:blank")
                if (!allowExternalNetwork && !isLocal) {
                    return WebResourceResponse(
                        "text/plain",
                        "utf-8",
                        ByteArrayInputStream(ByteArray(0))
                    )
                }
                return super.shouldInterceptRequest(view, request)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                onPageFinishedCallback?.invoke()
            }
        }

        webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                if (consoleMessage != null) {
                    val level = when (consoleMessage.messageLevel()) {
                        ConsoleMessage.MessageLevel.ERROR -> RuntimeConsoleMessage.Level.ERROR
                        ConsoleMessage.MessageLevel.WARNING -> RuntimeConsoleMessage.Level.WARN
                        else -> RuntimeConsoleMessage.Level.INFO
                    }
                    onConsoleMessage(
                        RuntimeConsoleMessage(
                            level = level,
                            message = consoleMessage.message(),
                            line = consoleMessage.lineNumber()
                        )
                    )
                }
                return true
            }
        }
    }

    fun render(config: WallpaperRenderConfig) {
        allowExternalNetwork = config.allowNetwork
        DeviceStateProvider.refreshWeatherInBackground(context)
        val deviceState = DeviceStateProvider.readState(context)
        val compiledHtml = CodeCompiler.compile(config, deviceState)
        loadDataWithBaseURL(
            "https://codewall.local/",
            compiledHtml,
            "text/html",
            "UTF-8",
            null
        )
    }

    fun updateDeviceState() {
        DeviceStateProvider.refreshWeatherInBackground(context)
        val state = DeviceStateProvider.readState(context)
        val js = "if(window.__codewallUpdateDeviceState){" +
            "window.__codewallUpdateDeviceState(" +
            "${state.batteryPercent}, ${state.isCharging}, " +
            "${JSONObject.quote(state.timeFormatted)}, ${JSONObject.quote(state.dateFormatted)}, " +
            "${JSONObject.quote(state.weatherCondition)}, ${state.tempC}, ${state.isDay}" +
            ");}"
        evaluateJavascript(js, null)
    }

    fun setPaused(paused: Boolean) {
        if (paused) {
            onPause()
        } else {
            onResume()
            resumeTimers()
        }
        evaluateJavascript("if(window.__codewallSetPaused){window.__codewallSetPaused($paused);}", null)
    }

    fun dispatchWallpaperTap(x: Int, y: Int) {
        evaluateJavascript("if(window.__codewallOnTap){window.__codewallOnTap($x, $y);}", null)
        val now = android.os.SystemClock.uptimeMillis()
        val down = android.view.MotionEvent.obtain(now, now, android.view.MotionEvent.ACTION_DOWN, x.toFloat(), y.toFloat(), 0)
        val up = android.view.MotionEvent.obtain(now, now + 50L, android.view.MotionEvent.ACTION_UP, x.toFloat(), y.toFloat(), 0)
        dispatchTouchEvent(down)
        dispatchTouchEvent(up)
        down.recycle()
        up.recycle()
    }

    fun setTargetFps(fps: Int) {
        evaluateJavascript("if(window.__codewallSetFps){window.__codewallSetFps($fps);}", null)
    }

    fun captureBitmap(): Bitmap? {
        val w = width.takeIf { it > 0 } ?: return null
        val h = height.takeIf { it > 0 } ?: return null
        return runCatching {
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            draw(canvas)
            bitmap
        }.getOrNull()
    }

    fun destroySafely() {
        stopLoading()
        removeJavascriptInterface("CodeWallBridge")
        destroy()
    }

    private inner class Bridge {
        @JavascriptInterface
        fun onRuntimeError(message: String, line: Int) {
            onConsoleMessage(
                RuntimeConsoleMessage(
                    level = RuntimeConsoleMessage.Level.ERROR,
                    message = message,
                    line = line
                )
            )
        }

        @JavascriptInterface
        fun onConsoleLog(message: String) {
            onConsoleMessage(
                RuntimeConsoleMessage(
                    level = RuntimeConsoleMessage.Level.INFO,
                    message = message
                )
            )
        }
    }
}
