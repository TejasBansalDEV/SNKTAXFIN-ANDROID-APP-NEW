package com.snktaxfin.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.snktaxfin.app.R
import com.snktaxfin.app.content.Business
import com.snktaxfin.app.design.Pair
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.published.Documents
import com.snktaxfin.app.published.KeyRefused
import com.snktaxfin.app.published.OwnerDocuments
import com.snktaxfin.app.published.PublishedFile
import com.snktaxfin.app.published.TooLarge
import com.snktaxfin.app.published.makeReady
import com.snktaxfin.app.sheets.Arrow
import com.snktaxfin.app.sheets.OverprintButton
import com.snktaxfin.app.sheets.SheetButton
import com.snktaxfin.app.sheets.TextEntry
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Where the owner signs in and looks after the documents that clients see. */
@Composable
fun OwnerPage(documents: Documents, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var practising by rememberSaveable { mutableStateOf(false) }
    var owner by remember { mutableStateOf(if (practising) documents.practise() else documents.owner()) }
    var files by remember { mutableStateOf<List<PublishedFile>?>(null) }
    var busy by remember { mutableStateOf(false) }
    var problem by rememberSaveable { mutableStateOf<Int?>(null) }
    var opened by rememberSaveable { mutableStateOf<String?>(null) }

    fun leave(because: Int?) {
        if (!practising) documents.signOut()
        practising = false
        owner = null
        files = null
        opened = null
        problem = because
    }

    /** One thing at a time. Afterwards the list always shows what is really published, whether or not [work] succeeded. */
    fun change(work: (OwnerDocuments) -> Unit) {
        val current = owner ?: return
        if (busy) return
        busy = true
        problem = null
        scope.launch {
            try {
                withContext(Dispatchers.IO) { work(current) }
                opened = null
            } catch (_: KeyRefused) {
                leave(R.string.owner_key_wrong)
            } catch (_: TooLarge) {
                problem = R.string.owner_too_large
            } catch (_: IOException) {
                problem = R.string.owner_failed
            }
            if (owner != null) {
                try {
                    files = withContext(Dispatchers.IO) { current.list() }
                } catch (_: KeyRefused) {
                    leave(R.string.owner_key_wrong)
                } catch (_: IOException) {
                    problem = R.string.owner_no_connection
                }
            }
            busy = false
        }
    }

    fun signIn(key: String) {
        if (busy) return
        busy = true
        problem = null
        scope.launch {
            try {
                owner = withContext(Dispatchers.IO) { documents.signIn(key) }
            } catch (_: KeyRefused) {
                problem = R.string.owner_key_wrong
            } catch (_: IOException) {
                problem = R.string.owner_no_connection
            }
            busy = false
        }
    }

    LaunchedEffect(owner) { if (owner != null && files == null) change {} }

    val adding = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { chosen: List<Uri> ->
        if (chosen.isNotEmpty()) change { to -> chosen.forEach { to.add(makeReady(context, it, documents.scratch)) } }
    }
    var replacing by rememberSaveable { mutableStateOf<String?>(null) }
    val replacement = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { chosen: Uri? ->
        val old = files?.find { it.file == replacing }
        if (chosen != null && old != null) change { it.replace(old, makeReady(context, chosen, documents.scratch)) }
    }

    val current = owner
    if (current == null) {
        SignIn(busy, problem, onBack, ::signIn) {
            practising = true
            problem = null
            owner = documents.practise()
        }
        return
    }
    SubPage(
        stringResource(R.string.owner_title), onBack,
        action = {
            if (busy) Note(stringResource(R.string.owner_busy))
            else OverprintButton(stringResource(R.string.owner_add), { adding.launch(arrayOf("*/*")) })
        },
    ) {
        if (current.practice) Note(stringResource(R.string.owner_practising), Modifier.padding(bottom = Space.x4))
        Text(stringResource(R.string.owner_public), style = SnkType.body, color = Snk.colors.ink)
        problem?.let { Problem(it) }
        Column(Modifier.padding(top = Space.x6)) {
            val shown = files
            if (shown != null && shown.isEmpty()) {
                Text(stringResource(R.string.owner_none), style = SnkType.body, color = Snk.colors.inkSoft)
            }
            shown.orEmpty().forEach { file ->
                key(file.file) {
                    OwnersFile(
                        file,
                        open = opened == file.file,
                        last = file == shown?.last(),
                        onToggle = { opened = if (opened == file.file) null else file.file },
                        onRename = { title -> change { it.rename(file, title) } },
                        onReplace = {
                            replacing = file.file
                            replacement.launch(arrayOf("*/*"))
                        },
                        onDelete = { change { it.remove(file) } },
                    )
                }
            }
        }
        SheetButton(
            stringResource(if (current.practice) R.string.owner_stop_practising else R.string.owner_sign_out),
            { if (!busy) leave(null) },
            Modifier.padding(top = Space.x12).fillMaxWidth(),
        )
    }
}

