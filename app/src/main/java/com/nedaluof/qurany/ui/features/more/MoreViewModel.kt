package com.nedaluof.qurany.ui.features.more

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nedaluof.data.model.AdhanVoice
import com.nedaluof.data.model.CalculationMethod
import com.nedaluof.data.model.CityPreset
import com.nedaluof.data.model.PrayerSettings
import com.nedaluof.data.repositories.app.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

data class DownloadedSuraFile(
  val reciterName: String,
  val suraName: String,
  val filePath: String,
  val sizeMb: Double
)

@HiltViewModel
class MoreViewModel @Inject constructor(
  @ApplicationContext private val context: Context,
  private val appRepository: AppRepository
) : ViewModel() {

  val prayerSettings = appRepository.prayerSettingsFlow.stateIn(
    scope = viewModelScope,
    initialValue = PrayerSettings(),
    started = SharingStarted.WhileSubscribed(5000)
  )

  private val _downloadedFiles = MutableStateFlow<List<DownloadedSuraFile>>(emptyList())
  val downloadedFiles = _downloadedFiles.asStateFlow()

  fun refreshDownloadedFiles() {
    viewModelScope.launch {
      val files = withContext(Dispatchers.IO) {
        val baseDir = File(context.getExternalFilesDir(null), "Qurany")
        if (!baseDir.exists()) return@withContext emptyList<DownloadedSuraFile>()
        val list = mutableListOf<DownloadedSuraFile>()
        baseDir.listFiles()?.forEach { reciterDir ->
          if (reciterDir.isDirectory) {
            val reciterDisplay = reciterDir.name.replace("_", " ")
            reciterDir.listFiles()?.filter { it.extension.equals("mp3", ignoreCase = true) }?.forEach { mp3 ->
              list.add(
                DownloadedSuraFile(
                  reciterName = reciterDisplay,
                  suraName = mp3.nameWithoutExtension.replace("_", " "),
                  filePath = mp3.absolutePath,
                  sizeMb = mp3.length() / (1024.0 * 1024.0)
                )
              )
            }
          }
        }
        list.sortedBy { it.reciterName }
      }
      _downloadedFiles.value = files
    }
  }

  fun deleteDownloadedFile(filePath: String) {
    viewModelScope.launch(Dispatchers.IO) {
      runCatching { File(filePath).delete() }
      refreshDownloadedFiles()
    }
  }

  fun selectCity(city: CityPreset) {
    val current = prayerSettings.value
    appRepository.updatePrayerSettings(
      current.copy(
        cityName = city.nameAr,
        latitude = city.latitude,
        longitude = city.longitude
      )
    )
  }

  fun selectMethod(method: CalculationMethod) {
    appRepository.updatePrayerSettings(prayerSettings.value.copy(method = method))
  }

  fun selectAdhanVoice(voice: AdhanVoice) {
    appRepository.updatePrayerSettings(prayerSettings.value.copy(adhanVoice = voice))
  }

  fun toggleAdhanNotifications(enabled: Boolean) {
    appRepository.updatePrayerSettings(prayerSettings.value.copy(adhanNotificationsEnabled = enabled))
  }

  @SuppressLint("MissingPermission")
  fun detectGpsLocation(onResult: (Boolean) -> Unit) {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    val loc = runCatching {
      lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        ?: lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
    }.getOrNull()

    if (loc != null) {
      val current = prayerSettings.value
      appRepository.updatePrayerSettings(
        current.copy(
          cityName = "موقعي الحالي (${String.format(java.util.Locale.US, "%.2f, %.2f", loc.latitude, loc.longitude)})",
          latitude = loc.latitude,
          longitude = loc.longitude
        )
      )
      onResult(true)
    } else {
      onResult(false)
    }
  }
}
