---
name: "Monochrome Minimal"
description: "Flat, strictly monochrome black-white-grey design system for FocusLauncher and SimpleNotes Android reference screens."
---

## Overview

Monochrome Minimal is a calm, strictly flat visual system built for two personal Android utility apps—**FocusLauncher** and **SimpleNotes**. Every screen shares identical horizontal margins, typographic hierarchy, and spacing rhythm so the two apps feel like one cohesive personal toolset.

There are no accent colors, no gradients, no glows, no shadows, and no emoji. Visual hierarchy relies exclusively on typographic scale, generous whitespace, flat neutral surface steps, and crisp 1px borders.

## Colors

The palette uses pure black, pure white, and neutral greys with zero chromatic hue. Light mode is the default presentation across all reference screens.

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
    outline: "#777777"
    outline-variant: "#D4D4D4"
    inverse-surface: "#1B1B1B"
    inverse-on-surface: "#FFFFFF"
    scrim: "#000000"
  dark:
    primary: "#FFFFFF"
    on-primary: "#1B1B1B"
    primary-container: "#303030"
    on-primary-container: "#FFFFFF"
    secondary: "#C6C6C6"
    on-secondary: "#1B1B1B"
    secondary-container: "#2A2A2A"
    on-secondary-container: "#E2E2E2"
    background: "#131313"
    on-background: "#E2E2E2"
    surface: "#131313"
    surface-dim: "#0E0E0E"
    surface-bright: "#2A2A2A"
    surface-container-lowest: "#0E0E0E"
    surface-container-low: "#1B1B1B"
    surface-container: "#1F1F1F"
    surface-container-high: "#2A2A2A"
    surface-container-highest: "#353535"
    on-surface: "#E2E2E2"
    on-surface-variant: "#ABABAB"
    outline: "#919191"
    outline-variant: "#303030"
    inverse-surface: "#E2E2E2"
    inverse-on-surface: "#1B1B1B"
    scrim: "#000000"
```

## Typography

**Alata** anchors display numerals and screen titles with clean geometric clarity. **Instrument Sans** handles all UI labels, settings rows, and note body copy. **Red Hat Mono** supports tabular numeric readouts where fixed-width alignment is needed. Clock and timer digits stay large on a single line and never shrink or wrap.

```yaml
typography:
  display-clock:
    fontFamily: "Alata"
    fontSize: 72px
    fontWeight: 400
    lineHeight: 76px
    letterSpacing: -1.5px
  display-clock-mobile:
    fontFamily: "Alata"
    fontSize: 32px
    fontWeight: 400
    lineHeight: 36px
    letterSpacing: -0.5px
  headline-lg:
    fontFamily: "Alata"
    fontSize: 24px
    fontWeight: 400
    lineHeight: 32px
    letterSpacing: -0.25px
  title-lg:
    fontFamily: "Instrument Sans"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
  title-md:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
  body-lg:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
  body-md:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
  label-lg:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
  label-md:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
  label-sm:
    fontFamily: "Red Hat Mono"
    fontSize: 11px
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

Strictly flat. No drop shadows, no ambient elevation, no blurs, and no gradients. Interactive containers, pills, and modal sheets are separated from the white ground using flat grey surface fills (`surface-container-low`, `surface-container`) and crisp 1px `outline-variant` borders.

## Shapes

Clean, restrained Android utility geometry with consistent corner radii across buttons, pills, cards, and dialogs.

```yaml
rounded:
  sm: 4px
  DEFAULT: 8px
  md: 12px
  lg: 16px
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

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **List** → `@components/list.html` — `list-single`, `list-two-line`, `list-leading-icon`, `list-trailing-action`, `list-interactive`, `list-interactive-2`
- **Modal** → `@components/modal.html` — `modal-standard`, `modal-alert`, `modal-drawer`
- **Stepper** → `@components/stepper.html` — `stepper-standard`, `stepper-invalid`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
- **Toggle** → `@components/toggle.html` — `toggle-standard`, `toggle-label`, `toggle-description`
