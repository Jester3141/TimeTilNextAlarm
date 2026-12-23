package com.Jester3141.timetilnextalarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.AlarmClock
import android.util.SizeF
import android.widget.RemoteViews
import androidx.core.net.toUri
import androidx.core.os.BundleCompat

/** Redraws the widgets and schedules the next redraw. */
class WidgetUpdater(private val context: Context) {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    // Null on devices without widget support.
    private val widgetManager: AppWidgetManager? = AppWidgetManager.getInstance(context)
    private val styles = StyleStore(context)
    private val renderer = WidgetRenderer(context)

    /** Oldest first. Android's own order can change after a restart. */
    fun widgetIds(): IntArray =
        widgetManager?.getAppWidgetIds(ComponentName(context, AlarmWidgetProvider::class.java))
            ?.sortedArray() ?: IntArray(0)

    fun updateAll() {
        val manager = widgetManager ?: return
        val ids = widgetIds()
        val now = System.currentTimeMillis()
        val alarm = alarmManager.nextAlarmClock
        val countdown = alarm?.let { Countdown.between(now, it.triggerTime) }

        for (id in ids) {
            styles.ensure(id)
            val actions = WidgetActions(styleIntent(id), alarmAppIntent(alarm))
            manager.updateAppWidget(
                id,
                render(styles[id], countdown, manager.getAppWidgetOptions(id), actions),
            )
        }

        if (ids.isNotEmpty() && alarm != null) scheduleTick(nextMinute(now)) else cancelTick()
    }

    /** Neither kind of alarm wakes the phone. An overdue one arrives when the phone next wakes. */
    private fun scheduleTick(at: Long) {
        if (canUpdateEveryMinute()) {
            try {
                alarmManager.setExact(AlarmManager.RTC, at, tickIntent())
                return
            } catch (_: SecurityException) {
                // Access was withdrawn since the check.
            }
        }
        alarmManager.set(AlarmManager.RTC, at, tickIntent())
    }

    fun canUpdateEveryMinute(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    fun cancelTick() = alarmManager.cancel(tickIntent())

    private fun tickIntent() = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, UpdateReceiver::class.java).setAction(UpdateReceiver.ACTION_TICK),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun styleIntent(widgetId: Int) = PendingIntent.getActivity(
        context,
        0,
        StyleActivity.intent(context, widgetId)
            // Extras don't make PendingIntents distinct, but data does.
            .setData("widget:$widgetId".toUri())
            .addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS,
            ),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun alarmAppIntent(alarm: AlarmManager.AlarmClockInfo?): PendingIntent {
        val showAlarms = Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (showAlarms.resolveActivity(context.packageManager) == null) {
            // No clock app offers a list of alarms, so open whichever app set this one.
            alarm?.showIntent?.let { return it }
        }
        return PendingIntent.getActivity(
            context,
            0,
            showAlarms,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun render(
        style: WidgetStyle,
        countdown: Countdown?,
        options: Bundle,
        actions: WidgetActions,
    ): RemoteViews {
        fun at(size: SizeF) = renderer.render(style, countdown, size, actions)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val sizes = BundleCompat.getParcelableArrayList(
                options, AppWidgetManager.OPTION_APPWIDGET_SIZES, SizeF::class.java,
            ).orEmpty().filter { it.width > 0 && it.height > 0 }.distinct().take(MAX_SIZES)
            if (sizes.isNotEmpty()) return RemoteViews(sizes.associateWith { at(it) })
        }

        fun size(width: String, height: String): SizeF {
            val w = options.getInt(width)
            val h = options.getInt(height)
            return if (w > 0 && h > 0) SizeF(w.toFloat(), h.toFloat()) else DEFAULT_SIZE
        }
        // Upright, a widget has its smallest width and largest height. On its side, the reverse.
        val portrait = size(
            AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,
        )
        val landscape = size(
            AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,
        )
        return RemoteViews(at(landscape), at(portrait))
    }

    private companion object {
        /** More than launchers use; keeps the update within its size limit. */
        const val MAX_SIZES = 6
        val DEFAULT_SIZE = SizeF(150f, 80f)
    }
}
