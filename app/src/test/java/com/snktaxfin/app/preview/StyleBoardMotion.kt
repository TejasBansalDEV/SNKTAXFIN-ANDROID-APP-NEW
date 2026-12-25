package com.snktaxfin.app.preview

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import com.snktaxfin.app.design.SnkTheme
import java.io.File
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Saves frames of the real animations for a review clip. Only runs with -PmotionClip, because it is slow. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w400dp-h800dp-xhdpi")
class StyleBoardMotion {
    @get:Rule val compose = createComposeRule()

    private var frame = 0
    private val folder = File("build/motion")

    private fun film(millis: Int) = repeat(millis / 32) {
        compose.mainClock.advanceTimeBy(32)
        File(folder, "%04d.jpg".format(frame++)).outputStream().use {
            compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.JPEG, 95, it)
        }
    }

    private fun scroll(dp: Int) =
        compose.onNode(hasScrollAction()).performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, dp * 2f) }

    @Test fun clip() {
        assumeTrue(System.getProperty("snk.motionClip") == "true")
        folder.deleteRecursively()
        folder.mkdirs()
        compose.mainClock.autoAdvance = false
        compose.setContent { SnkTheme(dark = false) { StyleBoard(Modifier.fillMaxSize()) } }
        film(2300)
        scroll(1790)
        film(1300)
        compose.onNodeWithText("See the working").performSemanticsAction(SemanticsActions.OnClick)
        film(1900)
        compose.onNodeWithText("Hide the working").performSemanticsAction(SemanticsActions.OnClick)
        film(900)
        for (years in 6..25) {
            compose.onNodeWithContentDescription("Loan period")
                .performSemanticsAction(SemanticsActions.SetProgress) { it(years.toFloat()) }
            film(96)
        }
        film(900)
        scroll(620)
        film(1200)
        for (paper in listOf("Form 16", "Bank statement")) {
            compose.onNodeWithText(paper).performSemanticsAction(SemanticsActions.OnClick)
            film(1000)
        }
    }
}
