package com.snktaxfin.app.ui

import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import com.snktaxfin.app.content.INDIA
import com.snktaxfin.app.design.SnkTheme
import com.snktaxfin.app.sheets.Mark
import java.io.File
import java.time.ZonedDateTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val PHONE = "w400dp-h860dp-xhdpi"
private const val WHOLE = "w400dp-h2600dp-xhdpi"
private const val SMALL = "w320dp-h2600dp-xhdpi"
private const val WIDE = "w840dp-h1800dp-xhdpi"

fun ComposeTestRule.savePicture(name: String, folder: String = "pictures") {
    val file = File("build/$folder/$name.png").apply { parentFile?.mkdirs() }
    file.outputStream().use { onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
}

/** Saves a picture of every screen to app/build/pictures, for a person to look at. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = PHONE)
class Pictures {
    @get:Rule val compose = createComposeRule()

    private fun shoot(name: String, route: Route, dark: Boolean = false, text: Float = 1f, first: () -> Unit = {}) {
        val monday = ZonedDateTime.of(2026, 12, 21, 11, 0, 0, 0, INDIA)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, text)) {
                SnkTheme(dark) { App(route) { monday } }
            }
        }
        first()
        compose.savePicture(name)
    }

    private val itr = Route.service(Mark.IncomeTax)

    @Test fun home() = shoot("home", Route.Home)
    @Test fun homeDark() = shoot("home-dark", Route.Home, dark = true)
    @Test fun service() = shoot("service", itr)
    @Test fun serviceDark() = shoot("service-dark", itr, dark = true)

    @Test fun services() = shoot("services", Route.Services)
    @Test fun contact() = shoot("contact", Route.Contact)
    @Test fun documents() = shoot("documents", Route.documents(Mark.Gst))
    @Test fun gst() = shoot("gst", Route.Gst)
    @Test fun gstDark() = shoot("gst-dark", Route.Gst, dark = true)
    @Test fun contactDark() = shoot("contact-dark", Route.Contact, dark = true)
    @Test fun documentsDark() = shoot("documents-dark", Route.documents(), dark = true)
    @Test fun gstPage() = shoot("gst-page", Route.GstFromService)
    @Config(qualifiers = WHOLE) @Test fun contactWhole() = shoot("whole-contact", Route.Contact)
    @Config(qualifiers = WHOLE) @Test fun documentsWhole() = shoot("whole-documents", Route.documents(Mark.Gst))
    @Config(qualifiers = WHOLE) @Test fun privacyWhole() = shoot("whole-privacy", Route.Privacy)
    @Config(qualifiers = WHOLE) @Test fun gstWhole() = shoot("whole-gst", Route.Gst)
    @Config(qualifiers = SMALL) @Test fun servicesSmall() = shoot("small-services", Route.Services, text = 2f)
    @Config(qualifiers = SMALL) @Test fun contactSmall() = shoot("small-contact", Route.Contact, text = 2f)
    @Config(qualifiers = SMALL) @Test fun documentsSmall() = shoot("small-documents", Route.documents(Mark.Gst), text = 2f)
    @Config(qualifiers = SMALL) @Test fun gstSmall() = shoot("small-gst", Route.Gst, text = 2f)
    @Config(qualifiers = SMALL) @Test fun privacySmall() = shoot("small-privacy", Route.Privacy, text = 2f)

    @Test fun homeHalfScrolled() = shoot("scrolled-half", Route.Home) { scrollBy(90) }
    @Test fun homeScrolled() = shoot("scrolled", Route.Home) { scrollBy(700) }
    @Test fun homeEnd() = shoot("scrolled-end", Route.Home) { scrollBy(5000) }

    private fun scrollBy(dp: Int) {
        compose.onAllNodes(hasScrollAction())[0].performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, dp * 2f) }
        compose.waitForIdle()
    }

    @Test fun gstOpen() = shoot("gst-open", Route.Gst) { compose.onNodeWithText("See the working").performClick() }
    @Test fun gstWrong() = shoot("gst-wrong", Route.Gst) {
        compose.onNode(hasContentDescription("Price before GST") and hasSetTextAction()).performTextReplacement("0")
    }
    @Test fun papersReady() = shoot("papers", itr) {
        compose.onNodeWithText("Proof of the deductions you claim").performScrollTo()
        listOf("PAN card", "Aadhaar card", "Form 16 from your employer").forEach { compose.onNodeWithText(it).performClick() }
    }

    @Config(qualifiers = "w360dp-h4200dp-xhdpi") @Test fun homeHuge() = shoot("huge-home", Route.Home, text = 2f)
    @Config(qualifiers = "w360dp-h2600dp-xhdpi") @Test fun serviceHuge() = shoot("huge-service", Route.service(Mark.Legal), text = 2f)
    @Config(qualifiers = "w360dp-h720dp-xhdpi") @Test fun gst360() = shoot("360-gst", Route.Gst) {
        compose.onNode(hasContentDescription("Price before GST") and hasSetTextAction()).performTextReplacement("1000000000")
    }
    @Config(qualifiers = "w360dp-h720dp-xhdpi") @Test fun home360() = shoot("360-home", Route.Home)

    @Config(qualifiers = WHOLE) @Test fun homeWhole() = shoot("whole-home", Route.Home)
    @Config(qualifiers = WHOLE) @Test fun serviceWhole() = shoot("whole-service", itr)
    @Config(qualifiers = SMALL) @Test fun homeSmall() = shoot("small-home", Route.Home, text = 1.5f)
    @Config(qualifiers = SMALL) @Test fun serviceSmall() = shoot("small-service", Route.service(Mark.Company), text = 1.5f)
    @Config(qualifiers = WIDE) @Test fun homeWide() = shoot("wide-home", Route.Home)
}
