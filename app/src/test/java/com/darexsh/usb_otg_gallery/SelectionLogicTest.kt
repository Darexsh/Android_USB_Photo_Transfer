package com.darexsh.usb_otg_gallery

import com.darexsh.usb_otg_gallery.data.PhotoItem
import com.darexsh.usb_otg_gallery.domain.SelectionLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SelectionLogicTest {
    @Test
    fun togglingAddsAndRemovesAnId() {
        val selected = SelectionLogic.toggle(emptySet(), 7L)
        assertTrue(7L in selected)
        assertFalse(7L in SelectionLogic.toggle(selected, 7L))
    }

    @Test
    fun selectAllAddsVisiblePhotosWithoutRemovingOtherAlbums() {
        val selected = SelectionLogic.selectAll(setOf(99L), listOf(photo(1, 100), photo(2, 200)))
        assertEquals(setOf(1L, 2L, 99L), selected)
    }

    @Test
    fun totalBytesOnlyCountsSelectedPhotos() {
        val total = SelectionLogic.totalBytes(listOf(photo(1, 100), photo(2, 250), photo(3, 500)), setOf(1L, 3L))
        assertEquals(600L, total)
    }

    private fun photo(id: Long, size: Long) = PhotoItem(
        id = id,
        uri = "content://media/external/images/media/$id",
        name = "photo_$id.jpg",
        sizeBytes = size,
        dateEpochMillis = id,
        albumId = "camera",
        albumName = "Camera",
        width = 100,
        height = 100,
        mimeType = "image/jpeg"
    )
}
