package com.snktaxfin.app.sheets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkType
import com.snktaxfin.app.design.Space
import com.snktaxfin.app.design.shrinkToFit

data class TabItem(val mark: Mark, val name: String)

/** The four tabs. A resting tab is one flat grey shape; choosing it separates it into its two coloured sheets. */
@Composable
fun TabBar(tabs: List<TabItem>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colors = Snk.colors
    val haptics = LocalHapticFeedback.current
    Row(
        modifier
            .fillMaxWidth()
            .background(colors.paper)
            .drawBehind { drawLine(colors.line, Offset.Zero, Offset(size.width, 0f), 1.dp.toPx()) }
            .navigationBarsPadding()
            .padding(horizontal = Space.x2)
            .selectableGroup(),
    ) {
        tabs.forEachIndexed { index, tab ->
            val on = index == selected
            val tint by animateFloatAsState(if (on) 1f else 0f, Motion.figure(), label = "tab ${tab.name}")
            Column(
                Modifier
                    .weight(1f)
                    .heightIn(min = 68.dp)
                    .selectable(on, role = Role.Tab) {
                        if (!on) haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                        onSelect(index)
                    }
                    .padding(vertical = Space.x2),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MarkArt(
                    tab.mark,
                    Modifier.size(28.dp),
                    colors.copy(
                        coral = lerp(colors.fieldLine, colors.coral, tint),
                        aqua = lerp(colors.fieldLine, colors.aqua, tint),
                        overlap = lerp(colors.fieldLine, colors.overlap, tint),
                    ),
                )
                Text(
                    tab.name,
                    Modifier.padding(start = Space.x1, end = Space.x1, top = Space.x1).shrinkToFit(),
                    style = SnkType.tab,
                    color = lerp(colors.inkSoft, colors.ink, tint),
                    maxLines = 1,
                )
            }
        }
    }
}
