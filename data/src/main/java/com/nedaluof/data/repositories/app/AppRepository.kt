package com.nedaluof.data.repositories.app

import com.nedaluof.data.model.LastPlaybackState
import com.nedaluof.data.model.PrayerSettings
import kotlinx.coroutines.flow.Flow

interface AppRepository {
  fun isNightModeEnabled(): Flow<Boolean>
  fun isNightModeEnabledBlocking(): Boolean
  fun isCurrentLanguageEnglish(): Boolean
  fun flipNightMode()
  fun updateCurrentLanguage()
  val lastPlaybackStateFlow: Flow<LastPlaybackState?>
  fun saveLastPlaybackState(state: LastPlaybackState)
  fun getLastPlaybackState(): LastPlaybackState?
  val totalLettersListenedFlow: Flow<Long>
  fun addLettersListened(letters: Long)
  fun resetHasanaatCounter()
  val tasbihCountFlow: Flow<Long>
  fun incrementTasbih()
  fun resetTasbih()
  val prayerSettingsFlow: Flow<PrayerSettings>
  fun updatePrayerSettings(settings: PrayerSettings)
  fun getLastMushafSuraId(): Int
  fun saveLastMushafSuraId(suraId: Int)
  val favoriteNasheedIdsFlow: Flow<Set<String>>
  fun toggleFavoriteNasheed(id: String)
}
