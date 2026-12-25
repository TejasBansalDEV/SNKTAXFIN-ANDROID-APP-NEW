package com.snktaxfin.app.sheets

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.snktaxfin.app.design.SnkColors

/** Lays the coral sheet and the aqua sheet over each other. Where they really cross, they make [SnkColors.overlap]. */
fun DrawScope.overprint(coral: Path, aqua: Path, colors: SnkColors) {
    drawPath(coral, colors.coral)
    drawPath(aqua, colors.aqua)
    val both = Path()
    if (both.op(coral, aqua, PathOperation.Intersect)) drawPath(both, colors.overlap)
}

fun sheetPath(rect: Rect, corner: Float): Path =
    Path().apply { addRoundRect(RoundRect(rect, CornerRadius(corner))) }

/** Joins shapes of one colour into a single sheet, so no hairline shows between them. */
fun List<Path>.joined(): Path = fold(Path()) { all, next -> Path().apply { op(all, next, PathOperation.Union) } }
