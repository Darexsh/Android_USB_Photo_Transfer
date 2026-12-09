package com.darexsh.usb_otg_gallery

import com.darexsh.usb_otg_gallery.data.DuplicateAction
import com.darexsh.usb_otg_gallery.domain.DuplicatePlanner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DuplicatePlannerTest {
    @Test
    fun renamePreservesExtensionAndChoosesNextAvailableNumber() {
        val name = DuplicatePlanner.uniqueName("IMG_1.JPG", setOf("img_1.jpg", "IMG_1 (1).JPG"))
        assertEquals("IMG_1 (2).JPG", name)
    }

    @Test
    fun renameWorksForNamesWithoutExtension() {
        assertEquals("photo (1)", DuplicatePlanner.uniqueName("photo", setOf("photo")))
    }

    @Test
    fun duplicateActionsKeepSkipAsDefaultAndMarkExplicitReplacement() {
        val occupied = setOf("image.jpg")
        assertEquals("image.jpg" to false, DuplicatePlanner.actionForName("image.jpg", occupied, DuplicateAction.SKIP))
        assertTrue(DuplicatePlanner.actionForName("image.jpg", occupied, DuplicateAction.REPLACE).second)
        assertFalse(DuplicatePlanner.actionForName("image.jpg", occupied, DuplicateAction.RENAME).second)
    }
}
