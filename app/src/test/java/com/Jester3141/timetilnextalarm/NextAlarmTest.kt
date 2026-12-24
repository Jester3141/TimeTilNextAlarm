package com.Jester3141.timetilnextalarm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NextAlarmTest {

    private val alarm = NextAlarm(at = 1_000)
    private val reminder = NextAlarm(at = 1_000, isReminder = true)

    @Test
    fun `an alarm hidden by a reminder replaces it`() {
        assertEquals(NextAlarm(at = 5_000), preferAlarm(reminder, 5_000))
    }

    @Test
    fun `a reminder is shown when no alarm is found`() {
        assertEquals(reminder, preferAlarm(reminder, null))
    }

    @Test
    fun `an ordinary alarm is never replaced`() {
        assertEquals(alarm, preferAlarm(alarm, 5_000))
        assertNull(preferAlarm(null, 5_000))
    }

    @Test
    fun `finds the earliest time still to come`() {
        assertEquals(300L, earliestAfter(200, "400", "300"))
        assertEquals(400L, earliestAfter(200, "400", "0"))
        assertEquals(400L, earliestAfter(200, "400", "100"))
    }

    @Test
    fun `ignores missing and unreadable times`() {
        assertNull(earliestAfter(200, null, "", "soon", "-1", "200"))
    }
}
