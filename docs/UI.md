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
Minimal: 150–200ms fades and slides only. No bounce, no confetti, no attention-grabbing animation.

## 7. Saved Stitch screens (`docs/ui/`)
Save each approved screen as a PNG with these names, so the AI can find them:
- Launcher: `L01-home.png` `L02-search.png` `L03-time-popup.png` `L04-cooldown.png` `L05-timer-idle.png` `L06-timer-running.png` `L07-home-blocked.png` `L08-screentime.png` `L09-settings.png` `L10-blocker-settings.png` `L11-app-picker.png`
- Notes: `N01-write.png` `N02-write-list.png` `N03-browse.png` `N04-browse-menu.png` `N05-read.png` `N06-settings.png`
- Optional: Stitch's `DESIGN.md` export, saved as `docs/ui/stitch-DESIGN.md` (reference only. This file, UI.md, wins any disagreement).
