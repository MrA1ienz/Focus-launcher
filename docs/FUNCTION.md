# FUNCTION — what every file does

Purpose: the AI reads this **instead of re-reading all the code**. It must stay accurate.
Update it in every task, for every file created, changed, renamed or deleted (AGENTS.md §6).

## Build & config files

### settings.gradle.kts
- **Does:** repositories (google/mavenCentral/gradlePluginPortal) + `include(":app")`.
- **Last changed:** Phase 0.1

### build.gradle.kts (root)
- **Does:** declares plugins AGP 9.5.3, Kotlin 2.4.21, Compose compiler, KSP (catalog alias).
- **Watch out:** KSP must stay `alias(libs.plugins.ksp)`; a bare `id()` without version fails.
- **Last changed:** Phase 4 (KSP)

### gradle/libs.versions.toml
- **Does:** version catalog: AGP 9.5.3, Kotlin 2.4.21, Compose BOM 2026.12.00, KSP 2.3.15, Room 2.8.5, DataStore 1.1.7, lifecycle 2.8.7, coroutines 1.10.2, navigation 2.8.9. `compose-ui-test-manifest` entry removed (review housekeeping — nothing used it).
- **Last changed:** Review housekeeping

### app/build.gradle.kts
- **Does:** app module: namespace `dev.local.focuslauncher`, minSdk 33, `compileSdk = 37 + compileSdkMinor = 2`, targetSdk 37; deps incl. DataStore, Room (ksp). Debug `ui-test-manifest` dependency removed (review housekeeping).
- **Watch out:** Compose BOM needs compileSdk 37.2 — keep `compileSdkMinor = 2`.
- **Last changed:** Review housekeeping

### local.properties
- **Does:** machine-specific SDK path only, not code. On this sandbox it points at `/home/z/android-sdk`; on the owner's laptop restore their own path (e.g. `/home/pc/Android/Sdk`). Also see E-011.
- **Last changed:** Review housekeeping

### gradle.properties
- **Does:** heap caps (-Xmx1536m Gradle / 1024m Kotlin daemon) for small build machines. `org.gradle.java.home` is set only for this sandbox — delete it on a machine with a real JDK.
- **Last changed:** Phase 4

## Kotlin source — root

### MainActivity.kt
**Change 2:** `startWidgetPicker()` / `removeWidget()` (both refuse during a block) are passed to HomeScreen and SettingsScreen; picker results go to `WidgetPickFlow` (its pending ids are saved across recreation); `onStart` calls `WidgetHostManager.dropIfDead` (widget whose app was uninstalled is cleared); `expectSystemReturn` is set before the picker so Settings stays open on return and cleared in `onActivityResult`. **Style:** the "style" route opens `StyleScreen`.
**Change 1:** Tab 2 gets `onOpenSettings = { if (!BlockState.isActive.value) settingsRoute = "root" }` — the same Settings as the Tab 1 long-press, refused during a block (and the tab/route are also reset when a block starts, so it cannot stay open).
**Round 4:** `onNewIntent(Intent)` non-null; `onStop()` returns to Tab 1 when leaving the launcher (not on rotation, and not for system screens flagged by `expectSystemReturn`). **Round 3:** HOME press handled in onNewIntent (not onResume); tab and settings page saved across rotation; block start resets tab and settings page. **Re-review 2:** tabs forced to Tab 1 during a block; long-press settings ignored during a block; limit armed only for launchable apps; dock allowlist computed off the main thread; widget picker → configure step (5002) when the widget needs it.
- **UI polish:** tab switch is an `AnimatedContent` using `tabTransition` (was a Crossfade).
- **Does:** the single HOME activity: tab state (0 home / 1 search / 2 timer), swipe gestures decided in `onDragEnd` from the accumulated drag (80 dp threshold or fast fling; up=search, R-to-L=timer, L-to-R=camera), long-press on Tab 1 opens settings, theme from DataStore, notification permission request, widget host lifecycle + picker result (Phase 12). Sets `Blocker.allowedDockApps` from the shared `DockApps.effective` (review fix 3). **FEATURE 1A:** RootScreen also hosts `LimitReachedPopup` fed by `LimitController.limitReached` (OK dismisses; "Turn off usage limit" calls `LimitController.turnOff(applicationContext)`).
- **Watch out:** `onResume` resets to Tab 1 and closes settings; during a block the settings route and tabs 2/3 are locked (reads `BlockState.isActive`).
- **Last changed:** Feature 1A (limit-reached pop-up host)

