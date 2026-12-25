package com.snktaxfin.app.sheets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space

/**
 * The one main action on a screen: two sheets crossing, with the label where they overlap.
 * Pressing pushes the sheets fully together.
 */
@Composable
fun OverprintButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = Snk.colors
    val haptics = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val apart by animateFloatAsState(if (pressed) 0f else 1f, Motion.press(), label = "sheets apart")
    Box(
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .clickable(source, indication = null, role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                onClick()
            }
            .drawBehind {
                val dx = 12.dp.toPx() * apart
                val dy = 6.dp.toPx() * apart
                val r = Space.corner.toPx()
                overprint(
                    sheetPath(Rect(0f, 0f, size.width - dx, size.height - dy), r),
                    sheetPath(Rect(dx, dy, size.width, size.height), r),
                    colors,
                )
            }
            .padding(horizontal = Space.x8, vertical = Space.x4),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = SnkType.label, color = colors.onOverlap, textAlign = TextAlign.Center)
    }
}

/** Any other action: a single pale sheet. */
@Composable
fun SheetButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, sheet: Color = Snk.colors.aquaWash) {
    Box(
        modifier
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(Space.corner))
            .background(sheet)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Space.x4, vertical = Space.x3),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = SnkType.label, color = Snk.colors.ink, textAlign = TextAlign.Center)
    }
}
