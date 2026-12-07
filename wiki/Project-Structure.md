# Project Structure

```
dashing-magnifier/
├── README.md
├── .gitignore
├── build.gradle.kts              ← Root build file (plugin declarations)
├── settings.gradle.kts           ← Project settings, dependency repos
├── gradle.properties             ← JVM args, AndroidX flags
├── gradle/
│   ├── libs.versions.toml        ← Version catalog (all dependency versions)
│   └── wrapper/
│       └── gradle-wrapper.properties
└── app/
    ├── build.gradle.kts          ← App module: SDK config, dependencies
    ├── proguard-rules.pro        ← R8/ProGuard rules for release
    └── src/main/
        ├── AndroidManifest.xml   ← Permissions, activity, service, receiver
        ├── res/
        │   ├── mipmap-mdpi/
        │   │   ├── ic_launcher.png        ← 48×48 app icon
        │   │   └── ic_launcher_round.png
        │   ├── mipmap-hdpi/
        │   │   ├── ic_launcher.png        ← 72×72
        │   │   └── ic_launcher_round.png
        │   ├── mipmap-xhdpi/
        │   │   ├── ic_launcher.png        ← 96×96
        │   │   └── ic_launcher_round.png
        │   ├── mipmap-xxhdpi/
        │   │   ├── ic_launcher.png        ← 144×144
        │   │   └── ic_launcher_round.png
        │   ├── mipmap-xxxhdpi/
        │   │   ├── ic_launcher.png        ← 192×192
        │   │   └── ic_launcher_round.png
        │   ├── values/
        │   │   └── strings.xml
        │   └── xml/
        │       ├── file_paths.xml             ← FileProvider paths for Share and Text
        │       └── magnifier_widget_info.xml  ← Widget metadata
        └── java/com/dashingmagnifier/app/
            ├── DashingMagnifierApp.kt   ← Application subclass
            ├── MainActivity.kt          ← Single activity, edge-to-edge
            ├── ui/
            │   ├── theme/
            │   │   ├── Color.kt         ← M3 teal color palette
            │   │   ├── Type.kt          ← Typography definitions
            │   │   └── Theme.kt         ← Dynamic color + dark/light schemes
            │   ├── camera/
            │   │   ├── CameraScreen.kt      ← Main screen composable
            │   │   ├── CameraViewModel.kt   ← UI state + actions
            │   │   └── ScreenZoom.kt        ← Camera zoom ratio → on-screen zoom
            │   ├── snapshot/
            │   │   └── SnapshotOverlay.kt   ← Frozen image viewer
            │   ├── filters/
            │   │   ├── FilterType.kt        ← Enum + ColorMatrix defs
            │   │   └── FilterBottomSheet.kt ← M3 ModalBottomSheet
            │   └── components/
            │       ├── CaptureButton.kt     ← FAB capture button
            │       ├── ToolbarButton.kt     ← Toggle + icon buttons
            │       ├── ZoomSlider.kt        ← Zoom control slider
            │       ├── ZoomScale.kt         ← Track position ↔ zoom ratio curve
            │       └── BrightnessSlider.kt  ← Exposure control slider
            ├── util/
            │   ├── MediaStoreHelper.kt  ← Save bitmap to gallery
            │   └── SnapshotSharing.kt   ← Share sheet and Google Lens
            ├── service/
            │   └── MagnifierTileService.kt  ← Quick Settings tile
            └── widget/
                └── MagnifierWidget.kt   ← Glance 1×1 home widget
```

## File Responsibilities

### Entry Points

| File | Role |
|------|------|
| `DashingMagnifierApp.kt` | `Application` subclass (currently empty, ready for global init) |
| `MainActivity.kt` | Sets up edge-to-edge, applies theme, hosts `CameraScreen` |

### UI Layer (`ui/`)

| Directory | Files | Purpose |
|-----------|-------|---------|
| `theme/` | `Color.kt`, `Type.kt`, `Theme.kt` | Material 3 theming with dynamic color support |
| `camera/` | `CameraScreen.kt`, `CameraViewModel.kt`, `ScreenZoom.kt` | Main camera view and all state management |
| `snapshot/` | `SnapshotOverlay.kt` | Full-screen frozen image with save/share/dismiss |
| `filters/` | `FilterType.kt`, `FilterBottomSheet.kt` | Color filter definitions and selection UI |
| `components/` | `CaptureButton.kt`, `ToolbarButton.kt`, `ZoomSlider.kt`, `BrightnessSlider.kt` | Reusable M3 controls |

### Utilities (`util/`)

| File | Purpose |
|------|---------|
| `MediaStoreHelper.kt` | Saves bitmaps to `Pictures/DashingMagnifier/` |
| `SnapshotSharing.kt` | Sends a snapshot through the cache and a `FileProvider`: to the share sheet (Share) or to Google Lens (Text, share sheet when the Google app is missing) |

### System Integration (`service/`, `widget/`)

| File | Purpose |
|------|---------|
| `MagnifierTileService.kt` | Quick Settings tile → launches `MainActivity` |
| `MagnifierWidget.kt` | Glance `GlanceAppWidget` + `GlanceAppWidgetReceiver` |
