package com.snktaxfin.app.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.core.content.edit
import com.snktaxfin.app.R
import com.snktaxfin.app.actions.Contact
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.design.shrinkToFit
import com.snktaxfin.app.published.Client
import com.snktaxfin.app.published.Clients
import com.snktaxfin.app.published.Code
import com.snktaxfin.app.published.Documents
import com.snktaxfin.app.published.WrongSecret
import com.snktaxfin.app.sheets.OverprintButton
import com.snktaxfin.app.sheets.RowArrow
import com.snktaxfin.app.sheets.SheetButton
import com.snktaxfin.app.sheets.TextEntry

/** More clients than this and there is a box to find one by name. */
private const val EASY_TO_SCAN = 8

/** Where the owner gives each client a code and documents of their own. */
@Composable
fun ClientsPage(documents: Documents, contact: Contact, practice: Boolean, onBack: () -> Unit) {
    val clients = remember { if (practice) documents.practiseClients() else documents.clients() }
    var all by remember { mutableStateOf<List<Client>?>(null) }
    var earlierKey by remember { mutableStateOf(false) }
    var opened by rememberSaveable { mutableStateOf<String?>(null) }
    val work = rememberWork { if (!practice) documents.signOut() }

    fun change(@StringRes failed: Int = R.string.owner_failed, edit: suspend (Clients) -> Unit) {
        if (clients == null) return
        val load = suspend {
            try {
                all = inBackground { clients.list() }
                earlierKey = false
            } catch (_: WrongSecret) {
                earlierKey = true
            }
        }
        work.start(failed, load) { edit(clients) }
    }
    LaunchedEffect(Unit) { if (clients == null) work.problem = R.string.owner_key_wrong else change {} }

    val client = all?.find { it.id == opened }
    BackHandler(client != null) { opened = null }
    when {
        clients != null && client != null -> ClientPage(
            client, clients, documents, contact, work,
            onBack = { opened = null },
            onRename = { name -> change { inBackground { it.rename(client, name) } } },
            onNewCode = { change { inBackground { it.newCode(client) } } },
            onRemove = { change { inBackground { it.remove(client) } } },
        )
        earlierKey -> EarlierKey(
            work, onBack,
            onKey = { key -> change(R.string.clients_earlier_wrong) { inBackground { it.bringOver(key) } } },
            onStartAgain = { change { inBackground { it.startAgain() } } },
        )
        else -> ClientList(
            all, practice, work, onBack,
            onOpen = {
                work.problem = null
                opened = it.id
            },
            onAdd = { name -> change { opened = inBackground { it.add(name) }.id } },
        )
    }
}

@Composable
private fun ClientList(all: List<Client>?, practice: Boolean, work: Work, onBack: () -> Unit, onOpen: (Client) -> Unit, onAdd: (String) -> Unit) {
    val name = rememberTextFieldState()
    val find = rememberTextFieldState()
    SubPage(stringResource(R.string.clients), onBack) {
        if (practice) Note(stringResource(R.string.owner_practising), Modifier.padding(bottom = Space.x4))
        Text(stringResource(R.string.clients_intro), style = SnkType.body, color = Snk.colors.ink)
        work.problem?.let { Problem(it) }
        if (all != null) {
            TextEntry(name, stringResource(R.string.clients_name), Modifier.padding(top = Space.x6))
        }
        Column(Modifier.padding(top = Space.x4)) {
            if (work.busy) Note(stringResource(R.string.owner_busy))
            else if (all != null) OverprintButton(stringResource(R.string.clients_add), { name.text.trim().toString().let { if (it.isNotEmpty()) onAdd(it) } })
        }
        if (all.isNullOrEmpty()) return@SubPage
        SectionTitle(stringResource(R.string.clients_all), gap = Space.x1)
        if (all.size > EASY_TO_SCAN) TextEntry(find, stringResource(R.string.clients_find), Modifier.padding(vertical = Space.x3))
        val shown = all.filter { it.name.contains(find.text.trim(), ignoreCase = true) }
        shown.forEach { client ->
            key(client.id) { ClientRow(client, last = client == shown.last()) { if (!work.busy) onOpen(client) } }
        }
        if (shown.isEmpty()) Text(stringResource(R.string.clients_not_found), style = SnkType.body, color = Snk.colors.inkSoft)
    }
}

