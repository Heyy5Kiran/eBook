package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ads.AdMobManager
import com.example.data.local.ReadingHistoryEntity
import com.example.data.model.AppLanguage
import com.example.data.model.BookCategory
import com.example.data.model.DownloadRecord
import com.example.data.model.JobCategory
import com.example.data.model.JobCircular
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationPrefs
import com.example.data.model.PdfBook
import com.example.data.model.UserSession
import com.example.data.repository.AuthResult
import com.example.data.repository.ChakrirBazarRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class MainTab {
    HOME, JOBS, LIBRARY, DOWNLOADS, PROFILE
}

enum class AuthMode {
    LOGIN, REGISTER, FORGOT_PASSWORD
}

data class ReaderSession(
    val book: PdfBook,
    val pdfFile: File,
    val isOfflineMode: Boolean,
    val initialPage: Int
)

data class PendingAdAction(
    val book: PdfBook,
    val isDownload: Boolean,
    val completedSlots: Int = 0,
    val requiredSlots: Int
)

data class MainUiState(
    val isInitializing: Boolean = true,
    val showAuthScreen: Boolean = false,
    val authMode: AuthMode = AuthMode.LOGIN,
    val authLoading: Boolean = false,
    val authError: String? = null,
    val authSuccessMessage: String? = null,
    val language: AppLanguage = AppLanguage.EN,
    val darkMode: Boolean? = null,
    val apiBaseUrl: String = "",
    val backendStatusMessage: String? = null,
    val backendChecking: Boolean = false,
    val userSession: UserSession? = null,
    val currentTab: MainTab = MainTab.HOME,
    val jobs: List<JobCircular> = emptyList(),
    val books: List<PdfBook> = emptyList(),
    val downloads: List<DownloadRecord> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val readingHistory: List<ReadingHistoryEntity> = emptyList(),
    val notificationPrefs: NotificationPrefs = NotificationPrefs(),
    val selectedJobCategory: JobCategory? = null,
    val jobSearchQuery: String = "",
    val selectedBookCategory: BookCategory? = null,
    val bookSearchQuery: String = "",
    val activeJobDetail: JobCircular? = null,
    val showNotificationsSheet: Boolean = false,
    val activeReader: ReaderSession? = null,
    val readerBookmarkedPages: Set<Int> = emptySet(),
    val activeAdGate: PendingAdAction? = null,
    val snackbarMessage: String? = null,
    val downloadingProgress: Map<String, Float> = emptyMap()
) {
    val unreadNotificationCount: Int get() = notifications.count { !it.isRead }
    val bookmarkedJobs: List<JobCircular> get() = jobs.filter { it.isBookmarked }
    val filteredJobs: List<JobCircular>
        get() = jobs.filter { job ->
            val matchesCat = selectedJobCategory == null || job.category == selectedJobCategory
            val q = jobSearchQuery.trim()
            val matchesQ = q.isEmpty() ||
                job.title.contains(q, ignoreCase = true) ||
                job.titleBn.contains(q, ignoreCase = true) ||
                job.organization.contains(q, ignoreCase = true) ||
                job.category.titleEn.contains(q, ignoreCase = true)
            matchesCat && matchesQ
        }
    val filteredBooks: List<PdfBook>
        get() = books.filter { book ->
            val matchesCat = selectedBookCategory == null || book.category == selectedBookCategory
            val q = bookSearchQuery.trim()
            val matchesQ = q.isEmpty() ||
                book.title.contains(q, ignoreCase = true) ||
                book.titleBn.contains(q, ignoreCase = true) ||
                book.author.contains(q, ignoreCase = true) ||
                book.category.titleEn.contains(q, ignoreCase = true)
            matchesCat && matchesQ
        }
}

class MainViewModel(private val repository: ChakrirBazarRepository) : ViewModel() {

    private val _localUi = MutableStateFlow(MainUiState())
    private val _pageBookmarks = MutableStateFlow<Set<Int>>(emptySet())

