package com.minwan.lyricvideo.model

import android.net.Uri

enum class AspectRatioPreset(val label: String, val width: Int, val height: Int) {
    YOUTUBE_16_9("16:9 YouTube", 1920, 1080),
    REELS_9_16("9:16 Reels/TikTok", 1080, 1920),
    SQUARE_1_1("1:1 Square", 1080, 1080)
}

enum class ExportQuality(val label: String, val scaleFactor: Float) {
    HD_720P("720p HD", 2f / 3f),
    FULL_HD_1080P("1080p Full HD", 1.0f)
}

enum class TextAnimationPreset(val label: String, val assTag: String) {
    FADE("Fade In/Out", "{\\fad(250,250)}"),
    SLIDE_UP("Slide Up", "{\\fad(200,200)\\an2}"),
    STATIC_CENTER("Static Center", "{\\an5}"),
    GLOW_GOLD("Golden Glow", "{\\fad(250,250)\\3c&H0061A2F4&\\bord3}")
}

enum class VisualTemplate(val label: String, val description: String) {
    CLASSIC_CINEMA("Classic Cinema", "Warm vignette with centered Myanmar subtitles"),
    GOLDEN_STAGE("Golden Stage", "Amber atmospheric glow suited for ballads"),
    MINIMAL_DARK("Minimal Dark", "Clean dark charcoal backdrop for focus"),
    NEON_PULSE("Neon Pulse", "High-contrast accent glow for modern tracks")
}

data class LyricLine(
    val id: Int,
    val startMs: Long,
    val endMs: Long,
    val text: String
)

data class ProjectState(
    val title: String = "Untitled Song",
    val audioUri: Uri? = null,
    val audioFileName: String? = null,
    val durationMs: Long = 0L,
    val currentPositionMs: Long = 0L,
    val isPlaying: Boolean = false,
    val waveformSamples: List<Float> = emptyList(),
    val rawLyrics: String = "",
    val syncedLyrics: List<LyricLine> = emptyList(),
    val visualPrompt: String = "Cinematic golden sunset stage over Myanmar landscape, soft atmospheric fog",
    val selectedTemplate: VisualTemplate = VisualTemplate.CLASSIC_CINEMA,
    val generatedBackgroundPath: String? = null,
    val aspectRatio: AspectRatioPreset = AspectRatioPreset.YOUTUBE_16_9,
    val exportQuality: ExportQuality = ExportQuality.FULL_HD_1080P,
    val textAnimation: TextAnimationPreset = TextAnimationPreset.FADE,
    val isSyncing: Boolean = false,
    val isGeneratingVisual: Boolean = false,
    val isExporting: Boolean = false,
    val exportProgress: Float = 0f,
    val lastOutputPath: String? = null,
    val statusMessage: String = "Ready"
)
