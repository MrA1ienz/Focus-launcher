// LimitReachedPopup.kt - FEATURE 1A: the pop-up shown when an app's usage limit is reached.
// Says which app and how long it was used, how long to wait and when it unlocks, points to
// the settings entry, and offers OK / "Turn off usage limit" (with a one-time confirm).
// The Turn-off button is hidden while an App blocker window runs (settings are blocked then).

package dev.local.focuslauncher.ui.home

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.blocker.BlockState
import dev.local.focuslauncher.blocker.LimitController
import dev.local.focuslauncher.ui.common.AnimatedPopup
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.ui.common.plainClickable
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.stylePanel
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.launcherColors
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.buttonLabel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun LimitReachedPopup(
    info: LimitController.LimitReachedInfo?,
    onDismiss: () -> Unit,
    onTurnOff: () -> Unit,
) {
    // Keep the last content around while the pop-up fades out (state is already null then)
    var lastInfo by remember { mutableStateOf<LimitController.LimitReachedInfo?>(null) }
    var confirming by remember { mutableStateOf(false) }
    if (info != null) lastInfo = info
    LaunchedEffect(info) { if (info == null) confirming = false }

    AnimatedPopup(visible = info != null) { rise ->
        lastInfo?.let { reached ->
            val colors = launcherColors()
            val context = LocalContext.current
            val blockActive by BlockState.isActive.collectAsState()
            // App label from PackageManager (falls back to the package name); one cheap lookup per app
            val appName = remember(reached.pkg) { labelOf(context, reached.pkg) }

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
                ) {
                    Text(appName, style = LocalStyle.current.title, color = colors.textMain)
                    Spacer(Modifier.height(8.dp))
                    Text("You've used $appName for ${reached.usedMinutes} min.", style = AppType.body.styledFont(), color = colors.textMain)
                    Spacer(Modifier.height(8.dp))
                    Text("Wait ${reached.waitMinutes} min, until ${unlockClock(reached.cooldownUntilMillis)}.", style = AppType.body.styledFont(), color = colors.textMain)
                    Spacer(Modifier.height(8.dp))
                    Text("You can turn usage limits off in Settings > Usage limit.", style = AppType.body.styledFont(), color = colors.textSecondary)
                    Spacer(Modifier.height(24.dp))
                    // OK closes the pop-up. The turn-off row is hidden while a block runs.
                    PopupButton("OK", colors.textMain) { onDismiss() }
                    if (!blockActive) {
                        Spacer(Modifier.height(8.dp))
                        PopupButton("Turn off usage limit", colors.textSecondary) { confirming = true }
                    }
                }
            }

            if (confirming) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .plainClickable(onClick = { confirming = false })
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
                    ) {
                        Text("Turn off usage limits?", style = LocalStyle.current.title, color = colors.textMain)
                        Spacer(Modifier.height(8.dp))
                        Text("All cooldowns end now.", style = AppType.body.styledFont(), color = colors.textSecondary)
                        Spacer(Modifier.height(24.dp))
                        PopupButton("Turn off", colors.textMain) {
                            confirming = false
                            onTurnOff()
                        }
                        Spacer(Modifier.height(8.dp))
                        PopupButton("Cancel", colors.textSecondary) { confirming = false }
                    }
                }
            }
        }
    }
}

@Composable
private fun PopupButton(label: String, color: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Box(
        Modifier.pressable(onClick = onClick)
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(buttonLabel(label), style = AppType.body.styledFont(), color = color)
    }
}

/** The wall-clock time the app unlocks ("14:32" or the locale's short time). */
private fun unlockClock(untilMillis: Long): String =
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
        .format(Instant.ofEpochMilli(untilMillis).atZone(ZoneId.systemDefault()))

/** Launcher label of [pkg], or the package name when the app cannot be resolved. */
private fun labelOf(context: Context, pkg: String): String = try {
    context.packageManager.getApplicationLabel(
        context.packageManager.getApplicationInfo(pkg, 0)
    ).toString()
} catch (e: Exception) {
    pkg
}
