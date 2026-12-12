// ScreenTimeBreakdown.kt - pop-up shown when the screen-time pill is tapped:
// today's per-app use, descending, like the iPhone breakdown (docs/ui/L08).

package dev.local.focuslauncher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.ui.common.plainClickable
import dev.local.focuslauncher.data.usage.UsageRepository
import dev.local.focuslauncher.ui.theme.pick
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.LauncherColors
import dev.local.focuslauncher.ui.theme.stylePanel
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.launcherColors
import dev.local.focuslauncher.ui.theme.buttonCorner
import dev.local.focuslauncher.ui.theme.styleRowLine
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.buttonLabel

@Composable
fun ScreenTimeBreakdown(viewModel: ScreenTimeViewModel, onDismiss: () -> Unit, rise: Modifier = Modifier) {
    val colors = launcherColors()
    val labels by viewModel.labels.collectAsState()
    val total by viewModel.usage.collectAsState()
    val hasPerm by viewModel.hasPermission.collectAsState()

    // 88% black dim (hides the clock and date behind) behind the raised panel (docs/UI.md recurring parts)
    Box(
        Modifier
            .fillMaxSize()
            .plainClickable(onClick = onDismiss)
            .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.88f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = rise
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                // opaque in every style (open styles have no panel fill of their own)
                .background(colors.raised, RoundedCornerShape(LocalStyle.current.popupCorner))
                .stylePanel(colors, shape = RoundedCornerShape(LocalStyle.current.popupCorner), fill = colors.raised, outlined = true)
                .padding(24.dp),
        ) {
            Text("Screen time today", style = LocalStyle.current.title, color = colors.textMain)
            Spacer(Modifier.height(8.dp))
            Text(
                UsageRepository.format(total.totalMs),
                // was Thin + grey and nearly invisible on the raised panel
                style = AppType.thinTotal.styledFont().copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Light, fontSize = 28.sp),
                color = colors.textMain,
            )
            Spacer(Modifier.height(16.dp))

            if (!hasPerm) {
                Text("Usage access is not granted yet.", style = AppType.body.styledFont(), color = colors.textMain)
                Spacer(Modifier.height(16.dp))
                Box(
                    Modifier.pressable{ viewModel.openUsageAccessSettings() }
                        .background(colors.buttonFill, RoundedCornerShape(buttonCorner(colors)))
                        .padding(horizontal = pick(20.dp, 24.dp), vertical = 12.dp),
                ) {
                    Text(buttonLabel("Open Usage access settings"), style = AppType.body.styledFont(), color = colors.buttonText)
                }
            } else {
                Column(Modifier.height(320.dp).verticalScroll(rememberScrollState())) {
                    for ((pkg, ms) in viewModel.breakdown()) {
                        Row(Modifier.fillMaxWidth().rowDivider(colors.hairline).padding(vertical = pick(10.dp, 12.dp))) {
                            Text(
                                labels[pkg] ?: pkg,
                                style = AppType.body.styledFont(),
                                color = colors.textMain,
                                maxLines = 1,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                UsageRepository.format(ms),
                                style = AppType.body.styledFont(),
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Tap anywhere to close",
                style = AppType.sectionLabel.styledFont(),
                color = colors.textFaint,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

/** A 1dp line under a row, the same in every style (the breakdown always needs row dividers). */
private fun Modifier.rowDivider(color: androidx.compose.ui.graphics.Color): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    drawLine(color, Offset(0f, size.height - stroke / 2), Offset(size.width, size.height - stroke / 2), strokeWidth = stroke)
}
