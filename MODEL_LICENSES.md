# Speech model licenses and provenance

The model catalog follows PeakCut commit `9bfd8818ed2399b580c5a0d499a5288d94afe7b9`.

- English: `sherpa-onnx-nemo-parakeet-tdt-0.6b-v2-int8`, NVIDIA Parakeet TDT 0.6b v2, approximately 480 MB, CC-BY-4.0. PeakCut source URL pattern: `https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/sherpa-onnx-nemo-parakeet-tdt-0.6b-v2-int8.tar.bz2`.
- Arabic: `sherpa-onnx-nemo-fastconformer-ar-int8`, NVIDIA FastConformer Arabic, approximately 107 MB, CC-BY-4.0. PeakCut pinned URL: `https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/3ae1fba562d68ce5299ea32659e5973cf464e034/sherpa-onnx-nemo-fastconformer-ar-int8.tar.bz2`.
- Arabic archive SHA-256 from PeakCut: `033ac7d886b3a4f04f66f3b8959456d7f4aa28ad4dae9da96a9cc716448efff9`.

The application does not bundle these large archives. This v1.5 build catalogs the models but does not include Android Sherpa-ONNX JNI inference or a working model downloader. Hindi and Urdu are not claimed as supported by the default English model.

PeakCut is MIT licensed. Its name, logo and artwork are trademarks/brand assets and are not used by ReCraft. See `THIRD_PARTY_NOTICES.md`.
