// MainActivity.kt - the single Activity (HOME launcher).
// Tab 1 home / Tab 2 search (swipe up) / Tab 3 timer (swipe left); left-to-right opens Camera.
// Long-press on an empty part of Tab 1 (or the gear on Tab 2) opens Settings. Back / Home always return to Tab 1.

package dev.local.focuslauncher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.local.focuslauncher.blocker.BlockScheduler
import dev.local.focuslauncher.blocker.BlockState
import dev.local.focuslauncher.blocker.LimitController
import dev.local.focuslauncher.data.settings.SettingsRepository
import dev.local.focuslauncher.ui.common.AppLauncher
import dev.local.focuslauncher.ui.home.HomeScreen
import dev.local.focuslauncher.ui.home.HomeViewModel
import dev.local.focuslauncher.ui.home.LimitReachedPopup
import dev.local.focuslauncher.ui.search.SearchScreen
import dev.local.focuslauncher.ui.search.SearchViewModel
import dev.local.focuslauncher.ui.settings.AdminSetupScreen
import dev.local.focuslauncher.ui.settings.BlockerScreen
import dev.local.focuslauncher.ui.settings.DockAppsScreen
import dev.local.focuslauncher.ui.settings.HiddenAppsScreen
import dev.local.focuslauncher.ui.settings.LimitScreen
import dev.local.focuslauncher.ui.settings.PresetsScreen
import dev.local.focuslauncher.ui.settings.SetupScreen
import dev.local.focuslauncher.ui.settings.SettingsScreen
import dev.local.focuslauncher.ui.settings.SettingsViewModel
import dev.local.focuslauncher.ui.settings.StyleScreen
import dev.local.focuslauncher.ui.settings.ThemeScreen
import dev.local.focuslauncher.ui.common.tabTransition
import dev.local.focuslauncher.ui.theme.FocusLauncherTheme
import dev.local.focuslauncher.ui.theme.LocalReduceMotion
import dev.local.focuslauncher.ui.theme.launcherColors
import dev.local.focuslauncher.ui.timer.TimerScreen
import dev.local.focuslauncher.ui.timer.TimerViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    // 0 = Home, 1 = Search, 2 = Timer
    private var currentTab by mutableIntStateOf(0)
    private var settingsRoute by mutableStateOf<String?>(null)

    private val themeIndex = MutableStateFlow(0)
    private val styleIndex = MutableStateFlow(0)
    private val widgetFlow = dev.local.focuslauncher.widget.WidgetPickFlow()

    companion object {
        private const val STATE_TAB = "state_tab"
        private const val STATE_ROUTE = "state_route"

        /** Set just before the launcher opens a system screen it returns from (Setup guide, admin). */
        @Volatile var expectSystemReturn = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Keep the tab and the open settings page across rotation / process recreation
        savedInstanceState?.let {
            currentTab = it.getInt(STATE_TAB, 0)
            settingsRoute = it.getString(STATE_ROUTE)
            widgetFlow.restoreState(it)
        }
        // Phase 5: timer notification permission (Android 13 runtime permission, trap T4)
        if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
            != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 100)
        }
        // Theme + dock allowlist come from DataStore and apply app-wide
        lifecycleScope.launch {
            SettingsRepository(applicationContext).settings.collect {
                themeIndex.value = it.themeIndex
                styleIndex.value = it.styleIndex
                // icon loading for the app list is heavy: keep it off the main thread
                dev.local.focuslauncher.blocker.Blocker.allowedDockApps =
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                        dev.local.focuslauncher.data.apps.DockApps.effective(applicationContext, it.dockApps).toSet()
                    }
                dev.local.focuslauncher.blocker.BlockState.message.value = it.blockerMessage
            }
        }
        // Phase 9: schedule the daily block alarms (also right after install/update)
        lifecycleScope.launch { BlockScheduler.schedule(applicationContext) }
        setContent {
            val theme by themeIndex.collectAsState()
            val style by styleIndex.collectAsState()
            FocusLauncherTheme(themeIndex = theme, styleIndex = style) {
                RootScreen()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_TAB, currentTab)
        outState.putString(STATE_ROUTE, settingsRoute)
        widgetFlow.saveState(outState)
    }

    /**
     * A real HOME press (the launcher is already running, singleTask) lands on Tab 1 and closes
     * settings. Returning from a system screen (onResume only) keeps the page the user was on.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN) {
            currentTab = 0
            settingsRoute = null
        }
    }

    // Phase 12: keep hosted widgets updated while we are visible
    override fun onStart() {
        super.onStart()
        runCatching { dev.local.focuslauncher.widget.WidgetHostManager.startListening(this) }
        // Change 2: a widget whose app was uninstalled is cleared instead of showing "unavailable" forever
        dev.local.focuslauncher.widget.WidgetHostManager.dropIfDead(this)
    }

    /**
     * Change 2: opens the system widget picker (Add / Change). Refused during a block (the widget
     * menu and settings are locked then). `expectSystemReturn` keeps the Settings page open when the
     * picker is launched from Settings.
     */
    private fun startWidgetPicker() {
        if (BlockState.isActive.value) return
        expectSystemReturn = true
        if (!widgetFlow.start(this)) expectSystemReturn = false
    }

    /** Change 2: remove the placed widget (Settings row / long-press menu). Refused during a block. */
    private fun removeWidget() {
        if (BlockState.isActive.value) return
        dev.local.focuslauncher.widget.WidgetHostManager.removeCurrent(this)
    }

    override fun onStop() {
        runCatching { dev.local.focuslauncher.widget.WidgetHostManager.stopListening(this) }
        super.onStop()
        // Rotation also stops the activity: keep the state then, it is saved and restored
        if (isChangingConfigurations) return
        if (expectSystemReturn) {
            // the launcher opened a system screen on purpose: keep the page for the return
            expectSystemReturn = false
        } else {
            // SPEC §2: leaving the launcher (Back / Home / another app) and coming back lands on Tab 1
            currentTab = 0
            settingsRoute = null
        }
    }

    // Phase 12 / Change 2: result of the system widget picker and the widget's setup screen
    // (the flow itself lives in widget/WidgetPickFlow.kt)
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        // a picker that did not stop this Activity must not leave a stale "keep the page" flag behind
        expectSystemReturn = false
        if (widgetFlow.onResult(this, requestCode, resultCode, data) && widgetFlow.waitingForConfigure()) {
            expectSystemReturn = true   // the widget's setup screen is now open: keep the page for the return
        }
    }

    @Composable
    private fun RootScreen() {
        val homeViewModel: HomeViewModel = viewModel()
        val context = LocalContext.current
        val colors = launcherColors()

        BackHandler(enabled = currentTab != 0 || settingsRoute != null) {
            if (settingsRoute != null) settingsRoute = null else currentTab = 0
        }

        // Phase 9.7: launcher settings are locked during a block; tabs 2/3 locked too
        val blockActive by BlockState.isActive.collectAsState()
        fun canOpenTab(): Boolean = !blockActive
        // SPEC §8: when a block starts, the user is put back on Tab 1 with no settings page open,
        // so nothing they left open reappears when the block ends
        LaunchedEffect(blockActive) {
            if (blockActive) {
                currentTab = 0
                settingsRoute = null
            }
        }

        val route = if (BlockState.isActive.value) null else settingsRoute
        if (route != null) {
            val settingsViewModel: SettingsViewModel = viewModel()
            when (route) {
                "theme" -> ThemeScreen(settingsViewModel) { settingsRoute = null }
                "style" -> StyleScreen(settingsViewModel) { settingsRoute = null }
                "dock" -> DockAppsScreen(settingsViewModel) { settingsRoute = null }
                "hidden" -> HiddenAppsScreen(settingsViewModel) { settingsRoute = null }
                "limit" -> LimitScreen(settingsViewModel) { settingsRoute = null }
                "presets" -> PresetsScreen(settingsViewModel) { settingsRoute = null }
                "blocker" -> BlockerScreen(settingsViewModel) { settingsRoute = null }
                "setup" -> SetupScreen { settingsRoute = null }
                "admin" -> AdminSetupScreen { settingsRoute = null }
                else -> SettingsScreen(
                    viewModel = settingsViewModel,
                    onBack = { settingsRoute = null },
                    onOpen = { settingsRoute = it },
                    onPickWidget = { startWidgetPicker() },
                    onRemoveWidget = { removeWidget() },
                )
            }
            return
        }

        // SPEC §8: Tab 2 / Tab 3 are locked during a block, even if one was open when it began
        val reduceMotion = LocalReduceMotion.current
        AnimatedContent(
            targetState = if (blockActive) 0 else currentTab,
            transitionSpec = { tabTransition(initialState, targetState, reduceMotion) },
            label = "tabs",
        ) { tab ->
            when (tab) {
                1 -> {
                    val searchViewModel: SearchViewModel = viewModel()
                    val stSettings = SettingsRepository(context).settings
                        .collectAsStateWithLifecycle(dev.local.focuslauncher.data.settings.Settings()).value
                    SearchScreen(
                        viewModel = searchViewModel,
                        settings = stSettings,
                        onOpenApp = { pkg -> AppLauncher.open(context, pkg) },
                        onArmLimit = { pkg, minutes ->
                            if (AppLauncher.isLaunchable(context, pkg)) LimitController.arm(context, pkg, minutes)
                        },
                        // same Settings as the Tab 1 long-press; never during a block
                        onOpenSettings = { if (!BlockState.isActive.value) settingsRoute = "root" },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                2 -> {
                    val timerViewModel: TimerViewModel = viewModel()
                    TimerScreen(
                        viewModel = timerViewModel,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                else -> {
                    val stViewModel: dev.local.focuslauncher.ui.home.ScreenTimeViewModel = viewModel()
                    HomeScreen(
                        viewModel = homeViewModel,
                        onOpenApp = { pkg -> AppLauncher.open(context, pkg) },
                        onOpenSettings = { if (!BlockState.isActive.value) settingsRoute = "root" },
                        onPickWidget = { startWidgetPicker() },
                        onRemoveWidget = { removeWidget() },
                        screenTime = stViewModel,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.background)
                            // Phase 2 gestures (review fix 2): the TOTAL drag is added up from
                            // onDragStart to onDragEnd; the direction is decided only in
                            // onDragEnd (80 dp threshold, or a fast short fling).
                            // up = Tab 2 (search), right-to-left = Tab 3 (timer), left-to-right = camera.
                            .pointerInput(Unit) {
                                val threshold = 80.dp.toPx()
                                val flingMin = 30.dp.toPx()
                                var total = androidx.compose.ui.geometry.Offset.Zero
                                var startTime = 0L
                                var fired = false
                                detectDragGestures(
                                    onDragStart = {
                                        total = androidx.compose.ui.geometry.Offset.Zero
                                        startTime = System.currentTimeMillis()
                                        fired = false
                                    },
                                    onDragEnd = {
                                        val (dx, dy) = total
                                        val dist = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
                                        val fastFling = System.currentTimeMillis() - startTime < 250 &&
                                            dist >= flingMin
                                        if (fired || !(dist >= threshold || fastFling)) return@detectDragGestures
                                        fired = true
                                        if (kotlin.math.abs(dy) > kotlin.math.abs(dx)) {
                                            if (dy < 0 && canOpenTab()) currentTab = 1
                                        } else if (dx < 0) {
                                            if (canOpenTab()) currentTab = 2
                                        } else {
                                            currentTab = 0
                                            lifecycleScope.launch { AppLauncher.openCamera(context) }
                                        }
                                    },
                                    onDragCancel = {
                                        total = androidx.compose.ui.geometry.Offset.Zero
                                        fired = false
                                    },
                                ) { change, dragAmount ->
                                    if (change.isConsumed) return@detectDragGestures
                                    total += dragAmount
                                    change.consume()
                                }
                            },
                    )
                }
            }
        }

        // FEATURE 1A: the "limit reached" pop-up, drawn over every tab; OK closes it,
        // "Turn off usage limit" (hidden during a block) clears all cooldowns and saves off
        val limitInfo by LimitController.limitReached.collectAsStateWithLifecycle()
        LimitReachedPopup(
            info = limitInfo,
            onDismiss = { LimitController.limitReached.value = null },
            onTurnOff = { LimitController.turnOff(applicationContext) },
        )
    }
}
