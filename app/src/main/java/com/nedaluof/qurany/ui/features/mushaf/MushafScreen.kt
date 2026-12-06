package com.nedaluof.qurany.ui.features.mushaf

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedaluof.qurany.ui.common.QuranySearchBar
import com.nedaluof.qurany.ui.common.rememberIsTv
import com.nedaluof.qurany.ui.common.tvFocusHighlight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val surahNamesAr = listOf(
  "الفاتحة", "البقرة", "آل عمران", "النساء", "المائدة", "الأنعام", "الأعراف", "الأنفال", "التوبة", "يونس",
  "هود", "يوسف", "الرعد", "إبراهيم", "الحجر", "النحل", "الإسراء", "الكهف", "مريم", "طه",
  "الأنبياء", "الحج", "المؤمنون", "النور", "الفرقان", "الشعراء", "النمل", "القصص", "العنكبوت", "الروم",
  "لقمان", "السجدة", "الأحزاب", "سبأ", "فاطر", "يس", "الصافات", "ص", "الزمر", "غافر",
  "فصلت", "الشورى", "الزخرف", "الدخان", "الجاثية", "الأحقاف", "محمد", "الفتح", "الحجرات", "ق",
  "الذاريات", "الطور", "النجم", "القمر", "الرحمن", "الواقعة", "الحديد", "المجادلة", "الحشر", "الممتحنة",
  "الصف", "الجمعة", "المنافقون", "التغابن", "الطلاق", "التحريم", "الملك", "القلم", "الحاقة", "المعارج",
  "نوح", "الجن", "المزمل", "المدثر", "القيامة", "الإنسان", "المرسلات", "النبأ", "النازعات", "عبس",
  "التكوير", "الانفطار", "المطففين", "الانشقاق", "البروج", "الطارق", "الأعلى", "الغاشية", "الفجر", "البلد",
  "الشمس", "الليل", "الضحى", "الشرح", "التين", "العلق", "القدر", "البينة", "الزلزلة", "العاديات",
  "القارعة", "التكاثر", "العصر", "الهمزة", "الفيل", "قريش", "الماعون", "الكوثر", "الكافرون", "النصر",
  "المسد", "الإخلاص", "الفلق", "الناس"
)

