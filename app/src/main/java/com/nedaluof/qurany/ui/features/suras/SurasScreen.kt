package com.nedaluof.qurany.ui.features.suras

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import com.nedaluof.data.model.ReciterModel
import com.nedaluof.data.model.SuraModel
import com.nedaluof.data.repositories.quran.SyncedAyah
import com.nedaluof.data.util.QuranLetterCounts
import com.nedaluof.qurany.R
import com.nedaluof.qurany.ui.common.tvFocusHighlight
import com.nedaluof.qurany.service.QuranyDownloadService
import com.nedaluof.qurany.ui.common.QuranySearchBar
import com.nedaluof.qurany.ui.common.QuranySnackBar
import com.nedaluof.qurany.ui.features.suras.components.SuraItem
import com.nedaluof.qurany.ui.features.suras.components.SurasTopBar
import com.nedaluof.qurany.ui.features.suras.components.rememberManagedMediaController
import com.nedaluof.qurany.ui.theme.QuranyTheme
import com.nedaluof.qurany.util.isInternetAvailable
import com.nedaluof.qurany.util.toast
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurasScreen(
  modifier: Modifier = Modifier,
  reciterId: Int,
  autoResume: Boolean = false,
  viewModel: SurasViewModel = hiltViewModel(),
  onBackPressed: () -> Unit
) {
  val context = LocalContext.current
  val suraToPlay by remember { viewModel.currentPlayingSura }
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val sleepTimerSeconds by viewModel.sleepTimerRemainingSeconds.collectAsStateWithLifecycle()
  val totalLetters by viewModel.totalLettersListened.collectAsStateWithLifecycle()
  val syncedAyahs by viewModel.syncedAyahs.collectAsStateWithLifecycle()
  val config = LocalConfiguration.current
  val isTvOrWide = remember(config.screenWidthDp) {
    val uiMode = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    uiMode?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION || config.screenWidthDp >= 720
  }
  var pendingLetters by remember { mutableDoubleStateOf(0.0) }
  val mediaController by rememberManagedMediaController()

  var hasAutoResumed by remember { mutableStateOf(false) }
  var pendingSeekPositionMs by remember { mutableLongStateOf(0L) }
  var isPlaying by remember { mutableStateOf(false) }
  var currentPositionMs by remember { mutableLongStateOf(0L) }
  var totalDurationMs by remember { mutableLongStateOf(0L) }
  var showSleepTimerDialog by remember { mutableStateOf(false) }
  val playPauseFocusRequester = remember { FocusRequester() }

  LaunchedEffect(Unit) {
    viewModel.loadReciterSuras(reciterId)
  }

  LaunchedEffect(uiState.suras, autoResume) {
    if (autoResume && !hasAutoResumed && uiState.suras.isNotEmpty()) {
      hasAutoResumed = true
      val lastState = viewModel.getLastPlaybackState()
      if (lastState != null && lastState.reciterId == reciterId) {
        val targetSura = uiState.suras.firstOrNull { it.id == lastState.suraId }
        if (targetSura != null) {
          pendingSeekPositionMs = lastState.positionMs
          viewModel.currentPlayingSura.value = targetSura
        }
      }
    }
  }

  DisposableEffect(mediaController) {
    val controller = mediaController
    val listener = object : Player.Listener {
      override fun onIsPlayingChanged(playing: Boolean) {
        isPlaying = playing
        val currentSura = viewModel.currentPlayingSura.value
        if (!playing && currentSura != null && controller != null) {
          viewModel.savePlaybackProgress(currentSura, controller.currentPosition)
        }
      }

      override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        val mediaId = mediaItem?.mediaId?.toIntOrNull() ?: return
        val matched = viewModel.allSuras.firstOrNull { it.id == mediaId } ?: return
        viewModel.currentPlayingSura.value = matched
        viewModel.savePlaybackProgress(matched, controller?.currentPosition ?: 0L)
      }

      override fun onPlaybackStateChanged(playbackState: Int) {
        if (controller != null) {
          totalDurationMs = controller.duration.coerceAtLeast(0L)
          currentPositionMs = controller.currentPosition.coerceAtLeast(0L)
        }
        if (playbackState == Player.STATE_ENDED) {
          val currentSura = viewModel.currentPlayingSura.value
          if (currentSura != null) {
            viewModel.savePlaybackProgress(currentSura, 0L)
          }
          viewModel.currentPlayingSura.value = null
        }
      }
    }
    controller?.addListener(listener)
    onDispose {
      val currentSura = viewModel.currentPlayingSura.value
      if (currentSura != null && controller != null) {
        viewModel.savePlaybackProgress(currentSura, controller.currentPosition)
      }
      controller?.removeListener(listener)
    }
  }

  LaunchedEffect(isPlaying, suraToPlay, mediaController) {
    var tickCount = 0
    while (mediaController != null && suraToPlay != null) {
      val pos = mediaController?.currentPosition?.coerceAtLeast(0L) ?: 0L
      val dur = mediaController?.duration?.coerceAtLeast(0L) ?: 0L
      currentPositionMs = pos
      totalDurationMs = dur
      isPlaying = mediaController?.isPlaying == true
      tickCount++
      if (isPlaying && dur > 0L) {
        val currentSura = suraToPlay
        if (currentSura != null) {
          val suraLetters = QuranLetterCounts.getLettersForSura(currentSura.id)
          val lettersPerSecond = suraLetters.toDouble() / (dur.toDouble() / 1000.0)
          pendingLetters += lettersPerSecond
          if (pendingLetters >= 1.0) {
            val whole = pendingLetters.toLong()
            pendingLetters -= whole.toDouble()
            viewModel.addLettersListened(whole)
          }
          if (tickCount % 5 == 0) {
            viewModel.savePlaybackProgress(currentSura, pos)
          }
        }
      }
      delay(1000L)
    }
  }

  LaunchedEffect(suraToPlay, mediaController) {
    val controller = mediaController ?: return@LaunchedEffect
    val sura = suraToPlay
    if (sura == null) {
      if (controller.isPlaying || controller.isLoading) {
        controller.stop()
      }
      return@LaunchedEffect
    }

    if (controller.currentMediaItem?.mediaId == "${sura.id}" &&
      (controller.isPlaying || controller.playbackState == Player.STATE_READY || controller.playbackState == Player.STATE_BUFFERING)
    ) {
      return@LaunchedEffect
    }

    val isLocal = viewModel.isSuraExistInLocalStorage(sura.suraSubPath)
    if (!isLocal && !context.isInternetAvailable()) {
      context.toast(R.string.alert_no_internet_message)
      return@LaunchedEffect
    }

    val playlistSuras = viewModel.allSuras.ifEmpty { listOf(sura) }
    val mediaItems = playlistSuras.map { item ->
      val itemIsLocal = viewModel.isSuraExistInLocalStorage(item.suraSubPath)
      val uri = if (itemIsLocal) item.suraLocalPath.toUri() else item.suraUrl.toUri()
      MediaItem.Builder()
        .setMediaId("${item.id}")
        .setUri(uri)
        .setMediaMetadata(
          MediaMetadata.Builder()
            .setTitle(item.name)
            .setArtist(item.reciterName)
            .setDisplayTitle(item.playerTitle)
            .build()
        )
        .build()
    }
    val startIndex = playlistSuras.indexOfFirst { it.id == sura.id }.coerceAtLeast(0)
    val startPosition = pendingSeekPositionMs
    pendingSeekPositionMs = 0L

    controller.setMediaItems(mediaItems, startIndex, startPosition)
    controller.prepare()
    controller.play()

    viewModel.loadSyncedVerses(sura)
    viewModel.savePlaybackProgress(sura, startPosition)
    context.toast(
      if (isLocal) R.string.alert_sura_playing_locally_message else R.string.alert_sura_playing_online_message
    )
  }

  val lazyListState = rememberLazyListState()
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

  val playerSheet: @Composable () -> Unit = {
      AnimatedVisibility(
        visible = suraToPlay != null,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it })
      ) {
        suraToPlay?.let { sura ->
          ComposePlayerSheet(
            title = sura.playerTitle,
            playPauseFocusRequester = playPauseFocusRequester,
            isPlaying = isPlaying,
            currentPositionMs = currentPositionMs,
            totalDurationMs = totalDurationMs,
            sleepTimerSeconds = sleepTimerSeconds,
            totalHasanaat = totalLetters * 10L,
            onSeekTo = { newPos ->
              currentPositionMs = newPos
              mediaController?.seekTo(newPos)
            },
            onPlayPause = {
              mediaController?.let {
                if (it.isPlaying) it.pause() else it.play()
              }
            },
            onNext = {
              if (mediaController?.hasNextMediaItem() == true) {
                mediaController?.seekToNextMediaItem()
              }
            },
            onPrevious = {
              if (mediaController?.hasPreviousMediaItem() == true) {
                mediaController?.seekToPreviousMediaItem()
              }
            },
            onForward10 = { mediaController?.seekForward() },
            onRewind10 = { mediaController?.seekBack() },
            onSleepTimerClick = { showSleepTimerDialog = true },
            onClose = {
              viewModel.savePlaybackProgress(sura, mediaController?.currentPosition ?: 0L)
              mediaController?.stop()
              viewModel.currentPlayingSura.value = null
            }
          )
        }
      }
  }

  Scaffold(
    modifier = modifier
      .nestedScroll(scrollBehavior.nestedScrollConnection)
      .onPreviewKeyEvent { keyEvent ->
        if (keyEvent.type == KeyEventType.KeyDown && mediaController != null) {
          when (keyEvent.key) {
            Key.MediaPlayPause -> {
              mediaController?.let { if (it.isPlaying) it.pause() else it.play() }
              true
            }
            Key.MediaPlay -> {
              mediaController?.play()
              true
            }
            Key.MediaPause -> {
              mediaController?.pause()
              true
            }
            Key.MediaStop -> {
              mediaController?.stop()
              viewModel.currentPlayingSura.value = null
              true
            }
            Key.MediaNext, Key.ChannelUp -> {
              if (mediaController?.hasNextMediaItem() == true) mediaController?.seekToNextMediaItem()
              true
            }
            Key.MediaPrevious, Key.ChannelDown -> {
              if (mediaController?.hasPreviousMediaItem() == true) mediaController?.seekToPreviousMediaItem()
              true
            }
            Key.MediaFastForward, Key.MediaStepForward, Key.MediaSkipForward -> {
              mediaController?.seekForward()
              true
            }
            Key.MediaRewind, Key.MediaStepBackward, Key.MediaSkipBackward -> {
              mediaController?.seekBack()
              true
            }
            else -> false
          }
        } else false
      },
    topBar = {
      SurasTopBar(
        reciterName = uiState.reciterName,
        isInFavorites = uiState.isReciterInFavorites,
        isSearching = uiState.isSearching,
        scrollBehavior = scrollBehavior,
        onCloseClicked = onBackPressed,
        onFavoriteClicked = viewModel::addOrDeleteFromFavorites,
        onSearchClickedClick = viewModel::toggleSearching
      )
    },
    bottomBar = {
      // على التلفاز يوضع المشغّل داخل اللوحة اليمنى ليمكن الوصول إليه بالأسهم
      if (!isTvOrWide) playerSheet()
    }
  ) { paddingValues ->
    if (isTvOrWide) {
      Row(
        modifier = Modifier
          .padding(paddingValues)
          .fillMaxSize()
      ) {
        Column(
          modifier = Modifier
            .weight(0.40f)
            .fillMaxSize()
        ) {
          if (uiState.isSearching) {
            QuranySearchBar(
              modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
              searchQuery = uiState.searchQuery,
              onTextChange = viewModel::onSearchTextChange,
              placeHolder = stringResource(id = R.string.reciter_suras_search_hint_label)
            )
          }
          if (uiState.suras.isEmpty() && uiState.isSearching) {
            Text(
              modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
              text = stringResource(id = R.string.no_suras_match_search_query_message),
              textAlign = TextAlign.Center
            )
          }
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = lazyListState,
            contentPadding = PaddingValues(top = 8.dp, bottom = 12.dp)
          ) {
            items(count = uiState.suras.size, key = { uiState.suras[it].id }) { index ->
              val item = uiState.suras[index]
              SuraItem(
                sura = item,
                onPlayClicked = {
                  pendingSeekPositionMs = 0L
                  viewModel.currentPlayingSura.value = item
                },
                onDownloadClicked = {
                  with(context) {
                    startService(QuranyDownloadService.getIntent(this, item))
                  }
                }
              )
            }
          }
        }
        Column(
          modifier = Modifier
            .weight(0.60f)
            .fillMaxSize()
        ) {
          TvSyncedVersesPane(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
            suraName = suraToPlay?.name,
            reciterName = suraToPlay?.reciterName ?: uiState.reciterName,
            ayahs = syncedAyahs,
            currentPositionMs = currentPositionMs,
            totalDurationMs = totalDurationMs
          )
          playerSheet()
        }
      }
    } else {
      Column(
        Modifier
          .padding(paddingValues)
          .fillMaxSize()
      ) {
        if (uiState.isSearching) {
          QuranySearchBar(
            modifier = Modifier
              .fillMaxWidth()
              .padding(8.dp),
            searchQuery = uiState.searchQuery,
            onTextChange = viewModel::onSearchTextChange,
            placeHolder = stringResource(id = R.string.reciter_suras_search_hint_label)
          )
        }
        if (uiState.suras.isNotEmpty()) {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = lazyListState,
            contentPadding = PaddingValues(top = 8.dp, bottom = 12.dp)
          ) {
            items(count = uiState.suras.size, key = { uiState.suras[it].id }) { index ->
              val item = uiState.suras[index]
              SuraItem(
                sura = item,
                onPlayClicked = {
                  pendingSeekPositionMs = 0L
                  viewModel.currentPlayingSura.value = item
                },
                onDownloadClicked = {
                  with(context) {
                    startService(QuranyDownloadService.getIntent(this, item))
                  }
                }
              )
            }
          }
        } else if (uiState.isSearching) {
          Box(modifier = Modifier.fillMaxSize()) {
            Text(
              modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 18.dp),
              text = stringResource(id = R.string.no_suras_match_search_query_message),
              textAlign = TextAlign.Center
            )
          }
        }
      }
    }
  }

  if (showSleepTimerDialog) {
    SleepTimerDialog(
      hasActiveTimer = sleepTimerSeconds != null,
      onSelectMinutes = { mins ->
        viewModel.startSleepTimer(mins)
        showSleepTimerDialog = false
        context.toast(context.getString(R.string.sleep_timer_set_toast, mins))
      },
      onCancelTimer = {
        viewModel.cancelSleepTimer()
        showSleepTimerDialog = false
        context.toast(R.string.sleep_timer_cancelled_toast)
      },
      onDismiss = { showSleepTimerDialog = false }
    )
  }

  uiState.errorMessage?.let { message ->
    QuranySnackBar(
      message = message,
      offsetYValue = 100,
      shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
    )
  }

  if (uiState.isDeletedFromFavorites == true || uiState.isAddedToFavorites == true) {
    val isDeleted = uiState.isDeletedFromFavorites == true
    QuranySnackBar(
      message = stringResource(id = if (isDeleted) R.string.alert_process_success_label else R.string.alert_add_to_favorites_success_label)
    )
  }
}

