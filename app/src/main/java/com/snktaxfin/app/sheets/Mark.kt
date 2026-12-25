package com.snktaxfin.app.sheets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.snktaxfin.app.design.Snk

/**
 * Every subject in the app is one coral shape and one aqua shape on a 96 x 96 grid, and the idea is always in
 * the overlap. All of them start at x = 4 and stand on y = 88, so rows of marks line up with the text below.
 */
enum class Mark(val coral: Path, val aqua: Path) {
    /** A return, and the money it is about. */
    IncomeTax(block(4, 6, 56, 76), disc(58, 62, 26)),

    /** A price, and the tax that sits on its corner. */
    Gst(block(4, 30, 62, 88), block(40, 8, 82, 50)),

    /** Two blocks of an office building. */
    Company(block(4, 6, 42, 88), block(24, 42, 80, 88)),

    /** Two pans of a balance. */
    Legal(bowl(34, 38, 30), bowl(60, 58, 30)),

    /** Something that matters, behind a shield. */
    Insurance(block(4, 34, 50, 80), shield(26, 8, 86, 88)),

    /** A home and its roof. */
    Loans(block(16, 38, 72, 88), wedge(4 to 54, 44 to 6, 84 to 54)),

    /** Slow growth, then the climb. */
    Investments(quarter(4, 88, 60), wedge(16 to 88, 84 to 88, 84 to 8)),

    /** A paper going into a file. */
    Documents(block(14, 6, 64, 66), block(4, 42, 84, 88)),
}

/** Decorative: always shown next to its name, so screen readers skip it. */
@Composable
fun MarkArt(mark: Mark, modifier: Modifier = Modifier) {
    val colors = Snk.colors
    Canvas(modifier.aspectRatio(1f)) {
        scale(size.width / 96f, pivot = Offset.Zero) {
            translate(left = -4f) { overprint(mark.coral, mark.aqua, colors) }
        }
    }
}

private const val CORNER = 5f

private fun block(l: Int, t: Int, r: Int, b: Int) =
    sheetPath(Rect(l.toFloat(), t.toFloat(), r.toFloat(), b.toFloat()), CORNER)

private fun around(x: Int, y: Int, r: Int) = Rect(Offset(x.toFloat(), y.toFloat()), r.toFloat())

private fun disc(x: Int, y: Int, r: Int) = Path().apply { addOval(around(x, y, r)) }

private fun bowl(x: Int, y: Int, r: Int) = Path().apply { arcTo(around(x, y, r), 0f, 180f, true); close() }

private fun shield(l: Int, t: Int, r: Int, b: Int) = Path().apply {
    val mid = (l + r) / 2f
    val shoulder = t + (b - t) * 0.42f
    moveTo(l.toFloat(), t.toFloat())
    lineTo(r.toFloat(), t.toFloat())
    lineTo(r.toFloat(), shoulder)
    cubicTo(r.toFloat(), b - 22f, mid + 12f, b - 6f, mid, b.toFloat())
    cubicTo(mid - 12f, b - 6f, l.toFloat(), b - 22f, l.toFloat(), shoulder)
    close()
}

private fun quarter(x: Int, y: Int, r: Int) = Path().apply {
    moveTo(x.toFloat(), y.toFloat())
    arcTo(around(x, y, r), 270f, 90f, false)
    close()
}

private fun wedge(vararg points: Pair<Int, Int>) = Path().apply {
    points.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x.toFloat(), y.toFloat()) else lineTo(x.toFloat(), y.toFloat()) }
    close()
}
