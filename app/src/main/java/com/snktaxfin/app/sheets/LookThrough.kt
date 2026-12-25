package com.snktaxfin.app.sheets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space

/**
 * The app's signature move. A result sits on a coral sheet, and the working behind it is on an aqua sheet
 * tucked underneath. Only the bottom of the aqua sheet shows, as a tab: tap it to pull the working out, or hold
 * the result to peek. The tab is a normal button, so TalkBack users get exactly the same thing.
 */
@Composable
fun LookThrough(
    modifier: Modifier = Modifier,
    initiallyOpen: Boolean = false,
    result: @Composable ColumnScope.() -> Unit,
    working: @Composable ColumnScope.() -> Unit,
) {
    val colors = Snk.colors
    val haptics = LocalHapticFeedback.current
    var pinned by rememberSaveable { mutableStateOf(initiallyOpen) }
    var held by remember { mutableStateOf(false) }
    val open = pinned || held
    val pull by animateFloatAsState(if (open) 1f else 0f, Motion.sheet(), label = "pull")

    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            // Working sheet, underneath: the lines, then the tab.
            Column(
                Modifier.drawBehind {
                    // Square at the top, because it carries on under the result sheet.
                    val r = CornerRadius(Space.corner.toPx())
                    val sheet = RoundRect(Rect(Offset.Zero, size), bottomRight = r, bottomLeft = r)
                    drawPath(Path().apply { addRoundRect(sheet) }, colors.aquaWash)
                },
            ) {
                Column(
                    Modifier
                        .graphicsLayer { alpha = ((pull - 0.3f) / 0.7f).coerceIn(0f, 1f) }
                        .then(if (open) Modifier else Modifier.clearAndSetSemantics { })
                        .padding(start = Space.x4, end = Space.x4, top = Space.x6),
                    content = working,
                )
                Tab(open, { pull }) { pinned = !open }
            }
            // Result sheet, on top.
            Column(
                Modifier
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            if (awaitLongPressOrCancellation(down.id) != null) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                held = true
                                waitForUpOrCancellation()
                                held = false
                            }
                        }
                    }
                    .drawBehind {
                        drawPath(sheetPath(Rect(0f, 0f, size.width, size.height), Space.corner.toPx()), colors.coralWash)
                        // The edge where the two sheets cross.
                        val band = OVERLAP.toPx()
                        val inset = INSET.toPx()
                        drawRect(colors.overlap, Offset(inset, size.height - band), Size(size.width - inset * 2, band))
                    }
                    .padding(Space.x6),
                content = result,
            )
        },
    ) { (workingItem, resultItem), constraints ->
        val top = resultItem.measure(constraints.copy(minHeight = 0))
        val inset = INSET.roundToPx()
        val width = top.width - inset * 2
        val under = workingItem.measure(constraints.copy(minWidth = width, maxWidth = width, minHeight = 0))
        val openY = top.height
        val closedY = top.height + TAB.roundToPx() - under.height
        val y = closedY + ((openY - closedY) * pull).toInt()
        layout(top.width, y + under.height) {
            under.placeWithLayer(inset, y) {
                // Whatever is still tucked behind the result sheet stays hidden.
                clip = true
                shape = below((top.height - y).toFloat().coerceAtLeast(0f))
            }
            top.place(0, 0)
        }
    }
}

@Composable
private fun Tab(open: Boolean, pull: () -> Float, onClick: () -> Unit) {
    val ink = Snk.colors.ink
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = TAB)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Space.x4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(if (open) "Hide the working" else "See the working", Modifier.weight(1f), style = SnkType.label, color = ink)
        Canvas(Modifier.size(20.dp).graphicsLayer { rotationZ = 180f * pull() }) {
            val arrow = Path().apply {
                moveTo(size.width * .18f, size.height * .36f)
                lineTo(size.width * .5f, size.height * .68f)
                lineTo(size.width * .82f, size.height * .36f)
            }
            drawPath(arrow, ink, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

private val TAB = 56.dp
private val OVERLAP = 6.dp
private val INSET = Space.x6

private fun below(cut: Float) = GenericShape { size, _ ->
    addRect(Rect(0f, cut.coerceAtMost(size.height), size.width, size.height))
}
