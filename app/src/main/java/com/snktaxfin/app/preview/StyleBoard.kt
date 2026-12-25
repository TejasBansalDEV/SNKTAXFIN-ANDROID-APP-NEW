package com.snktaxfin.app.preview

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.calculators.emi
import com.snktaxfin.app.calculators.rupees
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.sheets.LoanSheets
import com.snktaxfin.app.sheets.LookThrough
import com.snktaxfin.app.sheets.OverprintButton
import com.snktaxfin.app.sheets.PaperPile
import com.snktaxfin.app.sheets.Mark
import com.snktaxfin.app.sheets.MarkArt
import com.snktaxfin.app.sheets.SheetButton
import com.snktaxfin.app.sheets.SheetSlider
import com.snktaxfin.app.sheets.SnkMark
import com.snktaxfin.app.sheets.overprint
import com.snktaxfin.app.sheets.sheetPath
import java.math.BigDecimal
import kotlinx.coroutines.launch

/**
 * Step 1 of the build: the design language on one page, for the owner to review. It is a working preview, not a
 * screen of the finished app, and it is removed once the real Home screen exists.
 */
@Composable
fun StyleBoard(modifier: Modifier = Modifier, workingOpen: Boolean = false) {
    Column(
        modifier
            .background(Snk.colors.paper)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = Space.margin)
            .padding(top = Space.x12, bottom = Space.x12),
        verticalArrangement = Arrangement.spacedBy(Space.x12),
    ) {
        Opening()
        Colours()
        Words()
        Services()
        Emi(workingOpen)
        Papers()
        Buttons()
    }
}

@Composable
private fun Opening() {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    suspend fun play() {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1300, easing = LinearEasing))
    }
    LaunchedEffect(Unit) { play() }
    Column {
        SnkMark(
            Modifier
                .fillMaxWidth()
                .clickable(remember { MutableInteractionSource() }, indication = null, onClickLabel = "Play again") {
                    scope.launch { play() }
                },
        ) { progress.value }
        Text(
            "Tax Fin",
            Modifier.padding(top = Space.x4),
            style = SnkType.display,
            color = Snk.colors.ink,
        )
        Text("Tap the logo to play it again.", style = SnkType.body, color = Snk.colors.inkSoft)
    }
}

@Composable
private fun Section(title: String, note: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(title, Modifier.semantics { heading() }, style = SnkType.title, color = Snk.colors.ink)
        Text(
            note,
            Modifier.padding(top = Space.x1, bottom = Space.x6).widthIn(max = 520.dp),
            style = SnkType.body,
            color = Snk.colors.inkSoft,
        )
        content()
    }
}

@Composable
private fun Colours() = Section(
    "Two sheets, three colours",
    "Coral and aqua are clear sheets. Where they cross they turn ${if (Snk.colors.isDark) "pale" else "plum"}, " +
        "and that marks what matters most.",
) {
    val colors = Snk.colors
    Canvas(Modifier.fillMaxWidth().height(196.dp)) {
        val r = Space.corner.toPx()
        overprint(
            sheetPath(Rect(0f, 0f, size.width * .64f, size.height * .74f), r),
            sheetPath(Rect(size.width * .36f, size.height * .26f, size.width, size.height), r),
            colors,
        )
    }
}

@Composable
private fun Words() = Section("Words and figures", "One Indian typeface, Anek, in different widths. It also has matching Hindi and Punjabi letters for later.") {
    Text("Clear advice, clearly shown", style = SnkType.display, color = Snk.colors.ink)
    Column(Modifier.padding(top = Space.x6), verticalArrangement = Arrangement.spacedBy(Space.x1)) {
        listOf("Consultation fee" to 2_500L, "Sample loan" to 10_00_000L, "Sample interest" to 2_74_823L).forEach { (name, amount) ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(name, Modifier.weight(1f), style = SnkType.body, color = Snk.colors.ink)
                Text(rupees(amount), style = SnkType.figure, color = Snk.colors.ink)
            }
        }
    }
}

