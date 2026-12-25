package com.snktaxfin.app.sheets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.design.Snk
import kotlin.math.roundToInt

/** A whole-number slider. The handle is two small crossed sheets, and each step gives a light tick. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetSlider(
    value: Int,
    onChange: (Int) -> Unit,
    range: IntRange,
    label: String,
    spoken: String,
    modifier: Modifier = Modifier,
) {
    val colors = Snk.colors
    val haptics = LocalHapticFeedback.current
    val state = remember(range) {
        SliderState(value = value.toFloat(), trackRange = range.first.toFloat()..range.last.toFloat())
    }
    SideEffect { state.value = value.toFloat() }
    Slider(
        state = state,
        onValueChange = {
            val next = it.roundToInt()
            if (next != value) {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                onChange(next)
            }
        },
        modifier = modifier.semantics {
            contentDescription = label
            stateDescription = spoken
        },
        thumb = {
            Canvas(Modifier.size(width = THUMB_WIDTH, height = 32.dp)) {
                val r = 6.dp.toPx()
                val gap = 8.dp.toPx()
                overprint(
                    sheetPath(Rect(0f, 0f, size.width - gap, size.height - gap / 2), r),
                    sheetPath(Rect(gap, gap / 2, size.width, size.height), r),
                    colors,
                )
            }
        },
        track = {
            val span = (range.last - range.first).toFloat()
            Canvas(Modifier.fillMaxWidth().height(6.dp)) {
                // Material leaves room for half a handle at each end. Draw into it, so the line meets the margins.
                val end = THUMB_WIDTH.toPx() / 2
                val start = Offset(-end, 0f)
                val round = CornerRadius(size.height / 2)
                drawRoundRect(colors.line, start, Size(size.width + end * 2, size.height), round)
                val done = size.width * (value - range.first) / span
                drawRoundRect(colors.ink, start, Size(done + end, size.height), round)
            }
        },
    )
}

private val THUMB_WIDTH = 36.dp
