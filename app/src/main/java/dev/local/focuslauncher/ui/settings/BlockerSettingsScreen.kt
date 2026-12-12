// BlockerSettingsScreen.kt - app blocker settings: on/off, start/end time (12 h max), custom message.
// The on/off switch is disabled while a block is running (checked via BlockState, Phase 9).

package dev.local.focuslauncher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.blocker.BlockState
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.LauncherColors
import dev.local.focuslauncher.ui.theme.stylePanel
import dev.local.focuslauncher.ui.theme.buttonCorner
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.buttonLabel
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.launcherColors

@Composable
fun BlockerScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val settings by vm.settings.collectAsState()
    val colors = launcherColors()
    val blockActive = BlockState.isActive.collectAsState().value

    var enabled by remember(settings.blockerEnabled) { mutableStateOf(settings.blockerEnabled) }
    var start by remember(settings.blockerStartMin) { mutableStateOf(settings.blockerStartMin) }
    var end by remember(settings.blockerEndMin) { mutableStateOf(settings.blockerEndMin) }
    var message by remember(settings.blockerMessage) { mutableStateOf(settings.blockerMessage) }

    val duration = ((end - start) % (24 * 60)).let { if (it <= 0) it + 24 * 60 else it }
    // review fix 5: Save is disabled while the window is over 12 h (or 0 min = 24 h wrap)
    val valid = duration <= 12 * 60 && duration > 0 && message.isNotBlank()

    SettingsScaffold(title = "App blocker", onBack = onBack) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Block every day", style = AppType.body.styledFont(), color = colors.textMain, modifier = Modifier.weight(1f))
                StyleToggle(
                    checked = enabled,
                    // SPEC: cannot switch off while a block is running. Turning ON needs a valid
                    // window (<= 12 h, non-blank message); turning OFF is always allowed then.
                    enabled = !blockActive && (enabled || valid),
                    onCheckedChange = { target ->
                        if (target && !valid) {
                            // invalid on-screen window is never saved by the toggle
                        } else {
                            enabled = target
                            // review fix 4: save first, then schedule (no race with DataStore).
                            if (target) vm.saveBlockerAndSchedule(true, start, end, message)
                            else vm.disableBlockerAndSchedule()
                        }
                    },
                )
            }
            if (blockActive) {
                Text(
                    "Locked while a block is running.",
                    style = AppType.sectionLabel.styledFont(),
                    color = colors.textSecondary,
                )
            }

            if (!valid && !blockActive) {
                Text(
                    "Fix the window first",
                    style = AppType.sectionLabel.styledFont(),
                    color = colors.textFaint,
                )
            }

            SettingsCard {
                // review fix 5: the steppers only change the on-screen values;
                // nothing is saved or re-scheduled until the owner taps Save.
                TimeRow("Start", start) { start = it }
                TimeRow("End", end) { end = it }
            }
            Text(
                "Window: ${duration / 60} h ${duration % 60} min (max 12 h)",
                style = AppType.sectionLabel.styledFont(),
                color = if (duration <= 12 * 60) colors.textSecondary else colors.textMain,
            )

            SettingsCard {
                Column(Modifier.padding(16.dp)) {
                    Text("BLOCK MESSAGE", style = AppType.sectionLabel.styledFont(), color = colors.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    BasicTextField(
                        value = message,
                        onValueChange = { message = it },
                        textStyle = AppType.body.styledFont().copy(color = colors.textMain),
                        modifier = Modifier
                            .fillMaxWidth()
                            .stylePanel(colors, shape = RoundedCornerShape(if (LocalStyle.current.panelFilled) 8.dp else 0.dp), fill = colors.background, line = colors.hairline, outlined = true)
                            .padding(12.dp),
                    )
                }
            }

            // Save message only through the button so typing is not saved on each key
            Box(
                Modifier.pressable(enabled = valid){
                        // review fix 4: save first, then schedule (no race with DataStore)
                        vm.saveBlockerAndSchedule(enabled, start, end, message)
                    }
                    .fillMaxWidth()
                    .stylePanel(colors, shape = RoundedCornerShape(buttonCorner(colors)), fill = if (valid) colors.buttonFill else colors.panel, line = colors.hairline)
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    buttonLabel("Save"),
                    style = AppType.body.styledFont(),
                    color = if (valid) colors.buttonText else colors.textFaint,
                )
            }
        }
    }
}

/** One start/end row with hour/minute steppers (12 h max window enforced on save). */
@Composable
private fun TimeRow(label: String, minutes: Int, onChange: (Int) -> Unit) {
    val colors = launcherColors()
    val h = minutes / 60
    val m = minutes % 60
    // 16 dp all round so the label does not sit against the card's top border, and the
    // label is left-aligned with the steppers below it (bug fix, layout only — the values
    // and the wrap-around behaviour are unchanged).
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(label, style = AppType.body.styledFont(), color = colors.textMain)
        Row(verticalAlignment = Alignment.CenterVertically) {
            StepperValue(
                value = h,
                unit = "h",
                onMinus = { onChange(((minutes - 60) + 24 * 60) % (24 * 60)) },
                onPlus = { onChange((minutes + 60) % (24 * 60)) },
            )
            StepperValue(
                value = m,
                onMinus = { onChange((minutes - 5 + 24 * 60) % (24 * 60)) },
                onPlus = { onChange((minutes + 5) % (24 * 60)) },
            )
        }
    }
}
