package com.Jester3141.timetilnextalarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper

/**
 * Asks the AMdroid alarm clock for its next alarm, through its plugin for automation apps such as
 * Tasker. The plugin's values are undocumented and were read from AMdroid 5.6.0, so any unexpected
 * answer counts as no alarm.
 */
object AmdroidAlarms {

    private const val PACKAGE = "com.amdroidalarmclock.amdroid"
    private const val TIMEOUT_MILLIS = 4_000L

    // The Locale and Tasker plugin protocol.
    private const val ACTION_QUERY = "com.twofortyfouram.locale.intent.action.QUERY_CONDITION"
    private const val EXTRA_BUNDLE = "com.twofortyfouram.locale.intent.extra.BUNDLE"
    private const val EXTRA_CAPABILITIES = "net.dinglisch.android.tasker.extras.HOST_CAPABILITIES"
    private const val EXTRA_VARIABLES = "net.dinglisch.android.tasker.extras.VARIABLES"
    private const val CAN_RECEIVE_VARIABLES = 4
    private const val RESULT_SATISFIED = 16
    private const val RESULT_UNKNOWN = 18

    // AMdroid's own values.
    private const val KEY_CONDITION = "automationCondition"
    private const val CONDITION_ALARM_SCHEDULED = 11005
    private const val ALARM_TIME = "%alarmtime"
    private const val PRE_ALARM_TIME = "%prealarmtime"

    /**
     * Calls [onResult] once, on the main thread, with the time of the next alarm. It is null if
     * there is none, or if AMdroid is not installed or does not answer in time.
     */
    fun queryNext(context: Context, onResult: (Long?) -> Unit) {
        val handler = Handler(Looper.getMainLooper())
        var answered = false
        fun answer(at: Long?) {
            if (answered) return
            answered = true
            handler.removeCallbacksAndMessages(null)
            onResult(at)
        }

        val condition = Bundle().apply { putInt(KEY_CONDITION, CONDITION_ALARM_SCHEDULED) }
        val query = Intent(ACTION_QUERY)
            .setPackage(PACKAGE)
            .addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            .putExtra(EXTRA_BUNDLE, condition)
            .putExtra(EXTRA_CAPABILITIES, CAN_RECEIVE_VARIABLES)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val variables = getResultExtras(false)?.getBundle(EXTRA_VARIABLES)
                answer(if (resultCode == RESULT_SATISFIED) variables?.let(::nextTime) else null)
            }
        }
        handler.postDelayed({ answer(null) }, TIMEOUT_MILLIS)
        // Without AMdroid, this comes straight back with the initial result.
        context.applicationContext
            .sendOrderedBroadcast(query, null, receiver, null, RESULT_UNKNOWN, null, Bundle())
    }

    private fun nextTime(variables: Bundle): Long? = earliestAfter(
        System.currentTimeMillis(),
        variables.getString(ALARM_TIME),
        variables.getString(PRE_ALARM_TIME),
    )
}

/** The earliest of [times], in milliseconds, that is after [now]. Skips any that aren't numbers. */
fun earliestAfter(now: Long, vararg times: String?): Long? =
    times.mapNotNull { it?.toLongOrNull() }.filter { it > now }.minOrNull()
