# Shakeyroo

Shake your Android device to toggle auto-rotation settings.

> **Note**: This project is 100% vibe-coded with Claude.

## Features

- **Shake Detection**: Uses accelerometer sensor to detect device shaking
- **Two Modes**:
  - Toggle auto-rotation on/off
  - Toggle between portrait lock and auto-rotation
- **Adjustable Sensitivity**: 5 levels from "very sensitive" to "very insensitive"
- **Background Service**: Runs as a foreground service with minimal battery impact
- **Real-time Settings**: Change mode and sensitivity while service is running

## Requirements

- Android 8.0 (API 26) or higher
- WRITE_SETTINGS permission (for modifying rotation settings)
- POST_NOTIFICATIONS permission (Android 13+)

## Build

```bash
./gradlew assembleDebug
```

## Tech Stack

- Kotlin
- Android SDK 26-34
- Gradle Kotlin DSL
- ViewBinding

## Permissions

| Permission | Purpose |
|------------|---------|
| `WRITE_SETTINGS` | Toggle system auto-rotation setting |
| `FOREGROUND_SERVICE` | Run background shake detection |
| `POST_NOTIFICATIONS` | Show service notification (Android 13+) |

## License

MIT
