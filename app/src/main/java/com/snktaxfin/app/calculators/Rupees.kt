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

/** The same, with paise when there are any: "₹847.46", but "₹1,000". For bills, where paise matter. */
fun rupeesAndPaise(amount: BigDecimal): String {
    val exact = amount.setScale(2, RoundingMode.HALF_UP)
    val whole = exact.setScale(0, RoundingMode.DOWN)
    val paise = (exact - whole).abs().unscaledValue().toInt()
    return if (paise == 0) rupees(whole) else rupees(whole) + "." + paise.toString().padStart(2, '0')
}
