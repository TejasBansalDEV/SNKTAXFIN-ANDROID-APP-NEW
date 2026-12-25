package com.snktaxfin.app.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.snktaxfin.app.R
import com.snktaxfin.app.calculators.HUNDRED
import com.snktaxfin.app.calculators.Savings
import com.snktaxfin.app.calculators.Stops
import com.snktaxfin.app.calculators.amountOf
import com.snktaxfin.app.calculators.eligibility
import com.snktaxfin.app.calculators.emi
import com.snktaxfin.app.calculators.fixedDeposit
import com.snktaxfin.app.calculators.gst
import com.snktaxfin.app.calculators.monthsOf
import com.snktaxfin.app.calculators.percentOf
import com.snktaxfin.app.calculators.rupees
import com.snktaxfin.app.calculators.rupeesAndPaise
import com.snktaxfin.app.calculators.sip
import com.snktaxfin.app.content.Calculator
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
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.roundToInt

@Composable
fun CalculatorPage(calculator: Calculator, onBack: () -> Unit) {
    SubPage(stringResource(calculator.title), onBack) {
        when (calculator) {
            Calculator.Emi -> Emi()
            Calculator.Eligibility -> LoanEligibility()
            Calculator.Gst -> Gst()
            Calculator.Sip -> Sip()
            Calculator.FixedDeposit -> FixedDeposit()
        }
    }
}

@Composable
private fun Emi() {
    val amount = rememberTextFieldState("1000000")
    val rate = rememberTextFieldState("10")
    val months = rememberTextFieldState("60")
    val p = amountOf(amount.text, LEAST)
    val r = percentOf(rate.text)
    val n = monthsOf(months.text)
    val result = if (p != null && r != null && n != null) emi(p, r, n) else null
    val loan = stringResource(R.string.emi_loan)
    Shown(
        label = stringResource(R.string.emi_monthly),
        answer = result?.let {
            Answer(
                rupees(it.emi),
                part(loan, p!!),
                part(stringResource(R.string.emi_interest), it.totalInterest),
                listOf(
                    loan to rupees(p),
                    stringResource(R.string.monthly_rate) to monthlyPercent(r!!),
                    stringResource(R.string.emi_period) to pluralStringResource(R.plurals.months, n!!, n),
                    stringResource(R.string.emi_total) to rupees(it.totalPaid),
                ),
            )
        },
        formula = stringResource(R.string.emi_formula),
        key = stringResource(R.string.emi_formula_key),
    )
    AmountInput(amount, stringResource(R.string.emi_amount), p, Stops.lumpSum, LEAST)
    PercentInput(rate, stringResource(R.string.emi_rate), r)
    PeriodInput(months, stringResource(R.string.emi_period), n)
    Note(stringResource(R.string.emi_estimate))
}

@Composable
private fun LoanEligibility() {
    val income = rememberTextFieldState("60000")
    val others = rememberTextFieldState("0")
    val share = rememberTextFieldState("40")
    val rate = rememberTextFieldState("10")
    val months = rememberTextFieldState("60")
    val i = amountOf(income.text, LEAST)
    val o = amountOf(others.text, 0)
    val s = percentOf(share.text, HUNDRED)
    val r = percentOf(rate.text)
    val n = monthsOf(months.text)
    val result = if (i != null && o != null && s != null && r != null && n != null) eligibility(i, s, o, r, n) else null
    val incomeName = stringResource(R.string.eligibility_income)
    val room = stringResource(R.string.eligibility_room)
    Shown(
        label = stringResource(R.string.eligibility_answer),
        answer = result?.let {
            Answer(
                rupees(it.loan),
                part(incomeName, i!!),
                part(room, it.room),
                listOf(
                    stringResource(R.string.eligibility_all, "${share.text}%") to rupees(i * s!! / HUNDRED),
                    stringResource(R.string.eligibility_others) to rupees(o!!),
                    room to rupees(it.room),
                    stringResource(R.string.monthly_rate) to monthlyPercent(r!!),
                    stringResource(R.string.emi_period) to pluralStringResource(R.plurals.months, n!!, n),
                ),
            )
        },
        formula = stringResource(R.string.eligibility_formula),
        key = stringResource(R.string.eligibility_formula_key),
    )
    if (result != null && result.room.signum() == 0) Note(stringResource(R.string.eligibility_none))
    AmountInput(income, incomeName, i, Stops.income, LEAST)
    AmountInput(others, stringResource(R.string.eligibility_others), o, Stops.monthlyOrNone, 0)
    PercentInput(share, stringResource(R.string.eligibility_share), s, 10..70, perStep = 1, most = 100)
    PercentInput(rate, stringResource(R.string.emi_rate), r)
    PeriodInput(months, stringResource(R.string.emi_period), n)
    Note(stringResource(R.string.eligibility_estimate))
}

