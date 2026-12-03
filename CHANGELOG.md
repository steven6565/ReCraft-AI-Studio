# Changelog

## v1.5.0 — 2026-12-03

### Added

- Persistent project store with import metadata, thumbnails, trim points, export settings and restart recovery.
- Complete workflow: Import Video → Configure/Start Project → AI Analysis → Auto Edit → Preview → Export MP4.
- Real on-device scene analysis using sampled video frames; no cloud call and no API key required.
- Media3 Transformer export with real progress, ETA, cancellation, retry and error reporting.
- Manual trim, automatic highlight-window selection, full-video mode and caption burn-in.
- 720p, 1080p and 4K output; 16:9, 9:16 and 1:1 aspect ratios; H.264 and H.265 with H.264 fallback.
- Foreground-service processing with notification progress and a Cancel action.
- MediaStore export to `Movies/ReCraft AI Studio`, share sheet and external player launch.
- PeakCut-compatible speech-model manager: real downloads, resume support, SHA-256 verification for Arabic and model-completeness validation.
- Encrypted provider settings (Android Keystore / EncryptedSharedPreferences) with an optional OpenAI-compatible connection test.
- OLED dashboard, ReCraft logo, Home/Projects/AI Models/Settings navigation and a visible Start Project action.
- Project, model, build and privacy documentation with explicit limitations.

### Fixed

- Imported videos now create persistent projects instead of disappearing with in-memory state.
- Start Project now starts a real analysis/render job rather than showing fake progress.
- Navigation no longer traps the user on the editor or project screen.
- Export writes a verified MP4 to the Android media library instead of only changing a label.

### Known limitations

- Sherpa-ONNX JNI inference is not bundled, so the downloaded ASR models are not yet used for transcription.
- Cloud AI planning and cloud transcription are optional placeholders; local editing never requires them.
- Split/multi-clip timeline, waveform editing, voiceover, stabilization, colour grading and transitions are not implemented.
- H.265 and 4K depend on device encoder support; ReCraft reports encoder failures honestly.
- No physical-device or emulator test was available in this environment. See `TEST_REPORT.md`.
