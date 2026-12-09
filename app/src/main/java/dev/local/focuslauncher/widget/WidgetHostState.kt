// WidgetHostState.kt - Phase 12: the currently picked widget id as a Compose state.

package dev.local.focuslauncher.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import dev.local.focuslauncher.data.settings.SettingsRepository

@Composable
fun rememberWidgetId(): Int {
    val context = LocalContext.current
    val id by produceState(initialValue = 0) {
        SettingsRepository(context.applicationContext).settings.collect { value = it.widgetId }
    }
    return id
}
