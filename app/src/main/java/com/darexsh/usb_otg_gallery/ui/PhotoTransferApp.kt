package com.darexsh.usb_otg_gallery.ui

import android.app.Activity
import android.Manifest
import android.app.RecoverableSecurityException
import android.content.ContentResolver
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.Settings
import android.os.storage.StorageManager
import android.os.storage.StorageVolume
import android.util.LruCache
import android.util.Size
import android.text.format.DateUtils
import android.text.format.Formatter
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.darexsh.usb_otg_gallery.R
import com.darexsh.usb_otg_gallery.data.AppLanguage
import com.darexsh.usb_otg_gallery.data.AppTheme
import com.darexsh.usb_otg_gallery.data.DuplicateAction
import com.darexsh.usb_otg_gallery.data.PhotoAlbum
import com.darexsh.usb_otg_gallery.data.PhotoItem
import com.darexsh.usb_otg_gallery.data.PhotoSort
import com.darexsh.usb_otg_gallery.data.photoAlbumIdentity
import com.darexsh.usb_otg_gallery.service.TransferFailureReason
import com.darexsh.usb_otg_gallery.service.TransferSnapshot
import com.darexsh.usb_otg_gallery.ui.theme.PhotoTransferTheme
import java.text.DateFormat
import java.util.Date
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class AppScreen { GALLERY, PREVIEW, TRANSFER, SETTINGS }
private enum class GalleryContentTab { PHOTOS, VIDEOS, ALBUMS }
private const val USB_AVAILABILITY_CHECK_INTERVAL_MS = 2_000L
private const val MEDIASTORE_DELETE_BATCH_SIZE = 2_000

