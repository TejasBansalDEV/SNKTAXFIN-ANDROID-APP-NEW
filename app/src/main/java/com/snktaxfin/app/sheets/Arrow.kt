package com.snktaxfin.app.sheets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.design.Snk

/** The app's only arrow. [degrees] 0 points right, 90 down and 180 left. */
@Composable
fun Arrow(modifier: Modifier = Modifier, degrees: () -> Float = { 0f }) {
    val ink = Snk.colors.ink
    Canvas(modifier.size(20.dp)) {
        rotate(degrees()) {
            val line = Path().apply {
                moveTo(size.width * .36f, size.height * .18f)
                lineTo(size.width * .68f, size.height * .5f)
                lineTo(size.width * .36f, size.height * .82f)
            }
            drawPath(line, ink, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
