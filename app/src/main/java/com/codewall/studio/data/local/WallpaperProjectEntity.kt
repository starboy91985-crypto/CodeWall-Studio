package com.codewall.studio.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.codewall.studio.runtime.CodeType
import com.codewall.studio.runtime.WallpaperRenderConfig

@Entity(tableName = "wallpaper_projects")
data class WallpaperProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val codeType: String,
    val htmlCode: String = "",
    val cssCode: String = "",
    val jsCode: String = "",
    val pythonCode: String = "",
    val glslCode: String = "",
    val thumbnailPath: String? = null,
    val targetFps: Int = 120,
    val touchEnabled: Boolean = true,
    val allowNetwork: Boolean = false,
    val isStarter: Boolean = false,
    val isLocked: Boolean = false,
    val isPremium: Boolean = false,
    val isRemoteDaily: Boolean = false,
    val category: String = "My Code",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toRenderConfig(): WallpaperRenderConfig = WallpaperRenderConfig(
        projectId = id,
        title = title,
        codeType = CodeType.fromName(codeType),
        htmlCode = htmlCode,
        cssCode = cssCode,
        jsCode = jsCode,
        pythonCode = pythonCode,
        glslCode = glslCode,
        targetFps = targetFps,
        touchEnabled = touchEnabled,
        allowNetwork = allowNetwork
    )
}
