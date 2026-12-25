package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.SecureScreenEffect
import com.example.ui.state.ReaderSession
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.NavyDeep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Built-in protected PDF Reader powered by Android's native PdfRenderer.
 * - Enforces FLAG_SECURE to block screenshots and screen recording.
 * - Supports pinch/button zoom, pan, page navigation, slider scrubbing,
 *   page bookmarking, reading history resume, and full-screen reading.
 */
@Composable
fun PdfReaderScreen(
    session: ReaderSession,
    bookmarkedPages: Set<Int>,
    onClose: () -> Unit,
    onPageChanged: (Int, Int) -> Unit,
    onTogglePageBookmark: (Int) -> Unit
) {
    BackHandler(onBack = onClose)
    SecureScreenEffect()

    var pageIndex by remember(session.book.id) { mutableIntStateOf(session.initialPage.coerceAtLeast(0)) }
    var pageCount by remember(session.book.id) { mutableIntStateOf(session.book.pageCount.coerceAtLeast(1)) }
    var renderedBitmap by remember(session.book.id) { mutableStateOf<Bitmap?>(null) }
    var renderError by remember(session.book.id) { mutableStateOf<String?>(null) }
    var isLoadingPage by remember { mutableStateOf(true) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var isFullScreen by remember { mutableStateOf(false) }

    val rendererHolder = remember(session.pdfFile.absolutePath) {
        runCatching {
            val fd = ParcelFileDescriptor.open(session.pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
            Pair(fd, PdfRenderer(fd))
        }.getOrNull()
    }

    DisposableEffect(rendererHolder) {
        onDispose {
            runCatching { rendererHolder?.second?.close() }
            runCatching { rendererHolder?.first?.close() }
        }
    }

    LaunchedEffect(rendererHolder, pageIndex) {
        if (rendererHolder == null) {
            renderError = "Unable to decode PDF file."
            isLoadingPage = false
            return@LaunchedEffect
        }
        isLoadingPage = true
        val renderer = rendererHolder.second
        val total = renderer.pageCount.coerceAtLeast(1)
        pageCount = total
        val clamped = pageIndex.coerceIn(0, total - 1)
        if (clamped != pageIndex) {
            pageIndex = clamped
            return@LaunchedEffect
        }

        val bitmap = withContext(Dispatchers.IO) {
            runCatching {
                renderer.openPage(clamped).use { page ->
                    val renderScale = 2
                    val bmp = Bitmap.createBitmap(
                        page.width * renderScale,
                        page.height * renderScale,
                        Bitmap.Config.ARGB_8888
                    )
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bmp
                }
            }.getOrNull()
        }
        renderedBitmap = bitmap
        renderError = if (bitmap == null) "Failed to render page ${clamped + 1}." else null
        isLoadingPage = false
        scale = 1f
        offsetX = 0f
        offsetY = 0f
        onPageChanged(clamped, total)
    }

    val isCurrentBookmarked = bookmarkedPages.contains(pageIndex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
    ) {
        if (!isFullScreen) {
            Surface(
                color = NavyDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose, modifier = Modifier.testTag("reader_close_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Close reader", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = session.book.title,
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = AccentOrange,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (session.isOfflineMode) "Protected • Offline Mode" else "Protected • In-App Stream",
                                color = Color(0xFF93C5FD),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    IconButton(
                        onClick = { onTogglePageBookmark(pageIndex) },
                        modifier = Modifier.testTag("reader_bookmark_page_btn")
                    ) {
                        Icon(
                            imageVector = if (isCurrentBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark page",
                            tint = if (isCurrentBookmarked) AccentOrange else Color.White
                        )
                    }
                    IconButton(onClick = { isFullScreen = true }) {
                        Icon(Icons.Outlined.Fullscreen, contentDescription = "Full screen", tint = Color.White)
                    }
                }
            }
        }

        // PDF Page Viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (scale * zoom).coerceIn(1f, 3.5f)
                        scale = nextScale
                        if (nextScale > 1f) {
                            offsetX = (offsetX + pan.x).coerceIn(-600f, 600f)
                            offsetY = (offsetY + pan.y).coerceIn(-800f, 800f)
                        } else {
                            offsetX = 0f
                            offsetY = 0f
                        }
                    }
                }
                .padding(if (isFullScreen) 4.dp else 12.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoadingPage -> CircularProgressIndicator(color = AccentOrange)
                renderError != null -> Text(renderError!!, color = Color.White)
                renderedBitmap != null -> {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(6.dp),
                        shadowElevation = 10.dp,
                        modifier = Modifier.graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY
                        )
                    ) {
                        Image(
                            bitmap = renderedBitmap!!.asImageBitmap(),
                            contentDescription = "PDF page ${pageIndex + 1} of $pageCount",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            if (isFullScreen) {
                Surface(
                    color = NavyDeep.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(12.dp)
                ) {
                    IconButton(onClick = { isFullScreen = false }) {
                        Icon(Icons.Outlined.FullscreenExit, contentDescription = "Exit full screen", tint = Color.White)
                    }
                }
            }
        }

        // Bottom Reader Controls
        if (!isFullScreen) {
            Surface(
                color = NavyDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    if (pageCount > 1) {
                        Slider(
                            value = pageIndex.toFloat(),
                            onValueChange = { pageIndex = it.toInt() },
                            valueRange = 0f..(pageCount - 1).toFloat(),
                            steps = (pageCount - 2).coerceAtLeast(0),
                            colors = SliderDefaults.colors(
                                thumbColor = AccentOrange,
                                activeTrackColor = AccentOrange
                            )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (pageIndex > 0) pageIndex-- },
                                enabled = pageIndex > 0
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = "Previous page",
                                    tint = if (pageIndex > 0) Color.White else Color.Gray
                                )
                            }
                            Text(
                                text = "Page ${pageIndex + 1} / $pageCount",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.testTag("reader_page_indicator")
                            )
                            IconButton(
                                onClick = { if (pageIndex < pageCount - 1) pageIndex++ },
                                enabled = pageIndex < pageCount - 1
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Next page",
                                    tint = if (pageIndex < pageCount - 1) Color.White else Color.Gray
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { scale = (scale - 0.25f).coerceAtLeast(1f) }) {
                                Icon(Icons.Outlined.ZoomOut, contentDescription = "Zoom out", tint = Color.White)
                            }
                            Text(
                                text = "${(scale * 100).toInt()}%",
                                color = Color(0xFFDBEAFE),
                                style = MaterialTheme.typography.labelSmall
                            )
                            IconButton(onClick = { scale = (scale + 0.25f).coerceAtMost(3.5f) }) {
                                Icon(Icons.Outlined.ZoomIn, contentDescription = "Zoom in", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
