package com.snktaxfin.app.ui

import android.content.Intent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.MainActivity
import com.snktaxfin.app.content.services
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Uses the app the way a client would, starting from the real launch screen. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h860dp-xhdpi")
class AppTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun tap(text: String) = compose.onNodeWithText(text).performClick()
    private fun openTools() = compose.onNodeWithText("Tools").performClick()
    private fun field(name: String) = compose.onNode(hasContentDescription(name) and hasSetTextAction())
    private fun slider(name: String) =
        compose.onNode(hasContentDescription(name) and SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))

    @Test fun `home calls and messages SNK`() {
        tap("Call SNK Tax Fin")
        assertEquals(Intent.ACTION_DIAL, shadowOf(compose.activity).nextStartedActivity.action)
        tap("WhatsApp")
        assertTrue(shadowOf(compose.activity).nextStartedActivity.dataString!!.startsWith("https://wa.me/919463580756"))
    }

    @Test fun `every service opens and back returns to home`() {
        services.forEach { service ->
            compose.onNodeWithText(service.name).performScrollTo().performClick()
            compose.onNodeWithText(service.summary).assertIsDisplayed()
            compose.onNodeWithText("Ask on WhatsApp").assertIsDisplayed()
            compose.onNodeWithContentDescription("Back").performClick()
            compose.onNodeWithText(service.summary).assertDoesNotExist()
        }
    }

    @Test fun `asking about a service names it in the message`() {
        compose.onNodeWithText("GST").performScrollTo().performClick()
        tap("Ask on WhatsApp")
        assertTrue(shadowOf(compose.activity).nextStartedActivity.dataString!!.contains("ask%20about%3A%20GST"))
    }

    @Test fun `ticked papers are remembered`() {
        compose.onNodeWithText("GST").performScrollTo().performClick()
        compose.onNodeWithText("Photograph").performScrollTo().assertIsOff().performClick().assertIsOn()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Photograph").performScrollTo().assertIsOn()
        compose.onNodeWithText("1 of 6").assertExists()
    }

    @Test fun `loans page leads to the EMI calculator`() {
        compose.onNodeWithText("Loans").performScrollTo().performClick()
        compose.onNodeWithText("Work out an EMI").performScrollTo().performClick()
        compose.onNodeWithText("₹21,247").assertIsDisplayed()
    }

    @Test fun `EMI follows typed figures`() {
        openTools()
        field("Loan amount").performTextReplacement("5000000")
        field("Yearly interest").performTextReplacement("8.5")
        field("Loan period").performTextReplacement("240")
        compose.onNodeWithText("₹43,391").assertExists()
        compose.onNodeWithText("₹54,13,879").assertExists()
        compose.onNodeWithText("20 years").assertExists()
    }

    @Test fun `EMI refuses impossible figures and never shows a stale amount`() {
        openTools()
        field("Loan period").performTextReplacement("0")
        compose.onNodeWithText("Enter 1 to 480 months").assertExists()
        compose.onNodeWithText("Check the entries below").assertExists()
        compose.onAllNodesWithText("₹21,247").assertCountEquals(0)
        field("Loan amount").performTextInput("abc")
        compose.onNodeWithText("Enter ₹1,000 to ₹100 crore").assertDoesNotExist()
    }

    @Test fun `sliders move the figures`() {
        openTools()
        slider("Loan period").performScrollTo().performSemanticsAction(SemanticsActions.SetProgress) { it(40f) }
        compose.onNodeWithText("₹9,650").assertExists()
        slider("Loan period").performTouchInput { swipeRight(startX = width * 0.66f) }
        compose.onNodeWithText("30 years").assertExists()
    }

    @Test fun `working opens from the tab and closes again`() {
        openTools()
        tap("See the working")
        compose.onNodeWithText("₹12,74,823").assertExists()
        compose.onNodeWithText("0.8333%").assertExists()
        tap("Hide the working")
        compose.onAllNodesWithText("₹12,74,823").assertCountEquals(0)
    }

    @Test fun `holding the result peeks only while held`() {
        openTools()
        compose.onNodeWithText("Monthly EMI").performTouchInput { down(center); advanceEventTime(900); move() }
        compose.mainClock.advanceTimeBy(1500)
        compose.onNodeWithText("₹12,74,823").assertExists()
        compose.onNodeWithText("Monthly EMI").performTouchInput { up() }
        compose.waitForIdle()
        compose.onAllNodesWithText("₹12,74,823").assertCountEquals(0)
    }

    @Test fun `everything tappable is at least 48dp tall`() {
        fun check() {
            val nodes = compose.onAllNodes(hasClickAction())
            repeat(nodes.fetchSemanticsNodes().size) { nodes[it].assertHeightIsAtLeast(48.dp) }
        }
        check()
        openTools()
        check()
        tap("Home")
        compose.onNodeWithText("Loans").performScrollTo().performClick()
        check()
    }
}
