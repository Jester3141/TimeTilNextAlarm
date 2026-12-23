package com.Jester3141.timetilnextalarm

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** Edits the style of one widget, or of new widgets if no widget is given. Changes apply at once. */
class StyleActivity : ComponentActivity() {

    private lateinit var styles: StyleStore
    private var widgetId = StyleStore.DEFAULT
    private var style by mutableStateOf(WidgetStyle())

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, StyleStore.DEFAULT)
        // Launchers discard a new widget unless its setup screen reports success.
        setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))

        styles = StyleStore(this)
        style = styles[widgetId]
        setContent {
            // Waits for a pause, so that dragging a slider doesn't flood the launcher.
            LaunchedEffect(style) {
                delay(250)
                save()
            }
            AppTheme {
                StyleScreen(
                    isDefault = widgetId == StyleStore.DEFAULT,
                    style = style,
                    onChange = { style = it },
                    onDone = ::finish,
                )
            }
        }
    }

    // The same widget may have been edited from its label while this was in the background.
    override fun onResume() {
        super.onResume()
        style = styles[widgetId]
    }

    override fun onPause() {
        super.onPause()
        save()
    }

    private fun save() {
        if (styles[widgetId] == style) return
        styles[widgetId] = style
        if (widgetId != StyleStore.DEFAULT) WidgetUpdater(this).updateAll()
    }

    companion object {
        fun intent(context: Context, widgetId: Int): Intent =
            Intent(context, StyleActivity::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
    }
}

/** The color being edited in the picker. */
private enum class ColorTarget(val title: Int) {
    TOP(R.string.top_color), BOTTOM(R.string.bottom_color),
    TEXT(R.string.text_color), BORDER(R.string.border_color);

    fun get(style: WidgetStyle) = when (this) {
        TOP -> style.topColor
        BOTTOM -> style.bottomColor
        TEXT -> style.textColor
        BORDER -> style.borderColor
    }

    fun set(style: WidgetStyle, color: Int) = when (this) {
        TOP -> style.copy(topColor = color)
        BOTTOM -> style.copy(bottomColor = color)
        TEXT -> style.copy(textColor = color)
        BORDER -> style.copy(borderColor = color)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StyleScreen(
    isDefault: Boolean,
    style: WidgetStyle,
    onChange: (WidgetStyle) -> Unit,
    onDone: () -> Unit,
) {
    var editing by rememberSaveable { mutableStateOf<ColorTarget?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(if (isDefault) R.string.edit_default else R.string.edit_widget))
                },
                actions = { TextButton(onClick = onDone) { Text(stringResource(R.string.done)) } },
            )
        },
    ) { insets ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().padding(insets),
        ) {
            // Stays in view while the options scroll. The backdrop makes transparency visible.
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(16.dp),
            ) {
                WidgetPreview(style, size = DpSize(190.dp, 110.dp))
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                Heading(stringResource(R.string.section_text))
                ColorRow(ColorTarget.TEXT, style) { editing = it }
                TextSizeRow(style.textSize) { onChange(style.copy(textSize = it)) }

                Heading(stringResource(R.string.section_presets))
                Presets(style, onChange)

                Heading(stringResource(R.string.section_custom))
                ColorRow(ColorTarget.TOP, style) { editing = it }
                ColorRow(ColorTarget.BOTTOM, style) { editing = it }
                val opacity = stringResource(R.string.opacity, style.opacity)
                Text(opacity)
                Slider(
                    value = style.opacity.toFloat(),
                    onValueChange = { onChange(style.copy(opacity = it.roundToInt())) },
                    valueRange = 0f..100f,
                    modifier = Modifier.semantics { contentDescription = opacity },
                )

                Heading(stringResource(R.string.section_border))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(style.showBorder, role = Role.Switch) {
                            onChange(style.copy(showBorder = it))
                        }
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.show_border), Modifier.weight(1f))
                    Switch(checked = style.showBorder, onCheckedChange = null)
                }
                if (style.showBorder) ColorRow(ColorTarget.BORDER, style) { editing = it }
            }
        }
    }

    editing?.let { target ->
        ColorPickerDialog(
            title = stringResource(target.title),
            initial = target.get(style),
            onPick = {
                onChange(target.set(style, it))
                editing = null
            },
            onDismiss = { editing = null },
        )
    }
}

@Composable
private fun ColorRow(target: ColorTarget, style: WidgetStyle, onEdit: (ColorTarget) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) { onEdit(target) }
            .heightIn(min = 48.dp),
    ) {
        Text(stringResource(target.title), Modifier.weight(1f))
        Box(
            Modifier
                .size(36.dp)
                .background(Color(target.get(style)), CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
        )
    }
}

@Composable
private fun TextSizeRow(selected: TextSize, onSelect: (TextSize) -> Unit) {
    val labels = listOf(R.string.size_small, R.string.size_medium, R.string.size_large)
    Text(stringResource(R.string.text_size))
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        TextSize.entries.forEachIndexed { index, size ->
            SegmentedButton(
                selected = size == selected,
                onClick = { onSelect(size) },
                shape = SegmentedButtonDefaults.itemShape(index, TextSize.entries.size),
            ) {
                Text(stringResource(labels[index]))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Presets(style: WidgetStyle, onChange: (WidgetStyle) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().selectableGroup(),
    ) {
        Preset.entries.forEach { preset ->
            val selected = style.topColor == preset.top && style.bottomColor == preset.bottom
            val presetStyle = style.copy(topColor = preset.top, bottomColor = preset.bottom)
            val name = stringResource(preset.label)
            val shape = RoundedCornerShape(20.dp)
            Box(
                Modifier
                    .border(
                        if (selected) BorderStroke(4.dp, MaterialTheme.colorScheme.primary)
                        else BorderStroke(4.dp, Color.Transparent),
                        shape,
                    )
                    .selectable(selected, role = Role.RadioButton) { onChange(presetStyle) }
                    .semantics { contentDescription = name }
                    .padding(6.dp),
            ) {
                WidgetPreview(presetStyle)
            }
        }
    }
}
