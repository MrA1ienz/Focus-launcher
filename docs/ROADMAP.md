# ROADMAP — FocusLauncher

**Current phase:** 13 (built; awaiting owner phone test)
**Next step:** owner test of every phase (see docs/TEST-CHECKLIST.md), then the 2026-12-09 review-fix re-test list
**Last updated:** 2026-12-18 (session: Bug 1 + Bug 2 fixed, Features 1A + 1B added per owner request — builds/tests green, tagged `before-limit-fix` … `after-limit-fix`, still not phone-tested)

Rules: do one step at a time, tick it `[x]` only when its "Done when" passes on the real phone, and commit after every tick.

**Unticked on purpose:** every step below is code-complete and compiles, but NOTHING has passed its "Done when" on the real phone yet — per the rules they stay `[ ]` and are marked "built, not phone-tested".

---

## Phase 0: Hello phone
- [ ] 0.1 Create the project by hand (Kotlin DSL, version catalog, Compose, M3, minSdk 33, package `dev.local.focuslauncher`) and the Gradle wrapper *(built, not phone-tested)*
- [ ] 0.2 Show "FocusLauncher" text on screen *(built, not phone-tested)*
**Done when:** `./gradlew installDebug` installs it and it opens on the phone.

## Phase 1: Be the home screen
- [ ] 1.1 HOME intent-filter, so it can be picked as the default Home app *(built, not phone-tested)*
- [ ] 1.2 Tab 1: large thin clock (live) + date, solid AMOLED-black background (see docs/UI.md and docs/ui/L01-home.png) *(built, not phone-tested)*
- [ ] 1.3 Bottom row with 4 hard-coded apps that open on tap *(built, not phone-tested)*
- [ ] 1.4 Empty placeholder boxes for "Screen time" and the widget area *(built, not phone-tested)*
**Done when:** pressing Home shows the launcher and all 4 apps open.

## Phase 2: Navigation
- [ ] 2.1 Swipe up → Tab 2 (empty screen for now) *(built, not phone-tested; gesture code reworked in review fix 2)*
- [ ] 2.2 Swipe right-to-left → Tab 3 (empty screen for now) *(built, not phone-tested; gesture code reworked in review fix 2)*
- [ ] 2.3 Swipe left-to-right → Camera opens *(built, not phone-tested; gesture code reworked in review fix 2)*
- [ ] 2.4 Back and Home always return to Tab 1 *(built, not phone-tested)*
**Done when:** every gesture goes to the right place, 10 times in a row.

## Phase 3: Search (Tab 2)
- [ ] 3.1 Load all launchable apps (name + icon) *(built, not phone-tested)*
- [ ] 3.2 Search box with keyboard opening automatically, live filtering, results as a 4-per-row tile grid (see docs/UI.md); first result highlighted, Enter opens it *(built, not phone-tested)*
- [ ] 3.3 Tap a result to open it *(built, not phone-tested)*
**Done when:** any installed app can be found and opened.

## Phase 4: Settings + saving
- [ ] 4.1 Settings screen (reached by a long-press on an empty part of Tab 1, or as decided with the owner) *(built, not phone-tested)*
- [ ] 4.2 DataStore setup *(built, not phone-tested)*
- [ ] 4.3 Theme: AMOLED (default) / Dark / Light, using the exact colours and Inter font from docs/UI.md, applied everywhere *(built, not phone-tested)*
- [ ] 4.4 Choose the 4 Tab 1 apps (replaces the hard-coded ones) *(built, not phone-tested; allowlist now via DockApps.effective, review fix 3)*
- [ ] 4.5 Hide apps from search *(built, not phone-tested)*
**Done when:** all choices survive a phone restart.

## Phase 5: Focus timer (Tab 3)
- [ ] 5.1 Timer UI: circle, presets 30/45, Start *(built, not phone-tested; Start crash fixed in review fix 1)*
- [ ] 5.2 Running state: Pause / Stop replace presets and Start *(built, not phone-tested; "Close" became "Stop" in Change 3)*
- [ ] 5.3 Foreground service so it keeps counting off-screen. Alert at the end *(built, not phone-tested)*
- [ ] 5.4 Presets add/edit/remove in settings *(built, not phone-tested)*
**Done when:** a 1-minute test preset finishes correctly with the screen off.

## Phase 6: Screen time box
- [ ] 6.1 Ask for / guide to "Usage access" *(built, not phone-tested)*
- [ ] 6.2 Show today's total on Tab 1 *(built, not phone-tested)*
- [ ] 6.3 Tap → per-app breakdown for today *(built, not phone-tested)*
**Done when:** the numbers are close to Samsung Digital Wellbeing.

## Phase 7: Accessibility foundation + ESCAPE HATCH
- [ ] 7.1 Debug-only DEBUG_UNLOCK receiver in `app/src/debug/` (see AGENTS.md §5). Test it *(built, not phone-tested)*
- [ ] 7.2 AccessibilityService that only *detects* the foreground app and logs it (no blocking) *(built, not phone-tested)*
- [ ] 7.3 In-app setup guide: restricted settings → Accessibility on *(built, not phone-tested)*
**Done when:** `adb logcat -s FocusLauncher` names every app you open, and DEBUG_UNLOCK responds.

