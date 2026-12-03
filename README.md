# ReCraft AI Studio

ReCraft AI Studio is a native Kotlin + Jetpack Compose Android video editor for owned, licensed or authorized creator content. It targets Android 10+ (API 29) and performs import, scene analysis, editing and export on the device. No watermark is added.

## Download

- Repository: https://github.com/steven6565/ReCraft-AI-Studio
- Releases: https://github.com/steven6565/ReCraft-AI-Studio/releases
- v1.5.0 APK: attached to the `v1.5.0` release as `ReCraft-AI-Studio-v1.5.0.apk`

## Workflow

1. Import a local video with Android's system picker.
2. Review metadata and choose Full Video, AI Highlight or Manual editing.
3. Configure trim, resolution, aspect ratio, codec and optional captions.
4. Tap **Start Project**.
5. Watch real on-device analysis and Media3 rendering progress.
6. Preview the exported MP4, then share or open it.

Exports are saved to `Movies/ReCraft AI Studio`.

## Implemented

- Persistent projects, thumbnails and restart recovery
- On-device scene analysis and automatic highlight selection
- Media3 Transformer rendering with trim, scaling and caption burn-in
- 720p / 1080p / 4K, 16:9 / 9:16 / 1:1, H.264 / H.265, MP4 / AAC
- Foreground processing service with progress, ETA, cancel and retry
- MediaStore export, share and external playback
- Real PeakCut-compatible model download and validation
- Encrypted optional provider settings
- OLED UI, custom ReCraft logo, Home / Projects / AI Models / Settings

## Build

```bash
./gradlew clean assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions also builds it on every push to `main`.

On Termux/ARM64, use the Android ARM64 `aapt2` explicitly if AGP's x86-64 binary cannot run:

```bash
./gradlew clean assembleDebug \
  -Pandroid.aapt2FromMavenOverride="$PREFIX/bin/aapt2"
```

## Honest scope

Basic editing works offline without API keys. Sherpa-ONNX JNI inference and cloud AI planning are not bundled in this build; the model manager downloads and validates the real PeakCut model packages but does not pretend to transcribe. See `KNOWN_LIMITATIONS.md` and `TEST_REPORT.md`.

PeakCut concepts and model metadata are used under the MIT license with attribution. PeakCut branding and trademarks are not reused.
