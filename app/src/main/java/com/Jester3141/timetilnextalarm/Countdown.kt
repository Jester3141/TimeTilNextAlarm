package com.Jester3141.timetilnextalarm

private const val MINUTE_MILLIS = 60_000L

/** Time left until an alarm. Hours are not split into days. */
data class Countdown(val hours: Int, val minutes: Int) {

    companion object {
        /**
         * Counts the minutes a clock without seconds would show between [now] and [alarmAt], so at
         * any point during 7:58 an 8:00 alarm is 2 minutes away.
         */
        fun between(now: Long, alarmAt: Long): Countdown {
            val total = Math.floorDiv(alarmAt, MINUTE_MILLIS) - Math.floorDiv(now, MINUTE_MILLIS)
            val minutes = total.coerceAtLeast(0)
            return Countdown((minutes / 60).toInt(), (minutes % 60).toInt())
        }
    }
}

/** When the clock next shows a different minute. */
fun nextMinute(now: Long): Long = (Math.floorDiv(now, MINUTE_MILLIS) + 1) * MINUTE_MILLIS
