package com.snktaxfin.app.sheets

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import com.snktaxfin.app.design.Motion
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.shrinkToFit
import kotlin.math.abs
import kotlinx.coroutines.delay

/**
 * An amount whose digits roll into place when it changes: up for a bigger digit, down for a smaller one. While
 * it is changing quickly, as when a slider is dragged, it simply updates so that it can always be read.
 *
 * Places are matched from the right, so the units stay the units when a figure gains a digit. An amount too long
 * for its place gets smaller and is never cut. Screen readers hear the whole amount as one piece of text.
 */
@Composable
fun RollingFigure(value: String, style: TextStyle, modifier: Modifier = Modifier, color: Color = Snk.colors.ink) {
    val calm = remember { booleanArrayOf(false) }
    LaunchedEffect(value) {
        calm[0] = false
        delay(150)
        calm[0] = true
    }
    Row(modifier.shrinkToFit().clearAndSetSemantics { text = AnnotatedString(value) }) {
        value.forEachIndexed { index, char ->
            key(if (char == '₹') "sign" else value.length - index) { Digit(char, calm[0], style, color) }
        }
    }
}

@Composable
private fun Digit(char: Char, rolls: Boolean, style: TextStyle, color: Color) {
    val before = remember { charArrayOf(char) }
    val shift = remember(char) { Animatable(if (rolls) char.compareTo(before[0]).coerceIn(-1, 1) * 0.5f else 0f) }
    LaunchedEffect(shift) {
        before[0] = char
        shift.animateTo(0f, Motion.figure())
    }
    Text(
        char.toString(),
        Modifier.graphicsLayer {
            translationY = shift.value * size.height
            alpha = (1f - abs(shift.value) * 1.6f).coerceIn(0f, 1f)
        },
        style = style,
        color = color,
        softWrap = false,
    )
}
