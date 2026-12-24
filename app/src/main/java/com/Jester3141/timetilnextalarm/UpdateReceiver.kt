package com.Jester3141.timetilnextalarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Redraws the widgets each minute, and whenever the alarm, clock or language changes. */
class UpdateReceiver : BroadcastReceiver() {

    // Every action it receives, listed in the manifest, needs the same response.
    @Suppress("UnsafeProtectedBroadcastReceiver")
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        WidgetUpdater(context).updateAll { pending?.finish() }
    }

    companion object {
        const val ACTION_TICK = "com.Jester3141.timetilnextalarm.TICK"
    }
}
