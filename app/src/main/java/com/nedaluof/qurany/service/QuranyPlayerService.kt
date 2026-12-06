@file:UnstableApi

package com.nedaluof.qurany.service

import android.content.Intent
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.nedaluof.data.util.catchOn
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Created by nedaluof on 12/27/2020.
 * Updated by nedaluof on 6/13/2024.
 */
@AndroidEntryPoint
class QuranyPlayerService : MediaSessionService() {

  @Inject
  lateinit var sleepTimerManager: SleepTimerManager

  private var mediaSession: MediaSession? = null

  override fun onCreate() {
    super.onCreate()
    catchOn({
      val audioAttributes = AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA)
        .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
        .build()

      val player = ExoPlayer.Builder(this)
        .setAudioAttributes(audioAttributes, true)
        // أيقونات الواجهة 10 ثوانٍ، بينما القيم الافتراضية 5 للخلف و15 للأمام
        .setSeekBackIncrementMs(10_000L)
        .setSeekForwardIncrementMs(10_000L)
        .setHandleAudioBecomingNoisy(true)
        .setWakeMode(C.WAKE_MODE_NETWORK)
        .build()

      mediaSession = MediaSession.Builder(this, player)
        .setShowPlayButtonIfPlaybackIsSuppressed(false)
        .build()

      sleepTimerManager.setOnTimerFinishedListener {
        mediaSession?.player?.pause()
      }
    })
  }

  override fun onTaskRemoved(rootIntent: Intent?) {
    val player = mediaSession?.player
    player?.let {
      if (!player.playWhenReady || player.mediaItemCount == 0 || player.playbackState == Player.STATE_ENDED) {
        stopSelf()
      }
    }
  }

  override fun onGetSession(controllerInfo: MediaSession.ControllerInfo) = mediaSession

  override fun onDestroy() {
    mediaSession?.run {
      player.release()
      release()
      mediaSession = null
    }
    super.onDestroy()
  }
}
