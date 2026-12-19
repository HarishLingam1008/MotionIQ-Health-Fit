# MotionIQ

> **Native Android Fitness & Activity Tracker powered by Kotlin, Jetpack Compose, Room, and Firebase Auth**

MotionIQ is a native Android fitness and health tracking application built with Jetpack Compose, Material Design 3, Kotlin Coroutines & Flow, Room SQLite Database, hardware pedometer sensors, Google Maps, Google ML Kit, Lottie celebrations, and Firebase Authentication (Google Sign-In via Jetpack Credential Manager + Email/Password).

---

## Features

- **Real-Time Step & Activity Tracking:** Hardware `TYPE_STEP_COUNTER` / `TYPE_STEP_DETECTOR` / `TYPE_ACCELEROMETER` sensor fusion with foreground `StepTrackingService` (`health|location`).
- **GPS Route & Workout Tracking:** Live Google Maps polyline tracking with duration, pace, distance, calories, and saved route history.
- **Digital Fitness Twin & Motion DNA:** Composite fitness score, movement classification, and 7/30/90-day evolution analytics.
- **AI Fitness Coach & Nutrition Intelligence:** Offline intelligent coaching engine with optional multimodal Gemini REST integration and on-device ML Kit text recognition & image labeling.
- **Hydration Tracking:** Daily water intake logging with reminders.
- **BMI & Calorie Calculator:** Biometric BMI assessment and MET-based calorie burn estimates.
- **Achievements, Streaks & Celebrations:** Milestone badges, XP leveling, and reusable Lottie celebratory animations when daily step goals are met.
- **Authentication & Profile:** Firebase Auth (Email/Password + Google Sign-In via Credential Manager with GoogleSignIn fallback) and guest/offline mode.

---

## Actual Project Architecture

| Layer | Technologies |
|---|---|
| **Platform** | Native Android (`minSdk = 24`, `targetSdk = 36`, `compileSdk = 36.1`) |
| **Application ID** | `com.aistudio.motioniq.fitapp` (`namespace = "com.example"`) |
| **Language** | Kotlin 2.2.10 |
| **UI** | Jetpack Compose (Material Design 3), Navigation Compose, Lottie Compose 6.6.0 |
| **Architecture** | MVVM with `StateFlow` / `collectAsStateWithLifecycle` |
| **Active Persistence** | Room SQLite (`motioniq_db`, version 10) with KSP + SharedPreferences |
| **Cloud & Auth** | Firebase Authentication (`firebase-auth`), Credential Manager + Google Sign-In (`firebase-firestore` dependency is included for future cloud sync) |
| **Maps & Sensors** | Google Play Services Location & Maps Compose, Android `SensorManager` |
| **On-Device Vision** | Google ML Kit Text Recognition & Image Labeling |
| **Build System** | Gradle 9.3.1 (Kotlin DSL), AGP 9.1.1, Secrets Gradle Plugin 2.0.1 |
| **Tests** | JUnit 4, Robolectric 4.16.1, Roborazzi 1.59.0, Coroutines Test |

> **Note on Hosting (Vercel / Render / Docker):** This repository is a native Android application, not a Node.js web app or backend service. There is no `package.json`, `vercel.json`, `render.yaml`, or `Dockerfile`. Top-level `lib/`, `web/`, `android/`, and `ios/` directories are incomplete leftover Flutter scaffolding (no `pubspec.yaml`) and are not used by the Android build. Distribute MotionIQ via **Google Play Store**, **Firebase App Distribution**, or **GitHub Releases** (APK/AAB).

---

## Prerequisites

- **JDK:** 21 (recommended; matches CI and Gradle launcher)
- **Android Studio:** Meerkat / Narwhal or newer supporting AGP 9.1.1 & API 36
- **Gradle Wrapper:** `gradle-9.3.1-bin.zip` (configured in `gradle/wrapper/gradle-wrapper.properties`)
- **Secrets:** Google Maps API key (and optional Gemini API key) configured in `.env` (gitignored)

---

## Environment Configuration

1. Copy the template file:
   ```bash
   cp .env.example .env
   ```
2. Populate `.env` (never commit this file):
   ```properties
   MAPS_API_KEY=your_google_maps_api_key
   GEMINI_API_KEY=your_optional_gemini_api_key
   ```
   The Secrets Gradle Plugin injects these values into `BuildConfig` and `AndroidManifest.xml` (`MAPS_API_KEY`) at build time.

