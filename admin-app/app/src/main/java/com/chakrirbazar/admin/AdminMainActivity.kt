package com.chakrirbazar.admin

import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class AdminMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Protect admin console from accidental screenshots
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                AdminConsoleApp()
            }
        }
    }
}

@Composable
private fun AdminConsoleApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var baseUrl by remember { mutableStateOf("https://chakrir-bazar-api.onrender.com") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var accessToken by remember { mutableStateOf<String?>(null) }
    var adminUser by remember { mutableStateOf<AdminUser?>(null) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var stats by remember { mutableStateOf<DashboardStats?>(null) }
    var newsItems by remember { mutableStateOf<List<NewsReviewItem>>(emptyList()) }
    var users by remember { mutableStateOf<List<AdminUser>>(emptyList()) }
    var auditLogs by remember { mutableStateOf<List<AuditLogItem>>(emptyList()) }
    var selectedTab by remember { mutableIntStateOf(0) }

    val api = remember(baseUrl, accessToken) {
        runCatching { AdminApiService.create(baseUrl) { accessToken } }.getOrNull()
    }

    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris: List<Uri> ->
        if (uris.isEmpty() || api == null) return@rememberLauncherForActivityResult
        scope.launch {
            val parts = withContext(Dispatchers.IO) {
                uris.mapNotNull { uri ->
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@mapNotNull null
                    // Client-side %PDF- magic byte check (server also re-verifies strictly)
                    if (bytes.size < 5 || String(bytes.copyOfRange(0, 5), Charsets.US_ASCII) != "%PDF-") return@mapNotNull null
                    val body = bytes.toRequestBody("application/pdf".toMediaType())
                    MultipartBody.Part.createFormData("files", "upload_${System.currentTimeMillis()}.pdf", body)
                }
            }
            if (parts.isEmpty()) {
                statusText = "No valid %PDF- files selected."
                return@launch
            }
            val res = api.bulkUploadBooks(
                "govt_prep".toRequestBody("text/plain".toMediaType()),
                "Chakrir Bazar Editorial".toRequestBody("text/plain".toMediaType()),
                parts
            )
            statusText = if (res.isSuccessful) "Uploaded ${parts.size} PDF(s) to R2." else "Upload failed (HTTP ${res.code()})."
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        if (accessToken == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text("Chakrir Bazar Admin", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF0A1D37))
                Text("Role-Based Control APK • com.chakrirbazar.admin", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it }, label = { Text("HTTPS Backend URL") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Admin Email") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        scope.launch {
                            val svc = api ?: return@launch
                            runCatching {
                                val res = svc.login(AdminLoginRequest(email.trim(), password))
                                val body = res.body()
                                if (res.isSuccessful && body != null && body.user.role in setOf("super_admin", "admin", "moderator", "editor")) {
                                    accessToken = body.access_token
                                    adminUser = body.user
                                    statusText = "Signed in as ${body.user.role}"
                                    stats = svc.dashboard().body()
                                } else {
                                    statusText = "Access denied or invalid credentials."
                                }
                            }.onFailure { statusText = "Connection failed: ${it.message}" }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Sign In to Admin Console")
                }
                if (statusText != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(statusText!!, color = Color(0xFFB91C1C))
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(Color(0xFF0A1D37)).padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Chakrir Bazar Admin", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        Text("${adminUser?.full_name} (${adminUser?.role})", color = Color(0xFF93C5FD), style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(onClick = { accessToken = null; adminUser = null }) {
                        Text("Logout", color = Color.White)
                    }
                }
                TabRow(selectedTabIndex = selectedTab) {
                    listOf("Dashboard", "PDFs", "News", "Users", "Audit").forEachIndexed { idx, label ->
                        Tab(selected = selectedTab == idx, onClick = {
                            selectedTab = idx
                            scope.launch {
                                val svc = api ?: return@launch
                                runCatching {
                                    when (idx) {
                                        0 -> stats = svc.dashboard().body()
                                        2 -> newsItems = svc.listNews().body().orEmpty()
                                        3 -> users = svc.listUsers().body().orEmpty()
                                        4 -> auditLogs = svc.auditLogs().body().orEmpty()
                                    }
                                }
                            }
                        }, text = { Text(label) })
                    }
                }
                if (statusText != null) {
                    Text(statusText!!, modifier = Modifier.padding(12.dp), color = Color(0xFF1D4ED8))
                }
                when (selectedTab) {
                    0 -> Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        stats?.let {
                            Card(Modifier.fillMaxWidth()) { Text("Users: ${it.total_users}  |  Books: ${it.total_books}  |  Jobs: ${it.total_jobs}", Modifier.padding(16.dp)) }
                            Card(Modifier.fillMaxWidth()) { Text("Downloads: ${it.total_downloads}  |  Views: ${it.total_pdf_views}  |  Pending News: ${it.pending_news}", Modifier.padding(16.dp)) }
                            Card(Modifier.fillMaxWidth()) { Text("Cloudflare R2: ${if (it.r2_configured) "Connected" else "Configure env keys"}", Modifier.padding(16.dp)) }
                        } ?: Text("Tap refresh or sign in to load live Render metrics.")
                    }
                    1 -> Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Batch PDF Upload to Cloudflare R2", style = MaterialTheme.typography.titleMedium)
                        Text("Validates %PDF- signature locally and re-verifies extension, MIME, size, and SHA-256 on the server.")
                        Button(onClick = { pdfPicker.launch(arrayOf("application/pdf")) }) {
                            Text("Select Multiple PDFs & Upload")
                        }
                    }
                    2 -> LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(newsItems, key = { it.id }) { item ->
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp)) {
                                    Text("${item.headline} [${item.status}]", style = MaterialTheme.typography.titleSmall)
                                    Text(item.source_url, style = MaterialTheme.typography.bodySmall)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = {
                                            scope.launch {
                                                api?.reviewNews(item.id, NewsDecisionRequest("approved"))
                                                newsItems = api?.listNews()?.body().orEmpty()
                                            }
                                        }) { Text("Approve") }
                                        OutlinedButton(onClick = {
                                            scope.launch {
                                                api?.reviewNews(item.id, NewsDecisionRequest("rejected"))
                                                newsItems = api?.listNews()?.body().orEmpty()
                                            }
                                        }) { Text("Reject") }
                                    }
                                }
                            }
                        }
                    }
                    3 -> LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(users, key = { it.id }) { u ->
                            Card(Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text(u.full_name)
                                        Text("${u.email} • ${u.role}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    OutlinedButton(onClick = {
                                        scope.launch {
                                            api?.updateUserStatus(u.id, UserStatusPayload(!u.is_active))
                                            users = api?.listUsers()?.body().orEmpty()
                                        }
                                    }) { Text(if (u.is_active) "Suspend" else "Activate") }
                                }
                            }
                        }
                    }
                    4 -> LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(auditLogs, key = { it.id }) { log ->
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp)) {
                                    Text("${log.action} • ${log.target_type}", style = MaterialTheme.typography.titleSmall)
                                    Text("${log.created_at} • IP ${log.ip_address ?: "-"}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
