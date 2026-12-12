// SettingsUi.kt - shared settings scaffolding: screen frame with title/back, menu row, section label.

package dev.local.focuslauncher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.styleRowLine
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.stylePanel
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.LauncherColors
import dev.local.focuslauncher.ui.theme.launcherColors

/** Back arrow glyph (thin outline, no icon library). */
@Composable
fun BackGlyph(colors: LauncherColors) {
    Text(if (LocalStyle.current.bracketed) "<-" else "←", style = LocalStyle.current.title, color = colors.textMain)
}

/** Settings sub-screen frame: title row with back button. */
@Composable
fun SettingsScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    val colors = launcherColors()
    Column(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(64.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.pressable(onClick = onBack)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                contentAlignment = Alignment.CenterStart,
            ) { BackGlyph(colors) }
            Text(title, style = LocalStyle.current.title, color = colors.textMain, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(24.dp))
        content()
    }
}

/** One tappable menu row inside a panel card. */
@Composable
fun MenuRow(label: String, value: String? = null, onClick: () -> Unit) {
    val colors = launcherColors()
    val dotted = LocalStyle.current.bracketed
    // Mono: one row style for all settings — dotted leader, no box. A long label + value
    // pair gets its own layout (value on a second line) so it fits 360 dp even at font
    // scale 1.3 instead of wrapping mid-word into the row edge.
    val stacked = dotted && value != null && label.length + value.length > 24
    if (stacked) {
        Column(
            modifier = Modifier.pressable(onClick = onClick)
                .fillMaxWidth()
                .styleRowLine(colors)
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Text(label, style = AppType.body.styledFont(), color = colors.textMain)
            Spacer(Modifier.height(4.dp))
            Text(value, style = AppType.body.styledFont(), color = colors.textSecondary)
        }
        Spacer(Modifier.height(8.dp)) // gap between Mono rows
        return
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.pressable(onClick = onClick)
            .fillMaxWidth()
            .styleRowLine(colors)
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Text(
            label, style = AppType.body.styledFont(), color = colors.textMain,
            modifier = if (dotted) Modifier else Modifier.weight(1f),
        )
        if (dotted) {
            // Mono settings rows: dotted leader between label and value (or to the row end
            // when there is no value, so every Mono row looks the same).
            Box(
                Modifier.weight(1f)
                    .height(24.dp)
                    .padding(horizontal = 8.dp)
                    .drawBehind {
                        var x = 2.dp.toPx()
                        while (x < size.width) {
                            drawCircle(colors.textFaint, radius = 1.dp.toPx(), center = Offset(x, size.height / 2))
                            x += 8.dp.toPx()
                        }
                    },
            )
            if (value != null) {
                Text(value, style = AppType.body.styledFont(), color = colors.textSecondary)
            }
        } else if (value != null) {
            Text(value, style = AppType.body.styledFont(), color = colors.textSecondary)
        }
    }
    if (dotted) Spacer(Modifier.height(8.dp)) // gap between Mono rows
}

/** Panel card holding grouped rows, separated by hairlines. Mono: no box — its rows are dotted-leader lines, so the card draws nothing. */
@Composable
fun SettingsCard(content: @Composable () -> Unit) {
    val colors = launcherColors()
    Column(
        Modifier
            .fillMaxWidth()
            .then(
                if (LocalStyle.current.bracketed) Modifier
                else Modifier.stylePanel(colors, shape = RoundedCornerShape(colors.cardCorner), fill = colors.panel, outlined = true),
            ),
    ) { content() }
}

/** Uppercase section label. */
@Composable
fun SectionLabel(text: String) {
    val colors = launcherColors()
    val st = LocalStyle.current
    val label = when {
        st.bracketed -> "-- " + text.lowercase().replaceFirstChar { it.uppercase() } + " --"
        !st.panelFilled -> text.lowercase().replaceFirstChar { it.uppercase() }
        else -> text.uppercase()
    }
    val style = when {
        st.bracketed -> AppType.sectionLabel.styledFont()
        !st.panelFilled -> AppType.sectionLabel.copy(fontWeight = FontWeight.W400, letterSpacing = 0.sp, fontSize = 13.sp).styledFont()
        else -> AppType.sectionLabel
    }
    Text(label, style = style, color = colors.textSecondary)
    Spacer(Modifier.height(8.dp))
}

/** Compact - / value / + stepper in monochrome (moved here from SubScreens.kt; used by LimitScreen, PresetsScreen, BlockerSettingsScreen). */
@Composable
fun StepperValue(value: Int, onMinus: () -> Unit, onPlus: () -> Unit, unit: String = "min") {
    val colors = launcherColors()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.pressable(onClick = onMinus)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) { Text("−", style = AppType.body.styledFont(), color = colors.textMain) }
        Text(
            "$value",
            style = AppType.body.styledFont(),
            color = colors.textMain,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Box(
            Modifier.pressable(onClick = onPlus)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) { Text("+", style = AppType.body.styledFont(), color = colors.textMain) }
        Text(" $unit", style = AppType.body.styledFont(), color = colors.textSecondary)
    }
}

/** On/off control: a Switch in filled/Minimal styles, `[ on ]` / `[ off ]` text in Mono. Same callback. */
@Composable
fun StyleToggle(checked: Boolean, enabled: Boolean = true, onCheckedChange: (Boolean) -> Unit) {
    val colors = launcherColors()
    if (LocalStyle.current.bracketed) {
        Box(
            Modifier.pressable(enabled = enabled) { onCheckedChange(!checked) }
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (checked) "[ on ]" else "[ off ]",
                style = AppType.body.styledFont(),
                color = if (enabled) colors.textMain else colors.textFaint,
            )
        }
    } else {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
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
