package com.example.data.repository

import com.example.data.local.BookDao
import com.example.data.local.BookmarkDao
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadDao
import com.example.data.local.DownloadEntity
import com.example.data.local.JobDao
import com.example.data.local.NotificationDao
import com.example.data.local.PageBookmarkEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.ReaderDao
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.SavedUserProfile
import com.example.data.local.SecureTokenStore
import com.example.data.model.AppLanguage
import com.example.data.model.BookCategory
import com.example.data.model.DownloadRecord
import com.example.data.model.DownloadStatus
import com.example.data.model.JobCategory
import com.example.data.model.JobCircular
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationPrefs
import com.example.data.model.PdfBook
import com.example.data.model.UserSession
import com.example.data.pdf.SamplePdfGenerator
import com.example.data.remote.ApiClientFactory
import com.example.data.remote.ForgotPasswordRequest
import com.example.data.remote.LoginRequest
import com.example.data.remote.RegisterRequest
import com.example.data.seed.SeedData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

sealed class AuthResult {
    data class Success(val session: UserSession, val message: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class ChakrirBazarRepository(
    private val jobDao: JobDao,
    private val bookDao: BookDao,
    private val bookmarkDao: BookmarkDao,
    private val readerDao: ReaderDao,
    private val downloadDao: DownloadDao,
    private val notificationDao: NotificationDao,
    private val prefsManager: PreferencesManager,
    private val tokenStore: SecureTokenStore,
    private val pdfGenerator: SamplePdfGenerator
) {

    val languageFlow: Flow<AppLanguage> = prefsManager.languageFlow
    val apiBaseUrlFlow: Flow<String> = prefsManager.apiBaseUrlFlow
    val darkModeFlow: Flow<Boolean?> = prefsManager.darkModeFlow
    val notificationPrefsFlow: Flow<NotificationPrefs> = prefsManager.notificationPrefsFlow

    val userSessionFlow: Flow<UserSession?> = prefsManager.userSnapshotFlow.map { snapshot ->
        snapshot?.let {
            UserSession(
                userId = it.userId,
                fullName = it.fullName,
                email = it.email,
                role = it.role,
                isAuthenticated = true,
                isOfflineDemo = it.isOfflineDemo
            )
        }
    }

    val jobsFlow: Flow<List<JobCircular>> = combine(
        jobDao.observeAll(),
        bookmarkDao.observeBookmarkedJobIds()
    ) { entities, bookmarkedIds ->
        val bookmarkedSet = bookmarkedIds.toSet()
        entities.map { entity ->
            JobCircular(
                id = entity.id,
                title = entity.title,
                titleBn = entity.titleBn,
                organization = entity.organization,
                category = JobCategory.fromId(entity.categoryId),
                publishedDate = entity.publishedDate,
                deadline = entity.deadline,
                vacancies = entity.vacancies,
                salary = entity.salary,
                description = entity.description,
                qualifications = entity.qualifications,
                applyInstructions = entity.applyInstructions,
                officialUrl = entity.officialUrl,
                sourceReference = entity.sourceReference,
                circularCode = entity.circularCode,
                isFeatured = entity.isFeatured,
                isBookmarked = bookmarkedSet.contains(entity.id),
                daysRemaining = entity.daysRemaining
            )
        }
    }

    val booksFlow: Flow<List<PdfBook>> = combine(
        bookDao.observeAll(),
        downloadDao.observeDownloads(),
        readerDao.observeReadingHistory()
    ) { books, downloads, history ->
        val downloadedIds = downloads
            .filter { it.status == DownloadStatus.COMPLETED.name }
            .map { it.bookId }
            .toSet()
        val lastPages = history.associate { it.bookId to it.lastPage }
        books.map { b ->
            PdfBook(
                id = b.id,
                title = b.title,
                titleBn = b.titleBn,
                author = b.author,
                category = BookCategory.fromId(b.categoryId),
                fileSizeLabel = b.fileSizeLabel,
                fileSizeBytes = b.fileSizeBytes,
                pageCount = b.pageCount,
                uploadDate = b.uploadDate,
                description = b.description,
                downloadAvailable = b.downloadAvailable,
                isPopular = b.isPopular,
                coverStyle = b.coverStyle,
                localFileName = b.localFileName,
                sha256Checksum = b.sha256Checksum,
                isDownloaded = downloadedIds.contains(b.id),
                lastReadPage = lastPages[b.id] ?: 0
            )
        }
    }

    val downloadsFlow: Flow<List<DownloadRecord>> = downloadDao.observeDownloads().map { list ->
        list.map {
            DownloadRecord(
                bookId = it.bookId,
                title = it.title,
                author = it.author,
                categoryId = it.categoryId,
                localPath = it.localPath,
                sizeBytes = it.sizeBytes,
                sha256 = it.sha256,
                verifiedIntegrity = it.verifiedIntegrity,
                progress = it.progress,
                status = runCatching { DownloadStatus.valueOf(it.status) }.getOrDefault(DownloadStatus.COMPLETED),
                downloadedAt = it.downloadedAt
            )
        }
    }

    val notificationsFlow: Flow<List<NotificationItem>> = notificationDao.observeAll().map { list ->
        list.map {
            NotificationItem(
                id = it.id,
                title = it.title,
                body = it.body,
                category = it.category,
                timestampLabel = it.timestampLabel,
                isRead = it.isRead
            )
        }
    }

    val readingHistoryFlow: Flow<List<ReadingHistoryEntity>> = readerDao.observeReadingHistory()

    fun observePageBookmarks(bookId: String): Flow<Set<Int>> =
        readerDao.observePageBookmarks(bookId).map { items -> items.map { it.pageIndex }.toSet() }

    suspend fun initializeLocalCatalog() = withContext(Dispatchers.IO) {
        if (jobDao.count() == 0) {
            jobDao.insertAll(SeedData.initialJobs)
        }
        if (bookDao.count() == 0) {
            bookDao.insertAll(SeedData.initialBooks)
        }
        if (notificationDao.count() == 0) {
            notificationDao.insertAll(SeedData.initialNotifications)
        }
    }

    suspend fun ensureBookPdfFile(book: PdfBook): File = withContext(Dispatchers.IO) {
        val fileName = book.localFileName ?: "${book.id}.pdf"
        val result = pdfGenerator.ensureSamplePdf(
            fileName = fileName,
            title = book.title,
            subtitle = book.description,
            author = book.author,
            categoryLabel = book.category.titleEn,
            chapters = SeedData.chaptersForBook(book.id)
        )
        bookDao.updateFileMetadata(
            bookId = book.id,
            fileName = result.file.name,
            sizeBytes = result.sizeBytes,
            pages = result.pageCount,
            sha256 = result.sha256
        )
        result.file
    }

    suspend fun downloadBookForOffline(book: PdfBook, onProgress: (Float) -> Unit): Result<DownloadRecord> =
        withContext(Dispatchers.IO) {
            runCatching {
                val steps = listOf(0.15f, 0.35f, 0.6f, 0.85f, 1.0f)
                val initial = DownloadEntity(
                    bookId = book.id,
                    title = book.title,
                    author = book.author,
                    categoryId = book.category.id,
                    localPath = "",
                    sizeBytes = book.fileSizeBytes,
                    sha256 = "",
                    verifiedIntegrity = false,
                    progress = 0.05f,
                    status = DownloadStatus.DOWNLOADING.name
                )
                downloadDao.upsert(initial)

                val file = ensureBookPdfFile(book)
                val sha = pdfGenerator.computeSha256(file)
                for (p in steps) {
                    delay(120)
                    onProgress(p)
                    downloadDao.upsert(
                        initial.copy(
                            localPath = file.absolutePath,
                            sizeBytes = file.length(),
                            sha256 = sha,
                            progress = p,
                            status = if (p >= 1f) DownloadStatus.COMPLETED.name else DownloadStatus.DOWNLOADING.name,
                            verifiedIntegrity = if (p >= 1f) pdfGenerator.verifyIntegrity(file, sha) else false
                        )
                    )
                }

                DownloadRecord(
                    bookId = book.id,
                    title = book.title,
                    author = book.author,
                    categoryId = book.category.id,
                    localPath = file.absolutePath,
                    sizeBytes = file.length(),
                    sha256 = sha,
                    verifiedIntegrity = pdfGenerator.verifyIntegrity(file, sha),
                    progress = 1f,
                    status = DownloadStatus.COMPLETED,
                    downloadedAt = System.currentTimeMillis()
                )
            }
        }

    suspend fun verifyDownloadedFile(record: DownloadRecord): Boolean = withContext(Dispatchers.IO) {
        val file = File(record.localPath)
        val ok = pdfGenerator.verifyIntegrity(file, record.sha256)
        downloadDao.upsert(
            DownloadEntity(
                bookId = record.bookId,
                title = record.title,
                author = record.author,
                categoryId = record.categoryId,
                localPath = record.localPath,
                sizeBytes = if (file.exists()) file.length() else record.sizeBytes,
                sha256 = record.sha256,
                verifiedIntegrity = ok,
                progress = record.progress,
                status = record.status.name,
                downloadedAt = record.downloadedAt
            )
        )
        ok
    }

    suspend fun deleteDownload(record: DownloadRecord) = withContext(Dispatchers.IO) {
        runCatching {
            val f = File(record.localPath)
            if (f.exists()) f.delete()
        }
        downloadDao.delete(record.bookId)
    }

    suspend fun toggleJobBookmark(jobId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) bookmarkDao.removeBookmark(jobId)
        else bookmarkDao.addBookmark(BookmarkEntity(jobId = jobId))

        // Sync to backend silently if authenticated against a real API
        val baseUrl = prefsManager.apiBaseUrlFlow.first()
        val api = ApiClientFactory.create(baseUrl, tokenStore) ?: return
        runCatching {
            if (currentlyBookmarked) api.removeBookmark(jobId) else api.bookmarkJob(jobId)
        }
    }

    suspend fun togglePageBookmark(bookId: String, pageIndex: Int, isBookmarked: Boolean) {
        if (isBookmarked) readerDao.removePageBookmark(bookId, pageIndex)
        else readerDao.addPageBookmark(PageBookmarkEntity(bookId = bookId, pageIndex = pageIndex))
    }

    suspend fun saveReadingProgress(bookId: String, pageIndex: Int, totalPages: Int) {
        readerDao.upsertHistory(
            ReadingHistoryEntity(
                bookId = bookId,
                lastPage = pageIndex,
                totalPages = totalPages,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun markNotificationRead(id: String) = notificationDao.markRead(id)
    suspend fun markAllNotificationsRead() = notificationDao.markAllRead()

    suspend fun setLanguage(language: AppLanguage) = prefsManager.setLanguage(language)
    suspend fun setDarkMode(enabled: Boolean) = prefsManager.setDarkMode(enabled)
    suspend fun setNotificationPrefs(prefs: NotificationPrefs) = prefsManager.setNotificationPrefs(prefs)
    suspend fun setApiBaseUrl(url: String) = prefsManager.setApiBaseUrl(url)

    suspend fun login(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim()
        if (!cleanEmail.contains("@") || password.length < 6) {
            return@withContext AuthResult.Error("Please enter a valid email and a password of at least 6 characters.")
        }

        val baseUrl = prefsManager.apiBaseUrlFlow.first()
        val api = ApiClientFactory.create(baseUrl, tokenStore)
        if (api != null) {
            return@withContext runCatching {
                val response = api.login(LoginRequest(cleanEmail, password))
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    tokenStore.saveTokens(body.accessToken, body.refreshToken)
                    val profile = SavedUserProfile(
                        userId = body.user.id,
                        fullName = body.user.fullName,
                        email = body.user.email,
                        role = body.user.role,
                        isOfflineDemo = false
                    )
                    prefsManager.saveUserProfile(profile)
                    AuthResult.Success(
                        UserSession(profile.userId, profile.fullName, profile.email, profile.role, true, false),
                        "Signed in to Chakrir Bazar Cloud API."
                    )
                } else {
                    AuthResult.Error("Invalid email or password (HTTP ${response.code()}).")
                }
            }.getOrElse {
                AuthResult.Error("Could not reach backend server. Check your Render API URL in Settings.")
            }
        }

        // Local preview session when no live Render backend URL is configured
        val nameFromEmail = cleanEmail.substringBefore("@").replace(".", " ")
            .split(" ").filter { it.isNotBlank() }
            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
        val profile = SavedUserProfile(
            userId = UUID.randomUUID().toString(),
            fullName = nameFromEmail.ifBlank { "Job Seeker" },
            email = cleanEmail,
            role = "user",
            isOfflineDemo = true
        )
        prefsManager.saveUserProfile(profile)
        AuthResult.Success(
            UserSession(profile.userId, profile.fullName, profile.email, profile.role, true, true),
            "Signed in with local offline profile. Connect a Render backend URL in Profile for cloud sync."
        )
    }

    suspend fun register(fullName: String, email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim()
        if (cleanName.length < 2) {
            return@withContext AuthResult.Error("Please enter your full name.")
        }
        if (!cleanEmail.contains("@") || password.length < 8) {
            return@withContext AuthResult.Error("Use a valid email and at least 8 characters for password.")
        }

        val baseUrl = prefsManager.apiBaseUrlFlow.first()
        val api = ApiClientFactory.create(baseUrl, tokenStore)
        if (api != null) {
            return@withContext runCatching {
                val response = api.register(RegisterRequest(cleanName, cleanEmail, password))
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    tokenStore.saveTokens(body.accessToken, body.refreshToken)
                    val profile = SavedUserProfile(
                        userId = body.user.id,
                        fullName = body.user.fullName,
                        email = body.user.email,
                        role = body.user.role,
                        isOfflineDemo = false
                    )
                    prefsManager.saveUserProfile(profile)
                    AuthResult.Success(
                        UserSession(profile.userId, profile.fullName, profile.email, profile.role, true, false),
                        "Account created successfully."
                    )
                } else {
                    AuthResult.Error("Registration failed (HTTP ${response.code()}).")
                }
            }.getOrElse {
                AuthResult.Error("Could not reach backend server. Check your Render API URL.")
            }
        }

        val profile = SavedUserProfile(
            userId = UUID.randomUUID().toString(),
            fullName = cleanName,
            email = cleanEmail,
            role = "user",
            isOfflineDemo = true
        )
        prefsManager.saveUserProfile(profile)
        AuthResult.Success(
            UserSession(profile.userId, profile.fullName, profile.email, profile.role, true, true),
            "Local profile created. Configure Render API URL in Profile to register on cloud database."
        )
    }

    suspend fun requestPasswordReset(email: String): Result<String> = withContext(Dispatchers.IO) {
        if (!email.contains("@")) return@withContext Result.failure(IllegalArgumentException("Enter a valid email address."))
        val baseUrl = prefsManager.apiBaseUrlFlow.first()
        val api = ApiClientFactory.create(baseUrl, tokenStore)
        if (api != null) {
            runCatching {
                val res = api.forgotPassword(ForgotPasswordRequest(email.trim()))
                if (res.isSuccessful) res.body()?.message ?: "Reset instructions sent."
                else throw IllegalStateException("Server returned HTTP ${res.code()}.")
            }
        } else {
            Result.success("Connect a live Render backend URL in Settings to send password reset emails.")
        }
    }

    suspend fun checkBackendHealth(rawUrl: String): Result<String> = withContext(Dispatchers.IO) {
        if (!ApiClientFactory.isValidApiBaseUrl(rawUrl)) {
            return@withContext Result.failure(IllegalArgumentException("Use an HTTPS URL (or localhost/10.0.2.2 for local testing)."))
        }
        val api = ApiClientFactory.create(rawUrl, tokenStore)
            ?: return@withContext Result.failure(IllegalArgumentException("Invalid server URL."))
        runCatching {
            val response = api.healthCheck()
            if (response.isSuccessful && response.body() != null) {
                prefsManager.setApiBaseUrl(rawUrl)
                "Connected: ${response.body()!!.status} (${response.body()!!.service})"
            } else {
                throw IllegalStateException("Health check returned HTTP ${response.code()}")
            }
        }
    }

    suspend fun logout() {
        val baseUrl = prefsManager.apiBaseUrlFlow.first()
        val api = ApiClientFactory.create(baseUrl, tokenStore)
        if (api != null) {
            runCatching { api.logout() }
        }
        tokenStore.clear()
        prefsManager.clearUserProfile()
    }
}
