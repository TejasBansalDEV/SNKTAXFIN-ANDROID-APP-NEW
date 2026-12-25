package com.snktaxfin.app.calculators

import java.math.BigDecimal

/**
 * Reading what a client has typed. Everything gives null until the entry makes sense, so a half-typed number
 * never leads to a misleading answer.
 */
val MAX_AMOUNT: BigDecimal = BigDecimal(1_000_000_000)
const val MAX_RATE = 50

fun amountOf(text: CharSequence): BigDecimal? =
    text.toString().toBigDecimalOrNull()?.takeIf { it >= BigDecimal.ONE && it <= MAX_AMOUNT }

fun percentOf(text: CharSequence): BigDecimal? =
    text.toString().toBigDecimalOrNull()?.takeIf { it.signum() >= 0 && it <= BigDecimal(MAX_RATE) }

/** Stops on the amount slider: finer steps for small amounts, bigger steps for large ones. */
object Stops {
    val amounts: List<Long> = (500L..10_000L step 500L) + (15_000L..100_000L step 5_000L) + (150_000L..1_000_000L step 50_000L)

    fun nearest(amount: BigDecimal): Int = amounts.indices.minBy { (BigDecimal(amounts[it]) - amount).abs() }
}

/** Where the commas go in a run of [digits] digits, from the right: 7 digits gives 4 and 2, as in 10,00,000. */
fun indianCommaPositions(digits: Int): List<Int> =
    generateSequence(digits - 3) { it - 2 }.takeWhile { it > 0 }.toList()
