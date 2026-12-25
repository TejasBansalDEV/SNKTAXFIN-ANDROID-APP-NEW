package com.snktaxfin.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.R
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.sheets.Arrow

/** Keeps text a comfortable width on tablets and in landscape, with the same margin on every screen. */
@Composable
fun Content(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = MAX_WIDTH).fillMaxWidth().padding(horizontal = Space.margin), content = content)
    }
}

val MAX_WIDTH = 600.dp

/** [gap] is smaller above a ledger, whose rows bring their own space. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, gap: Dp = Space.x4) {
    Text(
        text,
        modifier.padding(top = Space.x12, bottom = gap).semantics { heading() },
        style = SnkType.title,
        color = Snk.colors.ink,
    )
}

/** A row under a thin rule, like a line in a ledger. */
@Composable
fun LedgerRow(modifier: Modifier = Modifier, last: Boolean = false, content: @Composable RowScope.() -> Unit) {
    val line = Snk.colors.line
    Row(
        modifier
            .fillMaxWidth()
            .drawBehind { if (!last) drawLine(line, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx()) }
            .padding(vertical = Space.x4),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun BackButton(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val name = stringResource(R.string.back)
    Box(
        modifier
            .size(Space.touch)
            .clip(RoundedCornerShape(Space.corner))
            .background(Snk.colors.paper)
            .clickable(role = Role.Button, onClick = onBack)
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) { Arrow(degrees = { 180f }) }
}

/** Says plainly that a screen is still to come. Every use of this goes away in the next step. */
@Composable
fun NotBuiltYet(name: String, onBack: (() -> Unit)? = null) {
    Content(Modifier.fillMaxSize().statusBarsPadding().padding(top = Space.x3)) {
        if (onBack != null) BackButton(onBack)
        Text(stringResource(R.string.not_built_title), Modifier.padding(top = Space.x12), style = SnkType.display, color = Snk.colors.ink)
        Text(
            stringResource(R.string.not_built_note, name),
            Modifier.padding(top = Space.x3),
            style = SnkType.body,
            color = Snk.colors.inkSoft,
        )
    }
}

/** Lets something hang [below] its own box, so a drawing's ground line can sit exactly on an edge. */
fun Modifier.layoutBaseline(below: Dp): Modifier = layout { measurable, constraints ->
    val item = measurable.measure(constraints)
    layout(item.width, item.height - below.roundToPx()) { item.place(0, 0) }
}
