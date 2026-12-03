# Test report

Date: 2026-12-03

## v1.5 audit

- Existing v1.0 source audited: only in-memory `Uri` state existed; there was no persistent project ID, Start Project action, processing job, or export path.
- PeakCut cloned and inspected at commit `9bfd8818ed2399b580c5a0d499a5288d94afe7b9`.
- Existing Git remote confirmed as `https://github.com/steven6565/ReCraft-AI-Studio.git`; it was not replaced with PeakCut upstream.

## Local build (actually performed)

Environment: Android/Termux ARM64, JDK 21, Android SDK platform 35, build-tools 34.0.0, Gradle 8.11.1, AGP 8.7.3, Kotlin 2.0.21.

Command:

```bash
./gradlew clean assembleDebug \
  -Pandroid.aapt2FromMavenOverride=/data/user/0/ai.antigem/files/usr/bin/aapt2
```

Result: **BUILD SUCCESSFUL** (36 tasks executed).

Artifact:

- Path: `app/build/outputs/apk/debug/app-debug.apk`
- Size: 67,894,556 bytes
- SHA-256: `e8d4d464e2a87f190067c9a6d0f2301eb93d772c0749d91ffa2ac1e08348f782`
- Package: `com.recraft.aistudio`
- versionCode: `2`
- versionName: `1.5.0`
- minSdk: 29
- targetSdk: 35

## Artifact checks (actually performed)

- `unzip -t` → zip integrity OK.
- `apksigner verify --print-certs` → APK is signed with the Android debug certificate (`CN=Android Debug`).
- `./gradlew lintDebug` → **BUILD SUCCESSFUL**, 0 lint errors.
- `aapt2 dump badging` → package, version, label and permissions confirmed.
- `aapt2 dump xmltree` → `ProcessingService` present, `exported=false`, `foregroundServiceType=0x1` (dataSync).
- Secret scan of the repository → no GitHub token, API key or private key found.
- Repository did not contain the model archives or any API keys.

## GitHub Actions

- Workflow: `.github/workflows/android.yml`
- Run `47065398746` — **completed / success** on commit `645b632`.
- Run `47065976552` — **completed / success** on commit `fe1ba68`.
- Run `47067235638` — **completed / success** on commit `83f9c7d` (the final release build).
- Command: `./gradlew assembleDebug --stacktrace`
- Artifact: `recraft-debug-apk`
- First CI APK SHA-256: `494487f8e49a6283214d4deaea9c766c9df2a3ea31a20c1ac36d92cd53c18c33`
- Release CI APK: 67,420,168 bytes
- The release CI APK SHA-256 is recorded in the `v1.5.0` release notes and was verified after a public download.
- CI APK package/version: `com.recraft.aistudio` / `1.5.0` (versionCode `2`)
- CI APK is signed with the CI-generated Android debug certificate.
- The release CI APK is attached to `v1.5.0` as `ReCraft-AI-Studio-v1.5.0.apk`.

## Not verified

No physical device or emulator test was performed in this environment. The following are therefore **not claimed as passed**:

- APK install and launch on a device
- Video import and Media3 playback on a device
- Portrait, landscape, short, long, 720p, 1080p and 4K video tests
- Audio-format and no-audio tests
- Corrupted-file handling
- Scene analysis accuracy on real footage
- Export, cancel, restart recovery and low-storage tests
- Notification permission and foreground-service behaviour on Android 13–15
- Offline operation on a device

## Known limitation

Sherpa-ONNX JNI inference is not bundled. The model manager downloads and validates the real PeakCut-compatible model packages but does not run transcription. See `KNOWN_LIMITATIONS.md`.
