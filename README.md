# FreeGen

FreeGen is an Android prototype for motion transfer: use a character reference image and a driving video to generate a motion-transfer video.

## Product principle

**Free-first:** the core app is intended to remain free for everyone. Any future paid extras must be optional and clearly separated; the app must never silently start a paid generation.

## Current implementation

- Opens the public Wan-Animate-2 Hugging Face Space in an Android WebView.
- Supports the Space's file picker and downloading generated files to Movies.
- This is currently one public demo engine, not a native multi-engine generation system.
- Other engines, parallel generation, app-managed history, and a backend dispatcher are not implemented yet.
- Free GPU access, queue times, account requirements, and quotas are controlled by the service provider and can change. FreeGen does not guarantee unlimited free generations.

## Build

GitHub Actions builds a debug APK on every push to `main` and via **Actions → Build FreeGen APK → Run workflow**.

Download the APK from the completed workflow run's **Artifacts** section (`FreeGen-debug-apk`).

## Requirements

JDK 17, Android SDK 35, Android Gradle Plugin 8.7.3, Gradle 8.9.
