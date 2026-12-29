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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import com.codewall.studio.wallpaper.StaticWallpaperTarget
import kotlinx.coroutines.delay
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullscreenPreviewScreen(
    project: WallpaperProjectEntity,
    onBack: () -> Unit,
    onThumbnailCaptured: (Long, Bitmap) -> Unit = { _, _ -> },
    onApplyLiveWallpaper: (Bitmap?) -> Unit,
    onApplyDirectEngine: (Bitmap?, Boolean) -> Unit = { _, _ -> },
    onApplyStaticWallpaper: (Bitmap?, StaticWallpaperTarget) -> Unit = { _, _ -> }
) {
    val controller = rememberCodeWebPreviewController()
    var isPageReady by remember(project.id) { mutableStateOf(false) }
    var showApplySheet by remember { mutableStateOf(false) }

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
            onClick = { showApplySheet = true },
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
                text = "  Set Wallpaper",
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    if (showApplySheet) {
        ModalBottomSheet(
            onDismissRequest = { showApplySheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Choose Wallpaper Engine",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "If your phone's Theme Store blocks Live Wallpapers, use the built-in Direct HTML Engine.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = {
                        showApplySheet = false
                        onApplyDirectEngine(controller.captureBitmap(), true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null)
                    Text(
                        text = "  Direct HTML Engine (No Theme Store)",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        showApplySheet = false
                        onApplyLiveWallpaper(controller.captureBitmap())
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ElectricCyan)
                    Text(
                        text = "  System Live Wallpaper (120 FPS)",
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showApplySheet = false
                            onApplyStaticWallpaper(controller.captureBitmap(), StaticWallpaperTarget.HOME_SCREEN)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null)
                        Text(" Home")
                    }
                    OutlinedButton(
                        onClick = {
                            showApplySheet = false
                            onApplyStaticWallpaper(controller.captureBitmap(), StaticWallpaperTarget.LOCK_SCREEN)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Lock")
                    }
                    OutlinedButton(
                        onClick = {
                            showApplySheet = false
                            onApplyStaticWallpaper(controller.captureBitmap(), StaticWallpaperTarget.BOTH)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Both")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