## Phase 8: App usage limit
- [ ] 8.1 Room database: app + cooldown-until time *(built, not phone-tested)*
- [ ] 8.2 "How much time?" pop-up for apps opened from search (5/15/30 from settings) *(built, not phone-tested)*
- [ ] 8.3 Countdown, then close the app (send to Tab 1) *(built, not phone-tested; alarm PendingIntent per app, review fix 8)*
- [ ] 8.4 Cooldown = chosen time, starting when the user leaves the app (even early) *(built, not phone-tested; keyboard/shade no longer count as leaving, review fix 7)*
- [ ] 8.5 A blocked app shows "blocked for X more minutes" and doesn't open *(built, not phone-tested)*
- [ ] 8.6 Settings: on/off switch, edit the 3 times. Tab 1 apps excluded *(built, not phone-tested)*
**Done when:** choose 1 min → the app closes after 1 min → it refuses to open for 1 more minute.

## Phase 9: App blocker
- [ ] 9.1 Settings: start/end time (12 h max), custom message, on/off *(built, not phone-tested; save path reworked in review fixes 4-5)*
- [ ] 9.2 Exact alarms start and end the block every day *(built, not phone-tested; midnight-crossing reworked in review fix 6)*
- [ ] 9.3 During a block: only Tab 1 apps. Other apps closed. Tabs 2/3 locked *(built, not phone-tested; dock allowlist via DockApps.effective, review fix 3)*
- [ ] 9.4 Widget area shows the custom message *(built, not phone-tested)*
- [ ] 9.5 Close the pull-down instantly (**test on the lock screen too**) *(built, not phone-tested)*
- [ ] 9.6 Block phone Settings and uninstall screens *(built, not phone-tested)*
- [ ] 9.7 Lock launcher settings during a block *(built, not phone-tested)*
**Done when:** a 5-minute test block does all of the above and ends on time.

## Phase 10: Survive restarts
- [ ] 10.1 Boot receiver restores blocks, cooldowns, alarms and the timer *(built, not phone-tested; midnight blocks reworked in review fix 6)*
- [ ] 10.2 Owner checks Samsung battery: Unrestricted, not sleeping
**Done when:** reboot mid-block and the block is still active afterwards.

## Phase 11: Uninstall protection
- [ ] 11.1 DeviceAdminReceiver + an activation screen *(built, not phone-tested)*
- [ ] 11.2 Deactivation blocked during a block (via the Settings block) *(built, not phone-tested)*
**Done when:** uninstalling is refused, and DEBUG_UNLOCK still works.

## Phase 12: Widget picker
- [ ] 12.1 Pick and host any widget in the Tab 1 widget area *(built, not phone-tested)*
**Done when:** the chosen widget shows and updates.

## Phase 13: Final polish
- [ ] 13.1 Compare every screen with docs/ui/ pictures and docs/UI.md, then fix differences *(built, not phone-tested)*
- [ ] 13.2 One week of daily use, fixing issues
- [ ] 13.3 **Remove the escape hatch** and build the release version
**Done when:** a full week with no surprises.

## Build-run notes (2026-12-09, full Phase 0-13 run)
- Everything above compiled with `./gradlew assembleDebug` after each step. **Nothing is phone-tested yet** - the owner tests at the end.
- 13.2 (one week of daily use) and 13.3 (remove escape hatch + release build) are **waiting for owner test** and were deliberately NOT done.
- Device Admin (Phase 11) is code + activation screen only; the owner activates it by hand, last.

## Review fixes (2026-12-09)
- Code review found 8 bugs; each fixed, built green and committed separately: 1 timer-service crash, 2 dead swipes, 3 dock/blocker allowlist mismatch, 4 save-then-schedule race, 5 steppers bypassing save, 6 midnight-crossing blocks lost on restart, 7 keyboard/shade cancelling limits, 8 shared limit PendingIntent. Each fix added an E-0xx entry to docs/ERRORS.md. Phone re-test list is in the owner's reply (fixes 1-8).

## Owner fixes (2026-12-11, tag `before-fixes`)
- Blocker start/end rows: label on its own line, both steppers in one row; must fit 360 dp at font scale 1.3.
- Widget: no placeholder when none is placed (area empty); add/change/remove from Settings → Widget using the system picker with the bind step; Change keeps the old widget until the new one is saved; dead ids cleared.
- Style setting: "Old" (the current look) is the default and only option; registry in `ui/theme/Style.kt` for adding a look later.
- All three built and JVM-tested (`assembleDebug`, `test`); phone test list is in the owner's reply.

## Styles (owner request, 2026-12-11)
- Settings → Style: Classic (default, = the look above) / Polished / Minimal / Mono, saved in DataStore, applies instantly, works with AMOLED/Dark/Light. Registry in `ui/theme/Style.kt`. Tags: `before-styles`, `after-classic`, `after-polished`, `after-minimal`, `after-mono` (zips in ~/Downloads). All four styles built + JVM-tested; not phone-tested (emulator does not attach on this host, E-STYLE-01/03).
