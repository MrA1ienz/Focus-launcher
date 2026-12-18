// LimitScreen.kt - settings sub-screen 8.6: usage limit on/off + the 3 pop-up time
// choices (minutes, 1-120). FEATURE 1B: below them the separate "Wait after limit"
// cooldown setting - 2/5/10 plus custom times (1-120, whole minutes, added with a
// number input, removed with a long-press). Default wait: 5 min.

package dev.local.focuslauncher.ui.settings

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.blocker.LimitRules
import dev.local.focuslauncher.ui.common.plainClickable
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.stylePanel
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.launcherColors
import dev.local.focuslauncher.ui.theme.styleRowLine
import dev.local.focuslauncher.ui.theme.buttonLabel

private val FIXED_WAIT_CHOICES = listOf(2, 5, 10)

@Composable
fun LimitScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val settings by vm.settings.collectAsState()
    val colors = launcherColors()
    var adding by remember { mutableStateOf(false) }

    SettingsScaffold(title = "Usage limit", onBack = onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Usage limit", style = AppType.body.styledFont(), color = colors.textMain, modifier = Modifier.weight(1f))
                StyleToggle(
                    checked = settings.limitEnabled,
                    onCheckedChange = { vm.setLimitEnabled(it) },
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
            // FEATURE 1B: the cooldown is its own setting, separate from the limit
            SectionLabel("WAIT AFTER LIMIT")
            SettingsCard {
                for (m in FIXED_WAIT_CHOICES) {
                    WaitChoiceRow(minutes = m, selected = settings.waitMinutes == m, custom = false,
                        onPick = { vm.setWaitMinutes(m) }, onRemove = {})
                }
                for (m in settings.waitCustom) {
                    WaitChoiceRow(minutes = m, selected = settings.waitMinutes == m, custom = true,
                        onPick = { vm.setWaitMinutes(m) }, onRemove = { vm.removeWaitCustom(m) })
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.pressable(onClick = { adding = true })
                        .fillMaxWidth()
                        .styleRowLine(colors)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                ) {
                    Text("Add custom time", style = AppType.body.styledFont(), color = colors.textSecondary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("+", style = AppType.body.styledFont(), color = colors.textMain)
                }
            }
        }
    }

    if (adding) {
        AddWaitDialog(
            onAdd = { m ->
                vm.addWaitCustom(m)
                vm.setWaitMinutes(m)
                adding = false
            },
            onDismiss = { adding = false },
        )
    }
}

/** One wait choice: tap to select, long-press removes a CUSTOM one (fixed 2/5/10 stay). */
@Composable
private fun WaitChoiceRow(minutes: Int, selected: Boolean, custom: Boolean, onPick: () -> Unit, onRemove: () -> Unit) {
    val colors = launcherColors()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .then(
                if (custom) Modifier.combinedClickable(onClick = onPick, onLongClick = onRemove)
                else Modifier.pressable(onClick = onPick)
            )
            .fillMaxWidth()
            .styleRowLine(colors)
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Text("$minutes min", style = AppType.body.styledFont(), color = colors.textMain, modifier = Modifier.weight(1f))
        if (custom && !selected) {
            Text("long-press to remove", style = AppType.body.styledFont(), color = colors.textFaint, modifier = Modifier.padding(end = 8.dp))
        }
        if (selected) {
            Text("✓", style = AppType.body.styledFont(), color = colors.textMain)
        }
    }
}

/** "+" dialog: whole minutes 1-120, validated before saving. */
@Composable
private fun AddWaitDialog(onAdd: (Int) -> Unit, onDismiss: () -> Unit) {
    val colors = launcherColors()
    var raw by remember { mutableStateOf("") }
    val parsed = LimitRules.parseWaitMinutes(raw)

    Box(
        Modifier.fillMaxSize()
            .plainClickable(onClick = onDismiss)
            .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.fillMaxWidth()
                .padding(horizontal = 24.dp)
                .stylePanel(colors, shape = RoundedCornerShape(LocalStyle.current.popupCorner), fill = colors.raised, outlined = true)
                .padding(24.dp),
        ) {
            Text("Custom wait time", style = LocalStyle.current.title, color = colors.textMain)
            Spacer(Modifier.height(8.dp))
            Text("Minutes to wait after the limit (1-120).", style = AppType.body.styledFont(), color = colors.textSecondary)
            Spacer(Modifier.height(16.dp))
            BasicTextField(
                value = raw,
                onValueChange = { raw = it.filter { c -> c.isDigit() }.take(3) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = AppType.body.styledFont().copy(color = colors.textMain),
                cursorBrush = SolidColor(colors.textMain),
                modifier = Modifier.fillMaxWidth()
                    .stylePanel(colors, shape = RoundedCornerShape(colors.cardCorner), fill = colors.panel, outlined = true)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                decorationBox = { inner ->
                    if (raw.isEmpty()) {
                        Text("Minutes", style = AppType.body.styledFont(), color = colors.textFaint)
                    }
                    inner()
                },
            )
            if (raw.isNotEmpty() && parsed == null) {
                Spacer(Modifier.height(8.dp))
                Text("Whole minutes from 1 to 120.", style = AppType.body.styledFont(), color = colors.textSecondary)
            }
            Spacer(Modifier.height(24.dp))
            // Save only with valid input; both rows are at least 48 dp tall
            Box(
                Modifier.pressable(enabled = parsed != null, onClick = { parsed?.let(onAdd) })
                    .fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(buttonLabel("Save"), style = AppType.body.styledFont(),
                    color = if (parsed != null) colors.textMain else colors.textFaint)
            }
            Box(
                Modifier.pressable(onClick = onDismiss)
                    .fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(buttonLabel("Cancel"), style = AppType.body.styledFont(), color = colors.textSecondary)
            }
        }
    }
}

@Composable
private fun MinutesRow(label: String, minutes: Int, onChange: (Int) -> Unit) {
    val colors = launcherColors()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        // The stepper sat flush against the card edge, so "min" was clipped at the right
        // (worse at font scale 1.3): the row now has the same 16 dp inset as the label.
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    ) {
        Text(
            label, style = AppType.body.styledFont(), color = colors.textMain,
            modifier = Modifier.weight(1f),
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        StepperValue(
            value = minutes,
            onMinus = { if (minutes > 1) onChange(minutes - 1) },
            onPlus = { if (minutes < 120) onChange(minutes + 1) },
        )
    }
}
