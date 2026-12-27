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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.core.net.toUri
import com.snktaxfin.app.design.SnkTheme
import com.snktaxfin.app.published.Documents
import com.snktaxfin.app.published.FakeDbbyte
import com.snktaxfin.app.published.PhoneFiles
import java.io.ByteArrayOutputStream
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Pages that read from and write to the storage service, on a pretend phone with a pretend service. */
abstract class StorageScreens {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @get:Rule val temporary = TemporaryFolder()
    val service = FakeDbbyte()
    val activity get() = shadowOf(compose.activity)

    @Before fun phoneFiles() {
        PhoneFiles.folder = temporary.root
        Robolectric.setupContentProvider(PhoneFiles::class.java, "phone")
        // Robolectric's own graphics code crashes if it is first used in the background, as this page does. Phones do not.
        val first = temporary.newFile("first.png").apply { writeBytes(picture()) }
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(first))
    }

    @After fun stop() = service.close()

    /** A made-up page, plainly marked as a sample. */
    fun picture(): ByteArray {
        val bitmap = Bitmap.createBitmap(1400, 1000, Bitmap.Config.ARGB_8888)
        val paint = Paint().apply { color = Color.DKGRAY; strokeWidth = 12f; textSize = 150f }
        Canvas(bitmap).apply {
            drawColor(Color.WHITE)
            drawText("SAMPLE", 430f, 340f, paint)
            drawRect(40f, 40f, 1360f, 960f, paint.apply { style = Paint.Style.STROKE })
        }
        return ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
    }

    fun open(page: String, dark: Boolean = false, text: Float = 1f) {
        val documents = Documents(compose.activity.filesDir, service.address, service.server)
        compose.runOnUiThread {
            compose.activity.setContent {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, text)) {
                    SnkTheme(dark) { App(published = { documents }) }
                }
            }
        }
        tap(page)
    }

    fun waitFor(text: String) =
        compose.waitUntil(10_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    fun tap(text: String) {
        val node = compose.onNodeWithText(text)
        runCatching { node.performScrollTo() }
        node.performClick()
    }

    fun tapNamed(name: String) = compose.onNodeWithContentDescription(name).performClick()

    fun choose(vararg names: String) {
        val asked = activity.nextStartedActivityForResult.intent
        assertEquals(Intent.ACTION_OPEN_DOCUMENT, asked.action)
        val uris = names.map { "content://phone/$it".toUri() }
        val reply = Intent().setData(uris.first()).apply {
            clipData = ClipData.newRawUri(null, uris.first()).apply { uris.drop(1).forEach { addItem(ClipData.Item(it)) } }
        }
        compose.runOnUiThread { activity.receiveResult(asked, Activity.RESULT_OK, reply) }
    }
}
