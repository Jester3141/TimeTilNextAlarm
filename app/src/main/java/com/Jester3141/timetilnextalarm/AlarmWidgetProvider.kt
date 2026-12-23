package com.Jester3141.timetilnextalarm

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle

/** The home and lock screen widget. */
class AlarmWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) =
        WidgetUpdater(context).updateAll()

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        id: Int,
        newOptions: Bundle,
    ) = WidgetUpdater(context).updateAll()

    override fun onDeleted(context: Context, ids: IntArray) = StyleStore(context).delete(ids)

    /** Followed by [onUpdate]. */
    override fun onRestored(context: Context, oldIds: IntArray, newIds: IntArray) =
        StyleStore(context).remap(oldIds, newIds)

    override fun onDisabled(context: Context) = WidgetUpdater(context).cancelTick()
}
