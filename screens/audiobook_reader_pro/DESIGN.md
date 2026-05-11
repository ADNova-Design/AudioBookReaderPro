---
name: AudioBook Reader Pro
colors:
  surface: '#111319'
  surface-dim: '#111319'
  surface-bright: '#373940'
  surface-container-lowest: '#0c0e14'
  surface-container-low: '#191b22'
  surface-container: '#1e1f26'
  surface-container-high: '#282a30'
  surface-container-highest: '#33343b'
  on-surface: '#e2e2eb'
  on-surface-variant: '#ccc3d8'
  inverse-surface: '#e2e2eb'
  inverse-on-surface: '#2e3037'
  outline: '#958da1'
  outline-variant: '#4a4455'
  surface-tint: '#d2bbff'
  primary: '#d2bbff'
  on-primary: '#3f008e'
  primary-container: '#7c3aed'
  on-primary-container: '#ede0ff'
  inverse-primary: '#732ee4'
  secondary: '#4cd7f6'
  on-secondary: '#003640'
  secondary-container: '#03b5d3'
  on-secondary-container: '#00424e'
  tertiary: '#4edea3'
  on-tertiary: '#003824'
  tertiary-container: '#007650'
  on-tertiary-container: '#76ffc2'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#eaddff'
  primary-fixed-dim: '#d2bbff'
  on-primary-fixed: '#25005a'
  on-primary-fixed-variant: '#5a00c6'
  secondary-fixed: '#acedff'
  secondary-fixed-dim: '#4cd7f6'
  on-secondary-fixed: '#001f26'
  on-secondary-fixed-variant: '#004e5c'
  tertiary-fixed: '#6ffbbe'
  tertiary-fixed-dim: '#4edea3'
  on-tertiary-fixed: '#002113'
  on-tertiary-fixed-variant: '#005236'
  background: '#111319'
  on-background: '#e2e2eb'
  surface-variant: '#33343b'
typography:
  h1:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '700'
    lineHeight: '1.2'
    letterSpacing: -0.02em
  h2:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: '1.3'
    letterSpacing: -0.01em
  body-lg:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '400'
    lineHeight: '1.6'
    letterSpacing: '0'
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: '1.5'
    letterSpacing: '0'
  label-mono:
    fontFamily: Space Grotesk
    fontSize: 14px
    fontWeight: '500'
    lineHeight: '1'
    letterSpacing: 0.05em
  caption:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '500'
    lineHeight: '1.4'
    letterSpacing: 0.01em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  base: 4px
  xs: 4px
  sm: 8px
  md: 16px
  lg: 24px
  xl: 32px
  2xl: 48px
  gutter: 16px
  margin: 20px
---

## Brand & Style

The design system is anchored in a sophisticated, tech-forward aesthetic that balances high-end professionalism with an immersive reading atmosphere. It leverages **Glassmorphism** to create a sense of depth and hierarchy without cluttering the visual field, allowing the user to focus entirely on the literary content. 

The target audience consists of power users and bibliophiles who value a premium, distraction-free environment. The UI evokes a sense of "digital sanctuary"—calm, modern, and highly functional. By combining deep space backgrounds with translucent layers and vibrant accents, the interface feels both ethereal and grounded.

## Colors

This design system utilizes a "Midnight Deep" palette. The background is a singular, near-black tone (#0F1117) to maximize battery efficiency on OLED screens and minimize eye strain. 

Primary interactions are driven by a vivid Purple (#7C3AED), while a Cyan (#06B6D4) secondary accent provides a refreshing contrast for secondary actions or data visualizations. For success states, a clear Emerald Green (#10B981) is used. Glass surfaces use a 10% white tint to distinguish themselves from the background, creating a frosted overlay effect.

## Typography

The typography strategy prioritizes legibility in low-light environments. **Inter** serves as the primary workhorse for headlines and body copy, providing a neutral and highly functional personality. For technical data—such as timestamps, playback speeds, or file sizes—**Space Grotesk** (selected as the closest stylistic match for technical/geometric data needs) is used to provide a distinct "instrumental" feel.

Text Primary (#F8FAFC) is reserved for titles and active reading text, while Text Secondary (#CBD5E1) handles meta-information and labels to establish clear information hierarchy.

## Layout & Spacing

The layout follows a **fluid grid** model optimized for mobile constraints. A strict 4px base unit governs all dimensions, ensuring mathematical harmony across the interface. 

The standard horizontal margin is 20px to prevent content from crowding the screen edges. Vertical rhythm is maintained through 16px and 24px gaps. Elements such as book cards or player controls should span the full width of the safe area or be arranged in a 2-column grid with a 16px gutter.

## Elevation & Depth

Depth in this design system is achieved through **Glassmorphism** rather than traditional drop shadows. 

1. **Base Layer:** The solid #0F1117 background.
2. **Glass Layer:** Elements like cards, navigation bars, and modals use `rgba(255, 255, 255, 0.10)` with a `blur(10px)` backdrop filter.
3. **Stroke:** Every glass element must have a `1px` solid border of `rgba(255, 255, 255, 0.20)` to define its edges against the dark background.
4. **Soft Shadows:** Floating elements (FABs, Active Modals) employ a soft, ultra-diffused shadow (`0 8px 32px rgba(0,0,0,0.1)`) to lift them slightly off the glass surfaces without adding visual weight.

## Shapes

The design system uses a **Rounded** shape language to soften the high-tech aesthetic and make the app feel more approachable. 

The standard corner radius for cards, input fields, and major containers is **16px** (`1rem`). Smaller elements like buttons or chips utilize the same radius to maintain consistency. Floating action buttons and playback controls should be fully rounded (pill-shaped) to distinguish them as primary interactive touchpoints.

## Components

### Buttons & FABs
Primary buttons and Floating Action Buttons (FABs) utilize a linear gradient from **Primary Purple** to **Secondary Cyan** (45-degree angle). They feature white text for maximum contrast. State changes (hover/active) are handled by a 20% opacity increase of a white overlay.

### Glass Cards
Used for book entries and list items. These must implement the `backdrop-filter: blur(10px)` property. Padding inside cards is strictly 16px.

### Iconography
All icons must use the **Phosphor Icons Bold** style. Icons within buttons should be sized at 20px, while standalone navigation icons should be 24px.

### Playback Controls
The "Play/Pause" button is the focal point of the player view, styled with a glowing gradient. Progress bars use the Secondary Cyan for the filled portion and a 20% opacity white for the track.

### Input Fields
Search bars and text inputs use the glass style with Text Secondary as placeholder text. Upon focus, the 1px border transitions from white (20%) to the Primary Purple (100%).

### Monospace Labels
Use the monospaced font for chapter numbers (e.g., "01 / 12") and duration remaining, ensuring digits do not shift horizontally during countdowns.