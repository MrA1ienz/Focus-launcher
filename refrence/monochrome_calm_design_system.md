---
name: "Monochrome Calm"
description: "Pure AMOLED monochrome design system shared by FocusLauncher and SimpleNotes, built on #000000 black, crisp 1px #262626 borders, and Inter typography."
---

## Overview

Monochrome Calm is a quiet, distraction-free mobile design language shared across **FocusLauncher** and **SimpleNotes**. It is built for deliberate, unhurried use on Android phones (1080×2400). Every surface is stripped of color, decoration, gradients, and shadows so that only content, typography, and generous empty space remain.

- **Personality:** Calm, quiet, premium, disciplined.
- **Design Style:** Pure AMOLED Minimalism — true `#000000` canvas, `#121212` flat panels with crisp `1px #262626` hairline borders, `#1C1C1C` raised sheets/pop-ups, `#F5F5F5` primary ink, and `#9E9E9E` secondary ink.

### Do's and Don'ts

- **Do** use `#000000` (`surface`) as the base canvas on every screen.
- **Do** separate panels from the canvas with a `1px solid #262626` (`outline`) border and `#121212` (`surface-container`) fill.
- **Do** use `#1C1C1C` (`surface-container-high`) for raised pop-ups, menus, and active dialogs.
- **Do** render all app icons in greyscale and all UI icons as thin outline icons (`Material Symbols Outlined` at light weight `300`).
- **Do** apply `tabular-nums` to all clocks, timers, screen-time totals, and numeric lists.
- **Don't** use any color anywhere — no blue, green, amber, or red (even for Delete or destructive actions; use bold `#F5F5F5` instead).
- **Don't** use gradients, drop shadows, ambient glows, or backdrop blur.

## Colors

All colors are strictly monochrome and stay fixed in AMOLED dark mode.

- **Primary (`#F5F5F5`):** High-contrast white fill for primary action buttons, active toggles, selected chips, and progress arcs, paired with `#000000` (`on-primary`) text.
- **Surface (`#000000`):** True black AMOLED background.
- **Surface Container (`#121212`):** Standard card, dock, search box, and grouped settings panel background, framed by `1px #262626` (`outline`).
- **Surface Container High (`#1C1C1C`):** Raised pop-ups, long-press context menus, and elevated cards.
- **On-Surface Variant (`#9E9E9E`):** Secondary text, dates, helper copy, and uppercase section labels.

```yaml
colors:
  primary: "#F5F5F5"
  on-primary: "#000000"
  surface: "#000000"
  on-surface: "#F5F5F5"
  surface-container: "#121212"
  on-surface-container: "#F5F5F5"
  surface-container-high: "#1C1C1C"
  on-surface-container-high: "#F5F5F5"
  surface-dim: "#0D0D0D"
  on-surface-variant: "#9E9E9E"
  outline: "#262626"
  outline-variant: "#383838"
```

## Typography

All text uses **Inter**. Home clocks and focus timers use **Inter Light (300)** with `tabular-nums`, while screen-time totals use **Inter Thin (100)**. Screen titles and note headings use **Inter Medium (500)**, body text uses **Inter Regular (400)** at `16px`, app tile labels use **Inter Regular (400)** at `13px`, and section headers use small uppercase **Inter Medium (500)** in `#9E9E9E`.

