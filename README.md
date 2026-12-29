# MINWAN LYRIC VIDEO

An Android app for preparing synchronized lyrics and lyric-video exports. It includes audio playback, SRT/LRC formatting, visual generation through an optional backend, and export-command preparation.

## Requirements

- JDK 17
- Gradle 8.7
- Android SDK Platform 34 and Build Tools 34.0.0

## Build and test

```shell
gradle testDebugUnitTest
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions runs the unit tests and builds this APK for pushes and pull requests.

For release setup, backend configuration, Myanmar font setup, and optional FFmpegKit integration, see [BUILD_AND_RELEASE.md](BUILD_AND_RELEASE.md).