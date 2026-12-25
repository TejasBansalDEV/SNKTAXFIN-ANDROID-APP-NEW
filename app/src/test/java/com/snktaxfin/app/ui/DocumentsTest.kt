package com.snktaxfin.app.ui

import android.app.Activity
import android.content.ContentProvider
import android.content.ContentValues
import android.content.Intent
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.snktaxfin.app.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast

/** Stands in for the phone's file storage. The file name is the last part of its address, and "big" is 30 MB. */
class FakeFiles : ContentProvider() {
    override fun onCreate() = true
    override fun getType(uri: Uri) = if (uri.lastPathSegment!!.endsWith("pdf")) "application/pdf" else "image/jpeg"
    override fun query(uri: Uri, p: Array<String>?, s: String?, a: Array<String>?, o: String?): Cursor =
        MatrixCursor(arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)).apply {
            addRow(arrayOf<Any?>(uri.lastPathSegment, if ("big" in uri.lastPathSegment!!) 30_000_000L else 1_200_000L))
        }
    override fun insert(uri: Uri, values: ContentValues?) = null
    override fun delete(uri: Uri, s: String?, a: Array<String>?) = 0
    override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<String>?) = 0
}

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h860dp-xhdpi")
class DocumentsTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val activity get() = shadowOf(compose.activity)

    @Before fun files() {
        Robolectric.setupContentProvider(FakeFiles::class.java, "files.test")
    }

    private fun openFromGst() {
        compose.onNodeWithText("GST").performScrollTo().performClick()
        compose.onNodeWithText("Send these papers").performScrollTo().performClick()
    }

    private fun pick(button: String, vararg names: String): List<Uri> {
        compose.onNodeWithText(button).performScrollToIfNeeded().performClick()
        val asked = activity.nextStartedActivityForResult.intent
        assertEquals(Intent.ACTION_OPEN_DOCUMENT, asked.action)
        val uris = names.map { Uri.parse("content://files.test/$it") }
        val reply = Intent().apply {
            clipData = android.content.ClipData.newRawUri(null, uris.first()).apply { uris.drop(1).forEach { addItem(android.content.ClipData.Item(it)) } }
        }
        compose.runOnUiThread { activity.receiveResult(asked, Activity.RESULT_OK, reply) }
        compose.waitUntil(5_000) { runCatching { compose.onNodeWithText(names.last()).assertExists() }.isSuccess }
        return uris
    }

    private fun androidx.compose.ui.test.SemanticsNodeInteraction.performScrollToIfNeeded() =
        also { runCatching { performScrollTo() } }

    @Suppress("DEPRECATION")
    @Test fun `email goes to SNK with every file attached and readable`() {
        openFromGst()
        val uris = pick("Choose files", "GST registration.pdf", "photo.jpg")
        compose.onNodeWithText("2 files").assertIsDisplayed()
        compose.onNodeWithText("Ready to send, 2.4 MB").assertIsDisplayed()
        compose.savePicture("documents-ready")
        compose.onNodeWithText("Send by email").performClick()

        val sent = activity.nextStartedActivity
        assertEquals(Intent.ACTION_SEND_MULTIPLE, sent.action)
        assertEquals("mailto:", sent.selector!!.dataString)
        assertEquals(listOf("snktaxfin@gmail.com"), sent.getStringArrayExtra(Intent.EXTRA_EMAIL)!!.toList())
        assertEquals("Papers for SNK Tax Fin: GST", sent.getStringExtra(Intent.EXTRA_SUBJECT))
        assertEquals(uris, sent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM))
        assertEquals(2, sent.clipData!!.itemCount)
        assertTrue(sent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertEquals("*/*", sent.type)
    }

    @Suppress("DEPRECATION")
    @Test fun `one file goes to WhatsApp on its own`() {
        openFromGst()
        val (pdf) = pick("Choose files", "bills.pdf")
        compose.onNodeWithText("Send on WhatsApp").performClick()
        val sent = activity.nextStartedActivity
        assertEquals(Intent.ACTION_SEND, sent.action)
        assertEquals("com.whatsapp", sent.`package`)
        assertEquals("application/pdf", sent.type)
        assertEquals(pdf, sent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))
    }

    @Test fun `without WhatsApp it says so`() {
        openFromGst()
        pick("Choose files", "bills.pdf")
        shadowOf(compose.activity.application).checkActivities(true)
        compose.onNodeWithText("Send on WhatsApp").performClick()
        assertEquals("WhatsApp could not be opened. The number is 94635 80756.", ShadowToast.getTextOfLatestToast())
    }

    @Test fun `files can be added, removed and survive a rotation`() {
        openFromGst()
        pick("Choose files", "bills.pdf")
        pick("Add more files", "bills.pdf", "photo.jpg")
        compose.onNodeWithText("2 files").assertExists()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("2 files").assertExists()
        // Names are read again in the background.
        compose.waitUntil(5_000) { runCatching { compose.onNodeWithText("bills.pdf").assertExists() }.isSuccess }
        compose.onNodeWithContentDescription("Remove bills.pdf").performScrollTo().performClick()
        compose.onNodeWithText("1 file").assertExists()
        compose.onNodeWithContentDescription("Remove photo.jpg").performScrollTo().performClick()
        compose.onNodeWithText("No files yet").assertExists()
        compose.onNodeWithText("Choose files").assertIsDisplayed()
    }

    @Test fun `leaving the page forgets the files`() {
        openFromGst()
        pick("Choose files", "bills.pdf")
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Send these papers").performScrollTo().performClick()
        compose.onNodeWithText("No files yet").assertExists()
    }

    @Config(qualifiers = STORE_PHONE) @Test fun `store picture of chosen files`() {
        openFromGst()
        pick("Choose files", "GST registration.pdf", "Shop address.jpg")
        compose.savePicture("phone-3-send-papers", STORE)
    }

    @Test fun `closing the picker changes nothing`() {
        openFromGst()
        compose.onNodeWithText("Choose files").performClick()
        val asked = activity.nextStartedActivityForResult.intent
        compose.runOnUiThread { activity.receiveResult(asked, Activity.RESULT_CANCELED, null) }
        compose.onNodeWithText("No files yet").assertExists()
        compose.onNodeWithText("Send by email").assertDoesNotExist()
    }

    @Test fun `warns when an email would be too big`() {
        openFromGst()
        pick("Choose files", "big.pdf")
        compose.onNodeWithText("This is more than most email apps take", substring = true).assertExists()
    }

    @Test fun `opens with the service already chosen`() {
        openFromGst()
        compose.onNodeWithText("GST").performScrollTo().assertIsSelected()
    }
}
