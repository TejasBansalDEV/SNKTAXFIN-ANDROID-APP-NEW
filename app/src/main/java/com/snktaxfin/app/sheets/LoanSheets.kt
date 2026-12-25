package com.snktaxfin.app.sheets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.R
import com.snktaxfin.app.calculators.EmiResult
import com.snktaxfin.app.calculators.rupees
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Pair
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import java.math.BigDecimal

/**
 * The loan is one sheet and its interest is another, laid on top from the same left edge. Both use one scale,
 * so the length of the plum is exactly how much of the loan again you pay as interest. When [current] is false
 * the sheets fade and the amounts are hidden, because they no longer match what has been typed.
 */
@Composable
fun LoanSheets(principal: BigDecimal, result: EmiResult, modifier: Modifier = Modifier, current: Boolean = true) {
    val colors = Snk.colors
    val loan = principal.toFloat()
    val interest = result.totalInterest.toFloat()
    val longest = maxOf(loan, interest)
    val loanWidth by animateFloatAsState(loan / longest, Motion.figure(), label = "loan")
    val interestWidth by animateFloatAsState(interest / longest, Motion.figure(), label = "interest")

    Column(modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(132.dp).graphicsLayer { alpha = if (current) 1f else 0.25f }) {
            val r = Space.corner.toPx()
            val step = size.height * 0.36f
            overprint(
                sheetPath(Rect(0f, 0f, size.width * loanWidth, size.height - step), r),
                sheetPath(Rect(0f, step, (size.width * interestWidth).coerceAtLeast(2f), size.height), r),
                colors,
            )
        }
        Pair(
            Space.x3,
            Modifier.padding(top = Space.x4),
            first = { Amount(colors.coral, stringResource(R.string.emi_loan), if (current) rupees(principal) else "–", it) },
            second = { Amount(colors.aqua, stringResource(R.string.emi_interest), if (current) rupees(result.totalInterest) else "–", it) },
        )
    }
}

@Composable
private fun Amount(sheet: Color, name: String, amount: String, modifier: Modifier) {
    Row(modifier) {
        Canvas(Modifier.padding(top = Space.x1, end = Space.x2).size(12.dp)) {
            drawRoundRect(sheet, cornerRadius = CornerRadius(3.dp.toPx()))
        }
        Column(horizontalAlignment = Alignment.Start) {
            Text(name, style = SnkType.small, color = Snk.colors.inkSoft)
            RollingFigure(amount, SnkType.figure)
        }
    }
}
