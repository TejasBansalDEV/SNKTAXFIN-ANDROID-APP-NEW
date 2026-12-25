package com.snktaxfin.app.sheets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space

/** Pick one of a few. The chosen one takes the overlap colour, as everything that matters most does. */
@Composable
fun Choices(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colors = Snk.colors
    val haptics = LocalHapticFeedback.current
    FlowRow(
        modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(Space.x2),
        verticalArrangement = Arrangement.spacedBy(Space.x2),
    ) {
        options.forEachIndexed { index, option ->
            val on by animateFloatAsState(if (index == selected) 1f else 0f, Motion.figure(), label = option)
            Box(
                Modifier
                    .defaultMinSize(minWidth = Space.touch, minHeight = Space.touch)
                    .clip(RoundedCornerShape(Space.corner))
                    .background(lerp(colors.aquaWash, colors.overlap, on))
                    .selectable(index == selected, role = Role.RadioButton) {
                        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                        onSelect(index)
                    }
                    .padding(horizontal = Space.x4, vertical = Space.x3),
                contentAlignment = Alignment.Center,
            ) { Text(option, style = SnkType.label, color = lerp(colors.ink, colors.onOverlap, on)) }
        }
    }
}
