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
import androidx.compose.ui.test.onFirst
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
    private fun open(calculator: String) {
        tap("Tools")
        compose.onNodeWithText(calculator).performScrollTo().performClick()
    }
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
        compose.onNodeWithText("EMI calculator").performScrollTo().performClick()
        compose.onNodeWithText("₹21,247").assertIsDisplayed()
    }

    @Test fun `EMI follows typed figures`() {
        open("EMI calculator")
        field("Loan amount").performTextReplacement("5000000")
        field("Yearly interest").performTextReplacement("8.5")
        field("Loan period").performTextReplacement("240")
        compose.onNodeWithText("₹43,391").assertExists()
        compose.onNodeWithText("₹54,13,879").assertExists()
        compose.onNodeWithText("20 years").assertExists()
    }

    @Test fun `EMI refuses impossible figures and never shows a stale amount`() {
        open("EMI calculator")
        field("Loan period").performTextReplacement("0")
        compose.onNodeWithText("Enter 1 to 480 months").assertExists()
        compose.onNodeWithText("Check the entries below").assertExists()
        compose.onAllNodesWithText("₹21,247").assertCountEquals(0)
        field("Loan amount").performTextInput("abc")
        compose.onNodeWithText("Enter ₹1,000 to ₹100 crore").assertDoesNotExist()
    }

    @Test fun `sliders move the figures`() {
        open("EMI calculator")
        slider("Loan period").performScrollTo().performSemanticsAction(SemanticsActions.SetProgress) { it(40f) }
        compose.onNodeWithText("₹9,650").assertExists()
        slider("Loan period").performTouchInput { swipeRight(startX = width * 0.66f) }
        compose.onNodeWithText("30 years").assertExists()
    }

    @Test fun `working opens from the tab and closes again`() {
        open("EMI calculator")
        tap("See the working")
        compose.onNodeWithText("₹12,74,823").assertExists()
        compose.onNodeWithText("0.8333%").assertExists()
        tap("Hide the working")
        compose.onAllNodesWithText("₹12,74,823").assertCountEquals(0)
    }

    @Test fun `holding the result peeks only while held`() {
        open("EMI calculator")
        compose.onNodeWithText("Monthly EMI").performTouchInput { down(center); advanceEventTime(900); move() }
        compose.mainClock.advanceTimeBy(1500)
        compose.onNodeWithText("₹12,74,823").assertExists()
        compose.onNodeWithText("Monthly EMI").performTouchInput { up() }
        compose.waitForIdle()
        compose.onAllNodesWithText("₹12,74,823").assertCountEquals(0)
    }

    @Test fun `loan eligibility follows the entries`() {
        open("Loan eligibility")
        field("EMIs you pay now").performScrollTo().performTextReplacement("5000")
        compose.onNodeWithText("₹8,94,242").assertExists()
        field("EMIs you pay now").performTextReplacement("30000")
        compose.onNodeWithText("The EMIs you pay now already use", substring = true).assertExists()
        compose.onNodeWithText("₹8,94,242").assertDoesNotExist()
    }

    @Test fun `GST can be added or found, at any rate`() {
        open("GST calculator")
        compose.onAllNodesWithText("₹11,800").onFirst().assertIsDisplayed()
        tap("GST is included")
        compose.onAllNodesWithText("₹8,474.58").onFirst().assertIsDisplayed()
        tap("5%")
        compose.onAllNodesWithText("₹9,523.81").onFirst().assertIsDisplayed()
        field("GST rate").performScrollTo().performTextReplacement("3")
        compose.onAllNodesWithText("₹9,708.74").onFirst().assertExists()
    }

    @Test fun `SIP and fixed deposit show their answers and warnings`() {
        open("SIP calculator")
        compose.onNodeWithText("₹10,32,760").assertIsDisplayed()
        compose.onNodeWithText("nobody can promise it", substring = true).assertExists()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Fixed deposit").performScrollTo().performClick()
        compose.onNodeWithText("₹1,07,186").assertIsDisplayed()
    }

    @Test fun `every tab and page opens, and back always ends at home`() {
        tap("Services")
        services.forEach { compose.onNodeWithText(it.summary).performScrollTo().assertIsDisplayed() }
        tap("Contact")
        compose.onNodeWithText("94635 80756").assertIsDisplayed()
        compose.onNodeWithText("snktaxfin.com").performScrollTo().performClick()
        assertEquals("https://snktaxfin.com", shadowOf(compose.activity).nextStartedActivity.dataString)
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText("Privacy and disclaimer").performScrollTo().performClick()
        compose.onNodeWithText("What this app collects").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Tax, legal and financial help in Ludhiana").assertExists()
    }

    @Test fun `a certificate opens and closes`() {
        compose.onNodeWithText("See certificates").performScrollTo().performClick()
        compose.onNodeWithText("Bar Council enrolment").performScrollTo().performClick()
        compose.onNodeWithText("Pinch or double-tap to look closer").assertIsDisplayed()
        compose.onNodeWithContentDescription("Close").performClick()
        compose.onNodeWithText("Pinch or double-tap to look closer").assertDoesNotExist()
    }

    @Test fun `everything tappable is at least 48dp tall`() {
        fun check() {
            val nodes = compose.onAllNodes(hasClickAction())
            repeat(nodes.fetchSemanticsNodes().size) { nodes[it].assertHeightIsAtLeast(48.dp) }
        }
        check()
        for (tab in listOf("Services", "Contact")) {
            tap(tab)
            check()
        }
        for (calculator in listOf("EMI calculator", "GST calculator")) {
            open(calculator)
            check()
            compose.onNodeWithContentDescription("Back").performClick()
        }
        tap("Home")
        compose.onNodeWithText("Send your papers").performScrollTo().performClick()
        check()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Loans").performScrollTo().performClick()
        check()
    }
}
