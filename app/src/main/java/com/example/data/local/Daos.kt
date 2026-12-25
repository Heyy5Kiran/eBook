package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface JobDao {
    @Query("SELECT * FROM jobs ORDER BY isFeatured DESC, daysRemaining ASC")
    fun observeAll(): Flow<List<JobEntity>>

    @Query("SELECT COUNT(*) FROM jobs")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<JobEntity>)
}

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY isPopular DESC, uploadDate DESC")
    fun observeAll(): Flow<List<BookEntity>>

    @Query("SELECT COUNT(*) FROM books")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<BookEntity>)

    @Query("UPDATE books SET localFileName = :fileName, fileSizeBytes = :sizeBytes, pageCount = :pages, sha256Checksum = :sha256 WHERE id = :bookId")
    suspend fun updateFileMetadata(bookId: String, fileName: String, sizeBytes: Long, pages: Int, sha256: String)
}

@Dao
interface BookmarkDao {
    @Query("SELECT jobId FROM job_bookmarks")
    fun observeBookmarkedJobIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(entity: BookmarkEntity)

    @Query("DELETE FROM job_bookmarks WHERE jobId = :jobId")
    suspend fun removeBookmark(jobId: String)
}

@Dao
interface ReaderDao {
    @Query("SELECT * FROM page_bookmarks WHERE bookId = :bookId ORDER BY pageIndex ASC")
    fun observePageBookmarks(bookId: String): Flow<List<PageBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addPageBookmark(entity: PageBookmarkEntity)

    @Query("DELETE FROM page_bookmarks WHERE bookId = :bookId AND pageIndex = :pageIndex")
    suspend fun removePageBookmark(bookId: String, pageIndex: Int)

    @Query("SELECT * FROM reading_history ORDER BY updatedAt DESC")
    fun observeReadingHistory(): Flow<List<ReadingHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(entity: ReadingHistoryEntity)

    @Query("SELECT lastPage FROM reading_history WHERE bookId = :bookId")
    suspend fun getLastPage(bookId: String): Int?
}

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloads ORDER BY downloadedAt DESC")
    fun observeDownloads(): Flow<List<DownloadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DownloadEntity)

    @Query("DELETE FROM downloads WHERE bookId = :bookId")
    suspend fun delete(bookId: String)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: String)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()
}
