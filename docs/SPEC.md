# SPEC — FocusLauncher (final, agreed with owner)

The source of truth for *what* to build. Change it only on the owner's instruction.

## 1. Overview
A minimal, focus-oriented Android home-screen app (launcher) for personal use on a Samsung S20 FE (Android 13).
It has three screens ("tabs"), no full app list, a per-app time limit, a focus timer, and a scheduled App blocker.

## 2. Screens and gestures
- **Tab 1 (home):**
  - Large clock at the top.
  - **Screen time** box in the top right.
  - Widget area in the middle (may be empty).
  - Row of **exactly 4 apps** at the bottom (iPhone-dock style).
  - These 4 are the only apps shown without searching.
- **Swipe up from Tab 1 → Tab 2 (search).** Tab 2 has a small settings gear at the right end of the search-field row (opens the same Settings as the Tab 1 long-press; owner request, Change 1).
- **Swipe right-to-left from Tab 1 → Tab 3 (focus timer).**
- **Swipe left-to-right from Tab 1 → opens the Camera app.**
- Back / Home always returns to Tab 1.

## 3. Screen time box
- Like the iPhone's Screen Time: today's total phone use, reset at midnight.
- Tapping it opens a per-app breakdown for today.
- Needs the "Usage access" permission.

## 4. Widget area
- The user picks any installed widget. **Built last (Phase 12).** Until then, the area is empty.
- The widget can be **changed or removed** later (owner request, Change 2): Settings → Widget (Add / Change / Remove), and a long-press menu on the widget (best effort). A cancelled change keeps the old widget; a widget whose app was uninstalled is cleared and the "tap to add" placeholder returns. Locked during a block.

## 5. Tab 2: search
- Search box at the top. The phone's **normal keyboard** opens automatically.
- Matching apps shown below as a **grid of tiles** (icon with the name under it, 4 per row). The **first match is highlighted**, and pressing the keyboard's Enter/Search key opens it. Tap any tile to open it.
- Apps hidden in settings never appear.

## 6. App usage limit (apps opened from Tab 2 search)
- Opening an app from search first shows the pop-up **"How much time do you want to use this?"** with 3 buttons.
  - Defaults are **5, 15 and 30 minutes**, editable in settings.
- The session timer starts **when the limited app comes to the foreground**.
- When the session reaches the chosen time, the app is **closed automatically** (sent back to Tab 1) and a pop-up says which app was used for how long, how long to wait and when it unlocks ("You've used \<App\> for 15 min." / "Wait 5 min, until 14:32." / "You can turn usage limits off in Settings > Usage limit."). It has **OK** and **Turn off usage limit** — the turn-off asks once ("Turn off usage limits?", Cancel / Turn off), then ends every cooldown and saves the feature as off. While an App blocker window runs, the Turn-off button is hidden (settings are blocked then).
- After that, **the same app is blocked for the separate wait time** (Settings > Usage limit > "Wait after limit": 2, 5 or 10 minutes, plus custom times 1-120 min added with a "+" number input and removed with a long-press; default 5 min).
  - The cooldown applies to **that app only**.
  - Leaving the app early (a real app switch — permission dialogs, phone calls and other system windows do not count) also starts the wait.
  - It lasts the **full chosen wait time**.
- Trying to open a cooling-down app shows a message with the time remaining and doesn't open it.
- Tab 1 apps never get the pop-up or a cooldown.
- The whole feature can be **switched off in settings**.

## 7. Tab 3: focus timer
- A plain countdown timer. **It never locks anything.**
- Large circle showing the time left.
- Preset buttons, by default **30 min and 45 min**. More are added **in settings only** (no plus button on Tab 3).
- **Start** begins the countdown. Then **Pause** and **Stop** replace the presets and Start (owner request, Change 3: "Close" renamed "Stop"). **Stop** ends the timer completely at any moment (running, paused, or while the end alert plays) and returns to the presets; no confirm dialog.
- Keeps counting if the user leaves the screen or turns it off. Alerts at the end with sound/vibration.

