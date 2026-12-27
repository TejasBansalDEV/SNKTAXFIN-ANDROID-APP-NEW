package com.snktaxfin.app.ui

import android.text.format.DateFormat
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.snktaxfin.app.R
import com.snktaxfin.app.actions.Contact
import com.snktaxfin.app.calculators.rupees
import com.snktaxfin.app.content.Business
import com.snktaxfin.app.content.Office
import com.snktaxfin.app.content.OfficeStatus
import com.snktaxfin.app.content.officeStatus
import com.snktaxfin.app.content.services
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Pair
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.design.isTight
import com.snktaxfin.app.design.roomAcross
import com.snktaxfin.app.sheets.Arrow
import com.snktaxfin.app.sheets.Mark
import com.snktaxfin.app.sheets.MarkArt
import com.snktaxfin.app.sheets.OverprintButton
import com.snktaxfin.app.sheets.RowArrow
import com.snktaxfin.app.sheets.SheetButton
import com.snktaxfin.app.sheets.SnkMark
import com.snktaxfin.app.sheets.SnkStrips
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun HomePage(contact: Contact, go: (Route) -> Unit, clock: () -> ZonedDateTime) {
    val scroll = rememberScrollState()
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val logoWidth = minOf(maxWidth - Space.margin * 2, 460.dp)
        val logoHeight = logoWidth * (SnkStrips.HEIGHT / SnkStrips.WIDTH)
        val side = maxOf(Space.margin, (maxWidth - MAX_WIDTH) / 2 + Space.margin)
        val logoTop = statusBar + Space.x6

        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Spacer(Modifier.height(logoTop + logoHeight))
            Content {
                Hero(contact, clock)
                SectionTitle(stringResource(R.string.home_services))
                ServiceGrid(go)
                BigSheet(
                    stringResource(R.string.home_documents), stringResource(R.string.home_documents_note),
                    Mark.Documents, Snk.colors.aquaWash, Modifier.padding(top = Space.x12),
                ) { go(Route.documents()) }
                BigSheet(
                    stringResource(R.string.home_yours), stringResource(R.string.home_yours_note, Business.OWNER),
                    Mark.Private, Snk.colors.coralWash, Modifier.padding(top = Space.x4),
                ) { go(Route.Yours) }
                About(go)
                Visit(contact)
                val privacy = stringResource(R.string.privacy)
                Row(
                    Modifier
                        .padding(top = Space.x6, bottom = Space.x12)
                        .fillMaxWidth()
                        .heightIn(min = Space.touch)
                        .clickable(role = Role.Button) { go(Route.Privacy) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(privacy, Modifier.weight(1f), style = SnkType.label, color = Snk.colors.inkSoft)
                    RowArrow()
                }
            }
        }
        ShrinkingLogo(statusBar, logoTop, side, logoWidth, logoHeight) { scroll.value }
    }
}

/**
 * The logo opens at full width and, as the page scrolls, settles into a small mark at the top. Its bottom edge
 * moves at exactly the speed of the page, so it feels attached to the content and not floating over it.
 */
@Composable
private fun ShrinkingLogo(statusBar: Dp, top: Dp, side: Dp, width: Dp, height: Dp, scrolled: () -> Int) {
    var played by rememberSaveable { mutableStateOf(false) }
    val arrive = remember { Animatable(if (played) 1f else 0f) }
    LaunchedEffect(Unit) {
        arrive.animateTo(1f, tween(1300, easing = LinearEasing))
        played = true
    }
    val colors = Snk.colors
    val bar = 56.dp
    val smallHeight = 24.dp
    val small = smallHeight / height
    val smallTop = statusBar + (bar - smallHeight) / 2
    val distance = with(LocalDensity.current) { (top + height - smallTop - smallHeight).toPx() }
    fun shrunk() = (scrolled() / distance).coerceIn(0f, 1f)

    Canvas(Modifier.fillMaxWidth().height(statusBar + bar)) {
        val solid = ((shrunk() - 0.9f) * 10f).coerceIn(0f, 1f)
        // The status bar is always covered, so page text never runs under the clock.
        drawRect(colors.paper, size = size.copy(height = statusBar.toPx()))
        if (solid > 0f) {
            drawRect(colors.paper, alpha = solid)
            drawLine(colors.line, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx(), alpha = solid)
        }
    }
    SnkMark(
        Modifier
            .offset(x = side)
            .width(width)
            .graphicsLayer {
                val f = shrunk()
                val fit = 1f + (small - 1f) * f
                transformOrigin = TransformOrigin(0f, 0f)
                scaleX = fit
                scaleY = fit
                translationY = lerp(top, smallTop, f).toPx()
            },
    ) { arrive.value }
}

