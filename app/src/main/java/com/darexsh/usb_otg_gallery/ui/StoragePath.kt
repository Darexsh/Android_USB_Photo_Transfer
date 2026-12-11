package com.darexsh.usb_otg_gallery.ui

import android.net.Uri
import android.provider.DocumentsContract

internal fun externalStoragePath(treeUriString: String?): String? {
    val treeUri = treeUriString?.let(Uri::parse) ?: return null
    if (treeUri.authority != "com.android.externalstorage.documents") return null

    val documentId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: return null
    val separator = documentId.indexOf(':')
    if (separator < 0) return null

    val volumeId = documentId.substring(0, separator).takeIf(String::isNotBlank) ?: return null
    val volumeRoot = if (volumeId.equals("primary", ignoreCase = true)) {
        "/storage/emulated/0"
    } else {
        "/storage/$volumeId"
    }
    val relativePath = documentId.substring(separator + 1).trim('/')
    return if (relativePath.isBlank()) volumeRoot else "$volumeRoot/$relativePath"
}
