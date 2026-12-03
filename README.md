# ReCraft AI Studio

Native Kotlin + Jetpack Compose Android video editor foundation for owned, licensed and authorized creator content. It targets Android 10+ and keeps basic import and preview offline. The app does not claim copyright clearance or monetization eligibility.

## Build

```bash
./gradlew assembleDebug
./gradlew assembleRelease
```

The debug APK is written to `app/build/outputs/apk/debug/`. GitHub Actions builds and uploads it as an artifact on every push.

## Current product scope

Implemented: native Android app shell, Android Photo/File Picker video import, Media3 playback preview, six preset selection, project screen, settings/privacy disclosure, offline-first structure, Android 10+ target, dark professional UI, and CI APK workflow.

The rendering pipeline, timeline mutation model, local speech recognition, Gemini client, MediaCodec export worker, captions, audio studio, rights report, and batch queue require further implementation before this can be called production-ready. They are intentionally not represented as completed features.