@Composable
private fun Hero(contact: Contact, clock: () -> ZonedDateTime) {
    Text(
        stringResource(R.string.home_headline),
        Modifier.padding(top = Space.x6).semantics { heading() },
        style = SnkType.display,
        color = Snk.colors.ink,
    )
    Text(
        stringResource(R.string.home_with, Business.OWNER, Business.OWNER_ROLE),
        Modifier.padding(top = Space.x2),
        style = SnkType.body,
        color = Snk.colors.inkSoft,
    )
    OpenNow(clock, Modifier.padding(top = Space.x4))
    ContactButtons(contact)
}

@Composable
fun ContactButtons(contact: Contact) {
    val message = stringResource(R.string.message_general)
    val subject = stringResource(R.string.email_subject)
    OverprintButton(stringResource(R.string.call), contact::call, Modifier.padding(top = Space.x6))
    Pair(
        Space.x3,
        Modifier.padding(top = Space.x3),
        first = { SheetButton(stringResource(R.string.whatsapp), { contact.whatsApp(message) }, it) },
        second = { SheetButton(stringResource(R.string.email), { contact.email(subject) }, it, Snk.colors.coralWash) },
    )
}

/** Two small sheets that are together while the office is open and apart while it is closed, plus the words. */
@Composable
fun OpenNow(clock: () -> ZonedDateTime, modifier: Modifier = Modifier) {
    val status by produceState(officeStatus(clock())) {
        while (true) {
            delay(30_000)
            value = officeStatus(clock())
        }
    }
    val apart by animateFloatAsState(if (status is OfficeStatus.Open) 0f else 0.5f, Motion.sheet(), label = "open")
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        MarkArt(Mark.ServicesTab, Modifier.size(18.dp)) { apart }
        Text(statusText(status), Modifier.padding(start = Space.x3), style = SnkType.label, color = Snk.colors.ink)
    }
}

@Composable
private fun statusText(status: OfficeStatus): String = when (status) {
    is OfficeStatus.Open -> stringResource(R.string.open_until, clockTime(status.until))
    is OfficeStatus.Closed -> when (status.daysAway) {
        0 -> stringResource(R.string.opens_today, clockTime(status.opens))
        1 -> stringResource(R.string.opens_tomorrow, clockTime(status.opens))
        else -> stringResource(R.string.opens_on, status.day.getDisplayName(TextStyle.FULL, Locale.ENGLISH), clockTime(status.opens))
    }
}

/** "9 am", or "09:00" if the phone uses the 24-hour clock. */
@Composable
private fun clockTime(time: LocalTime): String {
    val pattern = if (DateFormat.is24HourFormat(LocalContext.current)) "HH:mm" else if (time.minute == 0) "h a" else "h:mm a"
    return time.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH)).replace("AM", "am").replace("PM", "pm")
}

@Composable
private fun ServiceGrid(go: (Route) -> Unit) {
    val perRow = if (roomAcross() < 240.dp) 1 else 2
    Column(verticalArrangement = Arrangement.spacedBy(Space.x4)) {
        services.chunked(perRow).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.x4)) {
                row.forEach { MarkTile(it.mark, it.name, perRow == 1, Modifier.weight(1f)) { go(Route.service(it.mark)) } }
            }
        }
    }
}

