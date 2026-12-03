package com.nedaluof.qurany.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

data class AppUpdateInfo(
  val versionName: String,
  val downloadUrl: String
)

@Singleton
class AppUpdateChecker @Inject constructor() {

  suspend fun checkForUpdate(currentVersion: String): AppUpdateInfo? = withContext(Dispatchers.IO) {
    runCatching {
      val url = URL("https://api.github.com/repos/karimmez1240/AlMukhtar-Quran/releases/latest")
      val connection = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 5000
        readTimeout = 5000
        setRequestProperty("Accept", "application/vnd.github+json")
      }
      if (connection.responseCode != HttpURLConnection.HTTP_OK) {
        connection.disconnect()
        return@withContext null
      }
      val body = connection.inputStream.bufferedReader().use { it.readText() }
      connection.disconnect()

      val json = JSONObject(body)
      val tagName = json.optString("tag_name", "").trim()
      val remoteVersion = tagName.removePrefix("v").removePrefix("V")
      if (remoteVersion.isBlank() || !isNewerVersion(remoteVersion, currentVersion)) {
        return@withContext null
      }

      var downloadUrl = json.optString("html_url", "")
      val assets = json.optJSONArray("assets")
      if (assets != null) {
        for (i in 0 until assets.length()) {
          val asset = assets.optJSONObject(i) ?: continue
          val assetUrl = asset.optString("browser_download_url", "")
          if (assetUrl.endsWith(".apk", ignoreCase = true)) {
            downloadUrl = assetUrl
            break
          }
        }
      }
      if (downloadUrl.isBlank()) return@withContext null
      AppUpdateInfo(versionName = remoteVersion, downloadUrl = downloadUrl)
    }.getOrNull()
  }

  private fun isNewerVersion(remote: String, current: String): Boolean {
    val remoteParts = remote.split(".").mapNotNull { it.toIntOrNull() }
    val currentParts = current.split(".").mapNotNull { it.toIntOrNull() }
    val maxLen = maxOf(remoteParts.size, currentParts.size)
    for (i in 0 until maxLen) {
      val r = remoteParts.getOrElse(i) { 0 }
      val c = currentParts.getOrElse(i) { 0 }
      if (r > c) return true
      if (r < c) return false
    }
    return false
  }
}
