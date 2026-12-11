// ThemeScreen.kt - settings sub-screen 4.3: theme picker AMOLED (default) / Dark / Light.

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
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.styleRowLine
import dev.local.focuslauncher.ui.theme.launcherColors

/** 4.3 Theme picker: AMOLED (default) / Dark / Light. */
@Composable
fun ThemeScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val settings by vm.settings.collectAsState()
    val colors = launcherColors()
    val names = listOf("AMOLED", "Dark", "Light")
    SettingsScaffold(title = "Theme", onBack = onBack) {
        SettingsCard {
            for ((i, name) in names.withIndex()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.pressable{ vm.setTheme(i) }
                        .fillMaxWidth()
                        .styleRowLine(colors)
                        .padding(16.dp),
                ) {
                    Text(name, style = AppType.body.styledFont(), color = colors.textMain, modifier = Modifier.weight(1f))
                    if (settings.themeIndex == i) {
                        Text("✓", style = AppType.body.styledFont(), color = colors.textMain)
                    }
                }
            }
        }
    }
}
