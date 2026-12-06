package com.nedaluof.qurany.ui.features.anasheed

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import com.nedaluof.data.model.NasheedTrack
import com.nedaluof.qurany.ui.common.QuranySearchBar
import com.nedaluof.qurany.ui.common.tvFocusHighlight
import com.nedaluof.qurany.ui.features.suras.components.rememberManagedMediaController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.net.URL
import java.util.Locale

@Composable
fun AnasheedScreen(
  modifier: Modifier = Modifier,
  viewModel: AnasheedViewModel = hiltViewModel()
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
  val currentTrack by viewModel.currentTrack.collectAsStateWithLifecycle()
  val mediaController by rememberManagedMediaController()

  var isPlaying by remember { mutableStateOf(false) }
  var currentPositionMs by remember { mutableLongStateOf(0L) }
  var totalDurationMs by remember { mutableLongStateOf(0L) }
  var volume by remember { mutableFloatStateOf(1f) }
  var showFullPlayer by remember { mutableStateOf(false) }

  val visibleTracks = remember(uiState.tracks, uiState.showFavoritesOnly, favoriteIds) {
    if (uiState.showFavoritesOnly) {
      uiState.tracks.filter { favoriteIds.contains(it.id) }
    } else {
      uiState.tracks
    }
  }

  DisposableEffect(mediaController) {
    val controller = mediaController
    val listener = object : Player.Listener {
      override fun onIsPlayingChanged(playing: Boolean) {
        isPlaying = playing
      }

      override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        val id = mediaItem?.mediaId ?: return
        val matched = visibleTracks.firstOrNull { it.id == id } ?: uiState.tracks.firstOrNull { it.id == id }
        if (matched != null) {
          viewModel.selectTrack(matched)
        }
      }

      override fun onPlaybackStateChanged(playbackState: Int) {
        if (controller != null) {
          currentPositionMs = controller.currentPosition.coerceAtLeast(0L)
          totalDurationMs = controller.duration.coerceAtLeast(0L)
        }
      }
    }
    controller?.addListener(listener)
    onDispose { controller?.removeListener(listener) }
  }

  LaunchedEffect(isPlaying, currentTrack, mediaController) {
    while (mediaController != null && currentTrack != null) {
      currentPositionMs = mediaController?.currentPosition?.coerceAtLeast(0L) ?: 0L
      totalDurationMs = mediaController?.duration?.coerceAtLeast(0L) ?: 0L
      isPlaying = mediaController?.isPlaying == true
      delay(1000L)
    }
  }

  fun playTrackFromList(track: NasheedTrack, openPlayerScreen: Boolean) {
    val controller = mediaController ?: return
    if (controller.currentMediaItem?.mediaId == track.id) {
      if (controller.isPlaying) controller.pause() else controller.play()
      if (openPlayerScreen) showFullPlayer = true
      return
    }
    val list = visibleTracks.ifEmpty { listOf(track) }
    val mediaItems = list.map { item ->
      MediaItem.Builder()
        .setMediaId(item.id)
        .setUri(item.audioUrl.toUri())
        .setMediaMetadata(
          MediaMetadata.Builder()
            .setTitle(item.title)
            .setArtist(item.artist ?: "أناشيد إسلامية")
            .build()
        )
        .build()
    }
    val startIdx = list.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
    controller.setMediaItems(mediaItems, startIdx, 0L)
    controller.volume = volume
    controller.prepare()
    controller.play()
    viewModel.selectTrack(track)
    if (openPlayerScreen) showFullPlayer = true
  }

  if (showFullPlayer && currentTrack != null) {
    BackHandler { showFullPlayer = false }
    AnasheedPlayerView(
      track = currentTrack!!,
      isPlaying = isPlaying,
      currentPositionMs = currentPositionMs,
      totalDurationMs = totalDurationMs,
      volume = volume,
      isFavorite = favoriteIds.contains(currentTrack!!.id),
      onBack = { showFullPlayer = false },
      onToggleFavorite = { viewModel.toggleFavorite(currentTrack!!.id) },
      onPlayPause = {
        mediaController?.let { if (it.isPlaying) it.pause() else it.play() }
      },
      onNext = {
        if (mediaController?.hasNextMediaItem() == true) mediaController?.seekToNextMediaItem()
      },
      onPrevious = {
        if (mediaController?.hasPreviousMediaItem() == true) mediaController?.seekToPreviousMediaItem()
      },
      onSeekTo = { pos ->
        currentPositionMs = pos
        mediaController?.seekTo(pos)
      },
      onVolumeChange = { v ->
        volume = v
        mediaController?.volume = v
      }
    )
    return
  }

  Column(modifier = modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      QuranySearchBar(
        modifier = Modifier.weight(1f),
        searchQuery = uiState.searchQuery,
        onTextChange = viewModel::onSearchQueryChange,
        placeHolder = "ابحث بالعنوان أو المنشد...",
        onSearch = { viewModel.loadTracks() }
      )
      Spacer(modifier = Modifier.width(6.dp))
      IconButton(
        onClick = { viewModel.loadTracks() },
        modifier = Modifier
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primary)
          .tvFocusHighlight(CircleShape)
      ) {
        Icon(Icons.Rounded.Search, contentDescription = "بحث", tint = Color.White)
      }
      Spacer(modifier = Modifier.width(4.dp))
      IconButton(
        onClick = viewModel::toggleGridView,
        modifier = Modifier.tvFocusHighlight(CircleShape)
      ) {
        Icon(
          imageVector = if (uiState.isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
          contentDescription = "تبديل العرض",
          tint = MaterialTheme.colorScheme.primary
        )
      }
    }

    QuranySearchBar(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 2.dp),
      searchQuery = uiState.tagQuery,
      onTextChange = viewModel::onTagQueryChange,
      placeHolder = "وسوم (مثل: calm, ramadan, dua)...",
      onSearch = { viewModel.loadTracks() }
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 12.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      val quickTags = listOf("أناشيد أطفال", "مديح نبوي", "ابتهالات")
      quickTags.forEach { quickTag ->
        FilterChip(
          modifier = Modifier.tvFocusHighlight(RoundedCornerShape(8.dp)),
          selected = uiState.tagQuery == quickTag,
          onClick = {
            viewModel.onTagQueryChange(if (uiState.tagQuery == quickTag) "" else quickTag)
            viewModel.loadTracks()
          },
          label = { Text(quickTag) }
        )
      }
      val langs = listOf("" to "الكل", "ar" to "العربية", "en" to "English", "ur" to "أردو")
      langs.forEach { (code, label) ->
        FilterChip(
          modifier = Modifier.tvFocusHighlight(RoundedCornerShape(8.dp)),
          selected = uiState.selectedLanguage == code,
          onClick = { viewModel.onLanguageSelected(code) },
          label = { Text(label) }
        )
      }
      FilterChip(
        modifier = Modifier.tvFocusHighlight(RoundedCornerShape(8.dp)),
        selected = uiState.showFavoritesOnly,
        onClick = viewModel::toggleFavoritesFilter,
        label = { Text("المفضلة") }
      )
    }

    when {
      uiState.isLoading -> {
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
      }
      uiState.errorMessage != null -> {
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Text(
            text = uiState.errorMessage ?: "",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.error
          )
          Spacer(modifier = Modifier.height(12.dp))
          Button(onClick = viewModel::loadTracks) {
            Text("إعادة المحاولة")
          }
        }
      }
      visibleTracks.isEmpty() -> {
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
          Text(
            text = "لا توجد نتائج مطابقة لبحثك",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
      uiState.isGridView -> {
        LazyVerticalGrid(
          columns = GridCells.Fixed(2),
          modifier = Modifier.weight(1f).fillMaxWidth(),
          contentPadding = PaddingValues(12.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(visibleTracks, key = { it.id }) { track ->
            NasheedTrackCard(
              track = track,
              isThisPlaying = currentTrack?.id == track.id && isPlaying,
              isFavorite = favoriteIds.contains(track.id),
              onCardClick = { playTrackFromList(track, openPlayerScreen = true) },
              onPlayPauseClick = { playTrackFromList(track, openPlayerScreen = false) },
              onFavoriteClick = { viewModel.toggleFavorite(track.id) }
            )
          }
        }
      }
      else -> {
        LazyColumn(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          contentPadding = PaddingValues(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(visibleTracks, key = { it.id }) { track ->
            NasheedTrackCard(
              track = track,
              isThisPlaying = currentTrack?.id == track.id && isPlaying,
              isFavorite = favoriteIds.contains(track.id),
              onCardClick = { playTrackFromList(track, openPlayerScreen = true) },
              onPlayPauseClick = { playTrackFromList(track, openPlayerScreen = false) },
              onFavoriteClick = { viewModel.toggleFavorite(track.id) }
            )
          }
        }
      }
    }

    currentTrack?.let { active ->
      Card(
        onClick = { showFullPlayer = true },
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 6.dp)
          .tvFocusHighlight(RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
          Spacer(modifier = Modifier.width(8.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = active.title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            active.artist?.let { artistName ->
              Text(
                text = artistName,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
          IconButton(
            onClick = { mediaController?.let { if (it.isPlaying) it.pause() else it.play() } }
          ) {
            Icon(
              imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = "تشغيل/إيقاف",
              tint = Color.White
            )
          }
        }
      }
    }
  }
}

@Composable
private fun NasheedTrackCard(
  track: NasheedTrack,
  isThisPlaying: Boolean,
  isFavorite: Boolean,
  onCardClick: () -> Unit,
  onPlayPauseClick: () -> Unit,
  onFavoriteClick: () -> Unit
) {
  Card(
    onClick = onCardClick,
    modifier = Modifier
      .fillMaxWidth()
      .tvFocusHighlight(RoundedCornerShape(14.dp)),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = track.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        if (!track.artist.isNullOrBlank()) {
          Text(
            text = track.artist!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(
            text = formatSec(track.durationSeconds),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
          )
          Text(
            text = track.license,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f))
              .padding(horizontal = 6.dp, vertical = 2.dp)
          )
        }
      }
      IconButton(
        onClick = onFavoriteClick,
        modifier = Modifier.tvFocusHighlight(CircleShape)
      ) {
        Icon(
          imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
          contentDescription = "مفضلة",
          tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      IconButton(
        onClick = onPlayPauseClick,
        modifier = Modifier
          .size(38.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primary)
          .tvFocusHighlight(CircleShape)
      ) {
        Icon(
          imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
          contentDescription = "تشغيل/إيقاف",
          tint = Color.White
        )
      }
    }
  }
}

@Composable
private fun AnasheedPlayerView(
  track: NasheedTrack,
  isPlaying: Boolean,
  currentPositionMs: Long,
  totalDurationMs: Long,
  volume: Float,
  isFavorite: Boolean,
  onBack: () -> Unit,
  onToggleFavorite: () -> Unit,
  onPlayPause: () -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onSeekTo: (Long) -> Unit,
  onVolumeChange: (Float) -> Unit
) {
  val context = LocalContext.current
  var coverBitmap by remember(track.coverUrl) { mutableStateOf<Bitmap?>(null) }

  LaunchedEffect(track.coverUrl) {
    coverBitmap = null
    val urlStr = track.coverUrl ?: return@LaunchedEffect
    coverBitmap = withContext(Dispatchers.IO) {
      runCatching {
        URL(urlStr).openStream().use { BitmapFactory.decodeStream(it) }
      }.getOrNull()
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(onClick = onBack, modifier = Modifier.tvFocusHighlight(CircleShape)) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = MaterialTheme.colorScheme.primary)
        }
        IconButton(onClick = onToggleFavorite, modifier = Modifier.tvFocusHighlight(CircleShape)) {
          Icon(
            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = "مفضلة",
            tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Box(
        modifier = Modifier
          .size(180.dp)
          .clip(RoundedCornerShape(24.dp))
          .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
      ) {
        if (coverBitmap != null) {
          Image(
            bitmap = coverBitmap!!.asImageBitmap(),
            contentDescription = track.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )
        } else {
          Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(72.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = track.title,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center
      )
      track.artist?.let {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = it,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Spacer(modifier = Modifier.height(14.dp))
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val safeDur = totalDurationMs.coerceAtLeast(
          if (track.durationSeconds > 0) track.durationSeconds * 1000L else 1L
        )
        val sliderVal = (currentPositionMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f)
        Slider(
          value = sliderVal,
          onValueChange = { f -> onSeekTo((f * safeDur).toLong()) },
          colors = SliderDefaults.colors(
            thumbColor = MaterialTheme.colorScheme.primary,
            activeTrackColor = MaterialTheme.colorScheme.primary
          )
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(formatSec((currentPositionMs / 1000L).toInt()), style = MaterialTheme.typography.labelSmall)
          Text(formatSec((safeDur / 1000L).toInt()), style = MaterialTheme.typography.labelSmall)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(onClick = onPrevious, modifier = Modifier.tvFocusHighlight(CircleShape)) {
            Icon(Icons.Rounded.SkipPrevious, contentDescription = "السابق", modifier = Modifier.size(34.dp))
          }
          IconButton(
            onClick = onPlayPause,
            modifier = Modifier
              .size(60.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary)
              .tvFocusHighlight(CircleShape)
          ) {
            Icon(
              imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = "تشغيل/إيقاف",
              tint = Color.White,
              modifier = Modifier.size(34.dp)
            )
          }
          IconButton(onClick = onNext, modifier = Modifier.tvFocusHighlight(CircleShape)) {
            Icon(Icons.Rounded.SkipNext, contentDescription = "التالي", modifier = Modifier.size(34.dp))
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "حجم الصوت", tint = MaterialTheme.colorScheme.primary)
          Spacer(modifier = Modifier.width(8.dp))
          Slider(
            value = volume,
            onValueChange = onVolumeChange,
            modifier = Modifier.weight(1f)
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text(
            text = "الترخيص: ${track.license}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
          track.attributionText?.let {
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = it, style = MaterialTheme.typography.bodySmall)
          }
          track.sourceUrl?.let { src ->
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
              onClick = {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, src.toUri())) }
              },
              modifier = Modifier.fillMaxWidth()
            ) {
              Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("عرض رابط المصدر")
            }
          }
          if (track.allowDownload) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
              onClick = {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, track.audioUrl.toUri())) }
              },
              modifier = Modifier.fillMaxWidth()
            ) {
              Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("تنزيل الملف الصوتي")
            }
          }
        }
      }
    }
  }
}

private fun formatSec(totalSec: Int): String {
  val s = totalSec.coerceAtLeast(0)
  val m = s / 60
  val rem = s % 60
  return String.format(Locale.US, "%02d:%02d", m, rem)
}
