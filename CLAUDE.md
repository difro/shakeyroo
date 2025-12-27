# Shakeyroo - Claude Code Instructions

## Project Overview

Android app that detects device shaking and toggles auto-rotation settings.

## Architecture

```
app/src/main/java/com/example/shakeyroo/
├── MainActivity.kt      # UI, permissions, settings controls
├── ShakeService.kt      # Foreground service, sensor management, rotation toggle
├── ShakeDetector.kt     # Accelerometer sensor listener, shake detection logic
└── Prefs.kt             # SharedPreferences wrapper for settings
```

## Key Components

- **ShakeDetector**: Listens to `TYPE_ACCELEROMETER` sensor, calculates acceleration magnitude, triggers callback when threshold exceeded (with 1.5s debounce)
- **ShakeService**: Foreground service that registers sensor listener and toggles `ACCELEROMETER_ROTATION` system setting
- **Prefs**: Stores sensitivity level (0-4) and mode (toggle/portrait)

## Build & Run

```bash
./gradlew assembleDebug
./gradlew installDebug
```

## Common Tasks

- **Change shake threshold**: Modify `THRESHOLD_LEVELS` array in `ShakeDetector.kt`
- **Add new mode**: Add constant in `Prefs.kt`, handle in `ShakeService.onShakeDetected()`
- **Modify UI**: Edit `activity_main.xml` and `MainActivity.kt`

## Notes

- Uses `SENSOR_DELAY_NORMAL` (~200ms) for battery efficiency
- Foreground service type is `specialUse` for sensor access
- Settings changes are applied immediately via Intent to running service