@Composable
private fun SignIn(busy: Boolean, problem: Int?, onBack: () -> Unit, onKey: (String) -> Unit, onPractise: () -> Unit) {
    val typed = rememberTextFieldState()
    SubPage(stringResource(R.string.owner_title), onBack) {
        Text(stringResource(R.string.owner_intro, Business.OWNER), style = SnkType.body, color = Snk.colors.ink)
        TextEntry(typed, stringResource(R.string.owner_key), Modifier.padding(top = Space.x6), secret = true)
        problem?.let { Problem(it) }
        Column(Modifier.padding(top = Space.x4).fillMaxWidth()) {
            if (busy) Note(stringResource(R.string.owner_checking))
            else OverprintButton(stringResource(R.string.owner_sign_in), { typed.text.trim().toString().let { if (it.isNotEmpty()) onKey(it) } })
        }
        SectionTitle(stringResource(R.string.owner_practice))
        Text(stringResource(R.string.owner_practice_note), style = SnkType.body, color = Snk.colors.ink)
        SheetButton(stringResource(R.string.owner_practise), onPractise, Modifier.padding(top = Space.x4).fillMaxWidth())
    }
}

/** One document. Tapping it shows what can be changed. */
@Composable
private fun OwnersFile(
    file: PublishedFile,
    open: Boolean,
    last: Boolean,
    onToggle: () -> Unit,
    onRename: (String) -> Unit,
    onReplace: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = Snk.colors
    LedgerRow(
        Modifier.clickable(role = Role.Button, onClickLabel = stringResource(R.string.owner_change), onClick = onToggle),
        last = last || open,
    ) {
        Column(Modifier.weight(1f).padding(end = Space.x3)) {
            Text(file.title, style = SnkType.heading, color = colors.ink)
            Text(details(file), style = SnkType.small, color = colors.inkSoft)
        }
        Arrow(degrees = { if (open) -90f else 90f })
    }
    if (!open) return
    val title = rememberTextFieldState(file.title)
    var sure by remember { mutableStateOf(false) }
    Column(Modifier.padding(bottom = Space.x6)) {
        TextEntry(title, stringResource(R.string.owner_name))
        SheetButton(
            stringResource(R.string.owner_save_name),
            { title.text.trim().toString().let { if (it.isNotEmpty()) onRename(it) } },
            Modifier.padding(top = Space.x3).fillMaxWidth(),
        )
        Pair(
            Space.x3,
            Modifier.padding(top = Space.x3),
            first = { SheetButton(stringResource(R.string.owner_replace), onReplace, it) },
            second = {
                SheetButton(
                    stringResource(if (sure) R.string.owner_delete_sure else R.string.owner_delete),
                    { if (sure) onDelete() else sure = true },
                    it, colors.coralWash,
                )
            },
        )
    }
}

@Composable
private fun Note(text: String, modifier: Modifier = Modifier) = Text(
    text,
    modifier.fillMaxWidth().background(Snk.colors.aquaWash, RoundedCornerShape(Space.corner)).padding(Space.x4).semantics { liveRegion = LiveRegionMode.Polite },
    style = SnkType.label,
    color = Snk.colors.ink,
)

@Composable
private fun Problem(text: Int) = Text(
    stringResource(text),
    Modifier.padding(top = Space.x4).fillMaxWidth().background(Snk.colors.coralWash, RoundedCornerShape(Space.corner)).padding(Space.x4)
        .semantics { liveRegion = LiveRegionMode.Polite },
    style = SnkType.body,
    color = Snk.colors.ink,
)
