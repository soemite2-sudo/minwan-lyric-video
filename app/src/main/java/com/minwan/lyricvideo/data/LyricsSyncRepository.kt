package com.minwan.lyricvideo.data

import android.net.Uri
import com.minwan.lyricvideo.BuildConfig
import com.minwan.lyricvideo.model.LyricLine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Phase 3: AI Auto Sync repository.
 * - If BuildConfig.BACKEND_BASE_URL is configured, posts to /v1/lyrics/sync (Whisper / Forced Alignment proxy).
 * - Otherwise uses an even-distribution preview timer so users can test immediately.
 */
class LyricsSyncRepository : LyricsSyncProvider {

    override suspend fun autoSyncLyrics(
        audioUri: Uri?,
        durationMs: Long,
        rawLyrics: String
    ): Result<List<LyricLine>> = withContext(Dispatchers.IO) {
        val cleanLines = rawLyrics
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (cleanLines.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("မြန်မာစာသား အနည်းဆုံး တစ်ကြောင်း ထည့်ပါ။"))
        }

        val baseUrl = BuildConfig.BACKEND_BASE_URL.trim().trimEnd('/')
        if (baseUrl.isNotEmpty() && audioUri != null) {
            runCatching {
                val url = URL("$baseUrl/v1/lyrics/sync")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15_000
                    readTimeout = 60_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }
                val payload = JSONObject().apply {
                    put("durationMs", durationMs)
                    put("audioUri", audioUri.toString())
                    put("lyrics", JSONArray(cleanLines))
                }
                conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).readText()
                val arr = JSONObject(body).getJSONArray("lines")
                List(arr.length()) { i ->
                    val o = arr.getJSONObject(i)
                    LyricLine(
                        id = i + 1,
                        startMs = o.getLong("startMs"),
                        endMs = o.getLong("endMs"),
                        text = o.getString("text")
                    )
                }
            }
        } else {
            val totalMs = if (durationMs > 5_000L) durationMs else cleanLines.size * 4_000L
            val introPadMs = (totalMs * 0.05f).toLong().coerceAtMost(3_000L)
            val usableMs = (totalMs - introPadMs).coerceAtLeast(cleanLines.size * 1_500L)
            val stepMs = usableMs / cleanLines.size
            val timed = cleanLines.mapIndexed { idx, line ->
                val start = introPadMs + idx * stepMs
                val end = (start + stepMs - 150L).coerceAtLeast(start + 800L)
                LyricLine(id = idx + 1, startMs = start, endMs = end, text = line)
            }
            Result.success(timed)
        }
    }
}
