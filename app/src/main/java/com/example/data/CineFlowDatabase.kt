package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        VideoEntity::class,
        PlaylistEntity::class,
        PlaylistVideoCrossRef::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class CineFlowDatabase : RoomDatabase() {
    abstract fun cineFlowDao(): CineFlowDao

    companion object {
        @Volatile
        private var INSTANCE: CineFlowDatabase? = null

        fun getInstance(context: Context): CineFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CineFlowDatabase::class.java,
                    "cineflow_library.db",
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
