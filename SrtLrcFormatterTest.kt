package com.minwan.lyricvideo

import com.minwan.lyricvideo.data.FfmpegCommandBuilder
import com.minwan.lyricvideo.data.SrtLrcFormatter
import com.minwan.lyricvideo.model.AspectRatioPreset
import com.minwan.lyricvideo.model.ExportQuality
import com.minwan.lyricvideo.model.LyricLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SrtLrcFormatterTest {

    @Test
    fun formatMyanmarSrtAndLrc() {
        val sample = listOf(
            LyricLine(1, 0L, 3500L, "မင်္ဂလာပါ မြန်မာ"),
            LyricLine(2, 3600L, 7200L, "ဂီတနဲ့ နှလုံးသား")
        )
        val srt = SrtLrcFormatter.toSrt(sample)
        assertTrue(srt.contains("00:00:00,000 --> 00:00:03,500"))
        assertTrue(srt.contains("မင်္ဂလာပါ မြန်မာ"))

        val lrc = SrtLrcFormatter.toLrc(sample)
        assertTrue(lrc.contains("[00:00.00]မင်္ဂလာပါ မြန်မာ"))
    }

    @Test
    fun computeEvenResolutions() {
        val builder = FfmpegCommandBuilder()
        val (w1080, h1080) = builder.computeResolution(AspectRatioPreset.YOUTUBE_16_9, ExportQuality.FULL_HD_1080P)
        assertEquals(1920, w1080)
        assertEquals(1080, h1080)

        val (w720, h720) = builder.computeResolution(AspectRatioPreset.YOUTUBE_16_9, ExportQuality.HD_720P)
        assertEquals(1280, w720)
        assertEquals(720, h720)
    }
}
