package com.Jester3141.timetilnextalarm

import android.util.SizeF
import android.widget.FrameLayout
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

/** The time shown in the original app's previews. */
private val SAMPLE = Countdown(12, 32)

/** The real widget with a sample time. */
@Composable
fun WidgetPreview(
    style: WidgetStyle,
    modifier: Modifier = Modifier,
    size: DpSize = DpSize(120.dp, 76.dp),
) {
    AndroidView(
        factory = { FrameLayout(it) },
        update = { frame ->
            val views = WidgetRenderer(frame.context)
                .render(style, SAMPLE, SizeF(size.width.value, size.height.value))
            frame.removeAllViews()
            frame.addView(views.apply(frame.context, frame))
        },
        // The control around it describes what it is for.
        modifier = modifier.size(size).clearAndSetSemantics {},
    )
}
