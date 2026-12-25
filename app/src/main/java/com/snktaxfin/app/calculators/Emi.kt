package com.snktaxfin.app.calculators

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** A reducing-balance loan repaid in equal monthly instalments. Amounts are in rupees, to the paisa. */
data class EmiResult(val emi: BigDecimal, val totalInterest: BigDecimal, val totalPaid: BigDecimal)

/**
 * EMI = P x r x (1 + r)^n / ((1 + r)^n - 1), where r is the yearly rate divided by 12.
 * At 0% there is no interest, so the loan is simply divided by the number of months.
 */
fun emi(principal: BigDecimal, yearlyRatePercent: BigDecimal, months: Int): EmiResult {
    require(principal.signum() > 0) { "Loan amount must be more than zero" }
    require(yearlyRatePercent.signum() >= 0) { "Interest rate cannot be negative" }
    require(months > 0) { "Loan period must be at least one month" }

    val mc = MathContext.DECIMAL128
    val n = BigDecimal.valueOf(months.toLong())
    val exact = if (yearlyRatePercent.signum() == 0) {
        principal.divide(n, mc)
    } else {
        val r = yearlyRatePercent.divide(BigDecimal(1200), mc)
        val growth = BigDecimal.ONE.add(r).pow(months, mc)
        principal.multiply(r, mc).multiply(growth, mc).divide(growth.subtract(BigDecimal.ONE), mc)
    }
    val total = exact.multiply(n, mc).setScale(2, RoundingMode.HALF_UP)
    return EmiResult(
        emi = exact.setScale(2, RoundingMode.HALF_UP),
        totalInterest = total.subtract(principal).setScale(2, RoundingMode.HALF_UP),
        totalPaid = total,
    )
}
