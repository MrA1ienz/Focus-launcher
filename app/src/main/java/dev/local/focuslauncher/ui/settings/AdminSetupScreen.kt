// AdminSetupScreen.kt - Phase 11: activation screen for uninstall protection.
// Shows status and opens the system confirmation dialog; the OWNER taps Confirm by hand.
// DEBUG_UNLOCK keeps working regardless (the escape hatch never touches admin state).

package dev.local.focuslauncher.ui.settings

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.receiver.AdminReceiver
import dev.local.focuslauncher.ui.theme.pick
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.buttonCorner
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.buttonLabel
import dev.local.focuslauncher.ui.theme.launcherColors

private const val REQUEST_ADMIN = 4001

@Composable
fun AdminSetupScreen(onBack: () -> Unit) {
    val colors = launcherColors()
    val context = LocalContext.current
    val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    val admin = ComponentName(context, AdminReceiver::class.java)
    val isAdmin = remember { mutableStateOf(dpm.isAdminActive(admin)) }

    SettingsScaffold(title = "Uninstall protection", onBack = onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                "Device admin stops FocusLauncher from being uninstalled. Turn it on only when " +
                        "everything else works - and remember: it can always be switched off in " +
                        "Settings → Security → Device admin apps when no block is running.",
                style = AppType.sectionLabel.styledFont(),
                color = colors.textSecondary,
            )
            SettingsCard {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Status: " + if (isAdmin.value) "Active" else "Not active",
                        style = AppType.body.styledFont(),
                        color = colors.textMain,
                    )
                    Spacer(Modifier.height(12.dp))
                    if (!isAdmin.value) {
                        Box(
                            Modifier.pressable{
                                    dev.local.focuslauncher.MainActivity.expectSystemReturn = true
                                    (context as? Activity)?.startActivityForResult(
                                        Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                                            .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
                                            .putExtra(
                                                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                                                "Protect FocusLauncher from uninstallation.",
                                            ),
                                        REQUEST_ADMIN,
                                    )
                                }
                                .fillMaxWidth()
                                .background(colors.buttonFill, RoundedCornerShape(buttonCorner(colors)))
                                .padding(vertical = pick(14.dp, 16.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(buttonLabel("Open activation screen"), style = AppType.body.styledFont(), color = colors.buttonText)
                        }
                    }
                }
            }
            Text(
                "To remove later (no block running): Settings → Security → More security " +
                        "settings → Device admin apps → FocusLauncher → Off.",
                style = AppType.sectionLabel.styledFont(),
                color = colors.textFaint,
            )
        }
    }
}
