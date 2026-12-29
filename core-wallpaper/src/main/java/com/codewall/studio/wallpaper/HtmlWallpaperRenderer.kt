package com.codewall.studio.wallpaper

import android.app.Presentation
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.os.Bundle
import android.view.Display
import android.view.ViewGroup
import android.widget.FrameLayout
import com.codewall.studio.runtime.SandboxedCodeWebView
import com.codewall.studio.runtime.WallpaperRenderConfig
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Built-in on-device HTML-to-Bitmap engine for phones whose OEM Theme Store blocks
 * or does not support third-party Live Wallpapers.
 */
object HtmlWallpaperRenderer {

    suspend fun renderToBitmap(
        context: Context,
        config: WallpaperRenderConfig
    ): Bitmap? = withContext(Dispatchers.Main) {
        val metrics = context.resources.displayMetrics
        val renderWidth = metrics.widthPixels.coerceIn(720, 1440)
        val renderHeight = metrics.heightPixels.coerceIn(1280, 3200)

        var imageReader: ImageReader? = null
        var virtualDisplay: VirtualDisplay? = null
        var presentation: RenderPresentation? = null
        var webView: SandboxedCodeWebView? = null

        try {
            val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
            imageReader = ImageReader.newInstance(
                renderWidth,
                renderHeight,
                PixelFormat.RGBA_8888,
                2
            )
            virtualDisplay = dm.createVirtualDisplay(
                "CodeWallDirectRender",
                renderWidth,
                renderHeight,
                metrics.densityDpi,
                imageReader.surface,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY
            )

            val displayContext = context.createDisplayContext(virtualDisplay.display)
            val loaded = CompletableDeferred<Unit>()
            val wv = SandboxedCodeWebView(
                context = context.applicationContext,
                onPageFinishedCallback = { loaded.complete(Unit) }
            )
            webView = wv

            val pres = RenderPresentation(displayContext, virtualDisplay.display, wv, renderWidth, renderHeight)
            pres.show()
            presentation = pres

            delay(180L)
            wv.render(config)
            withTimeoutOrNull(3000L) { loaded.await() }
            delay(850L)

            wv.captureBitmap() ?: acquireFromReader(imageReader, renderWidth, renderHeight)
        } catch (_: Throwable) {
            null
        } finally {
            presentation?.dismiss()
            webView?.destroySafely()
            virtualDisplay?.release()
            imageReader?.close()
        }
    }

    private fun acquireFromReader(reader: ImageReader, width: Int, height: Int): Bitmap? {
        return runCatching {
            val image = reader.acquireLatestImage() ?: return null
            image.use { img ->
                val plane = img.planes[0]
                val rowPadding = plane.rowStride - plane.pixelStride * width
                val bmp = Bitmap.createBitmap(
                    width + rowPadding / plane.pixelStride,
                    height,
                    Bitmap.Config.ARGB_8888
                )
                bmp.copyPixelsFromBuffer(plane.buffer)
                if (rowPadding == 0) bmp else {
                    val cropped = Bitmap.createBitmap(bmp, 0, 0, width, height)
                    bmp.recycle()
                    cropped
                }
            }
        }.getOrNull()
    }

    private class RenderPresentation(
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
