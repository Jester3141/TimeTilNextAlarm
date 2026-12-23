package com.Jester3141.timetilnextalarm

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.StringRes
import androidx.core.content.edit

/** [scale] is the fraction of the largest size that fits. */
enum class TextSize(val scale: Float) { SMALL(0.65f), MEDIUM(0.82f), LARGE(1f) }

/** How one widget looks. Colors are opaque ARGB; [opacity], 0 to 100, covers the background only. */
data class WidgetStyle(
    val topColor: Int = Preset.BLUE.top,
    val bottomColor: Int = Preset.BLUE.bottom,
    val opacity: Int = 100,
    val textColor: Int = WHITE,
    val textSize: TextSize = TextSize.LARGE,
    val showBorder: Boolean = true,
    val borderColor: Int = WHITE,
)

private const val WHITE = 0xFFFFFFFF.toInt()

/** The first four are based on the original app's backgrounds. */
enum class Preset(@StringRes val label: Int, val top: Int, val bottom: Int) {
    BLUE(R.string.preset_blue, 0xFF0A5A85.toInt(), 0xFF7F9AA8.toInt()),
    PURPLE(R.string.preset_purple, 0xFF33336B.toInt(), 0xFFA08C9C.toInt()),
    GREEN(R.string.preset_green, 0xFF158A15.toInt(), 0xFF7FAE7F.toInt()),
    RED(R.string.preset_red, 0xFF8F1010.toInt(), 0xFFB07F7F.toInt()),
    ORANGE(R.string.preset_orange, 0xFFB34700.toInt(), 0xFFC29A6B.toInt()),
    TEAL(R.string.preset_teal, 0xFF00605A.toInt(), 0xFF6FA39E.toInt()),
    GRAY(R.string.preset_gray, 0xFF37474F.toInt(), 0xFF90A4AE.toInt()),
    BLACK(R.string.preset_black, 0xFF000000.toInt(), 0xFF3A3A3A.toInt()),
}

/** Stores a style for each widget, plus the one new widgets start with. */
class StyleStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("widget_styles_v3", Context.MODE_PRIVATE)

    /** Pass [DEFAULT] for the style of new widgets. */
    operator fun get(widgetId: Int): WidgetStyle =
        read(prefix(widgetId)) ?: read(prefix(DEFAULT)) ?: WidgetStyle()

    operator fun set(widgetId: Int, style: WidgetStyle) = prefs.edit { put(widgetId, style) }

    /** Fixes a new widget's style, so that later changes to the default don't affect it. */
    fun ensure(widgetId: Int) {
        if (!prefs.contains(prefix(widgetId) + TOP)) set(widgetId, get(DEFAULT))
    }

    fun delete(widgetIds: IntArray) = prefs.edit { widgetIds.forEach { remove(it) } }

    /** Moves styles to the IDs widgets were given when restored from a backup. */
    fun remap(oldIds: IntArray, newIds: IntArray) {
        val styles = oldIds.map { get(it) }
        prefs.edit {
            oldIds.forEach { remove(it) }
            newIds.zip(styles).forEach { (id, style) -> put(id, style) }
        }
    }

    private fun prefix(widgetId: Int) = if (widgetId == DEFAULT) "default_" else "widget_${widgetId}_"

    private fun read(p: String): WidgetStyle? {
        if (!prefs.contains(p + TOP)) return null
        val d = WidgetStyle()
        return WidgetStyle(
            topColor = prefs.getInt(p + TOP, d.topColor),
            bottomColor = prefs.getInt(p + BOTTOM, d.bottomColor),
            opacity = prefs.getInt(p + OPACITY, d.opacity),
            textColor = prefs.getInt(p + TEXT, d.textColor),
            textSize = prefs.getString(p + SIZE, null)
                .let { name -> TextSize.entries.find { it.name == name } } ?: d.textSize,
            showBorder = prefs.getBoolean(p + BORDER, d.showBorder),
            borderColor = prefs.getInt(p + BORDER_COLOR, d.borderColor),
        )
    }

    private fun SharedPreferences.Editor.put(widgetId: Int, style: WidgetStyle) {
        val p = prefix(widgetId)
        putInt(p + TOP, style.topColor)
        putInt(p + BOTTOM, style.bottomColor)
        putInt(p + OPACITY, style.opacity)
        putInt(p + TEXT, style.textColor)
        putString(p + SIZE, style.textSize.name)
        putBoolean(p + BORDER, style.showBorder)
        putInt(p + BORDER_COLOR, style.borderColor)
    }

    private fun SharedPreferences.Editor.remove(widgetId: Int) =
        KEYS.forEach { remove(prefix(widgetId) + it) }

    companion object {
        const val DEFAULT = AppWidgetManager.INVALID_APPWIDGET_ID

        private const val TOP = "top"
        private const val BOTTOM = "bottom"
        private const val OPACITY = "opacity"
        private const val TEXT = "text"
        private const val SIZE = "text_size"
        private const val BORDER = "border"
        private const val BORDER_COLOR = "border_color"
        private val KEYS = listOf(TOP, BOTTOM, OPACITY, TEXT, SIZE, BORDER, BORDER_COLOR)
    }
}
