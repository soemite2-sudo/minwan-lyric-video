package com.minwan.lyricvideo.data

import android.net.Uri
import com.minwan.lyricvideo.model.AspectRatioPreset
import com.minwan.lyricvideo.model.ExportQuality
import com.minwan.lyricvideo.model.LyricLine
import com.minwan.lyricvideo.model.TextAnimationPreset

interface LyricsSyncProvider {
    suspend fun autoSyncLyrics(
        audioUri: Uri?,
        durationMs: Long,
        rawLyrics: String
    ): Result<List<LyricLine>>
}

interface VisualProvider {
    suspend fun generateBackground(
        prompt: String,
        aspectRatio: AspectRatioPreset
    ): Result<String>
}

interface VideoRenderEngine {
    fun buildFfmpegCommand(
        audioPath: String,
        backgroundPath: String?,
        subtitlePath: String,
        outputPath: String,
        aspectRatio: AspectRatioPreset,
        quality: ExportQuality,
        animation: TextAnimationPreset
    ): String
}