> **Security Warning for Production:** Client-side keys compiled into an Android APK via `BuildConfig` can be extracted by decompiling the APK.
> - Restrict `MAPS_API_KEY` in Google Cloud Console to Android package `com.aistudio.motioniq.fitapp` and your upload/Play App Signing SHA-1 fingerprints.
> - Before publishing publicly to Google Play, move direct `GeminiMultimodalClient` REST calls (`BuildConfig.GEMINI_API_KEY`) behind a secure server-side proxy (e.g., Cloud Functions for Firebase) or Firebase AI Logic with App Check.

---

## Firebase & Google Sign-In Setup

1. Ensure `app/google-services.json` belongs to your Firebase project (`motioniq-2520f` / package `com.aistudio.motioniq.fitapp`).
2. Add your **debug SHA-1**, **upload keystore SHA-1**, and **Google Play App Signing SHA-1** fingerprints to **Firebase Console > Project Settings > Your Android App**.
3. Re-download `app/google-services.json` after adding SHA-1 fingerprints. The Google Services plugin automatically generates `default_web_client_id` from `google-services.json` (do not hardcode a mismatched `default_web_client_id` in `res/values/strings.xml`).
4. Enable **Email/Password** and **Google** sign-in providers in Firebase Authentication.

---

## Build, Test & Release Signing

### Debug Build & Unit Tests
```bash
chmod +x gradlew
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

### Release Keystore (Generate Once, Keep Safe, Never Commit)
```bash
keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```

### Signed Release APK & Android App Bundle (AAB)
`app/build.gradle.kts` reads signing credentials strictly from environment variables (no hardcoded passwords):

```bash
export KEYSTORE_PATH="$(pwd)/my-upload-key.jks"
export STORE_PASSWORD="your_store_password"
export KEY_PASSWORD="your_key_password"

# Release APK
./gradlew :app:assembleRelease

# Google Play App Bundle (AAB)
./gradlew :app:bundleRelease
```
Outputs:
- **Release APK:** `app/build/outputs/apk/release/app-release.apk`
- **Release AAB:** `app/build/outputs/bundle/release/app-release.aab`

### R8 / ProGuard Minification
Production keep rules for Room, Moshi, Retrofit/OkHttp, Firebase, Play Services, ML Kit, Lottie, receivers, and `StepTrackingService` are configured in `app/proguard-rules.pro`. After testing thoroughly on a physical device, you can enable `isMinifyEnabled = true` and `isShrinkResources = true` inside `buildTypes.release` in `app/build.gradle.kts`.

---

## GitHub Upload & CI/CD

### Commit and Push
```bash
git status
git add .
git commit -m "chore: configure MotionIQ Android production build and CI"
git push origin main
```

### GitHub Actions Secrets
The workflow in `.github/workflows/build-android.yml` runs unit tests and builds a debug APK on every push/PR. To enable signed release APK & AAB builds in GitHub Actions, add these **Repository Secrets** (`Settings > Secrets and variables > Actions`):
- `KEYSTORE_BASE64` (`base64 -w 0 my-upload-key.jks`)
- `STORE_PASSWORD`
- `KEY_PASSWORD`
- `MAPS_API_KEY`
- `GEMINI_API_KEY` (optional)

---

## Google Play Store Publishing Checklist

1. Generate and sign `app-release.aab` using `./gradlew :app:bundleRelease`.
2. In **Google Play Console**, create an app with package `com.aistudio.motioniq.fitapp` and enable **Play App Signing**.
3. Upload `app-release.aab` to the **Internal testing** track first and verify Google Sign-In, Maps, GPS tracking, step counter, notifications, and AI Coach on a real device.
4. Copy the **Play App Signing SHA-1** from Play Console into Firebase Console and Google Cloud Console API key restrictions.
5. Complete required Play Console declarations:
   - **Foreground Services:** `health` and `location` (`StepTrackingService` live workout tracking).
   - **Battery Optimization Exemption (`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`):** Justify uninterrupted workout/step tracking, or remove the permission and keep `ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS` fallback if rejected.
   - **Camera (`CAMERA`):** Remove if unused in your current UI release, or document meal photo capture usage.
   - **Data Safety & Privacy Policy:** Disclose location (workout routes), fitness/activity data, and authentication email/name handling (stored locally in Room DB; Firebase Auth for sign-in).
6. Increment `versionCode` and `versionName` in `app/build.gradle.kts` for every new release.
