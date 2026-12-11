package com.darexsh.usb_otg_gallery.data

data class PhotoItem(
    val id: Long,
    val uri: String,
    val name: String,
    val sizeBytes: Long,
    val dateEpochMillis: Long,
    val albumId: String?,
    val albumName: String,
    val width: Int,
    val height: Int,
    val mimeType: String?
) {
    val isVideo: Boolean
        get() = mimeType?.startsWith("video/", ignoreCase = true) == true
}

data class PhotoAlbum(val id: String?, val name: String, val mediaCount: Int)

fun photoAlbumIdentity(albumId: String?, albumName: String): String? = albumId?.let { id ->
    "${id.length}:$id:${albumName.length}:$albumName"
}

enum class PhotoSort { NEWEST, OLDEST, NAME }

enum class DuplicateAction { SKIP, RENAME, REPLACE }

data class TransferFile(
    val sourceUri: String,
    val sourceName: String,
    val sourceSize: Long,
    val destinationName: String,
    val duplicateAction: DuplicateAction,
    val destinationFolder: String = ""
)