private val AboutAccentBlue = Color(0xFF2D7FF9)
private val videoThumbnailCache = object : LruCache<String, Bitmap>(12 * 1024) {
    override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoTransferApp(viewModel: GalleryViewModel) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val ui by viewModel.state.collectAsStateWithLifecycle()
    val transfer by viewModel.transferState.collectAsStateWithLifecycle()
    var hasMediaAccess by remember { mutableStateOf(hasMediaPermission(context)) }
    var mediaPermissionsRevision by remember { mutableIntStateOf(0) }
    var screen by rememberSaveable { mutableStateOf(AppScreen.GALLERY) }
    var showAboutDialog by rememberSaveable { mutableStateOf(false) }
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }
    var showLicenseDialog by rememberSaveable { mutableStateOf(false) }
    var galleryIsUsb by rememberSaveable { mutableStateOf(false) }
    var searchFieldBounds by remember { mutableStateOf<Rect?>(null) }
    var galleryContentTab by rememberSaveable { mutableStateOf(GalleryContentTab.PHOTOS) }
    var phoneDestinationPickerPendingPermission by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var deleteFromUsb by remember { mutableStateOf(false) }
    var pendingDeleteItems by remember { mutableStateOf<List<PhotoItem>>(emptyList()) }
    var deleteInProgress by remember { mutableStateOf(false) }
    var deleteConsentResult by remember { mutableStateOf<CompletableDeferred<Boolean>?>(null) }
    var previewFromUsb by rememberSaveable { mutableStateOf(false) }
    var previewIndex by rememberSaveable { mutableIntStateOf(0) }
    val coroutineScope = rememberCoroutineScope()
    val internalGridState = rememberLazyGridState()
    val usbGridState = rememberLazyGridState()
    val visiblePhotos = remember(ui.photos, ui.activeAlbumId, ui.sort) { viewModel.visiblePhotos }
    val visibleUsbPhotos = remember(ui.usbPhotos, ui.usbActiveAlbumId, ui.sort) { viewModel.visibleUsbPhotos }
    val previewablePhotos = remember(visiblePhotos) { visiblePhotos.filterNot(PhotoItem::isVideo) }
    val previewableUsbPhotos = remember(visibleUsbPhotos) { visibleUsbPhotos.filterNot(PhotoItem::isVideo) }
    val videoPermissionMissing = remember(mediaPermissionsRevision) {
        Build.VERSION.SDK_INT >= 33 && !hasVideoPermission(context)
    }

    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        hasMediaAccess = hasMediaPermission(context)
        mediaPermissionsRevision++
    }
    val smartphoneDestinationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            viewModel.startUsbTransferToPhone(uri)
        }
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        if (phoneDestinationPickerPendingPermission) {
            phoneDestinationPickerPendingPermission = false
            smartphoneDestinationLauncher.launch(phoneStorageInitialUri())
        } else viewModel.startTransfer()
    }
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
            if (galleryIsUsb) viewModel.loadUsbPhotos()
        }
    }
    val deleteConsentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        deleteConsentResult?.complete(result.resultCode == Activity.RESULT_OK)
        deleteConsentResult = null
    }

    suspend fun requestDeleteConsent(intentSender: IntentSender): Boolean {
        val result = CompletableDeferred<Boolean>()
        deleteConsentResult = result
        return try {
            deleteConsentLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
            result.await()
        } catch (_: Exception) {
            false
        } finally {
            if (deleteConsentResult === result) deleteConsentResult = null
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, galleryIsUsb) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasMediaAccess = hasMediaPermission(context)
                mediaPermissionsRevision++
                if (galleryIsUsb) viewModel.loadUsbPhotos()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val mediaContentObserver = remember(viewModel) {
        object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                viewModel.requestMediaRefresh()
            }
        }
    }
    DisposableEffect(lifecycleOwner, hasMediaAccess, mediaContentObserver) {
        if (!hasMediaAccess) {
            onDispose {}
        } else {
            val resolver = context.contentResolver
            val mediaUris = listOf(
                MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL),
                MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            )
            var registered = false
            fun registerObservers() {
                if (registered) return
                mediaUris.forEach { uri ->
                    runCatching { resolver.registerContentObserver(uri, true, mediaContentObserver) }
                }
                registered = true
            }
            fun unregisterObservers() {
                if (!registered) return
                runCatching { resolver.unregisterContentObserver(mediaContentObserver) }
                registered = false
            }
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> registerObservers()
                    Lifecycle.Event.ON_PAUSE -> unregisterObservers()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) registerObservers()
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                unregisterObservers()
            }
        }
    }
    val shouldMonitorUsb = galleryIsUsb && screen == AppScreen.GALLERY && ui.destinationUri != null
    DisposableEffect(lifecycleOwner, shouldMonitorUsb, ui.destinationUri, viewModel) {
        if (!shouldMonitorUsb || ui.destinationUri == null) {
            onDispose {}
        } else {
            val resolver = context.contentResolver
            val treeUri = Uri.parse(ui.destinationUri)
            val rootDocumentUri = runCatching {
                DocumentsContract.buildDocumentUriUsingTree(
                    treeUri,
                    DocumentsContract.getTreeDocumentId(treeUri)
                )
            }.getOrNull()
            val usbContentObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean, uri: Uri?) {
                    viewModel.requestUsbRefresh()
                }
            }
            val storageManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.getSystemService(StorageManager::class.java)
            } else null
            val storageVolumeCallback = if (storageManager != null) {
                object : StorageManager.StorageVolumeCallback() {
                    override fun onStateChanged(volume: StorageVolume) {
                        if (volume.isRemovable) viewModel.checkUsbAvailability(forceRefresh = true)
                    }
                }
            } else null
            val handler = Handler(Looper.getMainLooper())
            val availabilityPoll = object : Runnable {
                override fun run() {
                    viewModel.checkUsbAvailability()
                    handler.postDelayed(this, USB_AVAILABILITY_CHECK_INTERVAL_MS)
                }
            }
            var monitoring = false
            var usbObserverRegistered = false
            var volumeCallbackRegistered = false
            fun startMonitoring() {
                if (monitoring) return
                monitoring = true
                rootDocumentUri?.let { documentUri ->
                    usbObserverRegistered = runCatching {
                        resolver.registerContentObserver(documentUri, true, usbContentObserver)
                    }.isSuccess
                }
                if (storageManager != null && storageVolumeCallback != null) {
                    volumeCallbackRegistered = runCatching {
                        storageManager.registerStorageVolumeCallback(context.mainExecutor, storageVolumeCallback)
                    }.isSuccess
                }
                handler.post(availabilityPoll)
            }
            fun stopMonitoring() {
                if (!monitoring) return
                handler.removeCallbacks(availabilityPoll)
                if (usbObserverRegistered) runCatching { resolver.unregisterContentObserver(usbContentObserver) }
                if (volumeCallbackRegistered && storageManager != null && storageVolumeCallback != null) {
                    runCatching { storageManager.unregisterStorageVolumeCallback(storageVolumeCallback) }
                }
                usbObserverRegistered = false
                volumeCallbackRegistered = false
                monitoring = false
            }
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> startMonitoring()
                    Lifecycle.Event.ON_PAUSE -> stopMonitoring()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) startMonitoring()
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                stopMonitoring()
            }
        }
    }
    LaunchedEffect(hasMediaAccess, mediaPermissionsRevision) {
        if (hasMediaAccess) {
            while (viewModel.state.value.loading) delay(50)
            viewModel.loadPhotos()
        }
    }
    LaunchedEffect(galleryIsUsb, ui.destinationUri) {
        if (galleryIsUsb) viewModel.loadUsbPhotos()
    }
    LaunchedEffect(galleryIsUsb, ui.destinationUri, ui.destinationPhotosFolder, ui.destinationVideosFolder) {
        if (galleryIsUsb && ui.destinationUri != null &&
            ui.destinationPhotosFolder != null && ui.destinationVideosFolder != null
        ) {
            viewModel.requestUsbRefresh()
        }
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
    LaunchedEffect(
        transfer.finished,
        transfer.cancelled,
        transfer.successfulFiles,
        galleryIsUsb
    ) {
        if (transfer.finished) {
            if (galleryIsUsb) viewModel.loadUsbPhotos()
            else if (!transfer.cancelled && transfer.successfulFiles > 0) viewModel.clearSelection()
        }
    }

    fun previewOrPlay(photo: PhotoItem) {
        if (photo.isVideo) {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW)
                        .setDataAndType(Uri.parse(photo.uri), photo.mimeType ?: "video/*")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                )
            }.onFailure {
                Toast.makeText(context, R.string.video_open_unavailable, Toast.LENGTH_SHORT).show()
            }
            return
        }
        val candidates = if (galleryIsUsb) previewableUsbPhotos else previewablePhotos
        val index = candidates.indexOfFirst { it.id == photo.id }
        if (index >= 0) {
            previewFromUsb = galleryIsUsb
            previewIndex = index
            screen = AppScreen.PREVIEW
        }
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
            modifier = Modifier.fillMaxSize().clearFocusOnTapOutside(searchFieldBounds, focusManager),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (screen == AppScreen.GALLERY) {
                    GalleryTopBar(
                        title = stringResource(if (galleryIsUsb) R.string.usb_tab else R.string.internal_storage),
                        onSettings = { screen = AppScreen.SETTINGS }
                    )
                } else {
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
                        },
                        actions = {
                            if (screen == AppScreen.SETTINGS) {
                                AboutInfoAction(onClick = { showAboutDialog = true })
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (screen == AppScreen.GALLERY && hasMediaAccess) {
                    GalleryBottomBar(
                        galleryIsUsb = galleryIsUsb,
                        selectedCount = if (galleryIsUsb) ui.usbSelectedIds.size else ui.selectedIds.size,
                        sizeBytes = if (galleryIsUsb) {
                            ui.usbPhotos.filter { it.id in ui.usbSelectedIds }.sumOf(PhotoItem::sizeBytes)
                        } else {
                            ui.photos.filter { it.id in ui.selectedIds }.sumOf(PhotoItem::sizeBytes)
                        },
                        enabled = if (galleryIsUsb) ui.usbSelectedIds.isNotEmpty() else ui.selectedIds.isNotEmpty(),
                        deleting = deleteInProgress,
                        onUsb = { galleryIsUsb = true },
                        onInternal = { galleryIsUsb = false },
                        onDelete = {
                            deleteFromUsb = galleryIsUsb
                            pendingDeleteItems = if (galleryIsUsb) {
                                ui.usbPhotos.filter { it.id in ui.usbSelectedIds }
                            } else {
                                ui.photos.filter { it.id in ui.selectedIds }
                            }
                            showDeleteConfirmation = pendingDeleteItems.isNotEmpty()
                        },
                        onTransfer = {
                            val needsNotificationPermission = Build.VERSION.SDK_INT >= 33 &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            if (galleryIsUsb) {
                                if (needsNotificationPermission) {
                                    phoneDestinationPickerPendingPermission = true
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else smartphoneDestinationLauncher.launch(phoneStorageInitialUri())
                            } else if (needsNotificationPermission) {
                                phoneDestinationPickerPendingPermission = false
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else viewModel.startTransfer()
                        }
                    )
                }
            }
        ) { padding ->
            AnimatedContent(
                targetState = screen,
                modifier = Modifier.padding(padding),
                transitionSpec = {
                    (fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 28 }) togetherWith
                        (fadeOut(tween(120)) + slideOutVertically(tween(140)) { -it / 36 })
                },
                label = "app-screen"
            ) { visibleScreen ->
                when (visibleScreen) {
                    AppScreen.GALLERY -> if (hasMediaAccess) {
                        GalleryScreen(
                            modifier = Modifier.fillMaxSize(),
                            ui = ui,
                            photos = if (galleryIsUsb) visibleUsbPhotos else visiblePhotos,
                            libraryPhotos = if (galleryIsUsb) ui.usbPhotos else ui.photos,
                            albums = if (galleryIsUsb) ui.usbAlbums else ui.albums,
                            loading = if (galleryIsUsb) ui.usbLoading else ui.loading,
                            loadError = if (galleryIsUsb) ui.usbLoadError else ui.loadError,
                            gridState = if (galleryIsUsb) usbGridState else internalGridState,
                            galleryIsUsb = galleryIsUsb,
                            contentTab = galleryContentTab,
                            onContentTabChange = { galleryContentTab = it },
                            videoPermissionMissing = !galleryIsUsb && videoPermissionMissing,
                            onRequestVideoAccess = { mediaPermissionLauncher.launch(requiredVideoPermissions()) },
                            onChooseOtherDestination = { destinationLauncher.launch(null) },
                            onSearchBoundsChanged = { bounds ->
                                if (searchFieldBounds != bounds) searchFieldBounds = bounds
                            },
                            onPhotoClick = { photo ->
                                if (galleryIsUsb) {
                                    viewModel.toggleUsbSelected(photo)
                                } else viewModel.toggleSelected(photo)
                            },
                            onPreview = ::previewOrPlay,
                            onAlbumChange = { id -> if (galleryIsUsb) viewModel.setUsbAlbum(id) else viewModel.setAlbum(id) },
                            onSortChange = viewModel::setSort,
                            onSelectAll = if (galleryIsUsb) viewModel::selectAllUsbVisible else viewModel::selectAllVisible,
                            onClear = if (galleryIsUsb) viewModel::clearUsbSelection else viewModel::clearSelection,
                            onChooseDestination = { destinationLauncher.launch(ui.destinationUri?.let(Uri::parse)) },
                            onLoadPhotos = if (galleryIsUsb) viewModel::loadUsbPhotos else viewModel::loadPhotos
                        )
                    } else {
                        PermissionScreen(
                            modifier = Modifier.fillMaxSize(),
                            onRequest = { mediaPermissionLauncher.launch(requiredMediaPermissions()) },
                            onOpenSettings = {
                                context.startActivity(
                                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(Uri.parse("package:${context.packageName}"))
                                )
                            }
                        )
                    }
                    AppScreen.PREVIEW -> PhotoPreviewScreen(
                        modifier = Modifier.fillMaxSize(),
                        photos = if (previewFromUsb) previewableUsbPhotos else previewablePhotos,
                        startIndex = previewIndex,
                        selectedIds = ui.selectedIds,
                        selectable = !previewFromUsb,
                        onToggle = viewModel::toggleSelected
                    )
                    AppScreen.TRANSFER -> TransferScreen(
                        modifier = Modifier.fillMaxSize(),
                        snapshot = transfer,
                        destinationUri = transfer.destinationUri ?: ui.destinationUri,
                        onCancel = viewModel::cancelTransfer,
                        onRetry = viewModel::retryFailed,
                        onReturn = {
                            viewModel.returnToGallery()
                            screen = AppScreen.GALLERY
                        },
                        onOpenDestination = {
                            val opened = runCatching {
                                val treeUri = (transfer.destinationUri ?: ui.destinationUri)?.let(Uri::parse)
                                    ?: throw IllegalStateException("No USB destination selected")
                                val documentId = DocumentsContract.getTreeDocumentId(treeUri)
                                val directoryUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId)
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW)
                                        .setDataAndType(directoryUri, DocumentsContract.Document.MIME_TYPE_DIR)
                                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                )
                            }.isSuccess
                            if (!opened) android.widget.Toast.makeText(context, R.string.destination_open_unavailable, android.widget.Toast.LENGTH_LONG).show()
                        }
                    )
                    AppScreen.SETTINGS -> SettingsScreen(
                        modifier = Modifier.fillMaxSize(),
                        ui = ui,
                        onThemeChange = viewModel::updateTheme,
                        onLanguageChange = { language ->
                            if (language != ui.settings.language) {
                                viewModel.updateLanguage(language)
                                context.findActivity()?.recreate()
                            }
                        },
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
                TransferUiError.PHONE_DESTINATION_REMOVABLE -> stringResource(R.string.phone_destination_removable)
            }
            AlertDialog(
                onDismissRequest = viewModel::clearTransferError,
                title = { Text(stringResource(R.string.destination)) },
                text = { Text(message) },
                confirmButton = { TextButton(onClick = viewModel::clearTransferError) { Text(stringResource(R.string.cancel)) } }
            )
        }
        if (showDeleteConfirmation) {
            AlertDialog(
                onDismissRequest = {
                    showDeleteConfirmation = false
                    pendingDeleteItems = emptyList()
                },
                title = { Text(stringResource(R.string.delete_confirmation_title)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(stringResource(R.string.delete_confirmation_message, pendingDeleteItems.size))
                        if (!deleteFromUsb) {
                            Text(
                                stringResource(R.string.phone_delete_consent_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val items = pendingDeleteItems
                            val fromUsb = deleteFromUsb
                            showDeleteConfirmation = false
                            pendingDeleteItems = emptyList()
                            if (items.isEmpty()) return@Button
                            deleteInProgress = true
                            coroutineScope.launch {
                                val result = runCatching {
                                    if (fromUsb) viewModel.deleteUsbMedia(items)
                                    else deletePhoneMedia(context.contentResolver, items, ::requestDeleteConsent)
                                }.getOrElse {
                                    DeleteOperationResult(failedCount = items.size)
                                }
                                viewModel.removeDeletedSelections(result.deletedIds, fromUsb)
                                if (fromUsb) viewModel.requestUsbRefresh()
                                else if (result.deletedIds.isNotEmpty()) viewModel.requestMediaRefresh()
                                deleteInProgress = false
                                val message = if (result.cancelled) {
                                    context.getString(R.string.delete_cancelled, result.deletedIds.size)
                                } else {
                                    context.getString(R.string.delete_result, result.deletedIds.size, items.size)
                                }
                                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD32F2F),
                            contentColor = Color.White
                        )
                    ) {
                        Text(stringResource(R.string.delete_selected))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDeleteConfirmation = false
                            pendingDeleteItems = emptyList()
                        }
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }
        if (showAboutDialog) {
            AboutInfoDialog(
                onDismiss = { showAboutDialog = false },
                onOpenPrivacy = {
                    showAboutDialog = false
                    showPrivacyDialog = true
                },
                onOpenLicense = {
                    showAboutDialog = false
                    showLicenseDialog = true
                }
            )
        }
        if (showPrivacyDialog) {
            LegalDocumentDialog(
                kind = LegalDocumentKind.PRIVACY_POLICY,
                onDismiss = { showPrivacyDialog = false }
            )
        }
        if (showLicenseDialog) {
            LegalDocumentDialog(
                kind = LegalDocumentKind.LICENSE,
                onDismiss = { showLicenseDialog = false }
            )
        }
    }
}

private suspend fun deletePhoneMedia(
    resolver: ContentResolver,
    items: List<PhotoItem>,
    requestConsent: suspend (IntentSender) -> Boolean
): DeleteOperationResult {
    val deletedIds = linkedSetOf<Long>()
    var failedCount = 0

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        for (batch in items.chunked(MEDIASTORE_DELETE_BATCH_SIZE)) {
            val request = runCatching {
                withContext(Dispatchers.IO) {
                    MediaStore.createDeleteRequest(
                        resolver,
                        batch.mapTo(linkedSetOf()) { Uri.parse(it.uri) }
                    )
                }
            }.getOrNull()
            if (request == null) {
                failedCount += items.size - deletedIds.size
                break
            }
            if (!requestConsent(request.intentSender)) {
                return DeleteOperationResult(deletedIds, failedCount, cancelled = true)
            }
            deletedIds += batch.map(PhotoItem::id)
        }
        return DeleteOperationResult(deletedIds, failedCount)
    }

    for (item in items) {
        val uri = Uri.parse(item.uri)
        try {
            val deleted = withContext(Dispatchers.IO) { resolver.delete(uri, null, null) > 0 }
            if (deleted) deletedIds += item.id else failedCount++
        } catch (recoverable: RecoverableSecurityException) {
            if (!requestConsent(recoverable.userAction.actionIntent.intentSender)) {
                return DeleteOperationResult(deletedIds, failedCount, cancelled = true)
            }
            val deleted = runCatching {
                withContext(Dispatchers.IO) { resolver.delete(uri, null, null) > 0 }
            }.getOrDefault(false)
            if (deleted) deletedIds += item.id else failedCount++
        } catch (_: Exception) {
            failedCount++
        }
    }
    return DeleteOperationResult(deletedIds, failedCount)
}

private fun phoneStorageInitialUri(): Uri? = runCatching {
    DocumentsContract.buildTreeDocumentUri("com.android.externalstorage.documents", "primary:")
}.getOrNull()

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

private fun Modifier.clearFocusOnTapOutside(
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
private fun GalleryScreen(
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

@Composable
private fun GalleryTopBar(title: String, onSettings: () -> Unit) {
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
private fun GallerySearchField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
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
private fun GalleryTabs(selectedTab: GalleryContentTab, onSelect: (GalleryContentTab) -> Unit) {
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
private fun UsbDestinationScreen(ui: GalleryUiState, onChooseDestination: () -> Unit) {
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
private fun AlbumGallery(albums: List<PhotoAlbum>, photos: List<PhotoItem>, onAlbumClick: (PhotoAlbum) -> Unit) {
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
        mutableStateOf(videoThumbnailCache.get(photo.uri)?.asImageBitmap())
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
private fun PhotoTile(photo: PhotoItem, selected: Boolean, onClick: () -> Unit, onLongClick: () -> Unit) {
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
private fun SortMenu(sort: PhotoSort, onSelect: (PhotoSort) -> Unit) {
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
private fun GalleryBottomBar(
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
private fun StorageOption(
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
private fun EmptyState(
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhotoPreviewScreen(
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

@Composable
private fun SettingsScreen(
    modifier: Modifier,
    ui: GalleryUiState,
    onThemeChange: (AppTheme) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onSortChange: (PhotoSort) -> Unit,
    onColumnChange: (Int) -> Unit,
    onDuplicateChange: (DuplicateAction) -> Unit,
    onRememberDestinationChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "1.0"
    }
    Column(
        modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        ChoiceSetting(stringResource(R.string.theme), listOf(
            stringResource(R.string.theme_system) to AppTheme.SYSTEM,
            stringResource(R.string.theme_light) to AppTheme.LIGHT,
            stringResource(R.string.theme_dark) to AppTheme.DARK
        ), ui.settings.theme, onThemeChange)
        ChoiceSetting(stringResource(R.string.language), listOf(
            stringResource(R.string.language_system) to AppLanguage.SYSTEM,
            stringResource(R.string.language_english) to AppLanguage.ENGLISH,
            stringResource(R.string.language_german) to AppLanguage.GERMAN,
            stringResource(R.string.language_russian) to AppLanguage.RUSSIAN
        ), ui.settings.language, onLanguageChange)
        ChoiceSetting(stringResource(R.string.default_sort), PhotoSort.entries.map { sortLabel(it) to it }, ui.settings.defaultSort, onSortChange)
        Column {
            Text(stringResource(R.string.gallery_columns, ui.settings.columns), style = MaterialTheme.typography.titleMedium)
            Slider(
                value = ui.settings.columns.toFloat(),
                onValueChange = { onColumnChange(it.roundToInt()) },
                valueRange = 2f..6f,
                steps = 3,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            )
        }
        ChoiceSetting(stringResource(R.string.default_duplicate), DuplicateAction.entries.map { duplicateActionLabel(it) to it }, ui.settings.defaultDuplicateAction, onDuplicateChange)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.remember_destination), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Switch(checked = ui.settings.rememberDestination, onCheckedChange = onRememberDestinationChange)
        }
    }
}

@Composable
private fun AboutInfoAction(onClick: () -> Unit) {
    val description = stringResource(R.string.about_action_description)
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(AboutAccentBlue),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "i",
                modifier = Modifier.semantics {
                    contentDescription = description
                },
                color = Color.White,
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic
            )
        }
    }
}

@Composable
private fun AboutInfoDialog(
    onDismiss: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenLicense: () -> Unit
) {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull() ?: "1.0"
    }
    val maxDialogHeight = (LocalConfiguration.current.screenHeightDp.dp - 64.dp).coerceAtLeast(360.dp)
    val textColor = Color.White
    val secondaryTextColor = Color.White.copy(alpha = 0.78f)
    val outlineColor = Color.White.copy(alpha = 0.38f)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 480.dp)
                .heightIn(max = maxDialogHeight),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF424242)
        ) {
            Column(Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        stringResource(R.string.about_dialog_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = textColor
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painterResource(R.drawable.about_launcher_icon_round),
                            contentDescription = stringResource(R.string.app_name),
                            modifier = Modifier.size(48.dp)
                        )
                        Column(
                            modifier = Modifier.padding(start = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                            Text(
                                stringResource(R.string.about_version, version),
                                style = MaterialTheme.typography.bodySmall,
                                color = secondaryTextColor
                            )
                        }
                    }
                    Text(
                        stringResource(R.string.about_message),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = textColor
                    )
                    Text(
                        stringResource(R.string.about_privacy_summary),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = textColor
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.about_developer_label),
                            color = AboutAccentBlue,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(R.string.about_developer_name),
                            color = textColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    HorizontalDivider(color = outlineColor.copy(alpha = 0.55f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AboutSocialAction(R.drawable.gmail_icon, stringResource(R.string.about_email_description)) {
                            openAboutLink(context, "mailto:sichler.daniel@gmail.com")
                        }
                        AboutSocialAction(R.drawable.linktree_icon, stringResource(R.string.about_links_description)) {
                            openAboutLink(context, "https://linktr.ee/darexsh")
                        }
                        AboutSocialAction(R.drawable.telegram_icon, stringResource(R.string.about_telegram_description)) {
                            openAboutLink(context, "https://t.me/darexsh_bot")
                        }
                        AboutSocialAction(R.drawable.github_icon, stringResource(R.string.about_github_description)) {
                            openAboutLink(context, "https://github.com/Darexsh")
                        }
                    }
                    AboutDialogAction(
                        label = stringResource(R.string.about_privacy_action),
                        outlineColor = outlineColor,
                        contentColor = textColor,
                        onClick = onOpenPrivacy
                    )
                    AboutDialogAction(
                        label = stringResource(R.string.about_license_action),
                        outlineColor = outlineColor,
                        contentColor = textColor,
                        onClick = onOpenLicense
                    )
                    Button(
                        onClick = { openAboutLink(context, "https://buymeacoffee.com/darexsh") },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AboutAccentBlue)
                    ) {
                        Image(
                            painterResource(R.drawable.buy_me_coffee_icon),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.about_support_action), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = AboutAccentBlue),
                    modifier = Modifier.align(Alignment.End).padding(horizontal = 16.dp, vertical = 8.dp).heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.about_ok))
                }
            }
        }
    }
}

