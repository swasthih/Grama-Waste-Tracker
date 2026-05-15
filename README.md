# Grama-Waste Tracker 🚛♻️
**MindMatrix VTU Internship Program – Project Title 16**

Android app built with Kotlin, Firebase, and Google Maps to track the village waste collection tractor in real time.

---

## Features

| Feature | Description |
|---|---|
| 🗺️ Live Map | Real-time tractor location on Google Maps |
| 🔔 Arrival Alert | Notification when tractor is ~2 streets away (400 m) |
| 📸 Blackspot Report | Photo + GPS upload of illegal dumping to Firebase |
| ♻️ Waste Guide | Dry / Wet / Hazardous categorization in English & Kannada |
| 🌐 Bilingual | Full English + ಕನ್ನಡ support |
| 🛡️ Admin Panel | Separate map with all blackspot pins; mark-as-resolved |

---

## Project Structure

```
app/src/main/
├── java/com/gramawaste/
│   ├── data/
│   │   ├── model/          Models.kt         (TractorLocation, BlackspotReport, WasteItem)
│   │   └── repository/     FirebaseRepository.kt
│   ├── service/
│   │   ├── TractorLocationService.kt         (Foreground service for proximity alerts)
│   │   └── GramaFirebaseMessagingService.kt  (FCM push notifications)
│   ├── ui/
│   │   ├── SplashActivity.kt                 (Language selection)
│   │   ├── MainActivity.kt                   (Bottom nav host)
│   │   ├── home/           HomeFragment + HomeViewModel
│   │   ├── map/            MapFragment + MapViewModel
│   │   ├── blackspot/      BlackspotFragment + BlackspotViewModel
│   │   ├── guide/          WasteGuideFragment + WasteGuideAdapter
│   │   └── admin/          AdminActivity + AdminViewModel
│   └── utils/
│       ├── NotificationHelper.kt
│       └── Utils.kt                          (LocaleHelper, PreferenceHelper, DistanceUtils)
└── res/
    ├── layout/             All XML layouts
    ├── navigation/         nav_graph.xml
    ├── values/             strings.xml, colors.xml, themes.xml
    ├── values-kn/          Kannada strings
    ├── raw/                map_style.json
    └── xml/                file_paths.xml
```

---

## Setup Instructions

### 1. Clone & Open
1. Open Android Studio (Electric Eel or newer)
2. File → Open → select the `GramaWasteTracker` folder

### 2. Firebase Setup
1. Go to [https://console.firebase.google.com](https://console.firebase.google.com)
2. Create a new project → "GramaWasteTracker"
3. Add an Android app with package name: `com.gramawaste`
4. Download `google-services.json` and place it in `app/` folder
5. Enable these Firebase services:
   - **Realtime Database** → Start in test mode
   - **Storage** → Start in test mode
   - **Authentication** (optional, for admin login)
   - **Cloud Messaging** (FCM)

### 3. Firebase Database Rules (for development)
```json
{
  "rules": {
    ".read": true,
    ".write": true
  }
}
```
> ⚠️ Change to authenticated rules before production!

### 4. Google Maps API Key
1. Go to [Google Cloud Console](https://console.cloud.google.com)
2. Enable **Maps SDK for Android**
3. Create an API Key (restrict it to your app's package name + SHA-1)
4. In `app/build.gradle`, replace:
   ```groovy
   manifestPlaceholders = [MAPS_API_KEY: "YOUR_GOOGLE_MAPS_API_KEY"]
   ```

### 5. Build & Run
```bash
./gradlew assembleDebug
```
Or press ▶️ Run in Android Studio.

---

## Firebase Realtime Database Structure

```
gramawaste-default-rtdb/
├── tractor/
│   └── location/
│       ├── latitude: 13.3409
│       ├── longitude: 74.7421
│       ├── speed: 5.0
│       ├── driverName: "Ramu"
│       ├── wardNumber: 3
│       ├── isActive: true
│       └── timestamp: 1714640000000
│
└── blackspots/
    └── -NxABC123.../
        ├── id: "-NxABC123..."
        ├── latitude: 13.3415
        ├── longitude: 74.7430
        ├── description: "Garbage pile near school gate"
        ├── imageUrl: "https://firebasestorage..."
        ├── reporterName: "Suresh"
        ├── reporterPhone: "9876543210"
        ├── status: "pending"
        ├── wardNumber: 3
        └── timestamp: 1714640001000
```

---

## How to Test

### Test Tractor Movement (Admin Panel)
1. Open `AdminActivity` (you can add an admin button to HomeFragment)
2. Press **"Move Tractor"** repeatedly to simulate the tractor moving along a demo route in Udupi
3. Switch to the **Live Map** tab on another device/emulator to see the marker move

### Test Proximity Alert
- When the simulated tractor location comes within 400m of your device's GPS location, you'll get a notification

### Test Blackspot Report
1. Go to **Report** tab
2. Take a photo or select from gallery
3. Wait for GPS to be fetched
4. Fill in description and submit
5. Open **AdminActivity** to see the red pin on the admin map

---

## Key Dependencies

| Library | Purpose |
|---|---|
| Google Maps SDK | Real-time tractor map |
| Firebase Realtime DB | Sync tractor coordinates & blackspots |
| Firebase Storage | Store blackspot photos |
| Firebase Messaging | Push notifications |
| Navigation Component | Fragment navigation + back stack |
| Glide | Image loading |
| Coroutines + Flow | Async Firebase listeners |
| WorkManager | Background location checks |

---

## Success Criteria Checklist ✅

- [x] Tractor icon moves smoothly on map in real-time (Firebase Flow → marker update)
- [x] Blackspot reports appear as pins on Admin map (red = pending, green = resolved)
- [x] UI available in Kannada (`values-kn/strings.xml`)
- [x] Proximity notification when tractor is 2 streets away
- [x] Photo + GPS upload for blackspot reports

---

## Contributors
MindMatrix VTU Internship Program – Batch 2026
