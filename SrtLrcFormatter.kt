package com.minwan.lyricvideo.data

import com.minwan.lyricvideo.model.LyricLine
import com.minwan.lyricvideo.model.TextAnimationPreset
import java.util.Locale

/**
 * Formats and parses Myanmar Unicode lyrics in SRT, LRC, and ASS subtitle formats.
 */
object SrtLrcFormatter {

    fun toSrt(lines: List<LyricLine>): String = buildString {
        lines.forEachIndexed { index, line ->
            append(index + 1).append('\n')
            append("${formatSrtTime(line.startMs)} --> ${formatSrtTime(line.endMs)}\n")
            append(line.text.trim()).append("\n\n")
        }
    }.trim()

    fun toLrc(lines: List<LyricLine>): String = buildString {
        lines.forEach { line ->
            append("[${formatLrcTime(line.startMs)}]${line.text.trim()}\n")
        }
    }.trim()

    fun toAss(
        lines: List<LyricLine>,
        width: Int,
        height: Int,
        animation: TextAnimationPreset,
        fontName: String = "Noto Sans Myanmar"
    ): String = buildString {
        append("[Script Info]\n")
        append("ScriptType: v4.00+\n")
        append("PlayResX: $width\n")
        append("PlayResY: $height\n\n")
        append("[V4+ Styles]\n")
        append("Format: Name, Fontname, Fontsize, PrimaryColour, SecondaryColour, OutlineColour, BackColour, Bold, Italic, Underline, StrikeOut, ScaleX, ScaleY, Spacing, Angle, BorderStyle, Outline, Shadow, Alignment, MarginL, MarginR, MarginV, Encoding\n")
        val fontSize = (height * 0.052f).toInt().coerceIn(28, 72)
        append("Style: Default,$fontName,$fontSize,&H00FFFFFF,&H0000A2F4,&H00101018,&H64000000,1,0,0,0,100,100,0,0,1,3,1,2,60,60,90,1\n\n")
        append("[Events]\n")
        append("Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text\n")
        lines.forEach { line ->
            val safeText = line.text.trim().replace("\n", "\\N")
            append("Dialogue: 0,${formatAssTime(line.startMs)},${formatAssTime(line.endMs)},Default,,0,0,0,,${animation.assTag}$safeText\n")
        }
    }

    fun formatSrtTime(ms: Long): String {
        val total = ms.coerceAtLeast(0L)
        val hours = total / 3_600_000
        val minutes = (total % 3_600_000) / 60_000
        val seconds = (total % 60_000) / 1_000
        val millis = total % 1_000
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", hours, minutes, seconds, millis)
    }

    fun formatLrcTime(ms: Long): String {
        val total = ms.coerceAtLeast(0L)
        val minutes = total / 60_000
        val seconds = (total % 60_000) / 1_000
        val centis = (total % 1_000) / 10
        return String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, centis)
    }

    fun formatAssTime(ms: Long): String {
        val total = ms.coerceAtLeast(0L)
        val hours = total / 3_600_000
        val minutes = (total % 3_600_000) / 60_000
        val seconds = (total % 60_000) / 1_000
        val centis = (total % 1_000) / 10
        return String.format(Locale.US, "%d:%02d:%02d.%02d", hours, minutes, seconds, centis)
    }

    fun formatDisplayClock(ms: Long): String {
        val totalSec = (ms.coerceAtLeast(0L) / 1000L)
        val m = totalSec / 60
        val s = totalSec % 60
        return String.format(Locale.US, "%02d:%02d", m, s)
    }
}
