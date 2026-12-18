# ERRORS — every problem met, and how it was fixed

Never delete entries. Before fixing any new error, **search this file first**: it may have happened before.

## E-133 — 2026-12-18 — BUG: usage limit fired immediately ("used 15 min, now wait 15 min" at app open)
- **Symptom:** with a 15 min limit, opening a limited app closed it right away and every retry showed the full 15-minute cooldown. The deadline alarm maths checked out (absolute `System.currentTimeMillis() + duration` for `RTC_WAKEUP` — correct), wall clock was used consistently, no UsageStatsManager totals involved, and stale Room rows already coerced to "not active".
- **Where:** blocker/EventFilter.kt (isIgnored), blocker/LimitController.kt (onForeground / leaveAppEarly / enforceCooldown).
- **Cause (checklist item d — cooldown starting at app open):** `EventFilter.isIgnored` only filtered `com.android.systemui` and keyboards. Any TRANSIENT system window shown by the limited app — a runtime permission dialog (`com.android.permissioncontroller`), share sheet, Samsung overlay — fires `TYPE_WINDOW_STATE_CHANGED`, so `onForeground` treated it as "left the app" and `leaveAppEarly` started the FULL cooldown (equal to the limit) the moment the app opened. When the app's real window event arrived, `enforceCooldown` saw an active cooldown and sent HOME instantly. Net effect: opened → closed right away → "Blocked for 15 more minutes" ever after.
- **Fix:** (1) `EventFilter.TRANSIENT_PACKAGES` added to `isIgnored`: permission controllers, keyguard, Samsung AOD, phone/dialer/telecom/in-call/emergency — none of these count as leaving (a phone call no longer burns a session either). (2) Session model in `LimitController`: `arm()` only arms; the session timer starts when the armed app actually reaches the foreground (deadline re-anchored there, alarm rescheduled); leaving early OR after a late alarm ends the session and starts the cooldown; the deadline fallback now starts the cooldown in both cases (before, leaving just after the deadline with a late alarm silently escaped the cooldown). (3) All timing maths moved into the pure `blocker/LimitRules.kt` (no Android calls) with 11 JVM tests (`LimitRulesTest`): no history allowed, limit fires only after the full limit, cooldown blocks exactly the chosen wait, reopen after cooldown allowed, restart during cooldown keeps it (absolute wall-clock end in Room).
- **Avoid next time:** a window-state change is not an app switch — every transient/system window must be classified before it is allowed to end a session; and session state machines (arm → foreground → leave) belong in pure, unit-tested functions.

## E-134 — 2026-12-18 — BUG: screen blinked during a block; turning the screen off woke it again in a loop
- **Symptom:** during an App blocker window the screen blinked. When the user pressed the power button, the phone woke up, turned off again and repeated. The block logic itself worked.
- **Where:** service/FocusAccessibilityService.kt, blocker/Blocker.kt, blocker/LimitController.kt (HOME actions), blocker/ScreenGuard.kt (new).
- **Cause:** the enforcement had no screen-state guard. Samsung AOD (`com.samsung.android.app.aodservice`) and keyguard windows are not in any allowlist, so during a block every AOD/lock-screen window event ran `GLOBAL_ACTION_HOME`, which WAKES the screen — AOD event → HOME → screen wakes → sleeps → AOD event → … The block-start `RTC_WAKEUP` alarm (`BlockScheduler.onStart` → `Blocker.enforceNow`) could fire the same HOME while the screen was off. (Checked first: no `setTurnScreenOn`/`setShowWhenLocked`/`FLAG_TURN_SCREEN_ON`/`FLAG_KEEP_SCREEN_ON`/full-screen intents exist anywhere in the app, and no repeating wakeup alarm starts an Activity — the loop came purely from the accessibility reactions.)
- **Fix:** new `blocker/ScreenGuard.canAct` (`PowerManager.isInteractive && !KeyguardManager.isKeyguardLocked`). The AccessibilityService does not forward window events while the guard says "locked/off", and `Blocker.enforceNow`/`onForeground` return early. Re-check happens on ACTION_SCREEN_ON / ACTION_USER_PRESENT / ACTION_USER_UNLOCKED receivers (registered in `onServiceConnected`, unregistered in `onDestroy`). Always-allowed set extended: own package, systemui/keyguard, Samsung AOD, IME, phone/dialer/telecom/in-call, emergency screens, plus the 4 dock apps. Debounce: the same package triggers at most one action per second, and nothing happens when the launcher is already in front. `LimitController`'s HOME/toast are guarded too — the cooldown state is still written while the screen is off. Block start/end alarms keep waking the CPU but their receivers only update state and (re)schedule; they never start an Activity.
- **Avoid next time:** an accessibility reaction must always pass a screen-state guard first; system surfaces (AOD, keyguard, dialer) belong in an explicit always-allowed set, and any repeated global action needs a debounce. Note: the SPEC §8 "close the shade on the lock screen where possible" behaviour is intentionally gone with this fix (nothing acts while locked) — recorded in SPEC and AUDIT.

## E-130 — 2026-12-12 — Fix 5 — blocker Start/End labels against the card's top border
- **Symptom:** in the app blocker settings (Classic and every style) the "Start" and "End" labels sat right against the card's top border and were centred, not aligned with the steppers below.
- **Where:** ui/settings/BlockerSettingsScreen.kt (TimeRow).
- **Cause:** the rows' `Column` had no padding and centred its children; the card added none either.
- **Fix:** TimeRow's Column now has 16 dp padding all round and the label is left-aligned above the steppers. Values, steppers and all behaviour (12 h validation, save button) unchanged.
- **Avoid next time:** card content needs its own inset contract; a label above a control should be left-aligned with it unless designed otherwise.

