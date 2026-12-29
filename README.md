# MINWAN LYRIC VIDEO

An Android app for preparing synchronized lyrics and lyric-video exports. It includes audio playback, SRT/LRC formatting, visual generation through an optional backend, and export-command preparation.

## Requirements

- This is already a native Android application; no web wrapper or separate Android project is required.
- JDK 17.
- Android Gradle Plugin 8.5.2 and Gradle 8.7 (the CI installs Gradle; this repository does not include a Gradle Wrapper).
- Android SDK Platform 34 and Build Tools 34.0.0.
- Android 8.0 (API 26) or newer to install and run the app (`minSdk = 26`).

## Build and test

Run from the repository root in an environment with the requirements above:

```shell
gradle testDebugUnitTest
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions runs the unit tests and builds this APK for pushes and pull requests.

These commands verify and package the current Android project; they do not mean every product feature is release-ready. In particular, video export currently prepares an ASS subtitle file and an FFmpeg command preview, but does not render an MP4 until a supported FFmpeg runtime is integrated. See [BUILD_AND_RELEASE.md](BUILD_AND_RELEASE.md) for the release requirements and remaining work.