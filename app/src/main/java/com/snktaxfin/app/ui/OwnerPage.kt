package com.snktaxfin.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.snktaxfin.app.R
import com.snktaxfin.app.content.Business
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.published.Documents
import com.snktaxfin.app.sheets.Mark
import com.snktaxfin.app.sheets.OverprintButton
import com.snktaxfin.app.sheets.SheetButton
import com.snktaxfin.app.sheets.TextEntry

/** Where the owner signs in, and looks after the documents that everyone sees. */
@Composable
fun OwnerPage(documents: Documents, onBack: () -> Unit, onClients: (practice: Boolean) -> Unit) {
    var practising by rememberSaveable { mutableStateOf(false) }
    var owner by remember { mutableStateOf(if (practising) documents.practise() else documents.owner()) }

    fun leave() {
        if (!practising) documents.signOut()
        practising = false
        owner = null
    }

    val work = rememberWork(::leave)
    val current = owner
    if (current == null) {
        SignIn(
            work.busy, work.problem, onBack,
            onKey = { key -> work.start(R.string.owner_no_connection) { owner = inBackground { documents.signIn(key) } } },
            onPractise = {
                practising = true
                work.problem = null
                owner = documents.practise()
            },
        )
        return
    }
    FolderEditor(
        stringResource(R.string.owner_title), stringResource(R.string.owner_add), current, documents, work, onBack,
        above = {
            if (current.practice) Note(stringResource(R.string.owner_practising), Modifier.padding(bottom = Space.x2))
            MarkRow(Mark.Private, stringResource(R.string.clients), stringResource(R.string.clients_summary), last = true) { onClients(current.practice) }
            SectionTitle(stringResource(R.string.owner_public_title), gap = Space.x2, top = Space.x8)
            Text(stringResource(R.string.owner_public), style = SnkType.body, color = Snk.colors.ink)
        },
        below = {
            SheetButton(
                stringResource(if (current.practice) R.string.owner_stop_practising else R.string.owner_sign_out),
                { if (!work.busy) leave() },
                Modifier.padding(top = Space.x12).fillMaxWidth(),
            )
        },
    )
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
