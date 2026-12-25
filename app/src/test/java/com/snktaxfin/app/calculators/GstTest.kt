package com.snktaxfin.app.calculators

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

/** Expected values worked out separately with Python's decimal module at 50 digits. */
class GstTest {
    private fun d(text: String) = BigDecimal(text)

    @Test fun `adding GST`() {
        val g = gst(d("10000"), d("18"), included = false)
        assertEquals(listOf(d("10000.00"), d("1800.00"), d("11800.00"), d("900.00")), listOf(g.price, g.tax, g.total, g.half))
    }

    @Test fun `finding GST inside a price adds back up to the price`() {
        assertEquals(d("847.46"), gst(d("1000"), d("18"), included = true).price)
        assertEquals(d("951.43"), gst(d("999"), d("5"), included = true).price)
        for (amount in 1..500) assertEquals(d("$amount.00"), gst(BigDecimal(amount), d("40"), included = true).total)
    }

    @Test fun `no tax and very large amounts`() {
        assertEquals(d("0.00"), gst(d("5000"), d("0"), included = true).tax)
        assertEquals(d("1500000000.00"), gst(MAX_AMOUNT, BigDecimal(MAX_RATE), included = false).total)
    }

    @Test fun `rupees use Indian commas, and paise show only when there are some`() {
        assertEquals("₹12,74,822", rupees(1_274_822))
        assertEquals("₹1,00,00,00,000", rupees(MAX_AMOUNT))
        assertEquals("₹847.46", rupeesAndPaise(d("847.46")))
        assertEquals("₹1,52,000.05", rupeesAndPaise(d("152000.05")))
        assertEquals("₹1,000", rupeesAndPaise(d("1000.00")))
    }
}
