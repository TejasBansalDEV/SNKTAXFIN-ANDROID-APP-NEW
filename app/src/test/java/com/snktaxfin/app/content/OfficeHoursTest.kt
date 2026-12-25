package com.snktaxfin.app.content

import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.TUESDAY
import java.time.LocalTime
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

/** 21 December 2026 is a Monday. */
class OfficeHoursTest {
    private val nine = LocalTime.of(9, 0)
    private val open = OfficeStatus.Open(LocalTime.of(19, 0))
    private fun at(time: String) = officeStatus(ZonedDateTime.parse("2026-12-${time}:00+05:30[Asia/Kolkata]"))

    @Test fun `open from nine until just before seven`() {
        assertEquals(OfficeStatus.Closed(nine, MONDAY, 0), at("21T08:59"))
        assertEquals(open, at("21T09:00"))
        assertEquals(open, at("21T18:59"))
        assertEquals(OfficeStatus.Closed(nine, TUESDAY, 1), at("21T19:00"))
    }

    @Test fun `closed all Sunday`() {
        assertEquals(open, at("26T12:00"))
        assertEquals(OfficeStatus.Closed(nine, MONDAY, 2), at("26T19:30"))
        assertEquals(OfficeStatus.Closed(nine, MONDAY, 1), at("27T12:00"))
    }

    @Test fun `uses Indian time wherever the phone is`() =
        assertEquals(open, officeStatus(ZonedDateTime.parse("2026-12-21T04:00:00Z")))
}
