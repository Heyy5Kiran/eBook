package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppLanguage
import com.example.ui.components.AdGateDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JobDetailScreen
import com.example.ui.screens.JobsScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PdfReaderScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.state.MainTab
import com.example.ui.state.MainViewModel
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ChakrirBazarTheme
import com.example.ui.theme.NavyDeep

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as ChakrirBazarApp).container
        setContent {
            val vm: MainViewModel = viewModel(factory = MainViewModel.Factory(appContainer.repository))
            val state by vm.uiState.collectAsStateWithLifecycle()
            val isDark = state.darkMode ?: isSystemInDarkTheme()

            ChakrirBazarTheme(darkTheme = isDark) {
                ChakrirBazarRoot(
                    state = state,
                    isDarkTheme = isDark,
                    vm = vm
                )
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val labelEn: String,
    val labelBn: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

private val mainDestinations = listOf(
    NavDestination(MainTab.HOME, "Home", "হোম", Icons.Outlined.Home, Icons.Rounded.Home),
    NavDestination(MainTab.JOBS, "Jobs", "চাকরি", Icons.Outlined.WorkOutline, Icons.Rounded.Work),
    NavDestination(MainTab.LIBRARY, "Library", "লাইব্রেরি", Icons.Outlined.MenuBook, Icons.Rounded.MenuBook),
    NavDestination(MainTab.DOWNLOADS, "Offline", "অফলাইন", Icons.Outlined.CloudDownload, Icons.Rounded.CloudDownload),
    NavDestination(MainTab.PROFILE, "Profile", "প্রোফাইল", Icons.Outlined.Person, Icons.Rounded.Person),
)

@Composable
private fun ChakrirBazarRoot(
    state: com.example.ui.state.MainUiState,
    isDarkTheme: Boolean,
    vm: MainViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearSnackbar()
    }

    when {
        state.isInitializing -> SplashScreen()
        state.activeReader != null -> PdfReaderScreen(
            session = state.activeReader,
            bookmarkedPages = state.readerBookmarkedPages,
            onClose = vm::closeReader,
            onPageChanged = { page, total -> vm.recordReaderPage(state.activeReader.book.id, page, total) },
            onTogglePageBookmark = { page -> vm.toggleReaderPageBookmark(state.activeReader.book.id, page) }
        )
        state.showAuthScreen -> AuthScreen(
            state = state,
            onModeChange = vm::setAuthMode,
            onLogin = vm::login,
            onRegister = vm::register,
            onForgotPassword = vm::forgotPassword,
            onClose = vm::closeAuth
        )
        state.activeJobDetail != null -> JobDetailScreen(
            job = state.activeJobDetail,
            language = state.language,
            onBack = vm::closeJobDetail,
            onBookmarkToggle = { vm.toggleJobBookmark(state.activeJobDetail) }
        )
        state.showNotificationsSheet -> NotificationsScreen(
            state = state,
            onBack = { vm.setShowNotifications(false) },
            onMarkRead = vm::markNotificationRead,
            onMarkAllRead = vm::markAllNotificationsRead
        )
        else -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp
                            ) {
                                mainDestinations.forEach { dest ->
                                    val selected = state.currentTab == dest.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.icon,
                                                contentDescription = dest.labelEn
                                            )
                                        },
                                        label = {
                                            Text(if (state.language == AppLanguage.BN) dest.labelBn else dest.labelEn)
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = NavyDeep,
                                            selectedTextColor = NavyDeep,
                                            indicatorColor = AccentOrange.copy(alpha = 0.2f)
                                        ),
                                        modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                mainDestinations.forEach { dest ->
                                    val selected = state.currentTab == dest.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.icon,
                                                contentDescription = dest.labelEn
                                            )
                                        },
                                        label = {
                                            Text(if (state.language == AppLanguage.BN) dest.labelBn else dest.labelEn)
                                        }
                                    )
                                }
                            }
                        }

                        AnimatedContent(
                            targetState = state.currentTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tabTransition",
                            modifier = Modifier.weight(1f)
                        ) { tab ->
                            when (tab) {
                                MainTab.HOME -> HomeScreen(
                                    state = state,
                                    onToggleLanguage = vm::toggleLanguage,
                                    onOpenNotifications = { vm.setShowNotifications(true) },
                                    onSearchTap = { vm.openJobsWithCategory(null) },
                                    onCategoryTap = vm::openJobsWithCategory,
                                    onViewAllJobs = { vm.openJobsWithCategory(null) },
                                    onViewAllBooks = { vm.openLibraryWithCategory(null) },
                                    onJobClick = vm::openJobDetail,
                                    onJobBookmarkToggle = vm::toggleJobBookmark,
                                    onBookRead = { book -> vm.requestReadBook(book, offline = book.isDownloaded) }
                                )
                                MainTab.JOBS -> JobsScreen(
                                    state = state,
                                    onSelectCategory = vm::setJobCategory,
                                    onQueryChange = vm::setJobSearchQuery,
                                    onJobClick = vm::openJobDetail,
                                    onBookmarkToggle = vm::toggleJobBookmark
                                )
                                MainTab.LIBRARY -> LibraryScreen(
                                    state = state,
                                    onSelectCategory = vm::setBookCategory,
                                    onQueryChange = vm::setBookSearchQuery,
                                    onReadBook = { book -> vm.requestReadBook(book, offline = book.isDownloaded) },
                                    onDownloadBook = vm::requestDownloadBook
                                )
                                MainTab.DOWNLOADS -> DownloadsScreen(
                                    state = state,
                                    onOpenOffline = { record ->
                                        val book = state.books.find { it.id == record.bookId }
                                        if (book != null) vm.requestReadBook(book, offline = true)
                                    },
                                    onVerifyIntegrity = vm::verifyDownload,
                                    onDeleteDownload = vm::deleteDownload,
                                    onBrowseLibrary = { vm.openLibraryWithCategory(null) }
                                )
                                MainTab.PROFILE -> ProfileScreen(
                                    state = state,
                                    isDarkTheme = isDarkTheme,
                                    onOpenAuth = vm::openAuth,
                                    onLogout = vm::logout,
                                    onToggleLanguage = vm::toggleLanguage,
                                    onToggleDarkMode = { vm.toggleDarkMode(isDarkTheme) },
                                    onUpdateNotificationPrefs = vm::updateNotificationPrefs,
                                    onTestBackendUrl = vm::testAndSaveBackendUrl,
                                    onOpenBookmarkedJob = vm::openJobDetail
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.activeAdGate != null) {
        AdGateDialog(
            action = state.activeAdGate,
            onContinue = vm::advanceOrSkipAdGate,
            onDismiss = vm::dismissAdGate
        )
    }
}
