package com.snktaxfin.app.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every pairing of text and background the app uses must meet WCAG AA for normal text (4.5 to 1). */
class ContrastTest {
    private fun ratio(a: Color, b: Color): Float {
        val (hi, lo) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (hi + 0.05f) / (lo + 0.05f)
    }

    @Test fun `text is readable on every sheet`() {
        for (c in listOf(LightColors, DarkColors)) {
            for (sheet in listOf(c.paper, c.coralWash, c.aquaWash)) {
                for (text in listOf(c.ink, c.inkSoft)) {
                    val r = ratio(text, sheet)
                    assertTrue("dark=${c.isDark} $text on $sheet is $r", r >= 4.5f)
                }
            }
            assertTrue(ratio(c.onOverlap, c.overlap) >= 4.5f)
        }
    }
}
