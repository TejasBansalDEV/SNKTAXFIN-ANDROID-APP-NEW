package com.snktaxfin.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.sheets.Mark
import com.snktaxfin.app.sheets.MarkArt

/** A page behind one of the tabs: a large title that scrolls with the content. */
@Composable
fun TabPage(title: String, note: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())) {
        Content(Modifier.padding(top = Space.x6, bottom = Space.x12)) {
            Text(title, Modifier.semantics { heading() }, style = SnkType.display, color = Snk.colors.ink)
            if (note != null) {
                Text(note, Modifier.padding(top = Space.x2), style = SnkType.body, color = Snk.colors.inkSoft)
            }
            content()
        }
    }
}

/** A page opened from another one: a back button and title that stay put, and room for a main action below. */
@Composable
fun SubPage(
    title: String,
    onBack: () -> Unit,
    scroll: ScrollState = rememberScrollState(),
    action: @Composable (ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val line = Snk.colors.line
    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        Box(
            Modifier.fillMaxWidth().drawBehind {
                if (scroll.value > 0) drawLine(line, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
            },
            contentAlignment = Alignment.Center,
        ) {
            // The arrow itself, not its larger touch area, lines up with the margin.
            Row(
                Modifier.widthIn(max = MAX_WIDTH).fillMaxWidth().heightIn(min = 64.dp).padding(start = Space.x2, end = Space.margin, top = Space.x2, bottom = Space.x2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BackButton(onBack)
                Text(
                    title,
                    Modifier.padding(start = Space.x1).semantics { heading() },
                    style = SnkType.title,
                    color = Snk.colors.ink,
                )
            }
        }
        Column(Modifier.weight(1f).verticalScroll(scroll)) {
            val end = if (action == null) Modifier.navigationBarsPadding() else Modifier
            Content(end.padding(top = Space.x3, bottom = Space.x12), content)
        }
        if (action != null) ActionBar(action)
    }
}

/** Holds a page's main action at the bottom of the screen, always in reach. */
@Composable
fun ActionBar(content: @Composable ColumnScope.() -> Unit) {
    val line = Snk.colors.line
    Box(
        Modifier
            .fillMaxWidth()
            .background(Snk.colors.paper)
            .drawBehind { drawLine(line, Offset.Zero, Offset(size.width, 0f), 1.dp.toPx()) }
            .navigationBarsPadding()
            .padding(horizontal = Space.margin, vertical = Space.x3),
        contentAlignment = Alignment.Center,
    ) {
        Column(Modifier.widthIn(max = MAX_WIDTH), Arrangement.spacedBy(Space.x3), content = content)
    }
}

/** One line of a list where every item has its own mark. Pressing it presses the mark's two sheets together. */
@Composable
fun MarkRow(mark: Mark, name: String, summary: String, last: Boolean, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val apart by animateFloatAsState(if (pressed) -0.35f else 0f, Motion.press(), label = "press")
    LedgerRow(Modifier.clickable(source, indication = null, role = Role.Button, onClick = onClick), last) {
        MarkArt(mark, Modifier.travels(mark).size(64.dp)) { apart }
        Column(Modifier.padding(start = Space.x4)) {
            Text(name, style = SnkType.heading, color = Snk.colors.ink)
            Text(summary, Modifier.padding(top = Space.x1), style = SnkType.small, color = Snk.colors.inkSoft)
        }
    }
}
