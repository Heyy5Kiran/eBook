package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.BookCategory
import com.example.data.model.DownloadRecord
import com.example.data.model.DownloadStatus
import com.example.data.model.PdfBook
import com.example.ui.components.BookCoverCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.state.MainUiState
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberSoft

@Composable
fun LibraryScreen(
    state: MainUiState,
    onSelectCategory: (BookCategory?) -> Unit,
    onQueryChange: (String) -> Unit,
    onReadBook: (PdfBook) -> Unit,
    onDownloadBook: (PdfBook) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val books = state.filteredBooks

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.BN) "পিডিএফ ই-বুক লাইব্রেরি" else "PDF eBook Library",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = if (lang == AppLanguage.BN) "অফলাইন ও অনলাইন নিরাপদ রিডার" else "Protected built-in PdfRenderer reader",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = state.bookSearchQuery,
                onValueChange = onQueryChange,
                placeholder = { Text(if (lang == AppLanguage.BN) "বই বা লেখক খুঁজুন" else "Search books, subjects, or authors") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.bookSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Outlined.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("library_search_input")
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedBookCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text(if (lang == AppLanguage.BN) "সব (${state.books.size})" else "All (${state.books.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NavyDeep,
                        selectedLabelColor = Color.White
                    )
                )
                BookCategory.entries.forEach { category ->
                    FilterChip(
                        selected = state.selectedBookCategory == category,
                        onClick = { onSelectCategory(category) },
                        label = { Text(category.label(lang)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        if (books.isEmpty()) {
            EmptyStateCard(
                title = "No books in this category",
                subtitle = "Try selecting All Books or searching by another keyword.",
                modifier = Modifier.padding(20.dp)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(books, key = { it.id }) { book ->
                    BookCoverCard(
                        book = book,
                        language = lang,
                        downloadProgress = state.downloadingProgress[book.id],
                        onReadClick = { onReadBook(book) },
                        onDownloadClick = { onDownloadBook(book) }
                    )
                }
            }
        }
    }
}

@Composable
fun DownloadsScreen(
    state: MainUiState,
    onOpenOffline: (DownloadRecord) -> Unit,
    onVerifyIntegrity: (DownloadRecord) -> Unit,
    onDeleteDownload: (DownloadRecord) -> Unit,
    onBrowseLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val totalBytes = state.downloads.sumOf { it.sizeBytes }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.BN) "ডাউনলোড ও অফলাইন লাইব্রেরি" else "Offline Library & Downloads",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${state.downloads.size} file(s) • ${formatBytes(totalBytes)} stored privately inside app",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (state.downloads.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                EmptyStateCard(
                    title = if (lang == AppLanguage.BN) "কোনো ডাউনলোড করা বই নেই" else "No offline PDFs yet",
                    subtitle = if (lang == AppLanguage.BN) "লাইব্রেরি থেকে পিডিএফ ডাউনলোড করে ইন্টারনেট ছাড়াই পড়ুন।" else "Download study PDFs from the Library to verify SHA-256 integrity and read offline anytime."
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onBrowseLibrary,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Browse PDF Library")
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.downloads, key = { it.bookId }) { record ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(record.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${record.author} • ${formatBytes(record.sizeBytes)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    color = if (record.verifiedIntegrity) SuccessGreenSoft else WarningAmberSoft,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (record.verifiedIntegrity) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                            contentDescription = null,
                                            tint = if (record.verifiedIntegrity) SuccessGreen else WarningAmber,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (record.verifiedIntegrity) "SHA-256 OK" else "Unverified",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (record.verifiedIntegrity) SuccessGreen else WarningAmber
                                        )
                                    }
                                }
                            }

                            if (record.status == DownloadStatus.DOWNLOADING) {
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { record.progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = AccentOrange
                                )
                            } else if (record.sha256.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "SHA-256: ${record.sha256.take(20)}…",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { onOpenOffline(record) },
                                    enabled = record.status == DownloadStatus.COMPLETED,
                                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Read Offline")
                                }
                                IconButton(
                                    onClick = { onVerifyIntegrity(record) },
                                    modifier = Modifier.testTag("verify_download_${record.bookId}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.VerifiedUser,
                                        contentDescription = "Verify file integrity",
                                        tint = RoyalBlue
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteDownload(record) },
                                    modifier = Modifier.testTag("delete_download_${record.bookId}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete offline PDF",
                                        tint = DangerRed
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1_048_576 -> "%.1f MB".format(bytes / 1_048_576.0)
    bytes >= 1024 -> "%.0f KB".format(bytes / 1024.0)
    else -> "$bytes B"
}