```yaml
typography:
  display-clock:
    fontFamily: "Inter"
    fontSize: 96px
    fontWeight: 300
    lineHeight: 96px
    letterSpacing: -2px
    fontFeature: "'tnum' 1"
  display-clock-mobile:
    fontFamily: "Inter"
    fontSize: 32px
    fontWeight: 300
    lineHeight: 36px
    letterSpacing: -1px
    fontFeature: "'tnum' 1"
  display-timer:
    fontFamily: "Inter"
    fontSize: 64px
    fontWeight: 300
    lineHeight: 72px
    letterSpacing: -1.5px
    fontFeature: "'tnum' 1"
  display-timer-mobile:
    fontFamily: "Inter"
    fontSize: 32px
    fontWeight: 300
    lineHeight: 36px
    letterSpacing: -0.5px
    fontFeature: "'tnum' 1"
  display-total:
    fontFamily: "Inter"
    fontSize: 56px
    fontWeight: 100
    lineHeight: 64px
    letterSpacing: -1px
    fontFeature: "'tnum' 1"
  display-total-mobile:
    fontFamily: "Inter"
    fontSize: 32px
    fontWeight: 100
    lineHeight: 36px
    letterSpacing: -0.5px
    fontFeature: "'tnum' 1"
  headline-lg:
    fontFamily: "Inter"
    fontSize: 28px
    fontWeight: 300
    lineHeight: 36px
    letterSpacing: -0.4px
  headline-md:
    fontFamily: "Inter"
    fontSize: 24px
    fontWeight: 500
    lineHeight: 32px
    letterSpacing: -0.3px
  title-lg:
    fontFamily: "Inter"
    fontSize: 20px
    fontWeight: 500
    lineHeight: 28px
    letterSpacing: -0.2px
  title-md:
    fontFamily: "Inter"
    fontSize: 18px
    fontWeight: 500
    lineHeight: 24px
    letterSpacing: -0.1px
  body-lg:
    fontFamily: "Inter"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  label-tile:
    fontFamily: "Inter"
    fontSize: 13px
    fontWeight: 400
    lineHeight: 18px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Inter"
    fontSize: 15px
    fontWeight: 500
    lineHeight: 20px
    letterSpacing: 0px
  label-md:
    fontFamily: "Inter"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
    letterSpacing: 0.1px
  label-sm:
    fontFamily: "Inter"
    fontSize: 11px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.8px
```

## Layout & Spacing

Designed for Android phones (1080×2400, 9:20 aspect ratio). Screens use `24px` horizontal side padding (`page-margin`) and an `8px` base spacing grid. Generous vertical whitespace separates the primary focal point from secondary controls.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  section: 48px
  page-margin: 24px
```

## Elevation & Depth

Hierarchy is expressed purely through flat tonal steps and hairline `1px` `#262626` borders — never drop shadows, never blur, never gradients:

1. **Base (`#000000`):** Screen background.
2. **Panel (`#121212` + `1px #262626`):** Dock, search bar, settings groups, note cards, and time selection panels.
3. **Raised (`#1C1C1C` + `1px #262626`):** Modal pop-ups, long-press context menus, and elevated focus states.

## Shapes

Consistent corner radii across both apps:

- **Dock (`24px`):** Bottom 4-app launcher dock.
- **Cards & Search Box (`16px`):** Settings groups, note cards, search input, pop-up dialogs.
- **Buttons (`14px`):** Primary filled buttons and secondary outlined buttons.
- **Chips & Toggles (`9999px`):** Preset duration chips, screen-time pill, toggles, and segmented controls.

```yaml
rounded:
  sm: 8px
  DEFAULT: 14px
  md: 16px
  lg: 24px
  full: 9999px
```

## Motion & Micro-interaction

Transitions are quiet, immediate, and restrained. No decorative loops or spring bounces.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 200ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone:** Calm, direct, and unhurried. Never preachy, never gamified, no exclamation marks in UI chrome.
- **Capitalisation:** Sentence case for all titles, buttons, and helper text; uppercase only for small section headers (`APPEARANCE`, `HOME`, `TODAY`, `FOCUS`).
- **Numbers & Dates:** `24-hour` clock (`09:41`, `09:00 – 21:00`), compact duration shorthand (`2h 14m`, `48m`, `30 min`), and full day/month dates (`Wednesday, 9 December`, `9 December, 10:42`).
- **Destructive Actions:** Rendered in bold `#F5F5F5` rather than red, keeping the monochrome discipline intact.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
- **Toggle** → `@components/toggle.html` — `toggle-standard`, `toggle-label`, `toggle-description`
