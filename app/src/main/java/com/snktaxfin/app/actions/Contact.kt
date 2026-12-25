package com.snktaxfin.app.actions

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.net.toUri
import com.snktaxfin.app.R
import com.snktaxfin.app.content.Business
import com.snktaxfin.app.content.Office

/**
 * Hands over to the phone's own apps. Nothing is sent from here: the client always presses the final button
 * themselves in the dialler, WhatsApp, email or maps.
 */
class Contact(private val context: Context) {

    fun call() = open(Intent(Intent.ACTION_DIAL, "tel:+${Business.PHONE}".toUri()), R.string.no_phone_app, Business.PHONE_SHOWN)

    /** Opens the SNK chat with [message] typed in, ready to send. Without WhatsApp, the link opens in a browser. */
    fun whatsApp(message: String) = open(
        Intent(Intent.ACTION_VIEW, "https://wa.me/${Business.PHONE}?text=${Uri.encode(message)}".toUri()),
        R.string.no_whatsapp, Business.PHONE_SHOWN,
    )

    fun email(subject: String) = open(
        Intent(Intent.ACTION_SENDTO, "mailto:${Business.EMAIL}?subject=${Uri.encode(subject)}".toUri()),
        R.string.no_email_app, Business.EMAIL,
    )

    fun directions(office: Office) = open(
        Intent(Intent.ACTION_VIEW, "geo:0,0?q=${Uri.encode("${office.address}, Punjab, India")}".toUri()),
        R.string.no_maps_app, office.address,
    )

    private fun open(intent: Intent, @StringRes missing: Int, detail: String) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, context.getString(missing, detail), Toast.LENGTH_LONG).show()
        }
    }
}
