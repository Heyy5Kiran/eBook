package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.JobCategory
import com.example.data.model.JobCircular
import com.example.data.model.PdfBook
import com.example.ui.components.JobCircularCard
import com.example.ui.state.MainUiState
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueTint

@Composable
fun HomeScreen(
    state: MainUiState,
    onToggleLanguage: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSearchTap: () -> Unit,
    onCategoryTap: (JobCategory) -> Unit,
    onViewAllJobs: () -> Unit,
    onViewAllBooks: () -> Unit,
    onJobClick: (JobCircular) -> Unit,
    onJobBookmarkToggle: (JobCircular) -> Unit,
    onBookRead: (PdfBook) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_banner) else null
    val popularBooks = state.books.filter { it.isPopular }.ifEmpty { state.books.take(4) }
    val latestJobs = state.jobs.take(4)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Editorial Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(NavyDeep)
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_banner,
                    contentDescription = "Chakrir Bazar Banner",
                    placeholder = previewHero,
                    error = previewHero,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    NavyDeep.copy(alpha = 0.94f),
                                    NavyDeep.copy(alpha = 0.72f),
                                    NavyDeep.copy(alpha = 0.25f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (lang == AppLanguage.BN) "চাকরির বাজার" else "Chakrir Bazar",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (lang == AppLanguage.BN) "বাংলাদেশের জব সার্কুলার ও ই-বুক" else "Jobs & PDF eBooks • BD",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDBEAFE)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .testTag("language_toggle_button")
                                    .clickable(onClick = onToggleLanguage)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Translate,
                                        contentDescription = "Switch language",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (lang == AppLanguage.BN) "EN" else "বাং",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier.testTag("notifications_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (state.unreadNotificationCount > 0) {
                                            Badge(containerColor = AccentOrange) {
                                                Text(state.unreadNotificationCount.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = "Notifications",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Search Bar inside hero footer
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .testTag("home_search_bar")
                            .clickable(onClick = onSearchTap)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = RoyalBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (lang == AppLanguage.BN) "সরকারি, ব্যাংক বা এনজিও চাকরি খুঁজুন..." else "Search govt, bank, NGO jobs & PDFs...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF64748B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Important Notification Banner
        if (state.notifications.isNotEmpty()) {
            val topNotice = state.notifications.first()
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable(onClick = onOpenNotifications),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    border = BorderStroke(1.dp, AccentOrange.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(AccentOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = topNotice.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = topNotice.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Quick Category Grid (all 8 job categories)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = if (lang == AppLanguage.BN) "চাকরির ক্যাটাগরি" else "Job Categories",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(10.dp))
                val items = listOf(
                    CategoryTileData(JobCategory.GOVERNMENT, Icons.Outlined.Gavel),
                    CategoryTileData(JobCategory.BANK, Icons.Outlined.AccountBalance),
                    CategoryTileData(JobCategory.NGO, Icons.Outlined.VolunteerActivism),
                    CategoryTileData(JobCategory.PRIVATE, Icons.Outlined.BusinessCenter),
                    CategoryTileData(JobCategory.DEFENCE, Icons.Outlined.Security),
                    CategoryTileData(JobCategory.EDUCATION, Icons.Outlined.School),
                    CategoryTileData(JobCategory.HEALTHCARE, Icons.Outlined.LocalHospital),
                    CategoryTileData(JobCategory.OTHER, Icons.Rounded.WorkOutline),
                )
                items.chunked(4).forEachIndexed { rowIdx, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { data ->
                            val count = state.jobs.count { it.category == data.category }
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("home_cat_${data.category.id}")
                                    .clickable { onCategoryTap(data.category) }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(RoyalBlueTint),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = data.icon,
                                            contentDescription = null,
                                            tint = RoyalBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = data.category.label(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    if (rowIdx == 0) Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        // Popular PDF eBooks Carousel
        item {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (lang == AppLanguage.BN) "জনপ্রিয় পিডিএফ বই" else "Popular PDF eBooks",
                        style = MaterialTheme.typography.titleLarge
                    )
                    TextButton(onClick = onViewAllBooks, modifier = Modifier.testTag("view_all_books_btn")) {
                        Text(if (lang == AppLanguage.BN) "সব দেখুন" else "See all")
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(popularBooks, key = { it.id }) { book ->
                        val coverRes = if (book.coverStyle == "bank") R.drawable.img_book_bank else R.drawable.img_book_bcs
                        val previewCover = if (LocalInspectionMode.current) painterResource(coverRes) else null
                        Card(
                            modifier = Modifier
                                .width(152.dp)
                                .clickable { onBookRead(book) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                AsyncImage(
                                    model = coverRes,
                                    contentDescription = book.title,
                                    placeholder = previewCover,
                                    error = previewCover,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(3f / 4f)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (lang == AppLanguage.BN) book.titleBn else book.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${book.pageCount} pages",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AccentOrange
                                )
                            }
                        }
                    }
                }
            }
        }

        // Latest Job Circulars
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lang == AppLanguage.BN) "সাম্প্রতিক চাকরির বিজ্ঞপ্তি" else "Latest Job Circulars",
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(onClick = onViewAllJobs, modifier = Modifier.testTag("view_all_jobs_btn")) {
                    Text(if (lang == AppLanguage.BN) "সব দেখুন" else "See all")
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(Icons.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }

        items(latestJobs, key = { it.id }) { job ->
            JobCircularCard(
                job = job,
                language = lang,
                onClick = { onJobClick(job) },
                onBookmarkToggle = { onJobBookmarkToggle(job) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

private data class CategoryTileData(val category: JobCategory, val icon: ImageVector)
