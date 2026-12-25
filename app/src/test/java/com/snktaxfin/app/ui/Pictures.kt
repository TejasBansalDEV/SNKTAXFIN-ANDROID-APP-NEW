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
import com.snktaxfin.app.content.Calculator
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

fun ComposeTestRule.savePicture(name: String) {
    val file = File("build/pictures/$name.png").apply { parentFile?.mkdirs() }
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

    private val emi = Route.calculator(Calculator.Emi)
    private val itr = Route.service(Mark.IncomeTax)

    @Test fun home() = shoot("home", Route.Home)
    @Test fun homeDark() = shoot("home-dark", Route.Home, dark = true)
    @Test fun service() = shoot("service", itr)
    @Test fun serviceDark() = shoot("service-dark", itr, dark = true)
    @Test fun emiCalculator() = shoot("emi", emi)
    @Test fun emiDark() = shoot("emi-dark", emi, dark = true)

    @Test fun services() = shoot("services", Route.Services)
    @Test fun tools() = shoot("tools", Route.Tools)
    @Test fun contact() = shoot("contact", Route.Contact)
    @Test fun documents() = shoot("documents", Route.documents(Mark.Gst))
    @Test fun certificates() = shoot("certificates", Route.Certificates)
    @Test fun gst() = shoot("gst", Route.calculator(Calculator.Gst))
    @Test fun sip() = shoot("sip", Route.calculator(Calculator.Sip))
    @Test fun toolsDark() = shoot("tools-dark", Route.Tools, dark = true)
    @Test fun contactDark() = shoot("contact-dark", Route.Contact, dark = true)
    @Test fun documentsDark() = shoot("documents-dark", Route.documents(), dark = true)
    @Config(qualifiers = WHOLE) @Test fun contactWhole() = shoot("whole-contact", Route.Contact)
    @Config(qualifiers = WHOLE) @Test fun documentsWhole() = shoot("whole-documents", Route.documents(Mark.Gst))
    @Config(qualifiers = WHOLE) @Test fun privacyWhole() = shoot("whole-privacy", Route.Privacy)
    @Config(qualifiers = WHOLE) @Test fun eligibilityWhole() = shoot("whole-eligibility", Route.calculator(Calculator.Eligibility))
    @Config(qualifiers = WHOLE) @Test fun gstWhole() = shoot("whole-gst", Route.calculator(Calculator.Gst))
    @Config(qualifiers = WHOLE) @Test fun sipWhole() = shoot("whole-sip", Route.calculator(Calculator.Sip))
    @Config(qualifiers = WHOLE) @Test fun fdWhole() = shoot("whole-fd", Route.calculator(Calculator.FixedDeposit))
    @Config(qualifiers = SMALL) @Test fun servicesSmall() = shoot("small-services", Route.Services, text = 2f)
    @Config(qualifiers = SMALL) @Test fun contactSmall() = shoot("small-contact", Route.Contact, text = 2f)
    @Config(qualifiers = SMALL) @Test fun documentsSmall() = shoot("small-documents", Route.documents(Mark.Gst), text = 2f)
    @Config(qualifiers = SMALL) @Test fun gstSmall() = shoot("small-gst", Route.calculator(Calculator.Gst), text = 2f)
    @Config(qualifiers = SMALL) @Test fun privacySmall() = shoot("small-privacy", Route.Privacy, text = 2f)
    @Config(qualifiers = SMALL) @Test fun certificatesSmall() = shoot("small-certificates", Route.Certificates, text = 2f)

    @Test fun homeHalfScrolled() = shoot("scrolled-half", Route.Home) { scrollBy(90) }
    @Test fun homeScrolled() = shoot("scrolled", Route.Home) { scrollBy(700) }
    @Test fun homeEnd() = shoot("scrolled-end", Route.Home) { scrollBy(5000) }

    private fun scrollBy(dp: Int) {
        compose.onAllNodes(hasScrollAction())[0].performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, dp * 2f) }
        compose.waitForIdle()
    }

    @Test fun emiOpen() = shoot("emi-open", emi) { compose.onNodeWithText("See the working").performClick() }
    @Test fun emiWrong() = shoot("emi-wrong", emi) {
        compose.onNode(hasContentDescription("Loan period") and hasSetTextAction()).performTextReplacement("0")
    }
    @Test fun papersReady() = shoot("papers", itr) {
        compose.onNodeWithText("Proof of investments and deductions").performScrollTo()
        listOf("PAN card", "Aadhaar card", "Form 16 from your employer").forEach { compose.onNodeWithText(it).performClick() }
    }

    @Config(qualifiers = "w360dp-h4200dp-xhdpi") @Test fun homeHuge() = shoot("huge-home", Route.Home, text = 2f)
    @Config(qualifiers = "w360dp-h2600dp-xhdpi") @Test fun serviceHuge() = shoot("huge-service", Route.service(Mark.Loans), text = 2f)
    @Config(qualifiers = "w360dp-h2600dp-xhdpi") @Test fun emiHuge() = shoot("huge-emi", emi, text = 2f)
    @Config(qualifiers = "w360dp-h720dp-xhdpi") @Test fun emi360() = shoot("360-emi", emi) {
        compose.onNode(hasContentDescription("Loan amount") and hasSetTextAction()).performTextReplacement("1000000000")
    }
    @Config(qualifiers = "w360dp-h720dp-xhdpi") @Test fun home360() = shoot("360-home", Route.Home)

    @Config(qualifiers = WHOLE) @Test fun homeWhole() = shoot("whole-home", Route.Home)
    @Config(qualifiers = WHOLE) @Test fun serviceWhole() = shoot("whole-service", itr)
    @Config(qualifiers = WHOLE) @Test fun loansWhole() = shoot("whole-loans", Route.service(Mark.Loans))
    @Config(qualifiers = SMALL) @Test fun homeSmall() = shoot("small-home", Route.Home, text = 1.5f)
    @Config(qualifiers = SMALL) @Test fun serviceSmall() = shoot("small-service", Route.service(Mark.Company), text = 1.5f)
    @Config(qualifiers = SMALL) @Test fun emiSmall() = shoot("small-emi", emi, text = 1.5f)
    @Config(qualifiers = WIDE) @Test fun homeWide() = shoot("wide-home", Route.Home)
}
