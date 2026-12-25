package com.snktaxfin.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.snktaxfin.app.R
import com.snktaxfin.app.actions.Contact
import com.snktaxfin.app.content.Business
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.design.shrinkToFit
import com.snktaxfin.app.sheets.RowArrow
import java.time.ZonedDateTime

@Composable
fun ContactPage(contact: Contact, clock: () -> ZonedDateTime) {
    val colors = Snk.colors
    TabPage(stringResource(R.string.tab_contact)) {
        OpenNow(clock, Modifier.padding(top = Space.x3))
        Column(
            Modifier
                .padding(top = Space.x6)
                .fillMaxWidth()
                .background(colors.coralWash, RoundedCornerShape(Space.corner))
                .padding(Space.x6),
        ) {
            Text(stringResource(R.string.contact_phone), style = SnkType.label, color = colors.ink)
            // Can be selected and copied.
            SelectionContainer {
                Text(Business.PHONE_SHOWN, Modifier.shrinkToFit(), style = SnkType.figureLarge, color = colors.ink, softWrap = false)
            }
        }
        ContactButtons(contact)
        val subject = stringResource(R.string.email_subject)
        SectionTitle(stringResource(R.string.contact_online), gap = Space.x1)
        LinkRow(stringResource(R.string.email), Business.EMAIL) { contact.email(subject) }
        LinkRow(stringResource(R.string.contact_website), Business.WEBSITE, last = true, onClick = contact::website)
        Visit(contact)
    }
}

@Composable
private fun LinkRow(name: String, value: String, last: Boolean = false, onClick: () -> Unit) {
    LedgerRow(Modifier.clickable(role = Role.Button, onClick = onClick), last) {
        Column(Modifier.weight(1f).padding(end = Space.x3)) {
            Text(name, style = SnkType.small, color = Snk.colors.inkSoft)
            Text(value, Modifier.shrinkToFit(), style = SnkType.body, color = Snk.colors.ink, softWrap = false)
        }
        RowArrow()
    }
}
