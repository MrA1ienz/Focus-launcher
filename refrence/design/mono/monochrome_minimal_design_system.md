---
name: "Monochrome Minimal"
description: "Pure black #000000 terminal-style monospace system with JetBrains Mono, 0px square corners, 20% white 1px lines, and ASCII-bracketed controls for FocusLauncher and SimpleNotes."
---

## Overview

Monochrome Minimal is a pure-black (`#000000`) terminal-inspired monospace system for **FocusLauncher** and **SimpleNotes**. Every corner is `0px` square, surfaces have no fills except a single inverted white-fill/black-text primary action per screen, and structural boundaries use `1px` solid lines at 20% white (`#333333`).

## Colors

Pure `#000000` background with `#FFFFFF` primary text, `#999999` secondary grey text, `#333333` (20% white) `1px` solid lines, and `#FFFFFF` inverted fill with `#000000` text for the single primary action per screen.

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
    primary: "#FFFFFF"
    on-primary: "#000000"
    primary-container: "#1A1A1A"
    on-primary-container: "#FFFFFF"
    secondary: "#999999"
    on-secondary: "#000000"
    secondary-container: "#1A1A1A"
    on-secondary-container: "#FFFFFF"
    background: "#000000"
    on-background: "#FFFFFF"
    surface: "#000000"
    surface-dim: "#000000"
    surface-bright: "#1A1A1A"
    surface-container-lowest: "#000000"
    surface-container-low: "#000000"
    surface-container: "#000000"
    surface-container-high: "#0D0D0D"
    surface-container-highest: "#1A1A1A"
    on-surface: "#FFFFFF"
    on-surface-variant: "#999999"
    outline: "#757575"
    outline-variant: "#333333"
    inverse-surface: "#FFFFFF"
    inverse-on-surface: "#000000"
    scrim: "#000000"
```

## Typography

**JetBrains Mono** is used everywhere. Clock and timer digits are `88px` Light (`300`) on a single line.

```yaml
typography:
  display-clock:
    fontFamily: "JetBrains Mono"
    fontSize: 88px
    fontWeight: 300
    lineHeight: 94px
    letterSpacing: -2px
  display-clock-mobile:
    fontFamily: "JetBrains Mono"
    fontSize: 32px
    fontWeight: 300
    lineHeight: 36px
    letterSpacing: -0.5px
  headline-lg:
    fontFamily: "JetBrains Mono"
    fontSize: 22px
    fontWeight: 400
    lineHeight: 28px
  title-lg:
    fontFamily: "JetBrains Mono"
    fontSize: 18px
    fontWeight: 500
    lineHeight: 24px
  title-md:
    fontFamily: "JetBrains Mono"
    fontSize: 16px
    fontWeight: 500
    lineHeight: 22px
  body-lg:
    fontFamily: "JetBrains Mono"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
  body-md:
    fontFamily: "JetBrains Mono"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
  label-lg:
    fontFamily: "JetBrains Mono"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
  label-md:
    fontFamily: "JetBrains Mono"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
  label-sm:
    fontFamily: "JetBrains Mono"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
```

## Layout & Spacing

Every mobile screen uses a uniform single-column layout with `24px` left/right margins and `24px–32px` between sections.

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

Strictly flat on `#000000`. No shadows, no glows, no gradients, and no filled cards. Only `1px` solid lines at 20% white (`#333333`) and one inverted white-fill/black-text primary action per screen.

## Shapes

All corners are strictly `0px` square.

```yaml
rounded:
  sm: 0px
  DEFAULT: 0px
  md: 0px
  lg: 0px
  full: 0px
```

## Motion & Micro-interaction

Interactions are instant and mechanical with zero decorative motion.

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

Monospace terminal conventions: bracketed actions (`[ start ]`, `[ stop ]`, `[ save ]`, `[ open ]`, `[ + ]`, `[*]`), `<-` back navigation, `>` focused item marker, `-- Date --` section headers, and dotted `label ........ value` settings rows.

## Components

- [Button](components/button.html) — `button-primary`, `button-icon`, `button-with-icon`
- [Input Field](components/input-field.html) — `input-field-text`, `input-field-icon`
- [List](components/list.html) — `list-single`, `list-two-line`, `list-leading-icon`, `list-trailing-action`, `list-interactive`, `list-interactive-2`
- [Tabs](components/tabs.html) — `tabs-horizontal`, `tabs-with-icon`
- [Toggle](components/toggle.html) — `toggle-standard`, `toggle-label`, `toggle-description`
- [Stepper](components/stepper.html) — `stepper-standard`, `stepper-invalid`
- [Modal](components/modal.html) — `modal-standard`, `modal-alert`, `modal-drawer`
