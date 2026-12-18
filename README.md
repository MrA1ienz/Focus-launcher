<div align="center">

# FocusLauncher

A minimal Android home screen that shows the time, the date and four apps.

[Android](https://img.shields.io/badge/Android-13%2B-black?logo=android&logoColor=white) [Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-black?logo=kotlin&logoColor=white) [No Internet](https://img.shields.io/badge/Internet%20permission-none-black) [License: MIT](https://img.shields.io/badge/License-MIT-black)

<img src="docs/ui/screenshots/Screenshot%201.jpg" width="23%" alt="Home screen" /> <img src="docs/ui/screenshots/Screenshot%203.jpg" width="23%" alt="FocusLauncher screenshot" /> <img src="docs/ui/screenshots/Screenshot%204.jpg" width="23%" alt="FocusLauncher screenshot" /> <img src="docs/ui/screenshots/Screenshot%205.jpg" width="23%" alt="FocusLauncher screenshot" />

</div>

## Contents

- [About](https://claude.ai/chat/c89e120f-0d83-4f60-b99a-e6f6095e347f#about)
- [Features](https://claude.ai/chat/c89e120f-0d83-4f60-b99a-e6f6095e347f#features)
- [Styles](https://claude.ai/chat/c89e120f-0d83-4f60-b99a-e6f6095e347f#styles)
- [Getting started](https://claude.ai/chat/c89e120f-0d83-4f60-b99a-e6f6095e347f#getting-started)
- [Everyday use](https://claude.ai/chat/c89e120f-0d83-4f60-b99a-e6f6095e347f#everyday-use)
- [Permissions](https://claude.ai/chat/c89e120f-0d83-4f60-b99a-e6f6095e347f#permissions)
- [Privacy](https://claude.ai/chat/c89e120f-0d83-4f60-b99a-e6f6095e347f#privacy)
- [Building from source](https://claude.ai/chat/c89e120f-0d83-4f60-b99a-e6f6095e347f#building-from-source)
- [Project layout](https://claude.ai/chat/c89e120f-0d83-4f60-b99a-e6f6095e347f#project-layout)
- [Tech stack](https://claude.ai/chat/c89e120f-0d83-4f60-b99a-e6f6095e347f#tech-stack)
- [Known limitations](https://claude.ai/chat/c89e120f-0d83-4f60-b99a-e6f6095e347f#known-limitations)
- [Uninstalling](https://claude.ai/chat/c89e120f-0d83-4f60-b99a-e6f6095e347f#uninstalling)
- [Contributing](https://claude.ai/chat/c89e120f-0d83-4f60-b99a-e6f6095e347f#contributing)
- [License](https://claude.ai/chat/c89e120f-0d83-4f60-b99a-e6f6095e347f#license)

## About

FocusLauncher replaces your home screen with a clock, the date, today's screen time and a dock of four apps you choose. To open anything else you search for it by name, which adds a small pause before every app you didn't plan to use.

It also has a focus timer, a daily app blocker and per-app usage limits. The interface uses black, white and grey only, with no badges, feeds or ads.

## Features

### Home

The home tab shows a large clock and the date, each kept on one line. Below them is a dock of four apps that you pick in Settings; long names are sized to fit their slot.

A screen-time pill sits in the top right. Tap it to see today's use broken down by app, listed by app name with system packages left out.

There is room for one widget. Add it through Android's own widget picker, or leave the area empty and nothing is shown there.

### Search

Type an app's name to find and open it. The gear in the top right opens the launcher's settings.

### Focus timer

Start a 30 or 45 minute session with one tap, and add more presets in Settings. While a session runs you can pause, resume or stop it. The timer keeps going in the background with a notification and plays an alert at the end. The digits scale to fit the screen at any font size.

### App blocker

Set a daily window with a start and end time, up to 12 hours long. The block repeats every day, survives a restart and works across midnight and daylight-saving changes.

While a block is active:

- only your four dock apps open;
- the notification shade, Android Settings, uninstalling apps and the launcher's settings are blocked;
- your own message appears on the home screen;
- the block can't be switched off until it ends.

### Usage limits

Pick a limit of 5, 15 or 30 minutes per session, or turn limits off. When you leave a limited app, it stays locked for as long as the limit you chose.

### Uninstall protection

You can turn on Device admin protection so the launcher can't be removed on impulse.

## Styles

Pick a look in Settings > Style. It applies at once and is saved. Layout and behaviour are the same in every style.

|Style|Look|
|---|---|
|Classic (default)|The original design, with rounded panels and soft borders|
|Polished|Classic with finer spacing and gentle motion|
|Minimal|No boxes or fills; text, thin dividers and a slim timer line|
|Mono|Monospace type, square corners, 1 px lines, buttons like `[ start ]` and a text progress bar `[####----]`|

<!-- Add a row for "Supreme" here once that style is in the app. -->

Every style works with the AMOLED, Dark and Light colour themes. Animations follow your Android setting, so if you turn system animations off, the launcher's go off too.

## Getting started

### Requirements

Android 13 (API 33) or newer. Tested on a Samsung Galaxy S20 FE running One UI 5.1.

### Install

1. Download `FocusLauncher-release.apk` from the [Releases](https://github.com/MrA1ienz/Focus-launcher/releases/) page.
2. Open it on your phone and allow installs from your browser or file manager if Android asks.
3. Press Home, choose FocusLauncher and tap Always.

> [!IMPORTANT] If a debug build is already installed, uninstall it first. Debug and release builds are signed with different keys, so one can't update the other. Uninstalling deletes the app's saved settings.

### First setup

1. Open Settings and choose your four dock apps.
2. Turn on the features you want. Each one asks for its permission when you switch it on.
3. Optionally add a widget, set a block window or turn on usage limits.

## Everyday use

|To|Do this|
|---|---|
|Move between Home, Search and Timer|Swipe left or right|
|Open Settings|Tap the gear on Search, or long-press on Home|
|See today's screen time|Tap the pill on Home|
|Change dock apps|Settings > Dock|
|Add or change the widget|Settings > Widget|
|Set up a block|Settings > App blocker|
|Set usage limits|Settings > Usage limit|
|Change the look|Settings > Style|

## Permissions

|Permission|What it's for|
|---|---|
|Usage access (`PACKAGE_USAGE_STATS`)|Screen-time totals and usage limits|
|Accessibility service|Sending you back home when a blocked or limited app opens, and closing the notification shade during a block|
|Exact alarms (`USE_EXACT_ALARM`)|Starting and ending blocks and the timer on time|
|Run at startup (`RECEIVE_BOOT_COMPLETED`)|Restoring a block after a restart|
|Foreground service|Keeping the timer running in the background|
|Notifications|The timer notification and end-of-session alert|
|Device admin (optional)|Uninstall protection|
|Query all packages|Listing your apps for search and the dock|

## Privacy

FocusLauncher has no internet permission, so it has no analytics, tracking, ads or accounts. Settings are stored on your phone. Screen-time figures are read from Android when you open the breakdown and are not copied or exported. The accessibility service enforces your blocks and limits; it does not read or record what's on screen.

## Building from source

You need JDK 17 and the Android SDK with API 33 or newer. Android Studio installs the SDK for you.

```bash
git clone https://github.com/MrA1ienz/Focus-launcher.git
cd Focus-launcher
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. To install it on a connected phone:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Run the unit tests with:

```bash
./gradlew test
```

### Release build

Release signing reads `keystore.properties` from the project root. Git ignores this file; never commit it.

```properties
storeFile=/absolute/path/to/your-release.jks
storePassword=...
keyAlias=release
keyPassword=...
```

```bash
./gradlew assembleRelease
```

Debug builds don't need the file.

### Ending a test block early

Debug builds accept this command, which ends an active block from your computer:

```bash
adb shell am broadcast -a dev.local.focuslauncher.DEBUG_UNLOCK -p dev.local.focuslauncher
```

> [!WARNING] Release builds don't include this. Try a short block before you set a long one.

## Project layout

```
.
├── app/
│   └── src/
│       ├── main/java/dev/local/focuslauncher/
│       │   ├── MainActivity.kt       # Single activity, tabs and gestures
│       │   ├── ui/home/              # Clock, dock, screen-time pill and pop-up
│       │   ├── ui/timer/             # Focus timer screen
│       │   ├── ui/settings/          # Settings, App blocker, Usage limit
│       │   ├── blocker/              # Block windows, scheduling, usage limits
│       │   └── service/              # Timer foreground service
│       └── test/                     # JUnit tests (block-window maths, DST)
├── docs/                             # Spec, UI guide, audit and error log
│   └── ui/screenshots/
├── gradle/                           # Version catalog and Gradle wrapper
├── AGENTS.md                         # Working rules used during development
└── build.gradle.kts
```

The `docs` folder has the full notes:

|File|Contents|
|---|---|
|`docs/SPEC.md`|What each feature does|
|`docs/UI.md`|Layout, styles and design tokens|
|`docs/FUNCTION.md`|How each function works|
|`docs/ERRORS.md`|Bugs found, with cause and fix|
|`docs/AUDIT.md`|Change history and review notes|
|`docs/TEST-CHECKLIST.md`|Manual test steps for a phone|

## Tech stack

Kotlin with Jetpack Compose and Material 3, in a single activity using ViewModel and StateFlow. Settings are stored with DataStore and usage-limit cooldowns with Room. Blocking and timing use AlarmManager, AccessibilityService and UsageStatsManager, and the widget area uses AppWidgetHost. The build uses Gradle Kotlin DSL with a version catalog, and tests use JUnit 4. There is no dependency-injection framework and no network library.

## Known limitations

- Safe mode turns off third-party apps, including the blocker, so it can be used to get around a block.
- Blocks and limits only work while the accessibility service is on. If Android or a battery saver turns it off, turn it back on in Android Settings.
- Some phones restrict background alarms. If a block starts late, exclude FocusLauncher from battery optimisation.
- The home screen holds one widget.

## Uninstalling

1. Wait until no block is active.
2. If uninstall protection is on, turn it off in Settings > Uninstall protection, or in Android Settings > Security > Device admin apps.
3. Choose another home app as the default.
4. Uninstall FocusLauncher.

## Contributing

Issues and pull requests are welcome. Before you open a pull request:

- run `./gradlew assembleDebug` and `./gradlew test`;
- log any bug fix in `docs/ERRORS.md` with its symptom, cause and fix;
- keep to black, white and grey, without gradients, glow or emoji.

The app stays offline, so pull requests that add the internet permission won't be merged.

## License

[MIT](https://github.com/MrA1ienz/Focus-launcher/blob/main/LICENSE)
