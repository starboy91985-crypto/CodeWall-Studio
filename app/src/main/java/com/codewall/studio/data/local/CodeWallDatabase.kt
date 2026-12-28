package com.codewall.studio.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WallpaperProjectEntity::class],
    version = 3,
    exportSchema = false
)
abstract class CodeWallDatabase : RoomDatabase() {
    abstract fun wallpaperProjectDao(): WallpaperProjectDao

    companion object {
        @Volatile
        private var INSTANCE: CodeWallDatabase? = null

        fun getInstance(context: Context): CodeWallDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CodeWallDatabase::class.java,
                    "codewall_studio.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
