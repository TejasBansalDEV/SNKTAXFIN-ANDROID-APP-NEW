package com.snktaxfin.app.sheets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.R
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space

/** The papers a client should bring. Ticking one drops it onto the pile; gaps in the pile are what is missing. */
@Composable
fun PaperPile(papers: List<String>, ready: Set<String>, onToggle: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.x6)) {
            Pile(papers.map { it in ready }, Modifier.size(width = 132.dp, height = 116.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.papers_count, ready.size, papers.size), style = SnkType.title, color = Snk.colors.ink)
                Text(
                    stringResource(if (ready.size == papers.size) R.string.papers_all_ready else R.string.papers_ready),
                    style = SnkType.body,
                    color = Snk.colors.inkSoft,
                )
            }
        }
        Column(Modifier.padding(top = Space.x4)) {
            papers.forEachIndexed { i, paper ->
                PaperRow(paper, paper in ready, if (i % 2 == 0) Tint.Coral else Tint.Aqua, last = i == papers.lastIndex) {
                    onToggle(paper)
                }
            }
        }
    }
}

@Composable
private fun PaperRow(name: String, done: Boolean, tint: Tint, last: Boolean, onToggle: () -> Unit) {
    val colors = Snk.colors
    val haptics = LocalHapticFeedback.current
    val fill by animateFloatAsState(if (done) 1f else 0f, Motion.press(), label = "tick")
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(done, role = Role.Checkbox) {
                haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                onToggle()
            }
            .drawBehind {
                if (!last) drawLine(colors.line, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
            }
            .padding(vertical = Space.x3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, Modifier.weight(1f).padding(end = Space.x4), style = SnkType.body, color = colors.ink)
        Canvas(Modifier.size(28.dp)) {
            val r = CornerRadius(8.dp.toPx())
            drawRoundRect(colors.inkSoft, cornerRadius = r, style = Stroke(1.5.dp.toPx()), alpha = 1f - fill.coerceIn(0f, 1f))
            if (fill > 0f) {
                val grow = size * fill
                val at = Offset((size.width - grow.width) / 2, (size.height - grow.height) / 2)
                drawRoundRect(if (tint == Tint.Coral) colors.coral else colors.aqua, at, grow, r)
                val tick = Path().apply {
                    moveTo(size.width * .28f, size.height * .52f)
                    lineTo(size.width * .44f, size.height * .68f)
                    lineTo(size.width * .73f, size.height * .35f)
                }
                drawPath(
                    tick, if (colors.isDark) colors.onOverlap else colors.overlap, alpha = fill.coerceIn(0f, 1f),
                    style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}

/** Sheets in a loose pile, with a dashed outline where one is missing. */
@Composable
fun Pile(ready: List<Boolean>, modifier: Modifier) {
    val colors = Snk.colors
    val drops = ready.mapIndexed { i, on -> animateFloatAsState(if (on) 1f else 0f, Motion.sheet(), label = "paper $i") }
    Canvas(modifier) {
        val paper = Size(size.width * 0.62f, size.height * 0.62f)
        val r = 8.dp.toPx()
        fun place(i: Int, drop: Float): Path {
            val t = if (ready.size == 1) 0.5f else i / (ready.size - 1f)
            val inset = 5.dp.toPx()
            val x = inset + (size.width - paper.width - inset * 2) * (if (i % 2 == 0) t * 0.8f else 0.2f + t * 0.8f)
            val y = (size.height - paper.height) * t - size.height * 0.5f * (1f - drop)
            return sheetPath(Rect(Offset.Zero, paper), r).apply {
                transform(
                    Matrix().apply {
                        translate(x + paper.width / 2, y + paper.height / 2)
                        rotateZ(ANGLES[i % ANGLES.size] + (1f - drop) * 14f)
                        translate(-paper.width / 2, -paper.height / 2)
                    },
                )
            }
        }
        ready.indices.forEach { i ->
            if (drops[i].value < 0.98f) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx()))
                drawPath(place(i, 1f), colors.inkSoft, alpha = 0.45f, style = Stroke(1.dp.toPx(), pathEffect = dash))
            }
        }
        fun sheet(even: Boolean) = ready.indices
            .filter { (it % 2 == 0) == even && drops[it].value > 0.02f }
            .map { place(it, drops[it].value) }.joined()
        overprint(sheet(true), sheet(false), colors)
    }
}

private val ANGLES = floatArrayOf(-7f, 4f, -2f, 6f, -4f)
