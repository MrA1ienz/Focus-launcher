# TEST-CHECKLIST — FocusLauncher full build, one combined list (roadmap order)

Run top to bottom. Block tests use 1–5 minutes, never hours.
Everything below is **built but untested** — nothing has run on the phone yet.

---

## 0. Install

```
cd ~/AndroidProjects/FocusLauncher
./gradlew installDebug
```

## 1. Escape hatch FIRST (before any block test)

Open a terminal with the phone connected and run:

```
adb shell am broadcast -a dev.local.focuslauncher.DEBUG_UNLOCK -p dev.local.focuslauncher
```

**See:** `I/FocusLauncher: DEBUG_UNLOCK received: clearing all blocks` in `adb logcat -s FocusLauncher`, and afterwards every block/cooldown/timer is gone (verify again after test 9 and 11).
Run it any time you are stuck. It exists in debug builds only.

## 2. Phone setup (one time) — exact One UI 5.1 paths

| # | What | One UI 5.1 path |
|---|---|---|
| 2.1 | Set as Home app | Settings → Apps → Choose default apps → Home app → **FocusLauncher** (press Home, pick FocusLauncher, "Always") |
| 2.2 | Usage access | Settings → Apps → FocusLauncher → Permissions → **Usage access** → Allow. (Or in-app: long-press home screen → Settings → Setup guide → 1. Usage access) |
| 2.3 | Allow restricted settings | Settings → Apps → FocusLauncher → tap **⋮** (top right) → **Allow restricted settings** (needed before 2.4; confirm with fingerprint/PIN) |
| 2.4 | Accessibility | Settings → Accessibility → Installed apps → **FocusLauncher app detection** → On → Allow |
| 2.5 | Notifications | Settings → Apps → FocusLauncher → Notifications → **On** (all three categories) |
| 2.6 | Battery unrestricted | Settings → Apps → FocusLauncher → Battery → **Unrestricted**. Then Settings → Battery and device care → Battery → Background usage limits → make sure FocusLauncher is **not** in "Sleeping apps" or "Deep sleeping apps" |
| 2.7 | Device admin | **LAST of all** (Phase 11): long-press home → Settings → Uninstall protection → Open activation screen → **Activate**. Only do this after everything else passes |

## 3. Phase 0–1 — Home screen
1. Press Home → FocusLauncher opens as the home screen (black, big thin clock).
2. Watch the clock update every minute; date under it.
3. Tap each of the 4 dock icons → each app opens. **See:** all 4 apps open; dock icons are grey (desaturated), no labels.
4. Top-right pill shows "SCREEN TIME / SET UP" before Usage access, and e.g. "2h 14m" after step 2.2.

## 4. Phase 2 — Gestures (repeat ~10×)
1. Swipe up on Tab 1 → Search screen.
2. From Tab 1 swipe right-to-left → Timer screen.
3. From Tab 1 swipe left-to-right → Camera app opens.
4. Press Back (or Home) from any tab → always returns to Tab 1.

## 5. Phase 3 — Search
1. Swipe up, type any app name. **See:** keyboard opened by itself; results as 4-per-row tile grid; first result highlighted.
2. Tap a tile → app opens. Type again, press Enter on keyboard → the **highlighted** app opens.

## 6. Phase 4 — Settings survive restart
1. Long-press an empty part of Tab 1 → Settings menu opens.
2. Settings → Theme → **Dark** → back: whole app turns dark grey.
3. Choose the 4 home apps: pick 4 different apps → dock changes.
4. Hide apps: hide one app → it's gone from search.
5. Restart the phone → **theme, dock and hidden apps are unchanged.**

## 7. Phase 5 — Focus timer
1. Swipe right-to-left → Timer: ring + "30 / 45" presets + Start.
2. Settings → Focus timer → Presets → **add a 1-minute preset**, back to Tab 3, tap "1", Start.
3. Lock/turn off the screen, wait 1 minute. **See:** alarm sound + vibration at the end, "Focus timer finished" notification; nothing gets locked (timer never blocks).
4. Repeat with Pause/Resume mid-count, then Stop → timer resets to the 30/45 presets (also try Stop while paused, and Stop while the end alert is playing).

## 8. Phase 6 — Screen time
1. Tap the screen-time pill. **See:** per-app list for today, biggest use first, total at the top.
2. Compare the total with Settings → Digital Wellbeing → today — should be close (± a few minutes).

## 9. Phase 8 — Usage limit (1-minute test)
1. First set a short limit: long-press home → Settings → Usage limit → Choice 1 → step down to **1 min**.
2. Swipe up, open an app that is **not** in the dock → **See:** pop-up "How much time do you want to use this?" with 1 / 15 / 30.
3. Pick 1 min → the app opens. After ~1 minute you are sent back to Tab 1.
4. Try to open the same app from search → **See:** "Blocked for 1 more minutes" and it does not open.
5. Wait ~1 minute → the app opens again.
6. Leave the app early (after ~20 s) → the cooldown still lasts the full 1 minute from when you left.
7. Open a dock app → **no pop-up, no cooldown** (dock apps are never limited).
8. Settings → Usage limit → Off → pop-ups stop. Run the **escape hatch** command → any running cooldown disappears.

