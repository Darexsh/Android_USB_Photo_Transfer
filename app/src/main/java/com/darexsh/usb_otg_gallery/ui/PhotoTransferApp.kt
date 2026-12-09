package com.darexsh.usb_otg_gallery.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.text.format.DateUtils
import android.text.format.Formatter
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.darexsh.usb_otg_gallery.R
import com.darexsh.usb_otg_gallery.data.AppTheme
import com.darexsh.usb_otg_gallery.data.DuplicateAction
import com.darexsh.usb_otg_gallery.data.PhotoAlbum
import com.darexsh.usb_otg_gallery.data.PhotoItem
import com.darexsh.usb_otg_gallery.data.PhotoSort
import com.darexsh.usb_otg_gallery.service.TransferFailureReason
import com.darexsh.usb_otg_gallery.service.TransferSnapshot
import com.darexsh.usb_otg_gallery.ui.theme.PhotoTransferTheme
import java.text.DateFormat
import java.util.Date
import kotlin.math.roundToInt

private enum class AppScreen { GALLERY, PREVIEW, TRANSFER, SETTINGS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoTransferApp(viewModel: GalleryViewModel) {
    val context = LocalContext.current
    val ui by viewModel.state.collectAsStateWithLifecycle()
    val transfer by viewModel.transferState.collectAsStateWithLifecycle()
    var hasPhotoAccess by remember { mutableStateOf(hasPhotoPermission(context)) }
    var screen by rememberSaveable { mutableStateOf(AppScreen.GALLERY) }
    var previewIndex by rememberSaveable { mutableIntStateOf(0) }
    val gridState = rememberLazyGridState()
    val visiblePhotos = remember(ui.photos, ui.activeAlbumId, ui.sort) { viewModel.visiblePhotos }

    val photoPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { hasPhotoAccess = hasPhotoPermission(context) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { viewModel.startTransfer() }
    val destinationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            val name = DocumentFile.fromTreeUri(context, uri)?.name
            viewModel.setDestination(uri, name)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) hasPhotoAccess = hasPhotoPermission(context)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(hasPhotoAccess) {
        if (hasPhotoAccess) viewModel.loadPhotos()
    }
    LaunchedEffect(ui.destinationUri) {
        val destination = ui.destinationUri ?: return@LaunchedEffect
        if (ui.destinationName == null) {
            viewModel.setDestinationName(runCatching {
                DocumentFile.fromTreeUri(context, Uri.parse(destination))?.name
            }.getOrNull())
        }
    }
    LaunchedEffect(transfer.running, transfer.finished) {
        if (transfer.running || transfer.finished) screen = AppScreen.TRANSFER
    }

    BackHandler(enabled = screen != AppScreen.GALLERY) {
        when (screen) {
            AppScreen.PREVIEW, AppScreen.SETTINGS -> screen = AppScreen.GALLERY
            AppScreen.TRANSFER -> if (!transfer.running) {
                viewModel.returnToGallery()
                screen = AppScreen.GALLERY
            }
            AppScreen.GALLERY -> Unit
        }
    }

