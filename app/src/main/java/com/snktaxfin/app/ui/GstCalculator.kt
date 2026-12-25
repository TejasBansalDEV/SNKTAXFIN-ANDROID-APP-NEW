package com.snktaxfin.app.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.snktaxfin.app.R
import com.snktaxfin.app.calculators.GstResult
import com.snktaxfin.app.calculators.MAX_RATE
import com.snktaxfin.app.calculators.Stops
import com.snktaxfin.app.calculators.amountOf
import com.snktaxfin.app.calculators.gst
import com.snktaxfin.app.calculators.percentOf
import com.snktaxfin.app.calculators.rupees
import com.snktaxfin.app.calculators.rupeesAndPaise
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.sheets.Choices
import com.snktaxfin.app.sheets.FigureField
import com.snktaxfin.app.sheets.FigureKind
import com.snktaxfin.app.sheets.LookThrough
import com.snktaxfin.app.sheets.Part
import com.snktaxfin.app.sheets.RollingFigure
import com.snktaxfin.app.sheets.SheetSlider
import com.snktaxfin.app.sheets.TwoSheets
import java.math.BigDecimal

/** The common rates, as buttons. Any other rate can be typed. */
private val RATES = listOf(5, 18, 40)

@Composable
fun GstCalculator() {
    val amount = rememberTextFieldState("10000")
    val rate = rememberTextFieldState("18")
    var way by rememberSaveable { mutableIntStateOf(0) }
    val included = way == 1
    val a = amountOf(amount.text)
    val r = percentOf(rate.text)
    val price = stringResource(R.string.gst_price)
    val total = stringResource(R.string.gst_total)
    val typed = if (included) total else price

    val result = if (a != null && r != null) gst(a, r, included) else null
    // Kept so the picture does not vanish while a number is half typed. The figures are never stale.
    val last = remember { arrayOfNulls<GstResult>(1) }
    if (result != null) last[0] = result

    // The answer and everything that changes it fit on one screen. The picture comes after them.
    Choices(listOf(stringResource(R.string.gst_add), stringResource(R.string.gst_find)), way, { way = it }, Modifier.padding(bottom = Space.x4))
    Answer(result, included, "${rate.text}%")
    FigureField(
        amount, FigureKind.Rupees, typed,
        stringResource(R.string.amount_error, rupees(1)).takeIf { a == null },
        Modifier.padding(top = Space.x4),
    )
    SheetSlider(
        value = a?.let(Stops::nearest) ?: 0,
        onChange = { amount.setTextAndPlaceCursorAtEnd(Stops.amounts[it].toString()) },
        range = Stops.amounts.indices,
        label = typed,
        spoken = a?.let(::rupees).orEmpty(),
    )
    FigureField(
        rate, FigureKind.Percent, stringResource(R.string.gst_rate),
        stringResource(R.string.percent_error, MAX_RATE).takeIf { r == null },
        Modifier.padding(top = Space.x4),
    )
    Choices(
        RATES.map { "$it%" },
        RATES.indexOfFirst { r != null && BigDecimal(it).compareTo(r) == 0 },
        { rate.setTextAndPlaceCursorAtEnd(RATES[it].toString()) },
        Modifier.padding(top = Space.x3),
    )
    last[0]?.let {
        TwoSheets(
            Part(price, it.price, rupeesAndPaise(it.price)),
            Part(stringResource(R.string.gst_tax), it.tax, rupeesAndPaise(it.tax)),
            Modifier.padding(top = Space.x8),
            current = result != null,
        )
    }
    Text(stringResource(R.string.gst_note), Modifier.padding(top = Space.x6), style = SnkType.small, color = Snk.colors.inkSoft)
}

/** The answer on its sheet, with the working tucked behind. */
@Composable
private fun Answer(result: GstResult?, included: Boolean, rate: String) {
    val colors = Snk.colors
    val price = stringResource(R.string.gst_price)
    val total = stringResource(R.string.gst_total)
    val missing = stringResource(R.string.check_entries)
    LookThrough(
        result = {
            Text(if (included) price else total, style = SnkType.label, color = colors.ink)
            if (result != null) {
                RollingFigure(rupeesAndPaise(if (included) result.price else result.total), SnkType.figureLarge)
            } else {
                Text(missing, Modifier.padding(vertical = Space.x3), style = SnkType.title, color = colors.ink)
            }
        },
        working = {
            if (result == null) {
                Text(missing, style = SnkType.body, color = colors.ink)
            } else {
                Line(price, result.price)
                Line(stringResource(R.string.gst_tax_at, rate), result.tax)
                Line(total, result.total)
                Line(stringResource(R.string.gst_cgst), result.half)
                Line(stringResource(R.string.gst_sgst), result.half)
                Text(stringResource(R.string.formula_title), Modifier.padding(top = Space.x4), style = SnkType.label, color = colors.ink)
                Text(
                    stringResource(if (included) R.string.gst_formula_find else R.string.gst_formula_add),
                    Modifier.padding(top = Space.x1), style = SnkType.body, color = colors.ink,
                )
                Text(stringResource(R.string.gst_formula_key), Modifier.padding(top = Space.x2), style = SnkType.small, color = colors.inkSoft)
            }
        },
    )
}

@Composable
private fun Line(name: String, amount: BigDecimal) {
    Row(Modifier.fillMaxWidth().padding(vertical = Space.x1), verticalAlignment = Alignment.CenterVertically) {
        Text(name, Modifier.weight(1f).padding(end = Space.x2), style = SnkType.body, color = Snk.colors.ink)
        Text(rupeesAndPaise(amount), style = SnkType.figure, color = Snk.colors.ink)
    }
}