@Composable
fun MushafScreen(
  modifier: Modifier = Modifier,
  viewModel: MushafViewModel = hiltViewModel()
) {
  val readerState by viewModel.readerState.collectAsStateWithLifecycle()
  val lastSuraId by viewModel.lastSuraId.collectAsStateWithLifecycle()
  var searchQuery by remember { mutableStateOf("") }
  val isTv = rememberIsTv()
  // الشاشة تُشاهد من بعيد على التلفاز: خط أكبر افتراضياً
  var fontSizeSp by remember { mutableFloatStateOf(if (isTv) 30f else 22f) }
  var isRealMushafMode by remember { mutableStateOf(true) }
  val readerScrollState = rememberScrollState()
  val readerScope = rememberCoroutineScope()
  val readerFocus = remember { FocusRequester() }
  val scrollStepPx = with(LocalDensity.current) { 240.dp.toPx() }

  // عند فتح سورة على التلفاز ضع التركيز على النص، وإلا ينتقل لأعلى الشاشة عند أول ضغطة
  LaunchedEffect(readerState.suraId) {
    runCatching { readerScrollState.scrollTo(0) }
  }
  LaunchedEffect(readerState.suraId, readerState.isLoading, readerState.errorMessage) {
    if (isTv && readerState.suraId != null && !readerState.isLoading && readerState.errorMessage == null) {
      delay(120L)
      runCatching { readerFocus.requestFocus() }
    }
  }

  if (readerState.suraId != null) {
    BackHandler { viewModel.closeSura() }
    Column(modifier = modifier.fillMaxSize()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = { viewModel.closeSura() },
          modifier = Modifier.tvFocusHighlight(CircleShape)
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.primary
          )
        }
        Text(
          text = "سورة ${readerState.suraName}",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(1f)
        )
        IconButton(
          onClick = { fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(16f) },
          modifier = Modifier.tvFocusHighlight(CircleShape)
        ) {
          Icon(imageVector = Icons.Rounded.Remove, contentDescription = "تصغير الخط")
        }
        IconButton(
          onClick = { isRealMushafMode = !isRealMushafMode },
          modifier = Modifier.tvFocusHighlight(CircleShape)
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoStories,
            contentDescription = "نمط المصحف",
            tint = if (isRealMushafMode) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        IconButton(
          onClick = { fontSizeSp = (fontSizeSp + 2f).coerceAtMost(36f) },
          modifier = Modifier.tvFocusHighlight(CircleShape)
        ) {
          Icon(imageVector = Icons.Rounded.Add, contentDescription = "تكبير الخط")
        }
      }

      when {
        readerState.isLoading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
          }
        }
        readerState.errorMessage != null -> {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
          ) {
            Text(
              text = readerState.errorMessage ?: "",
              textAlign = TextAlign.Center,
              color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = {
              readerState.suraId?.let { viewModel.openSura(it, readerState.suraName) }
            }) {
              Text("إعادة المحاولة")
            }
          }
        }
        else -> {
          if (isRealMushafMode) {
            val combinedText = remember(readerState.ayahs) {
              readerState.ayahs.joinToString(" ") { "${it.text} ﴿${it.numberInSurah}﴾" }
            }
            Column(
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(readerScrollState)
                .padding(12.dp)
            ) {
              Card(
                modifier = Modifier
                  .fillMaxWidth()
                  // لا شيء قابل للتركيز داخل النص، فيجب أن نتولى التمرير بأزرار الأسهم/القناة يدوياً
                  .onPreviewKeyEvent { ev ->
                    if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (ev.key) {
                      Key.DirectionDown, Key.PageDown, Key.ChannelDown -> {
                        if (readerScrollState.value < readerScrollState.maxValue) {
                          readerScope.launch {
                            readerScrollState.animateScrollBy(
                              if (ev.key == Key.DirectionDown) scrollStepPx else scrollStepPx * 3
                            )
                          }
                          true
                        } else false
                      }
                      Key.DirectionUp, Key.PageUp, Key.ChannelUp -> {
                        if (readerScrollState.value > 0) {
                          readerScope.launch {
                            readerScrollState.animateScrollBy(
                              if (ev.key == Key.DirectionUp) -scrollStepPx else -scrollStepPx * 3
                            )
                          }
                          true
                        } else false
                      }
                      else -> false
                    }
                  }
                  .focusRequester(readerFocus)
                  .focusable(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFBF5E6))
              ) {
                Column(modifier = Modifier.padding(18.dp)) {
                  Box(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(12.dp))
                      .background(MaterialTheme.colorScheme.primary)
                      .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "۞ سورة ${readerState.suraName} ۞",
                      style = MaterialTheme.typography.titleLarge,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.secondary
                    )
                  }
                  Spacer(modifier = Modifier.height(14.dp))
                  Text(
                    text = combinedText,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.85f).sp,
                    color = Color(0xFF1A2421),
                    textAlign = TextAlign.Justify,
                    modifier = Modifier.fillMaxWidth()
                  )
                }
              }
            }
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              items(readerState.ayahs, key = { it.numberInSurah }) { ayah ->
                Card(
                  modifier = Modifier
                    .fillMaxWidth()
                    .then(
                      if (ayah.numberInSurah == readerState.ayahs.firstOrNull()?.numberInSurah)
                        Modifier.focusRequester(readerFocus) else Modifier
                    )
                    .tvFocusHighlight(RoundedCornerShape(14.dp))
                    .focusable(),
                  shape = RoundedCornerShape(14.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                ) {
                  Text(
                    text = "${ayah.text} ﴿${ayah.numberInSurah}﴾",
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.65f).sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(14.dp)
                  )
                }
              }
            }
          }
        }
      }
    }
    return
  }

  val suras = remember(searchQuery) {
    surahNamesAr.mapIndexed { idx, name -> (idx + 1) to name }
      .filter { searchQuery.isBlank() || it.second.contains(searchQuery.trim()) }
  }

  Column(modifier = modifier.fillMaxSize()) {
    if (lastSuraId in 1..114) {
      val lastName = surahNamesAr[lastSuraId - 1]
      Card(
        onClick = { viewModel.openSura(lastSuraId, lastName) },
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 6.dp)
          .tvFocusHighlight(RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(imageVector = Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "متابعة القراءة: سورة $lastName",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
        }
      }
    }

    QuranySearchBar(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 4.dp),
      searchQuery = searchQuery,
      onTextChange = { searchQuery = it },
      placeHolder = "ابحث عن سورة في المصحف..."
    )

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      items(suras, key = { it.first }) { (id, name) ->
        Card(
          onClick = { viewModel.openSura(id, name) },
          modifier = Modifier
            .fillMaxWidth()
            .tvFocusHighlight(RoundedCornerShape(14.dp)),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "$id",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = "سورة $name",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }
  }
}
