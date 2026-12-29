package com.codewall.studio.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.codewall.studio.BuildConfig
import com.codewall.studio.CodeWallApplication
import com.codewall.studio.data.local.WallpaperProjectEntity
import com.codewall.studio.data.preferences.AppPreferences
import com.codewall.studio.data.preferences.AppSettingsState
import com.codewall.studio.data.remote.RemoteFeedSync
import com.codewall.studio.runtime.CodeType
import com.codewall.studio.runtime.RuntimeConsoleMessage
import com.codewall.studio.security.AppIntegrityGuard
import com.codewall.studio.update.AppUpdateInfo
import com.codewall.studio.update.InAppUpdater
import com.codewall.studio.util.CodeFileHelper
import com.codewall.studio.util.NotificationHelper
import com.codewall.studio.util.WallpaperThumbnailGenerator
import com.codewall.studio.wallpaper.ActiveWallpaperStore
import com.codewall.studio.wallpaper.DirectWallpaperEngineService
import com.codewall.studio.wallpaper.StaticWallpaperTarget
import com.codewall.studio.wallpaper.WallpaperApplier
import com.codewall.studio.worker.DailyWallpaperScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as CodeWallApplication
    private val repository = app.repository
    private val preferences = app.preferences

    val integrityReport = AppIntegrityGuard.verify(app)

    val projects: StateFlow<List<WallpaperProjectEntity>> = repository.projectsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSettingsState> = preferences.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsState())

    private val _isInitializing = MutableStateFlow(true)
    val isInitializing: StateFlow<Boolean> = _isInitializing.asStateFlow()

    private val _availableUpdate = MutableStateFlow<AppUpdateInfo?>(null)
    val availableUpdate: StateFlow<AppUpdateInfo?> = _availableUpdate.asStateFlow()

    private val _updateProgress = MutableStateFlow<Float?>(null)
    val updateProgress: StateFlow<Float?> = _updateProgress.asStateFlow()

    private val _admobBannerUnitId = MutableStateFlow<String?>(null)
    val admobBannerUnitId: StateFlow<String?> = _admobBannerUnitId.asStateFlow()

    private val _admobRewardedUnitId = MutableStateFlow<String?>(null)
    val admobRewardedUnitId: StateFlow<String?> = _admobRewardedUnitId.asStateFlow()

    private val _shouldShowAd = MutableStateFlow(false)
    val shouldShowAd: StateFlow<Boolean> = _shouldShowAd.asStateFlow()

    private val _isPremiumUnlocked = MutableStateFlow(false)
    val isPremiumUnlocked: StateFlow<Boolean> = _isPremiumUnlocked.asStateFlow()

    private var adRewardRecordedForCycle = false

    private val _editorProject = MutableStateFlow(defaultNewProject(CodeType.SINGLE_HTML))
    val editorProject: StateFlow<WallpaperProjectEntity> = _editorProject.asStateFlow()

    private val _consoleLogs = MutableStateFlow<List<RuntimeConsoleMessage>>(emptyList())
    val consoleLogs: StateFlow<List<RuntimeConsoleMessage>> = _consoleLogs.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureStartersSeeded()
            val prefs = preferences.settingsFlow.first()
            if (prefs.autoDailyChangeEnabled) {
                DailyWallpaperScheduler.scheduleDaily(app)
            }
            if (prefs.autoSyncEnabled) {
                performRemoteSync(silent = true)
            }
            refreshAdCooldownState()
            delay(650L)
            _isInitializing.value = false
            launch {
                generateMissingThumbnails()
            }
        }
        viewModelScope.launch {
            while (isActive) {
                delay(15_000L)
                refreshAdCooldownState()
            }
        }
    }

    private suspend fun generateMissingThumbnails() {
        val list = repository.projectsFlow.first()
        WallpaperThumbnailGenerator.generateMissingThumbnails(app, list) { id, path ->
            repository.updateThumbnailPath(id, path)
        }
    }

    private suspend fun refreshAdCooldownState() {
        val prefs = preferences.settingsFlow.first()
        val now = System.currentTimeMillis()
        _isPremiumUnlocked.value = prefs.premiumUnlockUntilMs > now

        val lastAt = prefs.lastAdRewardAtMs
        val elapsed = now - lastAt
        val ready = lastAt == 0L || elapsed >= AppPreferences.AD_REWARD_COOLDOWN_MS
        if (ready && !_shouldShowAd.value) {
            adRewardRecordedForCycle = false
            _shouldShowAd.value = true
        } else if (!ready && !adRewardRecordedForCycle) {
            _shouldShowAd.value = false
        }
    }

    fun unlockPremiumWithReward() {
        adRewardRecordedForCycle = true
        viewModelScope.launch {
            preferences.recordPremiumUnlock()
            _isPremiumUnlocked.value = true
            _shouldShowAd.value = false
            _statusMessage.value = "Premium wallpapers unlocked for 15 minutes!"
        }
    }

    fun showStatusMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun onAdImpressionTriggered() {
        if (adRewardRecordedForCycle) return
        adRewardRecordedForCycle = true
        viewModelScope.launch {
            preferences.recordAdRewardTimestamp(System.currentTimeMillis())
            delay(10_000L)
            _shouldShowAd.value = false
            _statusMessage.value = "5 min ad-free reward active"
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            performRemoteSync(silent = false)
        }
    }

    private suspend fun performRemoteSync(silent: Boolean) {
        RemoteFeedSync.fetchAndDecrypt(BuildConfig.VERSION_CODE)
            .onSuccess { result ->
                _availableUpdate.value = result.updateInfo
                if (result.admobBannerUnitId != null) {
                    _admobBannerUnitId.value = result.admobBannerUnitId
                }
                if (result.admobRewardedUnitId != null) {
                    _admobRewardedUnitId.value = result.admobRewardedUnitId
                }
                val added = repository.syncDailyWallpapers(result.dailyWallpapers)
                val notifOn = preferences.settingsFlow.first().notificationsEnabled
                if (notifOn) {
                    result.updateInfo?.let { info ->
                        NotificationHelper.notifyNewUpdate(app, info.latestVersionName, info.changelog)
                    }
                    if (added > 0) {
                        NotificationHelper.notifyNewWallpapers(app, added)
                    }
                }
                if (!silent) {
                    _statusMessage.value = when {
                        result.updateInfo != null -> "Update v${result.updateInfo.latestVersionName} available!"
                        added > 0 -> "Synced $added new daily wallpaper(s)"
                        else -> "All daily wallpapers are up to date"
                    }
                }
            }
            .onFailure {
                if (!silent) {
                    _statusMessage.value = "Offline mode — using local wallpapers"
                }
            }
    }

    fun startInAppUpdate() {
        val info = _availableUpdate.value ?: return
        if (_updateProgress.value != null) return
        viewModelScope.launch {
            _updateProgress.value = 0.02f
            InAppUpdater.downloadAndInstall(app, info.downloadUrl) { progress ->
                _updateProgress.value = progress
            }.onSuccess { launched ->
                _updateProgress.value = null
                if (!launched) {
                    _statusMessage.value = "Allow 'Install unknown apps' for CodeWall Studio, then tap Update again"
                }
            }.onFailure { err ->
                _updateProgress.value = null
                _statusMessage.value = "Update download failed: ${err.message}"
            }
        }
    }

    fun dismissUpdate() {
        _availableUpdate.value = null
    }

    fun notifyPendingUpdateIfAny() {
        viewModelScope.launch {
            val info = _availableUpdate.value ?: return@launch
            if (preferences.settingsFlow.first().notificationsEnabled) {
                NotificationHelper.notifyNewUpdate(app, info.latestVersionName, info.changelog)
            }
        }
    }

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

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setNotificationsEnabled(enabled) }
    }

    fun setAutoSyncEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setAutoSyncEnabled(enabled) }
    }

    fun setAutoDailyChangeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setAutoDailyChangeEnabled(enabled)
            if (enabled) {
                DailyWallpaperScheduler.scheduleDaily(app)
                _statusMessage.value = "Auto Daily Wallpaper Changer enabled (every 24h)"
            } else {
                DailyWallpaperScheduler.cancelDaily(app)
                _statusMessage.value = "Auto Daily Wallpaper Changer disabled"
            }
        }
    }

    fun setDailyChangeCategory(category: String) {
        viewModelScope.launch { preferences.setDailyChangeCategory(category) }
    }

    fun rotateDailyWallpaperNow() {
        viewModelScope.launch {
            val all = repository.projectsFlow.first()
            if (all.isEmpty()) return@launch
            val prefs = settings.value
            val currentActive = ActiveWallpaperStore.observeActiveWallpaper(app).first()
            val unlocked = prefs.premiumUnlockUntilMs > System.currentTimeMillis()
            val filtered = when (prefs.dailyChangeCategory) {
                "All" -> all
                "8K Only" -> all.filter { it.title.contains("8K", ignoreCase = true) }
                "Daily" -> all.filter { it.isRemoteDaily || it.category.equals("Daily", ignoreCase = true) }
                else -> all.filter { it.category.equals(prefs.dailyChangeCategory, ignoreCase = true) }
            }
            val pool = (filtered.ifEmpty { all })
                .filter { !it.isPremium || unlocked }
                .ifEmpty { all }
            val chosen = pool.filter { it.id != currentActive.projectId }.ifEmpty { pool }.random()
            ActiveWallpaperStore.setActiveWallpaper(
                app,
                chosen.copy(allowNetwork = prefs.allowExternalNetwork).toRenderConfig()
            )
            preferences.recordDailyChangeTimestamp(System.currentTimeMillis())
            _statusMessage.value = "Switched Live Wallpaper to: ${chosen.title}"
        }
    }

    fun saveCapturedThumbnail(projectId: Long, bitmap: Bitmap) {
        viewModelScope.launch {
            repository.saveThumbnailBitmap(projectId, bitmap)
        }
    }

    fun clearThumbnailCache() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                File(app.cacheDir, "updates").deleteRecursively()
                File(app.cacheDir, "exports").deleteRecursively()
            }
            _statusMessage.value = "Cache cleared"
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

    fun applyWithDirectEngine(bitmap: Bitmap?, keepAutoRefresh: Boolean) {
        viewModelScope.launch {
            val current = _editorProject.value
            val config = current.toRenderConfig()
            val resolvedBitmap = bitmap
                ?: com.codewall.studio.wallpaper.HtmlWallpaperRenderer.renderToBitmap(app, config)
            val savedId = repository.saveProject(current, resolvedBitmap)
            val updated = current.copy(id = savedId)
            _editorProject.value = updated
            ActiveWallpaperStore.setActiveWallpaper(app, updated.toRenderConfig())

            val applyResult = if (resolvedBitmap != null) {
                WallpaperApplier.applyStaticBitmap(app, resolvedBitmap, StaticWallpaperTarget.BOTH)
            } else {
                Result.failure(IllegalStateException("Could not render wallpaper frame"))
            }

            if (keepAutoRefresh) {
                DirectWallpaperEngineService.start(app)
            } else {
                DirectWallpaperEngineService.stop(app)
            }

            _statusMessage.value = if (applyResult.isSuccess) {
                if (keepAutoRefresh) {
                    "Wallpaper applied! Direct HTML Engine active."
                } else {
                    "Wallpaper applied to Home & Lock Screen!"
                }
            } else {
                "Apply failed: ${applyResult.exceptionOrNull()?.message ?: "Unknown error"}"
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
