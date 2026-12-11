// SettingsScreen.kt - settings home: theme, dock apps, hidden apps, widget (add/change/remove), usage limit,
// timer presets, app blocker, setup, uninstall protection (docs/ui/L09).

package dev.local.focuslauncher.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.launcherColors
import dev.local.focuslauncher.ui.theme.styleOf

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,   // route name of the sub-screen
    onPickWidget: () -> Unit = {},    // Change 2: opens the system widget picker (add / change)
    onRemoveWidget: () -> Unit = {},  // Change 2: removes the placed widget
) {
    val settings by viewModel.settings.collectAsState()
    val colors = launcherColors()

    SettingsScaffold(title = "Settings", onBack = onBack) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            SectionLabel("APPEARANCE")
            SettingsCard {
                MenuRow("Theme", value = listOf("AMOLED", "Dark", "Light")[settings.themeIndex]) {
                    onOpen("theme")
                }
                MenuRow("Style", value = styleOf(settings.styleIndex).label) {
                    onOpen("style")
                }
            }

            SectionLabel("HOME")
            SettingsCard {
                MenuRow("Choose the 4 home apps", value = settings.dockApps.size.toString() + " / 4") {
                    onOpen("dock")
                }
                MenuRow("Hide apps from search", value = settings.hiddenApps.size.toString()) {
                    onOpen("hidden")
                }
            }

            // Change 2: the widget can be added, changed or removed here (also the reliable route
            // when the widget swallows the long-press on Tab 1)
            SectionLabel("WIDGET")
            SettingsCard {
                if (settings.widgetId > 0) {
                    MenuRow("Change widget", onClick = onPickWidget)
                    MenuRow("Remove widget", onClick = onRemoveWidget)
                } else {
                    MenuRow("Add widget", onClick = onPickWidget)
                }
            }

            SectionLabel("USAGE LIMIT")
            SettingsCard {
                MenuRow("Usage limit", value = if (settings.limitEnabled) "On" else "Off") {
                    onOpen("limit")
                }
            }

            SectionLabel("FOCUS TIMER")
            SettingsCard {
                MenuRow("Presets", value = settings.timerPresets.joinToString(" / ") { "$it min" }) {
                    onOpen("presets")
                }
            }

            SectionLabel("SETUP")
            SettingsCard {
                MenuRow("Setup guide", value = "Permissions") { onOpen("setup") }
            }

            SectionLabel("APP BLOCKER")
            SettingsCard {
                MenuRow(
                    "App blocker",
                    value = if (settings.blockerEnabled) "On" else "Off",
                ) { onOpen("blocker") }
                MenuRow("Uninstall protection", value = "Device admin") { onOpen("admin") }
            }

            Spacer(Modifier.height(32.dp))
            Text("FocusLauncher", style = AppType.sectionLabel.styledFont(), color = colors.textFaint, modifier = Modifier.padding(bottom = 32.dp))
        }
    }
}
