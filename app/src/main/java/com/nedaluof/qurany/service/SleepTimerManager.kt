package com.nedaluof.qurany.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SleepTimerManager @Inject constructor() {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private var timerJob: Job? = null
  private var onTimerFinished: (() -> Unit)? = null

  private val _remainingSeconds = MutableStateFlow<Long?>(null)
  val remainingSeconds = _remainingSeconds.asStateFlow()

  fun setOnTimerFinishedListener(listener: () -> Unit) {
    onTimerFinished = listener
  }

  fun startTimer(minutes: Int) {
    timerJob?.cancel()
    if (minutes <= 0) {
      _remainingSeconds.value = null
      return
    }
    var remaining = minutes * 60L
    _remainingSeconds.value = remaining
    timerJob = scope.launch {
      while (remaining > 0) {
        delay(1000L)
        remaining--
        _remainingSeconds.value = remaining
      }
      _remainingSeconds.value = null
      onTimerFinished?.invoke()
    }
  }

  fun cancelTimer() {
    timerJob?.cancel()
    timerJob = null
    _remainingSeconds.value = null
  }
}