## E-129 — 2026-12-12 — Fix 4 — Mono settings mixed boxed rows and dotted rows; long pairs overflow; "min" clipped
- **Symptom:** (a) in Mono settings some rows sat in boxes (the SettingsCard panel border) while others were dotted-leader lines; (b) "Uninstall protection" + "Device admin" wrapped onto a second line and ran into the box edge; (c) the usage-limit choice rows clipped "min" at the right edge.
- **Where:** ui/settings/SettingsUi.kt (MenuRow, SettingsCard), ui/settings/LimitScreen.kt (MinutesRow).
- **Cause:** (a) SettingsCard always drew `stylePanel` and Mono's 1 dp border width turned it into a box; MenuRow only drew the dotted leader when a value existed, so value-less rows looked different. (b) label and value were two unweighted texts in one row, so a long pair had nowhere to go. (c) MinutesRow gave the label a 16 dp padding but left the stepper flush against the card edge with no trailing inset.
- **Fix:** in Mono (`bracketed`) SettingsCard draws nothing (dotted rows only, no box); every Mono MenuRow has the dotted leader (to the row end when there is no value); a label+value pair longer than 24 characters switches to its own stacked layout (value on a second line) so it fits 360 dp at font scale 1.3; 8 dp gap added after every Mono row; MinutesRow now has 16 dp insets on both sides and the label ellipsises instead of pushing. Non-bracketed styles are unchanged.
- **Avoid next time:** a "row style" must be decided in one shared place per style; two unweighted texts side by side need a length guard at font scale 1.3.

