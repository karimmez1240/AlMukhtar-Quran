package com.nedaluof.data.repositories.app

import com.nedaluof.data.datasource.localsource.preferences.PreferencesKeys.LANGUAGE_KEY
import com.nedaluof.data.datasource.localsource.preferences.PreferencesKeys.LAST_POSITION_MS_KEY
import com.nedaluof.data.datasource.localsource.preferences.PreferencesKeys.LAST_RECITER_ID_KEY
import com.nedaluof.data.datasource.localsource.preferences.PreferencesKeys.LAST_RECITER_NAME_KEY
import com.nedaluof.data.datasource.localsource.preferences.PreferencesKeys.LAST_SURA_ID_KEY
import com.nedaluof.data.datasource.localsource.preferences.PreferencesKeys.LAST_SURA_NAME_KEY
import com.nedaluof.data.datasource.localsource.preferences.PreferencesKeys.NIGHT_MODE_KEY
import com.nedaluof.data.datasource.localsource.preferences.PreferencesKeys.TASBIH_COUNT_KEY
import com.nedaluof.data.datasource.localsource.preferences.PreferencesKeys.TOTAL_LETTERS_LISTENED_KEY
import com.nedaluof.data.datasource.localsource.preferences.PreferencesManager
import com.nedaluof.data.model.LastPlaybackState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepositoryImpl @Inject constructor(
  private val preferencesManager: PreferencesManager
) : AppRepository {

  private val isNightModeEnabledFlow = MutableStateFlow(false)
  private val _lastPlaybackStateFlow = MutableStateFlow(loadLastPlaybackFromPrefs())
  override val lastPlaybackStateFlow: Flow<LastPlaybackState?> = _lastPlaybackStateFlow.asStateFlow()

  private val _totalLettersListenedFlow = MutableStateFlow(
    preferencesManager.getFromPreferences(TOTAL_LETTERS_LISTENED_KEY, 0L) ?: 0L
  )
  override val totalLettersListenedFlow: Flow<Long> = _totalLettersListenedFlow.asStateFlow()

  private val _tasbihCountFlow = MutableStateFlow(
    preferencesManager.getFromPreferences(TASBIH_COUNT_KEY, 0L) ?: 0L
  )
  override val tasbihCountFlow: Flow<Long> = _tasbihCountFlow.asStateFlow()

  override fun isNightModeEnabled(): Flow<Boolean> {
    isNightModeEnabledFlow.value =
      preferencesManager.getFromPreferences(NIGHT_MODE_KEY, false) == true
    return isNightModeEnabledFlow
  }

  override fun isNightModeEnabledBlocking(): Boolean {
    return preferencesManager.getFromPreferences(NIGHT_MODE_KEY, false) == true
  }

  override fun isCurrentLanguageEnglish(): Boolean {
    return (preferencesManager.getFromPreferences<String>(LANGUAGE_KEY, "ar") ?: "ar") == "en"
  }

  override fun flipNightMode() {
    preferencesManager.addToPreferences(NIGHT_MODE_KEY, !isNightModeEnabledFlow.value)
    isNightModeEnabledFlow.value =
      preferencesManager.getFromPreferences(NIGHT_MODE_KEY, false) == true
  }

  override fun updateCurrentLanguage() {
    val newLocale = if (isCurrentLanguageEnglish()) "ar" else "en"
    preferencesManager.addToPreferences(LANGUAGE_KEY, newLocale)
  }

  override fun saveLastPlaybackState(state: LastPlaybackState) {
    preferencesManager.addToPreferences(LAST_RECITER_ID_KEY, state.reciterId)
    preferencesManager.addToPreferences(LAST_RECITER_NAME_KEY, state.reciterName)
    preferencesManager.addToPreferences(LAST_SURA_ID_KEY, state.suraId)
    preferencesManager.addToPreferences(LAST_SURA_NAME_KEY, state.suraName)
    preferencesManager.addToPreferences(LAST_POSITION_MS_KEY, state.positionMs)
    _lastPlaybackStateFlow.value = state
  }

  override fun getLastPlaybackState(): LastPlaybackState? = _lastPlaybackStateFlow.value

  override fun addLettersListened(letters: Long) {
    if (letters <= 0L) return
    val updated = _totalLettersListenedFlow.value + letters
    preferencesManager.addToPreferences(TOTAL_LETTERS_LISTENED_KEY, updated)
    _totalLettersListenedFlow.value = updated
  }

  override fun resetHasanaatCounter() {
    preferencesManager.addToPreferences(TOTAL_LETTERS_LISTENED_KEY, 0L)
    _totalLettersListenedFlow.value = 0L
  }

  override fun incrementTasbih() {
    val updated = _tasbihCountFlow.value + 1L
    preferencesManager.addToPreferences(TASBIH_COUNT_KEY, updated)
    _tasbihCountFlow.value = updated
  }

  override fun resetTasbih() {
    preferencesManager.addToPreferences(TASBIH_COUNT_KEY, 0L)
    _tasbihCountFlow.value = 0L
  }

  private fun loadLastPlaybackFromPrefs(): LastPlaybackState? {
    val reciterId = preferencesManager.getFromPreferences(LAST_RECITER_ID_KEY, -1) ?: -1
    val suraId = preferencesManager.getFromPreferences(LAST_SURA_ID_KEY, -1) ?: -1
    if (reciterId <= 0 || suraId <= 0) return null
    val reciterName = preferencesManager.getFromPreferences(LAST_RECITER_NAME_KEY, "") ?: ""
    val suraName = preferencesManager.getFromPreferences(LAST_SURA_NAME_KEY, "") ?: ""
    val positionMs = preferencesManager.getFromPreferences(LAST_POSITION_MS_KEY, 0L) ?: 0L
    return LastPlaybackState(reciterId, reciterName, suraId, suraName, positionMs)
  }
}
