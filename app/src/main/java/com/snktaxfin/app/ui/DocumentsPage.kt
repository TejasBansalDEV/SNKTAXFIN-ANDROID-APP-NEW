package com.snktaxfin.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.snktaxfin.app.R
import com.snktaxfin.app.actions.Contact
import com.snktaxfin.app.actions.EMAIL_LIMIT
import com.snktaxfin.app.actions.PickedFile
import com.snktaxfin.app.actions.describe
import com.snktaxfin.app.actions.fileSize
import com.snktaxfin.app.content.Business
import com.snktaxfin.app.content.services
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.sheets.Choices
import com.snktaxfin.app.sheets.Cross
import com.snktaxfin.app.sheets.Mark
import com.snktaxfin.app.sheets.OverprintButton
import com.snktaxfin.app.sheets.Pile
import com.snktaxfin.app.sheets.SheetButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The client picks files with Android's own picker, then sends them from their own email or WhatsApp. The page
 * says "ready to send" and never "sent", because only the other app knows whether that happened.
 */
@Composable
fun DocumentsPage(about: Mark?, contact: Contact, onBack: () -> Unit) {
    var chosen by rememberSaveable(stateSaver = listSaver({ it.map(Uri::toString) }, { it.map(String::toUri) })) {
        mutableStateOf(emptyList<Uri>())
    }
    val details = remember { mutableStateMapOf<Uri, PickedFile>() }
    val context = LocalContext.current
    LaunchedEffect(chosen) {
        chosen.filter { it !in details }.forEach { details[it] = withContext(Dispatchers.IO) { describe(context, it) } }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) {
        chosen = (chosen + it).distinct()
    }
    val choose = { picker.launch(arrayOf("*/*")) }

    val topics = services.map { it.name } + stringResource(R.string.documents_other)
    var topic by rememberSaveable { mutableIntStateOf(services.indexOfFirst { it.mark == about }) }
    val topicName = topics.getOrNull(topic)
    val subject = if (topicName == null) stringResource(R.string.documents_subject) else stringResource(R.string.documents_subject_about, topicName)
    val message = stringResource(R.string.documents_message, subject)

    SubPage(
        stringResource(R.string.home_documents),
        onBack,
        action = {
            if (chosen.isEmpty()) {
                OverprintButton(stringResource(R.string.documents_choose), choose)
            } else {
                OverprintButton(stringResource(R.string.documents_email), { contact.emailFiles(chosen, subject, message) })
                SheetButton(stringResource(R.string.documents_whatsapp), { contact.whatsAppFiles(chosen, message) }, Modifier.fillMaxWidth())
            }
        },
    ) {
        Bundle(chosen, details)
        if (chosen.isNotEmpty()) {
            Column(Modifier.padding(top = Space.x4)) {
                chosen.forEach { uri ->
                    key(uri) { FileRow(details[uri], last = uri == chosen.last()) { chosen = chosen - uri } }
                }
            }
            SheetButton(stringResource(R.string.documents_more), choose, Modifier.padding(top = Space.x3).fillMaxWidth())
        }
        SectionTitle(stringResource(R.string.documents_topic))
        Choices(topics, topic, { topic = it })

        SectionTitle(stringResource(R.string.documents_how))
        Column(
            Modifier.fillMaxWidth().background(Snk.colors.coralWash, RoundedCornerShape(Space.corner)).padding(Space.x6),
            Arrangement.spacedBy(Space.x4),
        ) {
            listOf(
                stringResource(R.string.documents_private),
                stringResource(R.string.documents_how_email, Business.EMAIL),
                stringResource(R.string.documents_how_whatsapp, Business.PHONE_SHOWN),
            ).forEach { Text(it, style = SnkType.body, color = Snk.colors.ink) }
            val hello = stringResource(R.string.message_general)
            SheetButton(
                stringResource(R.string.documents_open_chat), { contact.whatsApp(hello) }, Modifier.fillMaxWidth(), Snk.colors.paper,
            )
        }
    }
}

/** The chosen files as one pile, with how many there are and whether they will fit in an email. */
@Composable
private fun Bundle(chosen: List<Uri>, details: Map<Uri, PickedFile>) {
    val colors = Snk.colors
    val bytes = chosen.sumOf { details[it]?.bytes ?: 0L }
    Row(
        Modifier.padding(top = Space.x3).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.x6),
    ) {
        // Three empty places at first. A very large bundle is drawn as eight sheets, which already reads as "many".
        Pile(List(chosen.size.coerceIn(3, 8)) { it < chosen.size }, Modifier.size(width = 132.dp, height = 116.dp))
        Column(Modifier.weight(1f)) {
            if (chosen.isEmpty()) {
                Text(stringResource(R.string.documents_none), style = SnkType.title, color = colors.ink)
                Text(stringResource(R.string.documents_tip), Modifier.padding(top = Space.x1), style = SnkType.small, color = colors.inkSoft)
            } else {
                Text(pluralStringResource(R.plurals.documents_files, chosen.size, chosen.size), style = SnkType.title, color = colors.ink)
                val size = if (bytes > 0) ", " + fileSize(bytes) else ""
                Text(stringResource(R.string.documents_ready) + size, style = SnkType.body, color = colors.inkSoft)
            }
        }
    }
    if (bytes > EMAIL_LIMIT) {
        Text(
            stringResource(R.string.documents_too_big),
            Modifier.padding(top = Space.x4).fillMaxWidth().background(colors.coralWash, RoundedCornerShape(Space.corner)).padding(Space.x4),
            style = SnkType.body,
            color = colors.ink,
        )
    }
}

@Composable
private fun FileRow(file: PickedFile?, last: Boolean, onRemove: () -> Unit) {
    val name = file?.name ?: stringResource(R.string.documents_reading)
    val remove = stringResource(R.string.documents_remove, name)
    LedgerRow(last = last, padding = Space.x2) {
        Column(Modifier.weight(1f).padding(end = Space.x3)) {
            Text(name, style = SnkType.body, color = Snk.colors.ink, maxLines = 2, overflow = TextOverflow.MiddleEllipsis)
            if (file?.bytes != null) Text(fileSize(file.bytes), style = SnkType.small, color = Snk.colors.inkSoft)
        }
        Box(
            Modifier
                // The cross itself, not its larger touch area, lines up with the margin.
                .offset(x = 18.dp)
                .size(Space.touch)
                .clip(RoundedCornerShape(Space.corner))
                .clickable(role = Role.Button, onClick = onRemove)
                .semantics { contentDescription = remove },
            contentAlignment = Alignment.Center,
        ) { Cross() }
    }
}