## ui/theme/

### Theme.kt
- **Does:** AMOLED/Dark/Light palettes (docs/UI.md §2), `AppType` styles (clock 96sp Light tnum, timer 64sp, body 16sp, block message 28sp…), `FocusLauncherTheme(themeIndex)` exposing `LocalLauncherColors`.
- **Used by:** every screen via `launcherColors()` + `AppType`.
- **UI polish:** also holds the motion tokens (`Motion`: 200 ms, one easing, press scale 0.97, 8 dp rise), `LocalReduceMotion` (true when Android's "Remove animations" is on; updates live) and `motionSpec()`.
- **Last changed:** UI polish

## ui/home/

### HomeScreen.kt
- **Does:** Tab 1: live clock + date, screen-time pill (tap = breakdown), widget area (block message during a block / hosted widget / empty when none is placed), 4-icon dock panel. **Change 2:** a saved widget id whose widget can't be loaded leaves the area empty and the dead id is cleared (`WidgetHostManager.removeDead`); long-press on the hosted widget opens `WidgetMenu` (best effort — widget views swallow touches); the menu calls `onPickWidget` / `onRemoveWidget`. **Widget fix:** the old "tap to add a widget" placeholder is gone — no text or box when no widget is placed; adding lives in Settings → Widget. **Fix 3:** in the text dock (Minimal/Mono/Supreme) each of the 4 apps gets an equal-width slot (`weight(1f)`) and the name auto-shrinks to fit (`TextAutoSize.StepBased`) — the fourth name is no longer clipped.
- **Watch out:** long-press anywhere else opens Settings; dock icons open via `onOpenApp` without limits; the widget menu is never drawn during a block.
- **Last changed:** Fix 3 (dock slots + auto-fit names)

### WidgetMenu.kt
- **Does:** Change 2: dim + raised pop-up with "Change widget" / "Remove widget" / "Cancel" (same look as the other pop-ups).
- **Last changed:** Change 2

### HomeViewModel.kt Dock loading runs on Dispatchers.Default.
- **Does:** ticks `now` every second; loads the 4 dock apps via the shared `DockApps.effective` (settings first, Phone/Messages/Browser/Camera fallback).
- **Last changed:** review fix 3

### ScreenTimeViewModel.kt `refresh()` runs on Dispatchers.Default.
- **Does:** today's total + per-app use, refreshed every minute; opens system Usage access settings. `labels` holds launcher labels by package (plus FocusLauncher itself); `breakdown()` keeps only packages that have one, so system-only packages never appear.
- **Last changed:** Fix 1 (breakdown filter)

### ScreenTimeBreakdown.kt
- **Does:** raised pop-up with per-app list, descending (docs/ui/L08); "Open Usage access settings" button when not granted. **Fix 1:** the panel always paints `colors.raised` under `stylePanel` (opaque in every style); the dim behind it is 88% black (the clock/date no longer show through); rows have a real 1 dp divider in every style (local `rowDivider`, not `styleRowLine`); labels come from the ViewModel's label map — no package-name fallback.
- **Last changed:** Fix 1

### LimitReachedPopup.kt — NEW (FEATURE 1A): pop-up over every tab when a limit is reached (AnimatedPopup, raised panel, style tokens): app label (PackageManager, package-name fallback), "You've used \<App\> for N min.", "Wait N min, until \<HH:MM\>." (localized short time), settings hint line; buttons OK (closes) and "Turn off usage limit" (hidden while BlockState.isActive) which opens a one-time confirm ("Turn off usage limits?" Cancel / Turn off) and calls `LimitController.turnOff`. Buttons are ≥48 dp touch targets.

## ui/search/

### SearchScreen.kt Dock check uses `DockApps.effective` (Tab 1 apps never get the pop-up, also before the dock is configured).
- **Does:** Tab 2: auto-focus search box, live filtering, 4-per-row tile grid, first result highlighted (Enter opens it); pop-up flow for the usage limit (TimeLimitPopup / CooldownPopup). The search field shares its row with a 48 dp settings gear at the right end (`ic_settings_outline`, textSecondary grey, content description "Settings"); the tap hides the keyboard and calls the `onOpenSettings` parameter.
- **Last changed:** Change 1 (Settings gear on Tab 2)

### SearchViewModel.kt App loading runs on Dispatchers.Default.
- **Does:** app list (hidden apps removed), query filtering, `cooldownLeft()` check off the main thread.
- **Last changed:** Phase 8.5

### TimeLimitPopup.kt
- **Does:** L03 "How much time…?" pop-up with the 3 settings choices; L04 cooldown message ("Blocked for X more minutes").
- **Last changed:** Phase 8.2

## ui/timer/

### TimerScreen.kt Ring uses `FocusTimer.totalSec`; Start only for a preset that still exists.
- **Does:** Tab 3: 3dp ring (track hairline, progress textMain), 64sp tnum digits, presets → Start; running → Pause/Resume + **Stop** (equal-width buttons, Stop = bordered secondary); while the end alert plays (`FocusTimer.isAlerting`) the ring says "Done" and only Stop is shown. Mode comes from `timerModeOf(running, alerting)`. **Fix 2:** all three digit texts (ring / Mono bar / Minimal line) go through the shared `TimerDigits` composable — `maxLines = 1` + `TextAutoSize.StepBased`, so the digits fit the width at every style and font scale instead of clipping.
- **Last changed:** Fix 2 (timer digits fit-to-width)

### TimerViewModel.kt
- **Does:** presets from settings, selected preset, `startSelected` → FocusTimerService.
- **Last changed:** Phase 5.4

## ui/settings/

### SettingsScreen.kt — settings home (theme, **style**, dock, hidden, **widget**, limit, presets, blocker, setup, admin). Change 2: a WIDGET card with "Change widget" + "Remove widget" when a widget is placed, only "Add widget" when none is (`onPickWidget` / `onRemoveWidget`). Style row shows the current style ("Old").
### SettingsUi.kt — SettingsScaffold / MenuRow / SettingsCard / SectionLabel shared scaffolding.
### SettingsUi.kt — SettingsScaffold / MenuRow / SettingsCard / SectionLabel / StepperValue / StyleToggle shared scaffolding (`StepperValue(unit = "min")`; blocker hour stepper shows "h"). **Fix 4:** MenuRow in Mono always shows the dotted leader (value-less rows included) and a label+value pair longer than 24 chars switches to a stacked layout (value on a second line, fits 360 dp at font scale 1.3); 8 dp gap after every Mono row. SettingsCard draws no panel/box in Mono (dotted rows only). Non-bracketed styles unchanged.
### ThemeScreen.kt — Theme picker (4.3): AMOLED / Dark / Light.
### StyleScreen.kt — Style picker: one row per `Style` entry (only "Old" today), tick on the current one; saves `styleIndex`. Adding a style needs no screen change.
### Style.kt — style registry: `Style` enum (Classic = the current look, was "Old"; Polished; Minimal — 96sp Light clock/timer, 28sp Light titles, 22sp list text, #1F1F1F dividers, no fills/borders, pill buttons; Mono — platform monospace (JetBrains Mono not bundled), 88sp Light digits, square, #333333 1dp lines, `bracketed` `[ save ]` labels), `pick(classic, other)` value switch, `StyleTokens` (font, clock/timer TextStyles, spacing scale, corners, border width, panel filled/open, list/icon/button/divider modes, motion on/off + duration/easing) and `Styles.of(...)`; `styleOf(index)` maps the saved index to a style (unknown = Classic). New look = one enum + one token entry. `Theme.kt` exposes tokens via `LocalStyle` and takes corners/motion from them.
### DockAppsScreen.kt — Dock picker (4.4): pick exactly 4 Tab 1 apps (AppSelectRow rows).
### HiddenAppsScreen.kt — Hidden apps (4.5): per-app toggle.
### LimitScreen.kt — Usage limit (8.6): on/off + 3 pop-up time choices (MinutesRow). **Fix 4:** MinutesRow has 16 dp insets on both sides (the stepper no longer sits flush at the card edge, so "min" is not clipped) and the label ellipsises. **FEATURE 1B:** new "WAIT AFTER LIMIT" section below the limit choices: fixed 2/5/10 rows + custom rows (tap selects, long-press removes a custom one) + an "Add custom time" (+) row that opens a dialog with a digits-only input validated by `LimitRules.parseWaitMinutes` (whole minutes 1-120, Save disabled when invalid); selected row shows a ✓. Rows are weight-based, fit 360 dp at font scale 1.3, 48 dp targets on the dialog buttons.
### PresetsScreen.kt — Timer presets (5.4): add / edit (StepperValue) / remove.
### BlockerSettingsScreen.kt — on/off + start/end + message; switch disabled while a block runs; steppers only change on-screen values (review fix 5); saving goes ONLY through the Save button (disabled while the window is over 12 h or 0 min) via `saveBlockerAndSchedule` (review fix 4: save, then schedule). Switch is disabled while a block runs; while OFF it can turn ON only with a valid window, while ON it can always turn OFF (`enabled || valid`, E-122; "Fix the window first" note). Switch OFF calls `disableBlockerAndSchedule()` (does not save unvalidated fields); hour stepper unit "h". **Layout fix:** each start/end row puts the label on its own line and BOTH steppers in one row below ([-] 22 [+] h  [-] 0 [+] min); fits 360 dp at font scale 1.3 with no one-letter wrapping. **Fix 5:** the row's Column has 16 dp padding all round and the label is left-aligned with the steppers (was flush against the card's top border, centred).
### SettingsViewModel.kt — DataStore-backed StateFlow + setters (`setTheme`, `setStyle`, …); `saveBlockerAndSchedule(...)` writes blocker settings and only then calls BlockScheduler.schedule (review fix 4). `disableBlockerAndSchedule()` flips only the enabled flag, then schedules. FEATURE 1B: `setWaitMinutes` / `addWaitCustom` / `removeWaitCustom`.
### SetupScreen.kt — Phase 7.3 one-time permission guide with system-screen links.
### AdminSetupScreen.kt — Phase 11 activation screen; opens the system admin dialog only when the owner taps.
- **Last changed (all):** review fixes 4-5

## ui/common/

### AppLauncher.kt — `open(packageName)` (NEW_TASK|RESET_TASK) and `openCamera` (STILL_IMAGE_CAMERA intent). `isLaunchable()`; open/openCamera catch launch failures.
### UiCommon.kt — `GreyscaleIcon` (saturation-0 ColorMatrix), `ThinIcon`; UI polish: `Modifier.pressable(enabled, onClick)` (the one press effect: scale 0.97, no ripple; put FIRST in the modifier chain) and `Modifier.plainClickable` (no feedback, used for dim backdrops). `PlaceholderBox` removed with the widget placeholder.
### TabTransition.kt — `tabTransition(from, to, reduceMotion)`: short slide (1/8 of the screen) + fade for tab changes; used by MainActivity's `AnimatedContent`.
### AnimatedPopup.kt — `AnimatedPopup(visible) { rise -> ... }`: dim + panel fade, panel rises 8 dp; swallows touches while leaving; used by ScreenTimeBreakdown, WidgetMenu, TimeLimitPopup, CooldownPopup.
- **Last changed:** Phase 3

## data/settings/

### SettingsRepository.kt
- **Does:** all persisted settings (theme, **style**, dock, hidden, limit on/off + 3 times, **wait after limit (FEATURE 1B): `waitMinutes` (default 5 — the key's absence IS the migration, so updating users keep working) + `waitCustom` (sorted, filtered to 1-120)**, presets, blocker + window + message, widgetId) via DataStore Preferences. Change 2 added `replaceWidgetId(new)` (returns the previous id), `clearWidgetId()`, `clearWidgetIdIfDead(deadId)` (clears only if the saved id is still that one) and `currentWidgetId()`. FEATURE 1B setters: `setWaitMinutes` (coerced 1-120), `addWaitCustom` (distinct, sorted), `removeWaitCustom`.
- **Last changed:** Feature 1B (wait after limit)

## data/apps/

### AppRepository.kt — launchable app list (PackageManager, `<queries>` visibility), sorted by label.
### DockApps.kt — `effective(context, dockPkgs)`: the EFFECTIVE 4 dock apps (settings choice if 4 set, else fallback, filled to 4 with installed apps). Single source of truth used by HomeViewModel (dock) and MainActivity (Blocker.allowedDockApps).
- **Last changed:** Phase 3.1 + review fix 3

## data/usage/

### UsageRepository.kt — UsageStatsManager: permission check (`hasUsageAccess`), today total + per-app map, `format(ms)`.
- **Last changed:** Phase 6

## data/db/

### AppDatabase.kt — Room: `AppCooldown(packageName PK, cooldownUntilMillis)`, CooldownDao, singleton DB `focuslauncher.db`.
- **Watch out:** cooldowns survive reboot because they live in Room.
- **Last changed:** Phase 8.1

## blocker/

### LimitRules.kt — NEW (BUG 1 fix, E-133). Pure timing rules, no Android APIs, JVM-tested in LimitRulesTest.kt: cooldown left/active (stale rows never block), session deadline (start + limit), limitReached (fires only at/after the deadline), cooldown end (session end + wait minutes), parseWaitMinutes (FEATURE 1B validation, whole minutes 1-120).
### LimitController.kt — E-133 session model: `arm()` only arms; the session starts when the armed app reaches the foreground (deadline anchored there, fallback alarm rescheduled); leaving early (real app switches only) OR a late alarm ends the session and starts the cooldown; the deadline closes the app. FEATURE 1B: the cooldown length is the `waitMinutes` setting, not the limit. FEATURE 1A: `limitReached` StateFlow (pkg, used, wait, unlock time) drives the pop-up; `turnOff(context)` clears armed sessions + all cooldowns and saves limit off. BUG 2: HOME/toast only when ScreenGuard.canAct.
### EventFilter.kt — E-133: `TRANSIENT_PACKAGES` (permission controllers, keyguard, Samsung AOD, phone/dialer/telecom/in-call, emergency) added to `isIgnored` — transient system windows no longer count as "left the app"; keyboard and systemui as before.
### Blocker.kt — BUG 2 (E-134): every action gated by `ScreenGuard.canAct` (screen on AND unlocked); new `alwaysAllowed` set (AOD, keyguard, phone/dialer/telecom/in-call, emergency — own app/systemui/IME as before); 1-second per-package debounce on HOME and shade dismissal; `enforceNow` does nothing when the guard blocks or the launcher is already in front.
### ScreenGuard.kt — NEW (BUG 2 fix, E-134): `canAct(context)` = `PowerManager.isInteractive && !KeyguardManager.isKeyguardLocked` (fallback true on error).
### BlockState.kt — `isActive` StateFlow + block `message`; registers escape-hatch reset hooks. Timer hook also stops the service and clears its saved state.
### EventFilter.kt — shared window-event filter (review fix 7): `isKeyboard()` (any enabled IME via InputMethodManager + default-IME fallback) and `isIgnored()` (keyboard + com.android.systemui). Used by Blocker and LimitController; our own launcher is NOT ignored so Home still counts as leaving. Default IME is cached with the IME list and matched exactly (no substring match).
### Blocker.kt — Phase 9 enforcement: dock-only allowlist, closes other apps (HOME), dismisses the shade, blocks Settings/installer screens, keeps IME alive (via EventFilter). Tracks `lastApp`; `enforceNow()` closes the open app when a block starts; emergency-dialer windows (class contains "Emergency" / com.android.emergency) are never closed (SPEC §8, AGENTS §5.2).
### BlockWindows.kt — pure block-window maths (no Android APIs; JUnit-tested in app/src/test/.../blocker/BlockWindowsTest.kt): `plan(zone, nowMillis, startMin, endMin)` returns active-now + the START/END instants; handles midnight-crossing windows (yesterday's window checked) and DST days via per-day LocalDates (never +/- 24 h).
### BlockScheduler.kt — daily window alarms via BlockWindows.plan: when active exactly one END (this window's end) + next START; otherwise next START + its END; re-schedules itself; escape-hatch hook cancels everything. schedule() is serialised by a Mutex, refreshes allowedDockApps + message (so a restarted process enforces correctly), takes an `onDone` callback (receivers use goAsync); onStart() calls Blocker.enforceNow(); the DEBUG_UNLOCK hook also switches the blocker OFF in settings.
### LimitController.kt — superseded: see blocker/ section above (E-133 session model + FEATURE 1A/1B + BUG 2 guards).
### EmergencyReset.kt — registry run by the debug DEBUG_UNLOCK receiver; every feature registers a hook. `runAll()` first touches BlockState/BlockScheduler/LimitController so their hooks exist even in a freshly started process.
- **Last changed:** Phase 9

## service/

### FocusTimerService.kt — **Change 3:** `ACTION_STOP` (was `ACTION_CLOSE`; companion `stop(context)` replaces `close`) runs `stopEverything()`: cancels the end alarm, silences sound + vibration, `FocusTimer.stop()`, clears the saved boot-restore state, removes the foreground and "done" notifications, stops the service; works running, paused and after finish with the alert playing; `@Synchronized` against `finish()`. The alert sets `FocusTimer.isAlerting` (before `start()`), cleared on completion/stop/destroy. Original notes: foreground countdown (specialUse FGS), silent notification, alarm sound + vibration + done notification at the end; persists end time for boot restore. Channels are created in `onCreate()` (not `init` — no Context there). **Re-review 2:** counts against a wall-clock end time (ticks 2×/s) + exact FINISH alarm so it survives phone sleep; alarm sound plays to the end (service stops on completion); vibration via VibratorManager (VIBRATE permission); paused timers restore as paused after a reboot. **Round 3:** ACTION_FINISH restores a due timer from saved state after a process kill (`restoreDueFromDisk`); vibration needs VIBRATE, which is pending owner approval and not in the manifest.
### FocusAccessibilityService.kt — TYPE_WINDOW_STATE_CHANGED only; logs foreground app (tag `FocusLauncher`), calls Blocker + LimitController. BUG 2 (E-134): while the screen is off or the keyguard is locked events are NOT forwarded (ScreenGuard guard); ACTION_SCREEN_ON / ACTION_USER_PRESENT / ACTION_USER_UNLOCKED receivers call `Blocker.enforceNow` to re-check after unlock. `onServiceConnected` registers them and calls BlockScheduler.schedule(); unregistered in `onDestroy`. Exposes `instance` for global actions.
### FocusTimer.kt — shared timer state (remainingSec / isRunning / isPaused / `isAlerting`). `totalSec` added. Pure Kotlin (JVM-testable): `stop()` clears everything incl. the alert flag, `reset()` clears only the countdown, `timerModeOf()` / `mode()` give IDLE / RUNNING / ALERTING.
- **Last changed:** Change 3

## receiver/

### BlockAlarmReceiver.kt — start/end block alarms → BlockScheduler. Uses goAsync until re-scheduling is done.
### LimitAlarmReceiver.kt — limit deadline alarm → LimitController.
### BootReceiver.kt — BOOT_COMPLETED: re-schedules block alarms + restores the running timer (trap T6). Also re-schedules on MY_PACKAGE_REPLACED, TIME_SET, TIMEZONE_CHANGED (timer restore only after boot).
### AdminReceiver.kt — DeviceAdminReceiver, uninstall protection; never self-activates.
- **Last changed:** Phase 11

## widget/

### WidgetHostManager.kt — AppWidgetHost (id 1024): start/stop listening, createView (guarded, null if the host throws), `launchPicker(activity)`, `saveChosen(new)` (saves the new id, THEN deletes the old widget), `discardId()` (frees an unused id), `removeCurrent()` (clear saved id + `deleteAppWidgetId`; area empty afterwards, no placeholder), `removeDead(id)` / `dropIfDead()` (clear a widget whose app is gone). Request codes: pick 5001, configure 5002, bind 5003.
### WidgetPickFlow.kt — picker (5001) → bind permission when the system still has to allow it (5003, `bindAppWidgetIdIfAllowed` then `ACTION_APPWIDGET_BIND`) → optional setup screen (5002) → save; cancel at any step frees the new id and keeps the old widget; pending ids saved across recreation; ignores results during a block.
### WidgetIds.kt — pure rules (no Android; unit-testable): `idToDeleteAfterReplace`, `shouldClearDead`, `isDead`.
### WidgetHostState.kt — `rememberWidgetId()` Compose state from DataStore.
- **Last changed:** Change 2

## Unit tests (app/src/test/, JVM only — `./gradlew test`)

### blocker/BlockWindowsTest.kt — block-window maths (see BlockWindows.kt above).
### blocker/LimitRulesTest.kt — NEW (E-133 + Feature 1B): no history allowed, limit fires only after the full limit, cooldown blocks exactly the chosen wait, reopen after cooldown allowed, restart during cooldown keeps it (absolute wall-clock end), stale rows never block, minutes↔ms conversion, custom wait validation (1-120).
### widget/WidgetIdsTest.kt — Change 4: id to delete after a change, dead-id clearing (never wipes a fresh pick), and a place → cancelled change → change → remove walk-through on a small fake store.
### service/FocusTimerTest.kt — Change 4: shared timer state after Stop while running, while paused and after finish with the alert playing; Tab 3 mode table; a new timer can start right after Stop.
- **Last changed:** Change 4

## Debug-only files (app/src/debug/)

### app/src/debug/java/dev/local/focuslauncher/receiver/DebugUnlockReceiver.kt
- **Does:** ESCAPE HATCH. `adb shell am broadcast -a dev.local.focuslauncher.DEBUG_UNLOCK -p dev.local.focuslauncher` ends every block, cooldown, alarm and timer via EmergencyReset.
- **Watch out:** must NEVER move to main source set. Verified absent from release APK.
- **Last changed:** Phase 7.1

### app/src/debug/AndroidManifest.xml
- **Does:** registers the receiver, debug builds only (wrapped in `<application>` — overlay rule).
- **Last changed:** Phase 7.1

## Manifest / resources

### AndroidManifest.xml
- **Does:** HOME intent-filter; permissions POST_NOTIFICATIONS, FOREGROUND_SERVICE(+SPECIAL_USE), RECEIVE_BOOT_COMPLETED, USE_EXACT_ALARM, PACKAGE_USAGE_STATS, `<queries>` launcher; services FocusAccessibilityService (BIND_ACCESSIBILITY_SERVICE) + FocusTimerService (specialUse); receivers Block/Limit/Boot/Admin.
- **Last changed:** Phase 11

### res/font/inter_{thin,light,regular,medium}.ttf — bundled Inter (UI.md §3).
### res/xml/accessibility_service_config.xml — window-state events only (trap T8).
### res/xml/device_admin.xml — Phase 11 policy: force-lock only.
### res/drawable/ic_lock_outline.xml — thin outline lock for the block state.
### res/drawable/ic_settings_outline.xml — thin outline gear (24 dp, white stroke, tinted in Compose) for the Tab 2 settings button.
### res/drawable/ic_launcher_{background,foreground}.xml + mipmap-anydpi-v26/*.xml — monochrome adaptive icon.
### res/values/{strings,themes}.xml — app name, accessibility description + black launch theme.
### docs/TEST-CHECKLIST.md — the combined owner test checklist (escape hatch first, then One UI 5.1 setup, then every phase).
### StyleParts.kt — shared look pieces: `stylePanel(colors, shape, fill, line, outlined)` (filled styles: fill + token border; open styles: no panel fill, border only when the token width is > 0 and the part is outlined or really filled — Minimal 0dp = none, Mono 1dp), `styleRowLine(colors)` (1dp divider under a row, open LINE styles only), `StyleToggle` (in SettingsUi.kt: Switch, or `[ on ]`/`[ off ]` text in Mono, same callback), `styleButtonHeight()`, `buttonCorner()` (100dp pill when the style uses pill buttons). `Style.kt` also has `TextStyle.styledFont()` (this style's font family; Inter except Mono) and `buttonLabel()` (`[ save ]` in Mono).

### Supreme (FL) touched files
- `ui/theme/Style.kt`: `Style.SUPREME` + its tokens entry. Nothing else changed.
