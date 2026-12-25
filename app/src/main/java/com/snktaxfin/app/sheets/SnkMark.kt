package com.snktaxfin.app.sheets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.snktaxfin.app.design.Snk

/**
 * The logo. [progress] 0 is scattered sheets and 1 is the finished mark; each letter lands just after the one
 * before it. The plum is recalculated on every frame, so colour appears exactly as the sheets meet.
 */
@Composable
fun SnkMark(modifier: Modifier = Modifier, progress: () -> Float = { 1f }) {
    val colors = Snk.colors
    Canvas(
        modifier
            .aspectRatio(SnkStrips.WIDTH / SnkStrips.HEIGHT)
            .semantics { contentDescription = "SNK" },
    ) {
        val p = progress()
        val fit = size.width / SnkStrips.WIDTH
        scale(fit, pivot = Offset.Zero) {
            SnkStrips.letters.forEachIndexed { index, strips ->
                val local = ((p - index * 0.14f) / 0.72f).coerceIn(0f, 1.2f)
                if (local <= 0f) return@forEachIndexed
                val away = 1f - easeOut(local)
                val alpha = (local * 3f).coerceAtMost(1f)
                fun sheet(tint: Tint) = strips.filter { it.tint == tint }.map { strip ->
                    Path().apply {
                        addPath(strip.path, Offset(strip.fromX * away, strip.fromY * away) * SnkStrips.HEIGHT)
                    }
                }.joined()
                overprint(
                    sheet(Tint.Coral),
                    sheet(Tint.Aqua),
                    if (alpha == 1f) colors else colors.copy(
                        coral = colors.coral.copy(alpha = alpha),
                        aqua = colors.aqua.copy(alpha = alpha),
                        overlap = colors.overlap.copy(alpha = alpha),
                    ),
                )
            }
        }
    }
}

/** Fast at first, then settles gently, like a sheet of film coming to rest. */
private fun easeOut(t: Float): Float {
    val x = t.coerceAtMost(1f)
    return 1f - (1f - x) * (1f - x) * (1f - x) * (1f - x)
}
