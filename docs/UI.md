# UI — style guide (shared by FocusLauncher and SimpleNotes)

Every screen must follow this. Screens designed in Google Stitch are saved in `docs/ui/` as reference pictures.
**Stitch's exported HTML code is NOT used.** Rebuild each screen in Jetpack Compose to match the picture and this guide.

## 1. Feeling
Calm, quiet and premium. **Pure monochrome: no colour anywhere** (only black, white and greys).
Nothing should pull attention. Lots of empty space. Flat, with no gradients, no glows and no busy shadows.

## 2. Colours per theme
| Role | AMOLED (default) | Dark | Light |
|---|---|---|---|
| Background | `#000000` | `#121212` | `#FFFFFF` |
| Panel (dock, search box, preset buttons, cards) | `#121212` | `#1E1E1E` | `#F2F2F2` |
| Raised panel (pop-ups, pressed state) | `#1C1C1C` | `#2A2A2A` | `#E6E6E6` |
| Hairline border | `#262626` | `#333333` | `#DADADA` |
| Main text | `#F5F5F5` | `#EDEDED` | `#111111` |
| Secondary text | `#9E9E9E` | `#A0A0A0` | `#666666` |
| Faint / disabled | `#5C5C5C` | `#5C5C5C` | `#B0B0B0` |
| Primary button | fill `#F5F5F5`, text `#000000` | fill `#EDEDED`, text `#121212` | fill `#111111`, text `#FFFFFF` |

- Backgrounds are always **one solid colour**.
- On AMOLED nothing can be darker than pure black, so panels are **separated** by the slightly lighter panel colour **plus a 1dp hairline border**. This satisfies the SPEC's "darker or separated" rule.
- Warnings, blocks and delete confirmations use **wording and bold text, never red**.

## 3. Type
- Font: **Inter** (bundled in the app, so it works offline).
- **Clock:** Inter **Light (300)**, about 96sp, with tabular (even-width) numbers. Never shrink it on a phone screen. The date goes below in 15sp Regular, secondary colour.
- **Timer digits:** Inter **Light (300)**, about 64sp, tabular. Screen-time total stays Inter Thin.
- Screen titles: Inter Medium, 22sp.
- Body / note text: Inter Regular, 16sp, line height 1.5.
- Small labels: Inter Medium, 12sp, letter-spacing +0.5, secondary colour. UPPERCASE only for section labels.

