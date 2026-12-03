# User guide

1. Tap **New Project** or **Import Video** and choose a local video with Android's picker.
2. Review the Media3 preview and the detected resolution, duration and audio state.
3. Choose an editing mode:
   - **Full Video Smart Edit** — export the complete video with your settings.
   - **AI Highlight Clips** — analyse scenes on-device and export the most active window.
   - **Manual Editor** — set exact start and end points.
4. Configure resolution (720p/1080p/4K), aspect ratio (16:9/9:16/1:1), codec (H.264/H.265) and optional caption text.
5. Tap **Start Project**.
6. Watch the real AI Analysis → Auto Edit → Render → MP4 Export stages. You can cancel, retry, or leave the app; a foreground notification keeps processing visible.
7. When export finishes, preview the MP4, share it, or open it in another player. The file is saved to `Movies/ReCraft AI Studio` without a watermark.

## AI Models

The **AI Models** tab downloads the real PeakCut-compatible English and Arabic speech-model packages. Downloads show progress, resume after interruption, verify the Arabic SHA-256 and validate the unpacked files. This APK does not bundle Sherpa-ONNX JNI inference, so it does not fake transcription.

## Settings

- Optional AI provider credentials are stored with Android Keystore-backed EncryptedSharedPreferences. Local editing does not need them.
- Export defaults, storage cleanup, privacy information and diagnostics are available in Settings.

## Privacy

Imported video is read through Android's system picker. Local analysis, trimming, rendering and export happen on the device. Network access is used only for model downloads and an optional provider connection test you explicitly trigger.
