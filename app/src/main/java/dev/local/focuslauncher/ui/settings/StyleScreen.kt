// StyleScreen.kt - settings sub-screen: the look presets (only "Old" exists for now).

package dev.local.focuslauncher.ui.settings

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.ui.theme.pick
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.Style
import dev.local.focuslauncher.ui.theme.launcherColors
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.styleRowLine
import dev.local.focuslauncher.ui.theme.styleOf

/** The style picker: one row per [Style] entry, tick on the current one. */
@Composable
fun StyleScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val settings by vm.settings.collectAsState()
    val colors = launcherColors()
    val current = styleOf(settings.styleIndex)
    SettingsScaffold(title = "Style", onBack = onBack) {
        SettingsCard {
            for (style in Style.entries) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.pressable { vm.setStyle(style.ordinal) }
                        .fillMaxWidth()
                        .styleRowLine(colors)
                        .padding(16.dp),
                ) {
                    Text(style.label, style = pick(AppType.body, AppType.screenTitle).styledFont(), color = colors.textMain, modifier = Modifier.weight(1f))
                    if (current == style) {
                        Text("✓", style = AppType.body.styledFont(), color = colors.textMain)
                    }
                }
            }
        }
    }
}
