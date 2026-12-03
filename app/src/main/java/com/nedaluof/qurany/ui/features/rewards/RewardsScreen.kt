package com.nedaluof.qurany.ui.features.rewards

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedaluof.qurany.R
import com.nedaluof.qurany.ui.common.tvFocusHighlight
import java.text.NumberFormat
import java.util.Locale

@Composable
fun RewardsScreen(
  modifier: Modifier = Modifier,
  viewModel: RewardsViewModel = hiltViewModel()
) {
  val totalLetters by viewModel.totalLettersListened.collectAsStateWithLifecycle()
  val tasbihCount by viewModel.tasbihCount.collectAsStateWithLifecycle()
  var selectedReward by remember { mutableStateOf<RewardType?>(null) }

  if (selectedReward != null) {
    BackHandler { selectedReward = null }
    RewardDetailView(
      reward = selectedReward!!,
      totalLetters = totalLetters,
      tasbihCount = tasbihCount,
      onIncrementTasbih = viewModel::incrementTasbih,
      onResetTasbih = viewModel::resetTasbih,
      onBack = { selectedReward = null }
    )
    return
  }

  val numberFormat = NumberFormat.getInstance(Locale.US)
  val nextLocked = RewardType.entries.firstOrNull { totalLetters < it.requiredLetters }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = stringResource(id = R.string.rewards_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
          Spacer(modifier = Modifier.height(6.dp))
          if (nextLocked != null) {
            val remaining = (nextLocked.requiredLetters - totalLetters).coerceAtLeast(0L)
            val progress = (totalLetters.toFloat() / nextLocked.requiredLetters.toFloat()).coerceIn(0f, 1f)
            Text(
              text = stringResource(
                id = R.string.rewards_next_unlock,
                nextLocked.titleAr,
                numberFormat.format(remaining)
              ),
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.92f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
              progress = { progress },
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
              color = MaterialTheme.colorScheme.secondary,
              trackColor = Color.White.copy(alpha = 0.25f)
            )
          } else {
            Text(
              text = stringResource(id = R.string.rewards_all_unlocked),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.secondary,
              fontWeight = FontWeight.SemiBold
            )
          }
        }
      }
    }

    items(RewardType.entries) { reward ->
      val isUnlocked = totalLetters >= reward.requiredLetters
      val icon = when (reward) {
        RewardType.AZKAR -> Icons.Rounded.AutoAwesome
        RewardType.DUAS -> Icons.Rounded.VolunteerActivism
        RewardType.TASBIH -> Icons.Rounded.TouchApp
        RewardType.KHATMA -> Icons.Rounded.MenuBook
      }
      Card(
        onClick = { if (isUnlocked) selectedReward = reward },
        enabled = isUnlocked,
        modifier = Modifier
          .fillMaxWidth()
          .tvFocusHighlight(RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
          1.dp,
          if (isUnlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
        ),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surface,
          disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked) 2.dp else 0.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .background(
                if (isUnlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f)
              ),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = icon,
              contentDescription = reward.titleAr,
              tint = if (isUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${reward.titleAr} (${reward.milestoneLabelAr})",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              text = reward.subtitleAr,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = if (isUnlocked) {
                stringResource(id = R.string.reward_unlocked_badge)
              } else {
                stringResource(id = R.string.reward_locked_badge, numberFormat.format(reward.requiredLetters))
              },
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = if (isUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
            )
          }
          Icon(
            imageVector = if (isUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
            contentDescription = null,
            tint = if (isUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}

@Composable
private fun RewardDetailView(
  reward: RewardType,
  totalLetters: Long,
  tasbihCount: Long,
  onIncrementTasbih: () -> Unit,
  onResetTasbih: () -> Unit,
  onBack: () -> Unit
) {
  val numberFormat = NumberFormat.getInstance(Locale.US)
  Column(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.tvFocusHighlight(CircleShape)
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Back",
          tint = MaterialTheme.colorScheme.primary
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = reward.titleAr,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
      )
    }

    when (reward) {
      RewardType.AZKAR, RewardType.DUAS -> {
        val list = if (reward == RewardType.AZKAR) RewardsContent.azkarList else RewardsContent.duasList
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(list) { item ->
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .tvFocusHighlight(RoundedCornerShape(16.dp)),
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Text(
                  text = item.title,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = item.text,
                  style = MaterialTheme.typography.bodyLarge,
                  lineHeight = 28.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = item.repeat,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.secondary,
                  fontWeight = FontWeight.SemiBold
                )
              }
            }
          }
        }
      }

      RewardType.TASBIH -> {
        var phraseIdx by remember { mutableIntStateOf(0) }
        val phrases = RewardsContent.tasbihPhrases
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Card(
            onClick = { phraseIdx = (phraseIdx + 1) % phrases.size },
            modifier = Modifier
              .fillMaxWidth()
              .tvFocusHighlight(RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
          ) {
            Text(
              text = phrases[phraseIdx],
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
            )
          }
          Spacer(modifier = Modifier.height(24.dp))
          Box(
            modifier = Modifier
              .size(160.dp)
              .tvFocusHighlight(CircleShape)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary)
              .clickable(onClick = onIncrementTasbih),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = numberFormat.format(tasbihCount),
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
              )
              Text(
                text = stringResource(id = R.string.tasbih_tap_button),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
              )
            }
          }
          Spacer(modifier = Modifier.height(20.dp))
          OutlinedButton(
            onClick = onResetTasbih,
            modifier = Modifier.tvFocusHighlight(RoundedCornerShape(24.dp))
          ) {
            Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(id = R.string.tasbih_reset))
          }
        }
      }

      RewardType.KHATMA -> {
        val thumns = totalLetters / 670L
        val quarters = totalLetters / 1350L
        val hizbs = totalLetters / 5400L
        val juzs = totalLetters / 10800L
        val stats = listOf(
          "الأثمان المنجزة" to numberFormat.format(thumns),
          "الأرباع المنجزة" to numberFormat.format(quarters),
          "الأحزاب المنجزة" to numberFormat.format(hizbs),
          "الأجزاء المنجزة" to numberFormat.format(juzs),
          "إجمالي الأحرف" to numberFormat.format(totalLetters),
          "إجمالي الحسنات المقدّرة" to numberFormat.format(totalLetters * 10L)
        )
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(stats) { (label, value) ->
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(text = label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                  text = value,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary
                )
              }
            }
          }
        }
      }
    }
  }
}