@Composable
private fun ComposePlayerSheet(
  title: String,
  playPauseFocusRequester: FocusRequester = remember { FocusRequester() },
  isPlaying: Boolean,
  currentPositionMs: Long,
  totalDurationMs: Long,
  sleepTimerSeconds: Long?,
  totalHasanaat: Long = 0L,
  onSeekTo: (Long) -> Unit,
  onPlayPause: () -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onForward10: () -> Unit,
  onRewind10: () -> Unit,
  onSleepTimerClick: () -> Unit,
  onClose: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    shadowElevation = 12.dp,
    tonalElevation = 4.dp,
    color = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        Text(
          text = NumberFormat.getInstance(Locale.US).format(totalHasanaat),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.secondary,
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        IconButton(modifier = Modifier.tvFocusHighlight(CircleShape), onClick = onSleepTimerClick) {
          Icon(
            imageVector = Icons.Rounded.Bedtime,
            contentDescription = stringResource(id = R.string.sleep_timer_title),
            tint = if (sleepTimerSeconds != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        if (sleepTimerSeconds != null) {
          Text(
            text = formatDuration(sleepTimerSeconds * 1000L),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 4.dp)
          )
        }
        IconButton(modifier = Modifier.tvFocusHighlight(CircleShape), onClick = onClose) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = stringResource(id = R.string.cancel_label)
          )
        }
      }

      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val safeDuration = totalDurationMs.coerceAtLeast(1L)
        val sliderValue = (currentPositionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)

        Column(modifier = Modifier.fillMaxWidth()) {
          Slider(
            value = sliderValue,
            onValueChange = { fraction ->
              onSeekTo((fraction * safeDuration).toLong())
            },
            colors = SliderDefaults.colors(
              thumbColor = MaterialTheme.colorScheme.primary,
              activeTrackColor = MaterialTheme.colorScheme.primary,
              inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
            )
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = formatDuration(currentPositionMs),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              text = formatDuration(totalDurationMs),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(modifier = Modifier.tvFocusHighlight(CircleShape), onClick = onPrevious) {
            Icon(
              imageVector = Icons.Rounded.SkipPrevious,
              contentDescription = stringResource(id = R.string.controller_prev),
              modifier = Modifier.size(30.dp)
            )
          }
          IconButton(modifier = Modifier.tvFocusHighlight(CircleShape), onClick = onRewind10) {
            Icon(
              imageVector = Icons.Rounded.Replay10,
              contentDescription = stringResource(id = R.string.controller_rew),
              modifier = Modifier.size(28.dp)
            )
          }
          Box(
            modifier = Modifier
              .size(50.dp)
              .tvFocusHighlight(CircleShape)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary)
              .focusRequester(playPauseFocusRequester)
              .clickable(role = Role.Button, onClick = onPlayPause),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = stringResource(id = if (isPlaying) R.string.controller_pause else R.string.controller_play),
              tint = Color.White,
              modifier = Modifier.size(30.dp)
            )
          }
          IconButton(modifier = Modifier.tvFocusHighlight(CircleShape), onClick = onForward10) {
            Icon(
              imageVector = Icons.Rounded.Forward10,
              contentDescription = stringResource(id = R.string.controller_ffwd),
              modifier = Modifier.size(28.dp)
            )
          }
          IconButton(modifier = Modifier.tvFocusHighlight(CircleShape), onClick = onNext) {
            Icon(
              imageVector = Icons.Rounded.SkipNext,
              contentDescription = stringResource(id = R.string.controller_next),
              modifier = Modifier.size(30.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SleepTimerDialog(
  hasActiveTimer: Boolean,
  onSelectMinutes: (Int) -> Unit,
  onCancelTimer: () -> Unit,
  onDismiss: () -> Unit
) {
  val options = listOf(15, 30, 45, 60)
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = stringResource(id = R.string.sleep_timer_title),
        fontWeight = FontWeight.Bold
      )
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        options.forEach { mins ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .tvFocusHighlight(RoundedCornerShape(8.dp))
              .clip(RoundedCornerShape(8.dp))
              .clickable { onSelectMinutes(mins) }
              .padding(vertical = 12.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Rounded.Bedtime,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = stringResource(id = R.string.sleep_timer_minutes, mins),
              style = MaterialTheme.typography.bodyLarge
            )
          }
        }
      }
    },
    confirmButton = {
      if (hasActiveTimer) {
        TextButton(onClick = onCancelTimer) {
          Text(
            text = stringResource(id = R.string.sleep_timer_cancel),
            color = MaterialTheme.colorScheme.error
          )
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(text = stringResource(id = R.string.cancel_label))
      }
    }
  )
}

