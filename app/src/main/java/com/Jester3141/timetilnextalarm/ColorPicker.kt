package com.Jester3141.timetilnextalarm

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import android.graphics.Color as AndroidColor

private fun hsv(hue: Float, saturation: Float, value: Float) =
    AndroidColor.HSVToColor(floatArrayOf(hue, saturation, value))

private fun toHex(color: Int) = "%06X".format(color and 0xFFFFFF)

private val HUES = (0..360 step 60).map { Color(hsv(it.toFloat(), 1f, 1f)) }

/** Picks an opaque color by saturation and brightness, hue, or hex code. */
@Composable
fun ColorPickerDialog(title: String, initial: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    val start = rememberSaveable { FloatArray(3).also { AndroidColor.colorToHSV(initial, it) } }
    var hue by rememberSaveable { mutableFloatStateOf(start[0]) }
    var saturation by rememberSaveable { mutableFloatStateOf(start[1]) }
    var value by rememberSaveable { mutableFloatStateOf(start[2]) }
    var hex by rememberSaveable { mutableStateOf(toHex(initial)) }

    // The hex text is what gets saved. HSV can't represent every color exactly.
    val color = hex.takeIf { it.length == 6 }?.toIntOrNull(16)?.let { it or 0xFF000000.toInt() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                SaturationValueBox(hue, saturation, value) { s, v ->
                    saturation = s
                    value = v
                    hex = toHex(hsv(hue, s, v))
                }
                val hueLabel = stringResource(R.string.hue)
                Column {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.horizontalGradient(HUES)),
                    )
                    Slider(
                        value = hue,
                        onValueChange = {
                            hue = it
                            hex = toHex(hsv(it, saturation, value))
                        },
                        valueRange = 0f..360f,
                        modifier = Modifier.semantics { contentDescription = hueLabel },
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(color?.let { Color(it) } ?: Color.Transparent),
                    )
                    OutlinedTextField(
                        value = hex,
                        onValueChange = { text ->
                            hex = text.filter { it in '0'..'9' || it.uppercaseChar() in 'A'..'F' }
                                .take(6).uppercase()
                            if (hex.length == 6) {
                                val new = FloatArray(3)
                                AndroidColor.colorToHSV(hex.toInt(16) or 0xFF000000.toInt(), new)
                                // Grays have no hue, so keep the current one.
                                if (new[1] > 0f) hue = new[0]
                                saturation = new[1]
                                value = new[2]
                            }
                        },
                        label = { Text(stringResource(R.string.hex_color)) },
                        prefix = { Text("#") },
                        isError = color == null,
                        singleLine = true,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { color?.let(onPick) }, enabled = color != null) {
                Text(stringResource(R.string.done))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun SaturationValueBox(
    hue: Float,
    saturation: Float,
    value: Float,
    onChange: (saturation: Float, value: Float) -> Unit,
) {
    val currentOnChange by rememberUpdatedState(onChange)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                fun report(at: Offset) = currentOnChange(
                    (at.x / size.width).coerceIn(0f, 1f),
                    1f - (at.y / size.height).coerceIn(0f, 1f),
                )
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    report(down.position)
                    drag(down.id) {
                        it.consume()
                        report(it.position)
                    }
                }
            },
    ) {
        drawRect(Brush.horizontalGradient(listOf(Color.White, Color(hsv(hue, 1f, 1f)))))
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
        val center = Offset(saturation * size.width, (1f - value) * size.height)
        drawCircle(Color.Black, 11.dp.toPx(), center, style = Stroke(1.dp.toPx()))
        drawCircle(Color.White, 9.dp.toPx(), center, style = Stroke(3.dp.toPx()))
    }
}
