package com.codewall.studio.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextButton
import com.codewall.studio.data.local.WallpaperProjectEntity
import com.codewall.studio.runtime.CodeType
import com.codewall.studio.ui.components.AdMobWallpaperBanner
import com.codewall.studio.ui.theme.ElectricCyan
import com.codewall.studio.ui.theme.ElectricViolet
import com.codewall.studio.update.AppUpdateInfo
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    projects: List<WallpaperProjectEntity>,
    availableUpdate: AppUpdateInfo?,
    updateProgress: Float?,
    shouldShowAd: Boolean,
    isPremiumUnlocked: Boolean,
    admobBannerUnitId: String?,
    onAdImpression: () -> Unit,
    onRequestUnlockPremium: (onUnlocked: () -> Unit) -> Unit,
    onSyncNow: () -> Unit,
    onStartUpdate: () -> Unit,
    onDismissUpdate: () -> Unit,
    onOpenEditor: (WallpaperProjectEntity) -> Unit,
    onPreviewProject: (WallpaperProjectEntity) -> Unit,
    onNewProject: () -> Unit,
    onDeleteProject: (WallpaperProjectEntity) -> Unit,
    onOpenSettings: () -> Unit
) {
    var pendingUnlockProject by remember { mutableStateOf<WallpaperProjectEntity?>(null) }

    fun handleCardClick(project: WallpaperProjectEntity, openPreview: Boolean) {
        if (project.isPremium && !isPremiumUnlocked) {
            pendingUnlockProject = project
        } else if (openPreview) {
            onPreviewProject(project)
        } else {
            onOpenEditor(project)
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "CodeWall Studio",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${projects.size} Wallpapers • by starboyzind",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onSyncNow) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sync Daily Wallpapers")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNewProject,
                containerColor = ElectricViolet,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Wallpaper")
            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (availableUpdate != null) {
                item(span = { GridItemSpan(2) }) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ElectricViolet.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = ElectricCyan)
                                Text(
                                    text = "Update Available: v${availableUpdate.latestVersionName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = availableUpdate.changelog,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (updateProgress != null) {
                                LinearProgressIndicator(
                                    progress = { updateProgress },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = ElectricCyan
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = onDismissUpdate) {
                                        Text("Later")
                                    }
                                    Button(
                                        onClick = onStartUpdate,
                                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Update Now")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            val topChunk = projects.take(2)
            val restChunk = projects.drop(2)

            items(topChunk, key = { it.id }) { project ->
                WallpaperCard(
                    project = project,
                    isPremiumUnlocked = isPremiumUnlocked,
                    onClick = { handleCardClick(project, openPreview = false) },
                    onPreview = { handleCardClick(project, openPreview = true) },
                    onDelete = { onDeleteProject(project) }
                )
            }

            if (shouldShowAd) {
                item(span = { GridItemSpan(2) }) {
                    AdMobWallpaperBanner(
                        adUnitIdOverride = admobBannerUnitId,
                        onAdImpression = onAdImpression
                    )
                }
            }

            items(restChunk, key = { it.id }) { project ->
                WallpaperCard(
                    project = project,
                    isPremiumUnlocked = isPremiumUnlocked,
                    onClick = { handleCardClick(project, openPreview = false) },
                    onPreview = { handleCardClick(project, openPreview = true) },
                    onDelete = { onDeleteProject(project) }
                )
            }
        }
    }

    val unlockTarget = pendingUnlockProject
    if (unlockTarget != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { pendingUnlockProject = null },
            title = { Text("Unlock Premium Wallpaper", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Watch a short rewarded ad to unlock '${unlockTarget.title}' and all Premium wallpapers for 15 minutes."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = unlockTarget
                        pendingUnlockProject = null
                        onRequestUnlockPremium {
                            onPreviewProject(target)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                ) {
                    Text("Watch Ad (Unlock 15 Min)")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingUnlockProject = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun WallpaperCard(
    project: WallpaperProjectEntity,
    isPremiumUnlocked: Boolean,
    onClick: () -> Unit,
    onPreview: () -> Unit,
    onDelete: () -> Unit
) {
    val type = CodeType.fromName(project.codeType)
    val thumbBitmap = remember(project.thumbnailPath) {
        project.thumbnailPath?.let { path ->
            val file = File(path)
            if (file.exists()) BitmapFactory.decodeFile(path)?.asImageBitmap() else null
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(
                1.dp,
                MaterialTheme.colorScheme.surfaceVariant,
                RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.85f)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(
                        Brush.linearGradient(
                            when (type) {
                                CodeType.PYTHON -> listOf(Color(0xFF102542), Color(0xFF28184A))
                                CodeType.PURE_CSS -> listOf(Color(0xFF2A1458), Color(0xFF004D61))
                                CodeType.GLSL_SHADER -> listOf(Color(0xFF311042), Color(0xFF6A1B4D))
                                else -> listOf(Color(0xFF0E1B2B), Color(0xFF1B1145))
                            }
                        )
                    )
            ) {
                if (thumbBitmap != null) {
                    Image(
                        bitmap = thumbBitmap,
                        contentDescription = project.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = null,
                        tint = ElectricCyan.copy(alpha = 0.7f),
                        modifier = Modifier
                            .size(44.dp)
                            .align(Alignment.Center)
                    )
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = type.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                if (project.isPremium && !isPremiumUnlocked) {
                    Surface(
                        color = Color(0xFFFFB300),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "PREMIUM",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                } else if (project.isLocked) {
                    Surface(
                        color = ElectricViolet.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "LOCKED",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onPreview,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ElectricViolet.copy(alpha = 0.9f))
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Preview",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val tag = when {
                        project.isLocked -> "Protected"
                        project.isStarter -> "Starter"
                        else -> "Custom"
                    }
                    Text(
                        text = "${project.targetFps} FPS • $tag",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!project.isStarter && !project.isLocked) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
