package com.snktaxfin.app.ui

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.snktaxfin.app.published.INDEX
import com.snktaxfin.app.published.PublishedFile
import com.snktaxfin.app.published.writeIndex
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h860dp-xhdpi")
class PublishedPageTest : StorageScreens() {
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

    private fun openAsOwner(dark: Boolean = false, text: Float = 1f) {
        open("Certificates and documents", dark, text)
        tap("Add or change documents")
        waitFor("Owner's documents")
    }

    private fun signIn() {
        compose.onNodeWithContentDescription("Owner's key").performTextInput(" dbk_right ")
        tap("Sign in")
        waitFor("Add for everyone")
    }

    @Test fun `documents are listed and a picture opens and closes`() {
        publish()
        open("Certificates and documents")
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
        open("Certificates and documents")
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
        open("Certificates and documents", dark = true)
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
        compose.onNodeWithText("Add for everyone").assertDoesNotExist()
    }

    @Test fun `the owner adds, renames, replaces and deletes, and clients see it`() {
        File(temporary.root, "Degree.png").writeBytes(picture())
        File(temporary.root, "Rates.xlsx").writeText("numbers")
        File(temporary.root, "New.pdf").writeText("newer")
        service.files[INDEX] = writeIndex(emptyList()).toByteArray()
        openAsOwner()
        signIn()
        waitFor("No documents yet.")

        tap("Add for everyone")
        choose("Degree.png", "Rates.xlsx")
        waitFor("Rates")
        waitFor("Add for everyone")

        tap("Degree")
        compose.savePicture("owner")
        compose.onNodeWithContentDescription("Name clients see").performTextReplacement("LL.B degree")
        tap("Save name")
        waitFor("LL.B degree")
        waitFor("Add for everyone")

        tap("Rates")
        tap("Replace file")
        choose("New.pdf")
        waitFor("PDF, 5 bytes")
        waitFor("Add for everyone")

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
        tap("Add for everyone")
        choose("Degree.png")
        waitFor("Degree")
        waitFor("Add for everyone")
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
        tap("Add for everyone")
        choose("Bar Council of Punjab and Haryana enrolment.png")
        waitFor("Bar Council of Punjab and Haryana enrolment")
        waitFor("Add for everyone")
        tap("Bar Council of Punjab and Haryana enrolment")
        compose.savePicture("small-owner")
    }
}
