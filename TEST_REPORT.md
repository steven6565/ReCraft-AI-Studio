# Test report

Date: 2026-12-03

## v1.5 audit

- Existing v1.0 source audited: only in-memory `Uri` state existed; there was no persistent project ID, Start Project action, processing job, or export path.
- PeakCut reference cloned and inspected at commit `9bfd8818ed2399b580c5a0d499a5288d94afe7b9`.
- Existing Git remote confirmed as `https://github.com/steven6565/ReCraft-AI-Studio.git`; it was not replaced with PeakCut upstream.

## Build verification

- GitHub Actions workflow `Android APK` run `47051757370` completed successfully on `main`.
- Command executed by CI: `./gradlew assembleDebug --stacktrace`
- Artifact: `recraft-debug-apk`
- APK: `app-debug.apk`, size 61,290,165 bytes
- APK uploaded as a pre-release asset for tag `v1.0.0`.
- Direct APK download: https://github.com/steven6565/ReCraft-AI-Studio/releases/download/v1.0.0/ReCraft-AI-Studio-v1.0.0-debug.apk

## What was actually verified

- Kotlin/Compose source compiles with Java 17 target.
- Android resources merge and the debug APK is packaged by Gradle/AGP.
- CI artifact contains the generated APK.
- GitHub Release `v1.0.0` was created as a pre-release and the APK asset uploaded successfully.
- v1.5 source changes have not yet been built.

## Not verified

No physical device or emulator test was performed in this environment. The following are therefore **not claimed as passed**:

- APK install and launch on a device
- Video import and Media3 playback on a device
- Portrait, landscape, short, long, 720p, 1080p and 4K video tests
- Audio-format and no-audio tests
- Corrupted-file handling
- Export, cancel, restart recovery and low-storage tests
- Offline operation on device

## Known limitation

The v1.5 source is an in-progress native rebuild. See `KNOWN_LIMITATIONS.md` for the exact feature status.
