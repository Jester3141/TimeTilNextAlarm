package com.Jester3141.timetilnextalarm

import android.appwidget.AppWidgetManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri

private data class MainState(
    val widgets: List<Pair<Int, WidgetStyle>> = emptyList(),
    val defaultStyle: WidgetStyle = WidgetStyle(),
    val needsAccess: Boolean = false,
    val canPin: Boolean = false,
)

/** Lists the widgets and explains how to use them. */
class MainActivity : ComponentActivity() {

    private var state by mutableStateOf(MainState())

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                MainScreen(
                    state = state,
                    onAddWidget = ::pinWidget,
                    onRequestAccess = ::openAccessSettings,
                    onEdit = { startActivity(StyleActivity.intent(this, it)) },
                )
            }
        }
    }

    // Also runs after the system's add-widget dialog closes.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) refresh()
    }

    override fun onResume() {
        super.onResume()
        refresh()
        WidgetUpdater(this).updateAll()
    }

    private fun refresh() {
        val updater = WidgetUpdater(this)
        val styles = StyleStore(this)
        state = MainState(
            widgets = updater.widgetIds().map { it to styles[it] },
            defaultStyle = styles[StyleStore.DEFAULT],
            needsAccess = !updater.canUpdateEveryMinute(),
            canPin = AppWidgetManager.getInstance(this)?.isRequestPinAppWidgetSupported == true,
        )
    }

    private fun pinWidget() {
        AppWidgetManager.getInstance(this)
            .requestPinAppWidget(ComponentName(this, AlarmWidgetProvider::class.java), null, null)
    }

    private fun openAccessSettings() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val app = "package:$packageName".toUri()
        try {
            startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, app))
        } catch (_: ActivityNotFoundException) {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreen(
    state: MainState,
    onAddWidget: () -> Unit,
    onRequestAccess: () -> Unit,
    onEdit: (Int) -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
    ) { insets ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(insets),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(16.dp),
            ) {
                Text(stringResource(R.string.intro), style = MaterialTheme.typography.bodyLarge)

                if (state.needsAccess) AccessCard(onRequestAccess)

                if (state.canPin) {
                    Button(onClick = onAddWidget, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.add_widget))
                    }
                } else {
                    Text(stringResource(R.string.add_widget_manually))
                }
                Text(
                    stringResource(R.string.lock_screen_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Heading(stringResource(R.string.your_widgets))
                if (state.widgets.isEmpty()) {
                    Text(stringResource(R.string.no_widgets))
                } else {
                    Text(stringResource(R.string.tap_time))
                    Text(stringResource(R.string.tap_label))
                }
                state.widgets.forEachIndexed { index, (id, style) ->
                    StyleCard(
                        title = stringResource(R.string.widget_number, index + 1),
                        hint = stringResource(R.string.tap_to_change),
                        style = style,
                        onClick = { onEdit(id) },
                    )
                }

                Heading(stringResource(R.string.new_widgets))
                StyleCard(
                    title = stringResource(R.string.new_widgets_hint),
                    hint = stringResource(R.string.tap_to_change),
                    style = state.defaultStyle,
                    onClick = { onEdit(StyleStore.DEFAULT) },
                )
            }
        }
    }
}

@Composable
fun Heading(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
    )
}

@Composable
private fun AccessCard(onRequestAccess: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        ) {
            Text(stringResource(R.string.access_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.access_body))
            Button(onClick = onRequestAccess, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(R.string.access_button))
            }
        }
    }
}

@Composable
private fun StyleCard(title: String, hint: String, style: WidgetStyle, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .padding(16.dp),
        ) {
            WidgetPreview(style)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
