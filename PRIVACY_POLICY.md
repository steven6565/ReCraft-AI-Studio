# Privacy

ReCraft AI Studio is local-first.

- Imported media is selected through Android's system picker and is read from the URI you grant.
- Scene analysis, trimming, rendering and MP4 export run on the device. The local pipeline does not upload your video.
- Exported files are written to `Movies/ReCraft AI Studio` through Android MediaStore.
- Speech-model downloads use the model URLs documented in `MODEL_LICENSES.md`. They are started only when you tap Download.
- An optional AI provider connection test sends a `GET /models` request with the API key you enter. No video is sent by that test.
- Optional provider credentials are stored with Android Keystore-backed EncryptedSharedPreferences. No key is bundled or committed.
- Project records and thumbnails are stored in app-private storage and can be deleted from the Projects screen.
- ReCraft does not add a watermark and does not claim copyright clearance or monetization eligibility for your media.
