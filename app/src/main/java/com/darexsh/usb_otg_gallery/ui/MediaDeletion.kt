package com.darexsh.usb_otg_gallery.ui

import android.app.RecoverableSecurityException
import android.content.ContentResolver
import android.content.IntentSender
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.items
import com.darexsh.usb_otg_gallery.R
import com.darexsh.usb_otg_gallery.data.PhotoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val MEDIASTORE_DELETE_BATCH_SIZE = 2_000

internal suspend fun deletePhoneMedia(
    resolver: ContentResolver,
    items: List<PhotoItem>,
    requestConsent: suspend (IntentSender) -> Boolean
): DeleteOperationResult {
    val deletedIds = linkedSetOf<Long>()
    var failedCount = 0

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        for (batch in items.chunked(MEDIASTORE_DELETE_BATCH_SIZE)) {
            val request = runCatching {
                withContext(Dispatchers.IO) {
                    MediaStore.createDeleteRequest(
                        resolver,
                        batch.mapTo(linkedSetOf()) { Uri.parse(it.uri) }
                    )
                }
            }.getOrNull()
            if (request == null) {
                failedCount += items.size - deletedIds.size
                break
            }
            if (!requestConsent(request.intentSender)) {
                return DeleteOperationResult(deletedIds, failedCount, cancelled = true)
            }
            deletedIds += batch.map(PhotoItem::id)
        }
        return DeleteOperationResult(deletedIds, failedCount)
    }

    for (item in items) {
        val uri = Uri.parse(item.uri)
        try {
            val deleted = withContext(Dispatchers.IO) { resolver.delete(uri, null, null) > 0 }
            if (deleted) deletedIds += item.id else failedCount++
        } catch (recoverable: RecoverableSecurityException) {
            if (!requestConsent(recoverable.userAction.actionIntent.intentSender)) {
                return DeleteOperationResult(deletedIds, failedCount, cancelled = true)
            }
            val deleted = runCatching {
                withContext(Dispatchers.IO) { resolver.delete(uri, null, null) > 0 }
            }.getOrDefault(false)
            if (deleted) deletedIds += item.id else failedCount++
        } catch (_: Exception) {
            failedCount++
        }
    }
    return DeleteOperationResult(deletedIds, failedCount)
}
