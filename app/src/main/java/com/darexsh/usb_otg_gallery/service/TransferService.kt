package com.darexsh.usb_otg_gallery.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.util.Base64
import android.webkit.MimeTypeMap
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.documentfile.provider.DocumentFile
import com.darexsh.usb_otg_gallery.MainActivity
import com.darexsh.usb_otg_gallery.R
import com.darexsh.usb_otg_gallery.data.AppPreferences
import com.darexsh.usb_otg_gallery.data.DuplicateAction
import com.darexsh.usb_otg_gallery.data.TransferFile
import com.darexsh.usb_otg_gallery.data.withAppLanguage
import com.darexsh.usb_otg_gallery.domain.CopyCancelledException
import com.darexsh.usb_otg_gallery.domain.DuplicatePlanner
import com.darexsh.usb_otg_gallery.domain.StreamCopier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.FileNotFoundException
import java.io.IOException
import java.util.UUID
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

class TransferService : Service() {
    private val cancelled = AtomicBoolean(false)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var notificationManager: NotificationManager
    private var lastNotificationAt = 0L
    private var snapshot = TransferSnapshot()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.withAppLanguage(AppPreferences(newBase).readSettings().language))
    }

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(NotificationManager::class.java)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_CANCEL) {
            cancelled.set(true)
            publish(snapshot.copy(currentName = getString(R.string.cancelling_transfer)))
            updateNotification()
            return START_NOT_STICKY
        }
        val destination = intent?.getStringExtra(EXTRA_DESTINATION)?.let(Uri::parse)
        val files = readFiles(intent)
        if (destination == null || files.isEmpty()) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        cancelled.set(false)
        snapshot = TransferSnapshot(
            running = true,
            totalFiles = files.size,
            totalBytes = files.sumOf { it.sourceSize.coerceAtLeast(0L) },
            startedAtMillis = System.currentTimeMillis(),
            destinationUri = destination.toString()
        )
        publish(snapshot)
        startForeground(NOTIFICATION_ID, buildNotification())
        serviceScope.launch { transfer(destination, files) }
        return START_NOT_STICKY
    }

    override fun onTimeout(startId: Int, fgsType: Int) {
        cancelled.set(true)
        snapshot = rollbackCurrentBytes(snapshot).copy(running = false, finished = true, cancelled = true, currentName = "")
        publish(snapshot)
        removeTransferNotification()
        stopSelf(startId)
    }

    private suspend fun transfer(destinationUri: Uri, files: List<TransferFile>) {
        val tree = DocumentFile.fromTreeUri(this, destinationUri)
        val rootName = tree?.name ?: getString(R.string.destination_folder)
        val folderNames = files.map(TransferFile::destinationFolder).distinct()
        val destinationName = folderNames.filter(String::isNotBlank)
            .joinToString(", ") { "$rootName/$it" }
            .ifBlank { rootName }
        snapshot = snapshot.copy(destinationName = destinationName)
        publish(snapshot)
        if (tree == null || !tree.exists() || !tree.isDirectory || !tree.canWrite()) {
            finishWithDestinationFailure(files)
            return
        }

        runCatching { recoverTemporaryFiles(tree) }.onFailure {
            finishWithDestinationFailure(files)
            return
        }
        val targetDirectories = mutableMapOf<String, DocumentFile>()
        val occupiedNamesByFolder = mutableMapOf<String, MutableSet<String>>()
        val invalidDestinationFolders = mutableSetOf<String>()
        val rootChildren = runCatching { tree.listFiles().toList() }.getOrElse {
            finishWithDestinationFailure(files)
            return
        }
        for (folderName in folderNames) {
            val target = if (folderName.isBlank()) {
                tree
            } else {
                runCatching {
                    val existing = rootChildren.firstOrNull { it.name == folderName }
                    when {
                        existing != null && existing.isDirectory -> existing
                        existing != null -> null
                        else -> tree.createDirectory(folderName)
                    }
                }.getOrNull()
            }
            if (target == null || !target.exists() || !target.isDirectory || !target.canWrite()) {
                invalidDestinationFolders += folderName
                continue
            }
            runCatching {
                recoverTemporaryFiles(target)
                targetDirectories[folderName] = target
                occupiedNamesByFolder[folderName] = target.listFiles().mapNotNullTo(linkedSetOf()) {
                    it.name?.lowercase(Locale.ROOT)
                }
            }.onFailure {
                targetDirectories.remove(folderName)
                occupiedNamesByFolder.remove(folderName)
                invalidDestinationFolders += folderName
            }
        }
        for (file in files) {
            if (cancelled.get()) break
            snapshot = snapshot.copy(currentName = file.sourceName, currentFileBytes = 0L)
            publish(snapshot)
            val target = targetDirectories[file.destinationFolder]
            val occupiedNames = occupiedNamesByFolder[file.destinationFolder]
            if (file.destinationFolder in invalidDestinationFolders || target == null || occupiedNames == null) {
                snapshot = snapshot.copy(
                    currentFileBytes = 0L,
                    failedFiles = snapshot.failedFiles + FailedTransfer(file, TransferFailureReason.DESTINATION_UNAVAILABLE),
                    completedFiles = snapshot.completedFiles + 1
                )
                publish(snapshot)
                updateNotification()
                continue
            }
            val sourceName = file.sourceName.ifBlank { getString(R.string.unnamed_photo) }
            val nameExists = sourceName.lowercase(Locale.ROOT) in occupiedNames
            if (nameExists && file.duplicateAction == DuplicateAction.SKIP) {
                snapshot = snapshot.copy(skippedFiles = snapshot.skippedFiles + 1, completedFiles = snapshot.completedFiles + 1)
                publish(snapshot)
                continue
            }
            val requestedName = file.destinationName.ifBlank { sourceName }
            val finalName = if (file.duplicateAction == DuplicateAction.RENAME) {
                if (requestedName.lowercase(Locale.ROOT) !in occupiedNames) requestedName
                else DuplicatePlanner.uniqueName(sourceName, occupiedNames)
            } else sourceName
            val replaceExisting = nameExists && file.duplicateAction == DuplicateAction.REPLACE
            var partial: DocumentFile? = null
            var backup: DocumentFile? = null
            var finalCommitted = false
            try {
                val mime = MimeTypeMap.getSingleton()
                    .getMimeTypeFromExtension(sourceName.substringAfterLast('.', "").lowercase(Locale.ROOT))
                    ?: "application/octet-stream"
                partial = target.createFile(mime, ".usb-transfer-partial-${UUID.randomUUID()}")
                    ?: throw IOException("Could not create destination file")
                val output = contentResolver.openOutputStream(partial.uri, "w")
                    ?: throw IOException("Could not open destination file")
                var pendingProgressBytes = 0L
                var lastProgressUpdateAt = System.currentTimeMillis()
                output.use { target ->
                    val input = contentResolver.openInputStream(Uri.parse(file.sourceUri))
                        ?: throw FileNotFoundException("Source photo is unavailable")
                    input.use { source ->
                        StreamCopier.copy(
                            input = source,
                            output = target,
                            expectedBytes = file.sourceSize.takeIf { it > 0L } ?: -1L,
                            isCancelled = cancelled::get,
                            onBytesCopied = { count ->
                                pendingProgressBytes += count
                                val now = System.currentTimeMillis()
                                if (pendingProgressBytes >= PROGRESS_UPDATE_BYTES || now - lastProgressUpdateAt >= PROGRESS_UPDATE_INTERVAL_MS) {
                                    snapshot = snapshot.copy(
                                        currentFileBytes = snapshot.currentFileBytes + pendingProgressBytes,
                                        copiedBytes = snapshot.copiedBytes + pendingProgressBytes
                                    )
                                    pendingProgressBytes = 0L
                                    lastProgressUpdateAt = now
                                    publish(snapshot)
                                    if (now - lastNotificationAt >= NOTIFICATION_INTERVAL_MS) updateNotification()
                                }
                            }
                        )
                    }
                }
                if (pendingProgressBytes > 0L) {
                    snapshot = snapshot.copy(
                        currentFileBytes = snapshot.currentFileBytes + pendingProgressBytes,
                        copiedBytes = snapshot.copiedBytes + pendingProgressBytes
                    )
                    publish(snapshot)
                }
                if (cancelled.get()) throw CopyCancelledException()
                if (replaceExisting) {
                    val oldFile = target.findFile(sourceName)
                    if (oldFile != null) {
                        val encodedName = Base64.encodeToString(sourceName.toByteArray(Charsets.UTF_8), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
                        if (!oldFile.renameTo("$BACKUP_PREFIX$encodedName")) throw IOException("Could not preserve the existing file")
                        backup = oldFile
                    }
                }
                if (!partial.renameTo(finalName)) throw IOException("Could not finalize copied file")
                partial = null
                finalCommitted = true
                backup?.delete()
                backup = null
                if (replaceExisting) occupiedNames.remove(sourceName.lowercase(Locale.ROOT))
                occupiedNames += finalName.lowercase(Locale.ROOT)
                snapshot = snapshot.copy(successfulFiles = snapshot.successfulFiles + 1)
            } catch (_: CopyCancelledException) {
                partial?.delete()
                if (!finalCommitted) backup?.renameTo(sourceName)
                snapshot = rollbackCurrentBytes(snapshot)
                break
            } catch (_: SecurityException) {
                partial?.delete()
                if (!finalCommitted) backup?.renameTo(sourceName)
                snapshot = snapshot.copy(
                    copiedBytes = (snapshot.copiedBytes - snapshot.currentFileBytes).coerceAtLeast(0L),
                    currentFileBytes = 0L,
                    failedFiles = snapshot.failedFiles + FailedTransfer(file, TransferFailureReason.DESTINATION_UNAVAILABLE)
                )
            } catch (_: FileNotFoundException) {
                partial?.delete()
                if (!finalCommitted) backup?.renameTo(sourceName)
                snapshot = snapshot.copy(
                    copiedBytes = (snapshot.copiedBytes - snapshot.currentFileBytes).coerceAtLeast(0L),
                    currentFileBytes = 0L,
                    failedFiles = snapshot.failedFiles + FailedTransfer(file, TransferFailureReason.SOURCE_UNAVAILABLE)
                )
            } catch (_: Exception) {
                partial?.delete()
                if (!finalCommitted) backup?.renameTo(sourceName)
                snapshot = snapshot.copy(
                    copiedBytes = (snapshot.copiedBytes - snapshot.currentFileBytes).coerceAtLeast(0L),
                    currentFileBytes = 0L,
                    failedFiles = snapshot.failedFiles + FailedTransfer(file, TransferFailureReason.COPY_FAILED)
                )
            }
            snapshot = snapshot.copy(completedFiles = snapshot.completedFiles + 1)
            publish(snapshot)
            updateNotification()
        }
        snapshot = snapshot.copy(
            running = false,
            finished = true,
            cancelled = cancelled.get(),
            currentName = ""
        )
        publish(snapshot)
        removeTransferNotification()
        stopSelf()
    }

    private fun finishWithDestinationFailure(files: List<TransferFile>) {
        snapshot = snapshot.copy(
            running = false,
            finished = true,
            failedFiles = files.map { FailedTransfer(it, TransferFailureReason.DESTINATION_UNAVAILABLE) },
            completedFiles = files.size
        )
        publish(snapshot)
        removeTransferNotification()
        stopSelf()
    }

    private fun removeTransferNotification() {
        stopForeground(STOP_FOREGROUND_REMOVE)
        notificationManager.cancel(NOTIFICATION_ID)
    }

    private fun rollbackCurrentBytes(current: TransferSnapshot) = current.copy(
        copiedBytes = (current.copiedBytes - current.currentFileBytes).coerceAtLeast(0L),
        currentFileBytes = 0L
    )

    private fun recoverTemporaryFiles(tree: DocumentFile) {
        tree.listFiles().forEach { file ->
            val name = file.name ?: return@forEach
            when {
                name.startsWith(BACKUP_PREFIX) -> {
                    val decoded = runCatching {
                        String(Base64.decode(name.removePrefix(BACKUP_PREFIX), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING), Charsets.UTF_8)
                    }.getOrNull() ?: return@forEach
                    val current = tree.findFile(decoded)
                    if (current == null) {
                        if (!file.renameTo(decoded)) throw IOException("Could not restore a previous destination file")
                    } else {
                        file.delete()
                    }
                }
                name.startsWith(PARTIAL_PREFIX) -> file.delete()
            }
        }
    }

    private fun readFiles(intent: Intent?): List<TransferFile> {
        val uris = intent?.getStringArrayListExtra(EXTRA_URIS) ?: return emptyList()
        val names = intent.getStringArrayListExtra(EXTRA_NAMES) ?: return emptyList()
        val sizes = intent.getLongArrayExtra(EXTRA_SIZES) ?: return emptyList()
        val outputNames = intent.getStringArrayListExtra(EXTRA_OUTPUT_NAMES) ?: return emptyList()
        val destinationFolders = intent.getStringArrayListExtra(EXTRA_DESTINATION_FOLDERS)
            ?: ArrayList(List(uris.size) { "" })
        val actions = intent.getIntArrayExtra(EXTRA_ACTIONS) ?: return emptyList()
        if (listOf(names.size, sizes.size, outputNames.size, destinationFolders.size, actions.size).any { it != uris.size }) return emptyList()
        return uris.indices.map { index ->
            TransferFile(
                sourceUri = uris[index],
                sourceName = names[index],
                sourceSize = sizes[index],
                destinationName = outputNames[index],
                duplicateAction = DuplicateAction.entries.getOrElse(actions[index]) { DuplicateAction.SKIP },
                destinationFolder = destinationFolders[index]
            )
        }
    }

    private fun publish(value: TransferSnapshot) {
        snapshot = value
        TransferStateStore.publish(value)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationManager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, getString(R.string.notification_channel), NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            1,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_upload_done)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.notification_in_progress))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openIntent)
        val cancelIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, TransferService::class.java).setAction(ACTION_CANCEL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, getString(R.string.cancel), cancelIntent)
        if (snapshot.totalFiles > 0) {
            builder.setProgress(snapshot.totalFiles, snapshot.completedFiles.coerceAtMost(snapshot.totalFiles), false)
        }
        return builder.build()
    }

    private fun updateNotification() {
        lastNotificationAt = System.currentTimeMillis()
        notificationManager.notify(NOTIFICATION_ID, buildNotification())
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        private const val CHANNEL_ID = "photo_transfer"
        private const val NOTIFICATION_ID = 4302
        private const val NOTIFICATION_INTERVAL_MS = 500L
        private const val PROGRESS_UPDATE_INTERVAL_MS = 250L
        private const val PROGRESS_UPDATE_BYTES = 256L * 1024L
        private const val ACTION_CANCEL = "com.darexsh.usb_otg_gallery.CANCEL_TRANSFER"
        private const val EXTRA_DESTINATION = "destination"
        private const val EXTRA_URIS = "uris"
        private const val EXTRA_NAMES = "names"
        private const val EXTRA_SIZES = "sizes"
        private const val EXTRA_OUTPUT_NAMES = "output_names"
        private const val EXTRA_DESTINATION_FOLDERS = "destination_folders"
        private const val EXTRA_ACTIONS = "actions"
        private const val PARTIAL_PREFIX = ".usb-transfer-partial-"
        private const val BACKUP_PREFIX = ".usb-transfer-backup-"

        fun start(context: Context, destination: Uri, files: List<TransferFile>) {
            val intent = Intent(context, TransferService::class.java)
                .putExtra(EXTRA_DESTINATION, destination.toString())
                .putStringArrayListExtra(EXTRA_URIS, ArrayList(files.map(TransferFile::sourceUri)))
                .putStringArrayListExtra(EXTRA_NAMES, ArrayList(files.map(TransferFile::sourceName)))
                .putExtra(EXTRA_SIZES, files.map(TransferFile::sourceSize).toLongArray())
                .putStringArrayListExtra(EXTRA_OUTPUT_NAMES, ArrayList(files.map(TransferFile::destinationName)))
                .putStringArrayListExtra(EXTRA_DESTINATION_FOLDERS, ArrayList(files.map(TransferFile::destinationFolder)))
                .putExtra(EXTRA_ACTIONS, files.map { it.duplicateAction.ordinal }.toIntArray())
            ContextCompat.startForegroundService(context, intent)
        }

        fun cancel(context: Context) {
            context.startService(Intent(context, TransferService::class.java).setAction(ACTION_CANCEL))
        }
    }
}
