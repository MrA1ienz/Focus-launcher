// TimerScreen.kt - Tab 3 focus timer: thin 3dp ring, presets (30/45 by default), Start;
// while running: Pause/Resume + Stop side by side; while the end alert plays: only Stop.
// Never locks anything (docs/ui/L05, L06).

package dev.local.focuslauncher.ui.timer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.text.TextAutoSize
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.service.FocusTimer
import dev.local.focuslauncher.service.FocusTimerService
import dev.local.focuslauncher.service.TimerMode
import dev.local.focuslauncher.service.timerModeOf
import dev.local.focuslauncher.ui.theme.pick
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.LauncherColors
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.launcherColors
import dev.local.focuslauncher.ui.theme.buttonCorner
import dev.local.focuslauncher.ui.theme.styleButtonHeight
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.buttonLabel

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
    val alerting by FocusTimer.isAlerting.collectAsState()
    val mode = timerModeOf(running, alerting)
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
        Text("Focus", style = LocalStyle.current.title, color = colors.textMain)
        Spacer(Modifier.height(48.dp))

        // Ring (Classic/Polished) or thin progress line (Minimal/Mono)
        if (LocalStyle.current.timerRing) {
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
                TimerDigits(
                    text = remaining?.let { FocusTimerService.format(it) }
                        ?: if (mode == TimerMode.ALERTING) "Done" else "Ready",
                    colors = colors,
                )
            }
        } else if (LocalStyle.current.bracketed) {
            // Mono: digits, then a text progress bar [####----------------] (20 cells, elapsed).
            val cells = 20
            val elapsed = if (remaining != null && total > 0) {
                (1f - (remaining!! / total.toFloat())).coerceIn(0f, 1f)
            } else 0f
            val filled = kotlin.math.round(elapsed * cells).toInt().coerceIn(0, cells)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TimerDigits(
                    text = remaining?.let { FocusTimerService.format(it) }
                        ?: if (mode == TimerMode.ALERTING) "Done" else "Ready",
                    colors = colors,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "[" + "#".repeat(filled) + "-".repeat(cells - filled) + "]",
                    style = AppType.body.styledFont(),
                    color = colors.textMain,
                    maxLines = 1,
                )
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height(2.dp).background(colors.hairline)) {
                    if (remaining != null && total > 0) {
                        val progress = (remaining!! / total.toFloat()).coerceIn(0f, 1f)
                        Box(
                            Modifier.fillMaxWidth(progress).height(2.dp).background(colors.textMain)
                                .align(Alignment.CenterStart),
                        )
                    }
                }
                Spacer(Modifier.height(pick(20.dp, 24.dp)))
                TimerDigits(
                    text = remaining?.let { FocusTimerService.format(it) }
                        ?: if (mode == TimerMode.ALERTING) "Done" else "Ready",
                    colors = colors,
                )
            }
        }

        Spacer(Modifier.height(48.dp))

        if (mode == TimerMode.IDLE) {
            // Idle: preset chips + Start (docs/ui/L05)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (m in presets) {
                    Box(
                        Modifier.pressable{ viewModel.select(m) }
                            .background(colors.panel, RoundedCornerShape(50))
                            .border(colors.borderWidth, colors.hairline, RoundedCornerShape(50))
                            .padding(horizontal = pick(20.dp, 24.dp), vertical = 12.dp),
                    ) {
                        Text(
                            if (LocalStyle.current.bracketed) "[ $m ]" else "$m",
                            style = AppType.body.styledFont(),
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
            // Running: Pause/Resume + Stop replace presets and Start (docs/ui/L06). Stop is a clear
            // secondary button; it ends the timer completely (also while paused, and while the end
            // alert is playing, when it is the only button). No confirm dialog.
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                if (mode == TimerMode.RUNNING) {
                    PrimaryButton(
                        label = if (paused) "Resume" else "Pause",
                        enabled = true,
                        colors = colors,
                        modifier = Modifier.weight(1f),
                    ) {
                        if (paused) FocusTimerService.resume(context) else FocusTimerService.pause(context)
                    }
                }
                SecondaryButton(
                    label = "Stop",
                    colors = colors,
                    modifier = Modifier.weight(1f),
                ) { FocusTimerService.stop(context) }
            }
        }
        Spacer(Modifier.height(48.dp))
    }
}

@Composable
private fun PrimaryButton(
    label: String,
    enabled: Boolean,
    colors: LauncherColors,
    modifier: Modifier = Modifier.fillMaxWidth(),
    onClick: () -> Unit,
) {
    Box(
        modifier
            .pressable(enabled = enabled, onClick = onClick)
            .background(if (enabled) colors.buttonFill else colors.panel, RoundedCornerShape(buttonCorner(colors)))
            .border(colors.borderWidth, colors.hairline, RoundedCornerShape(buttonCorner(colors)))
            .styleButtonHeight()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(buttonLabel(label), style = AppType.body.styledFont(), color = if (enabled) colors.buttonText else colors.textFaint)
    }
}

/**
 * Timer digits: the style's timer size when it fits, shrunk step by step when needed so the
 * digits always fit the available width — never clipped, never wrapped, in every style and
 * font scale (bug fix: the seconds used to be cut off at the right edge).
 */
@Composable
private fun TimerDigits(text: String, colors: LauncherColors, modifier: Modifier = Modifier) {
    val style = LocalStyle.current.timer.copy(fontFeatureSettings = "tnum")
    Text(
        text = text,
        style = style,
        color = colors.textMain,
        modifier = modifier,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        autoSize = TextAutoSize.StepBased(
            minFontSize = 24.sp,
            maxFontSize = style.fontSize,
            stepSize = 2.sp,
        ),
    )
}

/** Panel-coloured button with a hairline border and main-colour text (Stop). Same height as PrimaryButton. */
@Composable
private fun SecondaryButton(label: String, colors: LauncherColors, modifier: Modifier = Modifier, onClick: () -> Unit) {    Box(
        modifier
            .pressable(onClick = onClick)
            .background(colors.panel, RoundedCornerShape(buttonCorner(colors)))
            .border(colors.borderWidth, colors.textSecondary, RoundedCornerShape(buttonCorner(colors)))
            .styleButtonHeight()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(buttonLabel(label), style = AppType.body.styledFont(), color = colors.textMain)
    }
}
