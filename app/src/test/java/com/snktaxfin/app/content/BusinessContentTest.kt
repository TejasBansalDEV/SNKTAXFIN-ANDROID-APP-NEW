package com.snktaxfin.app.content

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BusinessContentTest {
    @Test fun `there are four services, each complete`() {
        assertEquals(4, services.map { it.mark }.toSet().size)
        services.forEach {
            assertTrue(it.name, it.helpsWith.isNotEmpty() && it.papers.size >= 2)
            assertEquals(it.name, it.papers.size, it.papers.toSet().size)
        }
    }

    @Test fun `phone number is written the same way everywhere`() =
        assertEquals("91" + Business.PHONE_SHOWN.replace(" ", ""), Business.PHONE)

    /** Google Play accepts financial products only from organisation accounts. This app comes from a personal one. */
    @Test fun `the app and its store page offer nothing financial`() {
        val everything = listOf("src/main/res/values/strings.xml", "../docs/privacy-policy.html", "../PRIVACY.md", "../play/description.txt", "../play/short-description.txt")
            .map { File(it).readText() } + services.toString() + (privacyText + disclaimerText).toString()
        val finance = Regex("""\b(loans?|lend\w*|insur\w*|invest\w*|mutual funds?|deposits?|emi|sip|credit|financ\w*)\b""", RegexOption.IGNORE_CASE)
        everything.forEach { assertEquals(emptyList<String>(), finance.findAll(it).map { m -> m.value }.toList()) }
    }

    @Test fun `public privacy pages say the same as the app`() {
        val page = File("../docs/privacy-policy.html").readText().replace("&#x27;", "'")
        val github = File("../PRIVACY.md").readText()
        (privacyText + disclaimerText).forEach { (title, body) ->
            assertTrue(title, "<h2>$title</h2>" in page && "<p>$body</p>" in page)
            assertTrue(title, "## $title\n\n$body\n" in github)
        }
    }
}
