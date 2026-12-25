package com.snktaxfin.app.content

import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

val INDIA: ZoneId = ZoneId.of("Asia/Kolkata")

sealed interface OfficeStatus {
    data class Open(val until: LocalTime) : OfficeStatus

    /** [daysAway] is 0 when the office opens later today and 1 when it opens tomorrow. */
    data class Closed(val opens: LocalTime, val day: DayOfWeek, val daysAway: Int) : OfficeStatus
}

/** Works from the usual weekly hours in Indian time. It cannot know about holidays. */
fun officeStatus(now: ZonedDateTime): OfficeStatus {
    val here = now.withZoneSameInstant(INDIA)
    val time = here.toLocalTime()
    val openToday = here.dayOfWeek in Business.openDays
    if (openToday && time >= Business.opens && time < Business.closes) return OfficeStatus.Open(Business.closes)
    val first = if (openToday && time < Business.opens) 0 else 1
    val daysAway = (first..7).first { here.dayOfWeek.plus(it.toLong()) in Business.openDays }
    return OfficeStatus.Closed(Business.opens, here.dayOfWeek.plus(daysAway.toLong()), daysAway)
}
