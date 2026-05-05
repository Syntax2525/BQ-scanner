---
name: BQ Scanner Design System
colors:
  surface: '#f9f9f9'
  surface-dim: '#dadada'
  surface-bright: '#f9f9f9'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f3f3f3'
  surface-container: '#eeeeee'
  surface-container-high: '#e8e8e8'
  surface-container-highest: '#e2e2e2'
  on-surface: '#1a1c1c'
  on-surface-variant: '#594139'
  inverse-surface: '#2f3131'
  inverse-on-surface: '#f0f1f1'
  outline: '#8d7168'
  outline-variant: '#e1bfb5'
  surface-tint: '#ab3500'
  primary: '#ab3500'
  on-primary: '#ffffff'
  primary-container: '#ff6b35'
  on-primary-container: '#5f1900'
  inverse-primary: '#ffb59d'
  secondary: '#0060ac'
  on-secondary: '#ffffff'
  secondary-container: '#68abff'
  on-secondary-container: '#003e73'
  tertiary: '#5f5e5e'
  on-tertiary: '#ffffff'
  tertiary-container: '#9b9999'
  on-tertiary-container: '#323131'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#ffdbd0'
  primary-fixed-dim: '#ffb59d'
  on-primary-fixed: '#390c00'
  on-primary-fixed-variant: '#832600'
  secondary-fixed: '#d4e3ff'
  secondary-fixed-dim: '#a4c9ff'
  on-secondary-fixed: '#001c39'
  on-secondary-fixed-variant: '#004883'
  tertiary-fixed: '#e5e2e1'
  tertiary-fixed-dim: '#c8c6c5'
  on-tertiary-fixed: '#1b1c1c'
  on-tertiary-fixed-variant: '#474746'
  background: '#f9f9f9'
  on-background: '#1a1c1c'
  surface-variant: '#e2e2e2'
typography:
  display-lg:
    fontFamily: Space Grotesk
    fontSize: 57px
    fontWeight: '700'
    lineHeight: 64px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: Space Grotesk
    fontSize: 32px
    fontWeight: '600'
    lineHeight: 40px
  headline-md:
    fontFamily: Space Grotesk
    fontSize: 28px
    fontWeight: '600'
    lineHeight: 36px
  title-lg:
    fontFamily: Inter
    fontSize: 22px
    fontWeight: '500'
    lineHeight: 28px
  title-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '500'
    lineHeight: 24px
    letterSpacing: 0.15px
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
    letterSpacing: 0.5px
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
    letterSpacing: 0.25px
  label-lg:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
    letterSpacing: 0.1px
  label-sm:
    fontFamily: Inter
    fontSize: 11px
    fontWeight: '500'
    lineHeight: 16px
    letterSpacing: 0.5px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  unit: 8px
  margin-mobile: 16px
  gutter: 12px
  stack-sm: 4px
  stack-md: 8px
  stack-lg: 16px
  inset-squish: 8px 16px
  inset-stretch: 16px 24px
---

## Brand & Style

The brand personality for this design system is centered on **technical precision** blended with **approachable utility**. As a utility tool for Android, it prioritizes speed of recognition and clarity of information. The target audience ranges from casual shoppers to logistics professionals, requiring a UI that feels both "high-tech" and "effortlessly simple."

The design style follows a **Corporate / Modern** aesthetic, strictly adhering to Material Design 3 (M3) principles but elevated with a specific focus on high-contrast accessibility and exaggerated roundedness. The goal is to evoke a sense of reliability and instantaneous feedback, ensuring the user feels the app is an extension of their device's hardware.

## Colors

This design system utilizes a high-energy primary palette to signify action and scanning states. 
- **Primary Orange:** Used for critical action paths, scan viewfinders, and success states. It provides high visibility against the off-white background.
- **Secondary Blue:** Reserved for secondary information, such as history logs, link previews, and informational chips.
- **Neutral Palette:** Employs an off-white background (#FAFAFA) to reduce eye strain, while using a deep Charcoal (#212121) for text to maintain a high contrast ratio (minimum 7:1 for body text).
- **Surface Strategy:** Surfaces are kept pure white (#FFFFFF) to create a distinct visual separation from the background when layered.

## Typography

The typography system pairs **Space Grotesk** for headlines with **Inter** for functional text. 
- **Space Grotesk** provides a geometric, slightly futuristic feel that aligns with the "scanner" technology theme. It is used sparingly for large titles and "Scan Success" headers.
- **Inter** handles all utilitarian data—barcode numbers, URLs, and settings. It is chosen for its exceptional readability at small sizes on mobile screens. 
- A clear hierarchy is maintained by using a significant weight jump between body text and title labels to ensure scannability in high-glare environments (like scanning outdoors).

## Layout & Spacing

The layout follows a **Fluid Grid** model optimized for Android handheld devices. 
- **The 8dp Rhythm:** All spacing must be a multiple of 8px to align with the Android pixel grid.
- **Safe Zones:** A 16px horizontal margin is mandatory for all screen edges to prevent content from touching the device bezel.
- **Scanning Viewport:** The primary scanner interface should be centered with a 24px internal margin to allow the camera feed to dominate the layout while keeping UI controls accessible at the bottom "thumb-zone."
- **Stacking:** Vertical spacing between cards in the history list should be 12px to maintain a clear distinction between entries while maximizing content density.

## Elevation & Depth

This design system uses **Tonal Layers** combined with **Ambient Shadows** to communicate hierarchy.
- **Level 0 (Background):** #FAFAFA. Used for the main app canvas.
- **Level 1 (Cards/Lists):** #FFFFFF with a subtle 2% Primary Orange tint overlay to suggest interactivity. Shadows are soft and diffused (Blur 8px, Y-offset 2px, 5% opacity).
- **Level 2 (Active States/FAB):** Increased shadow depth (Blur 12px, Y-offset 4px, 10% opacity) and a distinct white surface.
- **Modal Sheets:** Scanned results are presented in Bottom Sheets that use a Level 3 elevation, creating a physical "overlay" feeling that demands user attention.

## Shapes

The shape language is defined by **large, friendly radii** that soften the technical nature of the app.
- **Small Elements (Chips/Labels):** Use 8px (0.5rem) radius.
- **Medium Elements (Buttons/Inputs):** Use 16px (1rem) radius.
- **Large Elements (Cards/Bottom Sheets):** Use 24px (1.5rem) radius for a modern, distinctively "soft" Material 3 look.
- **The Viewfinder:** The scanner's corner brackets should mirror the "large" radius (24px) to create visual harmony between the UI and the camera interface.

## Components

- **Buttons:** Primary buttons use a full-fill Primary Orange with White text. Secondary buttons use a Primary Orange outline (2px) with a transparent background. All buttons have a minimum height of 48dp for touch accessibility.
- **Cards:** Used for History entries. Cards should feature a 1px border (#EEEEEE) and 16px internal padding. The left edge may include a color-coded strip (Blue for info, Orange for action).
- **Viewfinder:** A central square with 24px rounded corners and a pulsing Primary Orange stroke (3px).
- **Input Fields:** Search bars and manual code entry fields use a 16px radius with the #FAFAFA background to "recess" into the white surface.
- **Bottom Navigation:** Uses M3-style pill indicators for active states, utilizing the Secondary Blue color for the active indicator icon background.
- **Chips:** For category filtering (e.g., "URLs", "Wi-Fi", "Products"), use pill-shaped chips with a 4px horizontal gap.