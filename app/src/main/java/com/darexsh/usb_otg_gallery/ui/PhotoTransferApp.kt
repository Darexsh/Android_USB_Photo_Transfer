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
import androidx.compose.runtime.produceState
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
private const val USB_AVAILABILITY_CHECK_INTERVAL_MS = 2_000L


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
    val visiblePhotos by produceState(
        initialValue = emptyList<PhotoItem>(),
        key1 = ui.photos,
        key2 = ui.activeAlbumId,
        key3 = ui.sort
    ) {
        val source = ui.photos
        val albumId = ui.activeAlbumId
        val sort = ui.sort
        value = withContext(Dispatchers.Default) { filterAndSortPhotos(source, albumId, sort) }
    }
    val visibleUsbPhotos by produceState(
        initialValue = emptyList<PhotoItem>(),
        key1 = ui.usbPhotos,
        key2 = ui.usbActiveAlbumId,
        key3 = ui.sort
    ) {
        val source = ui.usbPhotos
        val albumId = ui.usbActiveAlbumId
        val sort = ui.sort
        value = withContext(Dispatchers.Default) { filterAndSortPhotos(source, albumId, sort) }
    }
    val previewablePhotos by produceState(emptyList<PhotoItem>(), visiblePhotos) {
        val source = visiblePhotos
        value = withContext(Dispatchers.Default) { source.filterNot(PhotoItem::isVideo) }
    }
    val previewableUsbPhotos by produceState(emptyList<PhotoItem>(), visibleUsbPhotos) {
        val source = visibleUsbPhotos
        value = withContext(Dispatchers.Default) { source.filterNot(PhotoItem::isVideo) }
    }
    val selectedPhoneSizeBytes by produceState(0L, ui.photos, ui.selectedIds) {
        val source = ui.photos
        val selected = ui.selectedIds
        value = withContext(Dispatchers.Default) { selectedMediaBytes(source, selected) }
    }
    val selectedUsbSizeBytes by produceState(0L, ui.usbPhotos, ui.usbSelectedIds) {
        val source = ui.usbPhotos
        val selected = ui.usbSelectedIds
        value = withContext(Dispatchers.Default) { selectedMediaBytes(source, selected) }
    }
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
                        sizeBytes = if (galleryIsUsb) selectedUsbSizeBytes else selectedPhoneSizeBytes,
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
                            loading = if (galleryIsUsb) {
                                ui.usbLoading || (ui.usbPhotos.isNotEmpty() && visibleUsbPhotos.isEmpty())
                            } else {
                                ui.loading || (ui.photos.isNotEmpty() && visiblePhotos.isEmpty())
                            },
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

private fun phoneStorageInitialUri(): Uri? = runCatching {
    DocumentsContract.buildTreeDocumentUri("com.android.externalstorage.documents", "primary:")
}.getOrNull()
