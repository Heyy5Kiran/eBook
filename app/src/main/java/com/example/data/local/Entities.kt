package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jobs")
data class JobEntity(
    @PrimaryKey val id: String,
    val title: String,
    val titleBn: String,
    val organization: String,
    val categoryId: String,
    val publishedDate: String,
    val deadline: String,
    val vacancies: String?,
    val salary: String?,
    val description: String,
    val qualifications: String,
    val applyInstructions: String,
    val officialUrl: String,
    val sourceReference: String,
    val circularCode: String,
    val isFeatured: Boolean,
    val daysRemaining: Int
)

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val titleBn: String,
    val author: String,
    val categoryId: String,
    val fileSizeLabel: String,
    val fileSizeBytes: Long,
    val pageCount: Int,
    val uploadDate: String,
    val description: String,
    val downloadAvailable: Boolean,
    val isPopular: Boolean,
    val coverStyle: String,
    val localFileName: String?,
    val sha256Checksum: String?
)

@Entity(tableName = "job_bookmarks")
data class BookmarkEntity(
    @PrimaryKey val jobId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "page_bookmarks", primaryKeys = ["bookId", "pageIndex"])
data class PageBookmarkEntity(
    val bookId: String,
    val pageIndex: Int,
    val note: String = "",
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_history")
data class ReadingHistoryEntity(
    @PrimaryKey val bookId: String,
    val lastPage: Int,
    val totalPages: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val bookId: String,
    val title: String,
    val author: String,
    val categoryId: String,
    val localPath: String,
    val sizeBytes: Long,
    val sha256: String,
    val verifiedIntegrity: Boolean,
    val progress: Float,
    val status: String,
    val downloadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val category: String,
    val timestampLabel: String,
    val isRead: Boolean = false
)
