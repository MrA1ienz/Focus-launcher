// TimeLimitPopup.kt - "How much time do you want to use this?" pop-up with the 3 configured
// time choices; blocked apps show the remaining cooldown instead (docs/ui/L03, L04).

package dev.local.focuslauncher.ui.search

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.ui.common.plainClickable
import androidx.compose.foundation.layout.heightIn
import dev.local.focuslauncher.ui.theme.pick
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.LauncherColors
import dev.local.focuslauncher.ui.theme.stylePanel
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.launcherColors
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.buttonLabel

/** L03: pick one of the three settings times before the app opens. */
@Composable
fun TimeLimitPopup(appName: String, choices: List<Int>, onPick: (Int) -> Unit, onDismiss: () -> Unit, rise: Modifier = Modifier) {
    val colors = launcherColors()
    PopDim(onDismiss, rise) {
        Text(appName, style = LocalStyle.current.title, color = colors.textMain)
        Spacer(Modifier.height(8.dp))
        Text("How much time do you want to use this?", style = AppType.body.styledFont(), color = colors.textSecondary)
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (m in choices) {
                Box(
                    Modifier.pressable{ onPick(m) }
                        .weight(1f)
                        .stylePanel(colors, shape = RoundedCornerShape(colors.buttonCorner), fill = colors.panel, line = colors.hairline)
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(if (LocalStyle.current.bracketed && m == choices.first()) "> $m min" else "$m min", style = AppType.body.styledFont(), color = colors.textMain)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier.pressable(onClick = onDismiss).fillMaxWidth().heightIn(min = pick(0.dp, 48.dp)).padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(buttonLabel("Cancel"), style = AppType.body.styledFont(), color = colors.textSecondary)
        }
    }
}

/** L04: the app is cooling down and refuses to open. */
@Composable
fun CooldownPopup(appName: String, minutesLeft: Int, onDismiss: () -> Unit, rise: Modifier = Modifier) {
    val colors = launcherColors()
    PopDim(onDismiss, rise) {
        Text(appName, style = LocalStyle.current.title, color = colors.textMain)
        Spacer(Modifier.height(8.dp))
        // Wording + bold, never red (docs/UI.md)
        Text(
            "Blocked for " + if (minutesLeft >= 1) "$minutesLeft more minutes" else "less than a minute",
            style = AppType.body.styledFont(),
            color = colors.textMain,
        )
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier.pressable(onClick = onDismiss).fillMaxWidth().heightIn(min = pick(0.dp, 48.dp)).padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(buttonLabel("OK"), style = AppType.body.styledFont(), color = colors.textMain)
        }
    }
}

@Composable
private fun PopDim(onDismiss: () -> Unit, rise: Modifier, content: @Composable () -> Unit) {
    val colors = launcherColors()
    Box(
        Modifier
            .fillMaxSize()
            .plainClickable(onClick = onDismiss)
            .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = rise
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .stylePanel(colors, shape = RoundedCornerShape(LocalStyle.current.popupCorner), fill = colors.raised, outlined = true)
                .clickable(enabled = false) {}
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) { content() }
    }
}
