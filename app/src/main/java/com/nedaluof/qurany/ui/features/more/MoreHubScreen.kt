package com.nedaluof.qurany.ui.features.more

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.nedaluof.data.model.AdhanVoice
import com.nedaluof.data.model.CalculationMethod
import com.nedaluof.data.model.DefaultCities
import com.nedaluof.data.model.PrayerSettings
import com.nedaluof.data.util.PrayerTimesCalculator
import com.nedaluof.qurany.ui.common.tvFocusHighlight
import com.nedaluof.qurany.ui.features.anasheed.AnasheedScreen
import com.nedaluof.qurany.ui.features.rewards.RewardsScreen
import com.nedaluof.qurany.ui.features.suras.components.rememberManagedMediaController
import com.nedaluof.qurany.util.toast
import java.io.File
import java.util.Locale

enum class MoreSection(val titleAr: String, val subtitleAr: String, val icon: ImageVector) {
  PRAYER_TIMES("الأذان ومواقيت الصلاة", "مواقيت الصلاة اليومية وحساب الأذان", Icons.Rounded.AccessTime),
  QIBLA("بوصلة القبلة", "تحديد اتجاه القبلة بدقة", Icons.Rounded.Explore),
  DOWNLOADS("التحميلات أوفلاين", "إدارة وتشغيل السور المحمّلة", Icons.Rounded.DownloadDone),
  MOSQUES("مواقع المساجد", "البحث عن أقرب المساجد على الخريطة", Icons.Rounded.Place),
  ANASHEED("أناشيد إسلامية", "استكشاف وتشغيل الأناشيد المرخّصة عبر البث المباشر", Icons.Rounded.MusicNote),
  REWARDS("المكافآت الإيمانية", "الأذكار والأدعية والسبحة والختمة", Icons.Rounded.AutoAwesome),
  SETTINGS("الإعدادات المتقدمة", "المنطقة والموقع وصوت ومصدر الأذان", Icons.Rounded.Settings)
}