private fun formatDuration(ms: Long): String {
  val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
  val hours = totalSeconds / 3600L
  val minutes = (totalSeconds % 3600L) / 60L
  val seconds = totalSeconds % 60L
  return if (hours > 0) {
    String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
  } else {
    String.format(Locale.US, "%02d:%02d", minutes, seconds)
  }
}


@Composable
private fun TvSyncedVersesPane(
  modifier: Modifier = Modifier,
  suraName: String?,
  reciterName: String,
  ayahs: List<SyncedAyah>,
  currentPositionMs: Long,
  totalDurationMs: Long
) {
  val versesListState = rememberLazyListState()
  val activeAyahIndex = remember(ayahs, currentPositionMs, totalDurationMs) {
    if (ayahs.isEmpty()) -1
    else {
      val exactIdx = ayahs.indexOfFirst { ayah ->
        ayah.startMs != null && ayah.endMs != null &&
          currentPositionMs >= ayah.startMs!! && currentPositionMs <= ayah.endMs!!
      }
      if (exactIdx >= 0) exactIdx
      else if (totalDurationMs > 0L) {
        val ratio = (currentPositionMs.toDouble() / totalDurationMs.toDouble()).coerceIn(0.0, 0.999)
        (ratio * ayahs.size).toInt().coerceIn(0, ayahs.lastIndex)
      } else 0
    }
  }

  LaunchedEffect(activeAyahIndex) {
    if (activeAyahIndex in ayahs.indices) {
      versesListState.animateScrollToItem(activeAyahIndex)
    }
  }

  Surface(
    modifier = modifier.padding(12.dp),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
  ) {
    if (suraName == null || ayahs.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
          Text(
            text = reciterName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = if (suraName == null) "اختر سورة من القائمة لبدء التلاوة وعرض الآيات" else "جاري تحميل آيات سورة $suraName...",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
          )
        }
      }
    } else {
      Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
          text = "سورة $suraName",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.secondary,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
          state = versesListState,
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(count = ayahs.size, key = { ayahs[it].numberInSurah }) { idx ->
            val ayah = ayahs[idx]
            val isActive = idx == activeAyahIndex
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (isActive) MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f) else Color.Transparent,
              border = if (isActive) BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary) else null,
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = "${ayah.text} ﴿${ayah.numberInSurah}﴾",
                fontSize = 24.sp,
                lineHeight = 40.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Right,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Preview
@Composable
fun SurasListPreview() {
  QuranyTheme {
    Scaffold { padding ->
      LazyColumn(modifier = Modifier.padding(padding)) {
        items(3) { idx ->
          SuraItem(sura = SuraModel().apply {
            id = idx + 1
            name = "الفاتحة"
            rewaya = ReciterModel.mockList()[0].rewaya
          })
        }
      }
    }
  }
}