## 8. App blocker (scheduled lock-down)
- Set in settings: **start time** and **end time**.
  - The window is at most **12 hours**.
  - It **repeats every day**.
  - It can be switched on/off, **except while a block is running.**
- While a block runs (and **only while the screen is on and unlocked** — nothing may act while the screen is off or the keyguard is locked, so the screen never blinks or wakes itself):
  - **Only the 4 Tab 1 apps work.**
  - Tab 2 and Tab 3 are locked.
  - Any other open app is closed immediately (the same app at most once per second; the launcher, system UI/keyguard, Samsung AOD, the keyboard, phone/dialer screens and the lock-screen emergency dialer are always allowed).
  - The **notification pull-down / quick settings** closes the moment it opens **while the screen is on and unlocked** (the former lock-screen shade-closing is gone — nothing acts while locked).
  - **Phone Settings** can't be opened. Opening it sends the user back to Tab 1.
  - **Deleting/uninstalling apps** is blocked.
  - **Launcher settings** are locked.
  - The widget area shows the user's **custom message**.
  - The Phone app works if it's one of the 4 Tab 1 apps; the dialer/in-call screens are always allowed, lock-screen emergency calls always remain possible.
- Must survive a phone restart (the block resumes).
- **Known gap (accepted):** a restart into Samsung "safe mode" can get around the block.

## 9. Launcher settings
- **Theme:**
  - AMOLED (pure black, **default**), Dark (dark grey) or Light.
  - Backgrounds are one solid colour.
  - Panels (Tab 1 app row, Tab 2 search box, Tab 3 preset buttons, etc.) are slightly darker than the background, or otherwise visibly separated.
- **Choose the 4 Tab 1 apps.**
- **Hide apps from search.**
- **Usage limit:** on/off, the 3 time choices, and the separate **wait after limit** (2/5/10 + custom 1-120, long-press to remove a custom one; default 5 min).
- **Focus timer presets:** add / edit / remove.
- **App blocker:** on/off, start time, end time (12 h max), custom message. All locked while a block runs.

## 10. Permissions the owner grants once (setup checklist)
1. Set FocusLauncher as the default Home app.
2. Usage access → FocusLauncher.
3. App info → ⋮ → **Allow restricted settings** (needed before Accessibility can be turned on for apps not from the Play Store, Android 13).
4. Accessibility → FocusLauncher service → On.
5. Notifications → allowed (for the timer).
6. Battery → **Unrestricted**, and not in "Sleeping apps" / "Deep sleeping apps."
7. Device admin → FocusLauncher (Phase 11).
- Already done by the owner: Edge panels off, no side-button app shortcut.

## 11. Look and feel
- Defined in `docs/UI.md`: pure monochrome (no colour), Inter font, large thin clock, greyscale app icons, same look as SimpleNotes. Reference screens are in `docs/ui/` (designed in Google Stitch).

## 12. Technical notes (how, for the AI)
| Feature | Android mechanism |
|---|---|
| Be the home screen | Activity intent-filter `MAIN` + `HOME` + `DEFAULT` |
| App list, icons, launch | `PackageManager` / `LauncherApps` |
| Camera swipe | `MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA` |
| Screen time | `UsageStatsManager` (`PACKAGE_USAGE_STATS`) |
| Detect the foreground app, close apps, close the pull-down, block Settings/uninstall | `AccessibilityService` (window-state events; `GLOBAL_ACTION_HOME`; `GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE`) |
| Exact block start/end | `AlarmManager` exact alarms (`USE_EXACT_ALARM`, fine for a sideloaded personal app) |
| Resume after reboot | `BOOT_COMPLETED` receiver re-schedules alarms and restores state |
| Timer / limit countdown | Foreground service (declare a foreground service type) + notification |
| Uninstall protection | `DeviceAdminReceiver` (Phase 11) |
| User-picked widget | `AppWidgetHost` / `AppWidgetManager` (Phase 12) |
