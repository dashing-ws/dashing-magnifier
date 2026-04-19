# Quick Launch

## Quick Settings Tile

### What It Does

Adds a tile to the Android notification shade's Quick Settings panel. Tapping it launches the Dashing Magnifier app instantly — no need to find the app icon or widget.

### Implementation

**File:** `MagnifierTileService.kt`

```kotlin
class MagnifierTileService : TileService() {
    override fun onClick() {
        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        startActivityAndCollapse(pendingIntent)
    }
}
```

### Manifest Registration

```xml
<service
    android:name=".service.MagnifierTileService"
    android:exported="true"
    android:icon="@android:drawable/ic_menu_search"
    android:label="@string/app_name"
    android:permission="android.permission.BIND_QUICK_SETTINGS_TILE">
    <intent-filter>
        <action android:name="android.service.quicksettings.action.QS_TILE" />
    </intent-filter>
</service>
```

### User Setup

1. Pull down the notification shade twice to expand Quick Settings
2. Tap the pencil/edit icon
3. Find "Dashing Magnifier" in the available tiles
4. Drag it to the active tile area

### Notes

- On API 34+, `startActivityAndCollapse()` requires a `PendingIntent` (not a raw `Intent`)
- The `FLAG_IMMUTABLE` flag is required for targeting API 31+
- The tile does not have active/inactive states — it simply launches the app

---

## Home Screen Widget

### What It Does

A minimal **1×1** home screen widget showing a magnifier emoji (🔍). Tapping it launches the app.

### Implementation

**File:** `MagnifierWidget.kt`

Uses **Jetpack Glance** for a declarative, Compose-like widget API:

```kotlin
class MagnifierWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(16.dp)
                        .background(GlanceTheme.colors.primaryContainer)
                        .clickable(actionStartActivity<MainActivity>()),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("🔍", style = TextStyle(fontSize = 28.sp))
                }
            }
        }
    }
}
```

### Widget Metadata

**File:** `res/xml/magnifier_widget_info.xml`

```xml
<appwidget-provider
    android:minWidth="57dp"
    android:minHeight="57dp"
    android:targetCellWidth="1"
    android:targetCellHeight="1"
    android:updatePeriodMillis="0"
    android:widgetCategory="home_screen" />
```

- `targetCellWidth/Height = 1` — takes up one grid cell
- `updatePeriodMillis = 0` — no periodic updates needed (static widget)

### Manifest Registration

```xml
<receiver
    android:name=".widget.MagnifierWidgetReceiver"
    android:exported="true">
    <intent-filter>
        <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
    </intent-filter>
    <meta-data
        android:name="android.appwidget.provider"
        android:resource="@xml/magnifier_widget_info" />
</receiver>
```

### Styling

- Uses `GlanceTheme.colors.primaryContainer` — adapts to the user's Material You wallpaper colors
- 16dp corner radius for modern rounded appearance
- Text color: `GlanceTheme.colors.onPrimaryContainer`

### User Setup

1. Long-press on the home screen
2. Tap "Widgets"
3. Find "Dashing Magnifier"
4. Drag the 1×1 widget to the desired position
