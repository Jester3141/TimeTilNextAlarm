package com.Jester3141.timetilnextalarm

import org.junit.Assert.assertEquals
import org.junit.Test

class CountdownTest {

    private fun at(hour: Int, minute: Int, second: Int = 0, day: Int = 20_000) =
        (((day * 24L + hour) * 60 + minute) * 60 + second) * 1000

    @Test
    fun `counts whole hours and minutes`() {
        assertEquals(Countdown(6, 52), Countdown.between(at(1, 8), at(8, 0)))
    }

    @Test
    fun `seconds within the current minute do not matter`() {
        assertEquals(Countdown(0, 2), Countdown.between(at(7, 58, 0), at(8, 0)))
        assertEquals(Countdown(0, 2), Countdown.between(at(7, 58, 59), at(8, 0)))
        assertEquals(Countdown(0, 1), Countdown.between(at(7, 59, 59), at(8, 0)))
    }

    @Test
    fun `crosses midnight`() {
        assertEquals(Countdown(9, 0), Countdown.between(at(22, 0), at(7, 0, day = 20_001)))
    }

    @Test
    fun `more than a day stays in hours`() {
        assertEquals(Countdown(38, 5), Countdown.between(at(0, 0), at(14, 5, day = 20_001)))
        assertEquals(Countdown(240, 0), Countdown.between(at(8, 0), at(8, 0, day = 20_010)))
    }

    @Test
    fun `an alarm that is due or past shows zero`() {
        assertEquals(Countdown(0, 0), Countdown.between(at(8, 0, 30), at(8, 0)))
        assertEquals(Countdown(0, 0), Countdown.between(at(9, 0), at(8, 0)))
    }

    @Test
    fun `next minute is always later than now`() {
        assertEquals(at(8, 1), nextMinute(at(8, 0, 0)))
        assertEquals(at(8, 1), nextMinute(at(8, 0, 59)))
    }
}
