package com.snktaxfin.app.ui

import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Paint
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import androidx.core.net.toUri
import com.snktaxfin.app.design.SnkTheme
import com.snktaxfin.app.published.Documents
import com.snktaxfin.app.published.FakeDbbyte
import com.snktaxfin.app.published.INDEX
import com.snktaxfin.app.published.PhoneFiles
import com.snktaxfin.app.published.PublishedFile
import com.snktaxfin.app.published.writeIndex
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h860dp-xhdpi")
class PublishedPageTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @get:Rule val temporary = TemporaryFolder()
    private val service = FakeDbbyte()
    private val activity get() = shadowOf(compose.activity)

    @Before fun phoneFiles() {
        PhoneFiles.folder = temporary.root
        Robolectric.setupContentProvider(PhoneFiles::class.java, "phone")
        // Robolectric's own graphics code crashes if it is first used in the background, as this page does. Phones do not.
        val first = temporary.newFile("first.png").apply { writeBytes(picture()) }
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(first))
    }

    @After fun stop() = service.close()

    /** A made-up page, plainly marked as a sample. */
    private fun picture(): ByteArray {
        val bitmap = Bitmap.createBitmap(1400, 1000, Bitmap.Config.ARGB_8888)
        val paint = Paint().apply { color = Color.DKGRAY; strokeWidth = 12f; textSize = 150f }
        Canvas(bitmap).apply {
            drawColor(Color.WHITE)
            drawText("SAMPLE", 430f, 340f, paint)
            drawRect(40f, 40f, 1360f, 960f, paint.apply { style = Paint.Style.STROKE })
        }
        return ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
    }

    private fun publish() {
        val files = listOf(
            PublishedFile("aaaaaaaa-0000-0000-0000-000000000000.jpg", "Bar Council enrolment", 412_000),
            PublishedFile("bbbbbbbb-0000-0000-0000-000000000000.pdf", "LL.B", 96_000),
            PublishedFile("cccccccc-0000-0000-0000-000000000000.docx.zip", "Papers for a new company", 48_000),
        )
        service.files[files[0].file] = picture()
        service.files[files[1].file] = "not really a PDF".toByteArray()
        service.files[files[2].file] = ByteArrayOutputStream().also { out ->
            ZipOutputStream(out).use { it.putNextEntry(ZipEntry("document.docx")); it.write("the letter".toByteArray()) }
        }.toByteArray()
        service.files[INDEX] = writeIndex(files).toByteArray()
    }

    private fun open(dark: Boolean = false, text: Float = 1f) {
        val documents = Documents(compose.activity.filesDir, service.address, service.server)
        compose.runOnUiThread {
            compose.activity.setContent {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, text)) {
                    SnkTheme(dark) { App(published = { documents }) }
                }
            }
        }
        compose.onNodeWithText("Certificates and documents").performScrollTo().performClick()
    }

    private fun openAsOwner(dark: Boolean = false, text: Float = 1f) {
        open(dark, text)
        tap("Add or change documents")
        waitFor("Owner's documents")
    }

    private fun signIn() {
        compose.onNodeWithContentDescription("Owner's key").performTextInput(" dbk_right ")
        tap("Sign in")
        waitFor("Add documents")
    }

    private fun waitFor(text: String) =
        compose.waitUntil(10_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    private fun tap(text: String) {
        val node = compose.onNodeWithText(text)
        runCatching { node.performScrollTo() }
        node.performClick()
    }

    private fun choose(vararg names: String) {
        val asked = activity.nextStartedActivityForResult.intent
        assertEquals(Intent.ACTION_OPEN_DOCUMENT, asked.action)
        val uris = names.map { "content://phone/$it".toUri() }
        val reply = Intent().setData(uris.first()).apply {
            clipData = ClipData.newRawUri(null, uris.first()).apply { uris.drop(1).forEach { addItem(ClipData.Item(it)) } }
        }
        compose.runOnUiThread { activity.receiveResult(asked, Activity.RESULT_OK, reply) }
    }

    @Test fun `documents are listed and a picture opens and closes`() {
        publish()
        open()
        waitFor("Bar Council enrolment")
        compose.waitUntil(10_000) { service.asked.any { it.endsWith(".jpg") } }
        Thread.sleep(500)
        compose.waitForIdle()
        compose.savePicture("published")
        tap("Bar Council enrolment")
        compose.waitUntil(10_000) { compose.onAllNodes(hasContentDescription("Bar Council enrolment")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Pinch or double-tap to look closer").assertIsDisplayed()
        File("build/pictures/published-viewer.png").outputStream().use {
            compose.onNode(isDialog()).captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        compose.onNodeWithContentDescription("Close").performClick()
        compose.onNodeWithText("Pinch or double-tap to look closer").assertDoesNotExist()
    }

    /** One test, because Android remembers the shared folder of the first test that uses it. */
    @Test fun `other types, and files that cannot be shown, open in another app`() {
        publish()
        open()
        waitFor("Papers for a new company")
        tap("Papers for a new company")
        assertEquals("application/vnd.openxmlformats-officedocument.wordprocessingml.document" to "the letter", handedOver())
        tap("LL.B")
        waitFor("Open in another app")
        tap("Open in another app")
        assertEquals("application/pdf" to "not really a PDF", handedOver())
    }

    /** The type and contents given to the other app, read the way that app would read them. */
    private fun handedOver(): Pair<String?, String> {
        var found: Intent? = null
        compose.waitUntil(10_000) { activity.nextStartedActivity.also { found = it } != null }
        val sent = found!!
        assertEquals(Intent.ACTION_VIEW, sent.action)
        assertTrue(sent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        val text = compose.activity.contentResolver.openInputStream(sent.data!!)!!.use { it.readBytes().decodeToString() }
        return sent.type to text
    }

    @Test fun `without internet it says so, and trying again works`() {
        publish()
        service.up = false
        open(dark = true)
        waitFor("These could not be loaded. Check your internet connection.")
        service.up = true
        tap("Try again")
        waitFor("Bar Council enrolment")
        compose.onNodeWithText("Try again").assertDoesNotExist()
    }

    @Test fun `a wrong key does not get in`() {
        openAsOwner()
        compose.savePicture("owner-sign-in")
        compose.onNodeWithContentDescription("Owner's key").performTextInput("dbk_wrong")
        tap("Sign in")
        waitFor("This key was not accepted. Check that you copied all of it.")
        compose.onNodeWithText("Add documents").assertDoesNotExist()
    }

    @Test fun `the owner adds, renames, replaces and deletes, and clients see it`() {
        File(temporary.root, "Degree.png").writeBytes(picture())
        File(temporary.root, "Rates.xlsx").writeText("numbers")
        File(temporary.root, "New.pdf").writeText("newer")
        service.files[INDEX] = writeIndex(emptyList()).toByteArray()
        openAsOwner()
        signIn()
        waitFor("No documents yet.")

        tap("Add documents")
        choose("Degree.png", "Rates.xlsx")
        waitFor("Rates")
        waitFor("Add documents")

        tap("Degree")
        compose.savePicture("owner")
        compose.onNodeWithContentDescription("Name clients see").performTextReplacement("LL.B degree")
        tap("Save name")
        waitFor("LL.B degree")
        waitFor("Add documents")

        tap("Rates")
        tap("Replace file")
        choose("New.pdf")
        waitFor("PDF, 5 bytes")
        waitFor("Add documents")

        tap("LL.B degree")
        tap("Delete")
        assertEquals("nothing is deleted by the first tap", 3, service.files.size)
        tap("Yes, delete")
        compose.waitUntil(10_000) { compose.onAllNodes(hasText("LL.B degree")).fetchSemanticsNodes().isEmpty() }

        compose.onNodeWithContentDescription("Back").performClick()
        waitFor("Add or change documents")
        waitFor("Rates")
        compose.onNodeWithText("PDF, 5 bytes").assertExists()
        compose.onNodeWithText("LL.B degree").assertDoesNotExist()
        assertEquals("only the list and one file are left", 2, service.files.size)
    }

    @Test fun `the owner stays signed in until signing out or the key is cancelled`() {
        service.files[INDEX] = writeIndex(emptyList()).toByteArray()
        openAsOwner()
        signIn()
        compose.onNodeWithContentDescription("Back").performClick()
        tap("Add or change documents")
        waitFor("No documents yet.")
        service.key = "dbk_new"
        compose.onNodeWithContentDescription("Back").performClick()
        tap("Add or change documents")
        waitFor("This key was not accepted. Check that you copied all of it.")
        service.key = "dbk_right"
        signIn()
        waitFor("No documents yet.")
        tap("Sign out on this phone")
        waitFor("Sign in")
    }

    @Test fun `anyone can practise without a key, and nothing leaves the phone`() {
        File(temporary.root, "Degree.png").writeBytes(picture())
        openAsOwner(dark = true)
        val before = service.asked.size
        tap("Practise")
        waitFor("You are practising. Nothing here is published.")
        waitFor("No documents yet.")
        tap("Add documents")
        choose("Degree.png")
        waitFor("Degree")
        waitFor("Add documents")
        tap("Degree")
        compose.savePicture("owner-practice-dark")
        assertEquals(before, service.asked.size)
        tap("Stop practising")
        waitFor("Sign in")
    }

    @Config(qualifiers = "w320dp-h2000dp-xhdpi")
    @Test fun `everything fits on a small phone with very large text`() {
        File(temporary.root, "Bar Council of Punjab and Haryana enrolment.png").writeBytes(picture())
        openAsOwner(text = 2f)
        compose.savePicture("small-owner-sign-in")
        tap("Practise")
        waitFor("No documents yet.")
        tap("Add documents")
        choose("Bar Council of Punjab and Haryana enrolment.png")
        waitFor("Bar Council of Punjab and Haryana enrolment")
        waitFor("Add documents")
        tap("Bar Council of Punjab and Haryana enrolment")
        compose.savePicture("small-owner")
    }
}
