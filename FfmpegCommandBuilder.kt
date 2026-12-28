package com.minwan.lyricvideo.data

import com.minwan.lyricvideo.model.AspectRatioPreset
import com.minwan.lyricvideo.model.ExportQuality
import com.minwan.lyricvideo.model.TextAnimationPreset

/**
 * Phase 4: Builds YouTube-ready H.264 / AAC MP4 commands with Myanmar Unicode ASS subtitles.
 */
class FfmpegCommandBuilder : VideoRenderEngine {

    fun computeResolution(aspectRatio: AspectRatioPreset, quality: ExportQuality): Pair<Int, Int> {
        val rawW = (aspectRatio.width * quality.scaleFactor).toInt()
        val rawH = (aspectRatio.height * quality.scaleFactor).toInt()
        // libx264 requires even dimensions
        val evenW = if (rawW % 2 == 0) rawW else rawW - 1
        val evenH = if (rawH % 2 == 0) rawH else rawH - 1
        return evenW to evenH
    }

    override fun buildFfmpegCommand(
        audioPath: String,
        backgroundPath: String?,
        subtitlePath: String,
        outputPath: String,
        aspectRatio: AspectRatioPreset,
        quality: ExportQuality,
        animation: TextAnimationPreset
    ): String {
        val (outW, outH) = computeResolution(aspectRatio, quality)
        val inputVisual = if (!backgroundPath.isNullOrBlank() && !backgroundPath.startsWith("preset://")) {
            "-loop 1 -i \"$backgroundPath\""
        } else {
            "-f lavfi -i color=c=#0E0E12:s=${outW}x${outH}:r=30"
        }
        val escapedSub = subtitlePath.replace(":", "\\:")
        val vf = "scale=$outW:$outH:force_original_aspect_ratio=increase," +
            "crop=$outW:$outH,format=yuv420p,ass='$escapedSub'"
        return "-y $inputVisual -i \"$audioPath\" -vf \"$vf\" " +
            "-c:v libx264 -preset medium -crf 20 -c:a aac -b:a 192k -movflags +faststart -shortest \"$outputPath\""
    }
}
