# Known limitations — v1.5.0 pre-release

- Native import, persistent project workflow, Media3 preview and MediaStore export are implemented.
- Current export remuxes existing tracks into MP4; it does not yet apply color grading, stabilization, captions, transitions, reframing or audio mastering.
- PeakCut Python desktop binaries are not executed on Android.
- Sherpa-ONNX Android JNI bindings and model download/validation UI are cataloged but not wired into this APK.
- AI providers, Gemini/OpenAI-compatible structured plans and cloud transcription are not implemented in this build.
- Trim, split, caption editing, waveform editing, voiceover, batch queue and real AI highlight selection remain pending.
- No physical Android device or emulator test was available in this environment.