@Composable
private fun AboutSocialAction(icon: Int, description: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.width(56.dp).height(48.dp)
    ) {
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(40.dp)
                .clip(CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.38f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painterResource(icon),
                contentDescription = description,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun AboutDialogAction(
    label: String,
    outlineColor: Color,
    contentColor: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, outlineColor.copy(alpha = if (enabled) 1f else 0.22f)),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor)
    ) {
        Text("ⓘ", fontSize = 18.sp)
        Spacer(Modifier.width(6.dp))
        Text(label, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun openAboutLink(context: android.content.Context, link: String) {
    val uri = Uri.parse(link)
    val action = if (uri.scheme == "mailto") Intent.ACTION_SENDTO else Intent.ACTION_VIEW
    runCatching { context.startActivity(Intent(action, uri)) }
        .onFailure {
            android.widget.Toast.makeText(
                context,
                R.string.about_link_unavailable,
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun <T> ChoiceSetting(title: String, options: List<Pair<String, T>>, selected: T, onSelected: (T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (label, value) ->
                val isSelected = selected == value
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelected(value) },
                    modifier = Modifier.heightIn(min = 44.dp),
                    label = { Text(label) },
                    leadingIcon = if (isSelected) {
                        {
                            Icon(
                                painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        selectedLabelColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }
    }
}

private fun externalStoragePath(treeUriString: String?): String? {
    val treeUri = treeUriString?.let(Uri::parse) ?: return null
    if (treeUri.authority != "com.android.externalstorage.documents") return null

    val documentId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: return null
    val separator = documentId.indexOf(':')
    if (separator < 0) return null

    val volumeId = documentId.substring(0, separator).takeIf(String::isNotBlank) ?: return null
    val volumeRoot = if (volumeId.equals("primary", ignoreCase = true)) {
        "/storage/emulated/0"
    } else {
        "/storage/$volumeId"
    }
    val relativePath = documentId.substring(separator + 1).trim('/')
    return if (relativePath.isBlank()) volumeRoot else "$volumeRoot/$relativePath"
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

private fun loadVideoThumbnail(context: Context, uriString: String): Bitmap? {
    videoThumbnailCache.get(uriString)?.let { return it }
    val uri = Uri.parse(uriString)
    val bitmap = runCatching {
        context.contentResolver.loadThumbnail(uri, Size(420, 420), null)
    }.getOrNull() ?: run {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            retriever.getScaledFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, 420, 420)
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }
    if (bitmap != null) videoThumbnailCache.put(uriString, bitmap)
    return bitmap
}

private fun hasMediaPermission(context: android.content.Context): Boolean = when {
    Build.VERSION.SDK_INT >= 34 ->
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) == PackageManager.PERMISSION_GRANTED
    Build.VERSION.SDK_INT >= 33 ->
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED
    else -> ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
}

private fun requiredMediaPermissions(): Array<String> = when {
    Build.VERSION.SDK_INT >= 34 -> arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO,
        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
    )
    Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
    else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}

private fun hasVideoPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED

private fun requiredVideoPermissions(): Array<String> = when {
    Build.VERSION.SDK_INT >= 34 -> arrayOf(
        Manifest.permission.READ_MEDIA_VIDEO,
        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
    )
    Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.READ_MEDIA_VIDEO)
    else -> emptyArray()
}
