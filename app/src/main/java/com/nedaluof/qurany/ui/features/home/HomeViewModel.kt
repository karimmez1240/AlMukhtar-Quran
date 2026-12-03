package com.nedaluof.qurany.ui.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nedaluof.data.repositories.app.AppRepository
import com.nedaluof.qurany.BuildConfig
import com.nedaluof.qurany.util.AppUpdateChecker
import com.nedaluof.qurany.util.AppUpdateInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
  private val appRepository: AppRepository,
  private val appUpdateChecker: AppUpdateChecker
) : ViewModel() {

  private val _isCurrentLanguageEnglish = MutableStateFlow(appRepository.isCurrentLanguageEnglish())
  val isCurrentLanguageEnglish = _isCurrentLanguageEnglish.asStateFlow()

  val isNightModeEnabled = appRepository.isNightModeEnabled()
    .stateIn(
      scope = viewModelScope,
      initialValue = appRepository.isNightModeEnabledBlocking(),
      started = SharingStarted.WhileSubscribed(5000)
    )

  val lastPlaybackState = appRepository.lastPlaybackStateFlow
    .stateIn(
      scope = viewModelScope,
      initialValue = appRepository.getLastPlaybackState(),
      started = SharingStarted.WhileSubscribed(5000)
    )

  private val _showDedicationDialog = MutableStateFlow(true)
  val showDedicationDialog = _showDedicationDialog.asStateFlow()

  private val _availableUpdate = MutableStateFlow<AppUpdateInfo?>(null)
  val availableUpdate = _availableUpdate.asStateFlow()

  init {
    viewModelScope.launch {
      _availableUpdate.value = appUpdateChecker.checkForUpdate(BuildConfig.VERSION_NAME)
    }
  }

  fun dismissDedicationDialog() {
    _showDedicationDialog.value = false
  }

  val totalLettersListened = appRepository.totalLettersListenedFlow
    .stateIn(
      scope = viewModelScope,
      initialValue = 0L,
      started = SharingStarted.WhileSubscribed(5000)
    )

  fun resetHasanaatCounter() {
    appRepository.resetHasanaatCounter()
  }

  fun addTestLetters(letters: Long) {
    appRepository.addLettersListened(letters)
  }

  fun resetAllCounters() {
    appRepository.resetHasanaatCounter()
    appRepository.resetTasbih()
  }

  fun checkUpdatesManually(onNoUpdate: () -> Unit) {
    viewModelScope.launch {
      val update = appUpdateChecker.checkForUpdate(BuildConfig.VERSION_NAME)
      if (update != null) {
        _availableUpdate.value = update
      } else {
        onNoUpdate()
      }
    }
  }

  fun dismissUpdateDialog() {
    _availableUpdate.value = null
  }

  fun changeDayNightMode() {
    appRepository.flipNightMode()
  }

  fun changeAppLanguage() {
    appRepository.updateCurrentLanguage()
    _isCurrentLanguageEnglish.value = appRepository.isCurrentLanguageEnglish()
  }
}