## 9b. Usage-limit re-test after the 2026-12-18 fix (owner request)
1. Settings → Usage limit → Choice 1 = **2 min**; "Wait after limit" = **2 min**. Open a non-dock app → pick 2 min. **See:** the app stays open for the FULL 2 minutes (an app that shows a permission dialog on first open must NOT be closed at once — that was the bug). Then the pop-up: "You've used \<App\> for 2 min." / "Wait 2 min, until \<time\>." / settings hint, with **OK** and **Turn off usage limit**. OK closes it; the app cannot be reopened until the 2-minute wait ends.
2. "Wait after limit": the 2/5/10 rows + "Add custom time" (+) → type e.g. **7** → Save → "7 min" appears, tap it → ✓. Long-press it → removed. Typing 0, 121 or letters → Save greyed out ("Whole minutes from 1 to 120.").
3. Turn off from the pop-up: reach the limit again → "Turn off usage limit" → confirm "Turn off usage limits?" → **Turn off** → all cooldowns end immediately and Settings shows the limit as off.
4. Same pop-up while a block runs → the "Turn off usage limit" button must be **hidden** (only OK).
5. Blocker blink test: start a short block, press the power button, wait **2 minutes** — the screen must **stay off** (no wake/blink loop). Unlock during the block: non-dock apps still go home, the shade still closes, **no blinking**, AOD/lock screen behave normally.

## 10. Phase 9 — Blocker (5-minute test)
1. Settings → App blocker → set Start = ~5 minutes from now, End = 12 hours later (max), message e.g. "Focus!", On, Save.
2. When the window starts: **See:** widget area replaced by the outline lock + "Focus!".
3. Swipe up / left → **tabs 2 and 3 do not open.**
4. Long-press home → **settings does not open.**
5. Open any app outside the dock → immediately closed (back to Tab 1). Dock apps still work. The phone app also closes unless it's one of the 4 (lock-screen emergency calls still work — try from the lock screen).
6. Pull down the notification shade **while the screen is on and unlocked** → **it closes by itself instantly.** (Since the 2026-12-18 fix nothing acts while the screen is off or on the lock screen — that was the blink/wake bug.)
7. Open phone Settings or an uninstall screen (long-press app icon → Uninstall) → sent back to Tab 1.
8. Wait for the end time (or shorten it) → block lifts on time; blocker switch is usable again.
9. Run the **escape hatch** command mid-block → block ends instantly.
10. Try to switch the blocker **off while it is running** → switch is disabled.

## 11. Phase 10 — Survive restart
1. Start a block (5 min), then reboot the phone mid-block.
2. After reboot **See:** the block is still active (lock + message, other apps closed).
3. Also: start a 5-minute timer, reboot mid-count → the timer resumes with roughly the right time left.

## 12. Phase 11 — Uninstall protection (owner by hand, LAST)
1. Long-press home → Settings → Uninstall protection → Open activation screen → Activate (system dialog).
2. Try to uninstall FocusLauncher (long-press icon → Uninstall) → refused while admin is active.
3. Run the **escape hatch** command → it still works (admin is not touched by it).
4. To remove later (no block running): Settings → Security → More security settings → Device admin apps → FocusLauncher → Off → uninstall normally.

## 13. Phase 12 — Widget
1. Tap the "WIDGET AREA — tap to add a widget" box → system widget picker opens.
2. Pick any widget (e.g. Clock) → **See:** it renders and updates in the area. During a block it's replaced by the message.

## 14. Phase 13
1. Compare each screen with docs/UI.md (monochrome, Inter, no colour anywhere).
2. Use daily for a week (13.2). Only afterwards: 13.3 remove escape hatch + release build — **not part of this run**.

## 15. Changes 1-3 (2026-12-10) — gear on Tab 2, widget change/remove, Stop button
Install: `./gradlew installDebug`. Do these with the blocker OFF, then the last one with a short block.

**A. Gear on Tab 2**
1. Swipe up to Tab 2. **See:** a small grey gear at the right end of the search-field row.
2. Tap it. **See:** the Settings list (same as the Tab 1 long-press). Back arrow → you are on Tab 2 again.
3. Tab 1: long-press an empty part → Settings still opens.

**B. Widget: place, change, cancel, remove**
1. Tab 1 → tap "tap to add a widget" → pick a widget. **See:** it shows.
2. Long-press a quiet part of the widget. **See (best effort):** Change / Remove / Cancel menu. If nothing happens, that is expected for some widgets — use Settings instead.
3. Settings → WIDGET → **Change widget** → pick a different one. **See:** the new widget replaces the old.
4. Settings → WIDGET → **Change widget** → press Back in the picker. **See:** the old widget is still there.
5. Settings → WIDGET → **Remove widget**. **See:** the "tap to add" placeholder; the Settings card now says **Add widget** only.
6. Restart the launcher (swipe it away from Recents, or reboot, then press Home). **See:** still no widget (placeholder).
7. Optional: place a widget from an app you can uninstall, uninstall that app, press Home. **See:** the placeholder, not "Widget unavailable".

**C. Timer Stop**
1. Tab 3 → Start 30 → **Pause**. **See:** Resume + Stop side by side. Tap **Stop**. **See:** ring says Ready, presets 30/45 + Start. Pull down the shade: no timer notification.
2. Start 45 again straight away (no waiting). **See:** it counts down from 45:00.
3. Start a timer, Pause, then Stop **while paused**. **See:** back to presets; nothing left in the notification shade.
4. Add a 1-minute preset (Settings → Presets). Start it, wait for the end. **See:** alarm sounds, ring says "Done" with a single **Stop** button. Tap Stop. **See:** sound stops, presets return, "Focus timer finished" notification is gone.
5. Start a timer, Stop it, reboot the phone. **See:** no timer comes back.

**D. Settings stay locked in a block**
1. Blocker: set a 2-minute window starting now, Save. **See:** on Tab 1 the block message; no menu on long-press; swipe up does nothing (no Tab 2, so no gear). End the block with the window or `adb shell am broadcast -a dev.local.focuslauncher.DEBUG_UNLOCK -p dev.local.focuslauncher`.
