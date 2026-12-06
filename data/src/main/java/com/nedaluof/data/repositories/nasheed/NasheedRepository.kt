package com.nedaluof.data.repositories.nasheed

import com.nedaluof.data.datasource.localsource.preferences.PreferencesManager
import com.nedaluof.data.model.NasheedTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NasheedRepository @Inject constructor(
  private val preferencesManager: PreferencesManager
) {

  private val cachedFreeKeyPref = "NASHEED_FREE_READ_KEY"

  suspend fun fetchTracks(
    query: String = "",
    language: String = "",
    tag: String = "",
    apiKey: String = ""
  ): Result<List<NasheedTrack>> = withContext(Dispatchers.IO) {
    runCatching {
      val params = mutableListOf("limit=50")
      if (query.isNotBlank()) params.add("q=${URLEncoder.encode(query.trim(), "UTF-8")}")
      if (language.isNotBlank()) params.add("language=${URLEncoder.encode(language.trim(), "UTF-8")}")
      if (tag.isNotBlank()) params.add("tags=${URLEncoder.encode(tag.trim(), "UTF-8")}")
      val queryStr = params.joinToString("&")

      var activeKey = apiKey.ifBlank {
        preferencesManager.getFromPreferences(cachedFreeKeyPref, "") ?: ""
      }

      // 1) Try /api/v1/tracks first (with key if available)
      var response = requestGet("https://nasheed.lomeyo.com/api/v1/tracks?$queryStr", activeKey)

      // 2) If unauthorized (401/403) and we don't have a key yet, request a free read key via POST /api/v1/keys
      if ((response.first == 401 || response.first == 403) && activeKey.isBlank()) {
        val issuedKey = requestFreeReadKey()
        if (!issuedKey.isNullOrBlank()) {
          activeKey = issuedKey
          preferencesManager.addToPreferences(cachedFreeKeyPref, issuedKey)
          response = requestGet("https://nasheed.lomeyo.com/api/v1/tracks?$queryStr", activeKey)
        }
      }

      // 3) Fallback to /api/public/tracks if v1 returned 404
      if (response.first == 404) {
        response = requestGet("https://nasheed.lomeyo.com/api/public/tracks?$queryStr", "")
      }

      if (response.first != HttpURLConnection.HTTP_OK) {
        error("HTTP ${response.first}")
      }
      parseTracksResponse(response.second)
    }
  }

  private fun requestGet(urlStr: String, bearerKey: String): Pair<Int, String> {
    val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
      requestMethod = "GET"
      connectTimeout = 10000
      readTimeout = 10000
      setRequestProperty("Accept", "application/json")
      if (bearerKey.isNotBlank()) {
        setRequestProperty("Authorization", "Bearer $bearerKey")
      }
    }
    val code = conn.responseCode
    val body = runCatching {
      val stream = if (code in 200..299) conn.inputStream else conn.errorStream
      stream?.bufferedReader()?.use { it.readText() } ?: ""
    }.getOrDefault("")
    conn.disconnect()
    return code to body
  }

  private fun requestFreeReadKey(): String? {
    return runCatching {
      val conn = (URL("https://nasheed.lomeyo.com/api/v1/keys").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 10000
        readTimeout = 10000
        doOutput = true
        setRequestProperty("Content-Type", "application/json")
        setRequestProperty("Accept", "application/json")
      }
      val payload = "{\"name\":\"AlMukhtar-Quran\",\"email\":\"almukhtar@users.noreply.github.com\"}"
      conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
      val code = conn.responseCode
      val body = if (code in 200..299) {
        conn.inputStream.bufferedReader().use { it.readText() }
      } else ""
      conn.disconnect()
      if (body.isBlank()) return null
      val json = JSONObject(body)
      sequenceOf("api_key", "key", "token")
        .map { json.optString(it, "").trim() }
        .firstOrNull { it.isNotEmpty() && it != "null" }
    }.getOrNull()
  }

  private fun parseTracksResponse(raw: String): List<NasheedTrack> {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return emptyList()
    val array: JSONArray = if (trimmed.startsWith("[")) {
      JSONArray(trimmed)
    } else {
      val obj = JSONObject(trimmed)
      obj.optJSONArray("tracks")
        ?: obj.optJSONArray("data")
        ?: obj.optJSONArray("items")
        ?: obj.optJSONArray("results")
        ?: JSONArray()
    }

    val list = ArrayList<NasheedTrack>(array.length())
    for (i in 0 until array.length()) {
      val item = array.optJSONObject(i) ?: continue
      val slug = item.optString("slug", "").trim()
      val id = item.optString("id", slug.ifEmpty { "track_$i" }).trim()
      val title = item.optString("title", "").trim()
      if (title.isEmpty()) continue

      val artist = sequenceOf("artist", "artist_name", "munshid", "author", "creator")
        .map { item.optString(it, "").trim() }
        .firstOrNull { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

      val durationSec = item.optInt(
        "duration_seconds",
        item.optInt("duration", item.optInt("durationSec", 0))
      ).coerceAtLeast(0)

      val rawAudio = sequenceOf("audio_url", "stream_url", "mp3_url", "file_url", "url")
        .map { item.optString(it, "").trim() }
        .firstOrNull { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
      val audioUrl = when {
        rawAudio != null && rawAudio.startsWith("http") -> rawAudio
        rawAudio != null && rawAudio.startsWith("/") -> "https://nasheed.lomeyo.com$rawAudio"
        slug.isNotEmpty() -> "https://nasheed.lomeyo.com/audio/$slug.mp3"
        else -> ""
      }
      if (audioUrl.isEmpty()) continue

      val rawCover = sequenceOf("cover_url", "artwork_url", "image_url", "thumbnail_url", "cover")
        .map { item.optString(it, "").trim() }
        .firstOrNull { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
      val coverUrl = when {
        rawCover == null -> null
        rawCover.startsWith("http") -> rawCover
        rawCover.startsWith("/") -> "https://nasheed.lomeyo.com$rawCover"
        else -> null
      }

      val license = item.optString("license", item.optString("license_name", "غير محدد")).trim()
      val licenseUrl = item.optString("license_url", "").trim().takeIf { it.isNotEmpty() && it != "null" }
      val sourceUrl = item.optString("source_url", "").trim().takeIf { it.isNotEmpty() && it != "null" }
      val attributionText = item.optString("attribution_text", "").trim().takeIf { it.isNotEmpty() && it != "null" }
      val language = item.optString("language", "").trim().takeIf { it.isNotEmpty() && it != "null" }

      val tagsList = mutableListOf<String>()
      val tagsJson = item.optJSONArray("tags")
      if (tagsJson != null) {
        for (t in 0 until tagsJson.length()) {
          val tagStr = tagsJson.optString(t, "").trim()
          if (tagStr.isNotEmpty()) tagsList.add(tagStr)
        }
      } else {
        val tagsStr = item.optString("tags", "")
        if (tagsStr.isNotBlank() && tagsStr != "null") {
          tagsStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { tagsList.add(it) }
        }
      }

      val explicitDownload = item.has("allow_download") && item.optBoolean("allow_download", false) ||
        item.has("downloadable") && item.optBoolean("downloadable", false)
      val licUpper = license.uppercase()
      val licensePermitsDownload = (
        licUpper.contains("CC0") ||
          licUpper.contains("PUBLIC DOMAIN") ||
          licUpper.contains("CC-BY") ||
          licUpper.contains("CC BY")
        ) && !licUpper.contains("NC") && !licUpper.contains("ND")

      list.add(
        NasheedTrack(
          id = id,
          slug = slug,
          title = title,
          artist = artist,
          durationSeconds = durationSec,
          audioUrl = audioUrl,
          coverUrl = coverUrl,
          license = license,
          licenseUrl = licenseUrl,
          sourceUrl = sourceUrl,
          attributionText = attributionText,
          language = language,
          tags = tagsList,
          allowDownload = explicitDownload || licensePermitsDownload
        )
      )
    }
    return list
  }
}
