package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

private val Context.remoteConfigStore: DataStore<Preferences> by preferencesDataStore(name = "remote_config_prefs")

data class RemoteAppConfig(
    val maxReleasedLesson: Int = DEFAULT_MAX_RELEASED_LESSON,
    val latestVersionCode: Int = 1,
    val latestVersionName: String = "1.0",
    val releaseNotes: String = "",
    val apkDownloadUrl: String = "",
    val youtubeChannelUrl: String = DEFAULT_YOUTUBE_CHANNEL_URL,
    val episodeUrls: Map<Int, String> = DEFAULT_EPISODE_URLS,
    val fetchedAtMillis: Long = 0L
) {
    companion object {
        const val DEFAULT_MAX_RELEASED_LESSON = 100
        const val DEFAULT_YOUTUBE_CHANNEL_URL = "https://www.youtube.com/@AsistenEditor1"

        val DEFAULT_EPISODE_URLS: Map<Int, String> = mapOf(
            1 to "https://youtu.be/PiCqBnX6J2Y",
            2 to "https://youtu.be/zFF15Sjoeeg"
        )
    }
}

sealed interface ConfigFetchResult {
    data class Success(val config: RemoteAppConfig) : ConfigFetchResult
    data class EmptyUrl(val message: String) : ConfigFetchResult
    data class Error(val message: String) : ConfigFetchResult
}

object DirectUrlHelper {
    private val driveFileRegex = Regex("""https?://drive\.google\.com/file/d/([a-zA-Z0-9_-]+)""")
    private val driveIdParamRegex = Regex("""[?&]id=([a-zA-Z0-9_-]+)""")

    fun toDirectDownloadUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return ""

        val fileMatch = driveFileRegex.find(trimmed)
        if (fileMatch != null) {
            val id = fileMatch.groupValues[1]
            return "https://drive.google.com/uc?export=download&id=$id"
        }

        if (trimmed.contains("drive.google.com") && trimmed.contains("id=")) {
            val idMatch = driveIdParamRegex.find(trimmed)
            if (idMatch != null) {
                val id = idMatch.groupValues[1]
                return "https://drive.google.com/uc?export=download&id=$id"
            }
        }

        return trimmed
    }

    fun isSafeHttpUrl(url: String): Boolean {
        val lower = url.trim().lowercase()
        return lower.startsWith("https://") || lower.startsWith("http://")
    }
}

class RemoteConfigRepository(private val context: Context) {

    private object Keys {
        val CONFIG_URL = stringPreferencesKey("config_url")
        val CACHED_JSON = stringPreferencesKey("cached_json")
        val FETCHED_AT = stringPreferencesKey("fetched_at")
    }

    val configUrl: Flow<String> = context.remoteConfigStore.data.map { prefs ->
        prefs[Keys.CONFIG_URL].orEmpty()
    }

    val cachedConfig: Flow<RemoteAppConfig> = context.remoteConfigStore.data.map { prefs ->
        val raw = prefs[Keys.CACHED_JSON]
        val fetchedAt = prefs[Keys.FETCHED_AT]?.toLongOrNull() ?: 0L
        if (raw.isNullOrBlank()) {
            RemoteAppConfig()
        } else {
            runCatching { parseConfig(raw, fetchedAt) }.getOrElse { RemoteAppConfig() }
        }
    }

    suspend fun saveConfigUrl(url: String) {
        context.remoteConfigStore.edit { prefs ->
            prefs[Keys.CONFIG_URL] = url.trim()
            if (url.isBlank()) {
                prefs.remove(Keys.CACHED_JSON)
                prefs.remove(Keys.FETCHED_AT)
            }
        }
    }

