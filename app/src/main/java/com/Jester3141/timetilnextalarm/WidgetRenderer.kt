package com.Jester3141.timetilnextalarm

import android.app.PendingIntent
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.util.SizeF
import android.util.TypedValue
import android.widget.RemoteViews
import androidx.core.graphics.createBitmap
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

private const val CORNER_DP = 16f
private const val BORDER_DP = 2.5f
private const val PADDING_DP = 6f

/** Large widgets get a scaled-up background, because it is sent to the launcher every minute. */
private const val MAX_BITMAP_PIXELS = 300_000f

/** What happens when each part of the widget is tapped. */
class WidgetActions(val label: PendingIntent, val time: PendingIntent)

/** Draws the widget. The app's previews use it too, so they always match. */
class WidgetRenderer(private val context: Context) {

    private val density = context.resources.displayMetrics.density

    /**
     * A null [countdown] means no alarm is set. [isReminder] means it is for a calendar reminder.
     * [size] is in dp.
     */
    fun render(
        style: WidgetStyle,
        countdown: Countdown?,
        size: SizeF,
        actions: WidgetActions? = null,
        isReminder: Boolean = false,
    ): RemoteViews {
        val res = context.resources
        val label = res.getString(
            when {
                countdown == null -> R.string.next_alarm
                isReminder -> R.string.calendar_reminder_in
                else -> R.string.next_alarm_in
            },
        )
        val line1 = countdown?.let { res.getQuantityString(R.plurals.hours, it.hours, it.hours) }
            ?: res.getString(R.string.no_alarm_line_1)
        val line2 = countdown?.let { res.getQuantityString(R.plurals.minutes, it.minutes, it.minutes) }
            ?: res.getString(R.string.no_alarm_line_2)

        val width = size.width * density
        val height = size.height * density
        val padding = PADDING_DP * density
        val labelSize = min(
            (height * 0.12f).coerceIn(9f * density, 18f * density),
            fitWidth(listOf(label), width - 2 * padding),
        )
        val timeSize = fitText(
            // Including the longest usual text keeps the size steady as the numbers change.
            lines = listOf(line1, line2, res.getQuantityString(R.plurals.minutes, 88, 88)),
            width = width - 4 * padding,
            height = height - labelSize * 1.2f - 2 * padding,
        ) * style.textSize.scale

        return RemoteViews(context.packageName, R.layout.widget).apply {
            setImageViewBitmap(R.id.widget_background, background(style, width, height))

            setTextViewText(R.id.widget_label, label)
            setTextColor(R.id.widget_label, style.textColor)
            setTextViewTextSize(R.id.widget_label, TypedValue.COMPLEX_UNIT_PX, labelSize)
            // The padding also makes the label easier to tap.
            val inset = padding.roundToInt()
            setViewPadding(R.id.widget_label, inset, inset, inset, 0)
            setViewPadding(R.id.widget_time, inset, 0, inset, inset)
            setContentDescription(R.id.widget_label, res.getString(R.string.widget_label_action, label))
            setContentDescription(
                R.id.widget_time,
                res.getString(R.string.widget_time_action, line1, line2),
            )

            for ((id, text) in listOf(R.id.widget_line_1 to line1, R.id.widget_line_2 to line2)) {
                setTextViewText(id, text)
                setTextColor(id, style.textColor)
                setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_PX, timeSize)
            }

            actions?.let {
                setOnClickPendingIntent(R.id.widget_label, it.label)
                setOnClickPendingIntent(R.id.widget_time, it.time)
            }
        }
    }

    /** The largest text size, in pixels, at which two lines fit. */
    private fun fitText(lines: List<String>, width: Float, height: Float): Float {
        val lineHeight = Paint().apply { textSize = 100f }.fontMetrics.let { it.descent - it.ascent }
        return min(fitWidth(lines, width), 100f * height / (2 * lineHeight)).coerceAtLeast(1f)
    }

    /** The largest text size, in pixels, at which each line fits the width. */
    private fun fitWidth(lines: List<String>, width: Float): Float {
        val paint = Paint().apply { textSize = 100f }
        return (100f * width / lines.maxOf { paint.measureText(it) }).coerceAtLeast(1f)
    }

    private fun background(style: WidgetStyle, width: Float, height: Float): Bitmap {
        val scale = min(1f, sqrt(MAX_BITMAP_PIXELS / (width * height)))
        val w = (width * scale).coerceAtLeast(1f)
        val h = (height * scale).coerceAtLeast(1f)
        val bitmap = createBitmap(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1))
        val canvas = Canvas(bitmap)
        val radius = CORNER_DP * density * scale
        val stroke = if (style.showBorder) BORDER_DP * density * scale else 0f

        val fill = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h, style.topColor, style.bottomColor, Shader.TileMode.CLAMP,
            )
            alpha = style.opacity * 255 / 100
        }
        // Stops at the middle of the border, so no fill shows outside it.
        val edge = stroke / 2
        canvas.drawRoundRect(edge, edge, w - edge, h - edge, radius - edge, radius - edge, fill)

        if (style.showBorder) {
            val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.STROKE
                strokeWidth = stroke
                color = style.borderColor
            }
            canvas.drawRoundRect(edge, edge, w - edge, h - edge, radius - edge, radius - edge, border)
        }
        return bitmap
    }
}
