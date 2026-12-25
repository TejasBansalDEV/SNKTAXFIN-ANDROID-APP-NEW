package com.snktaxfin.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.snktaxfin.app.R
import com.snktaxfin.app.calculators.EmiForm
import com.snktaxfin.app.calculators.EmiResult
import com.snktaxfin.app.calculators.rupees
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.sheets.FigureField
import com.snktaxfin.app.sheets.FigureKind
import com.snktaxfin.app.sheets.LoanSheets
import com.snktaxfin.app.sheets.LookThrough
import com.snktaxfin.app.sheets.RollingFigure
import com.snktaxfin.app.sheets.SheetSlider
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.roundToInt

@Composable
fun EmiPage() {
    val amount = rememberTextFieldState("1000000")
    val rate = rememberTextFieldState("10")
    val months = rememberTextFieldState("60")
    val form = EmiForm(amount.text.toString(), rate.text.toString(), months.text.toString())
    val colors = Snk.colors

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding().verticalScroll(rememberScrollState())) {
        Content(Modifier.padding(top = Space.x6, bottom = Space.x12)) {
            Text(
                stringResource(R.string.emi_title),
                Modifier.padding(bottom = Space.x4).semantics { heading() },
                style = SnkType.title,
                color = colors.ink,
            )
            Result(form)
            Inputs(form, amount, rate, months)
        }
    }
}

@Composable
private fun Result(form: EmiForm) {
    val colors = Snk.colors
    // Kept so the picture does not vanish while a number is half typed. The figure itself is never stale.
    var last by remember { mutableStateOf(form) }
    if (form.result != null) last = form
    val shown = last.result ?: return

    LookThrough(
        result = {
            Text(stringResource(R.string.emi_monthly), style = SnkType.label, color = colors.ink)
            if (form.result != null) {
                RollingFigure(rupees(form.result.emi), SnkType.figureLarge)
            } else {
                Text(
                    stringResource(R.string.emi_missing),
                    Modifier.padding(vertical = Space.x3),
                    style = SnkType.title,
                    color = colors.ink,
                )
            }
        },
        working = { if (form.result != null) Working(form, form.result) else Text(stringResource(R.string.emi_missing), style = SnkType.body, color = colors.ink) },
    )
    LoanSheets(last.principal ?: return, shown, Modifier.padding(top = Space.x8), current = form.result != null)
}

@Composable
private fun Working(form: EmiForm, result: EmiResult) {
    val colors = Snk.colors
    val yearly = form.yearlyRate ?: return
    val monthly = yearly.divide(BigDecimal(12), MathContext.DECIMAL64).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros()
    Line(stringResource(R.string.emi_loan), rupees(form.principal ?: return))
    Line(stringResource(R.string.emi_monthly_rate), "${monthly.toPlainString()}%")
    Line(stringResource(R.string.emi_period), pluralStringResource(R.plurals.months, form.period ?: return, form.period))
    Line(stringResource(R.string.emi_total), rupees(result.totalPaid))
    Text(
        stringResource(R.string.emi_formula_title),
        Modifier.padding(top = Space.x4),
        style = SnkType.label,
        color = colors.ink,
    )
    Text(stringResource(R.string.emi_formula), Modifier.padding(top = Space.x1), style = SnkType.body, color = colors.ink)
    Text(stringResource(R.string.emi_formula_key), Modifier.padding(top = Space.x2), style = SnkType.small, color = colors.inkSoft)
    Text(stringResource(R.string.emi_estimate), Modifier.padding(top = Space.x2), style = SnkType.small, color = colors.inkSoft)
}

@Composable
private fun Line(name: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = Space.x1), verticalAlignment = Alignment.CenterVertically) {
        Text(name, Modifier.weight(1f).padding(end = Space.x2), style = SnkType.body, color = Snk.colors.ink)
        Text(value, style = SnkType.figure, color = Snk.colors.ink)
    }
}

@Composable
private fun Inputs(form: EmiForm, amount: TextFieldState, rate: TextFieldState, months: TextFieldState) {
    val stops = EmiForm.amountStops
    val amountName = stringResource(R.string.emi_amount)
    FigureField(
        amount, FigureKind.Rupees, amountName,
        stringResource(R.string.emi_amount_error).takeIf { form.principal == null },
        Modifier.padding(top = Space.x8),
    )
    SheetSlider(
        value = form.principal?.let(EmiForm::nearestStop) ?: 0,
        onChange = { amount.setTextAndPlaceCursorAtEnd(stops[it].toString()) },
        range = stops.indices,
        label = amountName,
        spoken = form.principal?.let(::rupees).orEmpty(),
    )

    val rateName = stringResource(R.string.emi_rate)
    FigureField(
        rate, FigureKind.Percent, rateName,
        stringResource(R.string.emi_rate_error).takeIf { form.yearlyRate == null },
        Modifier.padding(top = Space.x4),
    )
    SheetSlider(
        // Quarter-percent steps from 5% to 24%.
        value = ((form.yearlyRate?.toFloat() ?: 5f) * 4).roundToInt().coerceIn(20, 96),
        onChange = { rate.setTextAndPlaceCursorAtEnd(BigDecimal(it).divide(BigDecimal(4)).toPlainString()) },
        range = 20..96,
        label = rateName,
        spoken = "${rate.text}%",
    )

    val periodName = stringResource(R.string.emi_period)
    FigureField(
        months, FigureKind.Months, periodName,
        stringResource(R.string.emi_period_error).takeIf { form.period == null },
        Modifier.padding(top = Space.x4),
        unit = stringResource(R.string.emi_months),
    )
    val spokenPeriod = form.period?.let { inYears(it) }.orEmpty()
    SheetSlider(
        // Half-year steps up to 30 years.
        value = ((form.period ?: 6) / 6f).roundToInt().coerceIn(1, 60),
        onChange = { months.setTextAndPlaceCursorAtEnd((it * 6).toString()) },
        range = 1..60,
        label = periodName,
        spoken = spokenPeriod,
    )
    Text(spokenPeriod, style = SnkType.small, color = Snk.colors.inkSoft)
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
