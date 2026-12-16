package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AgentEntity::class,
        ProjectEntity::class,
        IssueEntity::class,
        ActivityLogEntity::class,
        PaperclipConfigEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FirstovDatabase : RoomDatabase() {
    abstract fun firstovDao(): FirstovDao

    companion object {
        @Volatile
        private var instance: FirstovDatabase? = null

        fun getInstance(context: Context): FirstovDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FirstovDatabase::class.java,
                    "firstov_hq.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
