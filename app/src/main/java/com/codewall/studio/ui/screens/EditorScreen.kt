package com.codewall.studio.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codewall.studio.data.local.WallpaperProjectEntity
import com.codewall.studio.runtime.CodeType
import com.codewall.studio.runtime.RuntimeConsoleMessage
import com.codewall.studio.ui.components.CodeSyntaxTransformation
import com.codewall.studio.ui.components.CodeWebPreview
import com.codewall.studio.ui.components.rememberCodeWebPreviewController
import com.codewall.studio.ui.theme.ElectricCyan
import com.codewall.studio.ui.theme.ElectricViolet
import com.codewall.studio.ui.theme.StudioError
import com.codewall.studio.wallpaper.StaticWallpaperTarget

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    project: WallpaperProjectEntity,
    consoleLogs: List<RuntimeConsoleMessage>,
    isDarkTheme: Boolean,
    onBack: () -> Unit,
    onUpdateProject: ((WallpaperProjectEntity) -> WallpaperProjectEntity) -> Unit,
    onConsoleMessage: (RuntimeConsoleMessage) -> Unit,
    onClearConsole: () -> Unit,
    onFullscreenPreview: () -> Unit,
    onSaveOnly: (android.graphics.Bitmap?) -> Unit,
    onApplyLiveWallpaper: (android.graphics.Bitmap?) -> Unit,
    onApplyStaticWallpaper: (android.graphics.Bitmap?, StaticWallpaperTarget) -> Unit,
    onImportUri: (android.net.Uri) -> Unit,
    onExportProject: () -> Unit
) {
    val context = LocalContext.current
    val previewController = rememberCodeWebPreviewController()
    val codeType = CodeType.fromName(project.codeType)

    var splitTabIndex by remember { mutableIntStateOf(0) }
    var showPreviewPane by remember { mutableStateOf(true) }
    var showConsole by remember { mutableStateOf(false) }
    var showApplySheet by remember { mutableStateOf(false) }
    var showStaticTargets by remember { mutableStateOf(false) }
    var renderTrigger by remember { mutableIntStateOf(0) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportUri(uri)
    }

    val activeCodeText = when (codeType) {
        CodeType.SINGLE_HTML -> project.htmlCode
        CodeType.SPLIT_WEB -> when (splitTabIndex) {
            0 -> project.htmlCode
            1 -> project.cssCode
            else -> project.jsCode
        }
        CodeType.PURE_CSS -> project.cssCode
        CodeType.PYTHON -> project.pythonCode
        CodeType.GLSL_SHADER -> project.glslCode
    }

    var textFieldValue by remember(project.id, codeType, splitTabIndex, activeCodeText.length) {
        mutableStateOf(TextFieldValue(activeCodeText))
    }

    if (textFieldValue.text != activeCodeText) {
        textFieldValue = TextFieldValue(activeCodeText, TextRange(activeCodeText.length))
    }

    fun commitCodeChange(newVal: TextFieldValue) {
        textFieldValue = newVal
        onUpdateProject { cur ->
            when (codeType) {
                CodeType.SINGLE_HTML -> cur.copy(htmlCode = newVal.text)
                CodeType.SPLIT_WEB -> when (splitTabIndex) {
                    0 -> cur.copy(htmlCode = newVal.text)
                    1 -> cur.copy(cssCode = newVal.text)
                    else -> cur.copy(jsCode = newVal.text)
                }
                CodeType.PURE_CSS -> cur.copy(cssCode = newVal.text)
                CodeType.PYTHON -> cur.copy(pythonCode = newVal.text)
                CodeType.GLSL_SHADER -> cur.copy(glslCode = newVal.text)
            }
        }
    }

    fun insertSymbol(symbol: String) {
        val current = textFieldValue
        val start = current.selection.start.coerceIn(0, current.text.length)
        val end = current.selection.end.coerceIn(0, current.text.length)
        val updated = current.text.substring(0, start) + symbol + current.text.substring(end)
        val cursor = start + symbol.length
        commitCodeChange(TextFieldValue(updated, TextRange(cursor)))
    }

    val errorCount = consoleLogs.count { it.level == RuntimeConsoleMessage.Level.ERROR }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    OutlinedTextField(
                        value = project.title,
                        onValueChange = { title -> onUpdateProject { it.copy(title = title) } },
                        singleLine = true,
                        readOnly = project.isLocked,
                        textStyle = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                actions = {
                    if (!project.isLocked) {
                        IconButton(onClick = { importLauncher.launch(arrayOf("text/*", "*/*")) }) {
                            Icon(Icons.Default.FileOpen, contentDescription = "Import File")
                        }
                        IconButton(onClick = onExportProject) {
                            Icon(Icons.Default.IosShare, contentDescription = "Export Code")
                        }
                    }
                    IconButton(onClick = onFullscreenPreview) {
                        Icon(Icons.Default.Fullscreen, contentDescription = "Fullscreen Preview", tint = ElectricCyan)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                // Quick-insert symbol toolbar
                if (!project.isLocked) {
                    val symbols = listOf("<", ">", "/", "{", "}", "(", ")", ";", ":", "=", "\"", "'", "#")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        symbols.forEach { sym ->
                            Surface(
                                onClick = { insertSymbol(sym) },
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = sym,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = cm.primaryClip?.getItemAt(0)?.text?.toString()
                                if (!clip.isNullOrEmpty()) insertSymbol(clip)
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = "Paste", modifier = Modifier.size(18.dp))
                        }
                    }
                } else {
                    Text(
                        text = "Protected Official Wallpaper (starboyzind) • Read-Only",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            onClearConsole()
                            renderTrigger++
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Run")
                    }

                    IconButton(onClick = { showConsole = !showConsole }) {
                        Box {
                            Icon(
                                Icons.Default.BugReport,
                                contentDescription = "Console",
                                tint = if (errorCount > 0) StudioError else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (errorCount > 0) {
                                Surface(
                                    color = StudioError,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Text(
                                        text = "$errorCount",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        modifier = Modifier.padding(horizontal = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            showStaticTargets = false
                            showApplySheet = true
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                    ) {
                        Icon(Icons.Default.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save & Set Wallpaper", maxLines = 1)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // CodeType + FPS + Touch controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CodeType.entries.forEach { type ->
                    FilterChip(
                        selected = codeType == type,
                        onClick = {
                            onUpdateProject { it.copy(codeType = type.name) }
                            renderTrigger++
                        },
                        label = { Text(type.shortLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricViolet.copy(alpha = 0.25f),
                            selectedLabelColor = ElectricCyan
                        )
                    )
                }

                FilterChip(
                    selected = project.targetFps >= 60,
                    onClick = {
                        val nextFps = when (project.targetFps) {
                            30 -> 60
                            60 -> 120
                            else -> 30
                        }
                        onUpdateProject { it.copy(targetFps = nextFps) }
                        renderTrigger++
                    },
                    label = { Text("${project.targetFps} FPS") }
                )

                FilterChip(
                    selected = project.touchEnabled,
                    onClick = {
                        onUpdateProject { it.copy(touchEnabled = !it.touchEnabled) }
                        renderTrigger++
                    },
                    leadingIcon = {
                        Icon(Icons.Default.TouchApp, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("Touch") }
                )

                FilterChip(
                    selected = showPreviewPane,
                    onClick = { showPreviewPane = !showPreviewPane },
                    label = { Text(if (showPreviewPane) "Hide Preview" else "Show Preview") }
                )
            }

            if (codeType == CodeType.SPLIT_WEB) {
                TabRow(selectedTabIndex = splitTabIndex) {
                    listOf("HTML", "CSS", "JS").forEachIndexed { idx, label ->
                        Tab(
                            selected = splitTabIndex == idx,
                            onClick = { splitTabIndex = idx },
                            text = { Text(label) }
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showPreviewPane) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, ElectricViolet.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                ) {
                    CodeWebPreview(
                        config = project.toRenderConfig(),
                        controller = previewController,
                        renderKey = renderTrigger to project.id,
                        onConsoleMessage = onConsoleMessage,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            AnimatedVisibility(visible = showConsole) {
                Surface(
                    color = Color(0xFF0E121B),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                ) {
                    if (consoleLogs.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                "Console clean — 0 errors",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElectricCyan
                            )
                        }
                    } else {
                        LazyColumn(modifier = Modifier.padding(8.dp)) {
                            items(consoleLogs) { log ->
                                val col = when (log.level) {
                                    RuntimeConsoleMessage.Level.ERROR -> StudioError
                                    RuntimeConsoleMessage.Level.WARN -> Color(0xFFFFB74D)
                                    RuntimeConsoleMessage.Level.INFO -> ElectricCyan
                                }
                                Text(
                                    text = if (log.line > 0) "[L${log.line}] ${log.message}" else log.message,
                                    color = col,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Line-numbered syntax-highlighted code editor
            val editorScroll = rememberScrollState()
            val lines = remember(textFieldValue.text) {
                textFieldValue.text.split("\n").size.coerceAtLeast(1)
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDarkTheme) Color(0xFF0D111A) else Color(0xFFF1F5FB))
                    .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                    .verticalScroll(editorScroll)
                    .padding(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .width(34.dp)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.End
                ) {
                    for (i in 1..lines) {
                        Text(
                            text = "$i",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                BasicTextField(
                    value = textFieldValue,
                    onValueChange = ::commitCodeChange,
                    readOnly = project.isLocked,
                    modifier = Modifier.weight(1f),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    ),
                    cursorBrush = SolidColor(ElectricCyan),
                    visualTransformation = remember(codeType, isDarkTheme) {
                        CodeSyntaxTransformation(codeType, isDarkTheme)
                    }
                )
            }
        }
    }

    if (showApplySheet) {
        ModalBottomSheet(
            onDismissRequest = { showApplySheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Save & Apply Wallpaper",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Choose how to apply '${project.title}' to your device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = {
                        val bmp = previewController.captureBitmap()
                        showApplySheet = false
                        onApplyLiveWallpaper(bmp)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Set as Animated Live Wallpaper")
                }

                OutlinedButton(
                    onClick = { showStaticTargets = !showStaticTargets },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Wallpaper, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Set as Static Wallpaper")
                }

                AnimatedVisibility(visible = showStaticTargets) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Home" to StaticWallpaperTarget.HOME_SCREEN,
                            "Lock" to StaticWallpaperTarget.LOCK_SCREEN,
                            "Both" to StaticWallpaperTarget.BOTH
                        ).forEach { (label, target) ->
                            OutlinedButton(
                                onClick = {
                                    val bmp = previewController.captureBitmap()
                                    showApplySheet = false
                                    onApplyStaticWallpaper(bmp, target)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(label)
                            }
                        }
                    }
                }

                TextButton(
                    onClick = {
                        val bmp = previewController.captureBitmap()
                        showApplySheet = false
                        onSaveOnly(bmp)
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save to Gallery Only")
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
