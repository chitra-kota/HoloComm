# 🚀 HoloComm – Augmented Reality Communication & Public Information Network

> **Real-time AR overlays for public spaces** — Airports, Hospitals, Malls, Railway Stations, and Smart Cities.

---

## 📱 Project Overview

HoloComm transforms your smartphone camera into a live, context-aware AR information layer. Instead of static signboards or audio announcements, users simply **point their camera** at real-world surroundings to receive instant navigation arrows, live public info, emergency alerts, and OCR-powered place detection.

---

## 🗂️ Project Structure

```
HoloComm/
├── app/
│   ├── src/main/
│   │   ├── java/com/holocomm/
│   │   │   ├── activities/
│   │   │   │   ├── SplashActivity.java          ← Animated entry screen
│   │   │   │   ├── MainActivity.java            ← Core AR camera activity
│   │   │   │   ├── ARNavigationActivity.java    ← Dedicated navigation mode
│   │   │   │   ├── EmergencyAlertActivity.java  ← Full-screen emergency alert
│   │   │   │   ├── InfoPanelActivity.java       ← Nearby info card list
│   │   │   │   └── SettingsActivity.java        ← User preferences
│   │   │   ├── ar/
│   │   │   │   ├── AROverlayView.java           ← Custom Canvas AR renderer
│   │   │   │   └── ARDataManager.java           ← Data fetching & caching
│   │   │   ├── models/
│   │   │   │   ├── ARInfoNode.java              ← Info bubble model
│   │   │   │   ├── ARNavigationArrow.java       ← Navigation arrow model
│   │   │   │   ├── PlaceInfo.java               ← Detected place data
│   │   │   │   └── InfoCard.java                ← Info panel card model
│   │   │   ├── adapters/
│   │   │   │   └── InfoCardAdapter.java         ← RecyclerView adapter
│   │   │   └── utils/
│   │   │       ├── LocationHelper.java          ← GPS + compass sensor
│   │   │       ├── PlaceDetector.java           ← OCR → place identification
│   │   │       ├── HoloCommMessagingService.java← Firebase push notifications
│   │   │       └── PrefsHelper.java             ← SharedPreferences wrapper
│   │   ├── res/
│   │   │   ├── layout/                          ← All XML layouts
│   │   │   ├── drawable/                        ← Vector icons & backgrounds
│   │   │   └── values/                          ← Colors, strings, themes
│   │   └── AndroidManifest.xml
│   └── build.gradle
└── build.gradle
```

---

## ⚡ Key Features

| Feature | Implementation |
|---|---|
| 🧭 AR Navigation Arrows | Custom `AROverlayView` draws directional arrows on canvas |
| 📊 Live Info Bubbles | Location-anchored floating info cards over camera feed |
| 🔍 OCR Text Recognition | ML Kit `TextRecognizer` on CameraX `ImageAnalysis` stream |
| 📍 Place Detection | Keyword NLP matching from OCR → `PlaceInfo` card display |
| 🚨 Emergency Alerts | Firebase FCM push → Full-screen alert + vibration SOS |
| 🧭 Live Compass | `SensorManager` accelerometer + magnetometer fusion |
| ☁️ Backend Ready | Firebase Realtime DB + Retrofit API integration scaffolded |
| ⚙️ Settings | AR overlay toggles, opacity control, feature flags |

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java (Android SDK 26+) |
| Camera | CameraX (Preview + ImageAnalysis) |
| AI / OCR | Google ML Kit Text Recognition v2 |
| AR Rendering | Custom `Canvas`-based `AROverlayView` |
| Location | FusedLocationProviderClient + SensorManager |
| Push Alerts | Firebase Cloud Messaging (FCM) |
| Backend (future) | Node.js REST + Firebase Realtime DB + MongoDB |
| 3D AR (future) | ARCore / Unity AR Foundation |

---

## 🚀 Setup Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 8+
- Android device/emulator with API 26+ (Android 8.0)
- Google account for Firebase

### Step 1 – Clone & Open
```bash
# Copy project into Android Studio
File → Open → select /HoloComm folder
```

