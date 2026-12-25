package com.snktaxfin.app.content

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BusinessContentTest {
    @Test fun `there are seven services, each complete`() {
        assertEquals(7, services.map { it.mark }.toSet().size)
        services.forEach {
            assertTrue(it.name, it.helpsWith.isNotEmpty() && it.papers.size >= 2)
            assertEquals(it.name, it.papers.size, it.papers.toSet().size)
        }
    }

    @Test fun `phone number is written the same way everywhere`() =
        assertEquals("91" + Business.PHONE_SHOWN.replace(" ", ""), Business.PHONE)

    @Test fun `services decided by others carry a plain warning`() =
        listOf("Insurance", "Loans", "Investments").forEach { name ->
            assertTrue(name, !services.first { it.name == name }.note.isNullOrBlank())
        }

    @Test fun `website privacy page says the same as the app`() {
        val page = File("../docs/privacy-policy.html").readText().replace("&#x27;", "'")
        (privacyText + disclaimerText).forEach { (title, body) ->
            assertTrue(title, "<h2>$title</h2>" in page && "<p>$body</p>" in page)
        }
    }
}
