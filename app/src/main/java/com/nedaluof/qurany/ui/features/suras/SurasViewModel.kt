package com.nedaluof.qurany.ui.features.suras

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nedaluof.data.model.LastPlaybackState
import com.nedaluof.data.model.ReciterModel
import com.nedaluof.data.model.SuraModel
import com.nedaluof.data.repositories.app.AppRepository
import com.nedaluof.data.repositories.reciters.RecitersRepository
import com.nedaluof.data.repositories.quran.QuranSyncRepository
import com.nedaluof.data.repositories.quran.SyncedAyah
import com.nedaluof.data.repositories.suras.SurasRepository
import com.nedaluof.qurany.service.SleepTimerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Created by nedaluof on 12/16/2020.
 */
@HiltViewModel
class SurasViewModel @Inject constructor(
  private val surasRepository: SurasRepository,
  private val recitersRepository: RecitersRepository,
  private val appRepository: AppRepository,
  private val sleepTimerManager: SleepTimerManager,
  private val quranSyncRepository: QuranSyncRepository
) : ViewModel() {

  private val _uiState = MutableStateFlow(SurasUiState())
  val uiState = _uiState.asStateFlow()

  private var reciter: ReciterModel? = null
  private val surasList = mutableListOf<SuraModel>()
  val currentPlayingSura = mutableStateOf<SuraModel?>(null)
  val allSuras: List<SuraModel> get() = surasList
  val sleepTimerRemainingSeconds = sleepTimerManager.remainingSeconds

  private val _syncedAyahs = MutableStateFlow<List<SyncedAyah>>(emptyList())
  val syncedAyahs = _syncedAyahs.asStateFlow()

  fun loadSyncedVerses(sura: SuraModel) {
    viewModelScope.launch {
      _syncedAyahs.value = quranSyncRepository.loadSyncedSurah(sura.id, sura.reciterName)
    }
  }
  val totalLettersListened = appRepository.totalLettersListenedFlow.stateIn(
    scope = viewModelScope,
    initialValue = 0L,
    started = SharingStarted.WhileSubscribed(5000)
  )

  fun addLettersListened(letters: Long) {
    appRepository.addLettersListened(letters)
  }

  fun loadReciterSuras(reciterId: Int) {
    viewModelScope.launch {
      recitersRepository.getReciterById(reciterId).collect { result ->
        result.onSuccess { reciterModel ->
          reciter = reciterModel
          with(surasList) {
            clear()
            addAll(surasRepository.loadReciterSuras(reciterModel))
          }
          _uiState.update {
            it.copy(
              reciterName = reciterModel.name,
              isReciterInFavorites = reciterModel.isInMyFavorites,
              suras = surasList.toList()
            )
          }
        }.onFailure { throwable ->
          _uiState.update {
            it.copy(errorMessage = throwable.message)
          }
        }
      }
    }
  }

  fun isSuraExistInLocalStorage(suraPath: String) = surasRepository.checkIfSuraExist(suraPath)

  fun getLastPlaybackState(): LastPlaybackState? = appRepository.getLastPlaybackState()

  fun savePlaybackProgress(sura: SuraModel, positionMs: Long) {
    val currentReciter = reciter ?: return
    appRepository.saveLastPlaybackState(
      LastPlaybackState(
        reciterId = currentReciter.id,
        reciterName = currentReciter.name,
        suraId = sura.id,
        suraName = sura.name,
        positionMs = positionMs.coerceAtLeast(0L)
      )
    )
  }

  fun startSleepTimer(minutes: Int) {
    sleepTimerManager.startTimer(minutes)
  }

  fun cancelSleepTimer() {
    sleepTimerManager.cancelTimer()
  }

  fun addOrDeleteFromFavorites() {
    reciter?.let { model ->
      viewModelScope.launch {
        recitersRepository.addOrRemoveReciterFromFavorites(model.id)
          .collect { result ->
            if (result.isSuccess) {
              reciter = reciter?.copy(isInMyFavorites = !model.isInMyFavorites)
            }
            _uiState.update {
              it.copy(
                errorMessage = result.exceptionOrNull()?.message,
                isReciterInFavorites = reciter?.isInMyFavorites == true,
                isAddedToFavorites = if (result.isSuccess) !model.isInMyFavorites else false,
                isDeletedFromFavorites = if (result.isSuccess) model.isInMyFavorites else false
              )
            }
            delay(2000)
            _uiState.update {
              it.copy(
                errorMessage = null,
                isAddedToFavorites = false,
                isDeletedFromFavorites = false
              )
            }
          }
      }
    }
  }

  fun onSearchTextChange(text: String) {
    _uiState.update {
      it.copy(
        searchQuery = text,
        suras = if (text.isNotEmpty() && text.isNotBlank()) {
          surasList.filter { sura ->
            sura.name.uppercase().contains(text.trim().uppercase())
          }
        } else surasList.toList()
      )
    }
  }

  fun toggleSearching() {
    _uiState.update {
      it.copy(
        isSearching = !it.isSearching,
        searchQuery = "",
        suras = surasList.toList()
      )
    }
  }
}
