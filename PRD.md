# PRD: Android Shake-to-Toggle Rotation App

## 1. Project Overview

* **Project Name:** `shakeyroo`
* **Goal:** 기기를 흔들 때(Shake) 시스템의 '자동 회전(Auto-Rotate)' 설정을 토글하는 안드로이드 앱 개발. 앱이 백그라운드 상태이거나 화면이 꺼져 있어도 동작해야 함.
* **Target SDK:** Min SDK 26 (Android 8.0) / Target SDK 34 (Android 14)

## 2. Tech Stack & Tools

* **Language:** Kotlin
* **Build System:** Gradle (Kotlin DSL recommended `build.gradle.kts`)
* **IDE Support:** Android Studio Ladybug (or latest)
* **Core APIs:**
* `SensorManager` (Accelerometer)
* `Service` (Foreground Service with Notification)
* `Settings.System` (Write Settings)



## 3. Project Structure

```text
app/
├── src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/example/shakeyroo/
│   │   ├── MainActivity.kt       # 권한 요청 및 서비스 시작/중지 UI
│   │   ├── ShakeService.kt       # 백그라운드 센서 감지 로직 (Foreground Service)
│   │   └── ShakeDetector.kt      # 가속도 센서 알고리즘 분리 (Optional but recommended)
│   └── res/                      # Layouts, Icons

```

## 4. Functional Requirements

### 4.1. Permissions (Critical)

* **WRITE_SETTINGS:** 시스템 설정을 변경하기 위해 필수. `AndroidManifest` 선언 및 런타임 권한 체크/이동 로직 구현 필요.
* **FOREGROUND_SERVICE:** 백그라운드 센서 감지를 위해 필수.
* **POST_NOTIFICATIONS:** Android 13(Tiramisu) 이상에서 서비스 알림 표시를 위해 필요.

### 4.2. Shake Detection Logic

* **Sensor:** `Sensor.TYPE_ACCELEROMETER`
* **Formula:** 
* **Threshold:**  (Adjustable constant)
* **Debounce:** 쉐이크 감지 후 1~2초간 재동작 방지 (중복 토글 방지).

### 4.3. Background Execution (Foreground Service)

* 앱이 종료되어도 감지해야 하므로 **Foreground Service**로 구현.
* 서비스 실행 시 상단 알림(Notification) 표시 ("흔들어서 회전 감지 중...").
* 알림에 '서비스 종료' 버튼(Action)을 추가하여 사용자가 쉽게 끌 수 있도록 함.

### 4.4. UI (MainActivity)

* **Start/Stop Button:** 서비스를 켜고 끄는 버튼.
* **Status Indicator:** 현재 서비스 작동 여부 및 권한 허용 상태 표시.
* **Permission Guide:** `WRITE_SETTINGS` 권한이 없을 경우 설정 화면으로 이동시키는 로직.

## 5. Implementation Steps for Agent

### Step 1: Project Initialization

* Initialize a new Android project with "Empty Views Activity".
* Set up `build.gradle.kts` dependencies (standard Android libraries).

### Step 2: Manifest Setup

* Add permissions:
```xml
<uses-permission android:name="android.permission.WRITE_SETTINGS" tools:ignore="ProtectedPermissions" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

```


* Register `ShakeService` in `<application>`.

### Step 3: Implement Shake Detection

* Create `ShakeDetector` class implementing `SensorEventListener`.
* Implement the  calculation logic.
* Add a callback interface `OnShakeListener { fun onShake() }`.

### Step 4: Implement Foreground Service

* Create `ShakeService` extending `Service`.
* **onCreate:** Initialize `SensorManager` and register `ShakeDetector`.
* **onStartCommand:**
* Create NotificationChannel (ID: `shake_service_channel`).
* Start `startForeground(ID, notification)`.
* Return `START_STICKY` to restart if killed.


* **onShake Callback:**
* Check `Settings.System.canWrite`.
* Read current rotation status (`ACCELEROMETER_ROTATION`).
* Write opposite value (0 or 1).
* Show a Toast or update Notification explicitly.


* **onDestroy:** Unregister sensor listener to prevent leaks.

### Step 5: Implement UI & Permissions (MainActivity)

* Check `Settings.System.canWrite(context)`. If false, launch `Settings.Action.MANAGE_WRITE_SETTINGS`.
* Check `POST_NOTIFICATIONS` for Android 13+.
* Button to `startService()` and `stopService()`.

## 6. Constraints & Edge Cases

* **Battery Efficiency:** Use `SensorManager.SENSOR_DELAY_NORMAL` or `SENSOR_DELAY_UI` instead of `FASTEST` to save battery.
* **Screen Off:** Some manufacturers (e.g., Samsung, Xiaomi) kill sensors when the screen is off. Ensure the Service has a visible notification and consider `PARTIAL_WAKE_LOCK` only if absolutely necessary (start without it first).

---


> "I need to build an Android app. Here is the PRD. Please initialize the project and start implementing Step 1 and Step 2."
