package com.nedaluof.data.repositories.quran

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

data class SyncedAyah(
  val numberInSurah: Int,
  val text: String,
  val startMs: Long? = null,
  val endMs: Long? = null
)

@Singleton
class QuranSyncRepository @Inject constructor(
  @ApplicationContext private val context: Context
) {

  suspend fun loadSyncedSurah(suraId: Int, reciterName: String): List<SyncedAyah> = withContext(Dispatchers.IO) {
    val ayahs = loadUthmaniAyahs(suraId)
    if (ayahs.isEmpty()) return@withContext emptyList()

    val quranComId = matchQuranComReciterId(reciterName) ?: return@withContext ayahs
    val timestamps = loadQuranComTimestamps(quranComId, suraId)
    if (timestamps.isEmpty()) return@withContext ayahs

    ayahs.map { ayah ->
      val range = timestamps[ayah.numberInSurah]
      if (range != null) {
        ayah.copy(startMs = range.first, endMs = range.second)
      } else {
        ayah
      }
    }
  }

  private fun loadUthmaniAyahs(suraId: Int): List<SyncedAyah> {
    return runCatching {
      val cacheDir = File(context.filesDir, "mushaf").apply { mkdirs() }
      val cacheFile = File(cacheDir, "surah_$suraId.json")
      val jsonBody = if (cacheFile.exists() && cacheFile.length() > 50) {
        cacheFile.readText(charset = Charsets.UTF_8)
      } else {
        val conn = (URL("https://api.alquran.cloud/v1/surah/$suraId/quran-uthmani").openConnection() as HttpURLConnection).apply {
          requestMethod = "GET"
          connectTimeout = 8000
          readTimeout = 8000
        }
        if (conn.responseCode != HttpURLConnection.HTTP_OK) {
          conn.disconnect()
          return emptyList()
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()
        cacheFile.writeText(body, charset = Charsets.UTF_8)
        body
      }
      val arr = JSONObject(jsonBody).getJSONObject("data").getJSONArray("ayahs")
      val list = ArrayList<SyncedAyah>(arr.length())
      for (i in 0 until arr.length()) {
        val obj = arr.getJSONObject(i)
        list.add(SyncedAyah(obj.getInt("numberInSurah"), obj.getString("text")))
      }
      list
    }.getOrDefault(emptyList())
  }

  private fun loadQuranComTimestamps(reciterId: Int, suraId: Int): Map<Int, Pair<Long, Long>> {
    return runCatching {
      val syncDir = File(context.filesDir, "sync").apply { mkdirs() }
      val cacheFile = File(syncDir, "sync_${reciterId}_$suraId.json")
      val jsonBody = if (cacheFile.exists() && cacheFile.length() > 50) {
        cacheFile.readText(charset = Charsets.UTF_8)
      } else {
        val conn = (URL("https://api.quran.com/api/v4/chapter_recitations/$reciterId/$suraId?segments=false").openConnection() as HttpURLConnection).apply {
          requestMethod = "GET"
          connectTimeout = 7000
          readTimeout = 7000
        }
        if (conn.responseCode != HttpURLConnection.HTTP_OK) {
          conn.disconnect()
          return emptyMap()
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()
        cacheFile.writeText(body, charset = Charsets.UTF_8)
        body
      }
      val timestampsArr = JSONObject(jsonBody)
        .optJSONObject("audio_file")
        ?.optJSONArray("timestamps") ?: return emptyMap()
      val map = HashMap<Int, Pair<Long, Long>>(timestampsArr.length())
      for (i in 0 until timestampsArr.length()) {
        val t = timestampsArr.getJSONObject(i)
        val key = t.optString("verse_key", "")
        val ayahNum = key.substringAfter(":").toIntOrNull() ?: continue
        val from = t.optLong("timestamp_from", -1L)
        val to = t.optLong("timestamp_to", -1L)
        if (from >= 0 && to > from) {
          map[ayahNum] = from to to
        }
      }
      map
    }.getOrDefault(emptyMap())
  }

  private fun matchQuranComReciterId(name: String): Int? {
    val n = name.lowercase()
    return when {
      n.contains("العفاسي") || n.contains("alafasy") || n.contains("afasy") -> 7
      n.contains("عبد الباسط") || n.contains("عبدالباسط") || n.contains("abdul bas") -> 2
      n.contains("الحصري") || n.contains("husary") -> 6
      n.contains("المنشاوي") || n.contains("minshawi") -> 9
      n.contains("السديس") || n.contains("sudais") -> 3
      n.contains("الشريم") || n.contains("shuraim") -> 10
      n.contains("المعيقلي") || n.contains("muaiqly") -> 12
      n.contains("الشاطري") || n.contains("shatri") -> 4
      n.contains("العجمي") || n.contains("ajamy") || n.contains("ajmi") -> 1
      else -> null
    }
  }
}
