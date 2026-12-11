package com.darexsh.usb_otg_gallery.ui

import android.os.SystemClock
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.graphics.TransformOrigin
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.darexsh.usb_otg_gallery.R
import com.darexsh.usb_otg_gallery.data.PhotoItem
import com.darexsh.usb_otg_gallery.service.TransferFailureReason
import com.darexsh.usb_otg_gallery.service.TransferSnapshot
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun PhotoPreviewScreen(
    modifier: Modifier,
    photos: List<PhotoItem>,
    startIndex: Int,
    selectedIds: Set<Long>,
    selectable: Boolean,
    onToggle: (PhotoItem) -> Unit
) {
    if (photos.isEmpty()) return
    val pagerState = rememberPagerState(initialPage = startIndex.coerceIn(0, photos.lastIndex), pageCount = { photos.size })
    val photo = photos[pagerState.currentPage]
    var scale by remember(photo.id) { mutableFloatStateOf(1f) }
    var offset by remember(photo.id) { mutableStateOf(Offset.Zero) }
    val transformState = rememberTransformableState { _, zoom, pan, _ ->
        scale = (scale * zoom).coerceIn(1f, 5f)
        offset += pan
        if (scale == 1f) offset = Offset.Zero
    }
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f).fillMaxWidth()) { page ->
            val item = photos[page]
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(item.uri).build(),
                contentDescription = item.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
                    .graphicsLayer {
                        if (page == pagerState.currentPage) {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                            transformOrigin = TransformOrigin.Center
                        }
                    }
                    .pointerInput(item.id) { detectTapGestures(onDoubleTap = {
                        scale = if (scale > 1f) 1f else 2f
                        if (scale == 1f) offset = Offset.Zero
                    }) }
                    .transformable(transformState)
            )
        }
        Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(photo.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (photo.width > 0 && photo.height > 0) Text(stringResource(R.string.resolution, photo.width, photo.height), style = MaterialTheme.typography.bodySmall)
                        Text(stringResource(R.string.file_size, formatBytes(photo.sizeBytes)), style = MaterialTheme.typography.bodySmall)
                        if (photo.dateEpochMillis > 0) {
                            Text(stringResource(R.string.created_date, DateFormat.getDateTimeInstance().format(Date(photo.dateEpochMillis))), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (selectable) {
                        FilterChip(
                            selected = photo.id in selectedIds,
                            onClick = { onToggle(photo) },
                            label = { Text(if (photo.id in selectedIds) stringResource(R.string.deselect_photo) else stringResource(R.string.select_photo)) },
                            leadingIcon = if (photo.id in selectedIds) {{ Icon(painterResource(R.drawable.ic_check), contentDescription = null) }} else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun TransferScreen(
    modifier: Modifier,
    snapshot: TransferSnapshot,
    destinationUri: String?,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onReturn: () -> Unit,
    onOpenDestination: () -> Unit
) {
    var lastBytes by remember { mutableLongStateOf(0L) }
    var lastAt by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var bytesPerSecond by remember { mutableLongStateOf(0L) }
    LaunchedEffect(snapshot.copiedBytes) {
        val now = SystemClock.elapsedRealtime()
        val delta = snapshot.copiedBytes - lastBytes
        val elapsed = now - lastAt
        if (delta > 0L && elapsed > 0L) bytesPerSecond = delta * 1_000L / elapsed
        lastBytes = snapshot.copiedBytes
        lastAt = now
    }
    val totalProgress = when {
        snapshot.finished -> 1f
        snapshot.totalBytes > 0L -> (snapshot.copiedBytes.toFloat() / snapshot.totalBytes).coerceIn(0f, 1f)
        snapshot.totalFiles > 0 -> (snapshot.completedFiles.toFloat() / snapshot.totalFiles).coerceIn(0f, 1f)
        else -> 0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = totalProgress,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "transfer-progress"
    )
    val elapsedSeconds = if (snapshot.startedAtMillis > 0) ((System.currentTimeMillis() - snapshot.startedAtMillis) / 1_000L).coerceAtLeast(0L) else 0L
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (snapshot.finished) {
            Text(
                stringResource(if (snapshot.cancelled) R.string.transfer_cancelled else R.string.transfer_results),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            ResultLine(stringResource(R.string.successful_files, snapshot.successfulFiles))
            ResultLine(stringResource(R.string.skipped_files, snapshot.skippedFiles))
            ResultLine(stringResource(R.string.failed_files, snapshot.failedFiles.size))
            ResultLine(stringResource(R.string.transferred_size, formatBytes(snapshot.copiedBytes)))
            ResultLine(stringResource(R.string.transfer_duration, formatDuration(elapsedSeconds)))
            ResultLine(stringResource(R.string.transfer_destination, snapshot.destinationName.ifBlank { stringResource(R.string.destination_folder) }))
            snapshot.failedFiles.forEach { failure ->
                val reason = when (failure.reason) {
                    TransferFailureReason.SOURCE_UNAVAILABLE -> stringResource(R.string.failure_source)
                    TransferFailureReason.DESTINATION_UNAVAILABLE -> stringResource(R.string.failure_destination)
                    TransferFailureReason.COPY_FAILED -> stringResource(R.string.failure_copy)
                }
                Text(stringResource(R.string.failed_file_detail, failure.file.sourceName, reason), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            Button(onClick = onOpenDestination, enabled = destinationUri != null, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.open_destination))
            }
            if (snapshot.failedFiles.isNotEmpty()) {
                OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.retry_failed)) }
            }
            Button(onClick = onReturn, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.return_gallery)) }
        } else {
            Text(stringResource(R.string.transfer_progress_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            LinearProgressIndicator(progress = { animatedProgress }, modifier = Modifier.fillMaxWidth())
            Text(stringResource(R.string.transfer_progress_files, (snapshot.completedFiles + 1).coerceAtMost(snapshot.totalFiles), snapshot.totalFiles))
            Text(stringResource(R.string.transfer_progress_bytes, formatBytes(snapshot.copiedBytes), formatBytes(snapshot.totalBytes)))
            if (snapshot.currentName.isNotBlank()) Text(stringResource(R.string.current_file, snapshot.currentName), maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (bytesPerSecond > 0L) {
                Text(stringResource(R.string.transfer_speed, formatBytes(bytesPerSecond)))
                if (snapshot.totalBytes > snapshot.copiedBytes) {
                    Text(stringResource(R.string.time_remaining, formatDuration((snapshot.totalBytes - snapshot.copiedBytes) / bytesPerSecond)))
                }
            }
            Text(stringResource(R.string.transfer_destination, snapshot.destinationName.ifBlank { stringResource(R.string.destination_folder) }))
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onCancel, enabled = snapshot.running, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.cancel_transfer))
            }
        }
    }
}

@Composable
private fun ResultLine(text: String) {
    Text(text, style = MaterialTheme.typography.bodyLarge)
}
