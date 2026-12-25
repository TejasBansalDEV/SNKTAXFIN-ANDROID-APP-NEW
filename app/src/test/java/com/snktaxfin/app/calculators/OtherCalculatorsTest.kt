package com.snktaxfin.app.calculators

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

/** Expected values worked out separately with Python's decimal module at 50 digits. */
class OtherCalculatorsTest {
    private fun d(text: String) = BigDecimal(text)

    @Test fun `loan eligibility`() {
        assertEquals(Eligibility(d("19000.00"), d("894242")), eligibility(d("60000"), d("40"), d("5000"), d("10"), 60))
        assertEquals(Eligibility(d("50000.00"), d("5761541")), eligibility(d("100000"), d("50"), d("0"), d("8.5"), 240))
        assertEquals("no interest", d("240000"), eligibility(d("50000"), d("40"), d("0"), d("0"), 12).loan)
    }

    @Test fun `no room for a new EMI means no loan, never a negative one`() =
        assertEquals(Eligibility(d("0.00"), d("0")), eligibility(d("20000"), d("40"), d("9000"), d("10"), 60))

    @Test fun `the EMI on an eligible loan fits the room`() {
        val e = eligibility(d("87500"), d("45"), d("3200"), d("9.35"), 173)
        assert(emi(e.loan, d("9.35"), 173).emi <= e.room)
    }

    @Test fun `adding GST`() {
        val g = gst(d("10000"), d("18"), included = false)
        assertEquals(listOf(d("10000.00"), d("1800.00"), d("11800.00"), d("900.00")), listOf(g.price, g.tax, g.total, g.half))
    }

    @Test fun `finding GST inside a price adds back up to the price`() {
        assertEquals(d("847.46"), gst(d("1000"), d("18"), included = true).price)
        assertEquals(d("951.43"), gst(d("999"), d("5"), included = true).price)
        for (amount in 1..500) assertEquals(d("$amount.00"), gst(BigDecimal(amount), d("40"), included = true).total)
    }

    @Test fun `SIP pays in at the start of each month`() {
        assertEquals(Savings(d("600000.00"), d("1032760.10")), sip(d("5000"), d("10"), 120))
        assertEquals(d("12809.33"), sip(d("1000"), d("12"), 12).total)
        assertEquals("no return", d("0.00"), sip(d("1000"), d("0"), 12).earned)
    }

    @Test fun `fixed deposit adds interest every quarter`() {
        assertEquals(d("107185.90"), fixedDeposit(d("100000"), d("7"), 12).total)
        assertEquals("two months left over", d("108436.41"), fixedDeposit(d("100000"), d("7"), 14).total)
        assertEquals(d("702679.80"), fixedDeposit(d("500000"), d("6.75"), 61).total)
        assertEquals(d("0.00"), fixedDeposit(d("5000"), d("0"), 7).earned)
    }

    @Test fun `paise show only when there are some`() {
        assertEquals("₹847.46", rupeesAndPaise(d("847.46")))
        assertEquals("₹1,52,000.05", rupeesAndPaise(d("152000.05")))
        assertEquals("₹1,000", rupeesAndPaise(d("1000.00")))
    }
}
