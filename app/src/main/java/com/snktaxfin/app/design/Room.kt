package com.snktaxfin.app.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** How much really fits across the screen. Large text on a wide phone is as cramped as a small phone. */
@Composable
fun roomAcross(): Dp = LocalWindowInfo.current.containerDpSize.width / LocalDensity.current.fontScale

/** Too tight for two things side by side, so they go one above the other. */
@Composable
fun isTight(): Boolean = roomAcross() < 340.dp

/** Two equal things side by side, or stacked when it is tight. Each gets the modifier that makes it fill its half. */
@Composable
fun Pair(gap: Dp, modifier: Modifier = Modifier, first: @Composable (Modifier) -> Unit, second: @Composable (Modifier) -> Unit) {
    if (isTight()) {
        Column(modifier.fillMaxWidth(), Arrangement.spacedBy(gap)) {
            first(Modifier.fillMaxWidth())
            second(Modifier.fillMaxWidth())
        }
    } else {
        Row(modifier.fillMaxWidth(), Arrangement.spacedBy(gap)) {
            first(Modifier.weight(1f))
            second(Modifier.weight(1f))
        }
    }
}

/**
 * Makes one line of text smaller when it would not fit, so it is never cut off. An amount that loses its last
 * digit would look like a different amount.
 */
fun Modifier.shrinkToFit(): Modifier = layout { measurable, constraints ->
    val line = measurable.measure(Constraints())
    val fit = if (line.width > constraints.maxWidth) constraints.maxWidth.toFloat() / line.width else 1f
    layout((line.width * fit).toInt(), (line.height * fit).toInt()) {
        line.placeWithLayer(0, 0) {
            transformOrigin = TransformOrigin(0f, 0f)
            scaleX = fit
            scaleY = fit
        }
    }
}
