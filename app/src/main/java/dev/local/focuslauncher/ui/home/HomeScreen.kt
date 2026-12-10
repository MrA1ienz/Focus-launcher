// HomeScreen.kt - Tab 1: large thin clock + date, screen-time pill, widget area
// (block message during a block / hosted widget / tap-to-add placeholder), bottom dock
// with 4 apps (docs/ui/L01, docs/UI.md).

package dev.local.focuslauncher.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.ui.common.GreyscaleIcon
import dev.local.focuslauncher.ui.common.PlaceholderBox
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.launcherColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenApp: (String) -> Unit,
    onOpenSettings: () -> Unit = {},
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

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(horizontal = 24.dp)
                // Long-press on an empty part opens Settings (Phase 4.1)
                .combinedClickable(onClick = {}, onLongClick = onOpenSettings),
        ) {
            Spacer(Modifier.height(48.dp))

            // Screen-time pill on its own row, top right (Phase 6): tap opens the breakdown
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Box(
                    modifier = Modifier
                        .background(colors.panel, RoundedCornerShape(16.dp))
                        .border(1.dp, colors.hairline, RoundedCornerShape(16.dp))
                        .clickable {
                            st?.refresh()
                            showBreakdown = true
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Text(
                        when {
                            stHasPerm == false -> "SET UP"
                            else -> "SCREEN TIME\n" + dev.local.focuslauncher.data.usage.UsageRepository.format(stUsage?.totalMs ?: 0)
                        },
                        style = AppType.sectionLabel,
                        color = if (stHasPerm == false) colors.textSecondary else colors.textMain,
                        textAlign = androidx.compose.ui.text.style.TextAlign.End,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Clock + date: full width, always ONE line each (never wraps)
            Text(
                timeText,
                style = AppType.clock.copy(fontFeatureSettings = "tnum"),
                color = colors.textMain,
                maxLines = 1,
                softWrap = false,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                dateText,
                style = AppType.date,
                color = colors.textSecondary,
                maxLines = 1,
                softWrap = false,
            )

            Spacer(Modifier.height(32.dp))

            // Widget area: during a block it becomes the custom message (docs/ui/L07);
            // otherwise the hosted widget (Phase 12) or a tap-to-add placeholder
            val blockActive = dev.local.focuslauncher.blocker.BlockState.isActive
                .collectAsState().value
            val blockMessage = dev.local.focuslauncher.blocker.BlockState.message
                .collectAsState().value
            Box(Modifier.weight(1f)) {
                val context2 = LocalContext.current
                if (blockActive) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.Center),
                    ) {
                        Image(
                            painter = androidx.compose.ui.res.painterResource(dev.local.focuslauncher.R.drawable.ic_lock_outline),
                            contentDescription = null,
                            modifier = Modifier.height(24.dp),
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            blockMessage,
                            style = AppType.blockMessage,
                            color = colors.textMain,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                } else {
                    val widgetId = dev.local.focuslauncher.widget.rememberWidgetId()
                    if (widgetId > 0) {
                        val hostView = remember(widgetId) {
                            dev.local.focuslauncher.widget.WidgetHostManager.createView(context2, widgetId)
                        }
                        if (hostView != null) {
                            androidx.compose.ui.viewinterop.AndroidView(
                                factory = { hostView },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.Center),
                            )
                        } else {
                            Text(
                                "Widget unavailable",
                                style = AppType.sectionLabel,
                                color = colors.textFaint,
                                modifier = Modifier.align(Alignment.Center),
                            )
                        }
                    } else {
                        PlaceholderBox(
                            label = "WIDGET AREA — tap to add a widget",
                            colors = colors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.Center)
                                .height(120.dp)
                                .clickable {
                                    // Phase 12: system widget picker
                                    val ctx = context2
                                    val id = dev.local.focuslauncher.widget.WidgetHostManager.allocateId(ctx)
                                    val pick = android.content.Intent(android.appwidget.AppWidgetManager.ACTION_APPWIDGET_PICK)
                                        .putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                                    (ctx as? android.app.Activity)?.startActivityForResult(pick, 5001)
                                },
                        )
                    }
                }
            }

            // Dock: one rounded panel, exactly 4 greyscale icons, evenly spaced, no labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
                    .background(colors.panel, RoundedCornerShape(colors.dockCorner))
                    .border(1.dp, colors.hairline, RoundedCornerShape(colors.dockCorner))
                    .padding(vertical = 16.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                for (app in dockApps) {
                    Box(
                        modifier = Modifier.clickable { onOpenApp(app.packageName) },
                        contentAlignment = Alignment.Center,
                    ) {
                        GreyscaleIcon(drawable = app.icon, size = 48.dp)
                    }
                }
            }
        }

        // Pop-up drawn LAST, over the whole home screen (dim + centred panel)
        if (showBreakdown && st != null) {
            ScreenTimeBreakdown(st, onDismiss = { showBreakdown = false })
        }
    }
}
