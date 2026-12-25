package com.snktaxfin.app.calculators

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EmiTest {
    private fun check(principal: String, rate: String, months: Int, emi: String, interest: String) {
        val r = emi(BigDecimal(principal), BigDecimal(rate), months)
        assertEquals(BigDecimal(emi), r.emi)
        assertEquals(BigDecimal(interest), r.totalInterest)
        assertEquals(BigDecimal(principal).add(r.totalInterest).setScale(2), r.totalPaid)
    }

    // Expected values worked out separately with Python's decimal module at 50 digits.
    @Test fun `ten lakh at ten percent for five years`() = check("1000000", "10", 60, "21247.04", "274822.68")
    @Test fun `home loan over twenty years`() = check("5000000", "8.5", 240, "43391.16", "5413878.80")
    @Test fun `one month loan`() = check("100000", "12", 1, "101000.00", "1000.00")
    @Test fun `zero interest is a plain division`() = check("120000", "0", 12, "10000.00", "0.00")
    @Test fun `very large loan stays exact`() = check("10000000000", "9", 360, "80462261.69", "18966414210.01")

    @Test fun `impossible inputs are refused`() {
        assertThrows(IllegalArgumentException::class.java) { emi(BigDecimal.ZERO, BigDecimal.TEN, 12) }
        assertThrows(IllegalArgumentException::class.java) { emi(BigDecimal.TEN, BigDecimal(-1), 12) }
        assertThrows(IllegalArgumentException::class.java) { emi(BigDecimal.TEN, BigDecimal.TEN, 0) }
    }

    @Test fun `rupees use Indian grouping`() {
        assertEquals("₹0", rupees(0))
        assertEquals("₹999", rupees(999))
        assertEquals("₹2,500", rupees(2500))
        assertEquals("₹12,74,822", rupees(1274822))
        assertEquals("₹1,00,00,000", rupees(10000000))
        assertEquals("-₹1,00,000", rupees(-100000))
        assertEquals("₹3", rupees(BigDecimal("2.5")))
    }
}
