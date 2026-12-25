package com.snktaxfin.app.preview

import android.app.Application
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.design.SnkTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class, qualifiers = "w400dp-h3600dp-xhdpi")
class StyleBoardTest {
    @get:Rule val compose = createComposeRule()

    @Before fun open() = compose.setContent { SnkTheme { StyleBoard(Modifier.fillMaxWidth()) } }

    @Test fun `tab pulls the working out and puts it back`() {
        compose.onAllNodesWithText("Total you pay").assertCountEquals(0)
        compose.onNodeWithText("See the working").performClick()
        compose.onNodeWithText("Total you pay").assertIsDisplayed()
        compose.onNodeWithText("₹12,74,823").assertIsDisplayed()
        compose.onNodeWithText("Hide the working").performClick()
        compose.onAllNodesWithText("Total you pay").assertCountEquals(0)
    }

    @Test fun `holding the result peeks only while held`() {
        compose.onNodeWithText("₹21,247").performTouchInput { down(center); advanceEventTime(900); move() }
        compose.mainClock.advanceTimeBy(1500)
        compose.onNodeWithText("Total you pay").assertIsDisplayed()
        compose.onNodeWithText("₹21,247").performTouchInput { up() }
        compose.waitForIdle()
        compose.onAllNodesWithText("Total you pay").assertCountEquals(0)
    }

    @Test fun `loan period changes every figure`() {
        compose.onNodeWithContentDescription("Loan period").performSemanticsAction(SemanticsActions.SetProgress) { it(20f) }
        compose.onNodeWithText("20 years").assertIsDisplayed()
        compose.onNodeWithText("₹9,650").assertIsDisplayed()
    }

    @Test fun `slider can be dragged to the end`() {
        compose.onNodeWithContentDescription("Loan period").performTouchInput { swipeRight(startX = width * 0.15f) }
        compose.onNodeWithText("30 years").assertIsDisplayed()
    }

    @Test fun `ticking papers updates the count`() {
        compose.onNodeWithText("2 of 4").assertIsDisplayed()
        compose.onNodeWithText("Form 16").performClick()
        compose.onNodeWithText("Bank statement").performClick()
        compose.onNodeWithText("All papers ready").assertIsDisplayed()
    }

    @Test fun `everything tappable is at least 48dp tall`() {
        val nodes = compose.onAllNodes(hasClickAction())
        repeat(nodes.fetchSemanticsNodes().size) { nodes[it].assertHeightIsAtLeast(48.dp) }
    }
}
