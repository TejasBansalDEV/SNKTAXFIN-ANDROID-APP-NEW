package com.snktaxfin.app.actions

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.snktaxfin.app.R
import com.snktaxfin.app.content.Business
import com.snktaxfin.app.content.Office
import java.io.File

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

    fun website(address: String) = open(Intent(Intent.ACTION_VIEW, "https://$address".toUri()), R.string.no_browser, address)

    /** Offers every app that can send [text], such as WhatsApp. The person chooses the app and who to send to. */
    fun share(text: String) = open(
        Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), null),
        R.string.no_whatsapp, Business.PHONE_SHOWN,
    )

    /** Opens a published document in whichever app on the phone can show it. */
    fun view(file: File) = open(
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(
                FileProvider.getUriForFile(context, "${context.packageName}.files", file),
                MimeTypeMap.getSingleton().getMimeTypeFromExtension(file.extension) ?: "application/octet-stream",
            )
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
        R.string.no_viewer, file.name,
    )

    /** Opens an email to SNK with [files] attached. The client still has to press Send. */
    fun emailFiles(files: List<Uri>, subject: String, message: String) = open(
        withFiles(files, message).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(Business.EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            // Offers email apps only, not every app that can receive a file.
            selector = Intent(Intent.ACTION_SENDTO, "mailto:".toUri())
        },
        R.string.no_email_app, Business.EMAIL,
    )

    /** Opens WhatsApp, or WhatsApp Business, with [files]. The client then picks the chat, which no app can do for them. */
    fun whatsAppFiles(files: List<Uri>, message: String) {
        val missing = WHATSAPP.none { app ->
            runCatching { context.startActivity(withFiles(files, message).setPackage(app)) }.isSuccess
        }
        if (missing) tell(R.string.no_whatsapp, Business.PHONE_SHOWN)
    }

    private fun withFiles(files: List<Uri>, message: String): Intent {
        val several = files.size > 1
        return Intent(if (several) Intent.ACTION_SEND_MULTIPLE else Intent.ACTION_SEND).apply {
            type = files.map { context.contentResolver.getType(it) }.distinct().singleOrNull() ?: "*/*"
            putExtra(Intent.EXTRA_TEXT, message)
            if (several) putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(files)) else putExtra(Intent.EXTRA_STREAM, files.first())
            // Lets the chosen app read these files, and nothing else.
            clipData = ClipData.newRawUri(null, files.first()).apply { files.drop(1).forEach { addItem(ClipData.Item(it)) } }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun open(intent: Intent, @StringRes missing: Int, detail: String) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            tell(missing, detail)
        } catch (_: SecurityException) {
            // The phone took back our access to a chosen file, for example after it was moved.
            tell(R.string.files_gone)
        }
    }

    private fun tell(@StringRes what: Int, vararg detail: String) =
        Toast.makeText(context, context.getString(what, *detail), Toast.LENGTH_LONG).show()

    private companion object {
        val WHATSAPP = listOf("com.whatsapp", "com.whatsapp.w4b")
    }
}
