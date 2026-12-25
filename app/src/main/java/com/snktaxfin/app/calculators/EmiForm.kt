package com.snktaxfin.app.calculators

import java.math.BigDecimal

/** What the client has typed into the EMI calculator, and whether it can be worked out. */
data class EmiForm(val amount: String, val rate: String, val months: String) {
    val principal: BigDecimal? = amount.toBigDecimalOrNull()?.takeIf { it in MIN_AMOUNT..MAX_AMOUNT }
    val yearlyRate: BigDecimal? = rate.toBigDecimalOrNull()?.takeIf { it >= BigDecimal.ZERO && it <= MAX_RATE }
    val period: Int? = months.toIntOrNull()?.takeIf { it in 1..MAX_MONTHS }

    /** Null until all three entries make sense, so a half-typed number never shows a misleading EMI. */
    val result: EmiResult? =
        if (principal != null && yearlyRate != null && period != null) emi(principal, yearlyRate, period) else null

    companion object {
        val MIN_AMOUNT: BigDecimal = BigDecimal(1_000)
        val MAX_AMOUNT: BigDecimal = BigDecimal(1_000_000_000)
        val MAX_RATE: BigDecimal = BigDecimal(50)
        const val MAX_MONTHS = 480

        /** Stops on the amount slider: finer steps for small loans, bigger steps for large ones. */
        val amountStops: List<Long> =
            (10_000L..100_000L step 10_000L) +
                (150_000L..1_000_000L step 50_000L) +
                (1_500_000L..10_000_000L step 500_000L) +
                (15_000_000L..50_000_000L step 5_000_000L)

        fun nearestStop(amount: BigDecimal): Int =
            amountStops.indices.minBy { (BigDecimal(amountStops[it]) - amount).abs() }
    }
}

/** Where the commas go in a run of [digits] digits, counted from the left: 1000000 gives 2 and 4 (10,00,000). */
fun indianCommaPositions(digits: Int): List<Int> =
    generateSequence(digits - 3) { it - 2 }.takeWhile { it > 0 }.toList()
