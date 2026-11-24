# Camera Integration

## CameraX Overview

The app uses **CameraX** (version 1.4.x) for all camera operations. CameraX is a Jetpack library that abstracts camera2 complexity and provides lifecycle-aware camera management.

### Dependencies

```toml
# gradle/libs.versions.toml
camerax = "1.4.1"

camerax-core     = { group = "androidx.camera", name = "camera-core" }
camerax-camera2  = { group = "androidx.camera", name = "camera-camera2" }
camerax-lifecycle = { group = "androidx.camera", name = "camera-lifecycle" }
camerax-view     = { group = "androidx.camera", name = "camera-view" }
```

## Camera Binding

Camera is bound in a local `bindCamera()` function inside `CameraScreen`. This function is called:

1. **On initial creation** — from the `AndroidView` `factory` lambda
2. **On lens flip** — from `LaunchedEffect(uiState.lensFacing)`

```kotlin
fun bindCamera(previewView: PreviewView) {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
    cameraProviderFuture.addListener({
        val cameraProvider = cameraProviderFuture.get()

        val preview = Preview.Builder().build().also {
            it.surfaceProvider = previewView.surfaceProvider
        }

        val capture = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .build()

        val selector = CameraSelector.Builder()
            .requireLensFacing(uiState.lensFacing)
            .build()

        cameraProvider.unbindAll()
        val cam = cameraProvider.bindToLifecycle(
            lifecycleOwner, selector, preview, capture,
        )
        camera = cam
    }, ContextCompat.getMainExecutor(context))
}
```

### Use Cases Bound

| Use Case | Purpose |
|----------|---------|
| `Preview` | Live viewfinder in `PreviewView` |
| `ImageCapture` | Freeze-frame capture on button press |

`ImageAnalysis` is not used (no OCR or real-time processing).

## Zoom

### Slider → Camera

```kotlin
LaunchedEffect(uiState.zoomRatio) {
    camera?.cameraControl?.setZoomRatio(uiState.zoomRatio)
}
```

### On-Screen Zoom

The camera's zoom ratio does not say what the person sees. The same "1x" looks bigger on a large
screen and smaller behind a wide lens. The slider and its label use on-screen zoom:

```
on-screen zoom = camera zoom ratio × screenZoomFactor
screenZoomFactor = (focal length ÷ 100 mm) × (screen mm per sensor mm)
```

`ScreenZoom.kt` reads the focal length and sensor size through `Camera2CameraInfo`, the preview
stream shape from `Preview.resolutionInfo`, and the screen density from `DisplayMetrics.xdpi`.
100 mm is the reference distance from lens to page (`REFERENCE_DISTANCE_MM`). The phone cannot
measure that distance, so the label is exact only there. If the phone does not report its lens
data the factor stays 1.0.

The ViewModel and the saved preference still hold the camera zoom ratio. `CameraScreen` converts
at the slider.

### Slider Scale

`ZoomSlider` works in track position (0..1) and `ZoomScale` converts it to on-screen zoom and back.

```
ln(zoom / base) = span · (a·t + (1 − a)·t⁴)
```

`a` is solved so that `COMFORT_ZOOM` (1.3x) sits at `COMFORT_POSITION` (50% of the track).
With a 1x–10x range:

| Track | 0% | 20% | 40% | 50% | 60% | 70% | 80% | 90% | 100% |
|-------|----|-----|-----|-----|-----|-----|-----|-----|------|
| Zoom | 1.0 | 1.06 | 1.17 | 1.3 | 1.5 | 2.0 | 2.9 | 4.8 | 10 |

Going from 1.2x to 1.4x takes 12% of the track (2% on a linear track). Zoom below life size
(a wide lens, a small screen) gets at most the first 10% of the track. To tune the feel, change
the `COMFORT_*` constants in `ZoomScale.kt`.

### Pinch-to-Zoom

```kotlin
.pointerInput(Unit) {
    detectTransformGestures { _, _, zoom, _ ->
        val newZoom = uiState.zoomRatio * zoom
        viewModel.setZoomRatio(newZoom)  // coerced in ViewModel
    }
}
```

### Range Detection

On bind, the camera's zoom range is read and stored:

```kotlin
val zoomState = cam.cameraInfo.zoomState.value
viewModel.setZoomRange(
    zoomState.minZoomRatio,
    zoomState.maxZoomRatio,
)
```

The ViewModel caps the top at 10x on-screen zoom (`MAX_SCREEN_ZOOM`).

## Torch

```kotlin
LaunchedEffect(uiState.isTorchOn) {
    camera?.cameraControl?.enableTorch(uiState.isTorchOn)
}
```

Torch is automatically disabled when switching to the front camera (in `flipCamera()`).

## Exposure Compensation

```kotlin
LaunchedEffect(uiState.exposureCompensation) {
    camera?.cameraControl?.setExposureCompensationIndex(uiState.exposureCompensation)
}
```

The range is read from `cam.cameraInfo.exposureState.exposureCompensationRange`.

## Tap-to-Focus

When focus is not locked, tapping the preview triggers auto-focus at the tap point:

```kotlin
detectTapGestures { tapOffset ->
    val pv = previewViewRef ?: return@detectTapGestures
    val factory = pv.meteringPointFactory
    val point = factory.createPoint(tapOffset.x, tapOffset.y)
    val action = FocusMeteringAction.Builder(point).build()
    camera?.cameraControl?.startFocusAndMetering(action)
}
```

When focus is locked, tap gestures are ignored. Unlocking calls `cancelFocusAndMetering()`.

## Image Capture

```kotlin
imageCapture?.takePicture(
    cameraExecutor,
    object : ImageCapture.OnImageCapturedCallback() {
        override fun onCaptureSuccess(image: ImageProxy) {
            val bitmap = image.toBitmap()
            val filtered = applyFilter(bitmap, uiState.filterType)
            viewModel.setSnapshot(filtered)
            image.close()
        }
    },
)
```

- Capture mode: `MAXIMIZE_QUALITY`
- Runs on a single-thread executor (`cameraExecutor`)
- The `ImageProxy` is converted to `Bitmap`, the active color filter is applied, and stored in the ViewModel
- The `ImageProxy` is closed immediately after conversion

## Lifecycle

- Camera is bound to the **Activity lifecycle** via `bindToLifecycle(lifecycleOwner, ...)`
- `FLAG_KEEP_SCREEN_ON` is set in a `DisposableEffect` and cleared on dispose
- The `cameraExecutor` is shut down on dispose
- Screen brightness is restored to original value on dispose
