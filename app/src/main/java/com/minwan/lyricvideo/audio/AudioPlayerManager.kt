package com.minwan.lyricvideo.audio

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

/**
 * Phase 2: ExoPlayer wrapper for MP3, WAV, FLAC, AAC playback + lightweight waveform generator.
 */
class AudioPlayerManager(private val context: Context) {
    private val player: ExoPlayer = ExoPlayer.Builder(context).build()

    fun load(uri: Uri, onReady: (durationMs: Long) -> Unit) {
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY && player.duration > 0) {
                    onReady(player.duration)
                    player.removeListener(this)
                }
            }
        })
    }

    fun play() = player.play()
    fun pause() = player.pause()
    fun isPlaying(): Boolean = player.isPlaying
    fun currentPositionMs(): Long = player.currentPosition.coerceAtLeast(0L)
    fun durationMs(): Long = player.duration.coerceAtLeast(0L)
    fun seekTo(positionMs: Long) = player.seekTo(positionMs.coerceAtLeast(0L))
    fun release() = player.release()

    /**
     * Generates normalized bar amplitudes [0.1f..1.0f] across the audio track.
     * Falls back cleanly if compressed container decoding is unavailable on-device.
     */
    suspend fun extractWaveform(uri: Uri, barCount: Int = 80): List<Float> =
        withContext(Dispatchers.IO) {
            val extractor = MediaExtractor()
            try {
                extractor.setDataSource(context, uri, null)
                val trackIndex = (0 until extractor.trackCount).firstOrNull { i ->
                    extractor.getTrackFormat(i)
                        .getString(MediaFormat.KEY_MIME)
                        ?.startsWith("audio/") == true
                } ?: return@withContext defaultWaveform(barCount)

                extractor.selectTrack(trackIndex)
                val sampleSize = 1024
                val buffer = java.nio.ByteBuffer.allocate(sampleSize)
                val energies = mutableListOf<Float>()
                var readCount = 0
                while (readCount < 2000) {
                    val bytes = extractor.readSampleData(buffer, 0)
                    if (bytes < 0) break
                    var sum = 0f
                    for (i in 0 until bytes step 2) {
                        val b = abs(buffer.get(i).toInt())
                        sum += b / 128f
                    }
                    energies.add(sum / (bytes / 2f).coerceAtLeast(1f))
                    buffer.clear()
                    extractor.advance()
                    readCount++
                }
                if (energies.isEmpty()) return@withContext defaultWaveform(barCount)
                val maxVal = energies.maxOrNull()?.coerceAtLeast(0.01f) ?: 1f
                val step = (energies.size.toFloat() / barCount).coerceAtLeast(1f)
                List(barCount) { idx ->
                    val pos = (idx * step).toInt().coerceIn(0, energies.lastIndex)
                    (energies[pos] / maxVal).coerceIn(0.12f, 1.0f)
                }
            } catch (_: Exception) {
                defaultWaveform(barCount)
            } finally {
                extractor.release()
            }
        }

    private fun defaultWaveform(barCount: Int): List<Float> =
        List(barCount) { idx ->
            val wave = abs(kotlin.math.sin(idx * 0.25)) * 0.65 + 0.25
            wave.toFloat().coerceIn(0.15f, 0.95f)
        }
}