@Composable
fun MoreHubScreen(
  modifier: Modifier = Modifier,
  initialSection: MoreSection? = null,
  viewModel: MoreViewModel = hiltViewModel()
) {
  var activeSection by remember(initialSection) { mutableStateOf(initialSection) }
  val settings by viewModel.prayerSettings.collectAsStateWithLifecycle()
  val downloads by viewModel.downloadedFiles.collectAsStateWithLifecycle()
  val context = LocalContext.current

  if (activeSection != null) {
    BackHandler { activeSection = null }
    Column(modifier = modifier.fillMaxSize()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = { activeSection = null },
          modifier = Modifier.tvFocusHighlight(CircleShape)
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.primary
          )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = activeSection!!.titleAr,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary
        )
      }

      when (activeSection!!) {
        MoreSection.PRAYER_TIMES -> PrayerTimesView(settings = settings)
        MoreSection.QIBLA -> QiblaCompassView(settings = settings)
        MoreSection.DOWNLOADS -> {
          LaunchedEffect(Unit) { viewModel.refreshDownloadedFiles() }
          OfflineDownloadsView(
            files = downloads,
            onDelete = { viewModel.deleteDownloadedFile(it) }
          )
        }
        MoreSection.ANASHEED -> AnasheedScreen(modifier = Modifier.fillMaxSize())
        MoreSection.REWARDS -> RewardsScreen(modifier = Modifier.fillMaxSize())
        MoreSection.SETTINGS -> PrayerSettingsView(
          settings = settings,
          onSelectCity = viewModel::selectCity,
          onSelectMethod = viewModel::selectMethod,
          onSelectVoice = viewModel::selectAdhanVoice,
          onToggleAdhan = viewModel::toggleAdhanNotifications,
          onDetectGps = {
            viewModel.detectGpsLocation { ok ->
              context.toast(if (ok) "تم تحديد موقعك بنجاح" else "تعذر تحديد الموقع تلقائياً، اختر مدينتك من القائمة")
            }
          }
        )
        MoreSection.MOSQUES -> {}
      }
    }
    return
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    items(MoreSection.entries) { section ->
      Card(
        onClick = {
          if (section == MoreSection.MOSQUES) {
            val geoUri = "geo:${settings.latitude},${settings.longitude}?q=مسجد".toUri()
            val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
            runCatching { context.startActivity(mapIntent) }.onFailure {
              val webUri = "https://www.google.com/maps/search/mosque/@${settings.latitude},${settings.longitude},15z".toUri()
              runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
            }
          } else {
            activeSection = section
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .tvFocusHighlight(RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(46.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = section.icon,
              contentDescription = section.titleAr,
              tint = MaterialTheme.colorScheme.primary
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = section.titleAr,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = section.subtitleAr,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PrayerTimesView(settings: PrayerSettings) {
  val times = remember(settings) {
    PrayerTimesCalculator.calculateToday(settings.latitude, settings.longitude, settings.method)
  }
  val rows = listOf(
    "الفجر" to times.fajr,
    "الشروق" to times.sunrise,
    "الظهر" to times.dhuhr,
    "العصر" to times.asr,
    "المغرب" to times.maghrib,
    "العشاء" to times.isha
  )

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .tvFocusHighlight(RoundedCornerShape(16.dp))
          .focusable(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = settings.cityName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "الصلاة القادمة: ${times.nextPrayerName} (${times.nextPrayerTime})",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.secondary
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "${settings.method.titleAr} • ${settings.adhanVoice.titleAr}",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.85f)
          )
        }
      }
    }

    items(rows) { (name, time) ->
      val isNext = name == times.nextPrayerName
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .tvFocusHighlight(RoundedCornerShape(14.dp))
          .focusable(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (isNext) MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
          1.dp,
          if (isNext) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
        )
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(text = name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text(
            text = time,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
        }
      }
    }
  }
}

@Composable
private fun QiblaCompassView(settings: PrayerSettings) {
  val context = LocalContext.current
  val qiblaAngle = remember(settings.latitude, settings.longitude) {
    PrayerTimesCalculator.calculateQiblaBearing(settings.latitude, settings.longitude).toFloat()
  }
  var azimuth by remember { mutableFloatStateOf(0f) }
  var hasSensor by remember { mutableStateOf(true) }

  DisposableEffect(Unit) {
    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val magnet = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    if (accel == null || magnet == null) {
      hasSensor = false
      onDispose {}
    } else {
      val gravity = FloatArray(3)
      val geomagnetic = FloatArray(3)
      val r = FloatArray(9)
      val i = FloatArray(9)
      val orientation = FloatArray(3)

      val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
          if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, gravity, 0, 3)
          } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
          }
          if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
            SensorManager.getOrientation(r, orientation)
            val deg = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
            azimuth = deg
          }
        }
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
      }
      sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
      sensorManager.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_UI)
      onDispose { sensorManager.unregisterListener(listener) }
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
  val compassSize = minOf(220.dp, maxHeight * 0.42f)
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 24.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Text(
      text = settings.cityName,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = "زاوية القبلة: ${String.format(Locale.US, "%.1f", qiblaAngle)}° من الشمال",
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.primary
    )
    Spacer(modifier = Modifier.height(12.dp))

    val arrowRotation = if (hasSensor) (qiblaAngle - azimuth) else qiblaAngle
    val primaryColor = MaterialTheme.colorScheme.primary
    val goldColor = MaterialTheme.colorScheme.secondary

    Box(
      modifier = Modifier
        .size(compassSize)
        .rotate(arrowRotation),
      contentAlignment = Alignment.Center
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(color = primaryColor.copy(alpha = 0.14f))
        drawCircle(color = goldColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8f))
        drawLine(
          color = primaryColor,
          start = Offset(size.width / 2f, size.height * 0.8f),
          end = Offset(size.width / 2f, size.height * 0.14f),
          strokeWidth = 14f
        )
        drawCircle(color = goldColor, radius = 18f, center = Offset(size.width / 2f, size.height * 0.14f))
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = if (hasSensor) {
        "وجّه الهاتف أفقياً وأدره حتى تشير الدائرة الذهبية للأعلى نحو القبلة"
      } else {
        "هذا الجهاز لا يحتوي على مستشعر بوصلة؛ الزاوية المحسوبة أعلاه دقيقة من الشمال الجغرافي"
      },
      textAlign = TextAlign.Center,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
  }
}