/** Pressing a mark presses its two sheets together. With very large text the name moves [beside] the mark. */
@Composable
private fun MarkTile(mark: Mark, name: String, beside: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val apart by animateFloatAsState(if (pressed) -0.35f else 0f, Motion.press(), label = "press")
    val tile = modifier
        .clickable(source, indication = null, role = Role.Button, onClick = onClick)
        .padding(vertical = Space.x2)
    if (beside) {
        Row(tile, verticalAlignment = Alignment.CenterVertically) {
            MarkArt(mark, Modifier.travels(mark).size(72.dp)) { apart }
            Text(name, Modifier.padding(start = Space.x4), style = SnkType.label, color = Snk.colors.ink)
        }
    } else {
        Column(tile) {
            MarkArt(mark, Modifier.travels(mark).size(88.dp)) { apart }
            Text(name, Modifier.padding(top = Space.x2), style = SnkType.label, color = Snk.colors.ink)
        }
    }
}

@Composable
private fun BigSheet(title: String, note: String, mark: Mark, sheet: Color, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Space.corner))
            .background(sheet)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(Space.x6),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.x4),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = SnkType.title, color = Snk.colors.ink)
            Text(
                note,
                Modifier.padding(top = Space.x2),
                style = SnkType.body,
                color = Snk.colors.ink,
            )
        }
        if (!isTight()) MarkArt(mark, Modifier.size(96.dp))
    }
}

@Composable
private fun About(go: (Route) -> Unit) {
    SectionTitle(stringResource(R.string.home_about))
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Space.corner))
            .background(Snk.colors.coralWash)
            .padding(Space.x6),
    ) {
        Text(Business.OWNER, style = SnkType.display, color = Snk.colors.ink)
        Text("${Business.OWNER_ROLE}. ${Business.EXPERIENCE}.", Modifier.padding(top = Space.x1), style = SnkType.body, color = Snk.colors.ink)
        Text(
            Business.qualifications.joinToString("\n"),
            Modifier.padding(top = Space.x4),
            style = SnkType.label,
            color = Snk.colors.ink,
        )
        Row(
            Modifier
                .padding(top = Space.x6)
                .clip(RoundedCornerShape(Space.corner))
                .background(Snk.colors.paper)
                .clickable(role = Role.Button) { go(Route.Published) }
                .heightIn(min = Space.touch)
                .padding(horizontal = Space.x4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.x2),
        ) {
            Text(stringResource(R.string.home_published), Modifier.weight(1f, fill = false), style = SnkType.label, color = Snk.colors.ink)
            Arrow()
        }
    }
}

@Composable
fun Visit(contact: Contact) {
    SectionTitle(stringResource(R.string.home_visit), gap = Space.x1)
    val tight = isTight()
    Business.offices.forEach { office: Office ->
        val spoken = stringResource(R.string.directions_to, office.name)
        val button = @Composable { modifier: Modifier ->
            SheetButton(
                stringResource(R.string.directions),
                { contact.directions(office) },
                modifier.semantics { contentDescription = spoken },
            )
        }
        LedgerRow {
            Column(Modifier.weight(1f)) {
                Text(office.name, style = SnkType.small, color = Snk.colors.inkSoft)
                Text(office.address, style = SnkType.body, color = Snk.colors.ink)
                if (tight) button(Modifier.padding(top = Space.x3))
            }
            if (!tight) button(Modifier.padding(start = Space.x4))
        }
    }
    LedgerPair(
        stringResource(R.string.hours),
        stringResource(R.string.hours_value, clockTime(Business.opens), clockTime(Business.closes)),
    )
    LedgerPair(stringResource(R.string.sunday), stringResource(R.string.closed))
    LedgerPair(stringResource(R.string.fee), rupees(Business.CONSULTATION_FEE), last = true)
    Text(stringResource(R.string.call_first), style = SnkType.small, color = Snk.colors.inkSoft)
}
