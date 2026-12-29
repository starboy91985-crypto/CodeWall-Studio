package com.codewall.studio.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WallpaperProjectDao {

    @Query("SELECT * FROM wallpaper_projects ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<WallpaperProjectEntity>>

    @Query("SELECT * FROM wallpaper_projects WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): WallpaperProjectEntity?

    @Query("SELECT COUNT(*) FROM wallpaper_projects")
    suspend fun count(): Int

    @Query("SELECT title FROM wallpaper_projects")
    suspend fun getAllTitles(): List<String>

    @Query("SELECT * FROM wallpaper_projects WHERE isRemoteDaily = 1")
    suspend fun getRemoteDaily(): List<WallpaperProjectEntity>

    @Query("DELETE FROM wallpaper_projects WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(project: WallpaperProjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(projects: List<WallpaperProjectEntity>)

    @Update
    suspend fun update(project: WallpaperProjectEntity)

    @Query("UPDATE wallpaper_projects SET thumbnailPath = :thumbnailPath WHERE id = :id")
    suspend fun updateThumbnailPath(id: Long, thumbnailPath: String)

    @Delete
    suspend fun delete(project: WallpaperProjectEntity)
}
