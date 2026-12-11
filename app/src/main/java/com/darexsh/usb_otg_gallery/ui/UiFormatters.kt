package com.darexsh.usb_otg_gallery.ui

import android.text.format.DateUtils
import android.text.format.Formatter
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.darexsh.usb_otg_gallery.R
import com.darexsh.usb_otg_gallery.data.DuplicateAction
import com.darexsh.usb_otg_gallery.data.PhotoSort

@Composable
internal fun sortLabel(sort: PhotoSort): String = when (sort) {
    PhotoSort.NEWEST -> stringResource(R.string.sort_newest)
    PhotoSort.OLDEST -> stringResource(R.string.sort_oldest)
    PhotoSort.NAME -> stringResource(R.string.sort_name)
}

@Composable
internal fun duplicateActionLabel(action: DuplicateAction): String = when (action) {
    DuplicateAction.SKIP -> stringResource(R.string.skip_existing)
    DuplicateAction.RENAME -> stringResource(R.string.rename_copy)
    DuplicateAction.REPLACE -> stringResource(R.string.replace_existing)
}

@Composable
internal fun formatBytes(bytes: Long): String = Formatter.formatShortFileSize(LocalContext.current, bytes)

@Composable
internal fun formatDuration(seconds: Long): String = DateUtils.formatElapsedTime(seconds)
