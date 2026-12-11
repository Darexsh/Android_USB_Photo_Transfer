package com.darexsh.usb_otg_gallery.data

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.ArrayDeque

data class UsbTransferFolders(val photosName: String, val videosName: String)

class UsbPhotoRepository(context: Context) {
    private val appContext = context.applicationContext
    private val resolver: ContentResolver = appContext.contentResolver

    suspend fun isRootAccessible(treeUri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val root = DocumentFile.fromTreeUri(appContext, treeUri)
            root != null && root.exists() && root.isDirectory && root.canRead()
        }.getOrDefault(false)
    }

    suspend fun ensureTransferFolders(treeUri: Uri): UsbTransferFolders? = withContext(Dispatchers.IO) {
        runCatching {
            val root = DocumentFile.fromTreeUri(appContext, treeUri) ?: return@runCatching null
            if (!root.exists() || !root.isDirectory || !root.canWrite()) return@runCatching null

            val children = root.listFiles().toList()
            fun getOrCreateDirectory(requestedName: String): DocumentFile? {
                val existing = children.firstOrNull {
                    it.name?.equals(requestedName, ignoreCase = true) == true
                }
                if (existing != null) {
                    return existing.takeIf { it.isDirectory && it.exists() && it.canWrite() }
                }
                return root.createDirectory(requestedName)
                    ?.takeIf { it.exists() && it.isDirectory && it.canWrite() }
            }

            val photos = getOrCreateDirectory(PHOTOS_FOLDER_NAME) ?: return@runCatching null
            val videos = getOrCreateDirectory(VIDEOS_FOLDER_NAME) ?: return@runCatching null
            UsbTransferFolders(
                photosName = photos.name?.takeIf(String::isNotBlank) ?: PHOTOS_FOLDER_NAME,
                videosName = videos.name?.takeIf(String::isNotBlank) ?: VIDEOS_FOLDER_NAME
            )
        }.getOrNull()
    }

    suspend fun loadPhotos(treeUri: Uri): List<PhotoItem> = withContext(Dispatchers.IO) {
        val root = DocumentFile.fromTreeUri(appContext, treeUri)
            ?: throw IllegalStateException("The selected USB folder is unavailable")
        if (!root.exists() || !root.isDirectory || !root.canRead()) {
            throw IllegalStateException("The selected USB folder cannot be read")
        }

        val rootName = root.name?.takeIf(String::isNotBlank) ?: "USB"
        val folders = ArrayDeque<FolderEntry>()
        folders.addLast(FolderEntry(root, rootName, 0))
        val visited = mutableSetOf<String>()
        val output = ArrayList<PhotoItem>()

        while (folders.isNotEmpty()) {
            val (folder, albumName, depth) = folders.removeLast()
            if (!visited.add(folder.uri.toString())) continue

            for (document in folder.listFiles()) {
                if (document.isDirectory) {
                    if (depth < MAX_FOLDER_DEPTH) {
                        val childName = document.name?.takeIf(String::isNotBlank) ?: continue
                        folders.addLast(FolderEntry(document, "$albumName/$childName", depth + 1))
                    }
                    continue
                }

                if (!document.isFile) continue
                val name = document.name?.takeIf(String::isNotBlank) ?: continue
                val mimeType = mediaMimeType(name, document.uri) ?: continue
                val uri = document.uri.toString()
                output += PhotoItem(
                    id = stableId(uri),
                    uri = uri,
                    name = name,
                    sizeBytes = document.length().coerceAtLeast(0L),
                    dateEpochMillis = document.lastModified().coerceAtLeast(0L),
                    albumId = folder.uri.toString(),
                    albumName = albumName,
                    width = 0,
                    height = 0,
                    mimeType = mimeType
                )
            }
        }
        output.sortedByDescending(PhotoItem::dateEpochMillis)
    }

    private fun mediaMimeType(name: String, uri: Uri): String? {
        val extension = name.substringAfterLast('.', "").lowercase()
        val knownMimeType = IMAGE_MIME_TYPES[extension] ?: VIDEO_MIME_TYPES[extension]
            ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
        if (knownMimeType?.startsWith("image/") == true || knownMimeType?.startsWith("video/") == true) return knownMimeType
        return runCatching { resolver.getType(uri) }
            .getOrNull()
            ?.takeIf { it.startsWith("image/", ignoreCase = true) || it.startsWith("video/", ignoreCase = true) }
    }

    private fun stableId(uri: String): Long {
        var hash = -3750763034362895579L
        uri.toByteArray(Charsets.UTF_8).forEach { byte ->
            hash = (hash xor (byte.toLong() and 0xFF)) * 1099511628211L
        }
        return -(hash and Long.MAX_VALUE) - 1L
    }

    private data class FolderEntry(val document: DocumentFile, val albumName: String, val depth: Int)

    private companion object {
        const val PHOTOS_FOLDER_NAME = "Photos"
        const val VIDEOS_FOLDER_NAME = "Videos"
        const val MAX_FOLDER_DEPTH = 24
        val IMAGE_MIME_TYPES = mapOf(
            "jpg" to "image/jpeg",
            "jpeg" to "image/jpeg",
            "png" to "image/png",
            "webp" to "image/webp",
            "heic" to "image/heic",
            "heif" to "image/heif",
            "gif" to "image/gif",
            "bmp" to "image/bmp",
            "tif" to "image/tiff",
            "tiff" to "image/tiff",
            "avif" to "image/avif",
            "dng" to "image/x-adobe-dng",
            "cr2" to "image/x-canon-cr2",
            "cr3" to "image/x-canon-cr3",
            "nef" to "image/x-nikon-nef",
            "arw" to "image/x-sony-arw",
            "orf" to "image/x-olympus-orf",
            "rw2" to "image/x-panasonic-rw2",
            "raf" to "image/x-fuji-raf",
            "pef" to "image/x-pentax-pef",
            "srw" to "image/x-samsung-srw",
            "raw" to "image/x-raw"
        )
        val VIDEO_MIME_TYPES = mapOf(
            "mp4" to "video/mp4",
            "m4v" to "video/x-m4v",
            "mov" to "video/quicktime",
            "3gp" to "video/3gpp",
            "3gpp" to "video/3gpp",
            "3g2" to "video/3gpp2",
            "mkv" to "video/x-matroska",
            "webm" to "video/webm",
            "avi" to "video/x-msvideo",
            "wmv" to "video/x-ms-wmv",
            "flv" to "video/x-flv",
            "mpg" to "video/mpeg",
            "mpeg" to "video/mpeg",
            "m2v" to "video/mpeg",
            "ts" to "video/mp2t",
            "mts" to "video/mp2t",
            "m2ts" to "video/mp2t",
            "vob" to "video/mpeg",
            "ogv" to "video/ogg",
            "hevc" to "video/hevc"
        )
    }
}
