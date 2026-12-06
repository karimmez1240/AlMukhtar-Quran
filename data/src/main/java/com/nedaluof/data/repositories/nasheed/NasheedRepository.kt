package com.nedaluof.data.repositories.nasheed

import com.nedaluof.data.datasource.localsource.preferences.PreferencesManager
import com.nedaluof.data.model.NasheedTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NasheedRepository @Inject constructor(
  @Suppress("UNUSED_PARAMETER") private val preferencesManager: PreferencesManager
) {

  suspend fun fetchTracks(
    query: String = "",
    language: String = "",
    tag: String = "",
    @Suppress("UNUSED_PARAMETER") apiKey: String = ""
  ): Result<List<NasheedTrack>> = withContext(Dispatchers.IO) {
    runCatching {
      val clauses = mutableListOf(
        "mediatype:audio",
        "format:(MP3)",
        "-access-restricted-item:(true)"
      )

      when {
        query.isNotBlank() -> {
          val q = query.trim()
          clauses.add("(title:($q) OR creator:($q) OR subject:($q))")
        }
        tag.isNotBlank() -> {
          val t = tag.trim()
          clauses.add("(title:($t) OR subject:($t))")
        }
        else -> {
          clauses.add("(title:(أناشيد OR نشيد OR مديح OR ابتهالات OR nasheed) OR subject:(nasheed OR anasheed OR madih))")
        }
      }

      if (language.isNotBlank()) {
        val langQuery = when (language.lowercase()) {
          "ar" -> "(language:(Arabic) OR language:(ar) OR language:(ara))"
          "en" -> "(language:(English) OR language:(en) OR language:(eng))"
          "ur" -> "(language:(Urdu) OR language:(ur) OR language:(urd))"
          else -> "language:(${language.trim()})"
        }
        clauses.add(langQuery)
      }

      val fullQuery = URLEncoder.encode(clauses.joinToString(" AND "), "UTF-8")
      val searchUrl = "https://archive.org/advancedsearch.php?q=$fullQuery" +
        "&fl[]=identifier&fl[]=title&fl[]=creator&fl[]=licenseurl&fl[]=language" +
        "&sort[]=downloads+desc&rows=16&page=1&output=json"

      val body = httpGet(searchUrl) ?: error("تعذر الاتصال بمكتبة الأناشيد")
      val docs = JSONObject(body)
        .optJSONObject("response")
        ?.optJSONArray("docs") ?: return@runCatching emptyList()

      val candidates = mutableListOf<JSONObject>()
      for (i in 0 until docs.length()) {
        docs.optJSONObject(i)?.let { candidates.add(it) }
      }

      coroutineScope {
        candidates.map { doc ->
          async { resolveTrackFromArchiveItem(doc) }
        }.awaitAll().filterNotNull()
      }
    }
  }

  private fun resolveTrackFromArchiveItem(doc: JSONObject): NasheedTrack? {
    val identifier = doc.optString("identifier", "").trim()
    val itemTitle = doc.optString("title", "").trim()
    if (identifier.isEmpty() || itemTitle.isEmpty()) return null

    val creator = doc.optString("creator", "").trim()
      .takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
    val licenseUrl = doc.optString("licenseurl", "").trim()
      .takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
    val language = doc.optString("language", "").trim()
      .takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

    val filesJson = httpGet("https://archive.org/metadata/$identifier/files") ?: return null
    val filesArr = JSONObject(filesJson).optJSONArray("result") ?: return null

    var mp3Name: String? = null
    var mp3Title: String? = null
    var durationSec = 0
    for (i in 0 until filesArr.length()) {
      val f = filesArr.optJSONObject(i) ?: continue
      val name = f.optString("name", "")
      if (name.endsWith(".mp3", ignoreCase = true)) {
        mp3Name = name
        mp3Title = f.optString("title", "").trim().takeIf { it.isNotEmpty() && it != "null" }
        durationSec = f.optString("length", "0").toDoubleOrNull()?.toInt()?.coerceAtLeast(0) ?: 0
        break
      }
    }
    val chosenFile = mp3Name ?: return null
    val encodedFile = URLEncoder.encode(chosenFile, "UTF-8").replace("+", "%20")
    val audioUrl = "https://archive.org/download/$identifier/$encodedFile"

    val licenseLabel = when {
      licenseUrl == null -> "Internet Archive"
      licenseUrl.contains("publicdomain", ignoreCase = true) || licenseUrl.contains("zero", ignoreCase = true) -> "Public Domain / CC0"
      licenseUrl.contains("by-sa", ignoreCase = true) -> "CC-BY-SA"
      licenseUrl.contains("by-nc", ignoreCase = true) -> "CC-BY-NC"
      licenseUrl.contains("by", ignoreCase = true) -> "CC-BY"
      else -> "رخصة مفتوحة"
    }
    val allowDownload = licenseUrl != null && (
      licenseUrl.contains("creativecommons.org/licenses/by", ignoreCase = true) ||
        licenseUrl.contains("creativecommons.org/publicdomain", ignoreCase = true)
      ) && !licenseUrl.contains("-nc", ignoreCase = true) && !licenseUrl.contains("-nd", ignoreCase = true)

    return NasheedTrack(
      id = identifier,
      slug = identifier,
      title = mp3Title ?: itemTitle,
      artist = creator,
      durationSeconds = durationSec,
      audioUrl = audioUrl,
      coverUrl = "https://archive.org/services/img/$identifier",
      license = licenseLabel,
      licenseUrl = licenseUrl,
      sourceUrl = "https://archive.org/details/$identifier",
      attributionText = creator?.let { "المنشد / المصدر: $it (Internet Archive)" },
      language = language,
      tags = emptyList(),
      allowDownload = allowDownload
    )
  }

  private fun httpGet(urlStr: String): String? {
    return runCatching {
      val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 9000
        readTimeout = 9000
        setRequestProperty("Accept", "application/json")
      }
      val code = conn.responseCode
      val body = if (code in 200..299) {
        conn.inputStream.bufferedReader().use { it.readText() }
      } else null
      conn.disconnect()
      body
    }.getOrNull()
  }
}
