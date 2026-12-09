package com.darexsh.usb_otg_gallery.domain

import com.darexsh.usb_otg_gallery.data.DuplicateAction

object DuplicatePlanner {
    fun uniqueName(sourceName: String, occupiedNames: Set<String>): String {
        if (occupiedNames.none { it.equals(sourceName, ignoreCase = true) }) return sourceName
        val dot = sourceName.lastIndexOf('.')
        val stem = if (dot > 0) sourceName.substring(0, dot) else sourceName
        val extension = if (dot > 0) sourceName.substring(dot) else ""
        var index = 1
        while (occupiedNames.any { it.equals("$stem ($index)$extension", ignoreCase = true) }) index++
        return "$stem ($index)$extension"
    }

    fun actionForName(sourceName: String, occupiedNames: Set<String>, action: DuplicateAction): Pair<String, Boolean> {
        val exists = occupiedNames.any { it.equals(sourceName, ignoreCase = true) }
        return when {
            !exists -> sourceName to false
            action == DuplicateAction.RENAME -> uniqueName(sourceName, occupiedNames) to false
            action == DuplicateAction.REPLACE -> sourceName to true
            else -> sourceName to false
        }
    }
}
