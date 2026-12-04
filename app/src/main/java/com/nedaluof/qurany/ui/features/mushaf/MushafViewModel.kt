package com.nedaluof.qurany.ui.features.mushaf

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nedaluof.data.repositories.app.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject

data class AyahItem(val numberInSurah: Int, val text: String)

data class MushafReaderState(
  val suraId: Int? = null,
  val suraName: String = "",
  val ayahs: List<AyahItem> = emptyList(),
  val isLoading: Boolean = false,
  val errorMessage: String? = null
)

@HiltViewModel
class MushafViewModel @Inject constructor(
  @ApplicationContext private val context: Context,
  private val appRepository: AppRepository
) : ViewModel() {

  private val _readerState = MutableStateFlow(MushafReaderState())
  val readerState = _readerState.asStateFlow()

  private val _lastSuraId = MutableStateFlow(appRepository.getLastMushafSuraId())
  val lastSuraId = _lastSuraId.asStateFlow()

  fun openSura(suraId: Int, suraName: String) {
    appRepository.saveLastMushafSuraId(suraId)
    _lastSuraId.value = suraId
    _readerState.value = MushafReaderState(suraId = suraId, suraName = suraName, isLoading = true)

    viewModelScope.launch {
      val result = loadSuraText(suraId)
      result.onSuccess { ayahs ->
        _readerState.value = MushafReaderState(
          suraId = suraId,
          suraName = suraName,
          ayahs = ayahs,
          isLoading = false
        )
      }.onFailure { err ->
        _readerState.value = MushafReaderState(
          suraId = suraId,
          suraName = suraName,
          isLoading = false,
          errorMessage = err.message ?: "تعذّر تحميل نص السورة، تأكد من الاتصال بالإنترنت في المرة الأولى."
        )
      }
    }
  }

  fun closeSura() {
    _readerState.value = MushafReaderState()
  }

  private suspend fun loadSuraText(suraId: Int): Result<List<AyahItem>> = withContext(Dispatchers.IO) {
    runCatching {
      val cacheDir = File(context.filesDir, "mushaf").apply { mkdirs() }
      val cacheFile = File(cacheDir, "surah_$suraId.json")
      val jsonBody = if (cacheFile.exists() && cacheFile.length() > 50) {
        cacheFile.readText(encoding = Charsets.UTF_8)
      } else {
        val url = URL("https://api.alquran.cloud/v1/surah/$suraId/quran-uthmani")
        val conn = (url.openConnection() as HttpURLConnection).apply {
          requestMethod = "GET"
          connectTimeout = 8000
          readTimeout = 8000
        }
        if (conn.responseCode != HttpURLConnection.HTTP_OK) {
          conn.disconnect()
          error("HTTP ${conn.responseCode}")
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()
        cacheFile.writeText(body, encoding = Charsets.UTF_8)
        body
      }

      val rootObj = JSONObject(jsonBody)
      val ayahsArr = rootObj.getJSONObject("data").getJSONArray("ayahs")
      val list = ArrayList<AyahItem>(ayahsArr.length())
      for (i in 0 until ayahsArr.length()) {
        val obj = ayahsArr.getJSONObject(i)
        list.add(
          AyahItem(
            numberInSurah = obj.getInt("numberInSurah"),
            text = obj.getString("text")
          )
        )
      }
      list
    }
  }
}
