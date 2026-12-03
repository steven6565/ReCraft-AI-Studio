# ReCraft v1.5 progress

## Completed

- Audited v1.0 source and PeakCut commit `9bfd8818ed2399b580c5a0d499a5288d94afe7b9`.
- Added persistent project records, thumbnails, restart recovery and project deletion.
- Fixed Import Video → Configure Project → Start Project → Editor → Export workflow.
- Added real on-device scene analysis and automatic highlight-window selection.
- Added Media3 Transformer export with trim, scaling, captions, 720p/1080p/4K, 16:9/9:16/1:1, H.264/H.265 and H.264 fallback.
- Added foreground processing service with notification progress, ETA, cancel and retry.
- Added MediaStore export, share sheet and external playback.
- Added real PeakCut-compatible model download, resume, checksum and validation.
- Added Keystore-backed optional provider settings and connection test.
- Added OLED UI, ReCraft logo and Home/Projects/AI Models/Settings navigation.
- Built `app-debug.apk` locally with Android ARM64 `aapt2`; zip and debug signature verified.

## Remaining

- Physical-device and emulator testing are not available in this environment.
- Sherpa-ONNX JNI inference and cloud AI planning remain future work (documented, not faked).

## Published

- Release: https://github.com/steven6565/ReCraft-AI-Studio/releases/tag/v1.5.0
- APK: https://github.com/steven6565/ReCraft-AI-Studio/releases/download/v1.5.0/ReCraft-AI-Studio-v1.5.0.apk
- SHA-256: `62791c191a283a9354b6d80094b7b1ad2cb6065c26d5c24a0e0c649294027fb1`
