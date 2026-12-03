# Known limitations — v1.5.0

## Implemented and usable

- Persistent project import, metadata extraction, thumbnails and restart recovery.
- Full Video, AI Highlight and Manual editing modes.
- On-device scene analysis used to select a highlight window.
- Media3 Transformer rendering with real progress, ETA, cancel, retry and errors.
- Manual trim, 720p/1080p/4K, 16:9/9:16/1:1, H.264/H.265 (H.264 fallback), MP4/AAC and caption burn-in.
- Foreground-service processing and MediaStore export to `Movies/ReCraft AI Studio`.
- Share sheet and external player launch, with no watermark.
- Real speech-model download, resume, SHA-256 verification (Arabic) and completeness validation.
- Encrypted optional provider settings; local editing never requires a key.

## Not implemented in this build

- Sherpa-ONNX Android JNI inference and actual speech transcription. The model packages are real and downloadable, but the APK does not pretend to run them.
- Cloud AI highlight planning, cloud transcription and Gemini/OpenAI structured edit plans.
- Split/multi-clip timeline, transitions, colour grading, stabilization, speed ramps, waveform editing, voiceover and batch queue.
- Audio mastering beyond keeping or removing the original AAC track.
- Multi-track compositing and animated captions.

## Device-dependent behaviour

- 4K and H.265 exports require a device encoder that supports them. ReCraft reports encoder failures and retries H.265 with H.264.
- Scene analysis samples keyframes, so highlight selection is approximate for very long or variable-frame-rate videos.
- Export time depends on device hardware and video length.

## Testing limitation

No physical Android device or emulator was available in this environment. The APK was built, zip-verified, signature-checked and manifest-checked locally. Install, playback, export and permission behaviour are not claimed as device-tested. See `TEST_REPORT.md`.