@Composable
private fun Gst() {
    val amount = rememberTextFieldState("10000")
    val rate = rememberTextFieldState("18")
    var way by rememberSaveable { mutableIntStateOf(0) }
    val included = way == 1
    val a = amountOf(amount.text, 1)
    val r = percentOf(rate.text)
    val result = if (a != null && r != null) gst(a, r, included) else null
    val price = stringResource(R.string.gst_price)
    val tax = stringResource(R.string.gst_tax)
    val total = stringResource(R.string.gst_total)
    Choices(listOf(stringResource(R.string.gst_add), stringResource(R.string.gst_find)), way, { way = it }, Modifier.padding(bottom = Space.x4))
    Shown(
        label = if (included) price else total,
        answer = result?.let {
            Answer(
                rupeesAndPaise(if (included) it.price else it.total),
                part(price, it.price, ::rupeesAndPaise),
                part(tax, it.tax, ::rupeesAndPaise),
                listOf(
                    price to rupeesAndPaise(it.price),
                    stringResource(R.string.gst_tax_at, "${rate.text}%") to rupeesAndPaise(it.tax),
                    total to rupeesAndPaise(it.total),
                    stringResource(R.string.gst_cgst) to rupeesAndPaise(it.half),
                    stringResource(R.string.gst_sgst) to rupeesAndPaise(it.half),
                ),
            )
        },
        formula = stringResource(if (included) R.string.gst_formula_find else R.string.gst_formula_add),
        key = stringResource(R.string.gst_formula_key),
    )
    AmountInput(amount, if (included) total else price, a, Stops.bill, 1)
    val rates = listOf(5, 18, 40)
    FigureField(
        rate, FigureKind.Percent, stringResource(R.string.gst_rate),
        stringResource(R.string.percent_error, 50).takeIf { r == null },
        Modifier.padding(top = Space.x4),
    )
    Choices(
        rates.map { "$it%" },
        rates.indexOfFirst { r != null && BigDecimal(it).compareTo(r) == 0 },
        { rate.setTextAndPlaceCursorAtEnd(rates[it].toString()) },
        Modifier.padding(top = Space.x3),
    )
    Note(stringResource(R.string.gst_note))
}

@Composable
private fun Sip() {
    val amount = rememberTextFieldState("5000")
    val rate = rememberTextFieldState("10")
    val months = rememberTextFieldState("120")
    val a = amountOf(amount.text, 100)
    val r = percentOf(rate.text)
    val n = monthsOf(months.text)
    val result = if (a != null && r != null && n != null) sip(a, r, n) else null
    val monthly = stringResource(R.string.sip_amount)
    Shown(
        label = stringResource(R.string.sip_answer),
        answer = result?.let {
            savings(
                it, stringResource(R.string.sip_paid), stringResource(R.string.sip_earned),
                monthly to rupees(a!!),
                stringResource(R.string.sip_monthly_rate) to monthlyPercent(r!!),
                stringResource(R.string.sip_period) to pluralStringResource(R.plurals.months, n!!, n),
            )
        },
        formula = stringResource(R.string.sip_formula),
        key = stringResource(R.string.sip_formula_key),
    )
    AmountInput(amount, monthly, a, Stops.monthly, 100)
    PercentInput(rate, stringResource(R.string.sip_rate), r, 4..80)
    PeriodInput(months, stringResource(R.string.sip_period), n)
    Note(stringResource(R.string.sip_note))
}

@Composable
private fun FixedDeposit() {
    val amount = rememberTextFieldState("100000")
    val rate = rememberTextFieldState("7")
    val months = rememberTextFieldState("12")
    val a = amountOf(amount.text, LEAST)
    val r = percentOf(rate.text)
    val n = monthsOf(months.text)
    val result = if (a != null && r != null && n != null) fixedDeposit(a, r, n) else null
    val deposit = stringResource(R.string.fd_amount)
    Shown(
        label = stringResource(R.string.fd_answer),
        answer = result?.let {
            savings(
                it, deposit, stringResource(R.string.emi_interest),
                deposit to rupees(a!!),
                stringResource(R.string.fd_quarter_rate) to shortPercent(r!!.divide(BigDecimal(4), MathContext.DECIMAL64)),
                stringResource(R.string.fd_period) to pluralStringResource(R.plurals.months, n!!, n),
            )
        },
        formula = stringResource(R.string.fd_formula),
        key = stringResource(R.string.fd_formula_key),
    )
    AmountInput(amount, deposit, a, Stops.lumpSum, LEAST)
    PercentInput(rate, stringResource(R.string.emi_rate), r, 8..48)
    PeriodInput(months, stringResource(R.string.fd_period), n)
    Note(stringResource(R.string.fd_note))
}

private const val LEAST = 1_000L

/** Everything a calculator shows once its entries make sense. */
private class Answer(val figure: String, val coral: Part, val aqua: Part, val lines: List<Pair<String, String>>)

private fun part(name: String, amount: BigDecimal, write: (BigDecimal) -> String = ::rupees) = Part(name, amount, write(amount))

private fun savings(result: Savings, paidIn: String, earned: String, vararg lines: Pair<String, String>) =
    Answer(rupees(result.total), part(paidIn, result.paidIn), part(earned, result.earned), lines.toList())

