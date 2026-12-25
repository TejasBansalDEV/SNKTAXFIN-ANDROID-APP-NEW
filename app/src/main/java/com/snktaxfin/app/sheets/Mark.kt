package com.snktaxfin.app.sheets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.snktaxfin.app.design.Snk
import com.snktaxfin.app.design.SnkColors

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

    /** Calculators: a loan and its interest, */
    Emi(block(4, 14, 88, 56), block(4, 38, 58, 88)),

    /** a loan that fits under a limit, */
    Eligibility(disc(46, 56, 32), block(4, 8, 88, 42)),

    /** a percent sign, */
    Percent(both(disc(26, 28, 22), disc(66, 66, 22)), wedge(54 to 6, 84 to 6, 38 to 88, 8 to 88)),

    /** small steps under a rising line, */
    Sip(both(block(4, 60, 28, 88), block(33, 38, 57, 88), block(62, 14, 86, 88)), wedge(4 to 88, 88 to 88, 88 to 28)),

    /** and a coin put away in a box. */
    Deposit(block(4, 42, 84, 88), disc(44, 34, 28)),

    /** Tabs: the S of the logo, two sheets, a plus sign, and two people talking. */
    HomeTab(letterS(Tint.Coral), letterS(Tint.Aqua)),
    ServicesTab(block(4, 8, 62, 66), block(30, 32, 88, 90)),
    ToolsTab(block(32, 6, 60, 90), block(4, 34, 88, 62)),
    ContactTab(disc(34, 36, 30), disc(60, 60, 30)),
}

/**
 * Decorative: always shown next to its name, so screen readers skip it.
 * [apart] slides the two shapes away from each other. 0 is the finished mark, and small negative values
 * press them together.
 */
@Composable
fun MarkArt(mark: Mark, modifier: Modifier = Modifier, colors: SnkColors = Snk.colors, apart: () -> Float = { 0f }) {
    Canvas(modifier.aspectRatio(1f)) {
        val gap = apart() * 22f
        scale(size.width / 96f, pivot = Offset.Zero) {
            translate(left = -4f) {
                if (gap == 0f) {
                    overprint(mark.coral, mark.aqua, colors)
                } else {
                    overprint(mark.coral.moved(-gap, -gap * 0.4f), mark.aqua.moved(gap, gap * 0.4f), colors)
                }
            }
        }
    }
}

private fun Path.moved(x: Float, y: Float) = Path().also { it.addPath(this, Offset(x, y)) }

/** The S strip of the logo, scaled to stand on the mark grid. */
private fun letterS(tint: Tint): Path {
    val fit = 84f / SnkStrips.HEIGHT
    return Path().apply {
        addPath(SnkStrips.letters.first().first { it.tint == tint }.path)
        transform(Matrix().apply {
            translate(4f + (84f - SnkStrips.S_WIDTH * fit) / 2, 6f)
            scale(fit, fit)
        })
    }
}

private const val CORNER = 5f

private fun block(l: Int, t: Int, r: Int, b: Int) =
    sheetPath(Rect(l.toFloat(), t.toFloat(), r.toFloat(), b.toFloat()), CORNER)

private fun both(vararg shapes: Path) = shapes.toList().joined()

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
