package com.snktaxfin.app.calculators

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** Money put in, and what it earned on top. */
data class Savings(val paidIn: BigDecimal, val total: BigDecimal) {
    val earned: BigDecimal = total - paidIn
}

/**
 * The same amount invested at the start of every month.
 * Total = P x ((1 + r)^n - 1) / r x (1 + r), where r is the yearly return divided by 12.
 */
fun sip(monthly: BigDecimal, yearlyReturnPercent: BigDecimal, months: Int): Savings {
    val mc = MathContext.DECIMAL128
    val paidIn = monthly.multiply(BigDecimal(months)).setScale(2, RoundingMode.HALF_UP)
    if (yearlyReturnPercent.signum() == 0) return Savings(paidIn, paidIn)
    val r = yearlyReturnPercent.divide(BigDecimal(1200), mc)
    val growth = BigDecimal.ONE.add(r)
    val total = monthly.multiply(growth.pow(months, mc) - BigDecimal.ONE, mc).divide(r, mc).multiply(growth, mc)
    return Savings(paidIn, total.setScale(2, RoundingMode.HALF_UP))
}

/**
 * A fixed deposit with interest added every three months. Months left over after the last full quarter earn
 * simple interest. Total = P x (1 + R/400)^quarters x (1 + R x leftover months / 1200).
 */
fun fixedDeposit(deposit: BigDecimal, yearlyRatePercent: BigDecimal, months: Int): Savings {
    val mc = MathContext.DECIMAL128
    val quarterly = BigDecimal.ONE.add(yearlyRatePercent.divide(BigDecimal(400), mc))
    val rest = BigDecimal.ONE.add(yearlyRatePercent.multiply(BigDecimal(months % 3)).divide(BigDecimal(1200), mc))
    val total = deposit.multiply(quarterly.pow(months / 3, mc), mc).multiply(rest, mc)
    return Savings(deposit.setScale(2, RoundingMode.HALF_UP), total.setScale(2, RoundingMode.HALF_UP))
}
