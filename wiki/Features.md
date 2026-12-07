# Features

## Core Features

### 1. Live Camera Preview

Full-screen edge-to-edge camera preview using CameraX `PreviewView` embedded in Compose via `AndroidView`. Defaults to the rear camera. Transparent status and navigation bars for maximum viewfinder area.

**File:** `CameraScreen.kt`

### 2. Zoom (1x–10x)

Two input methods:
- **Slider** — Material 3 `Slider` at the bottom of the screen, displays current ratio (e.g. "3.5x")
- **Pinch-to-zoom** — `detectTransformGestures` on the preview area

The slider and its label work in **on-screen zoom**: the size of a thing on the screen divided by its
real size, with the page 10 cm from the lens. 1.0x means life size. The app works this out for each
phone from the lens, the sensor and the screen (`ScreenZoom.kt`), so the slider feels the same on
every phone. The slider stops at 10x on-screen, or earlier if the camera cannot reach it.

The slider track is curved (`ZoomScale.kt`). People read just above life size, so 1.3x sits in the
middle of the track and the second half covers the rest up to 10x.
See [Camera Integration](Camera-Integration#slider-scale).

**Files:** `ZoomSlider.kt`, `ZoomScale.kt`, `ScreenZoom.kt`, `CameraScreen.kt`, `CameraViewModel.kt`

### 3. Flashlight Toggle

Simple on/off toggle button using CameraX `CameraControl.enableTorch()`. Icon switches between `FlashlightOn` and `FlashlightOff`. Automatically turns off when switching to front camera.

**Files:** `CameraScreen.kt`, `CameraViewModel.kt`

### 4. Camera Flip

Switches between `LENS_FACING_BACK` and `LENS_FACING_FRONT`. Triggers a full camera rebind via `LaunchedEffect(uiState.lensFacing)`. Torch is disabled when flipping to front camera (front cameras don't have a torch).

**Files:** `CameraScreen.kt`, `CameraViewModel.kt`

### 5. Capture / Freeze Frame

Dedicated **FAB** (floating action button) at the center of the toolbar. Uses `ImageCapture.takePicture()` in `CAPTURE_MODE_MAXIMIZE_QUALITY` mode. The captured `ImageProxy` is converted to a `Bitmap`, the active color filter is applied, and the result is stored in `CameraUiState.snapshotBitmap`.

**Files:** `CaptureButton.kt`, `CameraScreen.kt`

### 6. Snapshot Overlay

When `snapshotBitmap` is non-null, a full-screen overlay displays the frozen image. Features:
- **Pinch-to-zoom** — independent of the camera zoom; uses `graphicsLayer` scale/translate
- **Dismiss (✕)** — top-right close button, returns to live camera
- **Save** — writes JPEG to `Pictures/DashingMagnifier/` via `MediaStore`. This is the one button
  that puts a snapshot in the gallery.
- **Share** — launches the `ACTION_SEND` share sheet
- **Text** — opens the snapshot in Google Lens, where the person can select and copy the text,
  translate it or hear it read aloud. Android gives apps no text recognition of its own, so the
  app sends the image to the Google app (`ACTION_SEND` with `setPackage`), which opens Lens. When
  the Google app is missing or turned off, the share sheet opens instead. The app itself still has
  no internet permission.

Share and Text write the JPEG to `cache/shared/` and hand it over through a `FileProvider`. Each
send deletes copies older than one hour; the receiving app may read the file a while later, for
example an upload that waits for the network.

The buttons sit in a `FlowRow`: with large text they wrap to a second line. The buttons, the close
button and the "Captured at" time sit on the theme's `surface` color, so they stay readable on any
photo in both light and dark themes.

**Files:** `SnapshotOverlay.kt`, `MediaStoreHelper.kt`, `SnapshotSharing.kt`

---

## Enhancement Features

### 7. Brightness / Exposure Compensation

Second slider below the zoom slider. Controls `CameraControl.setExposureCompensationIndex()`. Range is read from `ExposureState` at camera bind time. Displays signed integer value (e.g. "+3", "-2").

Ideal for brightening the image in dim restaurants without using the flashlight (which can be too harsh).

**Files:** `BrightnessSlider.kt`, `CameraScreen.kt`, `CameraViewModel.kt`

### 8. Color Filters

Five filter presets accessible via a Material 3 `ModalBottomSheet`:

| Filter | Effect | Use Case |
|--------|--------|----------|
| **Normal** | No modification | Default |
| **High Contrast** | 3x contrast boost, -80 brightness offset | Small text on colored backgrounds |
| **Inverted** | Negative image | Light text on dark menus |
| **Grayscale** | Zero saturation | Reduces visual noise from colors |
| **Warm Tint** | Boosts red/green, reduces blue | Reduces blue light strain |

Filters are applied:
- **On capture** — `ColorMatrix` applied via `Canvas` + `Paint` to the captured bitmap
- Filter definitions are in `FilterType.toColorMatrix()`

**Files:** `FilterType.kt`, `FilterBottomSheet.kt`, `CameraScreen.kt`

### 9. Auto-Focus Lock

Tap the preview to focus on a specific point (uses `FocusMeteringAction` with `MeteringPointFactory`). Toggle the lock button to prevent the camera from re-focusing. When locked, tap gestures are ignored. Unlocking calls `cancelFocusAndMetering()`.

**Files:** `CameraScreen.kt`, `CameraViewModel.kt`

### 10. Screen-as-Light Mode

Fills the entire screen with white at maximum brightness. Useful as a supplementary light source when the flashlight alone isn't enough or the angle is awkward. Tap anywhere to dismiss.

Implementation:
- Sets `window.attributes.screenBrightness = 1f`
- Displays a white `Box` composable over the entire screen

**Files:** `CameraScreen.kt`, `CameraViewModel.kt`

### 11. Haptic Feedback

Vibration feedback on:
- **Capture** — `CONFIRM` haptic
- **Torch toggle** — `CONFIRM` haptic
- **Camera flip** — `CONFIRM` haptic
- **Focus lock toggle** — `CONFIRM` haptic
- **Snapshot dismiss** — `REJECT` haptic
- **Zoom slider** — `CLOCK_TICK` haptic (subtle)

Uses Android's `View.performHapticFeedback()` API.

**File:** `CameraScreen.kt`

---

## Bonus Features

### 12. Quick Settings Tile

A `TileService` that appears in the notification shade's Quick Settings panel. Tapping it launches `MainActivity` via `PendingIntent`.

**File:** `MagnifierTileService.kt`  
**Manifest:** Registered with `BIND_QUICK_SETTINGS_TILE` permission

### 13. Home Screen Widget

A 1×1 Glance `GlanceAppWidget` showing a magnifier emoji (🔍) with the dynamic `primaryContainer` color. Tapping launches `MainActivity`.

**Files:** `MagnifierWidget.kt`, `magnifier_widget_info.xml`

---

## Out of Scope

These features were considered but explicitly excluded:
- **OCR / Text Recognition** — ML Kit text detection
- **Text-to-Speech** — reading recognized text aloud
