package com.codewall.studio.wallpaper

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.codewall.studio.runtime.CodeType
import com.codewall.studio.runtime.WallpaperRenderConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.activeWallpaperDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "active_wallpaper_prefs"
)

object ActiveWallpaperStore {

    private val KEY_PROJECT_ID = longPreferencesKey("active_project_id")
    private val KEY_TITLE = stringPreferencesKey("active_title")
    private val KEY_CODE_TYPE = stringPreferencesKey("active_code_type")
    private val KEY_HTML = stringPreferencesKey("active_html")
    private val KEY_CSS = stringPreferencesKey("active_css")
    private val KEY_JS = stringPreferencesKey("active_js")
    private val KEY_PYTHON = stringPreferencesKey("active_python")
    private val KEY_GLSL = stringPreferencesKey("active_glsl")
    private val KEY_FPS = intPreferencesKey("active_fps")
    private val KEY_TOUCH = booleanPreferencesKey("active_touch")
    private val KEY_NETWORK = booleanPreferencesKey("active_network")
    private val KEY_VERSION = longPreferencesKey("active_version")

    private val DEFAULT_FALLBACK_HTML = """
        <canvas id="c"></canvas>
        <script>
        const c = document.getElementById('c');
        const ctx = c.getContext('2d');
        function resize() { c.width = innerWidth; c.height = innerHeight; }
        resize(); addEventListener('resize', resize);
        let t = 0;
        function loop() {
            t += 0.015;
            const g = ctx.createLinearGradient(0, 0, c.width, c.height);
            g.addColorStop(0, '#0B0E14');
            g.addColorStop(0.5 + 0.2 * Math.sin(t), '#1B1145');
            g.addColorStop(1, '#071B26');
            ctx.fillStyle = g;
            ctx.fillRect(0, 0, c.width, c.height);
            for (let i = 0; i < 6; i++) {
                ctx.beginPath();
                const x = c.width * (0.5 + 0.35 * Math.sin(t * 0.7 + i * 1.1));
                const y = c.height * (0.5 + 0.35 * Math.cos(t * 0.5 + i * 1.4));
                const r = 90 + 40 * Math.sin(t + i);
                const rad = ctx.createRadialGradient(x, y, 0, x, y, r);
                rad.addColorStop(0, i % 2 === 0 ? 'rgba(124,77,255,0.28)' : 'rgba(0,229,255,0.22)');
                rad.addColorStop(1, 'rgba(0,0,0,0)');
                ctx.fillStyle = rad;
                ctx.arc(x, y, r, 0, Math.PI * 2);
                ctx.fill();
            }
            requestAnimationFrame(loop);
        }
        loop();
        </script>
    """.trimIndent()

    suspend fun setActiveWallpaper(context: Context, config: WallpaperRenderConfig) {
        context.activeWallpaperDataStore.edit { prefs ->
            prefs[KEY_PROJECT_ID] = config.projectId
            prefs[KEY_TITLE] = config.title
            prefs[KEY_CODE_TYPE] = config.codeType.name
            prefs[KEY_HTML] = config.htmlCode
            prefs[KEY_CSS] = config.cssCode
            prefs[KEY_JS] = config.jsCode
            prefs[KEY_PYTHON] = config.pythonCode
            prefs[KEY_GLSL] = config.glslCode
            prefs[KEY_FPS] = config.targetFps
            prefs[KEY_TOUCH] = config.touchEnabled
            prefs[KEY_NETWORK] = config.allowNetwork
            prefs[KEY_VERSION] = System.currentTimeMillis()
        }
    }

    fun observeActiveWallpaper(context: Context): Flow<WallpaperRenderConfig> {
        return context.activeWallpaperDataStore.data.map { prefs ->
            val hasSaved = prefs.contains(KEY_CODE_TYPE)
            if (!hasSaved) {
                WallpaperRenderConfig(
                    projectId = 0L,
                    title = "CodeWall Aurora",
                    codeType = CodeType.SINGLE_HTML,
                    htmlCode = DEFAULT_FALLBACK_HTML,
                    targetFps = 120,
                    touchEnabled = true,
                    allowNetwork = false
                )
            } else {
                WallpaperRenderConfig(
                    projectId = prefs[KEY_PROJECT_ID] ?: 0L,
                    title = prefs[KEY_TITLE] ?: "CodeWall Live",
                    codeType = CodeType.fromName(prefs[KEY_CODE_TYPE]),
                    htmlCode = prefs[KEY_HTML] ?: "",
                    cssCode = prefs[KEY_CSS] ?: "",
                    jsCode = prefs[KEY_JS] ?: "",
                    pythonCode = prefs[KEY_PYTHON] ?: "",
                    glslCode = prefs[KEY_GLSL] ?: "",
                    targetFps = prefs[KEY_FPS] ?: 120,
                    touchEnabled = prefs[KEY_TOUCH] ?: true,
                    allowNetwork = prefs[KEY_NETWORK] ?: false
                )
            }
        }
    }
}
