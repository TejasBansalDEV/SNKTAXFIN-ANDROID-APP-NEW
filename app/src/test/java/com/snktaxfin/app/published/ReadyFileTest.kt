package com.snktaxfin.app.published

import android.content.ContentProvider
import android.content.ContentValues
import android.content.pm.ProviderInfo
import android.database.MatrixCursor
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import androidx.core.net.toUri
import java.io.File
import java.util.zip.ZipInputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class ReadyFileTest {
    @get:Rule val temporary = TemporaryFolder()
    private val context get() = RuntimeEnvironment.getApplication()
    private val scratch by lazy { File(temporary.root, "scratch") }

    @Before fun phoneFiles() {
        PhoneFiles.folder = temporary.root
        Robolectric.buildContentProvider(PhoneFiles::class.java).create(ProviderInfo().apply { authority = "phone" })
    }

    private fun ready(name: String, bytes: ByteArray): ReadyFile {
        File(temporary.root, name).writeBytes(bytes)
        return makeReady(context, "content://phone/${Uri.encode(name)}".toUri(), scratch)
    }

    private fun inside(file: ReadyFile) = ZipInputStream(file.content.inputStream()).use {
        it.nextEntry
        it.readBytes()
    }

    @Test fun `a PDF is published as it is`() {
        val file = ready("1 Bar Council.v2.PDF", "%PDF-1.7".toByteArray())
        assertEquals(listOf("1 Bar Council.v2", "pdf", "application/pdf"), listOf(file.title, file.ending, file.type))
        assertEquals("%PDF-1.7", file.content.readText())
    }

    @Test fun `a photo loses its hidden place and time`() {
        val picture = File(temporary.root, "plain.png")
        val bitmap = Bitmap.createBitmap(80, 40, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.TRANSPARENT) }
        picture.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        // A PNG text chunk, which is where a picture editor writes such notes.
        val note = "tEXtComment\u0000GPS 30.9010 75.8573".toByteArray(Charsets.ISO_8859_1)
        val crc = java.util.zip.CRC32().apply { update(note) }.value.toInt()
        val chunk = java.nio.ByteBuffer.allocate(note.size + 8).putInt(note.size - 4).put(note).putInt(crc).array()
        val bytes = picture.readBytes()
        val file = ready("Degree.png", bytes.copyOf(33) + chunk + bytes.copyOfRange(33, bytes.size))
        assertEquals(listOf("Degree", "jpg", "image/jpeg"), listOf(file.title, file.ending, file.type))
        assertFalse("GPS" in file.content.readText(Charsets.ISO_8859_1))
        val shown = BitmapFactory.decodeFile(file.content.path)
        assertEquals(80 to 40, shown.width to shown.height)
        assertTrue("see-through parts become white, not black", Color.red(shown.getPixel(10, 10)) > 240)
    }

    @Test fun `every other type is wrapped and stays whole`() {
        val bytes = ByteArray(5_000) { it.toByte() }
        for ((name, ending) in listOf("Rates.xlsx" to "xlsx.zip", "Talk.pptx" to "pptx.zip", "Old.zip" to "zip.zip", "Letter" to "file.zip", "LL.B (Hons)" to "file.zip")) {
            val file = ready(name, bytes)
            assertEquals(name, ending, file.ending)
            assertEquals("application/zip", file.type)
            assertArrayEquals(name, bytes, inside(file))
        }
    }

    @Test fun `a picture that cannot be read is wrapped instead`() {
        assertEquals("heic.zip", ready("Broken.heic", "no".toByteArray()).ending)
    }

    @Test fun `a file that is too large is refused`() {
        File(temporary.root, "Film.mp4").outputStream().use { out -> repeat(101) { out.write(ByteArray(1_000_000)) } }
        assertThrows(TooLarge::class.java) { makeReady(context, "content://phone/Film.mp4".toUri(), scratch) }
    }
}

/** The files on a pretend phone. */
class PhoneFiles : ContentProvider() {
    override fun onCreate() = true
    override fun query(uri: Uri, columns: Array<String>?, where: String?, values: Array<String>?, order: String?) =
        MatrixCursor(arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)).apply {
            addRow(arrayOf<Any>(uri.lastPathSegment!!, File(folder, uri.lastPathSegment!!).length()))
        }
    override fun getType(uri: Uri) = when (uri.lastPathSegment!!.substringAfterLast('.').lowercase()) {
        "pdf" -> "application/pdf"
        "png" -> "image/png"
        "heic" -> "image/heic"
        else -> "application/octet-stream"
    }
    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor =
        ParcelFileDescriptor.open(File(folder, uri.lastPathSegment!!), ParcelFileDescriptor.MODE_READ_ONLY)
    override fun insert(uri: Uri, values: ContentValues?) = null
    override fun delete(uri: Uri, where: String?, values: Array<String>?) = 0
    override fun update(uri: Uri, values: ContentValues?, where: String?, args: Array<String>?) = 0

    companion object {
        lateinit var folder: File
    }
}
