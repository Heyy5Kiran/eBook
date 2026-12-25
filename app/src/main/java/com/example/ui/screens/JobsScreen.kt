package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.JobCategory
import com.example.data.model.JobCircular
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.JobCircularCard
import com.example.ui.components.jobCategoryColor
import com.example.ui.state.MainUiState
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlue

@Composable
fun JobsScreen(
    state: MainUiState,
    onSelectCategory: (JobCategory?) -> Unit,
    onQueryChange: (String) -> Unit,
    onJobClick: (JobCircular) -> Unit,
    onBookmarkToggle: (JobCircular) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val jobs = state.filteredJobs

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.BN) "চাকরির বিজ্ঞপ্তি" else "Job Circulars",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = state.jobSearchQuery,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(if (lang == AppLanguage.BN) "পদ, প্রতিষ্ঠান বা ক্যাটাগরি খুঁজুন" else "Search title, organization, or category")
                },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.jobSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Outlined.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("jobs_search_input")
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedJobCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text(if (lang == AppLanguage.BN) "সব (${state.jobs.size})" else "All (${state.jobs.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NavyDeep,
                        selectedLabelColor = Color.White
                    )
                )
                JobCategory.entries.forEach { category ->
                    FilterChip(
                        selected = state.selectedJobCategory == category,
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

        if (jobs.isEmpty()) {
            EmptyStateCard(
                title = if (lang == AppLanguage.BN) "কোনো বিজ্ঞপ্তি পাওয়া যায়নি" else "No matching circulars",
                subtitle = if (lang == AppLanguage.BN) "অন্য ক্যাটাগরি বা কিওয়ার্ড দিয়ে চেষ্টা করুন।" else "Try clearing your search or selecting another category.",
                modifier = Modifier.padding(20.dp)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(jobs, key = { it.id }) { job ->
                    JobCircularCard(
                        job = job,
                        language = lang,
                        onClick = { onJobClick(job) },
                        onBookmarkToggle = { onBookmarkToggle(job) }
                    )
                }
            }
        }
    }
}

@Composable
fun JobDetailScreen(
    job: JobCircular,
    language: AppLanguage,
    onBack: () -> Unit,
    onBookmarkToggle: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val (badgeBg, badgeFg) = jobCategoryColor(job.category)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(NavyDeep, RoyalBlue)))
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("job_detail_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Row {
                    IconButton(
                        onClick = {
                            val shareText = "${job.title}\n${job.organization}\nDeadline: ${job.deadline}\nApply: ${job.officialUrl}\n\nShared via Chakrir Bazar"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Job Circular"))
                        },
                        modifier = Modifier.testTag("job_detail_share")
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share job", tint = Color.White)
                    }
                    IconButton(onClick = onBookmarkToggle, modifier = Modifier.testTag("job_detail_bookmark")) {
                        Icon(
                            imageVector = if (job.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (job.isBookmarked) AccentOrange else Color.White
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                CategoryBadge(
                    label = "${job.category.label(language)} • ${job.circularCode}",
                    containerColor = badgeBg,
                    contentColor = badgeFg
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (language == AppLanguage.BN) job.titleBn else job.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = job.organization,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFDBEAFE)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InfoMetricCard(
                    icon = Icons.Rounded.CalendarMonth,
                    label = "Deadline",
                    value = job.deadline,
                    modifier = Modifier.weight(1f)
                )
                InfoMetricCard(
                    icon = Icons.Rounded.Groups,
                    label = "Vacancies",
                    value = job.vacancies ?: "Not specified",
                    modifier = Modifier.weight(1f)
                )
            }

            if (!job.salary.isNullOrBlank()) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, tint = AccentOrange)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Salary & Grade", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(job.salary, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }

            DetailSectionCard("Job Description", job.description)
            DetailSectionCard("Educational Qualifications", job.qualifications)
            DetailSectionCard("How to Apply", job.applyInstructions)
            DetailSectionCard(
                "Publication & Source Attribution",
                "Published: ${job.publishedDate}\nSource: ${job.sourceReference}\nOfficial URL: ${job.officialUrl}"
            )
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onBookmarkToggle,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(
                        imageVector = if (job.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (job.isBookmarked) "Saved" else "Save")
                }
                Button(
                    onClick = {
                        runCatching {
                            val uri = Uri.parse(job.officialUrl)
                            if (uri.scheme == "https" || uri.scheme == "http") {
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("apply_official_link_btn")
                ) {
                    Icon(Icons.Outlined.OpenInBrowser, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Official Apply Link", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

@Composable
private fun InfoMetricCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun DetailSectionCard(title: String, body: String) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