    val uiState: StateFlow<MainUiState> = combine(
        _localUi,
        repository.jobsFlow,
        repository.booksFlow,
        repository.downloadsFlow,
        repository.notificationsFlow,
    ) { local, jobs, books, downloads, notifications ->
        val updatedDetail = local.activeJobDetail?.let { curr ->
            jobs.find { it.id == curr.id } ?: curr
        }
        local.copy(
            jobs = jobs,
            books = books,
            downloads = downloads,
            notifications = notifications,
            activeJobDetail = updatedDetail,
            readerBookmarkedPages = _pageBookmarks.value
        )
    }.combine(
        combine(
            repository.languageFlow,
            repository.apiBaseUrlFlow,
            repository.darkModeFlow,
            repository.userSessionFlow,
            repository.notificationPrefsFlow
        ) { lang, url, dark, session, nPrefs ->
            Tuple5(lang, url, dark, session, nPrefs)
        }
    ) { state, meta ->
        state.copy(
            language = meta.lang,
            apiBaseUrl = meta.url,
            darkMode = meta.dark,
            userSession = meta.session,
            notificationPrefs = meta.nPrefs
        )
    }.combine(repository.readingHistoryFlow) { state, history ->
        state.copy(readingHistory = history)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    init {
        viewModelScope.launch {
            repository.initializeLocalCatalog()
            delay(950) // Short smooth splash brand moment
            _localUi.value = _localUi.value.copy(isInitializing = false)
        }
    }

    fun selectTab(tab: MainTab) {
        _localUi.value = _localUi.value.copy(currentTab = tab, activeJobDetail = null, showNotificationsSheet = false)
    }

    fun openJobsWithCategory(category: JobCategory?) {
        _localUi.value = _localUi.value.copy(
            currentTab = MainTab.JOBS,
            selectedJobCategory = category,
            activeJobDetail = null
        )
    }

    fun setJobCategory(category: JobCategory?) {
        _localUi.value = _localUi.value.copy(selectedJobCategory = category)
    }

    fun setJobSearchQuery(query: String) {
        _localUi.value = _localUi.value.copy(jobSearchQuery = query)
    }

    fun openLibraryWithCategory(category: BookCategory?) {
        _localUi.value = _localUi.value.copy(
            currentTab = MainTab.LIBRARY,
            selectedBookCategory = category
        )
    }

    fun setBookCategory(category: BookCategory?) {
        _localUi.value = _localUi.value.copy(selectedBookCategory = category)
    }

    fun setBookSearchQuery(query: String) {
        _localUi.value = _localUi.value.copy(bookSearchQuery = query)
    }

    fun openJobDetail(job: JobCircular) {
        _localUi.value = _localUi.value.copy(activeJobDetail = job)
    }

    fun closeJobDetail() {
        _localUi.value = _localUi.value.copy(activeJobDetail = null)
    }

    fun toggleJobBookmark(job: JobCircular) {
        viewModelScope.launch {
            repository.toggleJobBookmark(job.id, job.isBookmarked)
            val msg = if (job.isBookmarked) "Removed from bookmarks" else "Saved to bookmarks"
            showMessage(msg)
        }
    }

    fun setShowNotifications(show: Boolean) {
        _localUi.value = _localUi.value.copy(showNotificationsSheet = show)
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { repository.markAllNotificationsRead() }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (uiState.value.language == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN
            repository.setLanguage(next)
        }
    }

    fun toggleDarkMode(currentIsDark: Boolean) {
        viewModelScope.launch { repository.setDarkMode(!currentIsDark) }
    }

    fun updateNotificationPrefs(prefs: NotificationPrefs) {
        viewModelScope.launch { repository.setNotificationPrefs(prefs) }
    }

    fun openAuth(mode: AuthMode = AuthMode.LOGIN) {
        _localUi.value = _localUi.value.copy(
            showAuthScreen = true,
            authMode = mode,
            authError = null,
            authSuccessMessage = null
        )
    }

    fun closeAuth() {
        _localUi.value = _localUi.value.copy(showAuthScreen = false, authError = null, authSuccessMessage = null)
    }

    fun setAuthMode(mode: AuthMode) {
        _localUi.value = _localUi.value.copy(authMode = mode, authError = null, authSuccessMessage = null)
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _localUi.value = _localUi.value.copy(authLoading = true, authError = null, authSuccessMessage = null)
            when (val res = repository.login(email, password)) {
                is AuthResult.Success -> {
                    _localUi.value = _localUi.value.copy(
                        authLoading = false,
                        showAuthScreen = false,
                        snackbarMessage = res.message
                    )
                }
                is AuthResult.Error -> {
                    _localUi.value = _localUi.value.copy(authLoading = false, authError = res.message)
                }
            }
        }
    }

    fun register(fullName: String, email: String, password: String) {
        viewModelScope.launch {
            _localUi.value = _localUi.value.copy(authLoading = true, authError = null, authSuccessMessage = null)
            when (val res = repository.register(fullName, email, password)) {
                is AuthResult.Success -> {
                    _localUi.value = _localUi.value.copy(
                        authLoading = false,
                        showAuthScreen = false,
                        snackbarMessage = res.message
                    )
                }
                is AuthResult.Error -> {
                    _localUi.value = _localUi.value.copy(authLoading = false, authError = res.message)
                }
            }
        }
    }

