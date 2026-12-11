---
name: "Monochrome Minimal"
description: "Pure black #000000 typographic-only system with zero cards, zero borders, 12% white 1px dividers, Inter Light 96px clock/timer numerals, and a single 56px white pill CTA."
---

## Overview

Monochrome Minimal is a stark, typographic-only pure-black (`#000000`) system for **FocusLauncher** and **SimpleNotes**. There are no cards, no filled panels, and no borders. Structure comes exclusively from generous whitespace (`24px` horizontal margins, `32px+` between sections) and `1px` dividers at 12% white (`#1F1F1F`).

## Colors

Pure `#000000` background with `#FFFFFF` primary text, 60% white (`#999999`) secondary text, 12% white (`#1F1F1F`) 1px dividers, and `#F5F5F5` for the single primary pill action per screen.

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
    primary-container: "#1F1F1F"
    on-primary-container: "#FFFFFF"
    secondary: "#999999"
    on-secondary: "#000000"
    secondary-container: "#1A1A1A"
    on-secondary-container: "#FFFFFF"
    background: "#000000"
    on-background: "#FFFFFF"
    surface: "#000000"
    surface-dim: "#000000"
    surface-bright: "#1F1F1F"
    surface-container-lowest: "#000000"
    surface-container-low: "#000000"
    surface-container: "#000000"
    surface-container-high: "#141414"
    surface-container-highest: "#1F1F1F"
    on-surface: "#FFFFFF"
    on-surface-variant: "#999999"
    outline: "#757575"
    outline-variant: "#1F1F1F"
    inverse-surface: "#F5F5F5"
    inverse-on-surface: "#000000"
    scrim: "#000000"
```

## Typography

**Inter** is used across every level in sentence case with no tracked capitals. Clock and timer digits are `96px` Light (`300`), titles are `28px` Light (`300`), pinned/search app lists are `22px` Regular (`400`), body copy is `17px–20px` Regular (`400`), and small labels are `13px` Regular (`400`) in secondary grey (`#999999`).

```yaml
typography:
  display-clock:
    fontFamily: "Inter"
    fontSize: 96px
    fontWeight: 300
    lineHeight: 100px
    letterSpacing: -2px
  display-clock-mobile:
    fontFamily: "Inter"
    fontSize: 32px
    fontWeight: 300
    lineHeight: 36px
    letterSpacing: -0.5px
  headline-lg:
    fontFamily: "Inter"
    fontSize: 28px
    fontWeight: 300
    lineHeight: 34px
    letterSpacing: -0.25px
  title-lg:
    fontFamily: "Inter"
    fontSize: 22px
    fontWeight: 400
    lineHeight: 28px
  title-md:
    fontFamily: "Inter"
    fontSize: 20px
    fontWeight: 400
    lineHeight: 26px
  body-lg:
    fontFamily: "Inter"
    fontSize: 18px
    fontWeight: 400
    lineHeight: 26px
  body-md:
    fontFamily: "Inter"
    fontSize: 17px
    fontWeight: 400
    lineHeight: 24px
  label-lg:
    fontFamily: "Inter"
    fontSize: 16px
    fontWeight: 500
    lineHeight: 22px
  label-md:
    fontFamily: "Inter"
    fontSize: 13px
    fontWeight: 400
    lineHeight: 18px
  label-sm:
    fontFamily: "Inter"
    fontSize: 13px
    fontWeight: 400
    lineHeight: 18px
```

## Layout & Spacing

Every mobile screen uses a uniform single-column layout with `24px` left/right margins and `32px+` between sections.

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

Strictly flat on `#000000`. No cards, no filled panels, no borders, no shadows, no glows, and no blurs. List rows are separated solely by `1px` dividers at 12% white (`#1F1F1F`) and generous whitespace.

## Shapes

The single primary action button per screen is a full-width `56px` tall pill (`9999px`). All other elements are unboxed text or hairline dividers.

```yaml
rounded:
  sm: 4px
  DEFAULT: 8px
  md: 12px
  lg: 16px
  full: 9999px
```

## Motion & Micro-interaction

Interactions are immediate and understated with zero decorative motion.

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

Sentence case everywhere. No tracked capitals, no emoji, and no filler. Numbers, times, and durations use `tabular-nums`.

## Components

- [Button](components/button.html) — `button-primary`, `button-icon`, `button-with-icon`
- [Input Field](components/input-field.html) — `input-field-text`, `input-field-icon`
- [List](components/list.html) — `list-single`, `list-two-line`, `list-leading-icon`, `list-trailing-action`, `list-interactive`, `list-interactive-2`
- [Tabs](components/tabs.html) — `tabs-horizontal`, `tabs-with-icon`
- [Toggle](components/toggle.html) — `toggle-standard`, `toggle-label`, `toggle-description`
- [Stepper](components/stepper.html) — `stepper-standard`, `stepper-invalid`
- [Modal](components/modal.html) — `modal-standard`, `modal-alert`, `modal-drawer`
