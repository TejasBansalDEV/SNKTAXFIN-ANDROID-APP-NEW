package com.snktaxfin.app.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.snktaxfin.app.R
import com.snktaxfin.app.actions.Contact
import com.snktaxfin.app.content.Business
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.published.Code
import com.snktaxfin.app.published.Documents
import com.snktaxfin.app.published.PublishedDocuments
import com.snktaxfin.app.sheets.OverprintButton
import com.snktaxfin.app.sheets.SheetButton
import com.snktaxfin.app.sheets.TextEntry
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import kotlinx.coroutines.launch

/** Where a client enters their code and sees the documents that the owner has shared with them alone. */
@Composable
fun YoursPage(documents: Documents, contact: Contact, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var folder by remember { mutableStateOf(documents.client()) }
    var example by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var problem by rememberSaveable { mutableStateOf<Int?>(null) }

    fun open(typed: String) {
        if (busy) return
        val code = Code.read(typed)
        problem = if (code == null) R.string.yours_not_a_code else null
        if (code == null) return
        busy = true
        scope.launch {
            try {
                folder = inBackground { documents.openWith(code) }
            } catch (_: FileNotFoundException) {
                problem = R.string.yours_unknown
            } catch (_: IOException) {
                problem = R.string.owner_no_connection
            }
            busy = false
        }
    }

    BackHandler(example) { example = false }
    val opened = folder
    when {
        opened != null -> FolderPage(stringResource(R.string.yours), opened, contact, onBack, gone = R.string.yours_gone, keep = true) {
            Text(stringResource(R.string.yours_private), Modifier.padding(top = Space.x12), style = SnkType.body, color = Snk.colors.inkSoft)
            SheetButton(
                stringResource(R.string.yours_close),
                { scope.launch { inBackground { documents.closeClient() }; folder = null } },
                Modifier.padding(top = Space.x4).fillMaxWidth(),
            )
        }
        example -> FolderPage(stringResource(R.string.yours_example), remember { example(context) }, contact, { example = false }, keep = true) {
            Text(stringResource(R.string.yours_example_note), Modifier.padding(top = Space.x12), style = SnkType.body, color = Snk.colors.inkSoft)
        }
        else -> EnterCode(busy, problem, onBack, ::open) { example = true }
    }
}

@Composable
private fun EnterCode(busy: Boolean, problem: Int?, onBack: () -> Unit, onCode: (String) -> Unit, onExample: () -> Unit) {
    val typed = rememberTextFieldState()
    SubPage(stringResource(R.string.yours), onBack) {
        Text(stringResource(R.string.yours_intro, Business.OWNER), style = SnkType.body, color = Snk.colors.ink)
        TextEntry(typed, stringResource(R.string.yours_code), Modifier.padding(top = Space.x6), code = true)
        problem?.let { Problem(it) }
        Column(Modifier.padding(top = Space.x4)) {
            if (busy) Note(stringResource(R.string.owner_checking))
            else OverprintButton(stringResource(R.string.yours_open), { typed.text.trim().toString().let { if (it.isNotEmpty()) onCode(it) } })
        }
        SectionTitle(stringResource(R.string.yours_no_code))
        Text(stringResource(R.string.yours_no_code_note, Business.PHONE_SHOWN.replace(' ', '\u00A0')), style = SnkType.body, color = Snk.colors.ink)
        SheetButton(stringResource(R.string.yours_see_example), onExample, Modifier.padding(top = Space.x4).fillMaxWidth())
    }
}

/** A made-up document inside the app, so that anyone can see how this page works. Google's reviewers use it too. */
private fun example(context: Context) = PublishedDocuments(File(context.filesDir, "example")) { name, to ->
    context.assets.open("example/$name").use { it.copyTo(to) }
    true
}
