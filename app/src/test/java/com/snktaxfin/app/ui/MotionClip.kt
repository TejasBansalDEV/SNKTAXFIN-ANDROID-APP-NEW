package com.snktaxfin.app.ui

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import com.snktaxfin.app.content.INDIA
import com.snktaxfin.app.design.SnkTheme
import java.io.File
import java.time.ZonedDateTime
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Saves frames of a short tour for a review clip. Only runs with -PmotionClip, because it is slow. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h800dp-xhdpi")
class MotionClip {
    @get:Rule val compose = createComposeRule()

    private var frame = 0
    private lateinit var folder: File

    private fun film(millis: Int) = repeat(millis / 32) {
        compose.mainClock.advanceTimeBy(32)
        File(folder, "%04d.jpg".format(frame++)).outputStream().use {
            compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.JPEG, 95, it)
        }
    }

    private fun scroll(dp: Int) {
        compose.onNode(hasScrollAction() and !hasSetTextAction())
            .performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, dp * 2f) }
        film(1100)
    }

    private fun tap(text: String) = compose.onNodeWithText(text).performSemanticsAction(SemanticsActions.OnClick)

    private fun start(name: String) {
        assumeTrue(System.getProperty("snk.motionClip") == "true")
        folder = File("build/motion/$name").apply { deleteRecursively(); mkdirs() }
        compose.mainClock.autoAdvance = false
        val monday = ZonedDateTime.of(2026, 12, 21, 11, 0, 0, 0, INDIA)
        compose.setContent { SnkTheme(dark = false) { App(clock = { monday }) } }
    }

    @Test fun restOfTheApp() {
        start("rest")
        film(1500)
        scroll(420)
        tap("Services")
        film(1500)
        tap("Contact")
        film(1100)
        tap("Tools")
        film(1100)
        tap("GST calculator")
        film(1000)
        tap("40%")
        film(1200)
        tap("GST is included")
        film(1300)
        compose.onNodeWithContentDescription("Back").performSemanticsAction(SemanticsActions.OnClick)
        film(700)
        tap("SIP calculator")
        film(900)
        tap("See the working")
        film(1700)
    }

    @Test fun tour() {
        start("tour")
        film(2200)
        scroll(420)
        compose.onNodeWithText("Loans").performTouchInput { down(center) }
        film(260)
        compose.onNodeWithText("Loans").performTouchInput { up() }
        film(1500)
        scroll(420)
        for (paper in listOf("PAN card", "Aadhaar card", "Bank statements")) {
            tap(paper)
            film(620)
        }
        film(300)
        compose.onNodeWithContentDescription("Back").performSemanticsAction(SemanticsActions.OnClick)
        film(1100)
        tap("Tools")
        film(1100)
        tap("EMI calculator")
        film(900)
        val period = compose.onNode(
            hasContentDescription("Loan period") and SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo),
        )
        for (halfYears in 11..40) {
            period.performSemanticsAction(SemanticsActions.SetProgress) { it(halfYears.toFloat()) }
            film(64)
        }
        film(900)
        tap("See the working")
        film(2000)
        tap("Hide the working")
        film(1000)
    }
}
