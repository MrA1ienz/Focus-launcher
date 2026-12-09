// TimerScreen.kt - Tab 3 focus timer: thin 3dp ring, presets (30/45 by default), Start;
// while running: Pause / Close. Never locks anything (docs/ui/L05, L06).

package dev.local.focuslauncher.ui.timer

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.service.FocusTimer
import dev.local.focuslauncher.service.FocusTimerService
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.LauncherColors
import dev.local.focuslauncher.ui.theme.launcherColors

@Composable
fun TimerScreen(
    viewModel: TimerViewModel,
    modifier: Modifier = Modifier,
) {
    val colors = launcherColors()
    val context = LocalContext.current
    val remaining by FocusTimer.remainingSec.collectAsState()
    val total by FocusTimer.totalSec.collectAsState()
    val running by FocusTimer.isRunning.collectAsState()
    val paused by FocusTimer.isPaused.collectAsState()
    val presets by viewModel.presets.collectAsState()
    val selected by viewModel.selected.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(96.dp))
        Text("Focus", style = AppType.screenTitle, color = colors.textMain)
        Spacer(Modifier.height(48.dp))

        // Ring: 3dp thin circle, track = hairline, progress = main text colour
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(280.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 3.dp.toPx()
                val inset = stroke / 2 + 2.dp.toPx()
                drawCircle(
                    color = colors.hairline, style = Stroke(stroke), center = center,
                    radius = size.minDimension / 2 - inset,
                )
                if (remaining != null && total > 0) {
                    val progress = (remaining!! / total.toFloat()).coerceIn(0f, 1f)
                    drawArc(
                        color = colors.textMain,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(stroke, cap = StrokeCap.Round),
                        topLeft = Offset(inset, inset),
                        size = Size(size.minDimension - 2 * inset, size.minDimension - 2 * inset),
                    )
                }
            }
            Text(
                text = remaining?.let { FocusTimerService.format(it) } ?: "Ready",
                style = AppType.timer.copy(fontFeatureSettings = "tnum"),
                color = colors.textMain,
            )
        }

        Spacer(Modifier.height(48.dp))

        if (!running) {
            // Idle: preset chips + Start (docs/ui/L05)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (m in presets) {
                    Box(
                        Modifier
                            .background(colors.panel, RoundedCornerShape(50))
                            .border(1.dp, colors.hairline, RoundedCornerShape(50))
                            .clickable { viewModel.select(m) }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                    ) {
                        Text(
                            "$m",
                            style = AppType.body,
                            color = if (selected == m) colors.textMain else colors.textSecondary,
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                label = "Start",
                enabled = selected > 0 && selected in presets,
                colors = colors,
            ) {
                viewModel.startSelected(context)
            }
        } else {
            // Running: Pause / Close replace presets and Start (docs/ui/L06)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PrimaryButton(
                    label = if (paused) "Resume" else "Pause",
                    enabled = true,
                    colors = colors,
                ) {
                    if (paused) FocusTimerService.resume(context) else FocusTimerService.pause(context)
                }
                Box(
                    Modifier
                        .background(colors.panel, RoundedCornerShape(colors.buttonCorner))
                        .border(1.dp, colors.hairline, RoundedCornerShape(colors.buttonCorner))
                        .clickable { FocusTimerService.close(context) }
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                ) {
                    Text("Close", style = AppType.body, color = colors.textMain)
                }
            }
        }
        Spacer(Modifier.height(48.dp))
    }
}

@Composable
private fun PrimaryButton(label: String, enabled: Boolean, colors: LauncherColors, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(if (enabled) colors.buttonFill else colors.panel, RoundedCornerShape(colors.buttonCorner))
            .border(1.dp, colors.hairline, RoundedCornerShape(colors.buttonCorner))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = AppType.body, color = if (enabled) colors.buttonText else colors.textFaint)
    }
}
