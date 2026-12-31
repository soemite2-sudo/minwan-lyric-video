package com.minwan.lyricvideo.data

import android.content.Context
import com.minwan.lyricvideo.model.ProjectState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * Phase 4: Prepares UTF-8 Myanmar ASS subtitle files & builds FFmpeg commands.
 * Connect FFmpegKit.executeAsync(command) once the FFmpeg AAR is added in app/libs.
 */
class VideoExportManager(
    private val context: Context,
    private val commandBuilder: FfmpegCommandBuilder = FfmpegCommandBuilder()
) {
    data class ExportPlan(
        val subtitleFile: File,
        val outputFile: File,
        val ffmpegCommand: String
    )

    suspend fun prepareExport(state: ProjectState): ExportPlan = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "minwan_exports").apply { mkdirs() }
        val (w, h) = commandBuilder.computeResolution(state.aspectRatio, state.exportQuality)
        val assContent = SrtLrcFormatter.toAss(
            lines = state.syncedLyrics,
            width = w,
            height = h,
            animation = state.textAnimation
        )
        val subtitleFile = File(exportDir, "lyrics.ass")
        subtitleFile.writeText(assContent, Charsets.UTF_8)

        val safeTitle = state.title.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "lyric_video" }
        val outputFile = File(exportDir, "${safeTitle}_${w}x${h}.mp4")
        val audioFile = state.audioUri?.let { copySelectedAudio(it, exportDir) }
            ?: throw IllegalStateException("ကျေးဇူးပြု၍ အသံဖိုင် ရွေးပါ။")
        val cmd = commandBuilder.buildFfmpegCommand(
            audioPath = audioFile.absolutePath,
            backgroundPath = state.generatedBackgroundPath,
            subtitlePath = subtitleFile.absolutePath,
            outputPath = outputFile.absolutePath,
            aspectRatio = state.aspectRatio,
            quality = state.exportQuality,
            animation = state.textAnimation
        )
        ExportPlan(subtitleFile, outputFile, cmd)
    }

    private fun copySelectedAudio(uri: android.net.Uri, exportDir: File): File {
        val audioFile = File(exportDir, "source_audio")
        context.contentResolver.openInputStream(uri)?.use { input ->
            audioFile.outputStream().use { output -> input.copyTo(output) }
        } ?: throw IOException("ရွေးထားသော အသံဖိုင်ကို ဖွင့်မရပါ။")
        return audioFile
    }
}
