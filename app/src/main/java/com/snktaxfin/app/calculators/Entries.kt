package com.snktaxfin.app.calculators

import java.math.BigDecimal

/**
 * Reading what a client has typed. Everything gives null until the entry makes sense, so a half-typed number
 * never leads to a misleading answer.
 */
val MAX_AMOUNT: BigDecimal = BigDecimal(1_000_000_000)
val MAX_RATE: BigDecimal = BigDecimal(50)
const val MAX_MONTHS = 480

fun amountOf(text: CharSequence, least: Long): BigDecimal? =
    text.toString().toBigDecimalOrNull()?.takeIf { it >= BigDecimal(least) && it <= MAX_AMOUNT }

fun percentOf(text: CharSequence, most: BigDecimal = MAX_RATE): BigDecimal? =
    text.toString().toBigDecimalOrNull()?.takeIf { it >= BigDecimal.ZERO && it <= most }

fun monthsOf(text: CharSequence): Int? = text.toString().toIntOrNull()?.takeIf { it in 1..MAX_MONTHS }

/** Stops on the amount sliders: finer steps for small amounts, bigger steps for large ones. */
object Stops {
    val lumpSum: List<Long> =
        (10_000L..100_000L step 10_000L) + (150_000L..1_000_000L step 50_000L) +
            (1_500_000L..10_000_000L step 500_000L) + (15_000_000L..50_000_000L step 5_000_000L)
    val income: List<Long> = (10_000L..200_000L step 5_000L) + (250_000L..1_000_000L step 50_000L)
    val monthly: List<Long> = (500L..10_000L step 500L) + (15_000L..100_000L step 5_000L)
    val monthlyOrNone: List<Long> = listOf(0L) + monthly
    val bill: List<Long> = monthly + (150_000L..1_000_000L step 50_000L)

    fun nearest(stops: List<Long>, amount: BigDecimal): Int = stops.indices.minBy { (BigDecimal(stops[it]) - amount).abs() }
}

/** Where the commas go in a run of [digits] digits, from the right: 7 digits gives 4 and 2, as in 10,00,000. */
fun indianCommaPositions(digits: Int): List<Int> =
    generateSequence(digits - 3) { it - 2 }.takeWhile { it > 0 }.toList()
