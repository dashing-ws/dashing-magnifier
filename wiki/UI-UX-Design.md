# UI & UX Design

## Design Philosophy

- **Material 3 + Material You** — dynamic color from the user's wallpaper
- **Dark theme by default** — reduces glare in low-light (the primary use case)
- **Immersive full-screen** — edge-to-edge camera, transparent system bars
- **Large touch targets** — designed to be usable without glasses
- **Minimal chrome** — controls overlay the camera with a gradient fade, not a solid bar

## Layout

### Main Camera Screen

```
┌──────────────────────────────────┐
│  [Status bar — transparent]      │
│                                  │
│                                  │
│       LIVE CAMERA PREVIEW        │
│       (full-screen, edge         │
│        to edge)                  │
│                                  │
│                                  │
│  ┌────────────────────────────┐  │
│  │  🔍 Zoom: ──●────────  10x│  │  ← M3 Slider
│  └────────────────────────────┘  │
│  ┌────────────────────────────┐  │
│  │  ☀ Brightness: ───●─────  │  │  ← Exposure Slider
│  └────────────────────────────┘  │
│                                  │
│  ┌────────────────────────────┐  │
│  │ 🔦  📷  [ ⏺ ]  🎨  🔒    │  │  ← Toolbar
│  │                  💡         │  │  ← Screen Light toggle
│  └────────────────────────────┘  │
│  [Nav bar — transparent]         │
└──────────────────────────────────┘
```

### Snapshot Overlay

```
┌──────────────────────────────────┐
│                          [ ✕ ]   │
│                                  │
│       FROZEN IMAGE               │
│       (pinch-to-zoom works)      │
│                                  │
│                                  │
│    Captured at 6:38 PM           │
│   [ 💾 Save ]  [ 📤 Share ]     │
└──────────────────────────────────┘
```

### Filter Bottom Sheet

```
┌──────────────────────────────────┐
│  ──── (drag handle)              │
│  Color Filters                   │
│                                  │
│  [Normal] [Hi-Contrast] [Invert] │
│  [Grayscale] [Warm Tint]        │
└──────────────────────────────────┘
```

## App Icon & Launcher Label

The launcher label displayed under the icon is **"Magnifier"** (set via `app_name` in `strings.xml`).

### Icon Assets

Custom pre-composed PNG icons are provided across all density buckets:

| Density | Folder | Size |
|---------|--------|------|
| mdpi | `mipmap-mdpi/` | 48×48 |
| hdpi | `mipmap-hdpi/` | 72×72 |
| xhdpi | `mipmap-xhdpi/` | 96×96 |
| xxhdpi | `mipmap-xxhdpi/` | 144×144 |
| xxxhdpi | `mipmap-xxxhdpi/` | 192×192 |

Each folder contains `ic_launcher.png` (square) and `ic_launcher_round.png` (circular mask variant). The icons are referenced in `AndroidManifest.xml` via `android:icon="@mipmap/ic_launcher"`.

> **Note:** Adaptive icon XMLs (`mipmap-anydpi-v26`) were removed in favor of the custom PNG icons to ensure the designed icon appears consistently on all launchers.

---

## Color System

### Dynamic Color (Material You)

On Pixel 10 (API 36), the app uses `dynamicDarkColorScheme(context)` / `dynamicLightColorScheme(context)` to derive colors from the user's wallpaper. This happens automatically via the theme in `Theme.kt`.

### Fallback Palette

When dynamic color is unavailable, the app falls back to a **teal** seed color palette:

| Token | Dark | Light |
|-------|------|-------|
| `primary` | `#A0D5D2` | `#00504D` |
| `onPrimary` | `#003735` | `#DEE4E3` |
| `primaryContainer` | `#00504D` | `#BBECE9` |
| `surface` | `#0E1514` | `#DEE4E3` |
| `onSurface` | `#DEE4E3` | `#0E1514` |
| `onSurfaceVariant` | `#BEC9C7` | `#3F4948` |

Defined in `Color.kt` and `Theme.kt`.

## Typography

Uses the system default `FontFamily.SansSerif` (Google Sans on Pixel devices). Key styles:

| Style | Size | Weight | Usage |
|-------|------|--------|-------|
| `titleLarge` | 22sp | Medium | Sheet titles, screen light text |
| `labelLarge` | 14sp | Medium | Button labels |
| `labelMedium` | 12sp | Medium | Slider values |
| `labelSmall` | 11sp | Medium | Toolbar icon labels |

## Component Specs

### Capture Button (FAB)
- Size: **72×72dp**
- Corner radius: **24dp** (M3 large FAB shape)
- Color: `primary` / `onPrimary`
- Elevation: 6dp default, 12dp pressed
- Icon: `Icons.Filled.Circle` at 32dp

### Toolbar Buttons
- Size: **48×48dp**
- Shape: `FilledIconToggleButton` / `FilledIconButton`
- Default: `surfaceContainerHigh` / `onSurfaceVariant`
- Active: `primaryContainer` / `onPrimaryContainer`
- Icon size: 22dp
- Label below: `labelSmall` style

### Sliders
- Full-width with 16dp horizontal padding
- Left icon: 20dp, `onSurfaceVariant` tint
- Track colors: `primary` (active), `outlineVariant` (inactive)
- Right label: value text in `labelMedium`

### Controls Overlay
- Gradient: transparent → 70% surface → 95% surface (vertical)
- Respects system bar insets via `systemBarsPadding()`

## Accessibility

- All interactive elements have `contentDescription`
- Large touch targets (48dp minimum)
- High contrast filter specifically designed for low-vision users
- Haptic feedback provides non-visual confirmation
- Screen-as-light mode uses maximum brightness
