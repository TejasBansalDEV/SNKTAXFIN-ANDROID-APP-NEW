package com.snktaxfin.app.calculators

import java.math.BigDecimal
import java.math.RoundingMode

/** Formats whole rupees the Indian way: 1274822 becomes "₹12,74,822". */
fun rupees(amount: BigDecimal): String {
    val whole = amount.setScale(0, RoundingMode.HALF_UP).toBigInteger()
    val digits = whole.abs().toString()
    val last = digits.takeLast(3)
    val rest = digits.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
    val sign = if (whole.signum() < 0) "-" else ""
    return sign + "₹" + if (rest.isEmpty()) last else "$rest,$last"
}

fun rupees(amount: Long): String = rupees(BigDecimal.valueOf(amount))