    suspend fun fetchLatestConfig(overrideUrl: String? = null): ConfigFetchResult {
        val targetRawUrl = (overrideUrl ?: configUrl.first()).trim()
        if (targetRawUrl.isBlank()) {
            return ConfigFetchResult.EmptyUrl(
                "URL konfigurasi admin belum diatur. Semua pelajaran lokal saat ini tetap terbuka bertahap."
            )
        }
        val normalizedUrl = DirectUrlHelper.toDirectDownloadUrl(targetRawUrl)
        if (!DirectUrlHelper.isSafeHttpUrl(normalizedUrl)) {
            return ConfigFetchResult.Error("Format URL tidak valid. Gunakan link https:// dari Google Drive atau GitHub.")
        }

        return withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL(normalizedUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 8000
                    readTimeout = 8000
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/json, text/plain, */*")
                }
                val responseCode = connection.responseCode
                if (responseCode !in 200..299) {
                    return@withContext ConfigFetchResult.Error("Gagal membaca server (kode $responseCode).")
                }
                val body = BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use {
                    it.readText()
                }.trim()
                if (!body.startsWith("{")) {
                    return@withContext ConfigFetchResult.Error(
                        "File yang dibaca bukan JSON valid. Pastikan link Google Drive disetel ke 'Siapa saja yang memiliki link'."
                    )
                }
                val now = System.currentTimeMillis()
                val parsed = parseConfig(body, now)
                context.remoteConfigStore.edit { prefs ->
                    if (overrideUrl != null) {
                        prefs[Keys.CONFIG_URL] = targetRawUrl
                    }
                    prefs[Keys.CACHED_JSON] = body
                    prefs[Keys.FETCHED_AT] = now.toString()
                }
                ConfigFetchResult.Success(parsed)
            } catch (e: Exception) {
                ConfigFetchResult.Error(
                    "Tidak dapat terhubung ke server konfigurasi: ${e.localizedMessage ?: "periksa koneksi internet"}"
                )
            } finally {
                connection?.disconnect()
            }
        }
    }

    companion object {
        fun parseConfig(rawJson: String, fetchedAtMillis: Long): RemoteAppConfig {
            val obj = JSONObject(rawJson)
            val maxLesson = obj.optInt("maxReleasedLesson", RemoteAppConfig.DEFAULT_MAX_RELEASED_LESSON)
                .coerceIn(1, 100)
            val latestCode = obj.optInt("latestVersionCode", 1).coerceAtLeast(1)
            val latestName = obj.optString("latestVersionName", "1.0").ifBlank { "1.0" }
            val releaseNotes = obj.optString("releaseNotes", "")
            val apkUrl = obj.optString("apkDownloadUrl", "")
            val youtubeUrl = obj.optString(
                "youtubeChannelUrl",
                RemoteAppConfig.DEFAULT_YOUTUBE_CHANNEL_URL
            ).ifBlank { RemoteAppConfig.DEFAULT_YOUTUBE_CHANNEL_URL }

            val episodes = RemoteAppConfig.DEFAULT_EPISODE_URLS.toMutableMap()
            val episodesObj = obj.optJSONObject("episodeUrls")
            if (episodesObj != null) {
                val keys = episodesObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val epNum = key.toIntOrNull()
                    val epUrl = episodesObj.optString(key, "")
                    if (epNum != null && DirectUrlHelper.isSafeHttpUrl(epUrl)) {
                        episodes[epNum] = epUrl
                    }
                }
            }

            return RemoteAppConfig(
                maxReleasedLesson = maxLesson,
                latestVersionCode = latestCode,
                latestVersionName = latestName,
                releaseNotes = releaseNotes,
                apkDownloadUrl = apkUrl,
                youtubeChannelUrl = youtubeUrl,
                episodeUrls = episodes,
                fetchedAtMillis = fetchedAtMillis
            )
        }

        val sampleConfigJson: String = """{
  "maxReleasedLesson": 2,
  "latestVersionCode": 2,
  "latestVersionName": "1.1",
  "releaseNotes": "Pelajaran #3 sudah dibuka dan perbaikan editor.",
  "apkDownloadUrl": "https://drive.google.com/file/d/ID_FILE_APK/view",
  "youtubeChannelUrl": "https://www.youtube.com/@AsistenEditor1",
  "episodeUrls": {
    "1": "https://youtu.be/PiCqBnX6J2Y",
    "2": "https://youtu.be/zFF15Sjoeeg"
  }
}"""
    }
}
