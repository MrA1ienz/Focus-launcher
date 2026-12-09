# AGENTS.md — Rulebook for the AI working on FocusLauncher

You are helping a **beginner** build a personal Android launcher by "vibe coding."
The owner tests on one phone and does not read Kotlin fluently. Follow every rule below.
If a request conflicts with these rules or with docs/SPEC.md, **stop and ask**. Don't guess.

## 1. Start of every session (read in this order)
1. This file.
2. `docs/ROADMAP.md`: find **Current phase** and the next unticked step.
3. `docs/FUNCTION.md`: learn what each file does **instead of reading all the code.**
4. `docs/ERRORS.md`: the "Known traps" section and any errors from the current phase.
5. Only the `docs/SPEC.md` sections the current step needs.
5b. For any task that draws or changes a screen: `docs/UI.md` (style guide) and the matching picture in `docs/ui/`.
6. Open code files **only** if you will change them, or if FUNCTION.md says they matter to the step.

## 2. Locked decisions (never change without the owner's explicit OK)
| Area | Decision |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3, single Activity |
| Build | Gradle Kotlin DSL (`build.gradle.kts`), version catalog (`gradle/libs.versions.toml`), Gradle wrapper |
| Android versions | minSdk **33** (Android 13). compileSdk/targetSdk = newest platform installed |
| Settings storage | Jetpack DataStore (Preferences) |
| Records (usage-limit cooldowns) | Room (with KSP) |
| Code pattern | ViewModel + StateFlow. No dependency-injection library (no Hilt/Koin) |
| Network | **None.** No INTERNET permission, no analytics, no ads, no cloud |
| Tooling | Command line only, no Android Studio. Build with `./gradlew` |
| Package name | `dev.local.focuslauncher` |
| Distribution | Personal use, installed by USB. Not on the Play Store |
| Phone | Samsung Galaxy S20 FE 5G (SM-G781V), Android 13, One UI 5.1 |

Never add a new library without asking first. **`docs/DEPENDENCIES.md` is the complete allowed list.** If something new is approved, add it there. Say what it is, why it's needed, and what the alternative is.

## 3. Folder layout for the code (keep to it)
```
app/src/main/java/dev/local/focuslauncher/
  MainActivity.kt          the single Activity (HOME launcher)
  ui/theme/                AMOLED / Dark / Light themes
  ui/home/                 Tab 1
  ui/search/               Tab 2 + "how much time" pop-up
  ui/timer/                Tab 3 focus timer
  ui/settings/             settings screens
  ui/common/               shared small composables
  data/settings/           DataStore code
  data/db/                 Room database, DAOs, entities
  data/apps/               installed-app list and icons
  data/usage/              screen-time (UsageStatsManager)
  blocker/                 rules: "is this app allowed right now?"
  service/                 AccessibilityService, foreground timer service
  receiver/                boot, alarms, device admin
  widget/                  AppWidgetHost for the Tab 1 widget
app/src/debug/             debug-only code (the ESCAPE HATCH lives here)
```
- One screen or one job per file. **Keep files under ~300 lines**. Split them when they grow.
- Every file starts with a 1–3 line comment saying what it does.
- Log with tag `"FocusLauncher"` so `adb logcat -s FocusLauncher` shows it.

## 4. How to work
- **Every screen follows `docs/UI.md`** (pure monochrome, Inter, greyscale icons). Never invent colours or styles. If a picture in `docs/ui/` exists for the screen, match it. Never paste Stitch's HTML code; rebuild the screen in Compose.
- **One roadmap step per task.** Don't start the next step, and don't "improve" unrelated code.
- Make the smallest change that meets the step's "Done when."
- Give **complete files** or exact, clearly placed edits. Never write "...rest unchanged" in a way that loses code.
- No silent placeholders. If something is left unfinished, say so and add it to ROADMAP.md as a sub-step.
- After coding, tell the owner in plain language:
  1. what changed,
  2. the exact command to run (usually `./gradlew installDebug`),
  3. exactly what to tap on the phone to test,
  4. what they should see if it works.
- When the owner pastes an error, fix the **cause**, not just the symptom. Check ERRORS.md first in case it has happened before.
- Explain any unavoidable jargon in one short phrase.

## 5. Safety rules (the owner must never get locked out of their own phone)
1. **Escape hatch first.** Before Phase 7 does any blocking, create a debug-only receiver in `app/src/debug/` that ends every block and limit at once. It's triggered by:
   `adb shell am broadcast -a dev.local.focuslauncher.DEBUG_UNLOCK -p dev.local.focuslauncher`
   It must **not** exist in release builds. Removing it is Phase 13's last step.
2. **Never block** `adb`, the Developer options screen while debugging, or the phone/emergency dialer on the lock screen.
3. Test blocks with **short times** (1–5 minutes), never hours.
4. **Device Admin (uninstall protection) is Phase 11 only**, after everything else works.
5. Never change system settings on the owner's behalf. Tell them which settings to change instead.

## 6. End-of-task checklist (MANDATORY, every task, before saying "done")
1. **docs/FUNCTION.md:** add, update or remove the entry for **every file created, changed, renamed or deleted.** Use the format in that file.
2. **docs/AUDIT.md:** add one entry at the **top** in that file's format.
3. **docs/ERRORS.md:** add an entry for **every** error met in this task (build, crash or wrong behaviour), including ones you caused and fixed yourself.
3b. **docs/DEPENDENCIES.md:** if versions were chosen or a dependency/permission was added, update it.
4. **docs/ROADMAP.md:** tick finished steps and update "Current phase / Next step."
5. Suggest a one-line git commit message: `Phase X.Y: <what now works>`.

If the docs and the code disagree, **the code is the truth**. Fix the doc and note it in AUDIT.md.

## 7. Document rules
- `docs/SPEC.md` is changed **only** when the owner says the design changed. Record that in AUDIT.md.
- Keep AUDIT.md short. When a phase is finished, compress that phase's entries into a 3–6 line summary.
- Never delete ERRORS.md entries. They are the project's memory.
