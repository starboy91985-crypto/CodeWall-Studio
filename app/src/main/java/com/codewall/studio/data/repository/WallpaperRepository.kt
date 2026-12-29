package com.codewall.studio.data.repository

import android.content.Context
import android.graphics.Bitmap
import com.codewall.studio.data.local.CodeWallDatabase
import com.codewall.studio.data.local.StarterTemplates
import com.codewall.studio.data.local.WallpaperProjectEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class WallpaperRepository(private val context: Context) {

    private val dao = CodeWallDatabase.getInstance(context).wallpaperProjectDao()

    val projectsFlow: Flow<List<WallpaperProjectEntity>> = dao.observeAll()

    suspend fun ensureStartersSeeded() = withContext(Dispatchers.IO) {
        val existingTitles = dao.getAllTitles().toSet()
        val missing = StarterTemplates.getAll(context).filter { it.title !in existingTitles }
        if (missing.isNotEmpty()) {
            dao.insertAll(missing)
        }
    }

    suspend fun syncDailyWallpapers(remoteList: List<WallpaperProjectEntity>): Int =
        withContext(Dispatchers.IO) {
            val remoteTitles = remoteList.map { it.title }.toSet()
            val existingRemote = dao.getRemoteDaily()
            existingRemote.filter { it.title !in remoteTitles }.forEach { removed ->
                dao.deleteById(removed.id)
            }

            if (remoteList.isEmpty()) return@withContext 0
            val existingByTitle = existingRemote.associateBy { it.title }
            val allTitles = dao.getAllTitles().toSet()

            var added = 0
            for (item in remoteList) {
                val prev = existingByTitle[item.title]
                if (prev != null) {
                    dao.update(
                        item.copy(
                            id = prev.id,
                            thumbnailPath = prev.thumbnailPath
                        )
                    )
                } else if (item.title !in allTitles) {
                    dao.insert(item)
                    added++
                }
            }
            added
        }

    suspend fun getById(id: Long): WallpaperProjectEntity? = withContext(Dispatchers.IO) {
        dao.getById(id)
    }

    suspend fun saveProject(
        project: WallpaperProjectEntity,
        thumbnailBitmap: Bitmap? = null
    ): Long = withContext(Dispatchers.IO) {
        if (project.isLocked && project.id != 0L) {
            if (thumbnailBitmap != null) {
                val thumbPath = saveThumbnailFile(project.id, thumbnailBitmap)
                if (thumbPath != null) {
                    val existing = dao.getById(project.id)
                    if (existing != null) {
                        dao.update(existing.copy(thumbnailPath = thumbPath))
                    }
                }
            }
            return@withContext project.id
        }

        val updated = project.copy(updatedAt = System.currentTimeMillis())
        val savedId = if (updated.id == 0L) {
            dao.insert(updated)
        } else {
            dao.update(updated)
            updated.id
        }
        if (thumbnailBitmap != null) {
            val thumbPath = saveThumbnailFile(savedId, thumbnailBitmap)
            if (thumbPath != null) {
                dao.update(updated.copy(id = savedId, thumbnailPath = thumbPath))
            }
        }
        savedId
    }

    suspend fun updateThumbnailPath(projectId: Long, path: String) = withContext(Dispatchers.IO) {
        dao.updateThumbnailPath(projectId, path)
    }

    suspend fun saveThumbnailBitmap(projectId: Long, bitmap: Bitmap) = withContext(Dispatchers.IO) {
        val path = saveThumbnailFile(projectId, bitmap)
        if (path != null) {
            dao.updateThumbnailPath(projectId, path)
        }
    }

    suspend fun deleteProject(project: WallpaperProjectEntity) = withContext(Dispatchers.IO) {
        if (project.isLocked) return@withContext
        project.thumbnailPath?.let { path ->
            runCatching { File(path).delete() }
        }
        dao.delete(project)
    }

    private fun saveThumbnailFile(projectId: Long, bitmap: Bitmap): String? {
        return runCatching {
            val dir = File(context.filesDir, "thumbnails").apply { mkdirs() }
            val file = File(dir, "thumb_$projectId.png")
            val scaled = Bitmap.createScaledBitmap(bitmap, 360, 640, true)
            FileOutputStream(file).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 90, out)
            }
            if (scaled !== bitmap) scaled.recycle()
            file.absolutePath
        }.getOrNull()
    }
}
