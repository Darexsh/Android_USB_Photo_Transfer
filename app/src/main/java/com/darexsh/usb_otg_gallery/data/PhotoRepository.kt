package com.darexsh.usb_otg_gallery.data

import android.content.ContentResolver
import android.content.ContentUris
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PhotoRepository(private val resolver: ContentResolver) {
    suspend fun loadPhotos(): List<PhotoItem> = withContext(Dispatchers.IO) {
        (queryImages() + queryVideos()).sortedByDescending(PhotoItem::dateEpochMillis)
    }

    fun albums(photos: List<PhotoItem>): List<PhotoAlbum> = photos
        .mapNotNull { item -> photoAlbumIdentity(item.albumId, item.albumName)?.let { it to item } }
        .groupBy({ it.first }, { it.second })
        .map { (id, items) -> PhotoAlbum(id, items.first().albumName, items.size) }
        .sortedWith { first, second -> first.name.compareTo(second.name, ignoreCase = true) }

    private fun queryImages() = queryMedia(
        collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
        isVideo = false,
        idColumn = MediaStore.Images.Media._ID,
        nameColumn = MediaStore.Images.Media.DISPLAY_NAME,
        sizeColumn = MediaStore.Images.Media.SIZE,
        dateTakenColumn = MediaStore.Images.Media.DATE_TAKEN,
        dateModifiedColumn = MediaStore.Images.Media.DATE_MODIFIED,
        dateAddedColumn = MediaStore.Images.Media.DATE_ADDED,
        bucketIdColumn = MediaStore.Images.Media.BUCKET_ID,
        bucketNameColumn = MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
        widthColumn = MediaStore.Images.Media.WIDTH,
        heightColumn = MediaStore.Images.Media.HEIGHT,
        mimeTypeColumn = MediaStore.Images.Media.MIME_TYPE
    )

    private fun queryVideos() = queryMedia(
        collection = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
        isVideo = true,
        idColumn = MediaStore.Video.Media._ID,
        nameColumn = MediaStore.Video.Media.DISPLAY_NAME,
        sizeColumn = MediaStore.Video.Media.SIZE,
        dateTakenColumn = MediaStore.Video.Media.DATE_TAKEN,
        dateModifiedColumn = MediaStore.Video.Media.DATE_MODIFIED,
        dateAddedColumn = MediaStore.Video.Media.DATE_ADDED,
        bucketIdColumn = MediaStore.Video.Media.BUCKET_ID,
        bucketNameColumn = MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
        widthColumn = MediaStore.Video.Media.WIDTH,
        heightColumn = MediaStore.Video.Media.HEIGHT,
        mimeTypeColumn = MediaStore.Video.Media.MIME_TYPE
    )

    private fun queryMedia(
        collection: android.net.Uri,
        isVideo: Boolean,
        idColumn: String,
        nameColumn: String,
        sizeColumn: String,
        dateTakenColumn: String,
        dateModifiedColumn: String,
        dateAddedColumn: String,
        bucketIdColumn: String,
        bucketNameColumn: String,
        widthColumn: String,
        heightColumn: String,
        mimeTypeColumn: String
    ): List<PhotoItem> {
        val projection = arrayOf(
            idColumn,
            nameColumn,
            sizeColumn,
            dateTakenColumn,
            dateModifiedColumn,
            dateAddedColumn,
            bucketIdColumn,
            bucketNameColumn,
            widthColumn,
            heightColumn,
            mimeTypeColumn
        )

        return try {
            val output = ArrayList<PhotoItem>()
            resolver.query(collection, projection, null, null, "$dateModifiedColumn DESC")?.use { cursor ->
                val idIndex = cursor.getColumnIndexOrThrow(idColumn)
                val nameIndex = cursor.getColumnIndexOrThrow(nameColumn)
                val sizeIndex = cursor.getColumnIndexOrThrow(sizeColumn)
                val takenIndex = cursor.getColumnIndexOrThrow(dateTakenColumn)
                val modifiedIndex = cursor.getColumnIndexOrThrow(dateModifiedColumn)
                val addedIndex = cursor.getColumnIndexOrThrow(dateAddedColumn)
                val bucketIdIndex = cursor.getColumnIndexOrThrow(bucketIdColumn)
                val bucketNameIndex = cursor.getColumnIndexOrThrow(bucketNameColumn)
                val widthIndex = cursor.getColumnIndexOrThrow(widthColumn)
                val heightIndex = cursor.getColumnIndexOrThrow(heightColumn)
                val mimeTypeIndex = cursor.getColumnIndexOrThrow(mimeTypeColumn)

                while (cursor.moveToNext()) {
                    val mediaId = cursor.getLong(idIndex)
                    val taken = cursor.getLong(takenIndex)
                    val modified = cursor.getLong(modifiedIndex)
                    val added = cursor.getLong(addedIndex)
                    val mimeType = cursor.getString(mimeTypeIndex)?.takeIf(String::isNotBlank)
                        ?: if (isVideo) "video/*" else null
                    output += PhotoItem(
                        id = if (isVideo) Long.MIN_VALUE + mediaId else mediaId,
                        uri = ContentUris.withAppendedId(collection, mediaId).toString(),
                        name = cursor.getString(nameIndex) ?: if (isVideo) "video_$mediaId" else "image_$mediaId",
                        sizeBytes = cursor.getLong(sizeIndex).coerceAtLeast(0L),
                        dateEpochMillis = when {
                            taken > 0L -> taken
                            modified > 0L -> modified * 1_000L
                            else -> added * 1_000L
                        },
                        albumId = cursor.getString(bucketIdIndex),
                        albumName = cursor.getString(bucketNameIndex).orEmpty(),
                        width = cursor.getInt(widthIndex).coerceAtLeast(0),
                        height = cursor.getInt(heightIndex).coerceAtLeast(0),
                        mimeType = mimeType
                    )
                }
            }
            output
        } catch (_: SecurityException) {
            emptyList()
        }
    }
}
