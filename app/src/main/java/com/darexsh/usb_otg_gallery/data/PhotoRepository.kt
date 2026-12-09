package com.darexsh.usb_otg_gallery.data

import android.content.ContentResolver
import android.content.ContentUris
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PhotoRepository(private val resolver: ContentResolver) {
    suspend fun loadPhotos(): List<PhotoItem> = withContext(Dispatchers.IO) {
        val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATE_TAKEN,
            MediaStore.Images.Media.DATE_MODIFIED,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.BUCKET_ID,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.MIME_TYPE
        )
        val output = ArrayList<PhotoItem>()
        resolver.query(collection, projection, null, null, "${MediaStore.Images.Media.DATE_MODIFIED} DESC")
            ?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                val takenColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
                val modifiedColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_MODIFIED)
                val addedColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                val bucketIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_ID)
                val bucketNameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
                val widthColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                val heightColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
                val mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val taken = cursor.getLong(takenColumn)
                    val modified = cursor.getLong(modifiedColumn)
                    val added = cursor.getLong(addedColumn)
                    val albumName = cursor.getString(bucketNameColumn).orEmpty()
                    output += PhotoItem(
                        id = id,
                        uri = ContentUris.withAppendedId(collection, id).toString(),
                        name = cursor.getString(nameColumn) ?: "image_$id",
                        sizeBytes = cursor.getLong(sizeColumn).coerceAtLeast(0L),
                        dateEpochMillis = when {
                            taken > 0L -> taken
                            modified > 0L -> modified * 1_000L
                            else -> added * 1_000L
                        },
                        albumId = cursor.getString(bucketIdColumn),
                        albumName = albumName,
                        width = cursor.getInt(widthColumn).coerceAtLeast(0),
                        height = cursor.getInt(heightColumn).coerceAtLeast(0),
                        mimeType = cursor.getString(mimeColumn)
                    )
                }
            }
        output.sortedByDescending(PhotoItem::dateEpochMillis)
    }

    fun albums(photos: List<PhotoItem>): List<PhotoAlbum> = photos
        .mapNotNull { photo -> photoAlbumIdentity(photo.albumId, photo.albumName)?.let { it to photo } }
        .groupBy({ it.first }, { it.second })
        .map { (id, items) -> PhotoAlbum(id, items.first().albumName, items.size) }
        .sortedBy { it.name.lowercase() }
}