@Composable
private fun OfflineDownloadsView(
  files: List<DownloadedSuraFile>,
  onDelete: (String) -> Unit
) {
  val mediaController by rememberManagedMediaController()
  var playingPath by remember { mutableStateOf<String?>(null) }

  if (files.isEmpty()) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text(
        text = "لا توجد سور محمّلة حالياً.\nيمكنك تحميل أي سورة من صفحة القارئ للاستماع دون إنترنت.",
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(24.dp)
      )
    }
    return
  }

  val totalMb = files.sumOf { it.sizeMb }
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    item {
      Text(
        text = "إجمالي الملفات: ${files.size} • المساحة: ${String.format(Locale.US, "%.1f", totalMb)} MB",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 4.dp)
      )
    }

    items(files, key = { it.filePath }) { item ->
      val isThisPlaying = playingPath == item.filePath
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = item.suraName,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "${item.reciterName} • ${String.format(Locale.US, "%.1f", item.sizeMb)} MB",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          IconButton(
            modifier = Modifier.tvFocusHighlight(CircleShape),
            onClick = {
              val controller = mediaController ?: return@IconButton
              if (isThisPlaying) {
                controller.stop()
                playingPath = null
              } else {
                val mediaItem = MediaItem.Builder()
                  .setUri(File(item.filePath).toUri())
                  .setMediaMetadata(
                    MediaMetadata.Builder()
                      .setTitle(item.suraName)
                      .setArtist(item.reciterName)
                      .build()
                  ).build()
                controller.setMediaItem(mediaItem)
                controller.prepare()
                controller.play()
                playingPath = item.filePath
              }
            }
          ) {
            Icon(
              imageVector = if (isThisPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
              contentDescription = "Play/Stop",
              tint = MaterialTheme.colorScheme.primary
            )
          }
          IconButton(
            modifier = Modifier.tvFocusHighlight(CircleShape),
            onClick = {
              if (isThisPlaying) {
                mediaController?.stop()
                playingPath = null
              }
              onDelete(item.filePath)
            }
          ) {
            Icon(
              imageVector = Icons.Rounded.Delete,
              contentDescription = "Delete",
              tint = MaterialTheme.colorScheme.error
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PrayerSettingsView(
  settings: PrayerSettings,
  onSelectCity: (com.nedaluof.data.model.CityPreset) -> Unit,
  onSelectMethod: (CalculationMethod) -> Unit,
  onSelectVoice: (AdhanVoice) -> Unit,
  onToggleAdhan: (Boolean) -> Unit,
  onDetectGps: () -> Unit
) {
  val context = LocalContext.current
  val permissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
  ) { perms ->
    if (perms.values.any { it }) onDetectGps()
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      Button(
        onClick = {
          val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
          ) == PackageManager.PERMISSION_GRANTED
          if (granted) onDetectGps() else permissionLauncher.launch(
            arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
          )
        },
        modifier = Modifier
          .fillMaxWidth()
          .tvFocusHighlight(RoundedCornerShape(12.dp))
      ) {
        Icon(imageVector = Icons.Rounded.GpsFixed, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("تحديد الموقع تلقائياً عبر GPS")
      }
    }

    item {
      Text(
        text = "المنطقة / المدينة",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
      )
    }
    items(DefaultCities.list) { city ->
      val selected = settings.cityName == city.nameAr
      OutlinedButton(
        onClick = { onSelectCity(city) },
        modifier = Modifier
          .fillMaxWidth()
          .tvFocusHighlight(RoundedCornerShape(12.dp)),
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
      ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(city.nameAr)
          if (selected) Icon(Icons.Rounded.Check, contentDescription = null)
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "مصدر وطريقة حساب مواقيت الصلاة (${settings.prayerSourceLabel})",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
      )
    }
    items(CalculationMethod.entries) { method ->
      val selected = settings.method == method
      OutlinedButton(
        onClick = { onSelectMethod(method) },
        modifier = Modifier
          .fillMaxWidth()
          .tvFocusHighlight(RoundedCornerShape(12.dp)),
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
      ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(method.titleAr)
          if (selected) Icon(Icons.Rounded.Check, contentDescription = null)
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .tvFocusHighlight(RoundedCornerShape(12.dp))
          .toggleable(
            value = settings.adhanNotificationsEnabled,
            role = Role.Switch,
            onValueChange = onToggleAdhan
          )
          .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("تفعيل تنبيهات الأذان", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Switch(checked = settings.adhanNotificationsEnabled, onCheckedChange = null)
      }
    }

    item {
      Text(
        text = "نوع وصوت الأذان",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
      )
    }
    items(AdhanVoice.entries) { voice ->
      val selected = settings.adhanVoice == voice
      OutlinedButton(
        onClick = { onSelectVoice(voice) },
        modifier = Modifier
          .fillMaxWidth()
          .tvFocusHighlight(RoundedCornerShape(12.dp)),
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
      ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(voice.titleAr)
          if (selected) Icon(Icons.Rounded.Check, contentDescription = null)
        }
      }
    }
  }
}
