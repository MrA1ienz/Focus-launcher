// SearchScreen.kt - Tab 2: search box (keyboard opens automatically), live filtering,
// 4-per-row tile grid of greyscale icons; first result highlighted, Enter opens it (docs/ui/L02).
// A small settings gear sits at the right end of the search-field row (opens the same Settings as Tab 1's long-press).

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.local.focuslauncher.ui.common.pressable
import dev.local.focuslauncher.R
import dev.local.focuslauncher.data.apps.AppInfo
import dev.local.focuslauncher.ui.common.AnimatedPopup
import dev.local.focuslauncher.ui.common.GreyscaleIcon
import dev.local.focuslauncher.ui.theme.LocalStyle
import dev.local.focuslauncher.ui.theme.stylePanel
import dev.local.focuslauncher.ui.theme.styleRowLine
import dev.local.focuslauncher.ui.theme.styledFont
import dev.local.focuslauncher.ui.theme.ListMode
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.LauncherColors
import dev.local.focuslauncher.ui.theme.launcherColors

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    settings: dev.local.focuslauncher.data.settings.Settings,
    onOpenApp: (String) -> Unit,
    onArmLimit: (String, Int) -> Unit,
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = launcherColors()
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    val query by viewModel.query.collectAsState()
    val results by viewModel.results.collectAsState()
    val focusRequester = remember { FocusRequester() }

    // Phase 8 pop-up state: which app is waiting for a time choice / is blocked
    var pendingApp by remember { mutableStateOf<AppInfo?>(null) }
    var blockedApp by remember { mutableStateOf<Pair<AppInfo, Int>?>(null) } // app + minutes left

    // Open flow: dock apps and apps with the limit off open directly; others get the
    // "how much time?" pop-up, or the cooldown message if still blocked.
    val openApp: (AppInfo) -> Unit = { app ->
        // Tab 1 apps = the EFFECTIVE dock (also when none were chosen yet), never limited
        val isDock = dev.local.focuslauncher.data.apps.DockApps
            .effective(context, settings.dockApps).contains(app.packageName)
        if (isDock || !settings.limitEnabled) {
            onOpenApp(app.packageName)
        } else {
            viewModel.cooldownLeft(app.packageName) { minutes ->
                if (minutes > 0) blockedApp = app to minutes else pendingApp = app
            }
        }
    }

    // Open the keyboard automatically when the tab appears
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(64.dp))
        Text("Search", style = LocalStyle.current.title, color = colors.textMain)
        Spacer(Modifier.height(24.dp))

        // Search row: the search box (16dp corners, panel fill, hairline border) fills the row;
        // the settings gear (48dp touch target) sits at the opposite, right-hand end
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            BasicTextField(
                value = query,
                onValueChange = viewModel::setQuery,
                singleLine = true,
                textStyle = AppType.body.styledFont().copy(color = colors.textMain),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        viewModel.firstResult()?.let { openApp(it) }
                    },
                ),
                cursorBrush = SolidColor(colors.textMain),
                modifier = Modifier
                    .weight(1f)
                    .stylePanel(colors, shape = RoundedCornerShape(colors.cardCorner), fill = colors.panel, outlined = true)
                    .styleRowLine(colors)
                    .focusRequester(focusRequester)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        Text("Search apps", style = AppType.body.styledFont(), color = colors.textFaint)
                    }
                    inner()
                },
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.pressable{
                        keyboard?.hide()
                        onOpenSettings()
                    }
                    .size(48.dp)
                    ,
            ) {
                if (LocalStyle.current.bracketed) {
                    Text("[*]", style = AppType.body.styledFont(), color = colors.textSecondary)
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings_outline),
                        contentDescription = "Settings",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        if (LocalStyle.current.listMode == ListMode.TEXT) {
            Text(
                if (LocalStyle.current.bracketed) "-- results --" else "Results",
                style = AppType.sectionLabel.styledFont(),
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                lazyItems(results, key = { it.packageName }) { app ->
                    val first = app == results.firstOrNull()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.pressable{ openApp(app) }
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .styleRowLine(colors)
                            .padding(vertical = 12.dp),
                    ) {
                        Text(
                            (if (LocalStyle.current.bracketed && first) "> " else if (LocalStyle.current.bracketed) "  " else "") + app.label,
                            style = LocalStyle.current.listText,
                            color = colors.textMain,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        } else {
        // Results grid: 4 tiles per row
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(results, key = { it.packageName }) { app ->
                AppTile(
                    app = app,
                    highlighted = app == results.firstOrNull(),
                    colors = colors,
                    onClick = { openApp(app) },
                )
            }
        }
        }
    }

    // Pop-ups (drawn over the whole tab)
    // Keep the last pop-up content around while it fades out (the state itself is already null then)
    var lastPending by remember { mutableStateOf<AppInfo?>(null) }
    var lastBlocked by remember { mutableStateOf<Pair<AppInfo, Int>?>(null) }
    if (pendingApp != null) lastPending = pendingApp
    if (blockedApp != null) lastBlocked = blockedApp
    AnimatedPopup(visible = pendingApp != null) { rise ->
        lastPending?.let { app ->
            TimeLimitPopup(
                appName = app.label,
                choices = settings.limitMinutes,
                onPick = { m ->
                    onArmLimit(app.packageName, m)
                    onOpenApp(app.packageName)
                    pendingApp = null
                },
                onDismiss = { pendingApp = null },
                rise = rise,
            )
        }
    }
    AnimatedPopup(visible = blockedApp != null) { rise ->
        lastBlocked?.let { (app, minutes) ->
            CooldownPopup(appName = app.label, minutesLeft = minutes, onDismiss = { blockedApp = null }, rise = rise)
        }
    }
}

@Composable
private fun AppTile(
    app: AppInfo,
    highlighted: Boolean,
    colors: LauncherColors,
    onClick: () -> Unit,
) {
    val tileModifier = if (highlighted) {
        Modifier
            .stylePanel(colors, shape = RoundedCornerShape(colors.cardCorner), fill = colors.panel, line = colors.hairline)
    } else Modifier
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .pressable(onClick = onClick)
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .then(tileModifier),
    ) {
        Spacer(Modifier.height(12.dp))
        GreyscaleIcon(drawable = app.icon, size = 56.dp)
        Spacer(Modifier.height(8.dp))
        Text(
            app.label,
            style = AppType.tileLabel,
            color = colors.textMain,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Spacer(Modifier.height(8.dp))
    }
}
