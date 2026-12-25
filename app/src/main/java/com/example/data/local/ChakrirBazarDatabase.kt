package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        JobEntity::class,
        BookEntity::class,
        BookmarkEntity::class,
        PageBookmarkEntity::class,
        ReadingHistoryEntity::class,
        DownloadEntity::class,
        NotificationEntity::class,
    ],
    version = 1,
    exportSchema = false
)
abstract class ChakrirBazarDatabase : RoomDatabase() {
    abstract fun jobDao(): JobDao
    abstract fun bookDao(): BookDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun readerDao(): ReaderDao
    abstract fun downloadDao(): DownloadDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: ChakrirBazarDatabase? = null

        fun getInstance(context: Context): ChakrirBazarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChakrirBazarDatabase::class.java,
                    "chakrir_bazar_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
