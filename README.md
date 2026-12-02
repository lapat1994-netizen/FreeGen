# FreeGen

FreeGen is an Android (Kotlin + Jetpack Compose) prototype for motion transfer using a public Wan-Animate-2 Hugging Face demo.

## Build
GitHub Actions builds a debug APK on every push to `main` and via **Actions → Build FreeGen APK → Run workflow**.

Download the APK from the completed workflow run's **Artifacts** section (`FreeGen-debug-apk`).

## Current scope
- Photo + motion video flow opens the public Hugging Face Space in an Android WebView.
- Upload selection and result downloads are supported by the WebView integration.
- Only one public demo engine is integrated. Multiple engines, parallel generation, local generation history, and reliable queue/ETA telemetry are not implemented.
- Free GPU access, queue times, and quotas are controlled by the service provider and can change.

## Requirements
JDK 17, Android SDK 35, Android Gradle Plugin 8.7.3, Gradle 8.9.
