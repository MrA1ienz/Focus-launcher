// PresetsScreen.kt - settings sub-screen 5.4: timer presets add / edit / remove (settings only).

package dev.local.focuslauncher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.LauncherColors
import dev.local.focuslauncher.ui.theme.stylePanel
import dev.local.focuslauncher.ui.theme.buttonCorner
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.buttonLabel
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.launcherColors

@Composable
fun PresetsScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val settings by vm.settings.collectAsState()
    val colors = launcherColors()

    SettingsScaffold(title = "Timer presets", onBack = onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SettingsCard {
                for ((i, m) in settings.timerPresets.withIndex()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Preset ${i + 1}", style = AppType.body.styledFont(), color = colors.textMain, modifier = Modifier.weight(1f).padding(16.dp))
                        StepperValue(
                            value = m,
                            onMinus = {
                                if (m > 1) vm.setTimerPresets(settings.timerPresets.toMutableList().also { it[i] = m - 1 })
                            },
                            onPlus = {
                                if (m < 180) vm.setTimerPresets(settings.timerPresets.toMutableList().also { it[i] = m + 1 })
                            },
                        )
                        Box(
                            Modifier.pressable{
                                    vm.setTimerPresets(settings.timerPresets - m)
                                }
                                .padding(16.dp),
                        ) { Text("✕", style = AppType.body.styledFont(), color = colors.textMain) }
                    }
                }
            }
            // Add preset (max 6)
            if (settings.timerPresets.size < 6) {
                Box(
                    Modifier.pressable{ vm.setTimerPresets(settings.timerPresets + 30) }
                        .fillMaxWidth()
                        .stylePanel(colors, shape = RoundedCornerShape(buttonCorner(colors)), fill = colors.panel, line = colors.hairline)
                        .padding(16.dp),
                ) {
                    Text(buttonLabel("Add preset"), style = AppType.body.styledFont(), color = colors.textMain, modifier = Modifier.align(Alignment.Center))
                }
            }
        }
    }
}