### Step 2 – Firebase Setup
1. Go to [Firebase Console](https://console.firebase.google.com)
2. Create a new project: **HoloComm**
3. Add an Android app with package name: `com.holocomm`
4. Download `google-services.json`
5. Place it at: `app/google-services.json`

### Step 3 – Sync & Build
```
Android Studio → Sync Project with Gradle Files
Build → Make Project
```

### Step 4 – Run
- Connect an Android device (USB debugging on) **or** use an emulator
- Click ▶ **Run**
- Grant Camera + Location permissions on first launch

---

## 📱 AR Modes

### 🧭 Navigation Mode
- Renders floating directional arrows (➡ ↑ ↓) anchored to real-world positions
- Shows distance labels: "Platform 3 – 120m"
- Arrows dynamically update as user moves

### ℹ️ Info Mode
- Floating info bubbles with live data: bus timings, AQI, waiting times
- Place card appears when camera detects known signboard text
- Accent-colored cards for quick visual scanning

### 🚨 Alert Mode
- Pulsing red emergency overlay
- Evacuation path arrows drawn on screen
- Shows floor-by-floor exit guidance

### 🔍 Scan Mode
- Green scanning reticle with animated scan line
- Detected OCR text displayed below frame in real time
- Place auto-identified and displayed as top card

---

## 🔄 System Flow

```
Camera Frame
    ↓
CameraX ImageAnalysis
    ↓
ML Kit TextRecognizer (every 1.5s)
    ↓
PlaceDetector (keyword matching)
    ↓
AROverlayView.invalidate()
    ↓
Canvas draws: Arrows + Bubbles + Compass + Place Card
    ↓
LocationHelper updates GPS + bearing continuously
    ↓
ARDataManager fetches nearby info (Firebase / Mock)
```

---

## ☁️ Backend Integration (Future)

### REST API Endpoints (Node.js)
```
GET  /api/nearby?lat=X&lng=Y        → Array of ARInfoNode
GET  /api/place?keyword=hospital     → PlaceInfo JSON
POST /api/alert                      → Trigger emergency broadcast
GET  /api/navigation?from=X&to=Y    → Turn-by-turn AR steps
```

### Firebase Realtime DB Structure
```json
{
  "alerts": {
    "active": true,
    "type": "FIRE",
    "message": "Fire on Floor 3",
    "route": "Exit via Staircase B"
  },
  "info_nodes": {
    "bus_stop_14": {
      "next_bus": "3 min",
      "route": "42"
    }
  }
}
```

---

## 🔮 Future Scope

- **ARCore Integration** – true 3D plane detection and anchor-based AR
- **Unity AR Foundation** – cross-platform AR with physics-aware overlays
- **IoT Sensor Feeds** – real-time crowd density, AQI from hardware sensors
- **Multi-language OCR** – Devanagari, Telugu, Tamil script support via ML Kit
- **Indoor Positioning** – BLE beacon triangulation for precise indoor nav
- **WebAR** – browser-based version using WebXR + Three.js

---

## 📄 Permissions

| Permission | Purpose |
|---|---|
| `CAMERA` | CameraX preview + OCR analysis |
| `ACCESS_FINE_LOCATION` | GPS for location-aware AR |
| `ACCESS_COARSE_LOCATION` | Fallback location |
| `INTERNET` | Firebase + backend API calls |
| `VIBRATE` | Emergency alert haptic feedback |
| `POST_NOTIFICATIONS` | Push notification display |

---

## 👨‍💻 Developer Notes

- **AROverlayView** is a transparent `View` overlaid on `PreviewView`. All AR elements are drawn via `Canvas` in `onDraw()` with hardware acceleration.
- **Frame processing is throttled** to every 1500ms to avoid overloading the ML Kit thread. Adjust `PROCESS_INTERVAL_MS` in `MainActivity` as needed.
- **Mock data** in `ARDataManager` simulates backend responses. Replace `generateMockNodes()` with your Retrofit API call for production.
- All **Firebase** dependencies are included but require `google-services.json` to activate.

---

*HoloComm – Seeing the World with Augmented Intelligence* 🌐