    fun forgotPassword(email: String) {
        viewModelScope.launch {
            _localUi.value = _localUi.value.copy(authLoading = true, authError = null, authSuccessMessage = null)
            repository.requestPasswordReset(email)
                .onSuccess { msg ->
                    _localUi.value = _localUi.value.copy(authLoading = false, authSuccessMessage = msg)
                }
                .onFailure { err ->
                    _localUi.value = _localUi.value.copy(authLoading = false, authError = err.message ?: "Request failed.")
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            showMessage("Signed out securely.")
        }
    }

    fun testAndSaveBackendUrl(url: String) {
        viewModelScope.launch {
            _localUi.value = _localUi.value.copy(backendChecking = true, backendStatusMessage = null)
            repository.checkBackendHealth(url)
                .onSuccess { msg ->
                    _localUi.value = _localUi.value.copy(backendChecking = false, backendStatusMessage = msg)
                }
                .onFailure { err ->
                    _localUi.value = _localUi.value.copy(
                        backendChecking = false,
                        backendStatusMessage = "Connection failed: ${err.message}"
                    )
                }
        }
    }

    // AdMob-compliant non-blocking read/download flows
    fun requestReadBook(book: PdfBook, offline: Boolean) {
        if (offline || book.isDownloaded) {
            openPdfReaderNow(book, isOffline = true)
        } else {
            _localUi.value = _localUi.value.copy(
                activeAdGate = PendingAdAction(
                    book = book,
                    isDownload = false,
                    completedSlots = 0,
                    requiredSlots = AdMobManager.ADS_REQUIRED_FOR_ONLINE_READ
                )
            )
        }
    }

    fun requestDownloadBook(book: PdfBook) {
        if (book.isDownloaded) {
            showMessage("Already saved offline in Offline Library.")
            return
        }
        _localUi.value = _localUi.value.copy(
            activeAdGate = PendingAdAction(
                book = book,
                isDownload = true,
                completedSlots = 0,
                requiredSlots = AdMobManager.ADS_REQUIRED_FOR_DOWNLOAD
            )
        )
    }

    fun advanceOrSkipAdGate() {
        val gate = _localUi.value.activeAdGate ?: return
        val next = gate.completedSlots + 1
        if (next < gate.requiredSlots) {
            _localUi.value = _localUi.value.copy(activeAdGate = gate.copy(completedSlots = next))
        } else {
            _localUi.value = _localUi.value.copy(activeAdGate = null)
            if (gate.isDownload) {
                startDownload(gate.book)
            } else {
                openPdfReaderNow(gate.book, isOffline = false)
            }
        }
    }

    fun dismissAdGate() {
        _localUi.value = _localUi.value.copy(activeAdGate = null)
    }

    private fun startDownload(book: PdfBook) {
        viewModelScope.launch {
            _localUi.value = _localUi.value.copy(
                downloadingProgress = _localUi.value.downloadingProgress + (book.id to 0.08f)
            )
            val result = repository.downloadBookForOffline(book) { progress ->
                _localUi.value = _localUi.value.copy(
                    downloadingProgress = _localUi.value.downloadingProgress + (book.id to progress)
                )
            }
            _localUi.value = _localUi.value.copy(
                downloadingProgress = _localUi.value.downloadingProgress - book.id
            )
            result.onSuccess {
                showMessage("Downloaded & SHA-256 verified: ${book.title}")
            }.onFailure {
                showMessage("Download failed. Please try again.")
            }
        }
    }

    fun verifyDownload(record: DownloadRecord) {
        viewModelScope.launch {
            val ok = repository.verifyDownloadedFile(record)
            showMessage(if (ok) "Integrity check passed (%PDF- & SHA-256 valid)" else "File check failed. Re-download required.")
        }
    }

    fun deleteDownload(record: DownloadRecord) {
        viewModelScope.launch {
            repository.deleteDownload(record)
            showMessage("Removed from offline storage.")
        }
    }

    private fun openPdfReaderNow(book: PdfBook, isOffline: Boolean) {
        viewModelScope.launch {
            runCatching {
                val file = repository.ensureBookPdfFile(book)
                val historyPage = uiState.value.readingHistory.find { it.bookId == book.id }?.lastPage ?: 0
                _localUi.value = _localUi.value.copy(
                    activeReader = ReaderSession(
                        book = book,
                        pdfFile = file,
                        isOfflineMode = isOffline,
                        initialPage = historyPage
                    )
                )
                repository.observePageBookmarks(book.id).collect { set ->
                    _pageBookmarks.value = set
                    _localUi.value = _localUi.value.copy(readerBookmarkedPages = set)
                }
            }.onFailure {
                showMessage("Unable to open PDF document.")
            }
        }
    }

    fun closeReader() {
        _localUi.value = _localUi.value.copy(activeReader = null)
    }

    fun recordReaderPage(bookId: String, pageIndex: Int, totalPages: Int) {
        viewModelScope.launch {
            repository.saveReadingProgress(bookId, pageIndex, totalPages)
        }
    }

    fun toggleReaderPageBookmark(bookId: String, pageIndex: Int) {
        val currently = _pageBookmarks.value.contains(pageIndex)
        viewModelScope.launch {
            repository.togglePageBookmark(bookId, pageIndex, currently)
            showMessage(if (currently) "Page bookmark removed" else "Bookmarked page ${pageIndex + 1}")
        }
    }

    fun clearSnackbar() {
        _localUi.value = _localUi.value.copy(snackbarMessage = null)
    }

    private fun showMessage(msg: String) {
        _localUi.value = _localUi.value.copy(snackbarMessage = msg)
    }

    private data class Tuple5<A, B, C, D, E>(
        val lang: A,
        val url: B,
        val dark: C,
        val session: D,
        val nPrefs: E
    )

    class Factory(private val repository: ChakrirBazarRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
