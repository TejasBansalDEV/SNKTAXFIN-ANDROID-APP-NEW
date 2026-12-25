package com.snktaxfin.app.actions

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.util.Locale

/** A file the client chose. Only its name and size are read; its contents stay where they are. */
data class PickedFile(val uri: Uri, val name: String, val bytes: Long?)

/** Asks the app that holds the file, which can be slow for cloud files, so never call this on the main thread. */
fun describe(context: Context, uri: Uri): PickedFile {
    val fallback = PickedFile(uri, uri.lastPathSegment?.substringAfterLast('/') ?: "File", null)
    return runCatching {
        val columns = arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
        context.contentResolver.query(uri, columns, null, null, null)?.use { row ->
            if (!row.moveToFirst()) return@use fallback
            val name = row.getColumnIndex(OpenableColumns.DISPLAY_NAME).takeIf { it >= 0 && !row.isNull(it) }?.let(row::getString)
            val size = row.getColumnIndex(OpenableColumns.SIZE).takeIf { it >= 0 && !row.isNull(it) }?.let(row::getLong)
            PickedFile(uri, name ?: fallback.name, size)
        } ?: fallback
    }.getOrDefault(fallback)
}

/** 2400000 bytes reads as "2.4 MB". Counted in thousands, as Android's own file list does. */
fun fileSize(bytes: Long): String = when {
    bytes >= 1_000_000 -> String.format(Locale.ENGLISH, "%.1f MB", bytes / 1_000_000.0)
    bytes >= 1_000 -> "${bytes / 1_000} KB"
    else -> "$bytes bytes"
}

/** Most email apps refuse more than about this much in one message. */
const val EMAIL_LIMIT = 25_000_000L
