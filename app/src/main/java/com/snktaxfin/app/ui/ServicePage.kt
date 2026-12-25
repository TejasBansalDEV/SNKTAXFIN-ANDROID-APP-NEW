package com.snktaxfin.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.R
import com.snktaxfin.app.actions.Contact
import com.snktaxfin.app.calculators.rupees
import com.snktaxfin.app.content.Business
import com.snktaxfin.app.content.ReadyPapers
import com.snktaxfin.app.content.Service
import com.snktaxfin.app.content.Tool
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.sheets.MarkArt
import com.snktaxfin.app.sheets.OverprintButton
import com.snktaxfin.app.sheets.PaperPile
import com.snktaxfin.app.sheets.SheetButton

@Composable
fun ServicePage(service: Service, contact: Contact, onBack: () -> Unit, openEmi: () -> Unit) {
    val colors = Snk.colors
    val scroll = rememberScrollState()
    var titleHeight by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
                Header(service)
                Content(Modifier.padding(bottom = Space.x12)) {
                    Text(
                        service.name,
                        Modifier.padding(top = Space.x6).onSizeChanged { titleHeight = it.height }.semantics { heading() },
                        style = SnkType.display,
                        color = colors.ink,
                    )
                    Text(service.summary, Modifier.padding(top = Space.x2), style = SnkType.body, color = colors.inkSoft)

                    SectionTitle(stringResource(R.string.helps_with), gap = Space.x1)
                    service.helpsWith.forEachIndexed { i, help ->
                        LedgerRow(last = i == service.helpsWith.lastIndex) {
                            Text(help, style = SnkType.body, color = colors.ink)
                        }
                    }
                    if (service.showsFee) {
                        Row(
                            Modifier
                                .padding(top = Space.x4)
                                .fillMaxWidth()
                                .background(colors.aquaWash, RoundedCornerShape(Space.corner))
                                .padding(Space.x4),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(stringResource(R.string.fee), Modifier.weight(1f), style = SnkType.body, color = colors.ink)
                            Text(rupees(Business.CONSULTATION_FEE), style = SnkType.figure, color = colors.ink)
                        }
                    }
                    if (service.tool == Tool.Emi) {
                        SheetButton(stringResource(R.string.open_emi), openEmi, Modifier.padding(top = Space.x4).fillMaxWidth())
                    }
                    Papers(service)
                    if (service.note != null) {
                        SectionTitle(stringResource(R.string.good_to_know))
                        Text(
                            service.note,
                            Modifier
                                .fillMaxWidth()
                                .background(colors.coralWash, RoundedCornerShape(Space.corner))
                                .padding(Space.x6),
                            style = SnkType.body,
                            color = colors.ink,
                        )
                    }
                }
            }
            TopBar(service.name, onBack, titleHeight) { scroll.value }
        }
        val message = stringResource(R.string.message_service, service.name)
        Box(
            Modifier
                .fillMaxWidth()
                .background(colors.paper)
                .drawBehind { drawLine(colors.line, Offset.Zero, Offset(size.width, 0f), 1.dp.toPx()) }
                .navigationBarsPadding()
                .padding(horizontal = Space.margin, vertical = Space.x3),
            contentAlignment = Alignment.Center,
        ) {
            OverprintButton(stringResource(R.string.ask_whatsapp), { contact.whatsApp(message) }, Modifier.widthIn(max = MAX_WIDTH))
        }
    }
}

/** The back button, which gains a solid bar and the service's name once the header has scrolled away. */
@Composable
private fun TopBar(name: String, onBack: () -> Unit, titleHeight: Int, scrolled: () -> Int) {
    val colors = Snk.colors
    val density = LocalDensity.current
    val headerGone = with(density) { (HEADER_TOP + HEADER_MARK * (88f / 96f) - BAR).toPx() }
    val titleGone = headerGone + titleHeight
    val fade = with(density) { Space.x6.toPx() }
    fun after(point: Float) = ((scrolled() - point) / fade).coerceIn(0f, 1f)
    Row(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                val solid = after(headerGone - fade)
                drawRect(colors.paper, alpha = solid)
                drawLine(colors.line, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx(), alpha = solid)
            }
            .statusBarsPadding()
            .height(BAR)
            .padding(horizontal = Space.margin),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BackButton(onBack)
        Text(
            name,
            Modifier.padding(start = Space.x2).graphicsLayer { alpha = after(titleGone) }.clearAndSetSemantics {},
            style = SnkType.heading,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The mark stands on the edge of the sheet, and its two shapes slide together as the page arrives. */
@Composable
private fun Header(service: Service) {
    val apart = remember { Animatable(1f) }
    LaunchedEffect(Unit) { apart.animateTo(0f, Motion.sheet()) }
    Content(Modifier.background(Snk.colors.aquaWash).statusBarsPadding()) {
        // The mark's own ground line is 88 of 96, so this offset stands it exactly on the edge.
        MarkArt(
            service.mark,
            Modifier
                .padding(top = HEADER_TOP)
                .layoutBaseline(HEADER_MARK * (8f / 96f))
                .travels(service.mark)
                .size(HEADER_MARK),
        ) { apart.value }
    }
}

private val HEADER_MARK = 184.dp
private val HEADER_TOP = 80.dp
private val BAR = 64.dp

@Composable
private fun Papers(service: Service) {
    val context = LocalContext.current
    val store = remember(context) { ReadyPapers(context) }
    var ready by remember(service) { mutableStateOf(store.load(service.mark) intersect service.papers.toSet()) }
    SectionTitle(stringResource(R.string.papers_to_bring))
    PaperPile(service.papers, ready, {
        ready = if (it in ready) ready - it else ready + it
        store.save(service.mark, ready)
    })
    Text(
        stringResource(R.string.papers_note),
        Modifier.padding(top = Space.x3),
        style = SnkType.small,
        color = Snk.colors.inkSoft,
    )
}