@Composable
private fun ClientRow(client: Client, last: Boolean, onClick: () -> Unit) = LedgerRow(Modifier.clickable(role = Role.Button, onClick = onClick), last) {
    Column(Modifier.weight(1f).padding(end = Space.x3)) {
        Text(client.name, style = SnkType.heading, color = Snk.colors.ink)
        Text(Code.shown(client.code), Modifier.shrinkToFit(), style = SnkType.small, color = Snk.colors.inkSoft, softWrap = false)
    }
    RowArrow()
}

/** One client: the code, the documents, and what can be changed about the client. */
@Composable
private fun ClientPage(
    client: Client,
    clients: Clients,
    documents: Documents,
    contact: Contact,
    work: Work,
    onBack: () -> Unit,
    onRename: (String) -> Unit,
    onNewCode: () -> Unit,
    onRemove: () -> Unit,
) {
    val folder = remember(client.code) { clients.documents(client) }
    val code = Code.shown(client.code)
    val message = stringResource(R.string.client_message, code, LocalContext.current.packageName)
    FolderEditor(
        client.name, stringResource(R.string.client_add), folder, documents, work, onBack,
        above = {
            if (clients.practice) Note(stringResource(R.string.owner_practising), Modifier.padding(bottom = Space.x4))
            Column(Modifier.fillMaxWidth().background(Snk.colors.aquaWash, RoundedCornerShape(Space.corner)).padding(Space.x6)) {
                Text(stringResource(R.string.client_code), style = SnkType.label, color = Snk.colors.ink)
                SelectionContainer(Modifier.padding(top = Space.x1)) { Text(code, Modifier.shrinkToFit(), style = SnkType.title, color = Snk.colors.ink, softWrap = false) }
                Text(stringResource(R.string.client_code_note), Modifier.padding(top = Space.x2), style = SnkType.body, color = Snk.colors.ink)
                SheetButton(stringResource(R.string.client_send), { contact.share(message) }, Modifier.padding(top = Space.x4).fillMaxWidth(), Snk.colors.paper)
            }
            if (client.old.isNotEmpty()) Problem(R.string.client_old_code)
            SectionTitle(stringResource(R.string.client_documents), gap = Space.x1, top = Space.x8)
        },
        below = {
            val name = rememberTextFieldState(client.name)
            SectionTitle(stringResource(R.string.client_change))
            TextEntry(name, stringResource(R.string.clients_name))
            SheetButton(
                stringResource(R.string.owner_save_name),
                { name.text.trim().toString().let { if (it.isNotEmpty()) onRename(it) } },
                Modifier.padding(top = Space.x3).fillMaxWidth(),
            )
            Text(stringResource(R.string.client_new_code_note), Modifier.padding(top = Space.x8), style = SnkType.body, color = Snk.colors.ink)
            SureButton(
                stringResource(R.string.client_new_code), stringResource(R.string.client_new_code_sure), onNewCode,
                Modifier.padding(top = Space.x3).fillMaxWidth(),
            )
            Text(stringResource(R.string.client_remove_note), Modifier.padding(top = Space.x8), style = SnkType.body, color = Snk.colors.ink)
            SureButton(
                stringResource(R.string.client_remove), stringResource(R.string.client_remove_sure), onRemove,
                Modifier.padding(top = Space.x3).fillMaxWidth(),
            )
        },
    )
}

/** The list is locked with the owner's key, so after a new key it must be opened once with the one before. */
@Composable
private fun EarlierKey(work: Work, onBack: () -> Unit, onKey: (String) -> Unit, onStartAgain: () -> Unit) {
    val typed = rememberTextFieldState()
    SubPage(stringResource(R.string.clients), onBack) {
        Text(stringResource(R.string.clients_earlier), style = SnkType.body, color = Snk.colors.ink)
        TextEntry(typed, stringResource(R.string.clients_earlier_key), Modifier.padding(top = Space.x6), secret = true)
        work.problem?.let { Problem(it) }
        Column(Modifier.padding(top = Space.x4)) {
            if (work.busy) Note(stringResource(R.string.owner_busy))
            else OverprintButton(stringResource(R.string.clients_bring), { typed.text.trim().toString().let { if (it.isNotEmpty()) onKey(it) } })
        }
        SectionTitle(stringResource(R.string.clients_lost))
        Text(stringResource(R.string.clients_lost_note), style = SnkType.body, color = Snk.colors.ink)
        SureButton(
            stringResource(R.string.clients_start_again), stringResource(R.string.clients_start_again_sure), onStartAgain,
            Modifier.padding(top = Space.x4).fillMaxWidth(),
        )
    }
}
