// LimitScreen.kt - settings sub-screen 8.6: usage limit on/off + the 3 pop-up time
// choices (minutes, 1-120).

package dev.local.focuslauncher.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.launcherColors

@Composable
fun LimitScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val settings by vm.settings.collectAsState()
    val colors = launcherColors()

    SettingsScaffold(title = "Usage limit", onBack = onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Usage limit", style = AppType.body.styledFont(), color = colors.textMain, modifier = Modifier.weight(1f))
                Switch(
                    checked = settings.limitEnabled,
                    onCheckedChange = { vm.setLimitEnabled(it) },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = colors.buttonFill,
                        checkedThumbColor = colors.buttonText,
                        uncheckedTrackColor = colors.panel,
                        uncheckedThumbColor = colors.textFaint,
                        uncheckedBorderColor = colors.hairline,
                    ),
                )
            }
            SectionLabel("POP-UP TIME CHOICES")
            SettingsCard {
                for (i in 0 until 3) {
                    MinutesRow(
                        label = "Choice ${i + 1}",
                        minutes = settings.limitMinutes.getOrElse(i) { listOf(5, 15, 30)[i] },
                        onChange = { m ->
                            val cur = settings.limitMinutes.toMutableList()
                            while (cur.size < 3) cur.add(30)
                            cur[i] = m
                            vm.setLimitMinutes(cur)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MinutesRow(label: String, minutes: Int, onChange: (Int) -> Unit) {
    val colors = launcherColors()
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = AppType.body.styledFont(), color = colors.textMain, modifier = Modifier.weight(1f).padding(16.dp))
        StepperValue(
            value = minutes,
            onMinus = { if (minutes > 1) onChange(minutes - 1) },
            onPlus = { if (minutes < 120) onChange(minutes + 1) },
        )
    }
}
