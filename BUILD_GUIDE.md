# Build guide

Install Android Studio or a JDK 17 environment with Android SDK platform 35 and build tools. From the project root run `./gradlew assembleDebug`. For a release build configure a signing key through Gradle properties; no signing credentials belong in the repository. CI uses Ubuntu, Java 17 and the Android Actions SDK setup.
