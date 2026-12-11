// SetupScreen.kt - Phase 7.3: in-app setup guide. Deep-links to the system screens the
// owner must grant once (restricted settings, accessibility, usage access, battery).

package dev.local.focuslauncher.ui.settings

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.ui.theme.pick
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.stylePanel
import dev.local.focuslauncher.ui.theme.buttonCorner
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.buttonLabel
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.LauncherColors
import dev.local.focuslauncher.ui.theme.launcherColors

@Composable
fun SetupScreen(onBack: () -> Unit) {
    val colors = launcherColors()
    val context = LocalContext.current

    SettingsScaffold(title = "Setup", onBack = onBack) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                "Do these once, in order. Android 13, One UI 5.1.",
                style = AppType.sectionLabel.styledFont(),
                color = colors.textSecondary,
            )

            StepCard(
                number = 1,
                title = "Usage access",
                body = "Lets FocusLauncher show your screen time.",
                colors = colors,
            ) { open(context, Settings.ACTION_USAGE_ACCESS_SETTINGS) }

            StepCard(
                number = 2,
                title = "Allow restricted settings",
                body = "Settings → Apps → FocusLauncher → tap ⋮ (top right) → \"Allow restricted settings\". Sideloaded apps can't turn on Accessibility before this.",
                colors = colors,
            ) { open(context, Settings.ACTION_APPLICATION_SETTINGS) }

            StepCard(
                number = 3,
                title = "Accessibility",
                body = "Settings → Accessibility → Installed apps → \"FocusLauncher app detection\" → On. Needed for time limits and focus blocks.",
                colors = colors,
            ) { open(context, Settings.ACTION_ACCESSIBILITY_SETTINGS) }

            StepCard(
                number = 4,
                title = "Battery: Unrestricted",
                body = "Settings → Apps → FocusLauncher → Battery → Unrestricted. Stops Samsung from killing the timer and blocks.",
                colors = colors,
            ) { open(context, Settings.ACTION_APPLICATION_SETTINGS) }
        }
    }
}

@Composable
private fun StepCard(
    number: Int,
    title: String,
    body: String,
    colors: LauncherColors,
    onOpen: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .stylePanel(colors, shape = RoundedCornerShape(colors.cardCorner), fill = colors.panel, line = colors.hairline, outlined = true)
            .padding(16.dp),
    ) {
        Text("$number. $title", style = AppType.body.styledFont(), color = colors.textMain)
        Spacer(Modifier.height(4.dp))
        Text(body, style = AppType.sectionLabel.styledFont(), color = colors.textSecondary)
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier.pressable(onClick = onOpen)
                .background(colors.buttonFill, RoundedCornerShape(buttonCorner(colors)))
                .padding(horizontal = pick(20.dp, 24.dp), vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(buttonLabel("Open"), style = AppType.body.styledFont(), color = colors.buttonText)
        }
    }
}

private fun open(context: Context, action: String) {
    dev.local.focuslauncher.MainActivity.expectSystemReturn = true
    runCatching {
        context.startActivity(
            Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }.onFailure {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