    PhotoTransferTheme(ui.settings.theme) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when (screen) {
                                AppScreen.GALLERY -> stringResource(R.string.app_name)
                                AppScreen.PREVIEW -> stringResource(R.string.preview)
                                AppScreen.TRANSFER -> stringResource(R.string.transfer)
                                AppScreen.SETTINGS -> stringResource(R.string.settings)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        if (screen != AppScreen.GALLERY) {
                            IconButton(onClick = {
                                when (screen) {
                                    AppScreen.PREVIEW, AppScreen.SETTINGS -> screen = AppScreen.GALLERY
                                    AppScreen.TRANSFER -> if (!transfer.running) {
                                        viewModel.returnToGallery()
                                        screen = AppScreen.GALLERY
                                    }
                                    AppScreen.GALLERY -> Unit
                                }
                            }, enabled = screen != AppScreen.TRANSFER || !transfer.running) {
                                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.app_back))
                            }
                        }
                    },
                    actions = {
                        if (screen == AppScreen.GALLERY) {
                            IconButton(onClick = { screen = AppScreen.SETTINGS }) {
                                Icon(painterResource(R.drawable.ic_settings), contentDescription = stringResource(R.string.settings))
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (screen == AppScreen.GALLERY && hasPhotoAccess) {
                    SelectionBar(
                        selectedCount = ui.selectedIds.size,
                        sizeBytes = ui.photos.filter { it.id in ui.selectedIds }.sumOf(PhotoItem::sizeBytes),
                        enabled = ui.selectedIds.isNotEmpty(),
                        onTransfer = {
                            if (Build.VERSION.SDK_INT >= 33 &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            else viewModel.startTransfer()
                        }
                    )
                }
            }
        ) { padding ->
            when (screen) {
                AppScreen.GALLERY -> if (hasPhotoAccess) {
                    GalleryScreen(
                        modifier = Modifier.padding(padding),
                        ui = ui,
                        photos = visiblePhotos,
                        gridState = gridState,
                        onPhotoClick = viewModel::toggleSelected,
                        onPreview = { photo ->
                            val index = visiblePhotos.indexOfFirst { it.id == photo.id }
                            if (index >= 0) {
                                previewIndex = index
                                screen = AppScreen.PREVIEW
                            }
                        },
                        onAlbumChange = viewModel::setAlbum,
                        onSortChange = viewModel::setSort,
                        onSelectAll = viewModel::selectAllVisible,
                        onClear = viewModel::clearSelection,
                        onChooseDestination = { destinationLauncher.launch(ui.destinationUri?.let(Uri::parse)) },
                        onLoadPhotos = viewModel::loadPhotos
                    )
                } else {
                    PermissionScreen(
                        modifier = Modifier.padding(padding),
                        onRequest = { photoPermissionLauncher.launch(requiredPhotoPermissions()) },
                        onOpenSettings = {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(Uri.parse("package:${context.packageName}"))
                            )
                        }
                    )
                }
                AppScreen.PREVIEW -> PhotoPreviewScreen(
                    modifier = Modifier.padding(padding),
                    photos = visiblePhotos,
                    startIndex = previewIndex,
                    selectedIds = ui.selectedIds,
                    onToggle = viewModel::toggleSelected
                )
                AppScreen.TRANSFER -> TransferScreen(
                    modifier = Modifier.padding(padding),
                    snapshot = transfer,
                    destinationUri = ui.destinationUri,
                    onCancel = viewModel::cancelTransfer,
                    onRetry = viewModel::retryFailed,
                    onReturn = {
                        viewModel.returnToGallery()
                        screen = AppScreen.GALLERY
                    },
                    onOpenDestination = {
                        val uri = ui.destinationUri?.let(Uri::parse)
                        val opened = runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW)
                                    .setDataAndType(uri, "vnd.android.document/directory")
                                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            )
                        }.isSuccess
                        if (!opened) android.widget.Toast.makeText(context, R.string.destination_open_unavailable, android.widget.Toast.LENGTH_LONG).show()
                    }
                )
                AppScreen.SETTINGS -> SettingsScreen(
                    modifier = Modifier.padding(padding),
                    ui = ui,
                    onThemeChange = viewModel::updateTheme,
                    onSortChange = viewModel::setSort,
                    onColumnChange = viewModel::updateColumnCount,
                    onDuplicateChange = viewModel::updateDefaultDuplicateAction,
                    onRememberDestinationChange = viewModel::updateRememberDestination
                )
            }
        }
    }

    ui.pendingDuplicate?.let { pending ->
        var choice by remember(pending) { mutableStateOf(ui.settings.defaultDuplicateAction) }
        var applyToAll by remember(pending) { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = viewModel::cancelDuplicateReview,
            title = { Text(stringResource(R.string.duplicate_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.duplicate_message, pending.photo.name))
                    Text(stringResource(R.string.conflict_count, pending.conflictIndex, pending.conflictCount), style = MaterialTheme.typography.labelMedium)
                    DuplicateAction.entries.forEach { action ->
                        FilterChip(
                            selected = choice == action,
                            onClick = { choice = action },
                            label = { Text(duplicateActionLabel(action)) }
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = applyToAll, onCheckedChange = { applyToAll = it })
                        Spacer(Modifier.width(10.dp))
                        Text(stringResource(R.string.apply_to_all))
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.resolveDuplicate(choice, applyToAll) }) {
                    Text(stringResource(R.string.transfer))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelDuplicateReview) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
    ui.transferError?.let { error ->
        val message = when (error) {
            TransferUiError.DESTINATION_REQUIRED -> stringResource(R.string.destination_required)
            TransferUiError.DESTINATION_UNAVAILABLE -> stringResource(R.string.destination_unavailable)
        }
        AlertDialog(
            onDismissRequest = viewModel::clearTransferError,
            title = { Text(stringResource(R.string.destination)) },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = viewModel::clearTransferError) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

@Composable
private fun PermissionScreen(modifier: Modifier = Modifier, onRequest: () -> Unit, onOpenSettings: () -> Unit) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(painterResource(R.drawable.ic_photo_library), contentDescription = null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(20.dp))
        Text(stringResource(R.string.permission_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.permission_message), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onRequest) { Text(stringResource(R.string.grant_photo_access)) }
        TextButton(onClick = onOpenSettings) { Text(stringResource(R.string.open_settings)) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GalleryScreen(
    modifier: Modifier,
    ui: GalleryUiState,
    photos: List<PhotoItem>,
    gridState: LazyGridState,
    onPhotoClick: (PhotoItem) -> Unit,
    onPreview: (PhotoItem) -> Unit,
    onAlbumChange: (String?) -> Unit,
    onSortChange: (PhotoSort) -> Unit,
    onSelectAll: () -> Unit,
    onClear: () -> Unit,
    onChooseDestination: () -> Unit,
    onLoadPhotos: () -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        DestinationCard(ui, onChooseDestination)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumMenu(ui.albums, ui.activeAlbumId, onAlbumChange, Modifier.weight(1f))
            SortMenu(ui.sort, onSortChange)
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.selected_photos, ui.selectedIds.size), style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onSelectAll, enabled = photos.isNotEmpty()) { Text(stringResource(R.string.select_all)) }
                TextButton(onClick = onClear, enabled = ui.selectedIds.isNotEmpty()) { Text(stringResource(R.string.clear_selection)) }
            }
        }
        Text(
            stringResource(R.string.preview_hint),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (ui.loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (ui.loadError) {
            EmptyState(
                title = stringResource(R.string.load_error),
                message = stringResource(R.string.photo_access_limited),
                action = stringResource(R.string.retry),
                onAction = onLoadPhotos
            )
        } else if (photos.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.empty_gallery_title),
                message = stringResource(R.string.empty_gallery_message)
            )
        } else {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val columns = if (maxWidth >= 700.dp) maxOf(ui.settings.columns, 5) else ui.settings.columns
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    state = gridState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(photos, key = PhotoItem::id) { photo ->
                        PhotoTile(
                            photo = photo,
                            selected = photo.id in ui.selectedIds,
                            onClick = { onPhotoClick(photo) },
                            onLongClick = { onPreview(photo) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DestinationCard(ui: GalleryUiState, onChoose: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_usb_destination), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.destination), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (ui.destinationUri == null) stringResource(R.string.no_destination)
                        else stringResource(R.string.destination_selected, ui.destinationName ?: stringResource(R.string.destination_folder)),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(onClick = onChoose) { Text(stringResource(R.string.choose_destination)) }
            }
            Text(stringResource(R.string.destination_picker_hint), style = MaterialTheme.typography.bodySmall)
            if (ui.destinationUri != null) {
                Text(
                    stringResource(
                        when (ui.destinationIsRemovable) {
                            true -> R.string.destination_usb_confirmed
                            false -> R.string.destination_internal
                            null -> R.string.destination_unknown
                        }
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(stringResource(R.string.destination_capacity_unknown), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhotoTile(photo: PhotoItem, selected: Boolean, onClick: () -> Unit, onLongClick: () -> Unit) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .then(if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp)) else Modifier)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .semantics { contentDescription = photo.name }
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context).data(photo.uri).size(420).build(),
            contentDescription = photo.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (selected) {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)))
            Box(
                Modifier.align(Alignment.TopEnd).padding(7.dp).size(26.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_check), contentDescription = stringResource(R.string.deselect_photo), tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun AlbumMenu(albums: List<PhotoAlbum>, activeId: String?, onSelect: (String?) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = if (activeId == null) stringResource(R.string.all_photos)
    else albums.firstOrNull { it.id == activeId }?.name ?: stringResource(R.string.all_photos)
    Box(modifier) {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.album_filter_label, stringResource(R.string.album), selectedName), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.all_photos)) },
                onClick = { onSelect(null); expanded = false }
            )
            albums.forEach { album ->
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.album_with_count, album.name.ifBlank { stringResource(R.string.other_album) }, album.photoCount)) },
                    onClick = { onSelect(album.id); expanded = false }
                )
            }
        }
    }
}

