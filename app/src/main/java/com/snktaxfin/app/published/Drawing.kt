package com.snktaxfin.app.published

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.pdf.PdfRenderer
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.graphics.createBitmap
import java.io.File
import java.io.IOException

/** How many pages a picture or PDF has. */
fun pagesIn(file: PublishedFile, copy: File): Int = if (file.isPdf) withPdf(copy) { it.pageCount } else 1

/** One page, about [width] pixels wide. Fails for damaged files and for PDFs with a password. */
fun drawPage(file: PublishedFile, copy: File, page: Int, width: Int): Bitmap =
    if (file.isPdf) drawPdf(copy, page, width) else drawPicture(copy, width)

private fun <T> withPdf(copy: File, use: (PdfRenderer) -> T): T =
    ParcelFileDescriptor.open(copy, ParcelFileDescriptor.MODE_READ_ONLY).use { PdfRenderer(it).use(use) }

private fun drawPdf(copy: File, page: Int, width: Int): Bitmap = withPdf(copy) { pdf ->
    pdf.openPage(page).use {
        // A page can be a very long strip, so its height is limited too.
        val height = (width.toLong() * it.height / it.width).coerceIn(1, 3L * width).toInt()
        createBitmap(width, height).apply {
            eraseColor(Color.WHITE)
            it.render(this, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        }
    }
}

fun drawPicture(copy: File, width: Int): Bitmap {
    // Turns photos the right way up, which the older decoder does not.
    if (Build.VERSION.SDK_INT >= 28) {
        return ImageDecoder.decodeBitmap(ImageDecoder.createSource(copy)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setTargetSampleSize((info.size.width / width).coerceAtLeast(1))
        }
    }
    val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(copy.path, size)
    val smaller = BitmapFactory.Options().apply { inSampleSize = (size.outWidth / width).coerceAtLeast(1) }
    return BitmapFactory.decodeFile(copy.path, smaller) ?: throw IOException("Not a picture")
}
