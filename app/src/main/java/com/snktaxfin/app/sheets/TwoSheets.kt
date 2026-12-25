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
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Pair
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import java.math.BigDecimal

/** One of the two amounts in [TwoSheets], and how it is written. */
data class Part(val name: String, val amount: BigDecimal, val shown: String)

/**
 * Two amounts as two sheets, laid on each other from the same left edge and drawn to one scale: a loan and its
 * interest, a price and its tax, savings and their growth. The length where they cross compares them exactly.
 * When [current] is false the sheets fade and the amounts are hidden, because they no longer match the entries.
 */
@Composable
fun TwoSheets(coral: Part, aqua: Part, modifier: Modifier = Modifier, current: Boolean = true) {
    val colors = Snk.colors
    val longest = maxOf(coral.amount.toFloat(), aqua.amount.toFloat(), 1f)
    val coralWidth by animateFloatAsState(coral.amount.toFloat() / longest, Motion.figure(), label = "coral")
    val aquaWidth by animateFloatAsState(aqua.amount.toFloat() / longest, Motion.figure(), label = "aqua")

    Column(modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(132.dp).graphicsLayer { alpha = if (current) 1f else 0.25f }) {
            val r = Space.corner.toPx()
            val step = size.height * 0.36f
            fun sheet(share: Float, top: Float) =
                sheetPath(Rect(0f, top, (size.width * share).coerceAtLeast(2f), top + size.height - step), r)
            overprint(sheet(coralWidth, 0f), sheet(aquaWidth, step), colors)
        }
        Pair(
            Space.x3,
            Modifier.padding(top = Space.x4),
            first = { Amount(colors.coral, coral.name, if (current) coral.shown else "–", it) },
            second = { Amount(colors.aqua, aqua.name, if (current) aqua.shown else "–", it) },
        )
    }
}

@Composable
private fun Amount(sheet: Color, name: String, amount: String, modifier: Modifier) {
    Row(modifier) {
        Canvas(Modifier.padding(top = Space.x1, end = Space.x2).size(12.dp)) {
            drawRoundRect(sheet, cornerRadius = CornerRadius(3.dp.toPx()))
        }
        Column {
            Text(name, style = SnkType.small, color = Snk.colors.inkSoft)
            RollingFigure(amount, SnkType.figure)
        }
    }
}
