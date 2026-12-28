# Preserve Kotlin metadata and data models
-keepattributes *Annotation*
-keep class com.minwan.lyricvideo.model.** { *; }

# Keep Media3 / ExoPlayer classes referenced via reflection
-keep class androidx.media3.** { *; }

# Keep FFmpegKit if bundled in Phase 4
-keep class com.arthenica.ffmpegkit.** { *; }
