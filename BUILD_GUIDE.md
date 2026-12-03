# Build guide

## Requirements

- JDK 17 (JDK 21 also works with this build)
- Android SDK platform 35 and build-tools 34+
- Gradle 8.11.1 via the included wrapper

## Standard build

```bash
./gradlew clean assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Termux / ARM64

If AGP's downloaded `aapt2` is x86-64 and cannot run, point Gradle at the Android ARM64 `aapt2`:

```bash
./gradlew clean assembleDebug \
  -Pandroid.aapt2FromMavenOverride="$PREFIX/bin/aapt2"
```

## Release signing

Configure a signing key through your local Gradle properties or CI secrets. Never commit a keystore, password, API key or GitHub token to this repository. The included GitHub Actions workflow builds the debug APK and uploads it as an artifact.
