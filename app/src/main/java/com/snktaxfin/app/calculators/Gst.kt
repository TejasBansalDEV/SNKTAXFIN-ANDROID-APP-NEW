package com.snktaxfin.app.calculators

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

private val HUNDRED = BigDecimal(100)

data class GstResult(val price: BigDecimal, val tax: BigDecimal) {
    val total: BigDecimal = price + tax

    /** CGST and SGST are each half of the tax. */
    val half: BigDecimal = tax.divide(BigDecimal(2), 2, RoundingMode.HALF_UP)
}

/** Adds GST to [amount], or finds the GST already inside it when [included]. To the paisa. */
fun gst(amount: BigDecimal, ratePercent: BigDecimal, included: Boolean): GstResult {
    val mc = MathContext.DECIMAL128
    val paid = amount.setScale(2, RoundingMode.HALF_UP)
    if (!included) return GstResult(paid, paid.multiply(ratePercent, mc).divide(HUNDRED, 2, RoundingMode.HALF_UP))
    val price = paid.multiply(HUNDRED, mc).divide(HUNDRED + ratePercent, 2, RoundingMode.HALF_UP)
    return GstResult(price, paid - price)
}
