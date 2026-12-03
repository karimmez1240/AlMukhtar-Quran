package com.nedaluof.qurany.ui.features.rewards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nedaluof.data.repositories.app.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class RewardsViewModel @Inject constructor(
  private val appRepository: AppRepository
) : ViewModel() {

  val totalLettersListened = appRepository.totalLettersListenedFlow.stateIn(
    scope = viewModelScope,
    initialValue = 0L,
    started = SharingStarted.WhileSubscribed(5000)
  )

  val tasbihCount = appRepository.tasbihCountFlow.stateIn(
    scope = viewModelScope,
    initialValue = 0L,
    started = SharingStarted.WhileSubscribed(5000)
  )

  fun incrementTasbih() = appRepository.incrementTasbih()
  fun resetTasbih() = appRepository.resetTasbih()
}
