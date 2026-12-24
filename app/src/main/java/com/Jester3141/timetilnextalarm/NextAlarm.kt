package com.Jester3141.timetilnextalarm

import android.app.AlarmManager

/** What the widget counts down to. */
data class NextAlarm(val at: Long, val isReminder: Boolean = false)

/** The app that stores Android's calendars. Some phones have it set reminders as alarm clocks. */
private const val CALENDAR_PACKAGE = "com.android.providers.calendar"

fun AlarmManager.AlarmClockInfo.toNextAlarm() =
    NextAlarm(triggerTime, isReminder = showIntent?.creatorPackage == CALENDAR_PACKAGE)

/**
 * Android only reveals the very next alarm, so a calendar reminder hides any alarm after it. An
 * alarm found another way, at [hiddenAlarmAt], is shown instead of the reminder.
 */
fun preferAlarm(next: NextAlarm?, hiddenAlarmAt: Long?): NextAlarm? =
    if (next?.isReminder == true && hiddenAlarmAt != null) NextAlarm(hiddenAlarmAt) else next
