package com.snktaxfin.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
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
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.core.content.edit
import com.snktaxfin.app.R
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What the owner has asked for. One thing at a time, and it always ends with a plain answer. */
@Stable
class Work(private val scope: CoroutineScope, private val onRefused: () -> Unit) {
    var busy by mutableStateOf(false)
        private set
    var problem by mutableStateOf<Int?>(null)

    /** Runs [task], and then [after] whether or not that succeeded, so that the page always shows what is really stored. */
    fun start(@StringRes failed: Int, after: (suspend () -> Unit)? = null, task: suspend () -> Unit) {
        if (busy) return
        busy = true
        problem = null
        scope.launch {
            if (attempt(failed, task) && after != null) attempt(R.string.owner_no_connection, after)
            busy = false
        }
    }

    /** False only if the key was refused. */
    private suspend fun attempt(@StringRes failed: Int, task: suspend () -> Unit): Boolean {
        try {
            task()
        } catch (_: KeyRefused) {
            onRefused()
            problem = R.string.owner_key_wrong
            return false
        } catch (_: TooLarge) {
            problem = R.string.owner_too_large
        } catch (_: IOException) {
            problem = failed
        }
        return true
    }
}

@Composable
fun rememberWork(onRefused: () -> Unit): Work {
    val scope = rememberCoroutineScope()
    val refused by rememberUpdatedState(onRefused)
    return remember { Work(scope) { refused() } }
}

suspend fun <T> inBackground(work: () -> T): T = withContext(Dispatchers.IO) { work() }

/** A list of documents that the owner can add to and change, for everyone or for one client. */
@Composable
fun FolderEditor(
    title: String,
    add: String,
    folder: OwnerDocuments,
    documents: Documents,
    work: Work,
    onBack: () -> Unit,
    above: @Composable () -> Unit,
    below: @Composable () -> Unit,
) {
    val context = LocalContext.current
    var files by remember(folder) { mutableStateOf<List<PublishedFile>?>(null) }
    var opened by rememberSaveable { mutableStateOf<String?>(null) }

    fun change(edit: (OwnerDocuments) -> Unit) = work.start(R.string.owner_failed, after = { files = inBackground { folder.list() } }) {
        inBackground { edit(folder) }
        opened = null
    }

    // Waits for its turn, because this page can open while the last thing is still being finished.
    LaunchedEffect(folder, work.busy) { if (files == null && !work.busy && work.problem == null) change {} }

    val adding = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { chosen: List<Uri> ->
        if (chosen.isNotEmpty()) change { to -> chosen.forEach { to.add(makeReady(context, it, documents.scratch)) } }
    }
    var replacing by rememberSaveable { mutableStateOf<String?>(null) }
    val replacement = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { chosen: Uri? ->
        val old = files?.find { it.file == replacing }
        if (chosen != null && old != null) change { it.replace(old, makeReady(context, chosen, documents.scratch)) }
    }

    SubPage(
        title, onBack,
        action = {
            if (work.busy) Note(stringResource(R.string.owner_busy)) else OverprintButton(add, { adding.launch(arrayOf("*/*")) })
        },
    ) {
        above()
        work.problem?.let { Problem(it) }
        Column(Modifier.padding(top = Space.x1)) {
            val shown = files
            if (shown != null && shown.isEmpty()) {
                Text(stringResource(R.string.owner_none), Modifier.padding(top = Space.x3), style = SnkType.body, color = Snk.colors.inkSoft)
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
        below()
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
            second = { SureButton(stringResource(R.string.owner_delete), stringResource(R.string.owner_delete_sure), onDelete, it) },
        )
    }
}

@Composable
fun Note(text: String, modifier: Modifier = Modifier) = Text(
    text,
    modifier.fillMaxWidth().background(Snk.colors.aquaWash, RoundedCornerShape(Space.corner)).padding(Space.x4).semantics { liveRegion = LiveRegionMode.Polite },
    style = SnkType.label,
    color = Snk.colors.ink,
)

@Composable
fun Problem(text: Int) = Text(
    stringResource(text),
    Modifier.padding(top = Space.x4).fillMaxWidth().background(Snk.colors.coralWash, RoundedCornerShape(Space.corner)).padding(Space.x4)
        .semantics { liveRegion = LiveRegionMode.Polite },
    style = SnkType.body,
    color = Snk.colors.ink,
)

/** Asks "sure?" by changing its own words, and does it only on the second tap. */
@Composable
fun SureButton(text: String, sure: String, onSure: () -> Unit, modifier: Modifier = Modifier) {
    var asked by remember { mutableStateOf(false) }
    SheetButton(if (asked) sure else text, { if (asked) { asked = false; onSure() } else asked = true }, modifier, Snk.colors.coralWash)
}
