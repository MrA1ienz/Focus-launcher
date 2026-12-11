// WidgetMenu.kt - small pop-up opened by a long-press on the Tab 1 widget: Change / Remove / Cancel.
// Same dim + raised-panel look as the other pop-ups (docs/UI.md). Never shown during a block.

package dev.local.focuslauncher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.ui.common.plainClickable
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.LauncherColors
import dev.local.focuslauncher.ui.theme.stylePanel
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.launcherColors
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.buttonLabel

@Composable
fun WidgetMenu(onChange: () -> Unit, onRemove: () -> Unit, onCancel: () -> Unit, rise: Modifier = Modifier) {
    val colors = launcherColors()
    Box(
        Modifier
            .fillMaxSize()
            .plainClickable(onClick = onCancel)
            .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = rise
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .stylePanel(colors, shape = RoundedCornerShape(LocalStyle.current.popupCorner), fill = colors.raised, outlined = true)
                .clickable(enabled = false) {}
                .padding(vertical = 8.dp),
        ) {
            MenuItem("Change widget", colors.textMain, onChange)
            MenuItem("Remove widget", colors.textMain, onRemove)
            MenuItem("Cancel", colors.textSecondary, onCancel)
        }
    }
}

@Composable
private fun MenuItem(label: String, color: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Box(
        Modifier.pressable(onClick = onClick)
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        Text(buttonLabel(label), style = AppType.body.styledFont(), color = color)
    }
}
