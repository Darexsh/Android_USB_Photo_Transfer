package com.darexsh.usb_otg_gallery.domain

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

object StreamCopier {
    fun copy(
        input: InputStream,
        output: OutputStream,
        expectedBytes: Long,
        isCancelled: () -> Boolean,
        onBytesCopied: (Long) -> Unit = {}
    ): Long {
        val buffer = ByteArray(COPY_BUFFER_SIZE)
        var copied = 0L
        while (true) {
            if (isCancelled()) throw CopyCancelledException()
            val count = input.read(buffer)
            if (count < 0) break
            if (count == 0) continue
            output.write(buffer, 0, count)
            copied += count
            onBytesCopied(count.toLong())
        }
        output.flush()
        if (isCancelled()) throw CopyCancelledException()
        if (expectedBytes >= 0L && copied != expectedBytes) {
            throw IOException("Copied byte count did not match the source size")
        }
        return copied
    }

    private const val COPY_BUFFER_SIZE = 64 * 1024
}

class CopyCancelledException : IOException("Copy cancelled")
