package com.darexsh.usb_otg_gallery.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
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

@Composable
internal fun GalleryTopBar(title: String, onSettings: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(64.dp).padding(start = 20.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 28.sp),
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            IconButton(onClick = onSettings, modifier = Modifier.size(48.dp)) {
                Icon(painterResource(R.drawable.ic_settings), contentDescription = stringResource(R.string.settings), tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
internal fun GallerySearchField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_search), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(16.dp))
            Box(Modifier.fillMaxWidth()) {
                if (value.isEmpty()) Text(stringResource(R.string.search_photos_albums), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
internal fun GalleryTabs(selectedTab: GalleryContentTab, onSelect: (GalleryContentTab) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GalleryTab(
            stringResource(R.string.photos_tab),
            selected = selectedTab == GalleryContentTab.PHOTOS,
            onClick = { onSelect(GalleryContentTab.PHOTOS) },
            modifier = Modifier.weight(1f)
        )
        GalleryTab(
            stringResource(R.string.videos_tab),
            selected = selectedTab == GalleryContentTab.VIDEOS,
            onClick = { onSelect(GalleryContentTab.VIDEOS) },
            modifier = Modifier.weight(1f)
        )
        GalleryTab(
            stringResource(R.string.albums_tab),
            selected = selectedTab == GalleryContentTab.ALBUMS,
            onClick = { onSelect(GalleryContentTab.ALBUMS) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun GalleryTab(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val selectedColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(180),
        label = "gallery-tab-color"
    )
    val indicatorColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(180),
        label = "gallery-tab-indicator"
    )
    Column(
        modifier = modifier.fillMaxHeight().selectable(selected = selected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            label,
            modifier = Modifier.padding(bottom = 8.dp),
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
            color = selectedColor,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
        Box(Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)).background(indicatorColor))
    }
}

@Composable
internal fun UsbDestinationScreen(ui: GalleryUiState, onChooseDestination: () -> Unit) {
    Box(Modifier.fillMaxSize().padding(horizontal = 28.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (ui.destinationUri == null) {
                AnimatedUsbIllustration()
            } else {
                Icon(
                    painterResource(R.drawable.ic_usb_destination),
                    contentDescription = null,
                    modifier = Modifier.size(76.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
            if (ui.destinationUri == null) {
                Text(stringResource(R.string.usb_connect_hint), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Text(stringResource(R.string.destination_picker_hint), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            } else {
                Text(
                    stringResource(R.string.destination_selected, ui.destinationName ?: stringResource(R.string.destination_folder)),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Text(
                    stringResource(when (ui.destinationIsRemovable) {
                        true -> R.string.destination_usb_confirmed
                        false -> R.string.destination_internal
                        null -> R.string.destination_unknown
                    }),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
            Button(onClick = onChooseDestination, modifier = Modifier.padding(top = 4.dp)) {
                Text(stringResource(R.string.choose_destination))
            }
        }
    }
}

@Composable
private fun AnimatedUsbIllustration() {
    val transition = rememberInfiniteTransition(label = "usb-connect-animation")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1_700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "usb-connect-pulse"
    )
    val floatOffset by transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1_900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "usb-connect-float"
    )
    val accent = MaterialTheme.colorScheme.primary

    Box(Modifier.size(108.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(82.dp)
                .background(accent.copy(alpha = 0.07f + pulse * 0.05f), CircleShape)
        )
        Box(
            Modifier
                .size(82.dp)
                .graphicsLayer {
                    val scale = 0.94f + pulse * 0.12f
                    scaleX = scale
                    scaleY = scale
                }
                .border(
                    width = 2.dp,
                    color = accent.copy(alpha = 0.08f + (1f - pulse) * 0.16f),
                    shape = CircleShape
                )
        )
        Icon(
            painterResource(R.drawable.ic_usb_destination),
            contentDescription = null,
            modifier = Modifier.size(76.dp).graphicsLayer { translationY = floatOffset.dp.toPx() },
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.66f)
        )
    }
}

@Composable
internal fun AlbumGallery(albums: List<PhotoAlbum>, photos: List<PhotoItem>, onAlbumClick: (PhotoAlbum) -> Unit) {
    val allPhotosAlbum = PhotoAlbum(null, stringResource(R.string.all_photos), photos.size)
    val displayedAlbums = listOf(allPhotosAlbum) + albums
    if (displayedAlbums.size == 1 && photos.isEmpty()) {
        EmptyState(stringResource(R.string.no_albums_title), stringResource(R.string.empty_gallery_message))
    } else {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(156.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(displayedAlbums, key = { album ->
                album.id?.let { id -> "folder:${id.length}:$id:${album.name.length}:${album.name}" }
                    ?: "all:${album.name.length}:${album.name}"
            }) { album ->
                val cover = album.id?.let { id -> photos.firstOrNull { photoAlbumIdentity(it.albumId, it.albumName) == id } }
                AlbumTile(album, cover, onClick = { onAlbumClick(album) })
            }
        }
    }
}

@Composable
private fun MediaThumbnail(photo: PhotoItem, modifier: Modifier) {
    val context = LocalContext.current
    if (!photo.isVideo) {
        AsyncImage(
            model = ImageRequest.Builder(context).data(photo.uri).size(420).build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        return
    }

    var frame by remember(photo.uri) {
        mutableStateOf(cachedVideoThumbnail(photo.uri)?.asImageBitmap())
    }
    LaunchedEffect(photo.uri, context) {
        if (frame == null) {
            frame = withContext(Dispatchers.IO) {
                loadVideoThumbnail(context, photo.uri)?.asImageBitmap()
            }
        }
    }

    Box(modifier) {
        if (frame != null) {
            Image(bitmap = frame!!, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Box(
                Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_video_play), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(36.dp))
            }
        }
        Box(
            Modifier.align(Alignment.BottomEnd).padding(6.dp).size(28.dp).background(Color.Black.copy(alpha = 0.72f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(R.drawable.ic_video_play), contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
        }
    }
}

@Composable
private fun AlbumTile(album: PhotoAlbum, cover: PhotoItem?, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp)).combinedClickable(onClick = onClick)) {
        if (cover != null) {
            MediaThumbnail(cover, Modifier.fillMaxSize())
        } else {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLow), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_photo_library), contentDescription = null, modifier = Modifier.size(42.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().background(Color.Black.copy(alpha = 0.58f)).padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(album.name, color = Color.White, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(stringResource(R.string.photo_count, album.mediaCount), color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun PhotoTile(photo: PhotoItem, selected: Boolean, onClick: () -> Unit, onLongClick: () -> Unit) {
    val context = LocalContext.current
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 2.dp else 0.dp,
        animationSpec = tween(160),
        label = "photo-selection-border"
    )
    val selectionOverlayAlpha by animateFloatAsState(
        targetValue = if (selected) 0.22f else 0f,
        animationSpec = tween(180),
        label = "photo-selection-overlay"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .border(borderWidth, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .semantics {
                contentDescription = if (photo.isVideo) context.getString(R.string.video_tile_description, photo.name) else photo.name
            }
    ) {
        MediaThumbnail(photo, Modifier.fillMaxSize())
        if (selectionOverlayAlpha > 0f) {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primary.copy(alpha = selectionOverlayAlpha)))
        }
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.72f, animationSpec = tween(160, easing = FastOutSlowInEasing)),
            exit = fadeOut(tween(100)) + scaleOut(targetScale = 0.72f, animationSpec = tween(120)),
            modifier = Modifier.align(Alignment.TopEnd).padding(7.dp)
        ) {
            Box(
                Modifier.size(26.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_check), contentDescription = stringResource(R.string.deselect_photo), tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
internal fun SortMenu(sort: PhotoSort, onSelect: (PhotoSort) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val sortDescription = "${stringResource(R.string.sort_by)}: ${sortLabel(sort)}"
    Box {
        TextButton(
            onClick = { expanded = true },
            modifier = Modifier.height(48.dp).semantics { contentDescription = sortDescription },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
        ) {
            Text(stringResource(R.string.sort_label), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.width(6.dp))
            Icon(painterResource(R.drawable.ic_sort), contentDescription = null, modifier = Modifier.size(20.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            PhotoSort.entries.forEach { option ->
                val isSelected = option == sort
                DropdownMenuItem(
                    text = {
                        Text(
                            sortLabel(option),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    onClick = { onSelect(option); expanded = false },
                    modifier = Modifier.semantics { selected = isSelected },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else null
                )
            }
        }
    }
}

@Composable
internal fun GalleryBottomBar(
    galleryIsUsb: Boolean,
    selectedCount: Int,
    sizeBytes: Long,
    enabled: Boolean,
    deleting: Boolean,
    onUsb: () -> Unit,
    onInternal: () -> Unit,
    onDelete: () -> Unit,
    onTransfer: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).navigationBarsPadding()
    ) {
        AnimatedVisibility(
            visible = selectedCount > 0,
            enter = expandVertically(expandFrom = Alignment.Top, animationSpec = tween(180)) +
                fadeIn(tween(150)) + slideInVertically(tween(180)) { -it / 5 },
            exit = shrinkVertically(shrinkTowards = Alignment.Top, animationSpec = tween(140)) +
                fadeOut(tween(100)) + slideOutVertically(tween(120)) { -it / 5 }
        ) {
            Surface(shadowElevation = 4.dp, color = MaterialTheme.colorScheme.surface) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.selected_photos, selectedCount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(formatBytes(sizeBytes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onDelete,
                            enabled = enabled && !deleting,
                            modifier = Modifier.weight(0.9f).heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD32F2F),
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                stringResource(if (deleting) R.string.deleting else R.string.delete_selected),
                                maxLines = 2,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                        Button(
                            onClick = onTransfer,
                            enabled = enabled && !deleting,
                            modifier = Modifier.weight(1.35f).heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                stringResource(if (galleryIsUsb) R.string.copy_to_smartphone else R.string.transfer_selected),
                                maxLines = 2,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(68.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            shape = CircleShape
        ) {
            Row(Modifier.fillMaxSize().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                StorageOption(
                    label = stringResource(R.string.usb_tab),
                    icon = R.drawable.ic_usb_destination,
                    selected = galleryIsUsb,
                    onClick = onUsb,
                    modifier = Modifier.weight(1f)
                )
                StorageOption(
                    label = stringResource(R.string.internal_storage),
                    icon = R.drawable.ic_phone_android,
                    selected = !galleryIsUsb,
                    onClick = onInternal,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
internal fun StorageOption(
    label: String,
    icon: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val textColor by animateColorAsState(
        targetValue = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
        animationSpec = tween(180),
        label = "storage-tab-label"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.onSurfaceVariant,
        animationSpec = tween(180),
        label = "storage-tab-icon"
    )
    Row(
        modifier = modifier
            .fillMaxHeight()
            .padding(2.dp)
            .clip(CircleShape)
            .background(if (selected) colors.primaryContainer else Color.Transparent)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(22.dp), tint = iconTint)
        Spacer(Modifier.width(8.dp))
        Text(
            label,
            color = textColor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun EmptyState(
    title: String,
    message: String,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryAction: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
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
        if (secondaryAction != null && onSecondaryAction != null) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onSecondaryAction) { Text(secondaryAction) }
        }
    }
}
