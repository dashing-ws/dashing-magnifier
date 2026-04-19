# Color Filters

## Overview

The app provides five color filter presets that modify how the captured image appears. Filters are defined as `ColorMatrix` transformations and applied to the bitmap at capture time.

## Filter Definitions

Filters are defined in `FilterType.kt` as an enum:

```kotlin
enum class FilterType(val label: String) {
    NORMAL("Normal"),
    HIGH_CONTRAST("Hi-Contrast"),
    INVERTED("Inverted"),
    GRAYSCALE("Grayscale"),
    WARM_TINT("Warm Tint");

    fun toColorMatrix(): ColorMatrix? { ... }
}
```

### Normal

Returns `null` (no transformation). The bitmap is used as-is.

### High Contrast

```
 3  -1  -1   0  -80
-1   3  -1   0  -80
-1  -1   3   0  -80
 0   0   0   1    0
```

**Effect:** Amplifies the difference between RGB channels (3x own, -1x others) with a -80 brightness offset. Makes text stand out sharply against backgrounds.

**Best for:** Reading small printed text on colored paper or menus.

### Inverted

```
-1   0   0   0  255
 0  -1   0   0  255
 0   0  -1   0  255
 0   0   0   1    0
```

**Effect:** Negates each color channel and adds 255, producing a photographic negative.

**Best for:** Light text on dark backgrounds, or creating a dark-mode view of printed materials.

### Grayscale

Uses Android's built-in `ColorMatrix.setSaturation(0f)` which produces:

```
0.213  0.715  0.072  0  0
0.213  0.715  0.072  0  0
0.213  0.715  0.072  0  0
  0      0      0    1  0
```

**Effect:** Removes all color information using standard luminance weights.

**Best for:** Reducing visual noise from colorful designs so text is easier to focus on.

### Warm Tint

```
1.2   0     0     0   10
 0   1.05   0     0    5
 0    0    0.8    0  -10
 0    0     0     1    0
```

**Effect:** Boosts red and green channels, reduces blue. Creates a warm amber tone.

**Best for:** Reducing blue light strain during extended reading. Easier on the eyes in dim lighting.

## Application Pipeline

Filters are applied **at capture time**, not in real-time on the preview. This approach:
- Avoids frame-rate overhead on the live preview
- Gives the user a clean, unmodified viewfinder
- Applies the filter to the highest-quality captured image

```kotlin
private fun applyFilter(source: Bitmap, filterType: FilterType): Bitmap {
    val matrix = filterType.toColorMatrix() ?: return source
    val result = source.copy(Bitmap.Config.ARGB_8888, true)
    val canvas = Canvas(result)
    val paint = Paint().apply {
        colorFilter = ColorMatrixColorFilter(matrix)
    }
    canvas.drawBitmap(source, 0f, 0f, paint)
    return result
}
```

## UI: Filter Bottom Sheet

The filter selection UI is a Material 3 `ModalBottomSheet` containing a `FlowRow` of filter chips. Each chip shows:
- A **60×60dp preview square** with the filter's approximate color scheme and "Aa" text
- The **filter name** below
- A **primary-colored border** when selected

The sheet is opened by tapping the palette icon (🎨) in the toolbar.

## Adding a New Filter

1. Add a new entry to the `FilterType` enum with a `label`
2. Add the `ColorMatrix` in `toColorMatrix()`
3. Add preview colors in `FilterBottomSheet.kt`:
   - `previewBackground()` — chip background color
   - `previewForeground()` — chip text color
4. The UI will automatically include it (iterates `FilterType.entries`)
