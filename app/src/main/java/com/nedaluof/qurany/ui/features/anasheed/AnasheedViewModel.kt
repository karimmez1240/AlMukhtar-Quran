package com.nedaluof.qurany.ui.features.anasheed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nedaluof.data.model.NasheedTrack
import com.nedaluof.data.repositories.app.AppRepository
import com.nedaluof.data.repositories.nasheed.NasheedRepository
import com.nedaluof.qurany.BuildConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AnasheedUiState(
  val tracks: List<NasheedTrack> = emptyList(),
  val isLoading: Boolean = false,
  val errorMessage: String? = null,
  val searchQuery: String = "",
  val selectedLanguage: String = "",
  val tagQuery: String = "",
  val showFavoritesOnly: Boolean = false,
  val isGridView: Boolean = false
)

@HiltViewModel
class AnasheedViewModel @Inject constructor(
  private val nasheedRepository: NasheedRepository,
  private val appRepository: AppRepository
) : ViewModel() {

  private val _uiState = MutableStateFlow(AnasheedUiState(isLoading = true))
  val uiState = _uiState.asStateFlow()

  val favoriteIds = appRepository.favoriteNasheedIdsFlow.stateIn(
    scope = viewModelScope,
    initialValue = emptySet(),
    started = SharingStarted.WhileSubscribed(5000)
  )

  private val _currentTrack = MutableStateFlow<NasheedTrack?>(null)
  val currentTrack = _currentTrack.asStateFlow()

  init {
    loadTracks()
  }

  fun loadTracks() {
    val state = _uiState.value
    _uiState.update { it.copy(isLoading = true, errorMessage = null) }
    viewModelScope.launch {
      nasheedRepository.fetchTracks(
        query = state.searchQuery,
        language = state.selectedLanguage,
        tag = state.tagQuery,
        apiKey = BuildConfig.NASHEED_API_KEY
      ).onSuccess { list ->
        _uiState.update { it.copy(tracks = list, isLoading = false, errorMessage = null) }
      }.onFailure { err ->
        _uiState.update {
          it.copy(
            isLoading = false,
            errorMessage = err.message ?: "تعذر الاتصال بخادم الأناشيد. تحقق من اتصالك بالإنترنت."
          )
        }
      }
    }
  }

  fun onSearchQueryChange(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun onTagQueryChange(tag: String) {
    _uiState.update { it.copy(tagQuery = tag) }
  }

  fun onLanguageSelected(lang: String) {
    _uiState.update { it.copy(selectedLanguage = lang) }
    loadTracks()
  }

  fun toggleFavoritesFilter() {
    _uiState.update { it.copy(showFavoritesOnly = !it.showFavoritesOnly) }
  }

  fun toggleGridView() {
    _uiState.update { it.copy(isGridView = !it.isGridView) }
  }

  fun toggleFavorite(trackId: String) {
    appRepository.toggleFavoriteNasheed(trackId)
  }

  fun selectTrack(track: NasheedTrack?) {
    _currentTrack.value = track
  }
}
