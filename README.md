# 🚌 Vidya-Vahini - Student Commute Buddy

A crowdsourced bus tracking app for rural Indian students.

## Package Info
- **Package Name:** `com.example.vidyavahini`
- **Min Android:** API 23 (Android 6.0)
- **Language:** Kotlin

---

## ⚡ FIREBASE SETUP (Required before running)

### Step 1: Create Firebase Project
1. Go to https://console.firebase.google.com
2. Click **"Add project"**
3. Name it: `vidya-vahini` → Continue → Disable Analytics (optional) → Create

### Step 2: Add Android App
1. In your Firebase project, click the **Android icon** (</> Android)
2. Enter Package name: `com.example.vidyavahini`
3. App nickname: `Vidya-Vahini` (optional)
4. Click **"Register app"**

### Step 3: Download google-services.json
1. Click **"Download google-services.json"**
2. **Replace** the placeholder file at:
   `app/src/main/google-services.json`
   with your downloaded real file
3. Click Next → Next → Continue to Console

### Step 4: Enable Realtime Database
1. In Firebase Console → Left sidebar → **"Realtime Database"**
2. Click **"Create Database"**
3. Choose location: **Asia South 1 (Mumbai)** for India
4. Select **"Start in test mode"** → Enable

### Step 5: Import Initial Data
1. In Realtime Database → Click the **3 dots menu (⋮)** → **"Import JSON"**
2. Upload the file: `firebase/firebase-data.json`
3. Click **Import**

### Step 6: Set Security Rules
1. In Realtime Database → **"Rules"** tab
2. Replace rules with contents of `firebase/security-rules.json`
3. Click **"Publish"**

### Step 7: Enable Anonymous Authentication
1. In Firebase Console → Left sidebar → **"Authentication"**
2. Click **"Get started"**
3. Click **"Anonymous"** provider
4. Toggle **Enable** → Save

---

## 🏃 Running the App

### In Android Studio:
1. Open Android Studio → **"Open"** → Select the `VidyaVahini` folder
2. Wait for Gradle sync to finish
3. Connect your Android phone (enable USB debugging) OR use an emulator
4. Press the **▶ Run** button

### Build APK:
```
Build → Build Bundle(s) / APK(s) → Build APK(s)
```
APK will be at: `app/build/outputs/apk/debug/app-debug.apk`

---

## 📁 Project Structure

```
VidyaVahini/
├── app/src/main/
│   ├── java/com/example/vidyavahini/
│   │   ├── activities/
│   │   │   ├── SplashActivity.kt       ← Entry point
│   │   │   ├── RouteSelectionActivity.kt
│   │   │   ├── DashboardActivity.kt    ← Main screen
│   │   │   └── SettingsActivity.kt
│   │   ├── adapters/
│   │   │   ├── RouteAdapter.kt
│   │   │   └── PingFeedAdapter.kt
│   │   ├── models/
│   │   │   ├── Route.kt
│   │   │   ├── Ping.kt
│   │   │   └── Breakdown.kt
│   │   └── utils/
│   │       ├── FirebaseHelper.kt       ← All Firebase calls
│   │       ├── ETACalculator.kt
│   │       └── SharedPrefsHelper.kt
│   ├── res/layout/                     ← All XML layouts
│   └── google-services.json           ← REPLACE THIS with yours
├── firebase/
│   ├── firebase-data.json             ← Import this to Firebase
│   └── security-rules.json           ← Paste to Firebase Rules
└── README.md
```

---

## ✨ Features

- **Bus Ping** — Tap to report bus location at a landmark
- **Real-time ETA** — Calculates mins to arrival automatically
- **Breakdown Alert** — Red banner shown to all route users
- **Safe-Reach SMS** — Sends SMS to parent when you arrive
- **Offline Mode** — Shows last known data via Firebase persistence
- **Route Selection** — One-time setup, remembered locally

---

## 🛠 Troubleshooting

| Problem | Fix |
|---------|-----|
| `google-services.json` error | Replace placeholder with real file from Firebase Console |
| Pings not syncing | Check internet + verify Firebase rules are published |
| App crashes on launch | Check Logcat — usually missing google-services.json |
| Routes not loading | Firebase data not imported — import `firebase/firebase-data.json` |
