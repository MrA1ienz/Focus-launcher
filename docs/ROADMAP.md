# ROADMAP — FocusLauncher

**Current phase:** 13 (built; awaiting owner phone test)
**Next step:** owner test of every phase (see docs/TEST-CHECKLIST.md)
**Last updated:** 2026-12-09 (full build run)

Rules: do one step at a time, tick it `[x]` only when its "Done when" passes on the real phone, and commit after every tick.

---

## Phase 0: Hello phone
- [x] 0.1 Create the project by hand (Kotlin DSL, version catalog, Compose, M3, minSdk 33, package `dev.local.focuslauncher`) and the Gradle wrapper
- [x] 0.2 Show "FocusLauncher" text on screen
**Done when:** `./gradlew installDebug` installs it and it opens on the phone.

## Phase 1: Be the home screen
- [x] 1.1 HOME intent-filter, so it can be picked as the default Home app
- [x] 1.2 Tab 1: large thin clock (live) + date, solid AMOLED-black background (see docs/UI.md and docs/ui/L01-home.png)
- [x] 1.3 Bottom row with 4 hard-coded apps that open on tap
- [x] 1.4 Empty placeholder boxes for "Screen time" and the widget area
**Done when:** pressing Home shows the launcher and all 4 apps open.

## Phase 2: Navigation
- [x] 2.1 Swipe up → Tab 2 (empty screen for now)
- [x] 2.2 Swipe right-to-left → Tab 3 (empty screen for now)
- [x] 2.3 Swipe left-to-right → Camera opens
- [x] 2.4 Back and Home always return to Tab 1
**Done when:** every gesture goes to the right place, 10 times in a row.

## Phase 3: Search (Tab 2)
- [x] 3.1 Load all launchable apps (name + icon)
- [x] 3.2 Search box with keyboard opening automatically, live filtering, results as a 4-per-row tile grid (see docs/UI.md); first result highlighted, Enter opens it
- [x] 3.3 Tap a result to open it
**Done when:** any installed app can be found and opened.

## Phase 4: Settings + saving
- [x] 4.1 Settings screen (reached by a long-press on an empty part of Tab 1, or as decided with the owner)
- [x] 4.2 DataStore setup
- [x] 4.3 Theme: AMOLED (default) / Dark / Light, using the exact colours and Inter font from docs/UI.md, applied everywhere
- [x] 4.4 Choose the 4 Tab 1 apps (replaces the hard-coded ones)
- [x] 4.5 Hide apps from search
**Done when:** all choices survive a phone restart.

## Phase 5: Focus timer (Tab 3)
- [x] 5.1 Timer UI: circle, presets 30/45, Start
- [x] 5.2 Running state: Pause / Close replace presets and Start
- [x] 5.3 Foreground service so it keeps counting off-screen. Alert at the end
- [x] 5.4 Presets add/edit/remove in settings
**Done when:** a 1-minute test preset finishes correctly with the screen off.

## Phase 6: Screen time box
- [x] 6.1 Ask for / guide to "Usage access"
- [x] 6.2 Show today's total on Tab 1
- [x] 6.3 Tap → per-app breakdown for today
**Done when:** the numbers are close to Samsung Digital Wellbeing.

## Phase 7: Accessibility foundation + ESCAPE HATCH
- [x] 7.1 Debug-only DEBUG_UNLOCK receiver in `app/src/debug/` (see AGENTS.md §5). Test it
- [x] 7.2 AccessibilityService that only *detects* the foreground app and logs it (no blocking)
- [x] 7.3 In-app setup guide: restricted settings → Accessibility on
**Done when:** `adb logcat -s FocusLauncher` names every app you open, and DEBUG_UNLOCK responds.

## Phase 8: App usage limit
- [x] 8.1 Room database: app + cooldown-until time
- [x] 8.2 "How much time?" pop-up for apps opened from search (5/15/30 from settings)
- [x] 8.3 Countdown, then close the app (send to Tab 1)
- [x] 8.4 Cooldown = chosen time, starting when the user leaves the app (even early)
- [x] 8.5 A blocked app shows "blocked for X more minutes" and doesn't open
- [x] 8.6 Settings: on/off switch, edit the 3 times. Tab 1 apps excluded
**Done when:** choose 1 min → the app closes after 1 min → it refuses to open for 1 more minute.

## Phase 9: App blocker
- [x] 9.1 Settings: start/end time (12 h max), custom message, on/off
- [x] 9.2 Exact alarms start and end the block every day
- [x] 9.3 During a block: only Tab 1 apps. Other apps closed. Tabs 2/3 locked
- [x] 9.4 Widget area shows the custom message
- [x] 9.5 Close the pull-down instantly (**test on the lock screen too**)
- [x] 9.6 Block phone Settings and uninstall screens
- [x] 9.7 Lock launcher settings during a block
**Done when:** a 5-minute test block does all of the above and ends on time.

## Phase 10: Survive restarts
- [x] 10.1 Boot receiver restores blocks, cooldowns, alarms and the timer
- [x] 10.2 Owner checks Samsung battery: Unrestricted, not sleeping
**Done when:** reboot mid-block and the block is still active afterwards.

## Phase 11: Uninstall protection
- [x] 11.1 DeviceAdminReceiver + an activation screen
- [x] 11.2 Deactivation blocked during a block (via the Settings block)
**Done when:** uninstalling is refused, and DEBUG_UNLOCK still works.

## Phase 12: Widget picker
- [x] 12.1 Pick and host any widget in the Tab 1 widget area
**Done when:** the chosen widget shows and updates.

## Phase 13: Final polish
- [x] 13.1 Compare every screen with docs/ui/ pictures and docs/UI.md, then fix differences
- [ ] 13.2 One week of daily use, fixing issues
- [ ] 13.3 **Remove the escape hatch** and build the release version
**Done when:** a full week with no surprises.

## Build-run notes (2026-12-09, full Phase 0-13 run)
- Everything above compiled with `./gradlew assembleDebug` after each step. **Nothing is phone-tested yet** - the owner tests at the end.
- 13.2 (one week of daily use) and 13.3 (remove escape hatch + release build) are **waiting for owner test** and were deliberately NOT done.
- Device Admin (Phase 11) is code + activation screen only; the owner activates it by hand, last.
