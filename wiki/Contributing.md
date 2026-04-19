# Contributing

## Code Style

- **Kotlin** — follow [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html)
- **Compose** — follow [Compose API guidelines](https://android.googlesource.com/platform/frameworks/support/+/androidx-main/compose/docs/compose-api-guidelines.md)
- **Trailing commas** — always use trailing commas in parameter lists and collection literals
- **Explicit types** — omit explicit return types for simple composables, include them for complex functions
- **Imports** — no wildcard imports; organized alphabetically

## Branch Strategy

| Branch | Purpose |
|--------|---------|
| `main` | Stable, releasable code |
| `feature/<name>` | New features |
| `fix/<name>` | Bug fixes |
| `chore/<name>` | Build, CI, docs updates |

## Pull Request Process

1. Create a feature/fix branch from `main`
2. Make your changes
3. Ensure the project builds: `./gradlew assembleDebug`
4. Test on an API 36 device or emulator
5. Open a PR against `main`
6. Describe what changed and why

## Adding a Feature

### New Filter
See [Color Filters → Adding a New Filter](Color-Filters#adding-a-new-filter).

### New Toolbar Button
1. Add state field to `CameraUiState` in `CameraViewModel.kt`
2. Add toggle/action method to `CameraViewModel`
3. Add a `ToolbarToggleButton` or `ToolbarIconButton` in the toolbar `Row` in `CameraScreen.kt`
4. Add `LaunchedEffect` if the feature interacts with CameraX

### New Overlay/Screen
1. Create a new composable in the appropriate `ui/` subdirectory
2. Add a boolean to `CameraUiState` to control visibility
3. Add a conditional block in `CameraScreen` (before the main `Box`) similar to `SnapshotOverlay` or `ScreenLightMode`

## Dependencies

All dependencies are managed in `gradle/libs.versions.toml`. When adding a new dependency:
1. Add the version to `[versions]`
2. Add the library to `[libraries]`
3. Reference it in `app/build.gradle.kts` as `libs.<name>`

## Testing

Currently the project does not include automated tests. Planned test areas:
- **ViewModel unit tests** — verify state transitions in `CameraViewModel`
- **Compose UI tests** — test component rendering and interactions
- **Filter tests** — verify `ColorMatrix` output for each `FilterType`

## License

This project is open source. Please check the repository root for the license file.
