package com.snktaxfin.app.calculators

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class EntriesTest {
    @Test fun `limits are included and nothing outside them works`() {
        listOf("1000", "1000000000").forEach { assertNotNull(it, amountOf(it, 1000)) }
        listOf("", "999", "1000000001", "abc").forEach { assertNull(it, amountOf(it, 1000)) }
        assertNotNull(amountOf("0", 0))
        listOf("0", "50", "8.25", "7.").forEach { assertNotNull(it, percentOf(it)) }
        listOf("", ".", "50.1", "-1").forEach { assertNull(it, percentOf(it)) }
        listOf("1", "480").forEach { assertNotNull(it, monthsOf(it)) }
        listOf("", "0", "481").forEach { assertNull(it, monthsOf(it)) }
    }

    @Test fun `commas follow Indian grouping`() {
        assertEquals(emptyList<Int>(), indianCommaPositions(3))
        assertEquals(listOf(1), indianCommaPositions(4))
        assertEquals(listOf(4, 2), indianCommaPositions(7))
        assertEquals(listOf(5, 3, 1), indianCommaPositions(8))
    }

    @Test fun `slider stops only go up and the nearest is found`() {
        for (stops in listOf(Stops.lumpSum, Stops.income, Stops.monthly, Stops.monthlyOrNone, Stops.bill)) {
            assertEquals(stops.sorted().distinct(), stops)
        }
        assertEquals(1_000_000L, Stops.lumpSum[Stops.nearest(Stops.lumpSum, BigDecimal(1_012_345))])
        assertEquals(Stops.lumpSum.lastIndex, Stops.nearest(Stops.lumpSum, MAX_AMOUNT))
    }
}
