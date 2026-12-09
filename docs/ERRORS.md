# ERRORS — every problem met, and how it was fixed

Never delete entries. Before fixing any new error, **search this file first**: it may have happened before.

## Entry format

```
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
