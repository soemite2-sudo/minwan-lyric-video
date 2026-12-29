# MINWAN LYRIC VIDEO — Phases 1–5 Build & Release Guide

## Included Phases
- **Phase 1 — Foundation:** Kotlin + Jetpack Compose, Dark Professional Studio theme, 4-tab navigation.
- **Phase 2 — Audio & Lyrics:** `AudioPlayerManager` (ExoPlayer + waveform extraction), `WaveformBar`, `SrtLrcFormatter` (SRT/LRC/ASS with Myanmar UTF-8), interactive Lyrics Editor timeline.
- **Phase 3 — AI Integration:** `LyricsSyncRepository` (REST proxy + offline smart-timing fallback) and `VisualBackendRepository` (decoupled from NemoVideo API tokens).
- **Phase 4 — Video Rendering:** `FfmpegCommandBuilder` (even dimensions, `yuv420p`, `libx264`, `aac`, `Noto Sans Myanmar` ASS subtitles) and `VideoExportManager`.
- **Phase 5 — Testing & APK Build:** `proguard-rules.pro`, unit tests (`SrtLrcFormatterTest`), and GitHub Actions CI (`.github/workflows/android-build.yml`).

## Before Building Release APK
1. **Install the build toolchain:** Use JDK 17, Gradle 8.7, Android SDK Platform 34, and Build Tools 34.0.0.
2. **Verify the project:** Run `gradle testDebugUnitTest` and `gradle assembleDebug` from the repository root.
3. **Add Myanmar Font:** Place `NotoSansMyanmar-Regular.ttf` in `app/src/main/assets/fonts/`.
4. **Backend URL (Optional for AI Sync & Visuals):** Set `BACKEND_BASE_URL` in `app/build.gradle.kts` to your secure backend proxy (never hardcode NemoVideo tokens in the APK).
5. **FFmpegKit Integration:** Place your FFmpegKit AAR inside `app/libs/` and uncomment the dependency in `app/build.gradle.kts`.
6. **Build in Android Studio:**
   - Open this folder in Android Studio (Koala or newer).
   - Run **Sync Project with Gradle Files**.
   - Debug APK: `Build -> Build Bundle(s) / APK(s) -> Build APK(s)`.
   - Signed Release APK: `Build -> Generate Signed Bundle / APK`.
