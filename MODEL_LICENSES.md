# Speech model licenses and provenance

The model catalog follows PeakCut commit `9bfd8818ed2399b580c5a0d499a5288d94afe7b9`.

- English: `sherpa-onnx-nemo-parakeet-tdt-0.6b-v2-int8`, NVIDIA Parakeet TDT 0.6B v2, approximately 480 MB, CC-BY-4.0.
  - URL: `https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/sherpa-onnx-nemo-parakeet-tdt-0.6b-v2-int8.tar.bz2`
  - PeakCut does not publish a SHA-256 for this archive, so ReCraft validates the unpacked file structure instead.
- Arabic: `sherpa-onnx-nemo-fastconformer-ar-int8`, NVIDIA FastConformer Arabic, approximately 107 MB, CC-BY-4.0.
  - URL: `https://huggingface.co/madwezza/peakcut-arabic-speech/resolve/3ae1fba562d68ce5299ea32659e5973cf464e034/sherpa-onnx-nemo-fastconformer-ar-int8.tar.bz2`
  - SHA-256 from PeakCut: `033ac7d886b3a4f04f66f3b8959456d7f4aa28ad4dae9da96a9cc716448efff9`

ReCraft v1.5 implements a real downloader with HTTP resume, progress, SHA-256 verification when available, safe tar.bz2 extraction, and validation of `tokens.txt` plus `encoder*.onnx`, `decoder*.onnx` and `joiner*.onnx`. The large archives are never bundled in the APK.

Sherpa-ONNX Android JNI inference is **not** bundled in this build. The app does not claim to transcribe speech or run these models. Downloaded files are stored in app-private storage and can be deleted from **AI Models**.

PeakCut is MIT licensed. Its name, logo and artwork are trademarks/brand assets and are not used by ReCraft. See `THIRD_PARTY_NOTICES.md`.