private fun monthlyPercent(yearly: BigDecimal) = shortPercent(yearly.divide(BigDecimal(12), MathContext.DECIMAL64))

private fun shortPercent(rate: BigDecimal): String {
    val short = rate.setScale(4, RoundingMode.HALF_UP)
    return (if (short.signum() == 0) "0" else short.stripTrailingZeros().toPlainString()) + "%"
}

/** The answer on its sheet with the working tucked behind, then the two amounts it is made of. */
@Composable
private fun Shown(label: String, answer: Answer?, formula: String, key: String) {
    val colors = Snk.colors
    val missing = stringResource(R.string.check_entries)
    // Kept so the picture does not vanish while a number is half typed. The figures are never stale.
    val last = remember { arrayOfNulls<Answer>(1) }
    if (answer != null) last[0] = answer

    LookThrough(
        result = {
            Text(label, style = SnkType.label, color = colors.ink)
            if (answer != null) {
                RollingFigure(answer.figure, SnkType.figureLarge)
            } else {
                Text(missing, Modifier.padding(vertical = Space.x3), style = SnkType.title, color = colors.ink)
            }
        },
        working = {
            if (answer == null) {
                Text(missing, style = SnkType.body, color = colors.ink)
            } else {
                answer.lines.forEach { (name, value) -> Line(name, value) }
                Text(stringResource(R.string.formula_title), Modifier.padding(top = Space.x4), style = SnkType.label, color = colors.ink)
                Text(formula, Modifier.padding(top = Space.x1), style = SnkType.body, color = colors.ink)
                Text(key, Modifier.padding(top = Space.x2), style = SnkType.small, color = colors.inkSoft)
            }
        },
    )
    last[0]?.let { TwoSheets(it.coral, it.aqua, Modifier.padding(top = Space.x8, bottom = Space.x4), current = answer != null) }
}

@Composable
private fun Line(name: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = Space.x1), verticalAlignment = Alignment.CenterVertically) {
        Text(name, Modifier.weight(1f).padding(end = Space.x2), style = SnkType.body, color = Snk.colors.ink)
        Text(value, style = SnkType.figure, color = Snk.colors.ink)
    }
}

@Composable
private fun Note(text: String) =
    Text(text, Modifier.padding(top = Space.x4), style = SnkType.small, color = Snk.colors.inkSoft)

@Composable
private fun AmountInput(state: TextFieldState, label: String, value: BigDecimal?, stops: List<Long>, least: Long) {
    FigureField(
        state, FigureKind.Rupees, label,
        stringResource(R.string.amount_error, rupees(least)).takeIf { value == null },
        Modifier.padding(top = Space.x4),
    )
    SheetSlider(
        value = value?.let { Stops.nearest(stops, it) } ?: 0,
        onChange = { state.setTextAndPlaceCursorAtEnd(stops[it].toString()) },
        range = stops.indices,
        label = label,
        spoken = value?.let(::rupees).orEmpty(),
    )
}

/** The slider moves in steps of 1 / [perStep] percent through [range], which is counted in those steps. */
@Composable
private fun PercentInput(
    state: TextFieldState,
    label: String,
    value: BigDecimal?,
    range: IntRange = 20..96,
    perStep: Int = 4,
    most: Int = 50,
) {
    FigureField(
        state, FigureKind.Percent, label,
        stringResource(R.string.percent_error, most).takeIf { value == null },
        Modifier.padding(top = Space.x4),
    )
    SheetSlider(
        value = ((value?.toFloat() ?: 0f) * perStep).roundToInt().coerceIn(range),
        onChange = { state.setTextAndPlaceCursorAtEnd(BigDecimal(it).divide(BigDecimal(perStep)).toPlainString()) },
        range = range,
        label = label,
        spoken = "${state.text}%",
    )
}

/** The slider moves in half years, up to 30 years. Any number of months can be typed. */
@Composable
private fun PeriodInput(state: TextFieldState, label: String, value: Int?) {
    FigureField(
        state, FigureKind.Months, label,
        stringResource(R.string.period_error).takeIf { value == null },
        Modifier.padding(top = Space.x4),
        unit = stringResource(R.string.months_unit),
    )
    val spoken = value?.let { inYears(it) }.orEmpty()
    SheetSlider(
        value = ((value ?: 6) / 6f).roundToInt().coerceIn(1, 60),
        onChange = { state.setTextAndPlaceCursorAtEnd((it * 6).toString()) },
        range = 1..60,
        label = label,
        spoken = spoken,
    )
    Text(spoken, style = SnkType.small, color = Snk.colors.inkSoft)
}

/** 18 months reads as "1 year 6 months". */
@Composable
private fun inYears(months: Int): String {
    val years = months / 12
    val rest = months % 12
    return listOfNotNull(
        if (years > 0) pluralStringResource(R.plurals.years, years, years) else null,
        if (rest > 0) pluralStringResource(R.plurals.months, rest, rest) else null,
    ).joinToString(" ")
}
