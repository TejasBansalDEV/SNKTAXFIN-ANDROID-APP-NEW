package com.snktaxfin.app.sheets

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.PathParser

/** Which of the two clear sheets a strip is cut from. */
enum class Tint { Coral, Aqua }

/** One clear strip of a letter. [fromX]/[fromY] say where it slides in from, in letter heights. */
class Strip(data: String, val tint: Tint, val fromX: Float, val fromY: Float) {
    val path: Path = PathParser().parsePathString(data).toPath()
}

/**
 * The SNK letters, drawn on a [WIDTH] x [HEIGHT] grid. Only the strips are stored: the plum areas are
 * worked out wherever coral and aqua really overlap, so the mark stays correct while it moves.
 */
object SnkStrips {
    const val WIDTH = 1442.9f
    const val HEIGHT = 600f

    /** Width of the S on its own, used for the small mark. */
    const val S_WIDTH = 421.2f

    val letters: List<List<Strip>> by lazy {
        listOf(
            listOf(
                Strip("M185.22 0H421.2V156H189C170.77 156 156 170.77 156 189C156 207.23 170.77 222 189 222H235.98C328.33 222 404.9 289.59 418.91 378H185.22C92.87 378 16.3 310.41 2.29 222C0.78 212.48 0 202.72 0 192.78V185.22C0 82.92 82.92 0 185.22 0Z", Tint.Coral, -0.5f, 0f),
                Strip("M232.2 378H185.22C92.87 378 16.3 310.41 2.29 222H235.98C328.33 222 404.9 289.59 418.91 378C420.42 387.52 421.2 397.28 421.2 407.22V414.78C421.2 517.08 338.28 600 235.98 600H0V444H232.2C250.43 444 265.2 429.23 265.2 411C265.2 392.77 250.43 378 232.2 378Z", Tint.Aqua, 0.5f, 0f),
            ),
            listOf(
                Strip("M475.2 0H631.2V600H475.2V0Z", Tint.Aqua, 0f, -0.7f),
                Strip("M475.2 0H649.92L935.4 600H760.68Z", Tint.Coral, -0.35f, -0.7f),
                Strip("M779.4 0H935.4V600H779.4V0Z", Tint.Aqua, 0f, 0.7f),
            ),
            listOf(
                Strip("M989.4 0H1146V600H989.4V0Z", Tint.Coral, 0f, 0.7f),
                Strip("M1243.68 0H1434L989.4 441V252.22Z", Tint.Aqua, 0.6f, -0.5f),
                Strip("M1252.57 600 1145.4 432.04V133.77L1442.89 600H1252.57Z", Tint.Coral, 0.5f, 0.6f),
            ),
        )
    }
}
