package com.codewall.studio.runtime

data class WallpaperRenderConfig(
    val projectId: Long = 0L,
    val title: String = "Untitled",
    val codeType: CodeType = CodeType.SINGLE_HTML,
    val htmlCode: String = "",
    val cssCode: String = "",
    val jsCode: String = "",
    val pythonCode: String = "",
    val glslCode: String = "",
    val targetFps: Int = 120,
    val touchEnabled: Boolean = true,
    val allowNetwork: Boolean = false
)

data class RuntimeConsoleMessage(
    val level: Level,
    val message: String,
    val line: Int = -1,
    val timestampMs: Long = System.currentTimeMillis()
) {
    enum class Level { INFO, WARN, ERROR }
}