## E-128 — 2026-12-12 — Fix 3 — dock's fourth app name cut off ("Aegis A")
- **Symptom:** in the text dock (Minimal/Mono/Supreme) the fourth app's name was truncated ("Aegis AR" read "Aegis A").
- **Where:** ui/home/HomeScreen.kt (TEXT dock branch).
- **Cause:** four unweighted `Box`es in an `Arrangement.SpaceBetween` row: with four long names the row overflowed and the last name was clipped; the `Text` had `maxLines = 1` but no ellipsis or shrink.
- **Fix:** each dock app gets an equal-width slot (`Modifier.weight(1f)` on the Row scope) and the name auto-shrinks to fit the slot (`TextAutoSize.StepBased`, min 9 sp, max = the style's list-text size). Classic's icon dock has no labels and is untouched.
- **Avoid next time:** "evenly spaced" rows with content of unknown width need weighted slots or measuring, not `SpaceBetween` alone.

## E-127 — 2026-12-12 — Fix 2 — running timer's seconds clipped at the right edge
- **Symptom:** in the running timer the last digit was cut off ("0:44:5" with a clipped 5); worse at font scale 1.3 and in Mono/Minimal where the style digits are 88/96 sp.
- **Where:** ui/timer/TimerScreen.kt.
- **Cause:** the digit `Text` had no width constraint (`softWrap = false` only), so at large sizes the text simply ran past the screen edge; the ring branch had no `maxLines` at all.
- **Fix:** one shared `TimerDigits` composable for all three timer modes: `maxLines = 1` plus `TextAutoSize.StepBased` (foundation) — the digits keep the style's size when they fit and shrink step by step when they do not; never clipped, never wrapped, in every style and font scale. The clock keeps its size (UI.md: never shrunk).
- **Avoid next time:** any text that must stay on one line needs a width constraint or an auto-size policy, not just `softWrap = false`. Build error met on the way: `TextAutoSize` lives in `androidx.compose.foundation.text`, not `androidx.compose.ui.text` (E-127b).

## E-132 — 2026-12-12 — sandbox build environment: JRE without javac, Maven Central 429, OOM with two JVMs
- **Symptom:** on the new sandbox: (a) `assembleDebug` failed with "Toolchain installation '/usr/lib/jvm/java-21-openjdk-amd64' does not provide the required capabilities: [JAVA_COMPILER]"; (b) dependency resolution failed intermittently — first as "Plugin [id: 'com.google.devtools.ksp' …] was not found", then explicit HTTP 429 (rate limit) from Maven Central; (c) `assembleRelease` (and any two concurrent builds) had the OOM killer take the Gradle daemon at ~1.2 GB RSS on the 4 GB host ("Gradle build daemon disappeared unexpectedly").
- **Where:** machine only — no project file changed for this.
- **Cause:** the sandbox ships a JRE, not a JDK; its shared egress IP is rate-limited by Maven Central; Gradle (1.5 GB, from this repo's gradle.properties) + Kotlin daemon (1 GB) + baseline usage exceeded memory.
- **Fix:** (a) Temurin JDK 21 at `/home/z/jdk`, builds run with `JAVA_HOME=/home/z/jdk`; (b) retry `./gradlew` — failures are transient and each cached artifact makes later runs immune; (c) one build at a time with `JAVA_HOME=/home/z/jdk ./gradlew ... -Dorg.gradle.jvmargs="-Xmx1100m -XX:MaxMetaspaceSize=384m" -Dkotlin.compiler.execution.strategy=in-process -Dorg.gradle.workers.max=1` (CLI -D overrides this repo's gradle.properties without editing it) and `./gradlew --stop` if daemons are left over.
- **Avoid next time:** machine problems, not app problems — none of this applies on the owner's laptop. local.properties / keystore.properties are machine-specific and gitignored.

## E-131 — 2026-12-12 — Fix 1 — screen-time pop-up: clock showed through the panel; package names instead of app names
- **Symptom:** the screen-time breakdown pop-up had no opaque background of its own, so the big clock and date showed through its text; rows showed raw package names ("permissioncontroller", "intelligence", "unifiedtp", "gms"); no divider lines between app rows (open styles drew none).
- **Where:** ui/home/ScreenTimeBreakdown.kt, ui/home/ScreenTimeViewModel.kt. (Code committed earlier the same day as "Fix 1 … (unverified: no build tools)"; verified and documented now.)
- **Cause:** in the open styles (Minimal/Mono/Supreme) `stylePanel` draws no fill, so the pop-up panel was transparent over the dim; the row text fell back to the package name; row dividers used `styleRowLine`, which open styles turn into nothing.
- **Fix:** the pop-up panel now always paints `colors.raised` under `stylePanel` (opaque in every style); the dim behind it is 88% black so the clock and date do not show through; `breakdown()` keeps only packages that have a launcher label (system-only packages disappear); unknown labels no longer fall back to the package name (they are filtered instead); rows get a real 1 dp divider via a local `rowDivider` in every style. Build + tests green now (`assembleDebug test`); still unverified on a phone (no device attached).
- **Avoid next time:** a pop-up that must be readable needs its own opaque background, not one inherited from `stylePanel`; an "unverified" commit still owes its docs entries the moment a build is possible.






## E-STYLE-03 (2026-12-11): Handoff audit — Classic regressions + Mono tokens in Inter
- **Error:** at HEAD, Classic (default) differed from `before-styles`: whole-screen rounded borders on Tab 2/Settings, square borderless search field and settings cards, square borderless pop-up panels. FL Mono clock/timer/title/listText still used Inter (`inter()` helper hard-codes Inter).
- **Cause:** Polished/Minimal commits replaced `.background(...)+.border(...)` with `stylePanel(...)` calls whose Classic branch added borders where none belonged (screen roots) and dropped shape/border where they belonged (field, cards, pop-ups).
- **Fix:** screen roots back to plain backgrounds; field/cards/pop-up inners restored through `stylePanel` with the token popup corner; open-style border now follows the token width; Mono text styles use `FontFamily.Monospace`.
- **Avoid next time:** after any shared-helper refactor, diff every screen against `before-styles` in the Classic path before calling it done.

## E-STYLE-02 (2026-12-11): `Unresolved reference 'Dp'` in Theme.kt
- **Error:** `:app:compileDebugKotlin` failed after making `LauncherColors` corner radii constructor parameters typed `Dp`.
- **Cause:** Theme.kt imported `dp` but not `androidx.compose.ui.unit.Dp`.
- **Fix:** added the import.

## E-STYLE-01 (2026-12-11): Emulator segfaults — no on-screen verification
- **Error:** `emulator -avd Pixel_8` exits with SIGSEGV (code 139) on this host in every tried configuration (default GPU, `-gpu swiftshader_indirect`, `-gpu off`, `-feature -Vulkan`, headless). Log: crash after "full startup", crashdata in /tmp/android-pc/emu-crash-37.3.10.db.
- **Cause:** host emulator/graphics-stack bug (AMD Radeon Vega 8 / RADV, emulator 37.3.10), not app code.
- **Fix:** none on this machine. All verification is `./gradlew assembleDebug` + `./gradlew test`; phone screenshots to be taken by the owner with `./gradlew installDebug`.

## Entry format

```
## E-xxx — YYYY-MM-DD — short title
- **Symptom:** what went wrong, seen from outside
- **Where:** file(s)
- **Cause:** the real reason
- **Fix:** what changed
- **Avoid next time:** the rule that would have caught it
```

## E-126 — 2026-12-11 — Style setting — MainActivity did not know StyleScreen
- **Symptom:** `./gradlew assembleDebug` failed: `Unresolved reference 'StyleScreen'` in MainActivity.kt:208.
- **Where:** MainActivity.kt imports.
- **Cause:** the new screen was added but its import was forgotten (this codebase imports each settings screen explicitly).
- **Fix:** added `import dev.local.focuslauncher.ui.settings.StyleScreen`; build green.
- **Avoid next time:** when adding a screen file that a route switch calls, add the import in the same edit.

## E-125 — 2026-12-11 — Blocker layout — `Modifier.width` does not exist here
- **Symptom:** the first attempt at the start/end layout used `Modifier.width(...)` and the Kotlin build failed (`Unresolved reference 'width'`).
- **Where:** BlockerSettingsScreen.kt.
- **Cause:** this Compose setup has no `width` import available in that file's imports; only `fillMaxWidth`/`height` were imported.
- **Fix:** the spacer was unnecessary; the label now sits above the one stepper row, so the width modifier was dropped. Build green.
- **Avoid next time:** prefer the layout (label on its own line) over fixed widths; if a size modifier is needed, import it and build before moving on.

## E-124 — 2026-12-10 — Change 3 — no way to stop a timer's end alert; Close could be squeezed out; Stop must cover every state
- **Symptom:** (a) when a timer finished, the screen jumped back to the presets, so there was no button to silence the alert (it played to the end of the ringtone); (b) the running screen put a full-width Pause button and the Close button in one Row, so Close was probably pushed out of the row (found by reading, not by running); (c) Close did not stop the alert/vibration or remove the "done" notification explicitly.
- **Where:** ui/timer/TimerScreen.kt, service/FocusTimerService.kt, service/FocusTimer.kt.
- **Cause:** the UI only had "idle" and "running" modes; Close only reset state and relied on `onDestroy` to silence the sound; `PrimaryButton` always used `fillMaxWidth()`.
- **Fix:** "Close" renamed "Stop" (`ACTION_STOP`); `stopEverything()` ends alarm, sound, vibration, state, boot-restore data, both notifications and the service (running, paused, or alert playing); new `FocusTimer.isAlerting` + `TimerMode` keep a lone Stop button visible while the alert plays; Pause/Resume and Stop are equal-width (`weight(1f)`).
- **Avoid next time:** a Stop/Cancel action must be written for EVERY state the thing can be in (running, paused, finished-but-still-alerting), and a UI mode needs a state flag, not just a guess from "is it running". Never put two `fillMaxWidth()` siblings in one Row.

## E-123 — 2026-12-10 — Change 2 — a placed widget could never be changed or removed; a dead widget stayed forever
- **Symptom:** once a widget was placed, the picker was only reachable from the empty placeholder, so the widget stayed until the app data was cleared. If the widget's app was uninstalled the area said "Widget unavailable" forever.
- **Where:** ui/home/HomeScreen.kt, widget/WidgetHostManager.kt (`removeCurrent` existed but nothing called it), data/settings/SettingsRepository.kt.
- **Cause:** only one entry point (the placeholder) started the picker; `createView` returning null was treated as a final state; a cancelled picker whose result carried no id leaked its allocated id.
- **Fix:** Settings "Widget" card (Add / Change / Remove) and a best-effort long-press menu on the widget; `saveChosen` saves the new id first and deletes the old widget only afterwards (cancel keeps the old one); a dead id is cleared (`removeDead`, only if it is still the saved id, so a fresh pick is never wiped); the picker's allocated id is remembered and freed on cancel; all of it refused during a block.
- **Avoid next time:** every "place a thing" feature needs a matching "change / remove" path, and a null from a lookup that can fail permanently must clean up its saved id. When clearing state asynchronously, clear only the value you checked (compare-and-clear), because another write may land in between.

## E-122 — 2026-12-10 — review round 5 — the blocker switch saved an invalid window (Fix B did not hold)
- **Symptom:** blocker OFF, window made 13 h on screen ("Fix the window first", Save greyed out): the "Block every day" switch could still be turned ON, which saved and scheduled the 13 h window (or a blank message). With the blocker ON and an invalid on-screen window, the switch could not be turned OFF.
- **Where:** ui/settings/BlockerSettingsScreen.kt (Switch `enabled`).
- **Cause:** the condition was inverted: `!enabled || valid` lets an OFF switch turn ON with any window and stops an ON switch from turning OFF.
- **Fix:** `enabled = !blockActive && (enabled || valid)`, plus a guard in `onCheckedChange` that never saves when turning ON with `!valid`.
- **Avoid next time:** read a switch condition for both states (OFF→ON and ON→OFF) and check each against the rule.

## E-121 — 2026-12-10 — review round 4 — onNewIntent would not compile; Back did not return to Tab 1
- **Symptom:** (a) `override fun onNewIntent(intent: Intent?)` does not match `ComponentActivity.onNewIntent(Intent)` in activity 1.9.x, so the build fails. (b) Back out of another app came back on the tab that was open (SPEC §2: "Back / Home always returns to Tab 1").
- **Where:** MainActivity.kt (onNewIntent, onStop); ui/settings/SetupScreen.kt and AdminSetupScreen.kt (system screens).
- **Cause:** (a) nullable parameter. (b) the reset ran only on a HOME intent, not when the launcher was left.
- **Fix:** (a) non-null `Intent`. (b) `onStop()` resets tab and settings page, except on rotation (`isChangingConfigurations`) and for the system screens the launcher opens on purpose (`MainActivity.expectSystemReturn`, set by Setup guide and the admin dialog).
- **Avoid next time:** overrides must match the framework signature exactly; a "come back to Tab 1" rule belongs to leaving, not only to HOME.

## E-117 — 2026-12-10 — review round 3 — a finished timer lost its alert after the process was killed
- **Symptom:** a timer whose process was killed while it ran never alerted at its end. The end alarm found no in-memory state and only stopped the service.
- **Where:** service/FocusTimerService.kt (ACTION_FINISH).
- **Cause:** the end state existed only in memory; the saved prefs were ignored.
- **Fix:** `restoreDueFromDisk()` rebuilds a due, unpaused timer from the saved end time and finishes it (sound, vibration, notification).
- **Avoid next time:** any state needed at a future alarm must be readable after a process restart.

## E-118 — 2026-12-10 — review round 3 — VIBRATE and junit added without the owner's OK
- **Symptom:** docs said "owner OK given" for VIBRATE; the owner never approved it. junit was also added without approval.
- **Where:** docs/DEPENDENCIES.md, docs/ERRORS.md (E-016), app/src/main/AndroidManifest.xml.
- **Fix:** VIBRATE removed from the manifest and from DEPENDENCIES §6; a "Pending owner approval" section lists junit and the vibration. The false wording is gone.
- **Avoid next time:** never write an approval into the docs without the owner's words in this conversation.

## E-119 — 2026-12-10 — review round 3 — settings page reappeared after a block; tab reset after a block
- **Symptom:** a settings page open when a block started came back when the block ended. A tab open at block start (e.g. Focus timer) reappeared when the block ended.
- **Where:** MainActivity.kt (RootScreen).
- **Cause:** the block only hid the settings and forced the displayed tab, but the stored route and tab were never reset.
- **Fix:** `LaunchedEffect(blockActive)` clears `settingsRoute` and sets `currentTab = 0` when a block starts.
- **Avoid next time:** if the UI hides a state during a mode, reset that state when the mode starts, not only when it is shown.

## E-120 — 2026-12-10 — review round 3 — returning from a system screen and rotation lost the open page
- **Symptom:** Setup guide → "Open" (system Usage access) → back landed on Tab 1; rotation did the same.
- **Where:** MainActivity.kt (onResume, no saved state).
- **Cause:** `onResume()` reset the tab and route on every resume, and nothing was saved across recreation.
- **Fix:** the reset moved to `onNewIntent` (real HOME press, singleTask); tab and route saved in `onSaveInstanceState` and restored in `onCreate`.
- **Avoid next time:** use onNewIntent for "user pressed Home", not onResume, which also runs after any system screen.

## E-116 — 2026-12-10 — review round 2 — twelve defects found by the code review
All fixed in one pass. Each line: symptom → fix → lesson.
- **E-105 block start left the open app usable** (Blocker only reacts to window changes) → `Blocker.enforceNow()` from `BlockScheduler.onStart()`. *Enforce on state change, not only on the next event.*
- **E-106 emergency dialer could be closed during a block** (no exemption; SPEC §8 / AGENTS §5.2 / T9) → windows whose class contains "Emergency" (or com.android.emergency) are never closed. Settings (incl. Developer options) stay blocked per SPEC §8; AGENTS §5.2 mentions Developer options while debugging: DEBUG_UNLOCK is the way out. *Owner may decide otherwise.*
- **E-107 DEBUG_UNLOCK incomplete** (hooks registered lazily in object init → none in a fresh process; blocker stayed enabled so the next schedule() re-locked) → `EmergencyReset.runAll()` touches the feature objects first; blocker hook also writes `blockerEnabled=false`; timer hook stops the service. *Escape hatches must not depend on what happened to be initialised.*
- **E-108 block not restored after a process restart / app update / clock change** → `schedule()` on accessibility-service connect; BootReceiver also handles MY_PACKAGE_REPLACED/TIME_SET/TIMEZONE_CHANGED; schedule() also refreshes allowedDockApps + message; receivers use goAsync; schedule() serialised by a Mutex. *Every entry point to the process restores the state it needs.*
- **E-109 Tab 1 apps got the limit pop-up before the dock was configured** (SearchScreen used the raw setting) → `DockApps.effective`. *Same lesson as E-013.*
- **E-110 Tab 2 / Tab 3 stayed open when a block started** → tab forced to 0 while a block is active; long-press settings ignored during a block.
- **E-111 timer stopped counting while the phone slept** (sum of delay()s; no wake lock) → wall-clock end time + exact FINISH alarm. *Never count time by adding up delays.*
- **E-112 timer alert broken** (VIBRATE permission missing → SecurityException swallowed; ringtone released by onDestroy right after start) → VIBRATE added (DEPENDENCIES §6), VibratorManager, `MediaPlayer.create(..., AudioAttributes, ...)`, service stops on completion.
- **E-113 cooldown only enforced in search** → LimitController closes a cooling-down app opened any way (notification, Recents) and shows a toast. A deadline for an app that is not in front no longer sends HOME.
- **E-114 blocker switch OFF saved unvalidated start/end/message** → `disableBlockerAndSchedule()` flips only the flag.
- **E-115 paused timer restored wrongly after reboot** (KEY_PAUSED never read) → paused timers store remaining seconds and restore paused. **Also:** blocker hour stepper said "min" (`StepperValue(unit)`).
- **Other latent fixes:** icon/app-list loading moved off the main thread (MainActivity, HomeViewModel, SearchViewModel, ScreenTimeViewModel); IME match is exact (was substring); widgets with a config screen are configured, unused picker ids freed; AppLauncher no longer crashes if a launch fails and a limit is armed only for launchable apps; timer ring uses the running timer's length; Start only for a preset that still exists.
- **Not changed (by design / needs the owner):** the 4 dock apps are stored as a set so their on-screen order is not the pick order; limit deadlines are in memory (a killed process forgets an armed limit); AdminReceiver declares `force-lock` though only uninstall protection is needed.
- **Not built:** no Android SDK in the review sandbox — run `./gradlew test assembleDebug` first.

## E-104 — 2026-12-10 — re-review fix D — DST breaks the day maths
- **Symptom (potential):** day stepping with a fixed 24 h constant (DAY_MS) drifts the START/END alarms by an hour on a 23- or 25-hour DST day.
- **Where:** blocker/BlockWindows.kt.
- **Cause:** fixed 24 h arithmetic ignores clock changes.
- **Fix:** `BlockWindows.plan(zone, nowMillis, startMin, endMin)` builds candidate windows per LocalDate (yesterday, today, tomorrow) and converts each with `atZone(zone)`; no DAY_MS. Tests for Europe/London 2026-03-29 (clocks forward). Known edge: a window that STARTS inside the skipped hour (01:00-02:00 that day) is mapped forward by the zone.
- **Avoid next time:** never step days with a fixed 24 h constant; use LocalDate arithmetic + per-day zone conversion.

## E-103 — 2026-12-10 — re-review fix C — no real tests for the block times
- **Symptom:** window maths was only "tested" by `selfTest()` (no real test runner) and one expectation was wrong: for 22:00-06:00 at 23:00 the next START is TOMORROW 22:00, not today.
- **Where:** blocker/BlockWindows.kt (selfTest, now removed) / app/src/test/.../blocker/BlockWindowsTest.kt.
- **Fix:** `junit:junit 4.13.2` as `testImplementation` only (catalog + app/build.gradle.kts + DEPENDENCIES.md). BlockWindowsTest covers 22:00-06:00 @ 23:00/02:00/07:00, 09:00-21:00 @ 08:00/12:00/22:00, an exact 12 h window, DST, and "exactly one START + one END, all in the future" per case (each case planned in the same zone as its timestamp). selfTest() removed.
- **Avoid next time:** rules maths gets JVM unit tests with real assertions.

## E-102 — 2026-12-10 — re-review fix B — blocker switch bypassed the validity check
- **Symptom:** the "Block every day" switch could save an invalid window (> 12 h) or a blank message.
- **Where:** ui/settings/BlockerSettingsScreen.kt.
- **Fix:** switch is enabled only when `!blockActive && (!enabled || valid)`: turning OFF is always allowed (unless a block runs), turning ON needs a valid window. Grey "Fix the window first" note. The switch still uses `saveBlockerAndSchedule` (no DataStore race).
- **Avoid next time:** every save path passes the same validity gate as the Save button.

## E-101 — 2026-12-10 — re-review fix A — a block never ended on its own
- **Symptom:** during an active block the END alarm never fired.
- **Where:** blocker/BlockScheduler.kt.
- **Cause:** when active, schedule() set the END alarm twice with the same PendingIntent (code 3001 + END action); FLAG_UPDATE_CURRENT made tomorrow's END overwrite this window's END.
- **Fix:** active → one END (this window's end) + next START; idle → next START + its END. onEnd() re-schedules the following window.
- **Avoid next time:** two alarms with the same PendingIntent cannot coexist.

---

## E-001 — YYYY-MM-DD — Phase X.Y — <short name>
- **Symptom:** what the owner saw (exact error text, or the wrong behaviour).
- **Where:** command / screen / file.
- **Cause:** the real reason.
- **Fix:** what was changed (files).
- **Avoid next time:** one-line lesson.
```

---

## Known traps (written in advance; check these first)

| # | Trap | What happens | Prevention |
|---|---|---|---|
| T1 | **Restricted settings** (Android 13, sideloaded app) | The Accessibility toggle for FocusLauncher is greyed out | Owner: App info → ⋮ → "Allow restricted settings," then turn Accessibility on |
| T2 | **Samsung battery saving** | Blocker/timer silently stops after a while | Battery → Unrestricted. Not in Sleeping / Deep sleeping apps |
| T3 | **Foreground service type** (targetSdk 34+) | Crash when starting the timer service | Declare `android:foregroundServiceType` (e.g. `specialUse` with its `<property>`) and the matching permission |
| T4 | **Notification permission** (Android 13) | Timer notification never shows | Request `POST_NOTIFICATIONS` at runtime |
| T5 | **Exact alarms** | Block starts minutes late | Use `setExactAndAllowWhileIdle` + `USE_EXACT_ALARM` permission |
| T6 | **Alarms lost on reboot** | No block after a restart | `RECEIVE_BOOT_COMPLETED` receiver re-schedules everything (Phase 10) |
| T7 | **Package visibility** (Android 11+) | App list is empty or missing apps | `<queries>` with a `MAIN/LAUNCHER` intent in the manifest |
| T8 | **Accessibility event flood** | Phone lags | Only listen to `TYPE_WINDOW_STATE_CHANGED`. Keep the handler fast |
| T9 | **Blocking the wrong thing** | The launcher closes itself, the keyboard or system UI in a loop | Always allow: own package, keyboard (IME), lock screen/system UI except the pull-down, dialer emergency screen |
| T10 | **Device Admin lock-out** | Can't uninstall even from the laptop | Phase 11 only. Keep DEBUG_UNLOCK. Deactivate admin in Settings outside a block |
| T11 | **Samsung uninstall paths** | An app gets deleted during a block | Block Settings + package-installer screens (Google *and* Samsung package names: check with logcat in Phase 7) |
| T12 | **Gradle / JDK mismatch** | Build fails with a "requires Java 17/21" style error | Use JDK 21 (`java -version`); set `JAVA_HOME` if several are installed |
| T13 | **Phone not detected** | `adb devices` empty or "unauthorized" | Install `android-tools`, replug, accept the prompt on the phone, try another cable/port |

---

## Error log
## E-018 — 2026-12-09 — review fix 8 — all limit alarms shared one PendingIntent
- **Symptom:** arming a time limit on a second app silently replaced the first app's close alarm, so the first app never closed at its deadline.
- **Where:** blocker/LimitController.kt (pendingIntent).
- **Cause:** every alarm used requestCode 2001 and extras do NOT make PendingIntents differ — one PendingIntent object shared by all apps, overwriting each other.
- **Fix:** per-app requestCode (`pkg.hashCode()`) plus a per-app data Uri (`focuslauncher://limit/<pkg>`). The emergency reset (DEBUG_UNLOCK) now cancels every armed app's alarm individually (it walks the armed-package set before clearing it).
- **Avoid next time:** PendingIntents are keyed by requestCode + Intent (action/data/categories/component); differentiate per target explicitly.

## E-017 — 2026-12-09 — review fix 7 — keyboard or notification shade cancelled a time limit
- **Symptom:** typing in the limited app, or pulling down the notification shade, started the cooldown as if the user had left the app.
- **Where:** blocker/LimitController.kt (onForeground), shared rule with Blocker.kt.
- **Cause:** LimitController treated ANY window-state change as "left the app"; keyboard and systemui windows are window changes too.
- **Fix:** new shared `blocker/EventFilter.kt`: `isKeyboard()` = any package in `InputMethodManager.enabledInputMethodList` (cached 10 s) plus the Secure-settings default IME fallback; `isIgnored()` = systemui + isKeyboard. LimitController returns early on ignored packages WITHOUT updating `lastForeground`, so the app is still "current" when the keyboard closes. Our own launcher package is deliberately NOT ignored, so going Home still counts as leaving. Blocker now uses the same `isKeyboard` rule (replacing its DEFAULT_INPUT_METHOD-only check).
- **Avoid next time:** window-state events are noisy; one shared filter decides what counts as an app switch.

## E-016 — 2026-12-09 — review fix 6 — a block crossing midnight was lost after a restart
- **Symptom:** a block like 22:00-06:00 was not active after a reboot that happened between 00:00 and 06:00.
- **Where:** blocker/BlockScheduler.kt.
- **Cause:** the scheduler only checked the window that STARTED TODAY. After midnight, the active window is the one that started yesterday, so `activeNow` came out false and no end alarm was set.
- **Fix:** new pure `blocker/BlockWindows.kt` (`plan(nowMillis, startMin, endMin, zone, today)`): checks yesterday's window AND today's; the active one gets the END alarm, the next daily START alarm is scheduled correctly. BlockScheduler uses it. (Later superseded by E-101..E-104: selfTest() replaced by real JUnit tests, signature now `plan(zone, nowMillis, startMin, endMin)`.)
- **Avoid next time:** daily windows crossing midnight always need a "yesterday's window" check; keep that logic in pure functions so it can be checked without a phone. Real JUnit tests need `junit` added to DEPENDENCIES.md (owner OK pending).

## E-015 — 2026-12-09 — review fix 5 — time steppers saved (and broke the limit/reschedule rules) on every tap
- **Symptom:** tapping the start/end steppers saved immediately (bypassing the 12 h check) and re-scheduled alarms on every tap; a 13-hour window could be persisted.
- **Where:** BlockerSettingsScreen.kt (start/end TimeRows).
- **Cause:** the steppers called `vm.setBlocker(...)` on every tap — saving without validation and without going through the FIX 4 save-then-schedule path.
- **Fix:** steppers only update the on-screen values. Saving happens only via the Save button, which is disabled while the window is over 12 h or 0 minutes (start = end wraps to 24 h), and saving uses `saveBlockerAndSchedule` (write, then schedule).
- **Avoid next time:** one save path per settings screen; transient controls (steppers, text fields) never write to DataStore directly.

## E-014 — 2026-12-09 — review fix 4 — turning the blocker on scheduled the OLD times
- **Symptom:** switching the blocker on (or saving) started the block at the previously saved window, not the one on screen.
- **Where:** BlockerSettingsScreen.kt + SettingsViewModel.kt.
- **Cause:** `vm.setBlocker(...)` is an async DataStore write; `BlockScheduler.schedule()` was called immediately and read the OLD settings (classic write/read race).
- **Fix:** new `SettingsViewModel.saveBlockerAndSchedule(...)` — the only path for blocker changes: `repo.setBlocker(...)` (suspend, waits for the write), then `BlockScheduler.schedule(...)`. Used by the on/off switch and the Save button.
- **Avoid next time:** never schedule from settings that were just written asynchronously; suspend-write first, then schedule, in one function.

## E-013 — 2026-12-09 — review fix 3 — a block closed the 4 home apps when none were chosen
- **Symptom:** with the dock never configured, a running block closed even the 4 apps shown in the dock.
- **Where:** MainActivity.kt (Blocker.allowedDockApps) vs HomeViewModel.kt (dock display).
- **Cause:** HomeViewModel showed a fallback dock when `settings.dockApps.size != 4`, but MainActivity fed the raw (empty) setting to the Blocker allowlist — two different "effective dock" definitions.
- **Fix:** new shared `data/apps/DockApps.effective(context, dockPkgs)` (settings choice if 4 are set, else the Phone/Messages/Browser/Camera fallback, always filled up to 4 with installed apps). HomeViewModel and MainActivity (Blocker.allowedDockApps) both use it.
- **Avoid next time:** one rule, one function — never duplicate "effective value" logic between display and enforcement.

## E-012 — 2026-12-09 — review fix 2 — swipes on Tab 1 almost never fire
- **Symptom:** swipe up / left / right from Tab 1 usually did nothing; only very long drags worked.
- **Where:** MainActivity.kt (Tab 1 gesture handling).
- **Cause:** every `dragAmount` event is only a few pixels, but the old code compared each single event with 120 px; no single event ever reached it.
- **Fix:** accumulate the total drag in `onDragStart → onDragEnd` (reset on start and cancel), decide the direction only in `onDragEnd` with an 80 dp threshold (`LocalDensity` px) or a fast short fling (< 250 ms over ≥ 30 dp); at most one action per swipe. up = Tab 2, right-to-left = Tab 3, left-to-right = camera.
- **Avoid next time:** threshold checks on drag gestures go in `onDragEnd` on the accumulated total, never per-event.

## E-010 — 2026-12-09 — review fix 1 — Focus timer crashes on Start
- **Symptom:** tapping Start on Tab 3 crashed the app instantly.
- **Where:** service/FocusTimerService.kt.
- **Cause:** the two notification channels were created in an `init` block, which runs before the Service has a Context; `getSystemService` threw.
- **Fix:** moved the channel creation into `onCreate()`. Checked the rest of the class: nothing else touches the Context before `onCreate` (onStartCommand, notification builder, persist all use `this` inside lifecycle callbacks).
- **Avoid next time:** never use `getSystemService` in a Service/Activity constructor or `init`; use `onCreate()`.

## E-011 — 2026-12-09 — review fix 0 — sandbox had no JDK / Android SDK
- **Symptom:** `./gradlew assembleDebug` failed: "Toolchain ... does not provide the required capabilities: [JAVA_COMPILER]", then "SDK location not found".
- **Where:** build machine (sandbox), not the project.
- **Cause:** the system JVM is a JRE (no javac) and no Android SDK was installed; local.properties pointed at the original laptop.
- **Fix:** installed Temurin 21.0.13 (/home/z/jdk) and Android cmdline-tools + platform android-37.2 + build-tools 37 + platform-tools (/home/z/android-sdk); set `JAVA_HOME=/home/z/jdk` for every build; local.properties now says `sdk.dir=/home/z/android-sdk` (machine-specific — on the owner's laptop restore their own path).
- **Avoid next time:** builds need a full JDK (javac) + the SDK listed in docs/DEPENDENCIES.md; check both before blaming the code.

## E-004 — 2026-12-09 — Phase 0.1 — KSP plugin not found
- **Symptom:** `Plugin [id: 'com.google.devtools.ksp', apply: false] was not found`.
- **Where:** root build.gradle.kts.
- **Cause:** plain `id(...)` in the root plugins block without a version.
- **Fix:** use the version-catalog alias: `alias(libs.plugins.ksp) apply false` (KSP 2.3.15, Kotlin 2.4.21).
- **Avoid next time:** always reference plugins through the catalog alias.

## E-005 — 2026-12-09 — Phase 4 — Kotlin compile OOM
- **Symptom:** `OutOfMemoryError: Java heap space` in compileDebugKotlin; one later run: "Gradle build daemon disappeared".
- **Where:** 4 GB sandbox, Gradle + Kotlin daemon together.
- **Fix:** `gradle.properties`: org.gradle.jvmargs=-Xmx1536m, kotlin.daemon.jvmargs=-Xmx1024m; `./gradlew --stop` between big builds.
- **Avoid next time:** on small machines cap both heaps; never run debug and release builds in parallel.

## E-006 — 2026-12-09 — Phase 7.1 — debug manifest overlay rejected <receiver>
- **Symptom:** AAPT: `unexpected element <receiver> found in <manifest>` for app/src/debug/AndroidManifest.xml.
- **Cause:** overlay manifests must mirror the main manifest's structure (elements go inside `<application>`).
- **Fix:** wrapped the DEBUG_UNLOCK receiver in `<application>`.
- **Avoid next time:** debug/release overlays are patches, not full manifests.

## E-007 — 2026-12-09 — Phase 0/1/5 — assorted Kotlin API mistakes (fixed on first build)
- **Symptom:** several one-line compile errors: `FontWeight.Regular` (does not exist; use `FontWeight.W400`), `detectTapGestures` unresolved in this Compose version (used `Modifier.combinedClickable` instead), bad `import androidx.compose.ui.text.font.FontFeatureSettings` (fontFeatureSettings is a TextStyle property, not a symbol), `collectAsStateWithLifecycle`/`GLOBAL_ACTION_HOME`/`APP_WIDGET_SERVICE` unresolved references (missing imports / wrong lookup: use `AccessibilityService.GLOBAL_ACTION_HOME`, `AppWidgetManager.getInstance(context)`), `mutableStateOf` delegates missing `getValue`/`setValue` imports.
- **Fix:** each replaced with the correct API as listed.
- **Avoid next time:** import `getValue`/`setValue` whenever using `by mutableStateOf`; check constant owners when a companion is involved.

## E-008 — 2026-12-09 — Phase 7 — strings.xml malformed
- **Symptom:** `Error: The markup in the document following the root element must be well-formed`.
- **Cause:** a script appended a new `<string>` AFTER `</resources>`.
- **Fix:** moved the string inside the root element.
- **Avoid next time:** never `cat >>` into XML files; edit the tree instead.

## E-009 — 2026-12-09 — trap table addition — compileSdkMinor
- **Symptom:** Compose BOM 2026.12 requires compileSdk 37.1+; `compileSdk = "android-37.2"` is not accepted (Int expected).
- **Fix:** `compileSdk = 37` + `compileSdkMinor = 2` in app/build.gradle.kts.
- **Avoid next time:** AGP 9 exposes minor platform versions via `compileSdkMinor`.
