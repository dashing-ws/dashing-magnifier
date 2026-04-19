# Architecture

## Overview

Dashing Magnifier follows a **Single-Activity MVVM** architecture using Jetpack Compose for the UI layer and `StateFlow` for reactive state management.

```
┌──────────────────────────────────────────────┐
│                  MainActivity                 │
│  (enableEdgeToEdge, setContent)               │
├──────────────────────────────────────────────┤
│              DashingMagnifierTheme            │
│  (Material 3 dynamic color)                   │
├──────────────────────────────────────────────┤
│               CameraScreen                    │
│  ┌──────────────┐  ┌──────────────────────┐  │
│  │ CameraViewModel│  │  AndroidView        │  │
│  │ (StateFlow)   │  │  (CameraX PreviewView)│  │
│  └───────┬───────┘  └──────────────────────┘  │
│          │                                    │
│  ┌───────▼───────────────────────────────┐   │
│  │          CameraUiState                 │   │
│  │  zoomRatio, exposure, torch, lens,     │   │
│  │  filter, focusLock, screenLight,       │   │
│  │  snapshotBitmap, permissionGranted     │   │
│  └────────────────────────────────────────┘   │
├──────────────────────────────────────────────┤
│  Overlays (conditionally shown):              │
│  • SnapshotOverlay   (when bitmap != null)   │
│  • FilterBottomSheet (when showFilterSheet)  │
│  • ScreenLightMode   (when isScreenLight)    │
│  • PermissionRequest (when !permissionGranted)│
└──────────────────────────────────────────────┘
```

## State Management

All UI state lives in a single `CameraUiState` data class, held by `CameraViewModel` via `MutableStateFlow`. The Compose UI observes it with `collectAsStateWithLifecycle()`.

```kotlin
data class CameraUiState(
    val zoomRatio: Float,
    val exposureCompensation: Int,
    val isTorchOn: Boolean,
    val lensFacing: Int,
    val filterType: FilterType,
    val isFocusLocked: Boolean,
    val isScreenLight: Boolean,
    val showFilterSheet: Boolean,
    val snapshotBitmap: Bitmap?,
    val isCameraPermissionGranted: Boolean,
)
```

### Why a single state object?

- **Atomic updates** — all fields update together, preventing inconsistent states
- **Easy snapshot** — the entire UI state can be logged or restored
- **Simple testing** — assert against one object

## Data Flow

```
User action → ViewModel method → _uiState.update { ... } → StateFlow emits → Compose recomposes
                                                            ↓
                                              LaunchedEffect applies to CameraX
                                              (setZoomRatio, enableTorch, etc.)
```

Camera hardware changes (zoom range, exposure range) flow back into the ViewModel via `setZoomRange()` / `setExposureRange()` called from the `AndroidView` factory.

## Key Design Decisions

| Decision | Rationale |
|----------|-----------|
| Single Activity | No navigation needed — the app is one screen with overlays |
| ViewModel (no Hilt) | Simple app with one ViewModel; DI framework is overkill |
| `AndroidView` for CameraX | CameraX `PreviewView` is a View; Compose doesn't have a native camera composable |
| `StateFlow` over `LiveData` | Better Compose integration via `collectAsStateWithLifecycle()` |
| Local `bindCamera()` function | Keeps camera binding logic close to where it's used; called from both `factory` and `LaunchedEffect(lensFacing)` |
| In-memory snapshot | Bitmap stored in ViewModel state; not persisted until user explicitly saves |
