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
import com.snktaxfin.app.published.Documents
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

    @Test fun `GST page leads to its calculator, and back`() {
        compose.onNodeWithText("GST").performScrollTo().performClick()
        compose.onNodeWithText("GST calculator").performScrollTo().performClick()
        compose.onAllNodesWithText("₹11,800").onFirst().assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Papers to bring").assertExists()
    }

    @Test fun `impossible figures are refused and never show a stale amount`() {
        tap("GST tool")
        field("Price before GST").performTextReplacement("0")
        compose.onNodeWithText("Enter ₹1 to ₹100 crore").assertExists()
        compose.onNodeWithText("Check the entries below").assertExists()
        compose.onAllNodesWithText("₹11,800").assertCountEquals(0)
        field("Price before GST").performTextReplacement("500")
        field("Price before GST").performTextInput("abc")
        compose.onAllNodesWithText("₹590").onFirst().assertExists()
        field("GST rate").performTextReplacement("51")
        compose.onNodeWithText("Enter 0% to 50%").assertExists()
    }

    @Test fun `the slider moves the price`() {
        tap("GST tool")
        slider("Price before GST").performScrollTo().performSemanticsAction(SemanticsActions.SetProgress) { it(1f) }
        compose.onAllNodesWithText("₹1,180").onFirst().assertExists()
        slider("Price before GST").performTouchInput { swipeRight(startX = width * 0.05f) }
        compose.onAllNodesWithText("₹11,80,000").onFirst().assertExists()
    }

    @Test fun `working opens from the tab and closes again`() {
        tap("GST tool")
        tap("See the working")
        compose.onNodeWithText("CGST, half").assertExists()
        compose.onAllNodesWithText("₹900").assertCountEquals(2)
        tap("Hide the working")
        compose.onNodeWithText("CGST, half").assertDoesNotExist()
    }

    @Test fun `holding the result peeks only while held`() {
        tap("GST tool")
        compose.onNodeWithText("Price with GST").performTouchInput { down(center); advanceEventTime(900); move() }
        compose.mainClock.advanceTimeBy(1500)
        compose.onNodeWithText("CGST, half").assertExists()
        compose.onAllNodesWithText("Price with GST").onFirst().performTouchInput { up() }
        compose.waitForIdle()
        compose.onNodeWithText("CGST, half").assertDoesNotExist()
    }

    @Test fun `GST can be added or found, at any rate`() {
        tap("GST tool")
        compose.onAllNodesWithText("₹11,800").onFirst().assertIsDisplayed()
        tap("GST is included")
        compose.onAllNodesWithText("₹8,474.58").onFirst().assertIsDisplayed()
        tap("5%")
        compose.onAllNodesWithText("₹9,523.81").onFirst().assertIsDisplayed()
        field("GST rate").performScrollTo().performTextReplacement("3")
        compose.onAllNodesWithText("₹9,708.74").onFirst().assertExists()
    }

    @Test fun `every tab and page opens, and back always ends at home`() {
        tap("Services")
        services.forEach { compose.onNodeWithText(it.summary).performScrollTo().assertIsDisplayed() }
        tap("Contact")
        compose.onNodeWithText("94635 80756").assertIsDisplayed()
        compose.onNodeWithText("snktaxfin@gmail.com").performScrollTo().performClick()
        assertTrue(shadowOf(compose.activity).nextStartedActivity.dataString!!.startsWith("mailto:snktaxfin@gmail.com"))
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText("Privacy policy and disclaimer").performScrollTo().performClick()
        compose.onNodeWithText("What this app collects").assertIsDisplayed()
        compose.onNodeWithText("gst.gov.in").performScrollTo().performClick()
        assertEquals("https://gst.gov.in", shadowOf(compose.activity).nextStartedActivity.dataString)
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Tax and legal help in Ludhiana").assertExists()
    }

    @Test fun `documents are offered only when their address is set`() {
        compose.onNodeWithText("Gopal Bansal").assertExists()
        val button = compose.onNodeWithText("Certificates and documents")
        if (Documents.of(compose.activity) == null) button.assertDoesNotExist() else button.assertExists()
    }

    @Test fun `everything tappable is at least 48dp tall`() {
        fun check() {
            val nodes = compose.onAllNodes(hasClickAction())
            repeat(nodes.fetchSemanticsNodes().size) { nodes[it].assertHeightIsAtLeast(48.dp) }
        }
        check()
        for (tab in listOf("Services", "GST tool", "Contact")) {
            tap(tab)
            check()
        }
        tap("Home")
        compose.onNodeWithText("Send your papers").performScrollTo().performClick()
        check()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Legal consultation").performScrollTo().performClick()
        check()
    }
}
