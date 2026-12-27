package com.snktaxfin.app.published

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import androidx.core.graphics.createBitmap
import com.snktaxfin.app.actions.describe
import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** A chosen file made ready to publish. [ending] is "jpg", "pdf" or, for every other type, something like "xlsx.zip". */
class ReadyFile(val content: File, val title: String, val ending: String, val type: String)

class TooLarge : IOException("Larger than the storage service takes")

/** The most that the storage service takes in one file. */
const val LIMIT = 100_000_000L

/**
 * Makes the chosen file ready in [scratch], which is emptied first. Pictures are always saved again as JPEG. That drops
 * the place and time a phone hides in its photos, which must not be published, and turns iPhone photos into a type that
 * every phone can show.
 */
@Throws(IOException::class)
fun makeReady(context: Context, uri: Uri, scratch: File): ReadyFile {
    val name = describe(context, uri).name
    val ending = name.substringAfterLast('.', "").lowercase().takeIf { it.length in 1..8 && it.all { c -> c in 'a'..'z' || c in '0'..'9' } }
    val title = (if (ending == null) name else name.dropLast(ending.length + 1)).trim().ifEmpty { "Document" }
    val type = context.contentResolver.getType(uri).orEmpty()

    scratch.deleteRecursively()
    scratch.mkdirs()
    val chosen = File(scratch, "chosen")
    copy(context, uri, chosen)

    if (type == "application/pdf") return ReadyFile(chosen, title, "pdf", type)
    if (type.startsWith("image/")) {
        val picture = runCatching { drawPicture(chosen, 2400) }.getOrNull()
        if (picture != null) return ReadyFile(File(scratch, "picture").also { saveJpeg(picture, it) }, title, "jpg", "image/jpeg")
    }
    val zip = File(scratch, "zip")
    ZipOutputStream(zip.outputStream().buffered()).use { out ->
        out.putNextEntry(ZipEntry("document." + (ending ?: "file")))
        chosen.inputStream().use { it.copyTo(out) }
    }
    if (zip.length() > LIMIT) throw TooLarge()
    return ReadyFile(zip, title, (ending ?: "file") + ZIP, "application/zip")
}

private fun copy(context: Context, uri: Uri, to: File) {
    val input = try {
        context.contentResolver.openInputStream(uri)
    } catch (e: SecurityException) {
        throw IOException(e)
    } ?: throw IOException("Could not open the file")
    input.use { from ->
        to.outputStream().use { out ->
            val buffer = ByteArray(64 * 1024)
            var total = 0L
            while (true) {
                val read = from.read(buffer)
                if (read < 0) break
                total += read
                if (total > LIMIT) throw TooLarge()
                out.write(buffer, 0, read)
            }
        }
    }
}

private fun saveJpeg(picture: Bitmap, to: File) {
    // JPEG has no see-through parts, and would show them as black.
    val onWhite = createBitmap(picture.width, picture.height)
    Canvas(onWhite).apply {
        drawColor(Color.WHITE)
        drawBitmap(picture, 0f, 0f, null)
    }
    to.outputStream().use { onWhite.compress(Bitmap.CompressFormat.JPEG, 90, it) }
}
