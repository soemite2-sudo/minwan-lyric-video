package com.minwan.lyricvideo.data

import com.minwan.lyricvideo.BuildConfig
import com.minwan.lyricvideo.model.AspectRatioPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Phase 3: Securely decoupled Visual backend provider.
 * Routes generation calls through your own backend proxy (never hardcoding NemoVideo API tokens in APK).
 */
class VisualBackendRepository : VisualProvider {

    override suspend fun generateBackground(
        prompt: String,
        aspectRatio: AspectRatioPreset
    ): Result<String> = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.BACKEND_BASE_URL.trim().trimEnd('/')
        if (baseUrl.isEmpty()) {
            return@withContext Result.success("preset://dark_stage_${aspectRatio.name.lowercase()}")
        }
        runCatching {
            val url = URL("$baseUrl/v1/visuals/generate")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 90_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
            val payload = JSONObject().apply {
                put("prompt", prompt)
                put("width", aspectRatio.width)
                put("height", aspectRatio.height)
            }
            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).readText()
            JSONObject(body).getString("assetUrl")
        }
    }
}
