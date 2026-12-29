package com.codewall.studio.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codewall.studio.data.local.WallpaperProjectEntity
import com.codewall.studio.ui.components.CodeWebPreview
import com.codewall.studio.ui.components.rememberCodeWebPreviewController
import com.codewall.studio.ui.theme.ElectricCyan
import com.codewall.studio.ui.theme.ElectricViolet
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun FullscreenPreviewScreen(
    project: WallpaperProjectEntity,
    onBack: () -> Unit,
    onThumbnailCaptured: (Long, Bitmap) -> Unit = { _, _ -> },
    onApplyLiveWallpaper: (Bitmap?) -> Unit
) {
    val controller = rememberCodeWebPreviewController()
    var isPageReady by remember(project.id) { mutableStateOf(false) }

    LaunchedEffect(isPageReady, project.id) {
        if (isPageReady) {
            val missingThumb = project.thumbnailPath.isNullOrBlank() ||
                !File(project.thumbnailPath.orEmpty()).exists()
            if (missingThumb) {
                delay(900L)
                controller.captureBitmap()?.let { bmp ->
                    onThumbnailCaptured(project.id, bmp)
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        CodeWebPreview(
            config = project.toRenderConfig(),
            controller = controller,
            onPageFinished = { isPageReady = true },
            modifier = Modifier.fillMaxSize()
        )

        if (!isPageReady) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = ElectricCyan)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Rendering 8K Preview...",
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }

            Surface(
                color = Color.Black.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "${project.title} • ${project.targetFps} FPS",
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        Button(
            onClick = { onApplyLiveWallpaper(controller.captureBitmap()) },
            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(20.dp)
                .fillMaxWidth()
        ) {
            Icon(Icons.Default.Wallpaper, contentDescription = null)
            Text(
                text = "  Set as Live Wallpaper",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