private val services = listOf(
    Mark.IncomeTax to "Income tax returns",
    Mark.Gst to "GST",
    Mark.Company to "Company and ROC",
    Mark.Legal to "Legal consultation",
    Mark.Insurance to "Insurance",
    Mark.Loans to "Loans",
    Mark.Investments to "Investments",
    Mark.Documents to "Send documents",
)

@Composable
private fun Services() = Section("A mark for every subject", "Each one is two shapes, and the meaning is in the overlap: a home under its roof, a paper going into its file.") {
    Column(verticalArrangement = Arrangement.spacedBy(Space.x6)) {
        services.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.x4)) {
                pair.forEach { (shape, name) ->
                    Column(Modifier.weight(1f)) {
                        MarkArt(shape, Modifier.size(88.dp))
                        Text(name, Modifier.padding(top = Space.x2), style = SnkType.label, color = Snk.colors.ink)
                    }
                }
            }
        }
    }
}

@Composable
private fun Emi(workingOpen: Boolean) = Section("Look through any figure", "Hold the amount, or pull out the sheet below it, to see how it was worked out.") {
    var years by rememberSaveable { mutableIntStateOf(5) }
    val loan = BigDecimal(1_000_000)
    val rate = BigDecimal(10)
    val result = remember(years) { emi(loan, rate, years * 12) }
    LookThrough(
        initiallyOpen = workingOpen,
        result = {
            Text("Monthly EMI", style = SnkType.label, color = Snk.colors.ink)
            Text(rupees(result.emi), style = SnkType.figureLarge, color = Snk.colors.ink)
        },
        working = {
            WorkingLine("Loan", rupees(loan))
            WorkingLine("Interest", "10% a year")
            WorkingLine("Paid over", "${years * 12} months")
            WorkingLine("Total you pay", rupees(result.totalPaid))
            Text(
                "Estimate only. This is not a loan offer or approval.",
                Modifier.padding(top = Space.x3),
                style = SnkType.small,
                color = Snk.colors.inkSoft,
            )
        },
    )
    LoanSheets(loan, result, Modifier.padding(top = Space.x8))
    Row(Modifier.fillMaxWidth().padding(top = Space.x6), verticalAlignment = Alignment.CenterVertically) {
        Text("Loan period", Modifier.weight(1f), style = SnkType.body, color = Snk.colors.ink)
        Text(if (years == 1) "1 year" else "$years years", style = SnkType.figure, color = Snk.colors.ink)
    }
    SheetSlider(years, { years = it }, 1..30, label = "Loan period", spoken = "$years years")
}

@Composable
private fun WorkingLine(name: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = Space.x1), verticalAlignment = Alignment.CenterVertically) {
        Text(name, Modifier.weight(1f), style = SnkType.body, color = Snk.colors.ink)
        Text(value, style = SnkType.figure, color = Snk.colors.ink)
    }
}

@Composable
private fun Papers() = Section("Papers to bring", "Tick a paper and it drops onto the pile. The outlines show what is still missing.") {
    val papers = listOf("PAN card", "Aadhaar card", "Form 16", "Bank statement")
    var ready by remember { mutableStateOf(setOf("PAN card", "Aadhaar card")) }
    PaperPile(papers, ready, { ready = if (it in ready) ready - it else ready + it })
}

@Composable
private fun Buttons() = Section("One main action", "Every screen has one crossed-sheet button. Everything else is a single pale sheet. These two are samples and do nothing yet.") {
    OverprintButton("Call SNK Tax Fin", onClick = {})
    Row(Modifier.padding(top = Space.x3), horizontalArrangement = Arrangement.spacedBy(Space.x3)) {
        SheetButton("WhatsApp", onClick = {}, Modifier.weight(1f))
        SheetButton("Email", onClick = {}, Modifier.weight(1f), sheet = Snk.colors.coralWash)
    }
}
