// SubScreens.kt - settings sub-screens: Theme, Dock apps picker, Hidden apps,
// Usage limit, Timer presets. One job per composable, all monochrome per docs/UI.md.

package dev.local.focuslauncher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import dev.local.focuslauncher.data.apps.AppInfo
import dev.local.focuslauncher.data.apps.AppRepository
import dev.local.focuslauncher.ui.common.GreyscaleIcon
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.LauncherColors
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { vm.setTheme(i) }
                        .padding(16.dp),
                ) {
                    Text(name, style = AppType.body, color = colors.textMain, modifier = Modifier.weight(1f))
                    if (settings.themeIndex == i) {
                        Text("✓", style = AppType.body, color = colors.textMain)
                    }
                }
            }
        }
    }
}

/** 4.4 Choose the 4 Tab 1 apps (docs/ui/L11): tap to select, tap again to deselect. */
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
                style = AppType.sectionLabel,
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
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.panel, RoundedCornerShape(colors.cardCorner))
            .border(1.dp, colors.hairline, RoundedCornerShape(colors.cardCorner))
            .clickable(onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        GreyscaleIcon(app.icon, 48.dp)
        Text(
            app.label,
            style = AppType.body,
            color = colors.textMain,
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp),
        )
        if (checked) Text("✓", style = AppType.body, color = colors.textMain)
    }
}

/** 4.5 Hide apps from search: toggle per app. */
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
                style = AppType.sectionLabel,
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
                        GreyscaleIcon(app.icon, 48.dp)
                        Text(
                            app.label,
                            style = AppType.body,
                            color = colors.textMain,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 16.dp),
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

/** 8.6 Usage limit settings: on/off + the 3 pop-up times (minutes, 1-120). */
@Composable
fun LimitScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val settings by vm.settings.collectAsState()
    val colors = launcherColors()

    SettingsScaffold(title = "Usage limit", onBack = onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Usage limit", style = AppType.body, color = colors.textMain, modifier = Modifier.weight(1f))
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
        Text(label, style = AppType.body, color = colors.textMain, modifier = Modifier.weight(1f).padding(16.dp))
        StepperValue(
            value = minutes,
            onMinus = { if (minutes > 1) onChange(minutes - 1) },
            onPlus = { if (minutes < 120) onChange(minutes + 1) },
        )
    }
}

/** Compact - / value / + stepper in monochrome. */
@Composable
fun StepperValue(value: Int, onMinus: () -> Unit, onPlus: () -> Unit) {
    val colors = launcherColors()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .clickable(onClick = onMinus)
                .padding(12.dp),
        ) { Text("−", style = AppType.body, color = colors.textMain) }
        Text(
            "$value",
            style = AppType.body,
            color = colors.textMain,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Box(
            Modifier
                .clickable(onClick = onPlus)
                .padding(12.dp),
        ) { Text("+", style = AppType.body, color = colors.textMain) }
        Text(" min", style = AppType.body, color = colors.textSecondary)
    }
}

/** 5.4 Timer presets: add / edit / remove, settings only. */
@Composable
fun PresetsScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val settings by vm.settings.collectAsState()
    val colors = launcherColors()

    SettingsScaffold(title = "Timer presets", onBack = onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SettingsCard {
                for ((i, m) in settings.timerPresets.withIndex()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Preset ${i + 1}", style = AppType.body, color = colors.textMain, modifier = Modifier.weight(1f).padding(16.dp))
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
                            Modifier
                                .clickable {
                                    vm.setTimerPresets(settings.timerPresets - m)
                                }
                                .padding(16.dp),
                        ) { Text("✕", style = AppType.body, color = colors.textMain) }
                    }
                }
            }
            // Add preset (max 6)
            if (settings.timerPresets.size < 6) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(colors.panel, RoundedCornerShape(colors.buttonCorner))
                        .border(1.dp, colors.hairline, RoundedCornerShape(colors.buttonCorner))
                        .clickable { vm.setTimerPresets(settings.timerPresets + 30) }
                        .padding(16.dp),
                ) {
                    Text("Add preset", style = AppType.body, color = colors.textMain, modifier = Modifier.align(Alignment.Center))
                }
            }
        }
    }
}
