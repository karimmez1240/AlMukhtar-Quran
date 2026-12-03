package com.nedaluof.data.repositories.app

import com.nedaluof.data.model.LastPlaybackState
import kotlinx.coroutines.flow.Flow

/**
 * Created by NedaluOf on 12/9/2022.
 */
interface AppRepository {
  fun isNightModeEnabled(): Flow<Boolean>
  fun isNightModeEnabledBlocking(): Boolean
  fun isCurrentLanguageEnglish(): Boolean
  fun flipNightMode()
  fun updateCurrentLanguage()
  val lastPlaybackStateFlow: Flow<LastPlaybackState?>
  fun saveLastPlaybackState(state: LastPlaybackState)
  fun getLastPlaybackState(): LastPlaybackState?
}
