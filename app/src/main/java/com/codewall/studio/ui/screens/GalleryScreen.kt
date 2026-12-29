package com.codewall.studio.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.codewall.studio.data.local.WallpaperProjectEntity
import com.codewall.studio.runtime.CodeType
import com.codewall.studio.ui.components.AdMobWallpaperBanner
import com.codewall.studio.ui.theme.ElectricCyan
import com.codewall.studio.ui.theme.ElectricViolet
import com.codewall.studio.update.AppUpdateInfo
import java.io.File
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val GALLERY_CATEGORIES = listOf(
    "All",
    "Interactive",
    "Nature & Weather",
    "Neon & Cyber",
    "Space",
    "Python Art",
    "Shaders",
    "Daily",
    "My Code"
)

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
    onRotateDaily: () -> Unit,
    onStartUpdate: () -> Unit,
    onDismissUpdate: () -> Unit,
    onOpenEditor: (WallpaperProjectEntity) -> Unit,
    onPreviewProject: (WallpaperProjectEntity) -> Unit,
    onNewProject: () -> Unit,
    onDeleteProject: (WallpaperProjectEntity) -> Unit,
    onOpenSettings: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var pendingUnlockProject by remember { mutableStateOf<WallpaperProjectEntity?>(null) }

    val filteredProjects = remember(projects, selectedCategory) {
        when (selectedCategory) {
            "All" -> projects
            "Daily" -> projects.filter { it.isRemoteDaily || it.category == "Daily" }
            "My Code" -> projects.filter { !it.isStarter && !it.isRemoteDaily }
            else -> projects.filter { it.category.equals(selectedCategory, ignoreCase = true) }
        }
    }

    fun handleCardClick(project: WallpaperProjectEntity, forcePreview: Boolean) {
        if (project.isPremium && !isPremiumUnlocked) {
            pendingUnlockProject = project
            return
        }
        // App-provided wallpapers NEVER expose source code; only user-created code opens Editor
        val isAppProvided = project.isStarter || project.isRemoteDaily
        if (forcePreview || isAppProvided) {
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
                            text = "${filteredProjects.size} Wallpapers • 120 FPS • by starboyzind",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onRotateDaily) {
                        Icon(Icons.Default.Shuffle, contentDescription = "Switch Daily Wallpaper")
                    }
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
                Icon(Icons.Default.Add, contentDescription = "Write Your Own Code")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GALLERY_CATEGORIES.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricViolet.copy(alpha = 0.28f),
                            selectedLabelColor = ElectricCyan
                        )
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(14.dp),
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

                val topChunk = filteredProjects.take(2)
                val restChunk = filteredProjects.drop(2)

                items(topChunk, key = { it.id }) { project ->
                    WallpaperCard(
                        project = project,
                        isPremiumUnlocked = isPremiumUnlocked,
                        onClick = { handleCardClick(project, forcePreview = false) },
                        onPreview = { handleCardClick(project, forcePreview = true) },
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
                        onClick = { handleCardClick(project, forcePreview = false) },
                        onPreview = { handleCardClick(project, forcePreview = true) },
                        onDelete = { onDeleteProject(project) }
                    )
                }
            }
        }
    }

    val unlockTarget = pendingUnlockProject
    if (unlockTarget != null) {
        AlertDialog(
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
            ) {
                if (thumbBitmap != null) {
                    Image(
                        bitmap = thumbBitmap,
                        contentDescription = project.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF0A0D16), Color(0xFF16132E))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = ElectricCyan
                            )
                            Text(
                                text = "Rendering Preview",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                    }
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = project.category.ifBlank { type.shortLabel },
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
                        project.isPremium -> "Premium"
                        project.isRemoteDaily -> "Daily"
                        project.isStarter -> "Studio"
                        else -> "My Code"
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

@Composable
private fun ProceduralWallpaperPreview(
    title: String,
    category: String,
    codeType: CodeType,
    modifier: Modifier = Modifier
) {
    val seed = abs(title.hashCode())
    val palette = remember(seed, category, codeType) {
        when {
            category.contains("Space", true) -> listOf(Color(0xFF070A18), Color(0xFF1A1042), Color(0xFF00E5FF))
            category.contains("Nature", true) -> listOf(Color(0xFF071A1D), Color(0xFF103E36), Color(0xFF69F0AE))
            category.contains("Python", true) || codeType == CodeType.PYTHON -> listOf(Color(0xFF0C142B), Color(0xFF2E1259), Color(0xFFFF4081))
            category.contains("Shader", true) || codeType == CodeType.GLSL_SHADER -> listOf(Color(0xFF2A0838), Color(0xFF5C1140), Color(0xFFFF9100))
            category.contains("Interactive", true) -> listOf(Color(0xFF090E1A), Color(0xFF1C1347), Color(0xFF00E5FF))
            else -> listOf(Color(0xFF080D18), Color(0xFF161E3A), Color(0xFF7C4DFF))
        }
    }

    Canvas(
        modifier = modifier.background(
            Brush.linearGradient(listOf(palette[0], palette[1]))
        )
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val accent = palette[2]

        // Ambient glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.35f), Color.Transparent),
                center = Offset(cx, cy),
                radius = w * 0.55f
            ),
            center = Offset(cx, cy),
            radius = w * 0.55f
        )

        when {
            category.contains("Space", true) -> {
                for (i in 0 until 22) {
                    val sx = ((seed * (i + 3) * 37) % 100) / 100f * w
                    val sy = ((seed * (i + 7) * 53) % 100) / 100f * h
                    drawCircle(Color.White.copy(alpha = 0.65f), radius = 1.5f + (i % 3), center = Offset(sx, sy))
                }
                for (r in 1..3) {
                    drawCircle(accent.copy(alpha = 0.35f), radius = w * 0.14f * r, center = Offset(cx, cy), style = Stroke(width = 2.5f))
                }
            }
            category.contains("Python", true) -> {
                for (i in 0 until 12) {
                    val ang = (i / 12f) * 6.283f + (seed % 10)
                    val ox = cx + cos(ang) * w * 0.18f
                    val oy = cy + sin(ang) * w * 0.18f
                    drawCircle(accent.copy(alpha = 0.55f), radius = w * 0.16f, center = Offset(ox, oy), style = Stroke(width = 2f))
                }
            }
            category.contains("Nature", true) -> {
                val path = Path().apply {
                    moveTo(0f, h * 0.72f)
                    quadraticTo(w * 0.3f, h * 0.54f, w * 0.6f, h * 0.68f)
                    quadraticTo(w * 0.85f, h * 0.76f, w, h * 0.62f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path, color = accent.copy(alpha = 0.35f))
                drawCircle(Color(0xFFFFD54F).copy(alpha = 0.75f), radius = w * 0.11f, center = Offset(w * 0.74f, h * 0.25f))
            }
            else -> {
                for (k in 0 until 4) {
                    val p = Path()
                    val baseY = h * (0.35f + k * 0.1f)
                    p.moveTo(0f, baseY)
                    for (x in 0..10) {
                        val px = (x / 10f) * w
                        val py = baseY + sin(x * 0.8f + k + (seed % 5)) * (h * 0.06f)
                        p.lineTo(px, py)
                    }
                    drawPath(p, color = accent.copy(alpha = 0.5f), style = Stroke(width = 3f))
                }
            }
        }
    }
}
