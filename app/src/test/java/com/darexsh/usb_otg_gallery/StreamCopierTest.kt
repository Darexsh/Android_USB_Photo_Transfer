package com.darexsh.usb_otg_gallery

import com.darexsh.usb_otg_gallery.domain.CopyCancelledException
import com.darexsh.usb_otg_gallery.domain.StreamCopier
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException

class StreamCopierTest {
    @Test
    fun copiesOriginalBytesAndReportsProgress() {
        val source = byteArrayOf(0, 1, 2, 3, -1, 12)
        val destination = ByteArrayOutputStream()
        var observed = 0L
        val count = StreamCopier.copy(ByteArrayInputStream(source), destination, source.size.toLong(), { false }) { observed += it }

        assertEquals(source.size.toLong(), count)
        assertEquals(source.size.toLong(), observed)
        assertArrayEquals(source, destination.toByteArray())
    }

    @Test
    fun rejectsCopyWhenByteCountDoesNotMatchSourceSize() {
        assertThrows(IOException::class.java) {
            StreamCopier.copy(ByteArrayInputStream(byteArrayOf(1, 2)), ByteArrayOutputStream(), 3L, { false })
        }
    }

    @Test
    fun cancellationStopsCopyAndReportsCancellation() {
        assertThrows(CopyCancelledException::class.java) {
            StreamCopier.copy(ByteArrayInputStream(byteArrayOf(1, 2)), ByteArrayOutputStream(), -1L, { true })
        }
    }
}
