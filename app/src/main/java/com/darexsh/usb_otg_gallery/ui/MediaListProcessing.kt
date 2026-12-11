package com.darexsh.usb_otg_gallery.ui

import com.darexsh.usb_otg_gallery.data.PhotoItem
import com.darexsh.usb_otg_gallery.data.PhotoSort
import com.darexsh.usb_otg_gallery.data.photoAlbumIdentity

internal fun filterAndSortPhotos(
    photos: List<PhotoItem>,
    albumId: String?,
    sort: PhotoSort
): List<PhotoItem> {
    val filtered = if (albumId == null) {
        photos
    } else {
        photos.filter { photoAlbumIdentity(it.albumId, it.albumName) == albumId }
    }
    return sortMedia(filtered, sort)
}

internal fun matchingGalleryPhotos(
    photos: List<PhotoItem>,
    libraryPhotos: List<PhotoItem>,
    contentTab: GalleryContentTab,
    searchText: String,
    sort: PhotoSort
): List<PhotoItem> {
    val isVideo = when (contentTab) {
        GalleryContentTab.PHOTOS -> false
        GalleryContentTab.VIDEOS -> true
        GalleryContentTab.ALBUMS -> return emptyList()
    }
    val tabPhotos = photos.filter { it.isVideo == isVideo }
    val query = searchText.trim()
    if (query.isEmpty()) return tabPhotos

    val matching = ArrayList<PhotoItem>()
    val seenUris = HashSet<String>()
    tabPhotos.forEach { photo ->
        if (photo.name.contains(query, ignoreCase = true) && seenUris.add(photo.uri)) {
            matching += photo
        }
    }
    libraryPhotos.forEach { photo ->
        if (photo.isVideo == isVideo &&
            photo.albumName.contains(query, ignoreCase = true) &&
            seenUris.add(photo.uri)
        ) {
            matching += photo
        }
    }
    return sortMedia(matching, sort)
}

internal fun selectedMediaBytes(photos: List<PhotoItem>, selectedIds: Set<Long>): Long =
    photos.asSequence().filter { it.id in selectedIds }.sumOf(PhotoItem::sizeBytes)

private fun sortMedia(photos: List<PhotoItem>, sort: PhotoSort): List<PhotoItem> = when (sort) {
    PhotoSort.NEWEST -> photos.sortedByDescending(PhotoItem::dateEpochMillis)
    PhotoSort.OLDEST -> photos.sortedBy(PhotoItem::dateEpochMillis)
    PhotoSort.NAME -> photos.sortedWith { first, second -> first.name.compareTo(second.name, ignoreCase = true) }
}
