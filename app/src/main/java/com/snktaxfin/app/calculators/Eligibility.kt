package com.snktaxfin.app.calculators

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** [room] is the new EMI that still fits in the client's income, and [loan] is what that EMI would repay. */
data class Eligibility(val room: BigDecimal, val loan: BigDecimal)

/**
 * Room for a new EMI = income x share - EMIs already paid.
 * Loan = room x ((1 + r)^n - 1) / (r x (1 + r)^n), the EMI formula turned around. Rounded down, never up.
 */
fun eligibility(income: BigDecimal, sharePercent: BigDecimal, otherEmis: BigDecimal, yearlyRatePercent: BigDecimal, months: Int): Eligibility {
    val mc = MathContext.DECIMAL128
    val room = (income.multiply(sharePercent, mc).divide(HUNDRED, mc) - otherEmis).max(BigDecimal.ZERO)
    val timesEmi = if (yearlyRatePercent.signum() == 0) {
        BigDecimal(months)
    } else {
        val r = yearlyRatePercent.divide(BigDecimal(1200), mc)
        val growth = BigDecimal.ONE.add(r).pow(months, mc)
        growth.subtract(BigDecimal.ONE).divide(r.multiply(growth, mc), mc)
    }
    return Eligibility(room.setScale(2, RoundingMode.DOWN), room.multiply(timesEmi, mc).setScale(0, RoundingMode.DOWN))
}

internal val HUNDRED = BigDecimal(100)