@Composable
private fun SortMenu(sort: PhotoSort, onSelect: (PhotoSort) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text(sortLabel(sort)) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            PhotoSort.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(sortLabel(option)) },
                    onClick = { onSelect(option); expanded = false }
                )
            }
        }
    }
}

@Composable
private fun SelectionBar(selectedCount: Int, sizeBytes: Long, enabled: Boolean, onTransfer: () -> Unit) {
    Surface(shadowElevation = 6.dp, color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.selected_photos, selectedCount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(formatBytes(sizeBytes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(onClick = onTransfer, enabled = enabled, modifier = Modifier.height(48.dp)) {
                Text(stringResource(R.string.transfer_selected))
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, message: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(painterResource(R.drawable.ic_photo_library), contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium)
        if (action != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onAction) { Text(action) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhotoPreviewScreen(
    modifier: Modifier,
    photos: List<PhotoItem>,
    startIndex: Int,
    selectedIds: Set<Long>,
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

@Composable
private fun TransferScreen(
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
            LinearProgressIndicator(progress = { totalProgress }, modifier = Modifier.fillMaxWidth())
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

@Composable
private fun SettingsScreen(
    modifier: Modifier,
    ui: GalleryUiState,
    onThemeChange: (AppTheme) -> Unit,
    onSortChange: (PhotoSort) -> Unit,
    onColumnChange: (Int) -> Unit,
    onDuplicateChange: (DuplicateAction) -> Unit,
    onRememberDestinationChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "1.0"
    }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        ChoiceSetting(stringResource(R.string.theme), listOf(
            stringResource(R.string.theme_system) to AppTheme.SYSTEM,
            stringResource(R.string.theme_light) to AppTheme.LIGHT,
            stringResource(R.string.theme_dark) to AppTheme.DARK
        ), ui.settings.theme, onThemeChange)
        ChoiceSetting(stringResource(R.string.default_sort), PhotoSort.entries.map { sortLabel(it) to it }, ui.settings.defaultSort, onSortChange)
        Column {
            Text(stringResource(R.string.gallery_columns, ui.settings.columns), style = MaterialTheme.typography.titleMedium)
            Slider(value = ui.settings.columns.toFloat(), onValueChange = { onColumnChange(it.roundToInt()) }, valueRange = 2f..6f, steps = 3)
        }
        ChoiceSetting(stringResource(R.string.default_duplicate), DuplicateAction.entries.map { duplicateActionLabel(it) to it }, ui.settings.defaultDuplicateAction, onDuplicateChange)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.remember_destination), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Switch(checked = ui.settings.rememberDestination, onCheckedChange = onRememberDestinationChange)
        }
        HorizontalDivider()
        Text(stringResource(R.string.app_version, version), style = MaterialTheme.typography.bodyMedium)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.about), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.about_message), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun <T> ChoiceSetting(title: String, options: List<Pair<String, T>>, selected: T, onSelected: (T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            options.forEach { (label, value) ->
                FilterChip(selected = selected == value, onClick = { onSelected(value) }, label = { Text(label) })
            }
        }
    }
}

@Composable
private fun sortLabel(sort: PhotoSort): String = when (sort) {
    PhotoSort.NEWEST -> stringResource(R.string.sort_newest)
    PhotoSort.OLDEST -> stringResource(R.string.sort_oldest)
    PhotoSort.NAME -> stringResource(R.string.sort_name)
}

@Composable
private fun duplicateActionLabel(action: DuplicateAction): String = when (action) {
    DuplicateAction.SKIP -> stringResource(R.string.skip_existing)
    DuplicateAction.RENAME -> stringResource(R.string.rename_copy)
    DuplicateAction.REPLACE -> stringResource(R.string.replace_existing)
}

@Composable
private fun formatBytes(bytes: Long): String = Formatter.formatShortFileSize(LocalContext.current, bytes)

@Composable
private fun formatDuration(seconds: Long): String = DateUtils.formatElapsedTime(seconds)

private fun hasPhotoPermission(context: android.content.Context): Boolean = when {
    Build.VERSION.SDK_INT >= 34 ->
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) == PackageManager.PERMISSION_GRANTED
    Build.VERSION.SDK_INT >= 33 ->
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
    else -> ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
}

private fun requiredPhotoPermissions(): Array<String> = when {
    Build.VERSION.SDK_INT >= 34 -> arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
    Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
    else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}
