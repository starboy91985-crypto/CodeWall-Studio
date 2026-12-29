package com.codewall.studio.util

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
import com.codewall.studio.data.local.WallpaperProjectEntity
import com.codewall.studio.runtime.SandboxedCodeWebView
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.FileOutputStream

object WallpaperThumbnailGenerator {

    private const val THUMB_WIDTH = 360
    private const val THUMB_HEIGHT = 424

    suspend fun generateMissingThumbnails(
        context: Context,
        projects: List<WallpaperProjectEntity>,
        onThumbnailSaved: suspend (projectId: Long, path: String) -> Unit
    ) {
        val missing = projects.filter { project ->
            val path = project.thumbnailPath
            path.isNullOrBlank() || !File(path).exists()
        }
        if (missing.isEmpty()) return

        withContext(Dispatchers.Main) {
            var imageReader: ImageReader? = null
            var virtualDisplay: VirtualDisplay? = null
            var presentation: ThumbPresentation? = null
            var webView: SandboxedCodeWebView? = null
            var pageLoadedSignal: CompletableDeferred<Unit>? = null

            try {
                val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
                val densityDpi = context.resources.displayMetrics.densityDpi

                imageReader = ImageReader.newInstance(
                    THUMB_WIDTH,
                    THUMB_HEIGHT,
                    PixelFormat.RGBA_8888,
                    2
                )
                virtualDisplay = displayManager.createVirtualDisplay(
                    "CodeWallThumbDisplay",
                    THUMB_WIDTH,
                    THUMB_HEIGHT,
                    densityDpi,
                    imageReader.surface,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY
                )

                val displayContext = context.createDisplayContext(virtualDisplay.display)
                val wv = SandboxedCodeWebView(
                    context = displayContext,
                    onPageFinishedCallback = {
                        pageLoadedSignal?.complete(Unit)
                    }
                )
                webView = wv

                val pres = ThumbPresentation(displayContext, virtualDisplay.display, wv)
                pres.show()
                presentation = pres

                // Give the VirtualDisplay & WebView a brief moment to attach
                delay(200L)

                for (project in missing) {
                    val signal = CompletableDeferred<Unit>()
                    pageLoadedSignal = signal

                    wv.render(project.toRenderConfig())
                    withTimeoutOrNull(2500L) {
                        signal.await()
                    }
                    // Allow WebGL / Canvas2D / Python animation to render visible frames
                    delay(750L)

                    val bitmap = wv.captureBitmap() ?: acquireBitmapFromReader(imageReader)
                    if (bitmap != null) {
                        val savedPath = withContext(Dispatchers.IO) {
                            savePng(context, project.id, bitmap)
                        }
                        runCatching { bitmap.recycle() }
                        if (savedPath != null) {
                            onThumbnailSaved(project.id, savedPath)
                        }
                    }
                }
            } catch (_: Throwable) {
                // Non-fatal: fallback preview remains visible if VirtualDisplay is unavailable
            } finally {
                presentation?.dismiss()
                webView?.destroySafely()
                virtualDisplay?.release()
                imageReader?.close()
            }
        }
    }

    private fun acquireBitmapFromReader(reader: ImageReader): Bitmap? {
        return runCatching {
            val image = reader.acquireLatestImage() ?: return null
            image.use { img ->
                val plane = img.planes[0]
                val buffer = plane.buffer
                val pixelStride = plane.pixelStride
                val rowStride = plane.rowStride
                val rowPadding = rowStride - pixelStride * THUMB_WIDTH
                val bmp = Bitmap.createBitmap(
                    THUMB_WIDTH + rowPadding / pixelStride,
                    THUMB_HEIGHT,
                    Bitmap.Config.ARGB_8888
                )
                bmp.copyPixelsFromBuffer(buffer)
                if (rowPadding == 0) {
                    bmp
                } else {
                    val cropped = Bitmap.createBitmap(bmp, 0, 0, THUMB_WIDTH, THUMB_HEIGHT)
                    bmp.recycle()
                    cropped
                }
            }
        }.getOrNull()
    }

    private fun savePng(context: Context, projectId: Long, bitmap: Bitmap): String? {
        return runCatching {
            val dir = File(context.filesDir, "thumbnails").apply { mkdirs() }
            val file = File(dir, "thumb_$projectId.png")
            val scaled = if (bitmap.width == THUMB_WIDTH && bitmap.height == THUMB_HEIGHT) {
                bitmap
            } else {
                Bitmap.createScaledBitmap(bitmap, THUMB_WIDTH, THUMB_HEIGHT, true)
            }
            FileOutputStream(file).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 90, out)
            }
            if (scaled !== bitmap) scaled.recycle()
            file.absolutePath
        }.getOrNull()
    }

    private class ThumbPresentation(
        context: Context,
        display: Display,
        private val webView: SandboxedCodeWebView
    ) : Presentation(context, display) {

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            val root = FrameLayout(context).apply {
                setBackgroundColor(Color.BLACK)
                layoutParams = ViewGroup.LayoutParams(THUMB_WIDTH, THUMB_HEIGHT)
            }
            webView.layoutParams = FrameLayout.LayoutParams(THUMB_WIDTH, THUMB_HEIGHT)
            root.addView(webView)
            setContentView(root)
        }
    }
}
