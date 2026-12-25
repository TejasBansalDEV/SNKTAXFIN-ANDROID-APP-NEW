package com.snktaxfin.app.calculators

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class EmiFormTest {
    @Test fun `limits are included and nothing outside them works`() {
        for (ok in listOf(EmiForm("1000", "0", "1"), EmiForm("1000000000", "50", "480"))) assertNotNull("$ok", ok.result)
        for (bad in listOf(
            EmiForm("999", "10", "12"), EmiForm("1000000001", "10", "12"), EmiForm("", "10", "12"),
            EmiForm("5000", "50.1", "12"), EmiForm("5000", ".", "12"), EmiForm("5000", "", "12"),
            EmiForm("5000", "10", "0"), EmiForm("5000", "10", "481"), EmiForm("5000", "10", ""),
        )) assertNull("$bad", bad.result)
    }

    @Test fun `commas follow Indian grouping`() {
        assertEquals(emptyList<Int>(), indianCommaPositions(3))
        assertEquals(listOf(1), indianCommaPositions(4))
        assertEquals(listOf(4, 2), indianCommaPositions(7))
        assertEquals(listOf(5, 3, 1), indianCommaPositions(8))
    }

    @Test fun `amount stops only go up and the nearest is found`() {
        assertEquals(EmiForm.amountStops.sorted().distinct(), EmiForm.amountStops)
        assertEquals(1_000_000L, EmiForm.amountStops[EmiForm.nearestStop(BigDecimal(1_012_345))])
        assertEquals(EmiForm.amountStops.lastIndex, EmiForm.nearestStop(EmiForm.MAX_AMOUNT))
    }
}
