# Dashing Magnifier Wiki

**Dashing Magnifier** is a native Android magnifier app built for Google Pixel 10, designed to help users read small text in low-light conditions — like a restaurant menu in a dim setting.

Built with Kotlin, Jetpack Compose, Material 3 (Material You), and CameraX.

---

## Quick Links

| Page | Description |
|------|-------------|
| [Getting Started](Getting-Started) | Setup, build, and run the app |
| [Architecture](Architecture) | MVVM pattern, state management, module layout |
| [Project Structure](Project-Structure) | File-by-file breakdown of the codebase |
| [Features](Features) | Complete feature list with implementation notes |
| [UI & UX Design](UI-UX-Design) | Material 3 design system, layout, color, typography |
| [Camera Integration](Camera-Integration) | CameraX setup, zoom, torch, focus, capture |
| [Color Filters](Color-Filters) | Filter pipeline and ColorMatrix definitions |
| [Quick Launch](Quick-Launch) | Quick Settings tile and home screen widget |
| [Contributing](Contributing) | Code style, branching, and PR guidelines |

---

## At a Glance

| Property | Value |
|----------|-------|
| Launcher Label | Magnifier |
| Package | `com.dashingmagnifier.app` |
| Min SDK | 36 (Android 16) |
| Target SDK | 36 |
| Language | Kotlin 2.1 |
| UI | Jetpack Compose + Material 3 |
| Camera | CameraX 1.4 |
| Architecture | Single-Activity, MVVM |
| Widget | Jetpack Glance |

---

## Use Case

> I'm at a dark restaurant and trying to read the menu with small font. My eyes aren't as sharp as before.

The app addresses this by combining:
- **High zoom** (up to 10x) to enlarge small text
- **Flashlight** to illuminate the menu
- **Exposure boost** to brighten the camera image
- **Color filters** (high contrast, inverted) to maximize readability
- **Freeze frame** to capture and study a stable image
- **Screen-as-light** to use the phone screen itself as ambient light
