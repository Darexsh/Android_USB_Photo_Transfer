package com.darexsh.usb_otg_gallery.service

import com.darexsh.usb_otg_gallery.data.TransferFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class FailedTransfer(val file: TransferFile, val reason: TransferFailureReason)

enum class TransferFailureReason { SOURCE_UNAVAILABLE, DESTINATION_UNAVAILABLE, COPY_FAILED }

data class TransferSnapshot(
    val running: Boolean = false,
    val finished: Boolean = false,
    val cancelled: Boolean = false,
    val totalFiles: Int = 0,
    val completedFiles: Int = 0,
    val successfulFiles: Int = 0,
    val skippedFiles: Int = 0,
    val failedFiles: List<FailedTransfer> = emptyList(),
    val currentName: String = "",
    val currentFileBytes: Long = 0L,
    val copiedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val startedAtMillis: Long = 0L,
    val destinationName: String = "",
    val destinationUri: String? = null
)

object TransferStateStore {
    private val mutableState = MutableStateFlow(TransferSnapshot())
    val state: StateFlow<TransferSnapshot> = mutableState.asStateFlow()

    fun publish(snapshot: TransferSnapshot) {
        mutableState.value = snapshot
    }
}
