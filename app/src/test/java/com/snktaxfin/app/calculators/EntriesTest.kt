package com.snktaxfin.app.calculators

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class EntriesTest {
    @Test fun `limits are included and nothing outside them works`() {
        listOf("1", "1000000000").forEach { assertNotNull(it, amountOf(it)) }
        listOf("", "0", "1000000001", "abc").forEach { assertNull(it, amountOf(it)) }
        listOf("0", "50", "8.25", "7.").forEach { assertNotNull(it, percentOf(it)) }
        listOf("", ".", "50.1", "-1").forEach { assertNull(it, percentOf(it)) }
    }

    @Test fun `commas follow Indian grouping`() {
        assertEquals(emptyList<Int>(), indianCommaPositions(3))
        assertEquals(listOf(1), indianCommaPositions(4))
        assertEquals(listOf(4, 2), indianCommaPositions(7))
        assertEquals(listOf(5, 3, 1), indianCommaPositions(8))
    }

    @Test fun `slider stops only go up and the nearest is found`() {
        assertEquals(Stops.amounts.sorted().distinct(), Stops.amounts)
        assertEquals(10_000L, Stops.amounts[Stops.nearest(BigDecimal(10_123))])
        assertEquals(Stops.amounts.lastIndex, Stops.nearest(MAX_AMOUNT))
    }
}