## 4. Shapes and spacing
- Spacing grid: **8dp**. Screen side padding: **24dp**.
- Corners: dock panel 24dp · cards and search box 16dp · buttons 14dp · preset chips and pills fully rounded.
- App icons: **48dp, greyscale** (desaturated real app icons), with no labels on the Tab 1 dock.
- **Search results (Tab 2):** a grid of tiles, 4 per row, each tile = 56dp greyscale icon with the app name centred under it (one line, cut off with …). The **first result is highlighted** (panel #121212 + 1dp border + 16dp corners) and opens when the keyboard's Enter/Search key is pressed. No list rows.
- UI icons: thin outline style (Material Symbols Outlined, weight 300), 24dp.
- Touch targets at least 48dp.

## 5. Recurring parts
- **Dock (Tab 1):** one rounded panel at the bottom holding exactly 4 greyscale icons, evenly spaced.
- **Screen-time pill:** a small pill top-right, e.g. "2h 14m", that can be tapped.
- **Pop-up:** raised panel, 24dp corners, centred, background dimmed to 60% black.
- **Timer ring:** a thin 3dp circle. The track is the hairline colour and the progress is the main text colour.
- **Block state:** the widget area becomes the custom message in large Light 28sp text, centred, with a small outline lock icon above it.
- **Lists in Notes:** numbers/bullets in secondary colour, text in main colour.

## 6. Motion
Minimal and quiet. No bounce, no confetti, no attention-grabbing animation. Numbers live ONCE in the theme file (`Motion` in `ui/theme/Theme.kt` or the Notes equivalent); never hard-code a duration elsewhere.
- **Duration:** 200 ms for everything. **Easing:** one curve, `CubicBezierEasing(0.2, 0, 0, 1)`.
- **Tab / screen changes:** short slide (1/8 of the screen) + fade. Home <-> Search moves vertically, the other changes sideways.
- **Pop-ups and dialogs:** dim and panel fade in while the panel rises 8 dp; on dismiss the same in reverse. Touches are ignored while one is leaving.
- **Press feedback:** buttons, dock icons, tiles, cards, list rows and steppers shrink to 97% while pressed and return on release (`Modifier.pressable`). No ripples anywhere.
- **Never animated:** clock digits, the dock layout, typing in the search box, text fields, anything that must react at once. No staggered or entrance animations on lists.
- **"Remove animations" (Android, animator scale 0):** no motion at all. Tabs and pop-ups switch instantly; pressed items only dim briefly.

## 7. Saved Stitch screens (`docs/ui/`)
Save each approved screen as a PNG with these names, so the AI can find them:
- Launcher: `L01-home.png` `L02-search.png` `L03-time-popup.png` `L04-cooldown.png` `L05-timer-idle.png` `L06-timer-running.png` `L07-home-blocked.png` `L08-screentime.png` `L09-settings.png` `L10-blocker-settings.png` `L11-app-picker.png`
- Notes: `N01-write.png` `N02-write-list.png` `N03-browse.png` `N04-browse-menu.png` `N05-read.png` `N06-settings.png`
- Optional: Stitch's `DESIGN.md` export, saved as `docs/ui/stitch-DESIGN.md` (reference only. This file, UI.md, wins any disagreement).

## 8. Style registry
The look is one of several named styles, chosen in **Settings → Style** (saved in DataStore, applies instantly, works with AMOLED/Dark/Light). Tokens live in `ui/theme/Style.kt`; screens read tokens, never a style name.
- **Classic** (default) = exactly the look described in sections 1–6 above. No motion changes.
- **Polished** = the same colours, font and layout with the details tidied: one 16dp radius for cards and buttons, one 1dp border weight, 24dp side padding in buttons, 48dp minimum height on the screen-time pill and pop-up Cancel.
- Tokens held per style: font family, clock/timer text styles, spacing scale (4/8/12/16/24/32 dp), corner radii (dock/card/button/popup), border width, panel filled/open, list mode (text | tiles | cards), icon mode, button style, divider style, motion on/off, animation duration/easing.
- Adding a style = one enum entry + one tokens entry in `Style.kt`; layouts that differ get separate composables chosen by the style, never edits to Classic.

## Style registry and tokens
The style registry lives in `ui/theme/Style.kt` (tokens per style). Settings → Style lists the options (Classic, Polished, Minimal, Mono). Token table:
| Token | Classic/Polished | Minimal | Mono |
|---|---|---|---|
| font | Inter | Inter | JetBrains Mono (not bundled; platform Monospace used as stand-in) |
| corners | dock 24, card 16, button 14, popup 24 | 0 (primary buttons are the 100dp pill) | 0 |
| border width | 1dp | 0 (divider lines only, #1F1F1F) | 1dp (#333333 lines) |
| panels | filled (panel colour) | no fill | no fill |
| lists | icon tiles | text lines | text lines |
| buttons | filled, corners 14/16 | one white pill per screen, 56dp (`pillButtons`) | `[ start ]` text / inverted primary |
| timer | ring | thin progress line | `[####----------------]` text bar |
| clock/timer digits | 96/64sp Light | 96/96sp Light -2sp | 88/88sp mono Light -2sp |
Values read from reference pictures `refrence/design/minimal/monochrome_minimal_design_system.md`, `refrence/design/mono/monochrome_minimal_design_system.md`.

**Style: Minimal (FocusLauncher)** — pure black themed colours, 12% white `#1F1F1F` 1dp dividers, no fills/borders (`panel`/`raised` = background), clock and timer 96sp Light -2sp, titles 28sp Light, dock/search/pickers are plain 22sp text (no icons/tiles), home pill one plain line (`Screen time 1h 9m`), single 56dp white pill per screen, timer ring replaced by a 2dp progress line, pop-ups open with hairline row dividers, settings rows split by dividers with no card box. Kept from Classic (would need behaviour/content changes): idle timer word `Ready` (mock shows `30:00`), usage-limit pop-up opens on tap (mock shows a separate Open button), timer title `Focus`.

**Style: Mono (FocusLauncher)** — platform monospace everywhere (JetBrains Mono not bundled; no new files/deps), 88sp Light digits -2sp, square, `#333333` 1dp lines, `<-` back, `[*]` search gear, `-- results --` header with `>` on the first result, dock `> Phone` first marked, timer text bar `[####----------------]` (20 cells = elapsed), chips `[ 30 ]`, buttons `[ start ]`/`[ pause ]`/`[ stop ]`, settings dotted leaders (`Theme ........ AMOLED`), switches `[ on ]`/`[ off ]` (same callbacks/lock rules), block screen `[locked]`. 88sp digits can clip at font scale 1.3, like the Classic 96sp clock (never shrunk).

## Style: Supreme

**The idea (one):** weight contrast. The numbers (clock, timer) are hairline-thin (Inter Thin 100) and huge; everything you read or tap (titles, app names, buttons) is Inter Medium (500). Thin against heavy is the whole design: no cards, fills, borders, icons.

**Tokens**
| Token | Value | Why |
|---|---|---|
| font | Inter (Thin/Light/Regular/Medium already bundled) | no new files or dependencies |
| clock, timer | Thin 100, 96sp, -2sp tracking | the light half; 96sp keeps Thin readable on AMOLED |
| title | Medium 500, 28sp | heavy half; clear hierarchy without colour |
| list text (search, dock names) | Medium 500, 20sp | names stay legible and tappable against the thin digits |
| layout | open (panelFilled=false, TEXT list, text dock, LINE dividers, timer thin line) | same layouts and behaviour as the other open styles |
| rule colour (AMOLED) | #2E2E2E 1dp | one quiet grey rule; Dark/Light keep theme hairline |
| corners | 0 dp, square filled buttons (48 dp min height) | square block matches the heavy type |
| colours | theme colours only (black/white/grey); text contrast unchanged (16-19:1) | |
| motion | same tokens: 200 ms, one easing, none with system animations off | |

**Reasons:** Minimal is Light + pill, Mono is monospace + brackets. Supreme differs only by weight and shape (Thin vs Medium, square). Settings -> Style lists it as a fifth row; applies instantly via DataStore like the others.

**Not verified on screen:** no emulator or phone (E-STYLE-01); verified by build, tests and token review. Thin 96sp digits and Medium 20sp names still need a look on the phone, esp. at font scale 1.3 (digits can clip, same as Classic/Minimal).
