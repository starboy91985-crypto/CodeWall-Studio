package com.codewall.studio.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.codewall.studio.CodeWallApplication
import com.codewall.studio.data.local.WallpaperProjectEntity
import com.codewall.studio.data.preferences.AppSettingsState
import com.codewall.studio.runtime.CodeType
import com.codewall.studio.runtime.RuntimeConsoleMessage
import com.codewall.studio.security.AppIntegrityGuard
import com.codewall.studio.util.CodeFileHelper
import com.codewall.studio.wallpaper.ActiveWallpaperStore
import com.codewall.studio.wallpaper.StaticWallpaperTarget
import com.codewall.studio.wallpaper.WallpaperApplier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as CodeWallApplication
    private val repository = app.repository
    private val preferences = app.preferences

    val integrityReport = AppIntegrityGuard.verify(app)

    val projects: StateFlow<List<WallpaperProjectEntity>> = repository.projectsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSettingsState> = preferences.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsState())

    private val _editorProject = MutableStateFlow(defaultNewProject(CodeType.SINGLE_HTML))
    val editorProject: StateFlow<WallpaperProjectEntity> = _editorProject.asStateFlow()

    private val _consoleLogs = MutableStateFlow<List<RuntimeConsoleMessage>>(emptyList())
    val consoleLogs: StateFlow<List<RuntimeConsoleMessage>> = _consoleLogs.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun acceptOnboarding() {
        viewModelScope.launch {
            preferences.acceptOnboarding()
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { preferences.setDarkTheme(enabled) }
    }

    fun setDefaultFps(fps: Int) {
        viewModelScope.launch { preferences.setDefaultFps(fps) }
    }

    fun setDefaultTouch(enabled: Boolean) {
        viewModelScope.launch { preferences.setDefaultTouch(enabled) }
    }

    fun setAllowExternalNetwork(allowed: Boolean) {
        viewModelScope.launch {
            preferences.setAllowExternalNetwork(allowed)
            _editorProject.update { if (it.isLocked) it else it.copy(allowNetwork = allowed) }
        }
    }

    fun openProject(project: WallpaperProjectEntity) {
        _consoleLogs.value = emptyList()
        _editorProject.value = if (project.isLocked) {
            project
        } else {
            project.copy(allowNetwork = settings.value.allowExternalNetwork)
        }
    }

    fun createNewProject(codeType: CodeType = CodeType.SINGLE_HTML) {
        _consoleLogs.value = emptyList()
        val s = settings.value
        _editorProject.value = defaultNewProject(
            codeType = codeType,
            fps = s.defaultTargetFps,
            touch = s.defaultTouchEnabled,
            allowNet = s.allowExternalNetwork
        )
    }

    fun updateEditor(transform: (WallpaperProjectEntity) -> WallpaperProjectEntity) {
        if (_editorProject.value.isLocked) {
            _statusMessage.value = "Protected wallpaper cannot be modified"
            return
        }
        _editorProject.update(transform)
    }

    fun addConsoleMessage(msg: RuntimeConsoleMessage) {
        _consoleLogs.update { current ->
            (current + msg).takeLast(60)
        }
    }

    fun clearConsole() {
        _consoleLogs.value = emptyList()
    }

    fun saveProject(thumbnailBitmap: Bitmap?) {
        if (_editorProject.value.isLocked) {
            _statusMessage.value = "Protected wallpaper is already saved"
            return
        }
        viewModelScope.launch {
            val savedId = repository.saveProject(_editorProject.value, thumbnailBitmap)
            _editorProject.update { it.copy(id = savedId) }
            _statusMessage.value = "Saved to Gallery"
        }
    }

    fun saveAndApplyLiveWallpaper(thumbnailBitmap: Bitmap?) {
        viewModelScope.launch {
            val current = _editorProject.value
            val savedId = repository.saveProject(current, thumbnailBitmap)
            val updated = current.copy(id = savedId)
            _editorProject.value = updated
            ActiveWallpaperStore.setActiveWallpaper(app, updated.toRenderConfig())
            val launched = WallpaperApplier.launchLiveWallpaperPicker(app)
            _statusMessage.value = if (launched) {
                "Tap 'Set wallpaper' in the system preview"
            } else {
                "Saved! Open System Settings > Wallpaper to select CodeWall Studio Live"
            }
        }
    }

    fun saveAndApplyStaticWallpaper(bitmap: Bitmap?, target: StaticWallpaperTarget) {
        if (bitmap == null) {
            _statusMessage.value = "Preview not ready yet — wait 1 second and try again"
            return
        }
        viewModelScope.launch {
            val savedId = repository.saveProject(_editorProject.value, bitmap)
            _editorProject.update { it.copy(id = savedId) }
            val res = WallpaperApplier.applyStaticBitmap(app, bitmap, target)
            _statusMessage.value = if (res.isSuccess) {
                "Static wallpaper applied!"
            } else {
                "Failed: ${res.exceptionOrNull()?.message ?: "Unknown error"}"
            }
        }
    }

    fun deleteProject(project: WallpaperProjectEntity) {
        if (project.isLocked) {
            _statusMessage.value = "Protected wallpaper cannot be deleted"
            return
        }
        viewModelScope.launch {
            repository.deleteProject(project)
            _statusMessage.value = "Deleted '${project.title}'"
        }
    }

    fun importFromUri(uri: Uri) {
        CodeFileHelper.readFromUri(app, uri).onSuccess { imported ->
            _consoleLogs.value = emptyList()
            _editorProject.update { current ->
                when (imported.codeType) {
                    CodeType.PYTHON -> current.copy(
                        title = imported.title,
                        codeType = CodeType.PYTHON.name,
                        pythonCode = imported.content
                    )
                    CodeType.PURE_CSS -> current.copy(
                        title = imported.title,
                        codeType = CodeType.PURE_CSS.name,
                        cssCode = imported.content
                    )
                    CodeType.GLSL_SHADER -> current.copy(
                        title = imported.title,
                        codeType = CodeType.GLSL_SHADER.name,
                        glslCode = imported.content
                    )
                    CodeType.SPLIT_WEB -> current.copy(
                        title = imported.title,
                        codeType = CodeType.SPLIT_WEB.name,
                        jsCode = imported.content
                    )
                    CodeType.SINGLE_HTML -> current.copy(
                        title = imported.title,
                        codeType = CodeType.SINGLE_HTML.name,
                        htmlCode = imported.content
                    )
                }
            }
            _statusMessage.value = "Imported ${imported.title}"
        }.onFailure { err ->
            _statusMessage.value = "Import failed: ${err.message}"
        }
    }

    fun exportCurrentProject() {
        if (_editorProject.value.isLocked) {
            _statusMessage.value = "Protected wallpaper code cannot be exported"
            return
        }
        CodeFileHelper.shareProjectCode(app, _editorProject.value).onFailure { err ->
            _statusMessage.value = "Export failed: ${err.message}"
        }
    }

    private fun defaultNewProject(
        codeType: CodeType,
        fps: Int = 60,
        touch: Boolean = true,
        allowNet: Boolean = false
    ): WallpaperProjectEntity {
        return WallpaperProjectEntity(
            title = "Custom ${codeType.shortLabel} Wallpaper",
            codeType = codeType.name,
            htmlCode = "<canvas id=\"c\"></canvas>\n<script>\nconst c = document.getElementById('c');\nconst ctx = c.getContext('2d');\nc.width = innerWidth; c.height = innerHeight;\nfunction loop(t) {\n  ctx.fillStyle = '#0B0E14';\n  ctx.fillRect(0, 0, c.width, c.height);\n  ctx.fillStyle = '#00E5FF';\n  ctx.beginPath();\n  ctx.arc(c.width/2 + Math.sin(t*0.002)*80, c.height/2, 48, 0, Math.PI*2);\n  ctx.fill();\n  requestAnimationFrame(loop);\n}\nrequestAnimationFrame(loop);\n</script>",
            cssCode = ".stage {\n  background: linear-gradient(135deg, #0b0e14, #2a1458, #004d61);\n  background-size: 300% 300%;\n  animation: grad 10s ease infinite;\n}\n@keyframes grad {\n  0%, 100% { background-position: 0% 50%; }\n  50% { background-position: 100% 50%; }\n}",
            jsCode = "console.log('CodeWall Split Web Ready');",
            pythonCode = "import math\n\ndef animate(t):\n    clear('#0B0E14')\n    cx, cy = width / 2, height / 2\n    for i in range(18):\n        ang = i * (math.tau / 18) + t\n        x = cx + math.cos(ang) * 110\n        y = cy + math.sin(ang) * 110\n        circle(x, y, 10, hsv_to_rgb((i / 18 + t * 0.1) % 1.0, 0.9, 1.0))\n",
            glslCode = "precision highp float;\nuniform float u_time;\nuniform vec2 u_resolution;\nvoid main() {\n    vec2 uv = gl_FragCoord.xy / u_resolution;\n    gl_FragColor = vec4(uv.x, 0.3 + 0.3*sin(u_time), uv.y, 1.0);\n}",
            targetFps = fps,
            touchEnabled = touch,
            allowNetwork = allowNet,
            isStarter = false
        )
    }
}
