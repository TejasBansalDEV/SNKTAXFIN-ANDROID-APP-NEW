package com.snktaxfin.app.ui

import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.snktaxfin.app.published.Clients
import com.snktaxfin.app.published.Code
import com.snktaxfin.app.published.Dbbyte
import com.snktaxfin.app.published.ReadyFile
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h860dp-xhdpi")
class ClientsPageTest : StorageScreens() {

    private val clients by lazy { Clients(Dbbyte("dbk_right", service.server), "dbk_right", practice = false, temporary.newFolder()) }

    private fun back() = tapNamed("Back")

    private fun type(label: String, text: String) = compose.onNodeWithContentDescription(label).performTextReplacement(text)

    private fun openClients(dark: Boolean = false, text: Float = 1f, practise: Boolean = false) {
        open("Certificates and documents", dark, text)
        tap("Add or change documents")
        waitFor("Sign in")
        if (practise) tap("Practise") else {
            compose.onNodeWithContentDescription("Owner's key").performTextInput("dbk_right")
            tap("Sign in")
        }
        waitFor("Add for everyone")
        tap("Clients' documents")
        waitFor("Add client")
    }

    /** What the owner sends, as the client would receive it. */
    private fun codeSent(): String {
        tap("Send the code")
        val chooser = activity.nextStartedActivity
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        @Suppress("DEPRECATION") val message = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!.getStringExtra(Intent.EXTRA_TEXT)!!
        assertTrue(message, "https://play.google.com/store/apps/details?id=com.snktaxfin.clients\n" in message)
        return Regex("Enter your code: (\\S+)").find(message)!!.groupValues[1]
    }

    @Test fun `the owner adds a client, and the client opens the document with the code`() {
        File(temporary.root, "Invoice 12.png").writeBytes(picture())
        openClients()
        compose.savePicture("clients-empty")
        type("Client's name, only you see it", "Asha Verma")
        tap("Add client")
        waitFor("Send the code")
        waitFor("Add documents")
        val code = codeSent()
        tap("Add documents")
        choose("Invoice 12.png")
        waitFor("Invoice 12")
        waitFor("Add documents")
        compose.savePicture("client")
        assertTrue("the document is not public", service.files.keys.none { it == "documents.json" })

        back()
        waitFor("Your clients")
        waitFor("Asha Verma")
        compose.savePicture("clients")
        repeat(3) { back() }
        tap("Open your documents")
        compose.savePicture("yours-enter")
        type("Your code", code.lowercase())
        tap("Open my documents")
        waitFor("Invoice 12")
        Thread.sleep(500)
        compose.savePicture("yours")
        tap("Invoice 12")
        waitFor("Open in another app")

        tapNamed("Close")
        tap("Close and forget the code")
        waitFor("Open my documents")
    }

    @Test fun `mistyped, unknown and cancelled codes are explained`() {
        val asha = clients.add("Asha")
        clients.documents(asha).add(ReadyFile(temporary.newFile().apply { writeText("x") }, "Letter", "pdf", "application/pdf"))
        open("Open your documents")
        type("Your code", "1234")
        tap("Open my documents")
        waitFor("A code has 12 letters and numbers, like K7QF-M2XP-9RTD. Please check yours.")
        type("Your code", Code.make())
        tap("Open my documents")
        waitFor("This code does not open anything. Check it, or ask us for a new one.")
        service.up = false
        type("Your code", asha.code)
        tap("Open my documents")
        waitFor("Could not connect. Check your internet connection and try again.")
        service.up = true
        tap("Open my documents")
        waitFor("Letter")

        // The owner makes a new code while the client is away.
        back()
        clients.newCode(asha)
        clients.list()
        tap("Open your documents")
        waitFor("This code no longer works. Close it below, then ask us for a new one.")
        compose.waitUntil(10_000) { compose.onAllNodes(hasText("Letter")).fetchSemanticsNodes().isEmpty() }
        assertFalse("the copies are gone too", File(compose.activity.filesDir, "client").exists())
    }

    @Test fun `the owner renames, replaces the code and deletes, each only after a second tap`() {
        val asha = clients.add("Asha")
        openClients()
        waitFor("Asha")
        tap("Asha")
        waitFor("Add documents")
        type("Client's name, only you see it", "Asha Verma")
        tap("Save name")
        compose.waitUntil(10_000) { clients.list().single().name == "Asha Verma" }
        waitFor("Add documents")
        tap("Make a new code")
        assertEquals(asha.code, clients.list().single().code)
        compose.savePicture("client-change")
        tap("Yes, replace the code")
        compose.waitUntil(20_000) { clients.list().single().code != asha.code }
        waitFor(Code.shown(clients.list().single().code))
        waitFor("Add documents")
        tap("Delete client")
        assertEquals(1, clients.list().size)
        tap("Yes, delete everything")
        waitFor("Add client")
        assertEquals(setOf("clients.zip"), service.files.keys.toSet())
    }

    @Test fun `after a new key the earlier one is asked for once`() {
        Clients(Dbbyte("dbk_right", service.server), "dbk_before", practice = false, temporary.newFolder()).add("Asha")
        open("Certificates and documents")
        tap("Add or change documents")
        waitFor("Sign in")
        compose.onNodeWithContentDescription("Owner's key").performTextInput("dbk_right")
        tap("Sign in")
        waitFor("Add for everyone")
        tap("Clients' documents")
        waitFor("Bring the list over")
        compose.savePicture("clients-earlier")
        type("Earlier key", "dbk_wrong")
        tap("Bring the list over")
        waitFor("The list could not be opened with this key. Check the key and your internet connection.")
        type("Earlier key", "dbk_before")
        tap("Bring the list over")
        waitFor("Asha")
    }

    @Test fun `anyone can see the example without internet`() {
        service.up = false
        open("Open your documents")
        tap("See an example")
        waitFor("Example invoice")
        Thread.sleep(500)
        compose.savePicture("yours-example")
        tap("Example invoice")
        waitFor("Open in another app")
        compose.onNodeWithText("Pinch or double-tap to look closer").assertIsDisplayed()
        tapNamed("Close")
        back()
        waitFor("Open my documents")
        assertTrue(service.asked.none { "public" in it })
    }

    @Test fun `practising a client works from both sides, and nothing leaves the phone`() {
        openClients(dark = true, practise = true)
        type("Client's name, only you see it", "Asha")
        tap("Add client")
        waitFor("Send the code")
        waitFor("Add documents")
        compose.savePicture("client-dark")
        val code = codeSent()
        repeat(4) { back() }
        tap("Open your documents")
        type("Your code", code)
        tap("Open my documents")
        waitFor("Nothing here yet.")
        assertEquals("only the public page was read", setOf("GET /public/documents.json"), service.asked.toSet())
    }

    @Config(qualifiers = "w320dp-h2600dp-xhdpi")
    @Test fun `everything fits on a small phone with very large text`() {
        repeat(9) { clients.add("Client number $it of a long family name") }
        openClients(text = 2f)
        waitFor("Client number 3 of a long family name")
        compose.savePicture("small-clients")
        tap("Client number 3 of a long family name")
        waitFor("Add documents")
        compose.savePicture("small-client")
        repeat(4) { back() }
        tap("Open your documents")
        compose.savePicture("small-yours")
    }
}
