package com.darexsh.usb_otg_gallery.domain

import com.darexsh.usb_otg_gallery.data.PhotoItem

object SelectionLogic {
    fun toggle(current: Set<Long>, id: Long): Set<Long> =
        if (id in current) current - id else current + id

    fun selectAll(current: Set<Long>, visiblePhotos: List<PhotoItem>): Set<Long> =
        current + visiblePhotos.map(PhotoItem::id)

    fun totalBytes(photos: List<PhotoItem>, selectedIds: Set<Long>): Long =
        photos.asSequence().filter { it.id in selectedIds }.sumOf(PhotoItem::sizeBytes)
}
