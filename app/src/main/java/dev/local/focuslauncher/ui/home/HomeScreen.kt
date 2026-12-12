// HomeScreen.kt - Tab 1: large thin clock + date, screen-time pill, widget area
// (block message during a block / hosted widget / nothing when none is placed), bottom dock
// with 4 apps (docs/ui/L01, docs/UI.md).

package dev.local.focuslauncher.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.ui.common.AnimatedPopup
import dev.local.focuslauncher.ui.common.GreyscaleIcon
import androidx.compose.foundation.layout.heightIn
import dev.local.focuslauncher.ui.theme.pick
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.stylePanel
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.buttonLabel
import dev.local.focuslauncher.ui.theme.IconMode
import dev.local.focuslauncher.ui.theme.launcherColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenApp: (String) -> Unit,
    onOpenSettings: () -> Unit = {},
    onPickWidget: () -> Unit = {},
    onRemoveWidget: () -> Unit = {},
    screenTime: ScreenTimeViewModel? = null,
    modifier: Modifier = Modifier,
) {
    val colors = launcherColors()
    val now by viewModel.now.collectAsState()
    val dockApps by viewModel.dockApps.collectAsState()
    val context = LocalContext.current

    val timeText = now.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
    val dateText = now.format(java.time.format.DateTimeFormatter.ofPattern("EEE, MMM d"))

    // Screen-time pop-up state lives here so the pop-up can cover the WHOLE screen
    // (it used to sit inside the clock row and squeezed the clock to one letter per line).
    val st = screenTime
    val stUsage = st?.usage?.collectAsState()?.value
    val stHasPerm = st?.hasPermission?.collectAsState()?.value
    var showBreakdown by remember { mutableStateOf(false) }
    // Change 2: long-press menu on the widget (Change / Remove / Cancel). Never during a block.
    var showWidgetMenu by remember { mutableStateOf(false) }
    val blockActive = dev.local.focuslauncher.blocker.BlockState.isActive.collectAsState().value

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(horizontal = 24.dp)
                // Long-press on an empty part opens Settings (Phase 4.1)
                .combinedClickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                    onLongClick = onOpenSettings,
                ),
        ) {
            Spacer(Modifier.height(48.dp))

            // Screen-time pill on its own row, top right (Phase 6): tap opens the breakdown
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Box(
                    modifier = Modifier.pressable{
                            st?.refresh()
                            showBreakdown = true
                        }
                        // Minimal: typographic-only pill — plain text, no fill, no border
                        .background(
                            if (LocalStyle.current.panelFilled) colors.panel else Color.Transparent,
                            RoundedCornerShape(16.dp),
                        )
                        .border(
                            if (LocalStyle.current.panelFilled) colors.borderWidth else 0.dp,
                            colors.hairline,
                            RoundedCornerShape(16.dp),
                        )
                        .heightIn(min = pick(0.dp, 48.dp))
                        .padding(horizontal = 16.dp, vertical = pick(10.dp, 12.dp)),
                ) {
                    Text(
                        if (!LocalStyle.current.panelFilled) {
                            if (stHasPerm == false) buttonLabel("SET UP")
                            else "Screen time " + dev.local.focuslauncher.data.usage.UsageRepository.format(stUsage?.totalMs ?: 0)
                        } else when {
                            stHasPerm == false -> "SET UP"
                            else -> "SCREEN TIME\n" + dev.local.focuslauncher.data.usage.UsageRepository.format(stUsage?.totalMs ?: 0)
                        },
                        style = if (!LocalStyle.current.panelFilled) {
                            AppType.sectionLabel.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.W400, letterSpacing = 0.sp, fontSize = 13.sp).styledFont()
                        } else AppType.sectionLabel.styledFont(),
                        color = if (stHasPerm == false) colors.textSecondary else colors.textMain,
                        textAlign = androidx.compose.ui.text.style.TextAlign.End,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Clock + date: full width, always ONE line each (never wraps)
            Text(
                timeText,
                style = LocalStyle.current.clock.copy(fontFeatureSettings = "tnum"),
                color = colors.textMain,
                maxLines = 1,
                softWrap = false,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                dateText,
                style = AppType.date.styledFont(),
                color = colors.textSecondary,
                maxLines = 1,
                softWrap = false,
            )

            Spacer(Modifier.height(32.dp))

            // Widget area: during a block it becomes the custom message (docs/ui/L07);
            // otherwise the hosted widget (Phase 12), or empty when none is placed
            val blockMessage = dev.local.focuslauncher.blocker.BlockState.message
                .collectAsState().value
            Box(Modifier.weight(1f)) {
                val context2 = LocalContext.current
                if (blockActive) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.Center),
                    ) {
                        if (LocalStyle.current.bracketed) {
                            Text("[locked]", style = AppType.body.styledFont(), color = colors.textSecondary)
                        } else {
                            Image(
                                painter = androidx.compose.ui.res.painterResource(dev.local.focuslauncher.R.drawable.ic_lock_outline),
                                contentDescription = null,
                                modifier = Modifier.height(24.dp),
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            blockMessage,
                            style = AppType.blockMessage.styledFont(),
                            color = colors.textMain,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                } else {
                    val widgetId = dev.local.focuslauncher.widget.rememberWidgetId()
                    // null = nothing placed, or its app is gone (then the dead id is cleared below)
                    val hostView = remember(widgetId) {
                        if (widgetId > 0) {
                            dev.local.focuslauncher.widget.WidgetHostManager.createView(context2, widgetId)
                        } else null
                    }
                    if (widgetId > 0 && hostView == null) {
                        // Change 2: the widget can no longer be loaded (app uninstalled): drop the dead id
                        LaunchedEffect(widgetId) {
                            dev.local.focuslauncher.widget.WidgetHostManager.removeDead(context2, widgetId)
                        }
                    }
                    if (hostView != null) {
                        androidx.compose.ui.viewinterop.AndroidView(
                            factory = {
                                // Android widget views swallow touches, so this long-press only works on
                                // parts of the widget that do not handle touches themselves; Settings
                                // -> Widget is the reliable route.
                                hostView.apply {
                                    isLongClickable = true
                                    setOnLongClickListener { showWidgetMenu = true; true }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.Center),
                        )
                    }
                }
            }

            // Dock: one rounded panel, exactly 4 greyscale icons, evenly spaced, no labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
                    // Minimal: open panel — no fill, hairline border only
                    .stylePanel(
                        colors,
                        shape = RoundedCornerShape(LocalStyle.current.dockCorner),
                        fill = if (LocalStyle.current.panelFilled) colors.panel else colors.background,
                        line = colors.hairline,
                        outlined = false,
                    )
                    .padding(vertical = 16.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (LocalStyle.current.iconMode == IconMode.TEXT) {
                    // Equal-width slots (weight 1f each): the fourth name can no longer be
                    // squeezed off the panel; each name auto-shrinks to fit its slot instead
                    // of being clipped (bug fix: "Aegis AR" read "Aegis A").
                    dockApps.forEachIndexed { index, app ->
                        val slotStyle = LocalStyle.current.listText
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .pressable{ onOpenApp(app.packageName) }
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                (if (LocalStyle.current.bracketed && index == 0) "> " else "") + app.label,
                                style = slotStyle,
                                color = colors.textMain,
                                maxLines = 1,
                                softWrap = false,
                                autoSize = TextAutoSize.StepBased(
                                    minFontSize = 9.sp,
                                    maxFontSize = slotStyle.fontSize,
                                    stepSize = 1.sp,
                                ),
                            )
                        }
                    }
                } else {
                    for (app in dockApps) {
                        Box(
                            modifier = Modifier.pressable{ onOpenApp(app.packageName) },
                            contentAlignment = Alignment.Center,
                        ) {
                            GreyscaleIcon(drawable = app.icon, size = 48.dp)
                        }
                    }
                }
            }
        }

        // Widget menu (Change / Remove / Cancel); a block hides it at once
        AnimatedPopup(visible = showWidgetMenu && !blockActive) { rise ->
            WidgetMenu(
                onChange = { showWidgetMenu = false; onPickWidget() },
                onRemove = { showWidgetMenu = false; onRemoveWidget() },
                onCancel = { showWidgetMenu = false },
                rise = rise,
            )
        }

        // Pop-up drawn LAST, over the whole home screen (dim + centred panel)
        AnimatedPopup(visible = showBreakdown && st != null) { rise ->
            if (st != null) ScreenTimeBreakdown(st, onDismiss = { showBreakdown = false }, rise = rise)
        }
    }
}
