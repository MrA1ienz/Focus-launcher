// HiddenAppsScreen.kt - settings sub-screen 4.5: hide apps from search, toggle per app.

package dev.local.focuslauncher.ui.settings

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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.data.apps.AppRepository
import dev.local.focuslauncher.ui.common.GreyscaleIcon
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.IconMode
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.launcherColors

@Composable
fun HiddenAppsScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val settings by vm.settings.collectAsState()
    val colors = launcherColors()
    val context = LocalContext.current
    val apps = remember { AppRepository.loadLaunchableApps(context) }

    SettingsScaffold(title = "Hidden apps", onBack = onBack) {
        Column {
            Text(
                "Hidden apps never appear in search.",
                style = AppType.sectionLabel.styledFont(),
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(apps, key = { it.packageName }) { app ->
                    val hidden = settings.hiddenApps.contains(app.packageName)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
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
                        Switch(
                            checked = hidden,
                            onCheckedChange = { vm.toggleHidden(app.packageName, it) },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = colors.buttonFill,
                                checkedThumbColor = colors.buttonText,
                                uncheckedTrackColor = colors.panel,
                                uncheckedThumbColor = colors.textFaint,
                                uncheckedBorderColor = colors.hairline,
                            ),
                        )
                    }
                }
            }
        }
    }
}
