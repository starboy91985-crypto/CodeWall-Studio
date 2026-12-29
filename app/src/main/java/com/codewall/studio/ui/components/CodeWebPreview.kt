package com.codewall.studio.ui.components

import android.graphics.Bitmap
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.codewall.studio.runtime.RuntimeConsoleMessage
import com.codewall.studio.runtime.SandboxedCodeWebView
import com.codewall.studio.runtime.WallpaperRenderConfig
import kotlinx.coroutines.delay

@Stable
class CodeWebPreviewController {
    internal var webView: SandboxedCodeWebView? by mutableStateOf(null)

    fun captureBitmap(): Bitmap? = webView?.captureBitmap()

    fun reload(config: WallpaperRenderConfig) {
        webView?.render(config)
    }
}

@Composable
fun rememberCodeWebPreviewController(): CodeWebPreviewController {
    return remember { CodeWebPreviewController() }
}

@Composable
fun CodeWebPreview(
    config: WallpaperRenderConfig,
    modifier: Modifier = Modifier,
    controller: CodeWebPreviewController = rememberCodeWebPreviewController(),
    renderKey: Any = config,
    onConsoleMessage: (RuntimeConsoleMessage) -> Unit = {},
    onPageFinished: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val webView = remember {
        SandboxedCodeWebView(
            context = context,
            onConsoleMessage = onConsoleMessage,
            onPageFinishedCallback = onPageFinished
        ).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }

    DisposableEffect(webView) {
        controller.webView = webView
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> webView.setPaused(true)
                Lifecycle.Event.ON_RESUME -> {
                    webView.setPaused(false)
                    webView.updateDeviceState()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (controller.webView === webView) controller.webView = null
            webView.destroySafely()
        }
    }

    LaunchedEffect(renderKey) {
        webView.render(config)
    }

    LaunchedEffect(webView) {
        while (true) {
            delay(5000L)
            webView.updateDeviceState()
        }
    }

    AndroidView(
        factory = { webView },
        modifier = modifier
    )
}
