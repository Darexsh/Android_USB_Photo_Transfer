package com.darexsh.usb_otg_gallery.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.darexsh.usb_otg_gallery.R
import com.darexsh.usb_otg_gallery.data.PhotoAlbum
import com.darexsh.usb_otg_gallery.data.PhotoItem
import com.darexsh.usb_otg_gallery.data.PhotoSort
import com.darexsh.usb_otg_gallery.data.photoAlbumIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal enum class GalleryContentTab { PHOTOS, VIDEOS, ALBUMS }

@Composable
internal fun PermissionScreen(modifier: Modifier = Modifier, onRequest: () -> Unit, onOpenSettings: () -> Unit) {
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

internal fun Modifier.clearFocusOnTapOutside(
    searchFieldBounds: Rect?,
    focusManager: FocusManager
): Modifier = pointerInput(searchFieldBounds, focusManager) {
    if (searchFieldBounds == null) return@pointerInput

    val touchSlop = viewConfiguration.touchSlop
    awaitPointerEventScope {
        var downPosition: Offset? = null
        var movedBeyondSlop = false
        var multiplePointers = false

        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Final)
            if (downPosition == null) {
                val down = event.changes.firstOrNull { it.pressed && !it.previousPressed }
                if (down != null) {
                    downPosition = down.position
                    movedBeyondSlop = false
                    multiplePointers = event.changes.count { it.pressed } > 1
                }
            }

            val start = downPosition ?: continue
            if (event.changes.count { it.pressed } > 1) multiplePointers = true
            event.changes.filter { it.pressed }.forEach { change ->
                if ((change.position - start).getDistance() > touchSlop) movedBeyondSlop = true
            }

            val up = event.changes.firstOrNull { !it.pressed && it.previousPressed }
            if (up != null) {
                if ((up.position - start).getDistance() > touchSlop) movedBeyondSlop = true
                if (!movedBeyondSlop && !multiplePointers && !searchFieldBounds.contains(start)) {
                    focusManager.clearFocus()
                }
                downPosition = null
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun GalleryScreen(
    modifier: Modifier,
    ui: GalleryUiState,
    photos: List<PhotoItem>,
    libraryPhotos: List<PhotoItem>,
    albums: List<PhotoAlbum>,
    loading: Boolean,
    loadError: Boolean,
    gridState: LazyGridState,
    galleryIsUsb: Boolean,
    contentTab: GalleryContentTab,
    onContentTabChange: (GalleryContentTab) -> Unit,
    videoPermissionMissing: Boolean,
    onRequestVideoAccess: () -> Unit,
    onChooseOtherDestination: () -> Unit,
    onSearchBoundsChanged: (Rect?) -> Unit,
    onPhotoClick: (PhotoItem) -> Unit,
    onPreview: (PhotoItem) -> Unit,
    onAlbumChange: (String?) -> Unit,
    onSortChange: (PhotoSort) -> Unit,
    onSelectAll: (List<PhotoItem>) -> Unit,
    onClear: () -> Unit,
    onChooseDestination: () -> Unit,
    onLoadPhotos: () -> Unit
) {
    var searchText by rememberSaveable { mutableStateOf("") }
    val tabPhotos = remember(photos, contentTab) {
        when (contentTab) {
            GalleryContentTab.PHOTOS -> photos.filterNot(PhotoItem::isVideo)
            GalleryContentTab.VIDEOS -> photos.filter(PhotoItem::isVideo)
            GalleryContentTab.ALBUMS -> emptyList()
        }
    }
    val tabLibraryPhotos = remember(libraryPhotos, contentTab) {
        when (contentTab) {
            GalleryContentTab.PHOTOS -> libraryPhotos.filterNot(PhotoItem::isVideo)
            GalleryContentTab.VIDEOS -> libraryPhotos.filter(PhotoItem::isVideo)
            GalleryContentTab.ALBUMS -> emptyList()
        }
    }
    val matchingPhotos = remember(tabPhotos, tabLibraryPhotos, searchText, ui.sort) {
        if (searchText.isBlank()) tabPhotos else {
            val query = searchText.trim()
            val results = (
                tabPhotos.filter { it.name.contains(query, ignoreCase = true) } +
                    tabLibraryPhotos.filter { it.albumName.contains(query, ignoreCase = true) }
                ).distinctBy(PhotoItem::uri)
            when (ui.sort) {
                PhotoSort.NEWEST -> results.sortedByDescending(PhotoItem::dateEpochMillis)
                PhotoSort.OLDEST -> results.sortedBy(PhotoItem::dateEpochMillis)
                PhotoSort.NAME -> results.sortedBy { it.name.lowercase() }
            }
        }
    }
    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (galleryIsUsb && ui.destinationUri == null) {
            UsbDestinationScreen(ui, onChooseDestination)
        } else {
            GallerySearchField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .onGloballyPositioned { coordinates ->
                        onSearchBoundsChanged(coordinates.boundsInRoot())
                    }
            )
            GalleryTabs(contentTab, onContentTabChange)
            if (videoPermissionMissing) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.video_access_notice),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = onRequestVideoAccess, modifier = Modifier.height(44.dp)) {
                            Text(stringResource(R.string.video_access_action), maxLines = 1)
                        }
                    }
                }
            }
            when {
                loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                loadError -> EmptyState(
                    title = stringResource(if (galleryIsUsb) R.string.usb_gallery_load_error else R.string.load_error),
                    message = stringResource(if (galleryIsUsb) R.string.usb_gallery_unavailable else R.string.photo_access_limited),
                    action = stringResource(R.string.retry),
                    onAction = onLoadPhotos,
                    secondaryAction = if (galleryIsUsb) stringResource(R.string.choose_other_folder) else null,
                    onSecondaryAction = if (galleryIsUsb) onChooseOtherDestination else null
                )
                else -> AnimatedContent(
                    targetState = contentTab,
                    modifier = Modifier.weight(1f),
                    transitionSpec = {
                        if (targetState.ordinal > initialState.ordinal) {
                            (fadeIn(tween(160)) + slideInHorizontally(tween(180)) { it / 16 }) togetherWith
                                (fadeOut(tween(100)) + slideOutHorizontally(tween(140)) { -it / 24 })
                        } else {
                            (fadeIn(tween(160)) + slideInHorizontally(tween(180)) { -it / 16 }) togetherWith
                                (fadeOut(tween(100)) + slideOutHorizontally(tween(140)) { it / 24 })
                        }
                    },
                    label = "gallery-content"
                ) { selectedTab ->
                    if (selectedTab == GalleryContentTab.ALBUMS) {
                        AlbumGallery(
                            albums = albums.filter { it.name.contains(searchText, ignoreCase = true) },
                            photos = libraryPhotos,
                            onAlbumClick = { album ->
                                onAlbumChange(album.id)
                                val albumPhotos = if (album.id == null) libraryPhotos else libraryPhotos.filter {
                                    photoAlbumIdentity(it.albumId, it.albumName) == album.id
                                }
                                onContentTabChange(
                                    if (albumPhotos.any { !it.isVideo }) GalleryContentTab.PHOTOS else GalleryContentTab.VIDEOS
                                )
                            }
                        )
                    } else {
                        Column(Modifier.fillMaxSize()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest
                            ) {
                                Column(
                                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalArrangement = Arrangement.spacedBy(0.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().height(48.dp).padding(start = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            stringResource(
                                                R.string.selected_photos,
                                                if (galleryIsUsb) ui.usbSelectedIds.size else ui.selectedIds.size
                                            ),
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        SortMenu(ui.sort, onSortChange)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        TextButton(
                                            onClick = { onSelectAll(matchingPhotos) },
                                            enabled = matchingPhotos.isNotEmpty(),
                                            modifier = Modifier.weight(1f).height(44.dp),
                                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                                        ) {
                                            Text(stringResource(R.string.select_all), maxLines = 1)
                                        }
                                        TextButton(
                                            onClick = onClear,
                                            enabled = if (galleryIsUsb) ui.usbSelectedIds.isNotEmpty() else ui.selectedIds.isNotEmpty(),
                                            modifier = Modifier.weight(1f).height(44.dp),
                                            colors = ButtonDefaults.textButtonColors(
                                                contentColor = MaterialTheme.colorScheme.onSurface,
                                                disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                            )
                                        ) {
                                            Text(stringResource(R.string.clear_selection), maxLines = 1)
                                        }
                                    }
                                    if (galleryIsUsb) {
                                            val destinationName = ui.destinationName?.takeIf(String::isNotBlank)
                                                ?: stringResource(R.string.destination_folder)
                                            val destinationPath = remember(ui.destinationUri, destinationName) {
                                                externalStoragePath(ui.destinationUri) ?: destinationName
                                            }
                                            val mediaDestinationPath = when (selectedTab) {
                                                GalleryContentTab.PHOTOS -> "$destinationPath/${ui.destinationPhotosFolder ?: "Photos"}"
                                                GalleryContentTab.VIDEOS -> "$destinationPath/${ui.destinationVideosFolder ?: "Videos"}"
                                                GalleryContentTab.ALBUMS -> destinationPath
                                            }
                                            val destinationDescription = stringResource(
                                                R.string.destination_selected,
                                                mediaDestinationPath
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(
                                                    modifier = Modifier.weight(1f).semantics {
                                                        contentDescription = destinationDescription
                                                    },
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        mediaDestinationPath,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    if (ui.destinationFoldersLoading) {
                                                        Text(
                                                            stringResource(R.string.destination_folders_creating),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    } else if (ui.destinationFoldersError) {
                                                        Text(
                                                            stringResource(R.string.destination_folders_error),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.error
                                                        )
                                                    }
                                                }
                                                TextButton(
                                                    onClick = onChooseDestination,
                                                    modifier = Modifier.height(48.dp)
                                                ) {
                                                    Text(stringResource(R.string.change_folder), maxLines = 1)
                                                }
                                            }
                                    }
                                }
                            }
                            when {
                                matchingPhotos.isEmpty() && galleryIsUsb -> Box(Modifier.weight(1f).fillMaxWidth()) {
                                    EmptyState(
                                        title = stringResource(R.string.empty_usb_gallery_title),
                                        message = stringResource(R.string.empty_usb_gallery_message),
                                        action = stringResource(R.string.choose_destination),
                                        onAction = onChooseDestination
                                    )
                                }
                                matchingPhotos.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth()) {
                                    EmptyState(title = stringResource(R.string.empty_gallery_title), message = stringResource(R.string.empty_gallery_message))
                                }
                                else -> BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                                    val columns = if (maxWidth >= 700.dp) maxOf(ui.settings.columns, 5) else ui.settings.columns
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(columns),
                                        state = gridState,
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        items(matchingPhotos, key = PhotoItem::uri) { photo ->
                                            PhotoTile(
                                                photo = photo,
                                                selected = if (galleryIsUsb) photo.id in ui.usbSelectedIds else photo.id in ui.selectedIds,
                                                onClick = { onPhotoClick(photo) },
                                                onLongClick = { onPreview(photo) }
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
        }
    }
