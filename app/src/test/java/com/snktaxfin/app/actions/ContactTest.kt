package com.snktaxfin.app.actions

import android.app.Application
import android.content.Intent
import com.snktaxfin.app.content.Business
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast

@RunWith(RobolectricTestRunner::class)
class ContactTest {
    private val app: Application = RuntimeEnvironment.getApplication()
    private val contact = Contact(app)

    private fun opened(action: String, uri: String) {
        val intent = shadowOf(app).nextStartedActivity
        assertEquals(action, intent.action)
        assertEquals(uri, intent.dataString)
    }

    @Test fun `call opens the dialler with the number`() {
        contact.call()
        opened(Intent.ACTION_DIAL, "tel:+919463580756")
    }

    @Test fun `WhatsApp opens the SNK chat with the message typed in`() {
        contact.whatsApp("Ask about GST & ROC")
        opened(Intent.ACTION_VIEW, "https://wa.me/919463580756?text=Ask%20about%20GST%20%26%20ROC")
    }

    @Test fun `email is addressed to SNK`() {
        contact.email("A question")
        opened(Intent.ACTION_SENDTO, "mailto:snktaxfin@gmail.com?subject=A%20question")
    }

    @Test fun `directions search for the office address`() {
        contact.directions(Business.offices[1])
        opened(Intent.ACTION_VIEW, "geo:0,0?q=22%20Footi%20Road%2C%20Jassian%20Chowk%2C%20Ludhiana%2C%20Punjab%2C%20India")
    }

    @Test fun `without a matching app it shows the detail to copy`() {
        shadowOf(app).checkActivities(true)
        contact.email("A question")
        assertEquals("No email app found. The address is snktaxfin@gmail.com.", ShadowToast.getTextOfLatestToast())
    }
}
