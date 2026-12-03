package com.nedaluof.qurany.ui.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nedaluof.data.repositories.app.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
  private val appRepository: AppRepository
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

  fun dismissDedicationDialog() {
    _showDedicationDialog.value = false
  }

  fun changeDayNightMode() {
    appRepository.flipNightMode()
  }

  fun changeAppLanguage() {
    appRepository.updateCurrentLanguage()
    _isCurrentLanguageEnglish.value = appRepository.isCurrentLanguageEnglish()
  }
}
