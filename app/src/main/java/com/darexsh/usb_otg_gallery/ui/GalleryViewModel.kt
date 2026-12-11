package com.darexsh.usb_otg_gallery.ui

import android.app.Application
import android.net.Uri
import android.os.storage.StorageManager
import android.provider.DocumentsContract
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.darexsh.usb_otg_gallery.data.AppPreferences
import com.darexsh.usb_otg_gallery.data.AppLanguage
import com.darexsh.usb_otg_gallery.data.AppTheme
import com.darexsh.usb_otg_gallery.data.DuplicateAction
import com.darexsh.usb_otg_gallery.data.PhotoAlbum
import com.darexsh.usb_otg_gallery.data.PhotoItem
import com.darexsh.usb_otg_gallery.data.PhotoRepository
import com.darexsh.usb_otg_gallery.data.PhotoSort
import com.darexsh.usb_otg_gallery.data.SettingsState
import com.darexsh.usb_otg_gallery.data.TransferFile
import com.darexsh.usb_otg_gallery.data.UsbPhotoRepository
import com.darexsh.usb_otg_gallery.data.UsbTransferFolders
import com.darexsh.usb_otg_gallery.domain.DuplicatePlanner
import com.darexsh.usb_otg_gallery.domain.SelectionLogic
import com.darexsh.usb_otg_gallery.service.TransferService
import com.darexsh.usb_otg_gallery.service.FailedTransfer
import com.darexsh.usb_otg_gallery.service.TransferStateStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private const val MEDIA_REFRESH_DEBOUNCE_MS = 400L
private const val USB_REFRESH_DEBOUNCE_MS = 650L

data class PendingDuplicate(val photo: PhotoItem, val conflictIndex: Int, val conflictCount: Int)
data class DeleteOperationResult(
    val deletedIds: Set<Long> = emptySet(),
    val failedCount: Int = 0,
    val cancelled: Boolean = false
)

data class GalleryUiState(
    val photos: List<PhotoItem> = emptyList(),
    val albums: List<PhotoAlbum> = emptyList(),
    val usbPhotos: List<PhotoItem> = emptyList(),
    val usbAlbums: List<PhotoAlbum> = emptyList(),
    val selectedIds: Set<Long> = emptySet(),
    val usbSelectedIds: Set<Long> = emptySet(),
    val activeAlbumId: String? = null,
    val usbActiveAlbumId: String? = null,
    val sort: PhotoSort = PhotoSort.NEWEST,
    val destinationUri: String? = null,
    val destinationName: String? = null,
    val destinationIsRemovable: Boolean? = null,
    val destinationPhotosFolder: String? = null,
    val destinationVideosFolder: String? = null,
    val destinationFoldersLoading: Boolean = false,
    val destinationFoldersError: Boolean = false,
    val settings: SettingsState = SettingsState(),
    val loading: Boolean = false,
    val loadError: Boolean = false,
    val usbLoading: Boolean = false,
    val usbLoadError: Boolean = false,
    val pendingDuplicate: PendingDuplicate? = null,
    val transferError: TransferUiError? = null
)

enum class TransferUiError { DESTINATION_REQUIRED, DESTINATION_UNAVAILABLE, PHONE_DESTINATION_REMOVABLE }

class GalleryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PhotoRepository(application.contentResolver)
    private val usbRepository = UsbPhotoRepository(application)
    private val preferences = AppPreferences(application)
    private val _state = MutableStateFlow(
        GalleryUiState(
            settings = preferences.readSettings(),
            sort = preferences.readSettings().defaultSort,
            destinationUri = preferences.destinationUri(),
            destinationIsRemovable = preferences.destinationUri()?.let { removableDestination(application, Uri.parse(it)) }
        )
    )
    val state: StateFlow<GalleryUiState> = _state.asStateFlow()
    val transferState = TransferStateStore.state

    private var conflictQueue: List<PhotoItem> = emptyList()
    private var currentConflictIndex = 0
    private var occupiedNames = mutableMapOf<String, MutableSet<String>>()
    private var transferDraft = mutableListOf<TransferFile>()
    private var transferDestination: Uri? = null
    private var transferFolders: UsbTransferFolders? = null
    private var destinationSetupJob: Job? = null
    private var destinationSetupUri: String? = null
    private var usbLoadJob: Job? = null
    private var usbLoadUri: String? = null
    private var mediaRefreshJob: Job? = null
    private var usbRefreshJob: Job? = null
    private var usbAvailabilityJob: Job? = null
    private var lastUsbRootAvailability: Boolean? = null
    private var usbAvailabilityRefreshRequested = false
    private var selectionJob: Job? = null

    init {
        preferences.destinationUri()?.let { destination ->
            scheduleDestinationFolderSetup(Uri.parse(destination))
        }
    }

    fun loadPhotos() {
        if (_state.value.loading) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, loadError = false) }
            try {
                val photos = repository.loadPhotos()
                val (albums, photoIds, albumIds) = withContext(Dispatchers.Default) {
                    val loadedAlbums = repository.albums(photos)
                    Triple(
                        loadedAlbums,
                        photos.mapTo(hashSetOf(), PhotoItem::id),
                        loadedAlbums.mapNotNullTo(hashSetOf()) { it.id }
                    )
                }
                selectionJob?.cancel()
                _state.update { old ->
                    old.copy(
                        photos = photos,
                        albums = albums,
                        selectedIds = old.selectedIds.intersect(photoIds),
                        loading = false,
                        activeAlbumId = old.activeAlbumId?.takeIf { it in albumIds }
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.update { it.copy(loading = false, loadError = true) }
            }
        }
    }

    fun requestMediaRefresh() {
        mediaRefreshJob?.cancel()
        mediaRefreshJob = viewModelScope.launch {
            delay(MEDIA_REFRESH_DEBOUNCE_MS)
            while (_state.value.loading) delay(50)
            loadPhotos()
        }
    }

    fun toggleSelected(photo: PhotoItem) {
        selectionJob?.cancel()
        _state.update { it.copy(selectedIds = SelectionLogic.toggle(it.selectedIds, photo.id)) }
    }

    fun selectAllVisible(photos: List<PhotoItem>) {
        selectionJob?.cancel()
        selectionJob = viewModelScope.launch {
            val visibleIds = withContext(Dispatchers.Default) { photos.mapTo(hashSetOf(), PhotoItem::id) }
            _state.update { it.copy(selectedIds = it.selectedIds + visibleIds) }
        }
    }

    fun clearSelection() {
        selectionJob?.cancel()
        _state.update { it.copy(selectedIds = emptySet()) }
    }

    fun toggleUsbSelected(photo: PhotoItem) {
        selectionJob?.cancel()
        _state.update { it.copy(usbSelectedIds = SelectionLogic.toggle(it.usbSelectedIds, photo.id)) }
    }

    fun selectAllUsbVisible(photos: List<PhotoItem>) {
        selectionJob?.cancel()
        selectionJob = viewModelScope.launch {
            val visibleIds = withContext(Dispatchers.Default) { photos.mapTo(hashSetOf(), PhotoItem::id) }
            _state.update { it.copy(usbSelectedIds = it.usbSelectedIds + visibleIds) }
        }
    }

    fun clearUsbSelection() {
        selectionJob?.cancel()
        _state.update { it.copy(usbSelectedIds = emptySet()) }
    }

    suspend fun deleteUsbMedia(items: List<PhotoItem>): DeleteOperationResult = withContext(Dispatchers.IO) {
        val deletedIds = linkedSetOf<Long>()
        var failedCount = 0
        val resolver = getApplication<Application>().contentResolver
        items.forEach { item ->
            val deleted = runCatching {
                DocumentsContract.deleteDocument(resolver, Uri.parse(item.uri))
            }.getOrDefault(false)
            if (deleted) deletedIds += item.id else failedCount++
        }
        DeleteOperationResult(deletedIds = deletedIds, failedCount = failedCount)
    }

    fun removeDeletedSelections(ids: Set<Long>, fromUsb: Boolean) {
        if (ids.isEmpty()) return
        selectionJob?.cancel()
        _state.update { current ->
            if (fromUsb) current.copy(usbSelectedIds = current.usbSelectedIds - ids)
            else current.copy(selectedIds = current.selectedIds - ids)
        }
    }

    fun setAlbum(id: String?) = _state.update { it.copy(activeAlbumId = id) }

    fun setUsbAlbum(id: String?) = _state.update { it.copy(usbActiveAlbumId = id) }

    fun loadUsbPhotos() {
        val destination = _state.value.destinationUri
        if (destination == null) {
            usbLoadJob?.cancel()
            usbLoadUri = null
            selectionJob?.cancel()
            _state.update {
                it.copy(
                    usbPhotos = emptyList(),
                    usbAlbums = emptyList(),
                    usbSelectedIds = emptySet(),
                    usbLoading = false,
                    usbLoadError = false
                )
            }
            return
        }
        if (usbLoadJob?.isActive == true && usbLoadUri == destination) return

        usbLoadJob?.cancel()
        usbLoadUri = destination
        val treeUri = Uri.parse(destination)
        usbLoadJob = viewModelScope.launch {
            _state.update { it.copy(usbLoading = true, usbLoadError = false) }
            try {
                val photos = usbRepository.loadPhotos(treeUri)
                val (albums, photoIds, albumIds) = withContext(Dispatchers.Default) {
                    val loadedAlbums = repository.albums(photos)
                    Triple(
                        loadedAlbums,
                        photos.mapTo(hashSetOf(), PhotoItem::id),
                        loadedAlbums.mapNotNullTo(hashSetOf()) { it.id }
                    )
                }
                selectionJob?.cancel()
                _state.update { current ->
                    if (current.destinationUri != destination) current
                    else current.copy(
                        usbPhotos = photos,
                        usbAlbums = albums,
                        usbSelectedIds = current.usbSelectedIds.intersect(photoIds),
                        usbActiveAlbumId = current.usbActiveAlbumId?.takeIf { it in albumIds },
                        usbLoading = false,
                        usbLoadError = false
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                selectionJob?.cancel()
                _state.update { current ->
                    if (current.destinationUri != destination) current
                    else current.copy(
                        usbPhotos = emptyList(),
                        usbAlbums = emptyList(),
                        usbSelectedIds = emptySet(),
                        usbLoading = false,
                        usbLoadError = true
                    )
                }
            }
        }
    }

    fun requestUsbRefresh() {
        if (_state.value.destinationUri == null) return
        usbRefreshJob?.cancel()
        usbRefreshJob = viewModelScope.launch {
            delay(USB_REFRESH_DEBOUNCE_MS)
            while (usbLoadJob?.isActive == true) delay(50)
            loadUsbPhotos()
        }
    }

    fun checkUsbAvailability(forceRefresh: Boolean = false) {
        if (usbAvailabilityJob?.isActive == true) {
            if (forceRefresh) usbAvailabilityRefreshRequested = true
            return
        }
        val destination = _state.value.destinationUri ?: return
        usbAvailabilityJob = viewModelScope.launch {
            try {
                val accessible = usbRepository.isRootAccessible(Uri.parse(destination))
                if (_state.value.destinationUri != destination) return@launch

                val previousAvailability = lastUsbRootAvailability
                lastUsbRootAvailability = accessible
                if (!accessible) {
                    val current = _state.value
                    if (!current.usbLoadError || current.usbPhotos.isNotEmpty() || current.usbLoading) {
                        usbLoadJob?.cancel()
                        usbLoadJob = null
                        usbLoadUri = null
                        _state.update {
                            if (it.destinationUri != destination) it
                            else it.copy(
                                usbPhotos = emptyList(),
                                usbAlbums = emptyList(),
                                usbSelectedIds = emptySet(),
                                usbLoading = false,
                                usbLoadError = true
                            )
                        }
                    }
                } else if (forceRefresh || previousAvailability == false || (previousAvailability == null && _state.value.usbLoadError)) {
                    requestUsbRefresh()
                }
            } finally {
                usbAvailabilityJob = null
                if (usbAvailabilityRefreshRequested) {
                    usbAvailabilityRefreshRequested = false
                    checkUsbAvailability(forceRefresh = true)
                }
            }
        }
    }

    fun setSort(sort: PhotoSort) {
        val settings = _state.value.settings.copy(defaultSort = sort)
        preferences.saveSettings(settings)
        _state.update { it.copy(sort = sort, settings = settings) }
    }

    fun setDestination(uri: Uri, displayName: String?) {
        usbLoadJob?.cancel()
        selectionJob?.cancel()
        lastUsbRootAvailability = null
        val remember = _state.value.settings.rememberDestination
        if (remember) preferences.saveDestination(uri.toString())
        _state.update {
            it.copy(
                destinationUri = uri.toString(),
                destinationName = displayName,
                destinationIsRemovable = removableDestination(getApplication(), uri),
                usbPhotos = emptyList(),
                usbAlbums = emptyList(),
                usbSelectedIds = emptySet(),
                usbActiveAlbumId = null,
                usbLoading = false,
                usbLoadError = false,
                destinationPhotosFolder = null,
                destinationVideosFolder = null,
                destinationFoldersLoading = true,
                destinationFoldersError = false,
                transferError = null
            )
        }
        scheduleDestinationFolderSetup(uri)
    }

    fun setDestinationName(displayName: String?) = _state.update { it.copy(destinationName = displayName) }

    fun clearDestination() {
        usbLoadJob?.cancel()
        selectionJob?.cancel()
        usbLoadUri = null
        lastUsbRootAvailability = null
        destinationSetupJob?.cancel()
        destinationSetupJob = null
        destinationSetupUri = null
        preferences.saveDestination(null)
        _state.update {
            it.copy(
                destinationUri = null,
                destinationName = null,
                destinationIsRemovable = null,
                destinationPhotosFolder = null,
                destinationVideosFolder = null,
                destinationFoldersLoading = false,
                destinationFoldersError = false,
                usbPhotos = emptyList(),
                usbAlbums = emptyList(),
                usbSelectedIds = emptySet(),
                usbActiveAlbumId = null,
                usbLoading = false,
                usbLoadError = false
            )
        }
    }

    fun clearTransferError() = _state.update { it.copy(transferError = null) }

    private fun scheduleDestinationFolderSetup(uri: Uri) {
        val destination = uri.toString()
        destinationSetupJob?.cancel()
        destinationSetupUri = destination
        _state.update { current ->
            if (current.destinationUri != destination) current
            else current.copy(destinationFoldersLoading = true, destinationFoldersError = false)
        }
        destinationSetupJob = viewModelScope.launch { loadDestinationFolders(uri) }
    }

    private suspend fun prepareDestinationFolders(uri: Uri): UsbTransferFolders? {
        val destination = uri.toString()
        if (_state.value.destinationUri != destination) return null
        val existingSetup = destinationSetupJob
        if (destinationSetupUri == destination && existingSetup?.isActive == true) {
            existingSetup.join()
            val current = _state.value
            if (current.destinationUri != destination) return null
            if (!current.destinationFoldersError) {
                val photos = current.destinationPhotosFolder
                val videos = current.destinationVideosFolder
                if (photos != null && videos != null) return UsbTransferFolders(photos, videos)
            }
        }
        if (_state.value.destinationUri != destination) return null
        return loadDestinationFolders(uri)
    }

    private suspend fun loadDestinationFolders(uri: Uri): UsbTransferFolders? {
        val destination = uri.toString()
        _state.update { current ->
            if (current.destinationUri != destination) current
            else current.copy(destinationFoldersLoading = true, destinationFoldersError = false)
        }
        val folders = withContext(Dispatchers.IO) { usbRepository.ensureTransferFolders(uri) }
        _state.update { current ->
            if (current.destinationUri != destination) current
            else current.copy(
                destinationPhotosFolder = folders?.photosName,
                destinationVideosFolder = folders?.videosName,
                destinationFoldersLoading = false,
                destinationFoldersError = folders == null
            )
        }
        return folders.takeIf { _state.value.destinationUri == destination }
    }

    fun updateSettings(settings: SettingsState) {
        preferences.saveSettings(settings)
        if (!settings.rememberDestination) preferences.saveDestination(null)
        else _state.value.destinationUri?.let(preferences::saveDestination)
        _state.update { old ->
            old.copy(
                settings = settings,
                sort = settings.defaultSort
            )
        }
    }

    fun startTransfer() {
        val selected = _state.value.photos.filter { it.id in _state.value.selectedIds }
        if (selected.isEmpty()) return
        val destination = _state.value.destinationUri?.let(Uri::parse)
        if (destination == null) {
            _state.update { it.copy(transferError = TransferUiError.DESTINATION_REQUIRED) }
            return
        }
        prepareTransfer(selected, destination, useConfiguredDestination = true)
    }

    fun startUsbTransferToPhone(destination: Uri) {
        val selected = _state.value.usbPhotos.filter { it.id in _state.value.usbSelectedIds }
        if (selected.isEmpty()) return
        if (removableDestination(getApplication(), destination) == true) {
            _state.update { it.copy(transferError = TransferUiError.PHONE_DESTINATION_REMOVABLE) }
            return
        }
        prepareTransfer(selected, destination, useConfiguredDestination = false)
    }

    private fun prepareTransfer(
        selected: List<PhotoItem>,
        destination: Uri,
        useConfiguredDestination: Boolean
    ) {
        viewModelScope.launch {
            val folders = if (useConfiguredDestination) {
                prepareDestinationFolders(destination)
            } else {
                withContext(Dispatchers.IO) { usbRepository.ensureTransferFolders(destination) }
            }
            if (folders == null) {
                _state.update { it.copy(transferError = TransferUiError.DESTINATION_UNAVAILABLE) }
                return@launch
            }
            val prepared = withContext(Dispatchers.IO) {
                runCatching {
                    val tree = DocumentFile.fromTreeUri(getApplication(), destination)
                    if (tree == null || !tree.exists() || !tree.isDirectory || !tree.canWrite()) {
                        null
                    } else {
                        val children = tree.listFiles()
                        fun folderNames(name: String): MutableSet<String>? {
                            val folder = children.firstOrNull { it.name == name }
                                ?.takeIf { it.isDirectory && it.exists() && it.canWrite() }
                                ?: return null
                            return folder.listFiles().mapNotNullTo(mutableSetOf()) { it.name?.lowercase(Locale.ROOT) }
                        }
                        val photoNames = folderNames(folders.photosName) ?: return@runCatching null
                        val videoNames = folderNames(folders.videosName) ?: return@runCatching null
                        mutableMapOf(
                            folders.photosName to photoNames,
                            folders.videosName to videoNames
                        )
                    }
                }.getOrNull()
            }
            if (prepared == null) {
                _state.update { it.copy(transferError = TransferUiError.DESTINATION_UNAVAILABLE) }
                return@launch
            }
            transferDestination = destination
            transferFolders = folders
            occupiedNames = prepared
            transferDraft = mutableListOf()
            conflictQueue = mutableListOf<PhotoItem>().also { queue ->
                selected.forEach { photo ->
                    val folder = destinationFolder(photo, folders)
                    val names = occupiedNames.getValue(folder)
                    val normalized = photo.name.lowercase(Locale.ROOT)
                    if (normalized in names) queue += photo
                    else {
                        transferDraft += TransferFile(
                            sourceUri = photo.uri,
                            sourceName = photo.name,
                            sourceSize = photo.sizeBytes,
                            destinationName = photo.name,
                            duplicateAction = DuplicateAction.SKIP,
                            destinationFolder = folder
                        )
                        names += normalized
                    }
                }
            }
            currentConflictIndex = 0
            if (conflictQueue.isEmpty()) launchTransfer()
            else showPendingConflict()
        }
    }

    fun resolveDuplicate(action: DuplicateAction, applyToAll: Boolean) {
        if (conflictQueue.isEmpty()) return
        val folders = transferFolders ?: return
        val end = if (applyToAll) conflictQueue.size else currentConflictIndex + 1
        while (currentConflictIndex < end) {
            val photo = conflictQueue[currentConflictIndex]
            val folder = destinationFolder(photo, folders)
            val names = occupiedNames.getOrPut(folder) { mutableSetOf() }
            val (plannedName, _) = DuplicatePlanner.actionForName(photo.name, names, action)
            transferDraft += TransferFile(
                sourceUri = photo.uri,
                sourceName = photo.name,
                sourceSize = photo.sizeBytes,
                destinationName = plannedName,
                duplicateAction = action,
                destinationFolder = folder
            )
            when (action) {
                DuplicateAction.SKIP, DuplicateAction.REPLACE -> names += photo.name.lowercase(Locale.ROOT)
                DuplicateAction.RENAME -> names += plannedName.lowercase(Locale.ROOT)
            }
            currentConflictIndex++
        }
        if (currentConflictIndex >= conflictQueue.size) {
            conflictQueue = emptyList()
            _state.update { it.copy(pendingDuplicate = null) }
            launchTransfer()
        } else showPendingConflict()
    }

    fun cancelDuplicateReview() {
        conflictQueue = emptyList()
        transferDraft.clear()
        transferDestination = null
        transferFolders = null
        occupiedNames.clear()
        _state.update { it.copy(pendingDuplicate = null) }
    }

    fun cancelTransfer() = TransferService.cancel(getApplication())

    fun retryFailed() {
        val failed = transferState.value.failedFiles.map(FailedTransfer::file)
        val destination = transferDestination
            ?: transferState.value.destinationUri?.let(Uri::parse)
            ?: _state.value.destinationUri?.let(Uri::parse)
            ?: return
        if (failed.isEmpty()) return
        TransferService.start(getApplication(), destination, failed.map { it.copy(duplicateAction = DuplicateAction.RENAME) })
    }

    fun updateTheme(theme: AppTheme) = updateSettings(_state.value.settings.copy(theme = theme))

    fun updateLanguage(language: AppLanguage) = updateSettings(_state.value.settings.copy(language = language))

    fun updateColumnCount(columns: Int) = updateSettings(_state.value.settings.copy(columns = columns.coerceIn(2, 6)))

    fun updateDefaultDuplicateAction(action: DuplicateAction) =
        updateSettings(_state.value.settings.copy(defaultDuplicateAction = action))

    fun updateRememberDestination(remember: Boolean) =
        updateSettings(_state.value.settings.copy(rememberDestination = remember))

    fun returnToGallery() {
        if (transferState.value.finished) TransferStateStore.publish(transferState.value.copy(finished = false))
    }

    private fun showPendingConflict() {
        val photo = conflictQueue.getOrNull(currentConflictIndex) ?: return
        _state.update {
            it.copy(pendingDuplicate = PendingDuplicate(photo, currentConflictIndex + 1, conflictQueue.size))
        }
    }

    private fun launchTransfer() {
        val destination = transferDestination ?: return
        val files = transferDraft.toList()
        transferDestination = null
        transferFolders = null
        occupiedNames.clear()
        transferDraft.clear()
        if (files.isNotEmpty()) TransferService.start(getApplication(), destination, files)
    }

    private fun destinationFolder(photo: PhotoItem, folders: UsbTransferFolders): String =
        if (photo.isVideo) folders.videosName else folders.photosName

    private fun removableDestination(application: Application, uri: Uri): Boolean? {
        if (uri.authority != "com.android.externalstorage.documents") return null
        val volumeId = runCatching { DocumentsContract.getTreeDocumentId(uri).substringBefore(':') }.getOrNull() ?: return null
        if (volumeId.equals("primary", ignoreCase = true)) return false
        val storageManager = application.getSystemService(StorageManager::class.java)
        return storageManager.storageVolumes.firstOrNull { it.uuid.equals(volumeId, ignoreCase = true) }?.isRemovable
    }
}
