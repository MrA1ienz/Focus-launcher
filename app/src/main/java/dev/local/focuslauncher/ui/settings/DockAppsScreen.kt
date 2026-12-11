// DockAppsScreen.kt - settings sub-screen 4.4: choose the 4 Tab 1 apps
// (docs/ui/L11): tap to select, tap again to deselect.

package dev.local.focuslauncher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.data.apps.AppInfo
import dev.local.focuslauncher.data.apps.AppRepository
import dev.local.focuslauncher.ui.common.GreyscaleIcon
import androidx.compose.foundation.layout.heightIn
import dev.local.focuslauncher.ui.theme.pick
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.stylePanel
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.IconMode
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.LauncherColors
import dev.local.focuslauncher.ui.theme.launcherColors

@Composable
fun DockAppsScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val settings by vm.settings.collectAsState()
    val colors = launcherColors()
    val context = LocalContext.current
    val apps = remember { AppRepository.loadLaunchableApps(context) }
    var selected by remember(settings.dockApps) { mutableStateOf(settings.dockApps) }

    SettingsScaffold(title = "Home apps", onBack = onBack) {
        Column {
            Text(
                "Pick exactly 4. Selected: ${selected.size} / 4",
                style = AppType.sectionLabel.styledFont(),
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(16.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(apps, key = { it.packageName }) { app ->
                    AppSelectRow(
                        app = app,
                        checked = selected.contains(app.packageName),
                        colors = colors,
                        onToggle = {
                            selected = if (selected.contains(app.packageName))
                                selected - app.packageName
                            else if (selected.size < 4) selected + app.packageName
                            else selected
                            if (selected.size == 4) vm.setDockApps(selected)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppSelectRow(
    app: AppInfo,
    checked: Boolean,
    colors: LauncherColors,
    onToggle: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.pressable(onClick = onToggle)
            .fillMaxWidth()
            .stylePanel(colors, shape = RoundedCornerShape(colors.cardCorner), fill = colors.panel, line = colors.hairline, outlined = true)
            .heightIn(min = pick(0.dp, 48.dp))
            .padding(horizontal = 16.dp, vertical = pick(10.dp, 12.dp)),
    ) {
        if (LocalStyle.current.iconMode != IconMode.TEXT) {
            GreyscaleIcon(app.icon, 48.dp)
        }
        Text(
            app.label,
            style = AppType.body.styledFont(),
            color = colors.textMain,
            modifier = Modifier
                .weight(1f)
                .padding(start = if (LocalStyle.current.iconMode == IconMode.TEXT) 0.dp else 16.dp),
        )
        if (checked) Text("✓", style = AppType.body.styledFont(), color = colors.textMain)
    }
}
