---
name: "Monochrome Minimal"
description: "Pure black AMOLED monochrome design system with #121212 hairline-bordered cards, Inter typography, and Light 300 clock/timer numerals for FocusLauncher and SimpleNotes."
---

## Overview

Monochrome Minimal is a pure-black AMOLED flat visual system for two personal Android utility apps—**FocusLauncher** and **SimpleNotes**. Dark mode on pure `#000000` is the default presentation across every screen.

Panels and cards use `#121212` fills with crisp 1px `#2A2A2A` hairline borders and `14px` rounded corners. There are no accent colors, no gradients, no glows, no shadows, and no emoji.

## Colors

The palette uses pure black (`#000000`), `#121212` card surfaces, `#2A2A2A` hairline borders, `#F5F5F5` primary actions, and secondary grey labels. Dark mode is the default.

```yaml
colors:
  light:
    primary: "#000000"
    on-primary: "#FFFFFF"
    primary-container: "#E2E2E2"
    on-primary-container: "#1B1B1B"
    secondary: "#474747"
    on-secondary: "#FFFFFF"
    secondary-container: "#EEEEEE"
    on-secondary-container: "#1B1B1B"
    background: "#FFFFFF"
    on-background: "#1B1B1B"
    surface: "#FFFFFF"
    surface-dim: "#E8E8E8"
    surface-bright: "#FFFFFF"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#F5F5F5"
    surface-container: "#EEEEEE"
    surface-container-high: "#E2E2E2"
    surface-container-highest: "#D4D4D4"
    on-surface: "#1B1B1B"
    on-surface-variant: "#5E5E5E"
    outline: "#767676"
    outline-variant: "#D4D4D4"
    inverse-surface: "#1B1B1B"
    inverse-on-surface: "#FFFFFF"
    scrim: "#000000"
  dark:
    primary: "#F5F5F5"
    on-primary: "#000000"
    primary-container: "#1E1E1E"
    on-primary-container: "#F5F5F5"
    secondary: "#B0B0B0"
    on-secondary: "#000000"
    secondary-container: "#1A1A1A"
    on-secondary-container: "#F5F5F5"
    background: "#000000"
    on-background: "#F5F5F5"
    surface: "#000000"
    surface-dim: "#000000"
    surface-bright: "#1E1E1E"
    surface-container-lowest: "#000000"
    surface-container-low: "#121212"
    surface-container: "#121212"
    surface-container-high: "#1C1C1C"
    surface-container-highest: "#262626"
    on-surface: "#F5F5F5"
    on-surface-variant: "#9A9A9A"
    outline: "#8E8E8E"
    outline-variant: "#2A2A2A"
    inverse-surface: "#F5F5F5"
    inverse-on-surface: "#000000"
    scrim: "#000000"
```

## Typography

**Inter** is used across every text role. Clock and timer digits use Light `300` at large scale on a single line (`tabular-nums`) and never shrink or wrap. Small section labels use secondary grey.

```yaml
typography:
  display-clock:
    fontFamily: "Inter"
    fontSize: 64px
    fontWeight: 300
    lineHeight: 72px
    letterSpacing: -1.5px
  display-clock-mobile:
    fontFamily: "Inter"
    fontSize: 32px
    fontWeight: 300
    lineHeight: 36px
    letterSpacing: -0.5px
  headline-lg:
    fontFamily: "Inter"
    fontSize: 22px
    fontWeight: 500
    lineHeight: 28px
    letterSpacing: -0.25px
  title-lg:
    fontFamily: "Inter"
    fontSize: 18px
    fontWeight: 500
    lineHeight: 24px
  title-md:
    fontFamily: "Inter"
    fontSize: 15px
    fontWeight: 500
    lineHeight: 20px
  body-lg:
    fontFamily: "Inter"
    fontSize: 15px
    fontWeight: 400
    lineHeight: 22px
  body-md:
    fontFamily: "Inter"
    fontSize: 13px
    fontWeight: 400
    lineHeight: 18px
  label-lg:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
  label-md:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
  label-sm:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
```

## Layout & Spacing

Every mobile screen uses a uniform single-column fluid layout with consistent 24px horizontal page margins and a strict 4px/8px spacing scale.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  section: 40px
  page-margin: 24px
```

## Elevation & Depth

Strictly flat. No drop shadows, no ambient elevation, no blurs, and no gradients. Panels, cards, and modals sit on `#121212` with crisp 1px `#2A2A2A` hairline borders against the `#000000` background.

## Shapes

Panels, cards, and primary buttons share `14px` rounded corners. Circular elements (add-note button, icon buttons, toggle thumbs) remain `9999px` full-round.

```yaml
rounded:
  sm: 6px
  DEFAULT: 14px
  md: 14px
  lg: 14px
  full: 9999px
```

## Motion & Micro-interaction

Interactions are immediate and mechanical with zero decorative motion.

```yaml
motion:
  state-change:
    duration: 100ms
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

Copy is direct, brief, and unadorned. Use sentence case for all titles, labels, and buttons. Never use emoji, marketing filler, or decorative punctuation. Numbers, times, and durations use `tabular-nums`.

## Components

- [Button](components/button.html) — `button-primary`, `button-icon`, `button-with-icon`
- [Input Field](components/input-field.html) — `input-field-text`, `input-field-icon`
- [List](components/list.html) — `list-single`, `list-two-line`, `list-leading-icon`, `list-trailing-action`, `list-interactive`, `list-interactive-2`
- [Tabs](components/tabs.html) — `tabs-horizontal`, `tabs-with-icon`
- [Toggle](components/toggle.html) — `toggle-standard`, `toggle-label`, `toggle-description`
- [Stepper](components/stepper.html) — `stepper-standard`, `stepper-invalid`
- [Modal](components/modal.html) — `modal-standard`, `modal-alert`, `modal-drawer`
