# MINWAN LYRIC VIDEO — Android Build & Release Requirements

## Current Android project

This repository already contains a native Kotlin/Jetpack Compose Android application, an Android manifest with a launcher activity, Gradle Android application configuration, and a GitHub Actions workflow that runs unit tests and assembles a debug APK. It is not necessary to convert a web app or create a second Android project.

| Requirement | Current setting |
| --- | --- |
| Minimum Android version | Android 8.0 / API 26 (`minSdk`) |
| Compile and target SDK | API 34 (`compileSdk` and `targetSdk`) |
| Android Gradle Plugin | 8.5.2 |
| Gradle | 8.7 |
| Java / Kotlin JVM target | 17 |
| Android build tools | 34.0.0 |
| UI | Jetpack Compose, Material 3 |
| Audio playback | AndroidX Media3 ExoPlayer |

## What is needed to build

1. Install JDK 17.
2. Install Android SDK Platform 34 and Build Tools 34.0.0. Android Studio can install these through SDK Manager, or `sdkmanager` can be used.
3. Use Gradle 8.7 from the repository root. There is currently no Gradle Wrapper checked in, so install Gradle separately; GitHub Actions uses `gradle/actions/setup-gradle`.
4. Run `gradle testDebugUnitTest assembleDebug`. The debug APK is created at `app/build/outputs/apk/debug/app-debug.apk`.
5. Test the APK on an emulator or device running Android 8.0 (API 26) or later, especially audio selection/playback and Myanmar text rendering.

## Remaining requirements before a production release

The project can build a debug APK, but that alone does not provide a complete production video-export app. Complete and verify these items before distributing a release:

1. **Make video rendering real:** `VideoExportManager` currently writes an ASS subtitle file and produces a command preview. It does not execute FFmpeg or create an MP4. Choose and integrate a maintained, Android-compatible rendering solution, confirm its licensing and supported ABIs, connect execution/progress/error handling, then test on real devices. The old commented FFmpegKit AAR example is not an integrated dependency.
2. **Finish file output and permissions:** Verify how rendered videos are saved and exposed to users (prefer Android's scoped-storage/media APIs or the Storage Access Framework). Request only permissions actually needed by the final implementation.
3. **Complete optional services:** For remote lyric synchronization or visual generation, deploy the expected backend endpoints and configure `BACKEND_BASE_URL` in `app/build.gradle.kts`. Keep service credentials on the backend, use HTTPS, and document what user audio/lyrics are sent and retained. The app's offline lyric timing is a preview fallback, not AI alignment.
4. **Provide and verify Myanmar font assets:** Add the licensed font file at `app/src/main/assets/fonts/NotoSansMyanmar-Regular.ttf` if the renderer requires it; verify the file is packaged and the generated subtitles render correctly.
5. **Prepare release identity and signing:** Set the final application ID/versioning policy, securely create and retain a release signing key, and produce a signed Android App Bundle (AAB) or APK. Never commit signing keys or passwords.
6. **Check distribution policies:** Before Play Store submission, update `targetSdk` to the currently required API level and satisfy current Play Console declarations, privacy-policy, content-rating, and data-safety requirements. API 34 is the repository's present setting, not a guarantee of current Play eligibility.
7. **Validate release builds:** Run tests, build and install a minified signed release on supported devices, and exercise audio import, lyric editing/sync, optional backend failures, export cancellation/failure, and output playback/sharing. Add focused automated coverage for critical behavior not currently covered by the formatter test.

## Build a signed release in Android Studio

After the release requirements above are complete:

1. Open the repository in Android Studio (Koala or newer) and sync Gradle.
2. Select **Build → Generate Signed Bundle / APK**.
3. Select Android App Bundle or APK, configure the release keystore, and build the release artifact.
4. Store the keystore and credentials in a secure backup location outside the repository.

For a local debug build, use:

```shell
gradle testDebugUnitTest assembleDebug
```

The project currently enables R8/resource shrinking for its release build; verify the signed artifact and runtime behavior after shrinking.

## Backend and font configuration

- Set `BACKEND_BASE_URL` to an HTTPS backend proxy only when the services are available. Do not hardcode third-party service tokens in the APK.
- Place the licensed `NotoSansMyanmar-Regular.ttf` in `app/src/main/assets/fonts/` only if the selected subtitle-rendering solution uses it.

## FFmpeg integration

Do not treat the commented AAR line in `app/build.gradle.kts` as a working export setup. Select a maintained package and distribution source, confirm its license and Android ABI support, then update dependencies and connect its execution API. Reassess this choice when its maintenance, security, or licensing status changes.
