package com.snktaxfin.app.sheets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.unit.dp
import com.snktaxfin.app.design.SnkTheme
import com.snktaxfin.app.design.SnkType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w800dp-h800dp-mdpi")
class RollingFigureTest {
    @get:Rule val compose = createComposeRule()

    /** A cut-off amount reads as a smaller amount, so every digit must be laid out and then scaled to fit. */
    @Test fun `a long amount shrinks and keeps every digit`() {
        val amount = "₹1,00,83,33,333"
        compose.setContent {
            SnkTheme(dark = false) {
                Column {
                    Column(Modifier.width(700.dp)) { RollingFigure(amount, SnkType.figureLarge) }
                    Column(Modifier.width(150.dp)) { RollingFigure(amount, SnkType.figureLarge) }
                }
            }
        }
        val (roomy, narrow) = compose.onAllNodesWithText(amount).fetchSemanticsNodes().let { it[0] to it[1] }
        assertTrue("test needs an amount wider than the narrow box", roomy.size.width > 150)
        assertEquals(roomy.size.width, narrow.size.width)
        assertEquals(roomy.size.width.toFloat(), roomy.boundsInRoot.width, 1f)
        assertEquals(150f, narrow.boundsInRoot.width, 1f)
    }
}
